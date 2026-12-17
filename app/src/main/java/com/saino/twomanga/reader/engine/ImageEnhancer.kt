package com.saino.twomanga.reader.engine

import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

enum class ImageQuality(val id: String, val titleFa: String, val subtitleFa: String) {
    SD("sd", "اصلی", "بدون پردازش؛ سریع‌ترین حالت"),
    LIGHT("light", "سبک", "شارپ‌سازی ملایم با فشار کم"),
    HD("hd", "شفاف", "لبه‌ها و خطوط واضح‌تر"),
    UHD("uhd", "حداکثر", "پردازش کامل‌تر و کاهش نویز");

    companion object {
        fun fromId(id: String?): ImageQuality = entries.firstOrNull { it.id == id } ?: SD
    }
}

/**
 * Native Kotlin implementation of TwoManga's luminance-preserving ImagePipeline:
 *  1. Edge-aware denoise limited to low-contrast regions (removes JPEG/WebP speckle while keeping ink)
 *  2. Thresholded unsharp mask with overshoot clamping (avoids halos)
 *  3. Gentle S-curve (UHD only) for deeper blacks & cleaner whites
 */
object ImageEnhancer {

    fun effectiveQuality(quality: ImageQuality, linesBoost: Boolean): ImageQuality {
        return if (quality == ImageQuality.SD && linesBoost) ImageQuality.HD else quality
    }

    suspend fun enhanceBitmapIfNeeded(
        source: Bitmap,
        quality: ImageQuality,
        linesBoost: Boolean,
        strengthPercent: Int,
        isLongStrip: Boolean
    ): Bitmap = withContext(Dispatchers.Default) {
        val effQuality = effectiveQuality(quality, linesBoost)
        if (effQuality == ImageQuality.SD) return@withContext source

        val width = source.width
        val height = source.height
        if (width < 8 || height < 8) return@withContext source

        val total = width * height
        val pixels = IntArray(total)
        source.getPixels(pixels, 0, width, 0, 0, width, height)

        val gain = (strengthPercent / 100f).coerceIn(0.3f, 1.6f)
        val uhd = effQuality == ImageQuality.UHD
        val light = effQuality == ImageQuality.LIGHT

        val amount = (if (light) 0.24f else if (uhd) 0.85f else 0.5f) * gain
        val maxDetail = (if (light) 5f else if (uhd) 16f else 10f) * min(1.4f, gain)
        val gate = if (isLongStrip) 1.4f else 0.9f
        val denoise = if (light) 0f else min(
            0.6f,
            (if (uhd) (if (isLongStrip) 0.30f else 0.18f) else (if (isLongStrip) 0.10f else 0.04f)) * gain
        )
        val noiseCeil = if (uhd) 30f else 22f
        val curve = if (uhd) min(0.35f, 0.2f * gain) else 0f

        val lut = IntArray(256)
        if (curve > 0f) {
            for (i in 0 until 256) {
                val v = i / 255f
                val s = v * v * (3f - 2f * v)
                lut[i] = ((v + (s - v) * curve) * 255f + 0.5f).toInt().coerceIn(0, 255)
            }
        }

        val lum = FloatArray(total)
        for (i in 0 until total) {
            val px = pixels[i]
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            lum[i] = (r * 54 + g * 183 + b * 19) / 256f
        }

        val outPixels = IntArray(total)
        val ctx = currentCoroutineContext()

        for (y in 0 until height) {
            if (y and 31 == 0) ctx.ensureActive()
            val r0 = max(0, y - 1) * width
            val r1 = y * width
            val r2 = min(height - 1, y + 1) * width

            for (x in 0 until width) {
                val xm = if (x > 0) x - 1 else 0
                val xp = if (x < width - 1) x + 1 else x

                val idx = r1 + x
                val c = lum[idx]
                val l = lum[r1 + xm]
                val r = lum[r1 + xp]
                val u = lum[r0 + x]
                val d = lum[r2 + x]
                val ul = lum[r0 + xm]
                val ur = lum[r0 + xp]
                val dl = lum[r2 + xm]
                val dr = lum[r2 + xp]

                val blur = (c * 4f + (l + r + u + d) * 2f + ul + ur + dl + dr) / 16f
                val low = minOf(c, l, r, u, d, ul, ur, dl, dr)
                val high = maxOf(c, l, r, u, d, ul, ur, dl, dr)
                val range = high - low

                var clean = c
                if (denoise > 0f && range > 1f && range < noiseCeil) {
                    val wl = max(0f, 1f - abs(l - c) / 14f)
                    val wr = max(0f, 1f - abs(r - c) / 14f)
                    val wu = max(0f, 1f - abs(u - c) / 14f)
                    val wd = max(0f, 1f - abs(d - c) / 14f)
                    clean += ((c * 4f + l * wl + r * wr + u * wu + d * wd) / (4f + wl + wr + wu + wd) - c) * denoise
                }

                var detail = c - blur
                detail = sign(detail) * max(0f, abs(detail) - gate)
                detail = detail * amount
                if (detail > maxDetail) detail = maxDetail else if (detail < -maxDetail) detail = -maxDetail

                var target = (clean + detail).coerceIn(low - 0.6f, high + 0.6f)
                if (curve > 0f) {
                    val lutIdx = (target + 0.5f).toInt().coerceIn(0, 255)
                    target = lut[lutIdx].toFloat()
                }

                val delta = (target - c + 0.5f).toInt()
                val px = pixels[idx]
                val a = px and 0xFF000000.toInt()
                val nr = (((px ushr 16) and 0xFF) + delta).coerceIn(0, 255)
                val ng = (((px ushr 8) and 0xFF) + delta).coerceIn(0, 255)
                val nb = ((px and 0xFF) + delta).coerceIn(0, 255)
                outPixels[idx] = a or (nr shl 16) or (ng shl 8) or nb
            }
        }

        Bitmap.createBitmap(outPixels, width, height, Bitmap.Config.ARGB_8888)
    }
}
