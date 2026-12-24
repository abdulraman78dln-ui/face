package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PhotoMotionDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = TextPrimary,
    primaryContainer = DeepViolet,
    onPrimaryContainer = SoftViolet,
    secondary = LuminousBlue,
    onSecondary = TextPrimary,
    secondaryContainer = Color(0xFF172B54),
    onSecondaryContainer = SoftBlue,
    tertiary = CyanGlint,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = ObsidianSurfaceHighest,
    surfaceContainerHighest = Color(0xFF283053),
    outline = GlassBorder,
    outlineVariant = Color(0xFF1E2540),
    error = RoseError,
    onError = TextPrimary,
    errorContainer = Color(0xFF451222),
    onErrorContainer = Color(0xFFFECDD3)
)

private fun Color(value: Long) = androidx.compose.ui.graphics.Color(value)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PhotoMotionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PhotoMotionDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
