package com.qesduka0.panmec.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RelayColorScheme = darkColorScheme(
    primary = AccentViolet,
    onPrimary = TextPrimary,
    primaryContainer = SurfaceCard,
    onPrimaryContainer = TextPrimary,
    secondary = AccentCyan,
    onSecondary = BgBase,
    secondaryContainer = SurfaceAlt,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentMint,
    onTertiary = BgBase,
    background = BgBase,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceAlt,
    onSurfaceVariant = TextSecondary,
    outline = AccentViolet,
    outlineVariant = DisabledSurface,
    error = AccentCrimson,
    onError = TextPrimary,
    scrim = BgBase
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RelayColorScheme,
        typography = RelayTypography,
        content = content
    )
}
