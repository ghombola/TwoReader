package com.saino.twomanga.ui.theme

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val drift = if (animate) {
        val transition = rememberInfiniteTransition(label = "aurora_drift")
        val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aurora_progress"
        )
        progress
    } else {
        0f
    }

    Box(modifier = modifier.background(BgBase)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val c1 = Offset(w * (0.14f + 0.08f * drift), h * (0.08f + 0.05f * drift))
            val c2 = Offset(w * (0.86f - 0.06f * drift), h * (0.88f - 0.06f * drift))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x28A855F7), Color.Transparent),
                    center = c1,
                    radius = maxOf(w, h) * 0.55f
                ),
                center = c1,
                radius = maxOf(w, h) * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x207C3AED), Color.Transparent),
                    center = c2,
                    radius = maxOf(w, h) * 0.52f
                ),
                center = c2,
                radius = maxOf(w, h) * 0.52f
            )
        }
        content()
    }
}

fun Modifier.liquidGlass(
    shape: Shape,
    strong: Boolean = false,
    borderWidth: Dp = 1.dp
): Modifier = composed {
    val bgBrush = if (strong) {
        Brush.linearGradient(listOf(GlassStrongTop, GlassStrongBottom))
    } else {
        Brush.linearGradient(listOf(GlassTop, GlassBottom))
    }
    val edgeBrush = Brush.linearGradient(
        colors = listOf(
            Color(0x33FFFFFF),
            Color(0x14A855F7),
            Color(0x1AFFFFFF)
        )
    )
    this
        .clip(shape)
        .background(bgBrush, shape)
        .drawBehind {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x17FFFFFF),
                        Color.Transparent,
                        Color(0x0FA855F7)
                    )
                )
            )
        }
        .border(borderWidth, edgeBrush, shape)
}

fun Modifier.glassCard(
    shape: Shape,
    active: Boolean = false
): Modifier = composed {
    val bg = if (active) {
        Brush.linearGradient(listOf(Color(0x42A855F7), Color(0x297C3AED)))
    } else {
        Brush.linearGradient(listOf(Color(0x14FFFFFF), Color(0x06FFFFFF)))
    }
    val border = if (active) BorderStrong else GlassBorderSoft
    this
        .clip(shape)
        .background(bg, shape)
        .border(1.dp, border, shape)
}
