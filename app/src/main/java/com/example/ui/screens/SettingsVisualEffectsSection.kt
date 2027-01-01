package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CardFrameStyle
import com.example.data.WeatherEnvironmentMode

@Composable
internal fun SettingsFrameStylePicker(
  selectedStyle: CardFrameStyle,
  isEn: Boolean,
  onSelect: (CardFrameStyle) -> Unit,
) {
  StudioSubLabel(
    icon = Icons.Rounded.Style,
    text = if (isEn) "3D Card Frame Style (5 Presets):" else "سبک کادر و قاب کارت‌ها (۵ مدل سه‌بعدی):",
    tint = Color(0xFFFBBF24),
  )

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    CardFrameStyle.entries.forEach { style ->
      val selected = selectedStyle == style
      val (bgSwatch, borderSwatch, lipSwatch) = frameStyleSwatches(style)
      Surface(
        onClick = { onSelect(style) },
        shape = RoundedCornerShape(14.dp),
        color = if (selected) SettingsStudioColors.SelectedBlueBg else SettingsStudioColors.SubCardBg,
        border =
          BorderStroke(
            if (selected) 1.4.dp else 1.dp,
            if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder,
          ),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("frame_style_${style.name}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bgSwatch)
                .border(1.6.dp, borderSwatch, RoundedCornerShape(10.dp)),
          ) {
            Box(
              modifier =
                Modifier
                  .align(Alignment.BottomCenter)
                  .fillMaxWidth()
                  .size(width = 34.dp, height = 5.dp)
                  .background(lipSwatch),
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (isEn) style.titleEn else style.titleFa,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = SettingsStudioColors.TitleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = style.descFa,
              style = MaterialTheme.typography.labelSmall,
              color = SettingsStudioColors.MutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          if (selected) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "انتخاب شده",
              tint = SettingsStudioColors.CyanAccent,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SettingsWeatherEnvironmentPicker(
  selectedWeather: WeatherEnvironmentMode,
  isEn: Boolean,
  onSelect: (WeatherEnvironmentMode) -> Unit,
) {
  StudioSubLabel(
    icon = Icons.Rounded.WbSunny,
    text = if (isEn) "Live Background Environment (6 Modes):" else "محیط و آب‌وهوای زنده پس‌زمینه (۶ حالت):",
    tint = Color(0xFF34D399),
  )

  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    WeatherEnvironmentMode.entries.forEach { mode ->
      val selected = selectedWeather == mode
      val (icon, tint) = weatherVisualSpec(mode)
      Surface(
        onClick = { onSelect(mode) },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) SettingsStudioColors.TealActive else SettingsStudioColors.SubCardBg,
        border =
          BorderStroke(
            if (selected) 1.3.dp else 1.dp,
            if (selected) SettingsStudioColors.TealBorder else SettingsStudioColors.SubBorder,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("weather_mode_${mode.name}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
          }
          Text(
            text = if (isEn) mode.titleEn else mode.titleFa,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else SettingsStudioColors.BodyText,
            maxLines = 1,
          )
        }
      }
    }
  }

  Text(
    text = selectedWeather.subtitleFa,
    style = MaterialTheme.typography.labelSmall,
    color = SettingsStudioColors.MutedText,
  )
}

private fun frameStyleSwatches(style: CardFrameStyle): Triple<Color, Color, Color> =
  when (style) {
    CardFrameStyle.LIGHT_GLASS -> Triple(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.42f), Color(0xFFCBD5E1))
    CardFrameStyle.QUIZ_BLUE -> Triple(Color(0xFF103774), Color(0xFF3B82F6), Color(0xFFFBBF24))
    CardFrameStyle.SKY_BLUE -> Triple(Color(0xFF0E4466), Color(0xFF38BDF8), Color(0xFF7DD3FC))
    CardFrameStyle.NAVY_GOLD -> Triple(Color(0xFF0A1931), Color(0xFFFBBF24), Color(0xFFB45309))
    CardFrameStyle.THEME_MATCH -> Triple(Color(0xFF0F766E), Color(0xFF2DD4BF), Color(0xFF78350F))
  }

private fun weatherVisualSpec(mode: WeatherEnvironmentMode): Pair<ImageVector, Color> =
  when (mode) {
    WeatherEnvironmentMode.LEAF_FALL -> Icons.Rounded.Eco to Color(0xFFF59E0B)
    WeatherEnvironmentMode.SUNSHINE -> Icons.Rounded.WbSunny to Color(0xFFFBBF24)
    WeatherEnvironmentMode.RAIN_CLOUDY -> Icons.Rounded.Grain to Color(0xFF38BDF8)
    WeatherEnvironmentMode.WINTER_SNOW -> Icons.Rounded.AcUnit to Color(0xFFE0F2FE)
    WeatherEnvironmentMode.MOONLIGHT_NIGHT -> Icons.Rounded.DarkMode to Color(0xFFA78BFA)
    WeatherEnvironmentMode.OFF -> Icons.Rounded.VisibilityOff to Color(0xFF94A3B8)
  }
