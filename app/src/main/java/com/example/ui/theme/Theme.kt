package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KasirLightColorScheme = lightColorScheme(
  primary = DashboardPrimary,
  onPrimary = Color.White,
  primaryContainer = DashboardContainer,
  onPrimaryContainer = DashboardOnContainer,
  secondary = Color(0xFF00796B),
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE0F2F1),
  onSecondaryContainer = Color(0xFF00382E),
  tertiary = Color(0xFFB8255F),
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFFCE4EC),
  onTertiaryContainer = Color(0xFF6A0A3B),
  background = SurfaceCanvas,
  onBackground = SlateInk,
  surface = SurfaceCard,
  onSurface = SlateInk,
  surfaceVariant = SurfaceVariantSoft,
  onSurfaceVariant = SlateMuted,
  outline = OutlineHairline,
  error = SemanticDanger,
  onError = Color.White,
  errorContainer = SemanticDangerBg,
  onErrorContainer = SemanticDanger,
)

val KasirShapes = Shapes(
  small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
  medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
  large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
  extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
)

@Composable
fun Kasir3UsahaTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = KasirLightColorScheme,
    typography = KasirTypography,
    shapes = KasirShapes,
    content = content,
  )
}
