package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val PrivacyLightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = PureWhite,
    primaryContainer = IceContainer,
    onPrimaryContainer = DeepNavy,
    secondary = LuminousCyan,
    onSecondary = DeepNavy,
    secondaryContainer = IceSurface,
    onSecondaryContainer = DeepNavy,
    tertiary = SkyPrimaryDark,
    onTertiary = PureWhite,
    background = SnowBackground,
    onBackground = DeepNavy,
    surface = PureWhite,
    onSurface = DeepNavy,
    surfaceVariant = IceSurface,
    onSurfaceVariant = SlateBlue,
    outline = GlacierBorder,
    outlineVariant = SoftSkyGlow,
    error = AlertRed,
    onError = PureWhite
)

val PrivacyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PrivacyDisplayTheme(
    content: @Composable () -> Unit
) {
    // Strictly honors the requested White & Light Blue aesthetic
    MaterialTheme(
        colorScheme = PrivacyLightColorScheme,
        typography = AppTypography,
        shapes = PrivacyShapes,
        content = content
    )
}
