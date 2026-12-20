package com.example.ablafahida.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val LightColorScheme = lightColorScheme(
  primary = Terracotta,
  onPrimary = Color.White,
  primaryContainer = TerracottaLight,
  onPrimaryContainer = TerracottaDark,
  secondary = OliveGreen,
  onSecondary = Color.White,
  secondaryContainer = OliveLight,
  onSecondaryContainer = OliveGreen,
  tertiary = SaffronGold,
  onTertiary = Color.White,
  tertiaryContainer = SaffronLight,
  onTertiaryContainer = EspressoInk,
  background = WarmCream,
  onBackground = EspressoInk,
  surface = SurfaceWhite,
  onSurface = EspressoInk,
  surfaceVariant = SoftSand,
  onSurfaceVariant = WarmMuted,
  outline = SoftBorder,
  error = ErrorRed,
  errorContainer = ErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
  primary = TerracottaDarkTheme,
  onPrimary = DarkBg,
  primaryContainer = TerracottaDark,
  onPrimaryContainer = TerracottaLight,
  secondary = OliveDarkTheme,
  onSecondary = DarkBg,
  secondaryContainer = Color(0xFF1F4A2B),
  onSecondaryContainer = OliveLight,
  tertiary = SaffronGold,
  onTertiary = DarkBg,
  background = DarkBg,
  onBackground = Color(0xFFF7EFE9),
  surface = DarkSurface,
  onSurface = Color(0xFFF7EFE9),
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = Color(0xFFCBBDB4),
  outline = Color(0xFF4B3B33),
)

@Composable
fun AblaFahidaTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  // Force Arabic RTL layout across the entire application
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AblaTypography,
      content = content,
    )
  }
}
