package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = Color.White,
    primaryContainer = ClinicalTealSoft,
    onPrimaryContainer = ClinicalTealDark,
    secondary = ClinicalSky,
    onSecondary = Color.White,
    secondaryContainer = ClinicalSkySoft,
    onSecondaryContainer = SlateInk,
    tertiary = EmeraldAvailable,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDeep,
    error = CrimsonEmergency,
    onError = Color.White,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonDeep,
    background = ClinicalBackground,
    onBackground = SlateInk,
    surface = ClinicalSurface,
    onSurface = SlateInk,
    surfaceVariant = ClinicalSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = ClinicalBorder,
    outlineVariant = ClinicalBorder,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkClinicalTeal,
    onPrimary = Color(0xFF002022),
    primaryContainer = DarkClinicalTealSoft,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = DarkClinicalBackground,
    onBackground = DarkSlateInk,
    surface = DarkClinicalSurface,
    onSurface = DarkSlateInk,
    surfaceVariant = DarkClinicalSurfaceVariant,
    onSurfaceVariant = DarkSlateMuted,
    outline = Color(0xFF2B414B),
    outlineVariant = Color(0xFF23363F),
  )

val CarePulseShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun CarePulseTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = CarePulseTypography,
    shapes = CarePulseShapes,
    content = content,
  )
}
