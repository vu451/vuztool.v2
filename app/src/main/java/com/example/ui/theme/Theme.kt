package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VuzDarkColorScheme =
  darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianBg,
    primaryContainer = ColorTokens.CyanContainer,
    onPrimaryContainer = NeonCyan,
    secondary = ElectricPurple,
    onSecondary = TextPrimary,
    secondaryContainer = ColorTokens.PurpleContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = VuzRed,
    onTertiary = TextPrimary,
    tertiaryContainer = ColorTokens.RedContainer,
    onTertiaryContainer = TextPrimary,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
    error = RoseDanger,
    onError = TextPrimary,
  )

private object ColorTokens {
  val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0A2E38)
  val PurpleContainer = androidx.compose.ui.graphics.Color(0xFF2D1648)
  val RedContainer = androidx.compose.ui.graphics.Color(0xFF3A1219)
}

val VuzShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
  )

@Composable
fun VuzToolTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = VuzDarkColorScheme,
    typography = VuzTypography,
    shapes = VuzShapes,
    content = content,
  )
}
