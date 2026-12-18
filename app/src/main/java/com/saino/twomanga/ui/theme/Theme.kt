package com.saino.twomanga.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val TwoMangaDarkColorScheme = darkColorScheme(
    primary = Accent500,
    onPrimary = Color.White,
    primaryContainer = Accent800,
    onPrimaryContainer = Accent100,
    secondary = Accent400,
    onSecondary = BgBase,
    secondaryContainer = BgElevated,
    onSecondaryContainer = Accent200,
    tertiary = Accent300,
    onTertiary = BgBase,
    background = BgBase,
    onBackground = TextPrimary,
    surface = BgSurface,
    onSurface = TextPrimary,
    surfaceVariant = BgElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderMedium,
    outlineVariant = BorderSubtle,
    error = DangerRed,
    onError = BgBase
)

@Composable
fun TwoMangaTheme(
    rtl: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        MaterialTheme(
            colorScheme = TwoMangaDarkColorScheme,
            typography = TwoMangaTypography,
            content = content
        )
    }
}
