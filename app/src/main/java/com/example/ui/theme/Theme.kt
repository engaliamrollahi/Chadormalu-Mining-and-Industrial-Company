package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AnimationLevel
import com.example.data.AppColorPalette
import com.example.data.AppFontChoice
import com.example.data.AppSpeedPreset
import com.example.data.CardCornerStyle
import com.example.data.CardFrameStyle
import com.example.data.GraphicsQuality
import com.example.data.WeatherEnvironmentMode
import com.example.graphics.GraphicsQualityLevel

data class AppVisualConfig(
  val palette: AppColorPalette = AppColorPalette.CHADORMALU_IDENTITY,
  val primaryAccent: Color = CobaltAccent,
  val secondaryAccent: Color = ChadormaluAmber,
  val cornerRadius: Dp = 18.dp,
  val cornerStyle: CardCornerStyle = CardCornerStyle.STANDARD,
  val frameStyle: CardFrameStyle = CardFrameStyle.QUIZ_BLUE,
  val weatherMode: WeatherEnvironmentMode = WeatherEnvironmentMode.OFF,
  val tiles3dEnabled: Boolean = true,
  val speedPreset: AppSpeedPreset = AppSpeedPreset.TURBO,
  val animationLevel: AnimationLevel = AnimationLevel.FULL,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
  val graphicsQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  val batterySaver: Boolean = false,
  val hapticsEnabled: Boolean = true,
  val isDarkTheme: Boolean = true,
) {
  val effectiveDurationScale: Float
    get() =
      when {
        batterySaver -> 0f
        animationLevel == AnimationLevel.OFF -> 0f
        animationLevel == AnimationLevel.REDUCED -> speedPreset.durationScale * 0.45f
        else -> speedPreset.durationScale
      }

  fun scaledDuration(baseMs: Int): Int = (baseMs * effectiveDurationScale).toInt().coerceAtLeast(0)

  fun resolvedCardContainer(defaultSurface: Color): Color =
    when (frameStyle) {
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFF103774) else Color.White
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFF0E4466) else Color(0xFFF0F9FF)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFF0A1931) else Color(0xFFFFFBEB)
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color(0xFF1D3554).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.92f)
      CardFrameStyle.THEME_MATCH -> defaultSurface
    }

  fun resolvedCardBorder(accentColor: Color): Color =
    when (frameStyle) {
      CardFrameStyle.QUIZ_BLUE ->
        if (isDarkTheme) Color(0xFF3B82F6).copy(alpha = 0.72f) else Color(0xFF2563EB).copy(alpha = 0.35f)
      CardFrameStyle.SKY_BLUE ->
        if (isDarkTheme) Color(0xFF38BDF8).copy(alpha = 0.72f) else Color(0xFF0284C7).copy(alpha = 0.38f)
      CardFrameStyle.NAVY_GOLD ->
        if (isDarkTheme) Color(0xFFFBBF24).copy(alpha = 0.78f) else Color(0xFFD97706).copy(alpha = 0.45f)
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color.White.copy(alpha = 0.34f) else Color(0xFFCBD5E1)
      CardFrameStyle.THEME_MATCH -> accentColor.copy(alpha = 0.42f)
    }

  fun resolvedCardContentColor(defaultOnSurface: Color): Color =
    when (frameStyle) {
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color.White else Color(0xFF0F172A)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color.White else Color(0xFF0F172A)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color.White else Color(0xFF0B2545)
      CardFrameStyle.LIGHT_GLASS -> if (isDarkTheme) Color.White else Color(0xFF0F172A)
      CardFrameStyle.THEME_MATCH -> defaultOnSurface
    }

  fun resolvedCardSubtextColor(defaultVariant: Color): Color =
    when (frameStyle) {
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFFE0ECFF) else Color(0xFF475569)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFF5C4012)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFFE0F2FE) else Color(0xFF1E3A5F)
      CardFrameStyle.LIGHT_GLASS -> if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155)
      CardFrameStyle.THEME_MATCH -> defaultVariant
    }

  fun resolvedBottomLipColor(): Color =
    when (frameStyle) {
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFF071F48) else Color(0xFFBFDBFE)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFF06263B) else Color(0xFF7DD3FC)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFFB45309) else Color(0xFFFCD34D)
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color(0xFF0F172A).copy(alpha = 0.35f) else Color(0xFFCBD5E1).copy(alpha = 0.7f)
      CardFrameStyle.THEME_MATCH ->
        if (isDarkTheme) RoyalWood.copy(alpha = 0.48f) else Color(0xFFCBD5E1).copy(alpha = 0.65f)
    }

  fun resolvedActionColor(accentColor: Color): Color =
    when {
      isDarkTheme && (frameStyle == CardFrameStyle.QUIZ_BLUE || frameStyle == CardFrameStyle.NAVY_GOLD) ->
        Color(0xFFFBBF24)
      !isDarkTheme && frameStyle == CardFrameStyle.QUIZ_BLUE -> Color(0xFF1D4ED8)
      !isDarkTheme && frameStyle == CardFrameStyle.NAVY_GOLD -> Color(0xFFB45309)
      else -> accentColor
    }
}

