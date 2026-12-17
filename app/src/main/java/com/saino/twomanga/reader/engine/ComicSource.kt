package com.saino.twomanga.reader.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.Closeable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class PageDimensions(
    val width: Int,
    val height: Int
) {
    val aspectRatio: Float
        get() = if (height > 0) width.toFloat() / height.toFloat() else 0.7f
}

interface ComicArchiveReader : Closeable {
    val pageCount: Int
    suspend fun getPageDimensions(index: Int): PageDimensions?
    suspend fun renderPageBitmap(
        index: Int,
        maxWidth: Int = 1600,
        maxPixels: Int = 6_000_000
    ): Bitmap?
    suspend fun detectWebtoonLayout(): Boolean
    suspend fun extractCoverThumbnail(maxWidth: Int = 360): Bitmap?
}

internal object BitmapDecoderUtil {
    fun decodeBounds(bytes: ByteArray): PageDimensions? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        return if (opts.outWidth > 0 && opts.outHeight > 0) {
            PageDimensions(opts.outWidth, opts.outHeight)
        } else null
    }

    fun decodeSampled(
        bytes: ByteArray,
        maxWidth: Int,
        maxPixels: Int
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        val sample = computeInSampleSize(rawW, rawH, maxWidth, maxPixels)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inMutable = true
        }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
        return clampBitmapSize(decoded, maxWidth, maxPixels)
    }

    fun computeInSampleSize(rawW: Int, rawH: Int, maxWidth: Int, maxPixels: Int): Int {
        var sample = 1
        while ((rawW / sample) > maxWidth * 2 || (rawW.toLong() / sample) * (rawH.toLong() / sample) > maxPixels * 2L) {
            sample *= 2
        }
        return max(1, sample)
    }

    fun clampBitmapSize(bitmap: Bitmap, maxWidth: Int, maxPixels: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return bitmap
        val px = w.toLong() * h.toLong()
        val widthScale = if (w > maxWidth) maxWidth.toFloat() / w else 1f
        val pixelScale = if (px > maxPixels) sqrt(maxPixels.toDouble() / px.toDouble()).toFloat() else 1f
        val scale = min(widthScale, pixelScale)
        if (scale >= 0.98f) return bitmap

        val targetW = max(1, (w * scale).toInt())
        val targetH = max(1, (h * scale).toInt())
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
        if (scaled !== bitmap) bitmap.recycle()
        return scaled
    }
}
