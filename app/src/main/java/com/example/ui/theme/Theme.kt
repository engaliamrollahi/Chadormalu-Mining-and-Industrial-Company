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
  val frameStyle: CardFrameStyle = CardFrameStyle.LIGHT_GLASS,
  val weatherMode: WeatherEnvironmentMode = WeatherEnvironmentMode.OFF,
  val tiles3dEnabled: Boolean = true,
  val speedPreset: AppSpeedPreset = AppSpeedPreset.TURBO,
  val animationLevel: AnimationLevel = AnimationLevel.FULL,
  val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
  val graphicsQualityLevel: GraphicsQualityLevel = GraphicsQualityLevel.HIGH,
  val batterySaver: Boolean = false,
  val hapticsEnabled: Boolean = true,
  val isDarkTheme: Boolean = true,
  val highContrast: Boolean = false,
) {
  val effectiveDurationScale: Float
    get() =
      when {
        batterySaver -> 0f
        animationLevel == AnimationLevel.OFF -> 0f
        animationLevel == AnimationLevel.REDUCED -> speedPreset.durationScale * 0.45f
        else -> speedPreset.durationScale
      }

  val resolvedCardBorderWidth: Dp
    get() = if (highContrast) 2.dp else 1.dp

  fun scaledDuration(baseMs: Int): Int = (baseMs * effectiveDurationScale).toInt().coerceAtLeast(0)

  fun resolvedCardContainer(defaultSurface: Color): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFF0A0A0A) else Color(0xFFFFFFFF)
    }
    return when (frameStyle) {
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color(0xFF0F1E33).copy(alpha = 0.88f) else Color.White
      CardFrameStyle.QUIZ_BLUE ->
        if (isDarkTheme) Color(0xFF103774) else Color(0xFFEAF3FF)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFF0C3E5E) else Color(0xFFEDF8FF)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFF0A1931) else Color(0xFFFFFBEB)
      CardFrameStyle.THEME_MATCH -> defaultSurface
    }
  }

  fun resolvedCardBorder(accentColor: Color): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFFFFD600) else Color(0xFF0033CC)
    }
    return when (frameStyle) {
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color.White.copy(alpha = 0.24f) else Color(0xFF94A3B8)
      CardFrameStyle.QUIZ_BLUE ->
        if (isDarkTheme) Color(0xFF60A5FA).copy(alpha = 0.82f) else Color(0xFF1D4ED8).copy(alpha = 0.58f)
      CardFrameStyle.SKY_BLUE ->
        if (isDarkTheme) Color(0xFF38BDF8).copy(alpha = 0.80f) else Color(0xFF0369A1).copy(alpha = 0.45f)
      CardFrameStyle.NAVY_GOLD ->
        if (isDarkTheme) Color(0xFFFBBF24).copy(alpha = 0.88f) else Color(0xFFB45309).copy(alpha = 0.52f)
      CardFrameStyle.THEME_MATCH -> accentColor.copy(alpha = if (isDarkTheme) 0.56f else 0.48f)
    }
  }

  fun resolvedCardContentColor(defaultOnSurface: Color): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF000000)
    }
    return when (frameStyle) {
      CardFrameStyle.LIGHT_GLASS -> if (isDarkTheme) Color(0xFFF8FAFC) else Color(0xFF0F172A)
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF0F172A)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF111827)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFFFFFFFF) else Color(0xFF082032)
      CardFrameStyle.THEME_MATCH -> if (isDarkTheme) Color(0xFFF8FAFC) else defaultOnSurface
    }
  }

  fun resolvedCardSubtextColor(defaultVariant: Color): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFFFFE57F) else Color(0xFF111827)
    }
    return when (frameStyle) {
      CardFrameStyle.LIGHT_GLASS -> if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFFEAF2FF) else Color(0xFF1E3A8A)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFFFEF08A) else Color(0xFF451A03)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFFE0F2FE) else Color(0xFF0C4A6E)
      CardFrameStyle.THEME_MATCH -> if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155)
    }
  }

  fun resolvedBottomLipColor(): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFFFFD600) else Color(0xFF0033CC)
    }
    return when (frameStyle) {
      CardFrameStyle.LIGHT_GLASS ->
        if (isDarkTheme) Color.White.copy(alpha = 0.18f) else Color(0xFF94A3B8).copy(alpha = 0.72f)
      CardFrameStyle.QUIZ_BLUE -> if (isDarkTheme) Color(0xFF071F48) else Color(0xFF60A5FA)
      CardFrameStyle.SKY_BLUE -> if (isDarkTheme) Color(0xFF06263B) else Color(0xFF38BDF8)
      CardFrameStyle.NAVY_GOLD -> if (isDarkTheme) Color(0xFFB45309) else Color(0xFFF59E0B)
      CardFrameStyle.THEME_MATCH ->
        if (isDarkTheme) RoyalWood.copy(alpha = 0.56f) else Color(0xFF94A3B8).copy(alpha = 0.68f)
    }
  }

  fun resolvedActionColor(accentColor: Color): Color {
    if (highContrast) {
      return if (isDarkTheme) Color(0xFFFFD600) else Color(0xFF0033CC)
    }
    return when {
      isDarkTheme && (frameStyle == CardFrameStyle.QUIZ_BLUE || frameStyle == CardFrameStyle.NAVY_GOLD) ->
        Color(0xFFFCD34D)
      !isDarkTheme && frameStyle == CardFrameStyle.QUIZ_BLUE -> Color(0xFF1D4ED8)
      !isDarkTheme && frameStyle == CardFrameStyle.NAVY_GOLD -> Color(0xFF92400E)
      !isDarkTheme && frameStyle == CardFrameStyle.SKY_BLUE -> Color(0xFF0369A1)
      isDarkTheme -> lerp(accentColor, Color.White, 0.24f)
      else -> lerp(accentColor, Color.Black, 0.12f)
    }
  }
}