val LocalAppVisualConfig = compositionLocalOf { AppVisualConfig() }

@Composable
fun adaptiveColor(dark: Color, light: Color): Color =
  if (LocalAppVisualConfig.current.isDarkTheme) dark else light

fun buildShapes(style: CardCornerStyle): Shapes {
  val base = style.cornerDp.dp
  return Shapes(
    extraSmall = RoundedCornerShape((base - 8.dp).coerceAtLeast(4.dp)),
    small = RoundedCornerShape((base - 4.dp).coerceAtLeast(6.dp)),
    medium = RoundedCornerShape(base),
    large = RoundedCornerShape((base + 4.dp).coerceAtMost(32.dp)),
    extraLarge = RoundedCornerShape((base + 8.dp).coerceAtMost(36.dp)),
  )
}

private fun buildDynamicScheme(
  darkTheme: Boolean,
  primary: Color,
  secondary: Color,
  tertiary: Color,
): ColorScheme {
  return if (darkTheme) {
    val bg = lerp(DarkBackground, primary, 0.08f)
    val surface = lerp(DarkSurface, primary, 0.07f)
    val surfaceVariant = lerp(DarkSurfaceVariant, primary, 0.12f)
    darkColorScheme(
      primary = lerp(primary, Color.White, 0.18f),
      onPrimary = Color(0xFF041418),
      primaryContainer = lerp(surfaceVariant, primary, 0.35f),
      onPrimaryContainer = Color(0xFFE0F7FA),
      secondary = lerp(secondary, Color.White, 0.12f),
      onSecondary = Color(0xFF221203),
      secondaryContainer = lerp(Color(0xFF2B1C10), secondary, 0.30f),
      onSecondaryContainer = Color(0xFFFFE7CE),
      tertiary = tertiary,
      background = bg,
      onBackground = DarkOnSurface,
      surface = surface,
      onSurface = DarkOnSurface,
      surfaceVariant = surfaceVariant,
      onSurfaceVariant = DarkOnSurfaceVariant,
      outline = lerp(DarkOutline, primary, 0.25f),
    )
  } else {
    val bg = lerp(LightBackground, primary, 0.04f)
    val surfaceVariant = lerp(LightSurfaceVariant, primary, 0.07f)
    lightColorScheme(
      primary = primary,
      onPrimary = Color.White,
      primaryContainer = lerp(Color.White, primary, 0.18f),
      onPrimaryContainer = lerp(Color.Black, primary, 0.65f),
      secondary = secondary,
      onSecondary = Color.White,
      secondaryContainer = lerp(Color.White, secondary, 0.22f),
      onSecondaryContainer = lerp(Color.Black, secondary, 0.70f),
      tertiary = tertiary,
      background = bg,
      onBackground = LightOnSurface,
      surface = LightSurface,
      onSurface = LightOnSurface,
      surfaceVariant = surfaceVariant,
      onSurfaceVariant = LightOnSurfaceVariant,
      outline = lerp(LightOutline, primary, 0.20f),
    )
  }
}

