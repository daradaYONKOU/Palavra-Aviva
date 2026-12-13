package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val RajdhaniFontFamily = FontFamily(
  Font(R.font.rajdhani, FontWeight.Normal),
  Font(R.font.rajdhani, FontWeight.Medium),
  Font(R.font.rajdhani, FontWeight.SemiBold),
  Font(R.font.rajdhani, FontWeight.Bold),
)

val SpaceGroteskFontFamily = FontFamily(
  Font(R.font.space_grotesk, FontWeight.Normal),
  Font(R.font.space_grotesk, FontWeight.Medium),
  Font(R.font.space_grotesk, FontWeight.SemiBold),
  Font(R.font.space_grotesk, FontWeight.Bold),
)

val LoraFontFamily = FontFamily(
  Font(R.font.lora, FontWeight.Normal),
  Font(R.font.lora, FontWeight.Medium),
  Font(R.font.lora, FontWeight.SemiBold),
  Font(R.font.lora, FontWeight.Bold),
)

val MerriweatherFontFamily = FontFamily(
  Font(R.font.merriweather, FontWeight.Normal),
  Font(R.font.merriweather, FontWeight.Bold),
)

val PlusJakartaSansFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans, FontWeight.Normal),
  Font(R.font.plus_jakarta_sans, FontWeight.Medium),
  Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

enum class ReadingFont(val id: String, val label: String, val family: FontFamily) {
  LORA("lora", "Lora", LoraFontFamily),
  MERRIWEATHER("merriweather", "Clássica", MerriweatherFontFamily),
  SANS("sans", "HUD", SpaceGroteskFontFamily);

  companion object {
    fun fromId(id: String?): ReadingFont = entries.find { it.id == id } ?: LORA
  }
}

enum class ReadingSpacing(val id: String, val label: String, val multiplier: Float) {
  COMPACT("compact", "Compacto", 1.45f),
  NORMAL("normal", "Normal", 1.65f),
  COMFORTABLE("comfortable", "Confortável", 1.9f);

  companion object {
    fun fromId(id: String?): ReadingSpacing = entries.find { it.id == id } ?: NORMAL
  }
}

val AppTypography =
  Typography(
    displayLarge = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 38.sp,
      lineHeight = 42.sp,
      letterSpacing = 0.8.sp,
    ),
    displaySmall = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 30.sp,
      lineHeight = 34.sp,
      letterSpacing = 1.0.sp,
    ),
    headlineMedium = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 25.sp,
      lineHeight = 29.sp,
      letterSpacing = 0.6.sp,
    ),
    headlineSmall = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 21.sp,
      lineHeight = 25.sp,
      letterSpacing = 0.5.sp,
    ),
    titleLarge = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 21.sp,
      lineHeight = 24.sp,
      letterSpacing = 0.6.sp,
    ),
    titleMedium = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp,
      lineHeight = 21.sp,
      letterSpacing = 0.2.sp,
    ),
    titleSmall = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 19.sp,
      letterSpacing = 0.2.sp,
    ),
    bodyLarge = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 15.sp,
      lineHeight = 22.sp,
      letterSpacing = 0.1.sp,
    ),
    bodyMedium = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp,
    ),
    bodySmall = TextStyle(
      fontFamily = SpaceGroteskFontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 12.sp,
      lineHeight = 17.sp,
      letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 14.sp,
      lineHeight = 18.sp,
      letterSpacing = 0.9.sp,
    ),
    labelMedium = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.9.sp,
    ),
    labelSmall = TextStyle(
      fontFamily = RajdhaniFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 11.sp,
      lineHeight = 14.sp,
      letterSpacing = 1.1.sp,
    ),
  )
