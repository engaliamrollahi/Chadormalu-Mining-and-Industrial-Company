package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt

// Core Brand & Industrial Palette Tokens (preserved for full backward compatibility)
val DeepNavy = Color(0xFF0E1E2B)
val SlateSteel = Color(0xFF15293A)
val CobaltAccent = Color(0xFF1D4E89)
val IndustrialCyan = Color(0xFF2EA8E0)
val IndustrialDeepBlue = Color(0xFF0F3556)

val ChadormaluAmber = Color(0xFFE5A93B)
val MoltenGold = Color(0xFFF5B731)
val SolarSunGold = Color(0xFFEAB308)
val IronTerracotta = Color(0xFFB85435)
val EmeraldEco = Color(0xFF27B36A)

// Royal Turquoise & Walnut Accent Tokens
val RoyalTurquoise = Color(0xFF0D9488)
val RoyalWood = Color(0xFF5D3A24)
val EspressoCaramel = Color(0xFF8C5327)

// Light Theme Tokens
val LightBackground = Color(0xFFF3F6FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE7EEF6)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)

// Dark Theme Tokens
val DarkBackground = Color(0xFF0D1D2A)
val DarkSurface = Color(0xFF132636)
val DarkSurfaceVariant = Color(0xFF1B3347)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF9CB0C4)
val DarkOutline = Color(0xFF2A475F)

fun parseHexColorOrDefault(hex: String, fallback: Color): Color {
  val cleaned = hex.trim().let { if (it.startsWith("#")) it else "#$it" }
  return runCatching {
    if (cleaned.length == 7 || cleaned.length == 9) Color(cleaned.toColorInt()) else fallback
  }.getOrDefault(fallback)
}

fun Color.toHexRgb(): String {
  val r = (red * 255).toInt().coerceIn(0, 255)
  val g = (green * 255).toInt().coerceIn(0, 255)
  val b = (blue * 255).toInt().coerceIn(0, 255)
  return String.format("#%02X%02X%02X", r, g, b)
}
