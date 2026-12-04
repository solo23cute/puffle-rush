package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PuffleColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = CyanOn,
    primaryContainer = AuroraSurfaceHigh,
    onPrimaryContainer = TextPrimary,
    secondary = CoralPop,
    onSecondary = CoralOn,
    secondaryContainer = SecondaryContainerBg,
    onSecondaryContainer = TextPrimary,
    tertiary = MintGlow,
    onTertiary = TertiaryOn,
    tertiaryContainer = TertiaryContainerBg,
    onTertiaryContainer = TextPrimary,
    background = AuroraDeepBg,
    onBackground = TextPrimary,
    surface = AuroraSurface,
    onSurface = TextPrimary,
    surfaceVariant = AuroraSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = AuroraSurfaceHigh,
    outline = OutlineSubtle
)

private val PuffleShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PuffleRushTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PuffleColorScheme,
        typography = PuffleTypography,
        shapes = PuffleShapes,
        content = content
    )
}
