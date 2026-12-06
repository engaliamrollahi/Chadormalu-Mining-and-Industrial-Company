package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MetricSpec
import com.example.model.UnitDetailContent
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold
import kotlin.math.roundToInt

enum class PowerEstimatorMode {
  NONE,
  SOLAR,
  COMBINED_CYCLE,
}

@Composable
fun UnitDetailScreen(
  content: UnitDetailContent,
  breadcrumbs: List<String>,
  estimatorMode: PowerEstimatorMode = PowerEstimatorMode.NONE,
  showPowerEstimator: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  var selectedSubsystemIndex by remember(content.title) { mutableIntStateOf(0) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(items = breadcrumbs)

      // Hero Image Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(modifier = Modifier.fillMaxWidth().height(215.dp)) {
          Image(
            painter = painterResource(id = content.imageRes),
            contentDescription = content.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.80f)),
                  ),
                ),
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = ChadormaluAmber,
            modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
          ) {
            Text(
              text = content.badge,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }

          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = content.title,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
            Text(
              text = content.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.88f),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MapnaCyan,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = content.location,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }
        }
      }

      // 2x2 Key Technical Highlights
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        content.highlights.chunked(2).forEach { rowSpecs ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowSpecs.forEach { spec ->
              MetricTile(spec = spec, modifier = Modifier.weight(1f))
            }
          }
        }
      }

      // Overview Description
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "معرفی و جایگاه عملیاتی",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = content.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Interactive Power Generation Estimator for Solar & Combined Cycle Plants
      if (estimatorMode != PowerEstimatorMode.NONE && showPowerEstimator) {
        PowerGenerationEstimatorCard(mode = estimatorMode)
      }

      // Interactive Subsystems Selector
      if (content.subsystems.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.SettingsSuggest,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "تجهیزات و بخش‌های فنی",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              content.subsystems.forEachIndexed { index, subsystem ->
                val selected = index == selectedSubsystemIndex
                FilterChip(
                  selected = selected,
                  onClick = { selectedSubsystemIndex = index },
                  label = {
                    Text(
                      text = subsystem.tabTitle,
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primary,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                  modifier = Modifier.testTag("subsystem_tab_$index"),
                )
              }
            }

            AnimatedContent(
              targetState = content.subsystems[selectedSubsystemIndex.coerceIn(0, content.subsystems.lastIndex)],
              label = "subsystem_content",
            ) { subsystem ->
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = subsystem.heading,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = subsystem.summary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                subsystem.specs.forEach { spec ->
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = spec.label,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.weight(1f),
                    )
                    Text(
                      text = if (spec.unit.isNotEmpty()) "${spec.value} ${spec.unit}" else spec.value,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                      textAlign = TextAlign.End,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Process Flow Timeline
      if (content.processStages.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "روند عملیات و زنجیره فرآیند",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            content.processStages.forEach { stage ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(30.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = stage.stepNumber,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = stage.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Operational, Maintenance & Safety Notes
      if (content.operationalNotes.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth().testTag("operational_notes_card"),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Engineering,
                contentDescription = null,
                tint = ChadormaluAmber,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "نکات کلیدی بهره‌برداری، نگهداری و ایمنی",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            content.operationalNotes.forEachIndexed { index, note ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = ChadormaluAmber.copy(alpha = 0.18f),
                  modifier = Modifier.size(24.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = "${index + 1}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = ChadormaluAmber,
                    )
                  }
                }
                Text(
                  text = note,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetricTile(
  spec: MetricSpec,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = spec.label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = spec.value,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      if (spec.unit.isNotEmpty()) {
        Text(
          text = spec.unit,
          style = MaterialTheme.typography.labelSmall,
          color = ChadormaluAmber,
        )
      }
    }
  }
}

@Composable
private fun PowerGenerationEstimatorCard(mode: PowerEstimatorMode) {
  val isSolar = mode == PowerEstimatorMode.SOLAR
  var sliderValue by remember(mode) { mutableFloatStateOf(if (isSolar) 8.5f else 85f) }

  val dailyMwh =
    if (isSolar) {
      (10.0 * sliderValue * 0.85).roundToInt()
    } else {
      (492.0 * (sliderValue / 100.0) * 24.0).roundToInt()
    }

  val co2SavedTons =
    if (isSolar) {
      (dailyMwh * 0.58).roundToInt()
    } else {
      (dailyMwh * 0.22).roundToInt()
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
    border =
      BorderStroke(
        1.dp,
        (if (isSolar) SolarSunGold else MapnaCyan).copy(alpha = 0.45f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("power_estimator_card"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Bolt,
          contentDescription = null,
          tint = if (isSolar) SolarSunGold else MapnaCyan,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text =
            if (isSolar) "برآوردگر تولید روزانه واحد ۱۰ مگاواتی خورشیدی"
            else "برآوردگر بار بلوک ۴۹۲ مگاواتی سیکل ترکیبی سرو",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Text(
        text =
          if (isSolar) {
            "ساعات تابش مؤثر روزانه: ${String.format("%.1f", sliderValue)} ساعت"
          } else {
            "ضریب بار بهره‌برداری نیروگاه ۴۹۲ مگاواتی: ${sliderValue.roundToInt()}٪"
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Slider(
        value = sliderValue,
        onValueChange = { sliderValue = it },
        valueRange = if (isSolar) 4f..12f else 40f..100f,
        colors =
          SliderDefaults.colors(
            thumbColor = if (isSolar) SolarSunGold else MapnaCyan,
            activeTrackColor = if (isSolar) SolarSunGold else MapnaCyan,
          ),
        modifier = Modifier.testTag("power_estimator_slider"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(
              text = "تولید برآوردی روزانه",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "$dailyMwh مگاوات‌ساعت",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface,
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Eco,
                contentDescription = null,
                tint = EmeraldEco,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isSolar) "کاهش CO₂ روزانه" else "صرفه‌جویی سیکل ترکیبی",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Text(
              text = "$co2SavedTons تن CO₂",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = EmeraldEco,
            )
          }
        }
      }

      if (isSolar) {
        Text(
          text =
            "نکته مهندسی: برخلاف تصور عموم، افزایش دمای محیط و خودگرمایی سلول راندمان را کاهش می‌دهد؛ بنابراین خنک‌بودن هوا در روزهای آفتابی، شستشوی گردوغبار و سلامت دیودهای بای‌پس تولید واقعی را افزایش می‌دهند.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
