package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val id: String, val label: String) {
  NIGHT("night", "Dark HUD"),
  SYSTEM("system", "Sistema"),
  PARCHMENT("parchment", "Pergaminho"),
  SEPIA("sepia", "Sépia");

  companion object {
    fun fromId(id: String?): AppThemeMode = entries.find { it.id == id } ?: NIGHT
  }
}

val LocalIsDarkReadingTheme = staticCompositionLocalOf { true }

private val DarkHudColorScheme = darkColorScheme(
  primary = HudGold,
  onPrimary = HudOnGold,
  primaryContainer = HudGoldContainer,
  onPrimaryContainer = HudOnGoldContainer,
  secondary = HudCyan,
  onSecondary = HudOnCyan,
  secondaryContainer = HudCyanContainer,
  onSecondaryContainer = HudOnCyanContainer,
  tertiary = HudEmerald,
  onTertiary = HudOnEmerald,
  tertiaryContainer = HudEmeraldContainer,
  onTertiaryContainer = HudOnEmeraldContainer,
  background = HudBg,
  onBackground = HudInk,
  surface = HudSurface,
  onSurface = HudInk,
  surfaceVariant = HudSurfaceVariant,
  onSurfaceVariant = HudInkMuted,
  surfaceContainerLow = HudSurfaceContainerLow,
  surfaceContainer = HudSurfaceContainer,
  surfaceContainerHigh = HudSurfaceContainerHigh,
  outline = HudOutline,
  outlineVariant = HudOutlineVariant,
)

private val ParchmentColorScheme = lightColorScheme(
  primary = BurgundyPrimary,
  onPrimary = BurgundyOnPrimary,
  primaryContainer = BurgundyContainer,
  onPrimaryContainer = BurgundyOnContainer,
  secondary = AntiqueGold,
  onSecondary = AntiqueGoldOn,
  secondaryContainer = AntiqueGoldContainer,
  onSecondaryContainer = AntiqueGoldOnContainer,
  tertiary = OliveTertiary,
  onTertiary = OliveOnTertiary,
  tertiaryContainer = OliveContainer,
  onTertiaryContainer = OliveOnContainer,
  background = ParchmentBg,
  onBackground = ParchmentInk,
  surface = ParchmentSurface,
  onSurface = ParchmentInk,
  surfaceVariant = ParchmentSurfaceVariant,
  onSurfaceVariant = ParchmentInkMuted,
  surfaceContainerLow = ParchmentSurfaceContainerLow,
  surfaceContainer = ParchmentSurfaceContainer,
  surfaceContainerHigh = ParchmentSurfaceContainerHigh,
  outline = ParchmentOutline,
  outlineVariant = ParchmentOutlineVariant,
)

private val SepiaColorScheme = lightColorScheme(
  primary = SepiaPrimary,
  onPrimary = SepiaOnPrimary,
  primaryContainer = SepiaPrimaryContainer,
  onPrimaryContainer = SepiaOnPrimaryContainer,
  secondary = AntiqueGold,
  onSecondary = AntiqueGoldOn,
  secondaryContainer = Color(0xFFE5D09D),
  onSecondaryContainer = AntiqueGoldOnContainer,
  tertiary = OliveTertiary,
  onTertiary = OliveOnTertiary,
  tertiaryContainer = OliveContainer,
  onTertiaryContainer = OliveOnContainer,
  background = SepiaBg,
  onBackground = SepiaInk,
  surface = SepiaSurface,
  onSurface = SepiaInk,
  surfaceVariant = SepiaSurfaceVariant,
  onSurfaceVariant = SepiaInkMuted,
  surfaceContainerLow = SepiaSurfaceContainerLow,
  surfaceContainer = SepiaSurfaceContainer,
  surfaceContainerHigh = SepiaSurfaceContainerHigh,
  outline = SepiaOutline,
  outlineVariant = SepiaOutlineVariant,
)

// Crisp chamfered modern game-menu geometry
private val GameHudShapes = Shapes(
  small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
  medium = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
  large = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp),
  extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun PalavraTheme(
  themeMode: AppThemeMode = AppThemeMode.NIGHT,
  content: @Composable () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  val isDark = when (themeMode) {
    AppThemeMode.SYSTEM -> systemDark
    AppThemeMode.NIGHT -> true
    AppThemeMode.PARCHMENT, AppThemeMode.SEPIA -> false
  }
  val colorScheme = when (themeMode) {
    AppThemeMode.SYSTEM -> if (systemDark) DarkHudColorScheme else ParchmentColorScheme
    AppThemeMode.NIGHT -> DarkHudColorScheme
    AppThemeMode.PARCHMENT -> ParchmentColorScheme
    AppThemeMode.SEPIA -> SepiaColorScheme
  }

  CompositionLocalProvider(LocalIsDarkReadingTheme provides isDark) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = GameHudShapes,
      content = content,
    )
  }
}
