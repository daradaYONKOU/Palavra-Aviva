package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- Modern Dark Game HUD (Primary Default) ---
val HudBg = Color(0xFF0A0D14)
val HudBgElevated = Color(0xFF101520)
val HudSurface = Color(0xFF0D111A)
val HudSurfaceVariant = Color(0xFF182030)
val HudSurfaceContainerLow = Color(0xFF121824)
val HudSurfaceContainer = Color(0xFF161E2C)
val HudSurfaceContainerHigh = Color(0xFF1D2738)
val HudInk = Color(0xFFF3F6FB)
val HudInkMuted = Color(0xFF93A1B8)
val HudOutline = Color(0xFF33425A)
val HudOutlineVariant = Color(0xFF232F43)

val HudGold = Color(0xFFF0BC5E)
val HudOnGold = Color(0xFF191103)
val HudGoldContainer = Color(0xFF2E2514)
val HudOnGoldContainer = Color(0xFFF8DFA4)

val HudCyan = Color(0xFF4CC9F0)
val HudOnCyan = Color(0xFF031B26)
val HudCyanContainer = Color(0xFF102A38)
val HudOnCyanContainer = Color(0xFFA7E7FA)

val HudEmerald = Color(0xFF4ADE80)
val HudOnEmerald = Color(0xFF052211)
val HudEmeraldContainer = Color(0xFF123020)
val HudOnEmeraldContainer = Color(0xFFBBF7D0)

// --- Pergaminho (Optional Light Reader Mode) ---
val ParchmentBg = Color(0xFFFAF6EE)
val ParchmentSurface = Color(0xFFFAF6EE)
val ParchmentSurfaceVariant = Color(0xFFF0E9DB)
val ParchmentSurfaceContainerLow = Color(0xFFF5F0E6)
val ParchmentSurfaceContainer = Color(0xFFEEE6D7)
val ParchmentSurfaceContainerHigh = Color(0xFFE7DECD)
val ParchmentInk = Color(0xFF1F1916)
val ParchmentInkMuted = Color(0xFF6B5F54)
val ParchmentOutline = Color(0xFFD5C8B5)
val ParchmentOutlineVariant = Color(0xFFE5DAC8)

val BurgundyPrimary = Color(0xFF6B2426)
val BurgundyOnPrimary = Color(0xFFFFF8F2)
val BurgundyContainer = Color(0xFFF3DDD9)
val BurgundyOnContainer = Color(0xFF3E1113)

val AntiqueGold = Color(0xFF9C7222)
val AntiqueGoldOn = Color(0xFFFFFFFF)
val AntiqueGoldContainer = Color(0xFFF4E6C5)
val AntiqueGoldOnContainer = Color(0xFF332305)

val OliveTertiary = Color(0xFF4F6248)
val OliveOnTertiary = Color(0xFFFFFFFF)
val OliveContainer = Color(0xFFDDE6D8)
val OliveOnContainer = Color(0xFF172414)

// --- Sépia (Optional Warm Aged Paper Mode) ---
val SepiaBg = Color(0xFFF2E5CC)
val SepiaSurface = Color(0xFFF2E5CC)
val SepiaSurfaceVariant = Color(0xFFE5D5B6)
val SepiaSurfaceContainerLow = Color(0xFFEDE0C5)
val SepiaSurfaceContainer = Color(0xFFE4D3B2)
val SepiaSurfaceContainerHigh = Color(0xFFDCC9A5)
val SepiaInk = Color(0xFF362617)
val SepiaInkMuted = Color(0xFF6F563E)
val SepiaOutline = Color(0xFFC4AC89)
val SepiaOutlineVariant = Color(0xFFD6C2A2)

val SepiaPrimary = Color(0xFF7A3A1E)
val SepiaOnPrimary = Color(0xFFFFF6EB)
val SepiaPrimaryContainer = Color(0xFFECCDBB)
val SepiaOnPrimaryContainer = Color(0xFF3D1A0B)

// --- Manuscript Verse Highlight Colors (Tuned for crisp Dark & Light legibility) ---
enum class HighlightColor(
  val id: String,
  val label: String,
  val lightColor: Color,
  val darkColor: Color,
  val swatchColor: Color,
) {
  AMBER(
    id = "amber",
    label = "Ouro",
    lightColor = Color(0xFFF7E4AE),
    darkColor = Color(0xFF423212),
    swatchColor = Color(0xFFF0BC5E),
  ),
  SAGE(
    id = "sage",
    label = "Esmeralda",
    lightColor = Color(0xFFD7E8C9),
    darkColor = Color(0xFF133626),
    swatchColor = Color(0xFF4ADE80),
  ),
  SKY(
    id = "sky",
    label = "Ciano",
    lightColor = Color(0xFFCFE2F0),
    darkColor = Color(0xFF103247),
    swatchColor = Color(0xFF4CC9F0),
  ),
  ROSE(
    id = "rose",
    label = "Carmim",
    lightColor = Color(0xFFF2D2D0),
    darkColor = Color(0xFF461D24),
    swatchColor = Color(0xFFF47280),
  ),
  LAVENDER(
    id = "lavender",
    label = "Ametista",
    lightColor = Color(0xFFE0D4EE),
    darkColor = Color(0xFF2B1F47),
    swatchColor = Color(0xFFA78BFA),
  );

  companion object {
    fun fromId(id: String?): HighlightColor? = entries.find { it.id == id }
  }
}
