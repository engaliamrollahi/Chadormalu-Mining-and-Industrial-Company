package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GoogleMapPin
import com.example.model.UnitDetailContent
import com.example.ui.components.GoogleMapsLocationCard
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class PowerEstimatorMode {
  NONE,
  SOLAR,
  SOLAR_FIXED,
  COMBINED_CYCLE,
}

@Composable
fun UnitDetailScreen(
  content: UnitDetailContent,
  breadcrumbs: List<String> = emptyList(),
  estimatorMode: PowerEstimatorMode = PowerEstimatorMode.NONE,
  showPowerEstimator: Boolean = true,
  mapPin: GoogleMapPin? = null,
  solarCapacityMw: Int = 10,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val accentColor =
    when (estimatorMode) {
      PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> SolarSunGold
      PowerEstimatorMode.COMBINED_CYCLE -> IndustrialCyan
      PowerEstimatorMode.NONE -> EmeraldEco
    }
  val headerIcon =
    when (estimatorMode) {
      PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> Icons.Rounded.WbSunny
      PowerEstimatorMode.COMBINED_CYCLE -> Icons.Rounded.Bolt
      PowerEstimatorMode.NONE -> Icons.Rounded.Factory
    }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().testTag("unit_detail_screen_${content.id}"),
    contentAlignment = Alignment.TopCenter,
  ) {
    val viewportHeight = maxHeight
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .heightIn(min = viewportHeight)
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Lightweight icon + title header card (no heavy image banner)
        StaggeredEntrance(index = 0) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
            tonalElevation = 1.5.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                modifier = Modifier.size(56.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = headerIcon,
                    contentDescription = content.title,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp),
                  )
                }
              }
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = content.title,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = content.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = content.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        // Introduction Card Only
        StaggeredEntrance(index = 1) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth().testTag("unit_intro_card_${content.id}"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Info,
                  contentDescription = null,
                  tint = accentColor,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "معرفی",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
              Text(
                text = content.description,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (mapPin != null) {
        Spacer(modifier = Modifier.height(14.dp))
        StaggeredEntrance(index = 2) {
          GoogleMapsLocationCard(
            pin = mapPin,
            accentColor = accentColor,
          )
        }
      }
    }
  }
}
