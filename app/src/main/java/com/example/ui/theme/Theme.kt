package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode

val LocalIsDarkTheme = compositionLocalOf { true }

private val Z9fohStudioColorScheme =
  darkColorScheme(
    primary = ElectricCrimson,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonGlowContainer,
    onPrimaryContainer = TextPrimary,
    secondary = AmberGold,
    onSecondary = MidnightBg,
    secondaryContainer = MidnightCardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = CyanSport,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextSecondary,
    outline = GlassStroke,
    error = ElectricCrimson,
    onError = TextPrimary,
  )

private val Z9fohLightColorScheme =
  lightColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410004),
    secondary = AmberGold,
    onSecondary = Color(0xFF111322),
    secondaryContainer = Color(0xFFE2E6F2),
    onSecondaryContainer = Color(0xFF111322),
    tertiary = Color(0xFF0077C2),
    background = Color(0xFFF3F4FA),
    onBackground = Color(0xFF111322),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111322),
    surfaceVariant = Color(0xFFE9ECF5),
    onSurfaceVariant = Color(0xFF565B73),
    outline = Color(0xFFD5D9E6),
    error = Color(0xFFD32F2F),
    onError = Color.White,
  )

private val Z9fohShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun Z9fohTvTheme(
  themeMode: AppThemeMode = AppThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark =
    when (themeMode) {
      AppThemeMode.DARK -> true
      AppThemeMode.LIGHT -> false
      AppThemeMode.SYSTEM -> systemDark
    }
  CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
    MaterialTheme(
      colorScheme = if (isDark) Z9fohStudioColorScheme else Z9fohLightColorScheme,
      typography = Z9fohTypography,
      shapes = Z9fohShapes,
      content = content,
    )
  }
}