val ChadormaluShapes = buildShapes(CardCornerStyle.STANDARD)

@Composable
fun ChadormaluTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  palette: AppColorPalette = AppColorPalette.CHADORMALU_IDENTITY,
  customPrimaryHex: String = "#1D5B8C",
  customSecondaryHex: String = "#E5A93B",
  fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
  customFontPath: String = "",
  cornerStyle: CardCornerStyle = CardCornerStyle.STANDARD,
  frameStyle: CardFrameStyle = CardFrameStyle.QUIZ_BLUE,
  weatherMode: WeatherEnvironmentMode = WeatherEnvironmentMode.OFF,
  tiles3dEnabled: Boolean = true,
  speedPreset: AppSpeedPreset = AppSpeedPreset.TURBO,
  animationLevel: AnimationLevel = AnimationLevel.FULL,
  graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
  graphicsQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.fromLegacyGraphicsQuality(graphicsQuality),
  batterySaver: Boolean = false,
  hapticsEnabled: Boolean = true,
  content: @Composable () -> Unit,
) {
  val primaryColor =
    remember(palette, customPrimaryHex) {
      if (palette == AppColorPalette.CUSTOM) {
        parseHexColorOrDefault(customPrimaryHex, RoyalTurquoise)
      } else {
        parseHexColorOrDefault(palette.primaryHex, RoyalTurquoise)
      }
    }

  val secondaryColor =
    remember(palette, customSecondaryHex) {
      if (palette == AppColorPalette.CUSTOM) {
        parseHexColorOrDefault(customSecondaryHex, ChadormaluAmber)
      } else {
        parseHexColorOrDefault(palette.secondaryHex, ChadormaluAmber)
      }
    }

  val tertiaryColor =
    remember(palette, primaryColor) {
      if (palette == AppColorPalette.CUSTOM) primaryColor else parseHexColorOrDefault(palette.accentHex, IndustrialCyan)
    }

  val colorScheme =
    remember(darkTheme, primaryColor, secondaryColor, tertiaryColor) {
      buildDynamicScheme(darkTheme, primaryColor, secondaryColor, tertiaryColor)
    }

  val typography =
    remember(fontChoice, customFontPath) {
      buildAppTypography(resolveFontFamily(fontChoice, customFontPath))
    }

  val shapes = remember(cornerStyle) { buildShapes(cornerStyle) }

  val visualConfig =
    remember(
      darkTheme,
      palette,
      primaryColor,
      secondaryColor,
      cornerStyle,
      frameStyle,
      weatherMode,
      tiles3dEnabled,
      speedPreset,
      animationLevel,
      graphicsQuality,
      graphicsQualityLevel,
      batterySaver,
      hapticsEnabled,
    ) {
      AppVisualConfig(
        palette = palette,
        primaryAccent = primaryColor,
        secondaryAccent = secondaryColor,
        cornerRadius = cornerStyle.cornerDp.dp,
        cornerStyle = cornerStyle,
        frameStyle = frameStyle,
        weatherMode = weatherMode,
        tiles3dEnabled = tiles3dEnabled,
        speedPreset = speedPreset,
        animationLevel = animationLevel,
        graphicsQuality = graphicsQualityLevel.toLegacyGraphicsQuality(),
        graphicsQualityLevel = graphicsQualityLevel,
        batterySaver = batterySaver,
        hapticsEnabled = hapticsEnabled,
        isDarkTheme = darkTheme,
      )
    }

  CompositionLocalProvider(LocalAppVisualConfig provides visualConfig) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = shapes,
      content = content,
    )
  }
}
