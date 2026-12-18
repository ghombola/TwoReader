package com.saino.twomanga.reader.engine

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ColorPreset(val id: String, val labelFa: String) {
    NONE("none", "اصلی"),
    INK("ink", "جوهر"),
    BW("bw", "سیاه‌وسفید"),
    PAPER("paper", "کاغذ"),
    WARM("warm", "گرم"),
    NIGHT("night", "شب‌خوانی"),
    VIVID("vivid", "پرانرژی"),
    CINEMA("cinema", "سینمایی"),
    SOFT("soft", "ملایم");

    companion object {
        fun fromId(id: String?): ColorPreset = entries.firstOrNull { it.id == id } ?: NONE
    }
}

object ColorFilterUtil {

    fun buildPresetColorFilter(preset: ColorPreset): ColorFilter? {
        val m = buildPresetMatrix(preset) ?: return null
        return ColorFilter.colorMatrix(m)
    }

    fun buildReaderColorFilter(
        preset: ColorPreset,
        brightnessPercent: Int,
        contrastPercent: Int,
        saturationPercent: Int,
        warmthPercent: Int,
        invert: Boolean
    ): ColorFilter? {
        var result: ColorMatrix? = buildPresetMatrix(preset)

        fun append(next: ColorMatrix) {
            result = if (result == null) next else result!!.also { it.timesAssign(next) }
        }

        if (brightnessPercent != 100) {
            append(brightnessMatrix(brightnessPercent / 100f))
        }
        if (contrastPercent != 100) {
            append(contrastMatrix(contrastPercent / 100f))
        }
        if (saturationPercent != 100) {
            append(saturationMatrix(saturationPercent / 100f))
        }
        if (invert) {
            append(invertMatrix())
            append(hueRotateMatrix(180f))
        }
        if (warmthPercent > 0) {
            append(sepiaMatrix(warmthPercent / 200f))
            append(hueRotateMatrix(-warmthPercent / 12f))
        }

        return result?.let { ColorFilter.colorMatrix(it) }
    }

    private fun buildPresetMatrix(preset: ColorPreset): ColorMatrix? = when (preset) {
        ColorPreset.NONE -> null
        ColorPreset.INK -> ColorMatrix().apply {
            setToSaturation(0f)
            timesAssign(contrastMatrix(1.2f))
            timesAssign(brightnessMatrix(1.03f))
        }
        ColorPreset.BW -> ColorMatrix().apply {
            setToSaturation(0f)
            timesAssign(contrastMatrix(1.05f))
        }
        ColorPreset.PAPER -> sepiaMatrix(0.28f).apply {
            timesAssign(contrastMatrix(0.97f))
            timesAssign(brightnessMatrix(0.98f))
        }
        ColorPreset.WARM -> sepiaMatrix(0.16f).apply {
            timesAssign(saturationMatrix(1.05f))
            timesAssign(hueRotateMatrix(-6f))
        }
        ColorPreset.NIGHT -> brightnessMatrix(0.82f).apply {
            timesAssign(contrastMatrix(0.96f))
            timesAssign(sepiaMatrix(0.2f))
            timesAssign(saturationMatrix(0.88f))
        }
        ColorPreset.VIVID -> saturationMatrix(1.28f).apply {
            timesAssign(contrastMatrix(1.06f))
        }
        ColorPreset.CINEMA -> contrastMatrix(1.14f).apply {
            timesAssign(saturationMatrix(1.1f))
            timesAssign(brightnessMatrix(0.96f))
            timesAssign(hueRotateMatrix(-4f))
        }
        ColorPreset.SOFT -> saturationMatrix(0.88f).apply {
            timesAssign(contrastMatrix(0.94f))
            timesAssign(brightnessMatrix(1.05f))
        }
    }

    private fun brightnessMatrix(scale: Float): ColorMatrix = ColorMatrix(
        floatArrayOf(
            scale, 0f, 0f, 0f, 0f,
            0f, scale, 0f, 0f, 0f,
            0f, 0f, scale, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    private fun contrastMatrix(contrast: Float): ColorMatrix {
        val translate = 127.5f * (1f - contrast)
        return ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }

    private fun saturationMatrix(sat: Float): ColorMatrix = ColorMatrix().apply {
        setToSaturation(sat)
    }

    private fun invertMatrix(): ColorMatrix = ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )

    private fun sepiaMatrix(amount: Float): ColorMatrix {
        val t = amount.coerceIn(0f, 1f)
        val inv = 1f - t
        return ColorMatrix(
            floatArrayOf(
                inv + 0.393f * t, 0.769f * t, 0.189f * t, 0f, 0f,
                0.349f * t, inv + 0.686f * t, 0.168f * t, 0f, 0f,
                0.272f * t, 0.534f * t, inv + 0.131f * t, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }

    private fun hueRotateMatrix(degrees: Float): ColorMatrix {
        val rad = degrees * (PI.toFloat() / 180f)
        val c = cos(rad)
        val s = sin(rad)
        val lumR = 0.213f
        val lumG = 0.715f
        val lumB = 0.072f
        return ColorMatrix(
            floatArrayOf(
                lumR + c * (1 - lumR) + s * (-lumR),
                lumG + c * (-lumG) + s * (-lumG),
                lumB + c * (-lumB) + s * (1 - lumB),
                0f, 0f,

                lumR + c * (-lumR) + s * 0.143f,
                lumG + c * (1 - lumG) + s * 0.140f,
                lumB + c * (-lumB) + s * (-0.283f),
                0f, 0f,

                lumR + c * (-lumR) + s * (-(1 - lumR)),
                lumG + c * (-lumG) + s * lumG,
                lumB + c * (1 - lumB) + s * lumB,
                0f, 0f,

                0f, 0f, 0f, 1f, 0f
            )
        )
    }
}
