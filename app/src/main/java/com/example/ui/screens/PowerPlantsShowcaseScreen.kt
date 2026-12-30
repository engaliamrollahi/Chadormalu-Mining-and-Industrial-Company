package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.AnimationLevel
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.i18n.LocalAppLocale
import com.example.i18n.tr
import com.example.model.PlantShowcaseInfoCard
import com.example.model.PowerPlantAnalyticsRepository
import com.example.model.PowerPlantFilter
import com.example.ui.components.CapacityDonutAndEfficiencyCard
import com.example.ui.components.CompactSquareSectionCard
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.HourlyGenerationChartCard
import com.example.ui.components.MonthlyGenerationBarChartCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import kotlinx.coroutines.launch

@Composable
fun PowerPlantsShowcaseScreen(
  prefs: UserPreferencesState,
  onOpenSolarUnit: (String) -> Unit,
  onOpenCombinedCycleUnit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val localeCtx = LocalAppLocale.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val animateCharts = !prefs.batterySaver && prefs.animationLevel != AnimationLevel.OFF

  var selectedFilter by rememberSaveable { mutableStateOf(PowerPlantFilter.ALL) }
  var aiLoading by rememberSaveable { mutableStateOf(false) }
  var aiInsight by rememberSaveable { mutableStateOf("") }

  val visibleCards =
    when (selectedFilter) {
      PowerPlantFilter.ALL -> PowerPlantAnalyticsRepository.plantInfoCards
      PowerPlantFilter.SOLAR -> PowerPlantAnalyticsRepository.plantInfoCards.filter { it.id.startsWith("solar_") }
      PowerPlantFilter.COMBINED_CYCLE -> PowerPlantAnalyticsRepository.plantInfoCards.filter { it.id == "ccpp_sarv" }
    }

  Box(modifier = modifier.fillMaxSize().testTag("power_plants_showcase_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 920.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      BreadcrumbBar(
        items =
          if (isEn) listOf("Home", "Power Plants", "Cards & Energy Charts")
          else listOf("خانه", "نیروگاه‌ها", "معرفی و نمودارهای تولید انرژی"),
      )

      // Top Summary KPI Banner
      Elevated3DBevelCard(accentColor = IndustrialCyan, contentPadding = PaddingValues(16.dp)) {
        Text(
          text =
            tr(
              localeCtx,
              formal = "نیروگاه‌های خورشیدی (۴ سایت) و سیکل ترکیبی سرو چادرملو",
              casualNeutral = "آمار و نمودارهای ۴ نیروگاه خورشیدی + سیکل ترکیبی سرو چادرملو!",
              en = "Chadormalu 4 Solar Plants & Sarv Combined Cycle Hub",
            ),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text =
            tr(
              localeCtx,
              formal = "مقایسه جامع کارت‌های اطلاعاتی سبد ۶۲۲ مگاواتی (۱۳۰ MW خورشیدی + ۴۹۲ MW سیکل ترکیبی)، تولید ساعتی و ماهانه.",
              casualNeutral = "اینجا کل مشخصات ۴ نیروگاه خورشیدی و سیکل ترکیبی رو با نقشه و نمودار می‌بینی.",
              en = "Interactive 622 MW engineering cards (130 MW Solar + 492 MW CCPP), hourly/monthly curves & breakdown.",
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ShowcaseKpiTile(
            label = if (isEn) "Total Portfolio" else "سبد کل نیروگاهی",
            value = "۶۲۲ MW",
            subLabel = "۱۳۰ + ۴۹۲ MW",
            color = IndustrialCyan,
            modifier = Modifier.weight(1f),
          )
          ShowcaseKpiTile(
            label = if (isEn) "Solar Portfolio" else "۴ سایت خورشیدی",
            value = "۱۳۰ MW",
            subLabel = if (isEn) "3×10 + 100 MW" else "۳×۱۰ + ۱۰۰ MW",
            color = SolarSunGold,
            modifier = Modifier.weight(1f),
          )
          ShowcaseKpiTile(
            label = if (isEn) "CO₂ Avoided" else "کاهش آلایندگی",
            value = "۹۶۰K t",
            subLabel = if (isEn) "Yearly Savings" else "تن CO₂ / سال",
            color = EmeraldEco,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Filter Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        items(PowerPlantFilter.entries) { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(if (isEn) filter.titleEn else filter.titleFa) },
            leadingIcon = {
              Icon(
                imageVector =
                  when (filter) {
                    PowerPlantFilter.ALL -> Icons.Rounded.ElectricBolt
                    PowerPlantFilter.SOLAR -> Icons.Rounded.WbSunny
                    PowerPlantFilter.COMBINED_CYCLE -> Icons.Rounded.Bolt
                  },
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("showcase_filter_${filter.name.lowercase()}"),
          )
        }
      }

      // Section 1: Detailed Information Cards
      SectionCrownHeader(
        title = if (isEn) "Power Plant Information Cards" else "کارت‌های اطلاعاتی نیروگاه‌ها",
        subtitle = if (isEn) "Engineering specifications & Google Maps pins" else "مشخصات مهندسی، تجهیزات اصلی و موقعیت گوگل مپ",
        icon = Icons.Rounded.Bolt,
        accentColor = ChadormaluAmber,
      )

      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        visibleCards.chunked(2).forEach { rowCards ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            rowCards.forEach { card ->
              CompactSquareSectionCard(
                title = if (isEn) card.titleEn else card.titleFa,
                icon = if (card.id.startsWith("solar_")) Icons.Rounded.WbSunny else Icons.Rounded.Bolt,
                accentColor = card.accentColor,
                testTag = "showcase_info_card_${card.id}",
                onClick = {
                  if (card.id.startsWith("solar_")) onOpenSolarUnit(card.id) else onOpenCombinedCycleUnit()
                },
                modifier = Modifier.weight(1f),
              )
            }
            if (rowCards.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }

      // Section 2: Interactive Energy Generation Charts
      SectionCrownHeader(
        title = if (isEn) "Energy Generation & Capacity Charts" else "نمودارهای تعاملی تولید انرژی",
        subtitle = if (isEn) "Hourly profile, monthly output & 622 MW mix" else "پروفیل ۲۴ ساعته، مقایسه ۱۲ ماهه و سهم ظرفیت ۶۲۲ مگاواتی",
        icon = Icons.Rounded.ShowChart,
        accentColor = IndustrialCyan,
      )

      HourlyGenerationChartCard(
        points = PowerPlantAnalyticsRepository.hourlyCurve24h,
        filter = selectedFilter,
        isEnglish = isEn,
        animateCharts = animateCharts,
      )

      MonthlyGenerationBarChartCard(
        months = PowerPlantAnalyticsRepository.monthlyProfile12m,
        filter = selectedFilter,
        isEnglish = isEn,
        animateCharts = animateCharts,
      )

      CapacityDonutAndEfficiencyCard(
        slices = PowerPlantAnalyticsRepository.capacityBreakdownSlices,
        benchmarks = PowerPlantAnalyticsRepository.efficiencyBenchmarks,
        isEnglish = isEn,
        animateCharts = animateCharts,
      )

      // Section 3: Live AI Energy Generation Advisor
      Elevated3DBevelCard(accentColor = ChadormaluAmber, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChadormaluAmber)
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isEn) "AI Power Generation Analyst" else "تحلیل هوشمند الگوی تولید نیروگاه‌ها",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = if (isEn) "Analyze peak solar synergy with Sarv CCPP load dispatch" else "تحلیل هم‌افزایی نیروگاه خورشیدی ۱۰ MW و سیکل ترکیبی ۴۹۲ MW در اوج بار",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Button(
          onClick = {
            aiLoading = true
            scope.launch {
              val prompt =
                when (selectedFilter) {
                  PowerPlantFilter.SOLAR -> "تحلیل مهندسی و نکات کلیدی بهینه‌سازی تولید فصلی نیروگاه خورشیدی ۱۰ مگاواتی امید چادرملو (ردیاب DEGER و سولارواش) را در ۴ نکته بیان کن."
                  PowerPlantFilter.COMBINED_CYCLE -> "تحلیل مهندسی نمودار بار روزانه و راندمان ۵۶٪ نیروگاه سیکل ترکیبی ۴۹۲ مگاواتی سرو چادرملو (IGV، HRSG و خنک‌کن ACC) را در ۴ نکته بیان کن."
                  PowerPlantFilter.ALL -> "هم‌افزایی تولید روزانه و ماهانه بین نیروگاه خورشیدی ۱۰ مگاواتی امید و نیروگاه سیکل ترکیبی ۴۹۲ مگاواتی سرو چادرملو در ساعات اوج گرمای اردکان و کاهش CO2 را در ۴ نکته مهندسی تحلیل کن."
                }
              val res = DualAiRepository.generateOneShot(prompt, prefs)
              aiInsight = res.getOrElse { it.localizedMessage ?: "تحلیل در حال حاضر در دسترس نیست" }
              aiLoading = false
            }
          },
          enabled = !aiLoading,
          colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF1A1204)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("showcase_ai_analyze_btn"),
        ) {
          if (aiLoading) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF1A1204))
          } else {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isEn) "Analyze Energy Charts with AI" else "تحلیل نمودارها با هوش مصنوعی", fontWeight = FontWeight.Bold)
          }
        }

        AnimatedVisibility(visible = aiInsight.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
              Text(aiInsight, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
              IconButton(
                onClick = { CloudTtsEngine.speak(context, aiInsight, prefs) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی تحلیل", tint = IndustrialCyan)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShowcaseKpiTile(
  label: String,
  value: String,
  subLabel: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = color.copy(alpha = 0.14f),
    border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = color)
      Text(subLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
  }
}

