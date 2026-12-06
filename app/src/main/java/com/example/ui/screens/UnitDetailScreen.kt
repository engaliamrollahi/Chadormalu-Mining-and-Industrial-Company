package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentDatasheetRepository
import com.example.model.MetricSpec
import com.example.model.UnitDetailContent
import com.example.ui.components.CombinedCycleSlidesSection
import com.example.ui.components.SolarCombinerBoxSection
import com.example.ui.components.SolarTroubleshootingSection
import com.example.ui.components.SolarWashSection
import com.example.ui.components.StaggeredEntrance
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

private enum class UnitDetailSection(
  val icon: ImageVector,
  val testTag: String,
) {
  OVERVIEW(Icons.Rounded.Info, "unit_section_tab_overview"),
  CCPP_SLIDES(Icons.Rounded.ViewCarousel, "unit_section_tab_ccpp_slides"),
  EQUIPMENT(Icons.Rounded.SettingsSuggest, "unit_section_tab_equipment"),
  OPERATIONS(Icons.Rounded.Engineering, "unit_section_tab_notes"),
  SOLAR_WASH(Icons.Rounded.CleaningServices, "unit_section_tab_solar_wash"),
}

private fun sectionTitle(section: UnitDetailSection, mode: PowerEstimatorMode): String =
  when (section) {
    UnitDetailSection.OVERVIEW -> "۱. معرفی"
    UnitDetailSection.CCPP_SLIDES -> "۲. اسلاید بخش‌ها (۱۸)"
    UnitDetailSection.EQUIPMENT ->
      if (mode == PowerEstimatorMode.COMBINED_CYCLE) "۳. معرفی تجهیزات" else "۲. معرفی تجهیزات"
    UnitDetailSection.OPERATIONS ->
      if (mode == PowerEstimatorMode.COMBINED_CYCLE) "۴. نکات بهره‌بردار" else "۳. نکات بهره‌بردار"
    UnitDetailSection.SOLAR_WASH -> "۴. سولارواش و HSE"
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
  val availableSections =
    remember(estimatorMode) {
      when (estimatorMode) {
        PowerEstimatorMode.SOLAR ->
          listOf(
            UnitDetailSection.OVERVIEW,
            UnitDetailSection.EQUIPMENT,
            UnitDetailSection.OPERATIONS,
            UnitDetailSection.SOLAR_WASH,
          )
        PowerEstimatorMode.COMBINED_CYCLE ->
          listOf(
            UnitDetailSection.OVERVIEW,
            UnitDetailSection.CCPP_SLIDES,
            UnitDetailSection.EQUIPMENT,
            UnitDetailSection.OPERATIONS,
          )
        PowerEstimatorMode.NONE ->
          listOf(
            UnitDetailSection.OVERVIEW,
            UnitDetailSection.EQUIPMENT,
            UnitDetailSection.OPERATIONS,
          )
      }
    }

  var selectedSectionName by rememberSaveable(content.id) { mutableStateOf(UnitDetailSection.OVERVIEW.name) }
  val selectedSection =
    availableSections.firstOrNull { it.name == selectedSectionName } ?: UnitDetailSection.OVERVIEW
  var selectedSubsystemIndex by rememberSaveable(content.id) { mutableIntStateOf(0) }
  var activeDatasheetCode by rememberSaveable(content.id) { mutableStateOf<String?>(null) }

  val unitEquipments =
    remember(content.id) {
      val prefixes =
        when (content.id) {
          "mining" -> listOf("CH-MIN")
          "pelletizing" -> listOf("CH-PEL", "CH-DRI")
          "steelmaking" -> listOf("CH-STL")
          "combined_cycle" -> listOf("CH-CCPP")
          "solar" -> listOf("CH-SOL")
          else -> emptyList()
        }
      EquipmentCatalog.items.filter { item -> prefixes.any { item.code.startsWith(it) } }
    }

  val activeDatasheetItem =
    remember(activeDatasheetCode) {
      activeDatasheetCode?.let { EquipmentCatalog.findByCode(it) }
    }
  val activeDatasheet =
    remember(activeDatasheetCode) {
      activeDatasheetCode?.let { EquipmentDatasheetRepository.findByCode(it) }
    }
  if (activeDatasheetItem != null && activeDatasheet != null) {
    EquipmentDatasheetBottomSheet(
      item = activeDatasheetItem,
      datasheet = activeDatasheet,
      onDismiss = { activeDatasheetCode = null },
    )
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = breadcrumbs)

      // Compact Hero Card
      StaggeredEntrance(index = 0) {
        Surface(
          shape = RoundedCornerShape(22.dp),
          tonalElevation = 2.dp,
          shadowElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
            DrawableBannerImage(
              imageRes = content.imageRes,
              contentDescription = content.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.82f)),
                    ),
                  ),
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = ChadormaluAmber,
              modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            ) {
              Text(
                text = content.badge,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }

            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Text(
                text = content.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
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
                  modifier = Modifier.size(14.dp),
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
      }

      // Sectioned Navigation Strip: معرفی -> معرفی تجهیزات -> نکات بهره‌بردار -> ...
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().testTag("unit_section_selector"),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          availableSections.forEach { section ->
            val selected = selectedSection == section
            FilterChip(
              selected = selected,
              onClick = { selectedSectionName = section.name },
              leadingIcon = {
                Icon(
                  imageVector = section.icon,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              },
              label = {
                Text(
                  text = sectionTitle(section, estimatorMode),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
              },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag(section.testTag),
            )
          }
        }
      }

      // Focused Section Content
      AnimatedContent(
        targetState = selectedSection,
        transitionSpec = {
          fadeIn(tween(120)) togetherWith fadeOut(tween(80))
        },
        label = "unit_detail_section",
      ) { currentSection ->
        when (currentSection) {
          UnitDetailSection.OVERVIEW -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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

              if (estimatorMode == PowerEstimatorMode.COMBINED_CYCLE) {
                Surface(
                  onClick = { selectedSectionName = UnitDetailSection.CCPP_SLIDES.name },
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                  border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.45f)),
                  modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("ccpp_open_slides_banner"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = MapnaCyan.copy(alpha = 0.18f),
                      modifier = Modifier.size(42.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Icon(
                          imageVector = Icons.Rounded.ViewCarousel,
                          contentDescription = null,
                          tint = MapnaCyan,
                          modifier = Modifier.size(22.dp),
                        )
                      }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "۱۸ اسلاید مجزای بخش‌های نیروگاه سیکل ترکیبی",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = "مرور توربین گاز، HRSG، کندانسور، اجکتور، اکسپندر، BFP، ACC، کولینگ کمکی، روغن، آب، سوخت و پساب",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                      contentDescription = "مشاهده اسلایدها",
                      tint = MapnaCyan,
                      modifier = Modifier.size(20.dp),
                    )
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
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = content.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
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
                      fontWeight = FontWeight.Bold,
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
                            Modifier.size(28.dp)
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

              // Power Estimator (Cleanly inside Overview when enabled)
              if (estimatorMode != PowerEstimatorMode.NONE && showPowerEstimator) {
                PowerGenerationEstimatorCard(mode = estimatorMode)
              }

              SectionNextButton(
                label =
                  if (estimatorMode == PowerEstimatorMode.COMBINED_CYCLE) {
                    "بخش بعدی: مرور ۱۸ اسلاید مجزای بخش‌ها"
                  } else {
                    "بخش بعدی: معرفی تجهیزات"
                  },
                onClick = {
                  selectedSectionName =
                    if (estimatorMode == PowerEstimatorMode.COMBINED_CYCLE) {
                      UnitDetailSection.CCPP_SLIDES.name
                    } else {
                      UnitDetailSection.EQUIPMENT.name
                    }
                },
              )
            }
          }

          UnitDetailSection.CCPP_SLIDES -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              CombinedCycleSlidesSection()

              SectionNextButton(
                label = "بخش بعدی: معرفی تجهیزات",
                onClick = { selectedSectionName = UnitDetailSection.EQUIPMENT.name },
              )
            }
          }

          UnitDetailSection.EQUIPMENT -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                        text = "معرفی تجهیزات و بخش‌های فنی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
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
                      transitionSpec = {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(80))
                      },
                      label = "subsystem_content",
                    ) { subsystem ->
                      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                          text = subsystem.heading,
                          style = MaterialTheme.typography.titleSmall,
                          fontWeight = FontWeight.Bold,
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

              if (unitEquipments.isNotEmpty()) {
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                  modifier = Modifier.fillMaxWidth().testTag("unit_equipment_gallery"),
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = ChadormaluAmber,
                        modifier = Modifier.size(20.dp),
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "گالری و دیتاشیت تجهیزات این واحد (${unitEquipments.size} تجهیز)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }

                    LazyRow(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      items(unitEquipments, key = { it.code }) { eq ->
                        Surface(
                          shape = RoundedCornerShape(16.dp),
                          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
                          modifier = Modifier.width(236.dp),
                        ) {
                          Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                          ) {
                            EquipmentPhotoBanner(
                              item = eq,
                              modifier = Modifier.fillMaxWidth().height(124.dp).clip(RoundedCornerShape(12.dp)),
                            )
                            Text(
                              text = eq.name,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onSurface,
                              maxLines = 2,
                              overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                              text = eq.capacityOrRating,
                              style = MaterialTheme.typography.labelSmall,
                              color = MaterialTheme.colorScheme.primary,
                              maxLines = 2,
                              overflow = TextOverflow.Ellipsis,
                            )
                            FilledTonalButton(
                              onClick = { activeDatasheetCode = eq.code },
                              shape = RoundedCornerShape(10.dp),
                              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                            ) {
                              Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                              )
                              Spacer(modifier = Modifier.width(6.dp))
                              Text("دیتاشیت فنی", style = MaterialTheme.typography.labelMedium)
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }

              if (estimatorMode == PowerEstimatorMode.SOLAR) {
                SolarCombinerBoxSection()
              }

              SectionNextButton(
                label = "بخش بعدی: نکات بهره‌بردار",
                onClick = { selectedSectionName = UnitDetailSection.OPERATIONS.name },
              )
            }
          }

          UnitDetailSection.OPERATIONS -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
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
                        fontWeight = FontWeight.Bold,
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

              if (estimatorMode == PowerEstimatorMode.SOLAR) {
                SolarTroubleshootingSection()

                SectionNextButton(
                  label = "بخش بعدی: سولارواش و HSE",
                  onClick = { selectedSectionName = UnitDetailSection.SOLAR_WASH.name },
                )
              }
            }
          }

          UnitDetailSection.SOLAR_WASH -> {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              SolarWashSection()
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionNextButton(
  label: String,
  onClick: () -> Unit,
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().height(48.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.width(8.dp))
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
      contentDescription = null,
      modifier = Modifier.size(18.dp),
    )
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
    tonalElevation = 1.dp,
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

  val animatedDailyMwh by
    animateIntAsState(
      targetValue = dailyMwh,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "daily_mwh",
    )
  val animatedCo2SavedTons by
    animateIntAsState(
      targetValue = co2SavedTons,
      animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      label = "co2_tons",
    )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f),
    border =
      BorderStroke(
        1.dp,
        (if (isSolar) SolarSunGold else MapnaCyan).copy(alpha = 0.4f),
      ),
    modifier = Modifier.fillMaxWidth().testTag("power_estimator_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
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
              text = "$animatedDailyMwh مگاوات‌ساعت",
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
              text = "$animatedCo2SavedTons تن CO₂",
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
            "نکته مهندسی: افزایش دمای محیط و خودگرمایی سلول بازده را کاهش می‌دهد؛ خنک‌بودن هوا، شستشوی دوره‌ای و سلامت دیودهای بای‌پس راندمان واقعی را افزایش می‌دهند.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
