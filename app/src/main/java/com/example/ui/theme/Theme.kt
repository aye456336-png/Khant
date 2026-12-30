package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class KillerBossColors(
  val isDark: Boolean,
  val cardSurface: Color,
  val cardAltSurface: Color,
  val bannerStart: Color,
  val bannerEnd: Color,
  val border: Color,
  val divider: Color,
  val consoleBg: Color,
  val consoleSurface: Color,
  val consoleBorder: Color,
  val consoleText: Color,
  val consoleTextMuted: Color,
  val neonRed: Color,
  val neonPurple: Color,
  val neonPurpleLight: Color,
  val neonGreen: Color,
  val neonBlue: Color,
  val neonAmber: Color,
  val neonGold: Color,
  val winTint: Color,
  val lossTint: Color,
  val timerTint: Color,
)

private val LightExtraColors =
  KillerBossColors(
    isDark = false,
    cardSurface = LightCard,
    cardAltSurface = Color(0xFFFFFFFF),
    bannerStart = LightBanner,
    bannerEnd = LightBannerAlt,
    border = LightBorder,
    divider = LightDivider,
    consoleBg = ConsoleBackground,
    consoleSurface = ConsoleSurface,
    consoleBorder = ConsoleBorder,
    consoleText = ConsoleTextPrimary,
    consoleTextMuted = ConsoleTextSecondary,
    neonRed = NeonRed,
    neonPurple = NeonPurple,
    neonPurpleLight = NeonPurpleLight,
    neonGreen = NeonGreen,
    neonBlue = NeonBlue,
    neonAmber = NeonAmber,
    neonGold = NeonGold,
    winTint = WinBgTint,
    lossTint = LossBgTint,
    timerTint = TimerBgTint,
  )

private val DarkExtraColors =
  KillerBossColors(
    isDark = true,
    cardSurface = DarkCard,
    cardAltSurface = Color(0xFF172236),
    bannerStart = Color(0xFF1E293B),
    bannerEnd = Color(0xFF0F172A),
    border = DarkBorder,
    divider = Color(0xFF1E293B),
    consoleBg = Color(0xFF070C17),
    consoleSurface = Color(0xFF111827),
    consoleBorder = Color(0xFF334155),
    consoleText = ConsoleTextPrimary,
    consoleTextMuted = ConsoleTextMuted,
    neonRed = Color(0xFFEF4444),
    neonPurple = Color(0xFFA855F7),
    neonPurpleLight = NeonPurpleLight,
    neonGreen = Color(0xFF10B981),
    neonBlue = Color(0xFF3B82F6),
    neonAmber = Color(0xFFF59E0B),
    neonGold = Color(0xFFFBBF24),
    winTint = Color(0x3310B981),
    lossTint = Color(0x33EF4444),
    timerTint = Color(0x26EF4444),
  )

val LocalKillerBossColors = staticCompositionLocalOf { LightExtraColors }

private val AppLightColorScheme =
  lightColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E8FF),
    onPrimaryContainer = Color(0xFF581C87),
    secondary = NeonRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEE2E2),
    onSecondaryContainer = Color(0xFF7F1D1D),
    tertiary = NeonBlue,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBanner,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightDivider,
  )

private val AppDarkColorScheme =
  darkColorScheme(
    primary = Color(0xFFA855F7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B0764),
    onPrimaryContainer = Color(0xFFE9D5FF),
    secondary = Color(0xFFEF4444),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF7F1D1D),
    onSecondaryContainer = Color(0xFFFECACA),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkBanner,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1E293B),
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun KillerBossTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme
  val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

  CompositionLocalProvider(LocalKillerBossColors provides extraColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}

object KillerBossTokens {
  val colors: KillerBossColors
    @Composable get() = LocalKillerBossColors.current
}
