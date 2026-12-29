package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VexDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = VexObsidian,
    primaryContainer = NeonCyanContainer,
    onPrimaryContainer = NeonCyan,
    secondary = NeonViolet,
    onSecondary = VexTextPrimary,
    secondaryContainer = NeonVioletContainer,
    onSecondaryContainer = NeonVioletBright,
    tertiary = NeonEmerald,
    onTertiary = VexObsidian,
    tertiaryContainer = NeonEmeraldContainer,
    onTertiaryContainer = NeonEmerald,
    background = VexObsidian,
    onBackground = VexTextPrimary,
    surface = VexSurface,
    onSurface = VexTextPrimary,
    surfaceVariant = VexSurfaceHigh,
    onSurfaceVariant = VexTextSecondary,
    surfaceContainerLowest = VexObsidian,
    surfaceContainerLow = VexSurfaceLow,
    surfaceContainer = VexSurface,
    surfaceContainerHigh = VexSurfaceHigh,
    surfaceContainerHighest = VexSurfaceHighest,
    outline = VexOutline,
    outlineVariant = VexOutlineBright,
    error = NeonRose,
    onError = VexTextPrimary,
    errorContainer = NeonRoseContainer,
    onErrorContainer = NeonRose,
)

private val VexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VexLinkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VexDarkColorScheme,
        typography = Typography,
        shapes = VexShapes,
        content = content
    )
}