val LocalAppVisualConfig = compositionLocalOf { AppVisualConfig() }

@Composable
fun adaptiveColor(dark: Color, light: Color): Color {
  val visual = LocalAppVisualConfig.current
  return when {
    visual.highContrast && visual.isDarkTheme -> Color.White
    visual.highContrast && !visual.isDarkTheme -> Color.Black
    visual.isDarkTheme -> dark
    else -> light
  }
}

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
  highContrast: Boolean,
  primary: Color,
  secondary: Color,
  tertiary: Color,
): ColorScheme {
  if (highContrast) {
    return if (darkTheme) {
      darkColorScheme(
        primary = Color(0xFFFFD600),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF1A1A00),
        onPrimaryContainer = Color(0xFFFFF59D),
        secondary = Color(0xFF00E5FF),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF002029),
        onSecondaryContainer = Color(0xFFB2EBF2),
        tertiary = Color(0xFF69F0AE),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF0A0A0A),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF161616),
        onSurfaceVariant = Color(0xFFFFE57F),
        outline = Color(0xFFFFD600),
        outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.72f),
      )
    } else {
      lightColorScheme(
        primary = Color(0xFF0033CC),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDCE7FF),
        onPrimaryContainer = Color(0xFF001452),
        secondary = Color(0xFF7C2D12),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF431407),
        tertiary = Color(0xFF065F46),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF000000),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFF3F4F6),
        onSurfaceVariant = Color(0xFF111827),
        outline = Color(0xFF0033CC),
        outlineVariant = Color(0xFF000000).copy(alpha = 0.65f),
      )
    }
  }
  return if (darkTheme) {
    val bg = lerp(DarkBackground, primary, 0.08f)
    val surface = lerp(DarkSurface, primary, 0.07f)
    val surfaceVariant = lerp(DarkSurfaceVariant, primary, 0.12f)
    darkColorScheme(
      primary = lerp(primary, Color.White, 0.24f),
      onPrimary = Color(0xFF041418),
      primaryContainer = lerp(surfaceVariant, primary, 0.35f),
      onPrimaryContainer = Color(0xFFE0F7FA),
      secondary = lerp(secondary, Color.White, 0.16f),
      onSecondary = Color(0xFF1F1002),
      secondaryContainer = lerp(Color(0xFF2B1C10), secondary, 0.30f),
      onSecondaryContainer = Color(0xFFFFE7CE),
      tertiary = lerp(tertiary, Color.White, 0.14f),
      background = bg,
      onBackground = Color(0xFFF8FAFC),
      surface = surface,
      onSurface = Color(0xFFF8FAFC),
      surfaceVariant = surfaceVariant,
      onSurfaceVariant = Color(0xFFE2E8F0),
      outline = lerp(DarkOutline, primary, 0.30f),
    )
  } else {
    val bg = lerp(LightBackground, primary, 0.04f)
    val surfaceVariant = lerp(LightSurfaceVariant, primary, 0.07f)
    val darkPrimary = lerp(primary, Color.Black, 0.12f)
    lightColorScheme(
      primary = darkPrimary,
      onPrimary = Color.White,
      primaryContainer = lerp(Color.White, primary, 0.18f),
      onPrimaryContainer = lerp(Color.Black, primary, 0.55f),
      secondary = lerp(secondary, Color.Black, 0.14f),
      onSecondary = Color.White,
      secondaryContainer = lerp(Color.White, secondary, 0.22f),
      onSecondaryContainer = lerp(Color.Black, secondary, 0.55f),
      tertiary = tertiary,
      background = bg,
      onBackground = Color(0xFF0F172A),
      surface = LightSurface,
      onSurface = Color(0xFF0F172A),
      surfaceVariant = surfaceVariant,
      onSurfaceVariant = Color(0xFF334155),
      outline = lerp(LightOutline, primary, 0.24f),
    )
  }
}

val ChadormaluShapes = buildShapes(CardCornerStyle.STANDARD)

@Composable
fun ChadormaluTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  highContrast: Boolean = false,
  palette: AppColorPalette = AppColorPalette.CHADORMALU_IDENTITY,
  customPrimaryHex: String = "#1D5B8C",
  customSecondaryHex: String = "#E5A93B",
  fontChoice: AppFontChoice = AppFontChoice.VAZIRMATN,
  customFontPath: String = "",
  cornerStyle: CardCornerStyle = CardCornerStyle.STANDARD,
  frameStyle: CardFrameStyle = CardFrameStyle.LIGHT_GLASS,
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
    remember(darkTheme, highContrast, primaryColor, secondaryColor, tertiaryColor) {
      buildDynamicScheme(darkTheme, highContrast, primaryColor, secondaryColor, tertiaryColor)
    }

  val typography =
    remember(fontChoice, customFontPath) {
      buildAppTypography(resolveFontFamily(fontChoice, customFontPath))
    }

  val shapes = remember(cornerStyle) { buildShapes(cornerStyle) }

  val visualConfig =
    remember(
      darkTheme,
      highContrast,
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
        highContrast = highContrast,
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
