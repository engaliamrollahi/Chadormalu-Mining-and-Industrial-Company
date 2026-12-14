package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.data.IndGalleryRepository
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentDatasheetRepository
import com.example.model.GoogleMapPin
import com.example.model.MetricSpec
import com.example.model.TechnicalArticlesRepository
import com.example.model.UnitDetailContent
import com.example.ui.components.CombinedCycleSlidesSection
import com.example.ui.components.GoogleMapsLocationCard
import com.example.ui.components.InlineStoryPhotoBanner
import com.example.ui.components.LiveGalleryUnitSectionStrip
import com.example.ui.components.SolarCombinerBoxSection
import com.example.ui.components.SolarTroubleshootingSection
import com.example.ui.components.SolarWashSection
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.TechnicalArticlesSection
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.components.unitOperationalNotePhoto
import com.example.ui.components.unitOverviewStoryPhoto
import com.example.ui.components.unitProcessStageDividerPhoto
import com.example.ui.components.unitSubsystemStoryPhotos
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold
import kotlin.math.roundToInt

enum class PowerEstimatorMode {
  NONE,
  SOLAR,
  SOLAR_FIXED,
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
  mapPin: GoogleMapPin? = null,
  solarCapacityMw: Int = 10,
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
        PowerEstimatorMode.SOLAR_FIXED,
        PowerEstimatorMode.NONE ->
          listOf(
            UnitDetailSection.OVERVIEW,
            UnitDetailSection.EQUIPMENT,
            UnitDetailSection.OPERATIONS,
          )
      }
    }

  var selectedSectionName by rememberSaveable(content.id) { mutableStateOf<String?>(null) }
  val selectedSection =
    selectedSectionName?.let { name -> availableSections.firstOrNull { it.name == name } }
  var selectedEquipmentTopicKey by rememberSaveable(content.id) { mutableStateOf<String?>(null) }
  var selectedOperationsTopicKey by rememberSaveable(content.id) { mutableStateOf<String?>(null) }
  var activeDatasheetCode by rememberSaveable(content.id) { mutableStateOf<String?>(null) }

  BackHandler(enabled = selectedSection != null) {
    when {
      selectedEquipmentTopicKey != null -> selectedEquipmentTopicKey = null
      selectedOperationsTopicKey != null -> selectedOperationsTopicKey = null
      else -> selectedSectionName = null
    }
  }

  LaunchedEffect(selectedSectionName, selectedEquipmentTopicKey, selectedOperationsTopicKey) {
    scrollState.scrollTo(0)
  }

  val unitEquipments =
    remember(content.id) {
      val prefixes =
        when (content.id) {
          "mining" -> listOf("CH-MIN")
          "pelletizing" -> listOf("CH-IND-PEL", "CH-IND-DRI")
          "steelmaking" -> listOf("CH-IND-STEEL")
          "arfa_substation" -> listOf("CH-IND-SUBST")
          "combined_cycle" -> listOf("CH-IND-CCPP")
          "solar" -> listOf("CH-IND-SOLAR")
          else -> emptyList()
        }
      EquipmentCatalog.items.filter { item -> prefixes.any { item.code.startsWith(it) } }
    }

  val subSectionTiles =
    remember(content.id, estimatorMode, availableSections, unitEquipments.size) {
      availableSections.map { section ->
        when (section) {
          UnitDetailSection.OVERVIEW ->
            UnitSubSectionTileModel(
              key = section.name,
              title = sectionTitle(section, estimatorMode),
              subtitle =
                when (estimatorMode) {
                  PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED ->
                    "ظرفیت ${solarCapacityMw} مگاواتی، روند فرآیند و برآوردگر تولید"
                  PowerEstimatorMode.COMBINED_CYCLE -> "بلوک ۴۹۲ مگاواتی، زنجیره فرآیند و برآوردگر بار"
                  PowerEstimatorMode.NONE -> "جایگاه عملیاتی، مشخصات کلیدی و روند فرآیند"
                },
              summary = content.description,
              badgeText = "معرفی جامع",
              imageRes = content.imageRes,
              icon = section.icon,
              accentColor =
                when (estimatorMode) {
                  PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> SolarSunGold
                  PowerEstimatorMode.COMBINED_CYCLE -> MapnaCyan
                  PowerEstimatorMode.NONE -> ChadormaluAmber
                },
              testTag = "unit_tile_${section.name.lowercase()}",
            )
          UnitDetailSection.CCPP_SLIDES ->
            UnitSubSectionTileModel(
              key = section.name,
              title = sectionTitle(section, estimatorMode),
              subtitle = "تفکیک کامل قسمت ۱ تا ۳ نیروگاه سیکل ترکیبی",
              summary = "مرور توربین گاز، HRSG، کندانسور، اجکتور، اکسپندر، BFP، کولینگ ACC/هلر، CCW، روغن و پساب",
              badgeText = "۱۸ اسلاید مجزا",
              imageRes = R.drawable.img_eq_steam_acc_1796577654268,
              icon = section.icon,
              accentColor = MapnaCyan,
              testTag = "unit_tile_${section.name.lowercase()}",
            )
          UnitDetailSection.EQUIPMENT ->
            UnitSubSectionTileModel(
              key = section.name,
              title = sectionTitle(section, estimatorMode),
              subtitle =
                when (content.id) {
                  "solar" -> "۲۸٬۶۸۴ پنل، ۲۰۲ اینورتر KACO، ۵۰ ACCB و ردیاب DEGER"
                  "solar_parto" -> "۱۴٬۹۳۰ پنل ۶۷۰W، ۸۰ اینورتر ۱۲۵kW، ۴۰ کمباینر و ۴ پست"
                  "solar_bahabad" -> "آرایه ۱۵ هکتاری، اینورترها و اتصال شبکه شرق یزد"
                  "solar_khezrabad" -> "پنل‌های ۶۶۵W+، ۳۷۵ اینورتر ۱۶۵kW و پست فوق‌توزیع ۱۰۰ MW"
                  "combined_cycle" -> "توربین SGT5-2000E، بویلر بازیاب، توربین بخار و پست"
                  "mining" -> "سنگ‌شکن ژیراتوری، آسیاب SAG/Ball و جداکننده مغناطیسی"
                  "pelletizing" -> "دیسک گندله‌ساز، کوره پخت و رآکتور احیا مستقیم MIDREX"
                  "steelmaking" -> "کوره قوس الکتریکی EAF، کوره پاتیلی LF و ریخته‌گری CCM"
                  else -> content.subsystems.joinToString(" • ") { it.tabTitle }.ifEmpty { "زیرسامانه‌های فنی" }
                },
              summary =
                content.subsystems.joinToString(" • ") { it.tabTitle }
                  .ifEmpty { "مشخصات فنی زیرسامانه‌ها و گالری دیتاشیت تجهیزات" },
              badgeText = if (unitEquipments.isNotEmpty()) "${unitEquipments.size} تجهیز + دیتاشیت" else "تجهیزات فنی",
              imageRes =
                when (content.id) {
                  "solar" -> R.drawable.img_eq_solar_inverter_1796577611695
                  "solar_parto" -> R.drawable.img_solar_parto
                  "solar_bahabad" -> R.drawable.img_solar_bahabad
                  "solar_khezrabad" -> R.drawable.img_solar_khezrabad
                  "combined_cycle" -> R.drawable.img_eq_gas_turbine_1796577612988
                  "mining" -> R.drawable.img_eq_mining_mill_1796577613351
                  "pelletizing" -> R.drawable.img_eq_pellet_dri_1796577655034
                  "steelmaking" -> R.drawable.img_eq_substation_tx_1796577611826
                  else -> content.imageRes
                },
              icon = section.icon,
              accentColor = ChadormaluAmber,
              testTag = "unit_tile_${section.name.lowercase()}",
            )
          UnitDetailSection.OPERATIONS ->
            UnitSubSectionTileModel(
              key = section.name,
              title = sectionTitle(section, estimatorMode),
              subtitle =
                if (estimatorMode == PowerEstimatorMode.SOLAR) {
                  "نکات کلیدی بهره‌بردار، ۱۲ عیب‌یابی میدانی و نقشه ۵۰ ACCB"
                } else {
                  "اصول بهره‌برداری، نگهداری پیشگیرانه و ایمنی صنعتی"
                },
              summary = content.operationalNotes.firstOrNull() ?: "نکات کلیدی بهره‌برداری و پایش تجهیزات",
              badgeText =
                if (estimatorMode == PowerEstimatorMode.SOLAR) "بهره‌برداری + ۱۲ عیب‌یابی"
                else "${content.operationalNotes.size} نکته کلیدی",
              imageRes =
                when (content.id) {
                  "solar" -> R.drawable.img_eq_weather_station_1796577653773
                  "combined_cycle" -> R.drawable.img_eq_substation_tx_1796577611826
                  else -> content.imageRes
                },
              icon = section.icon,
              accentColor = IronTerracotta,
              testTag = "unit_tile_${section.name.lowercase()}",
            )
          UnitDetailSection.SOLAR_WASH ->
            UnitSubSectionTileModel(
              key = section.name,
              title = sectionTitle(section, estimatorMode),
              subtitle = "ربات ۶ جکه سی‌پی‌جی پارس روی تراکتور ۴۷۵",
              summary = "چک‌لیست PM، استاندارد آب مقطر (ΔT≤10°C)، ایمنی باد بالای ۱۰ m/s و مجوز سامانه پارسه",
              badgeText = "سولارواش و HSE",
              imageRes = R.drawable.img_eq_solar_wash_1796577611245,
              icon = section.icon,
              accentColor = EmeraldEco,
              testTag = "unit_tile_${section.name.lowercase()}",
            )
        }
      }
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
      val equipmentTiles =
        remember(content.id, estimatorMode, unitEquipments.size, content.subsystems) {
          buildList {
            content.subsystems.forEachIndexed { index, subsystem ->
              add(
                UnitSubSectionTileModel(
                  key = "sub_$index",
                  title = subsystem.tabTitle,
                  subtitle = subsystem.heading,
                  summary = subsystem.summary,
                  badgeText = "${subsystem.specs.size} پارامتر فنی",
                  imageRes = subsystemImageRes(content.id, subsystem.tabTitle, content.imageRes),
                  icon = Icons.Rounded.SettingsSuggest,
                  accentColor =
                    when (index % 3) {
                      0 -> MapnaCyan
                      1 -> ChadormaluAmber
                      else -> EmeraldEco
                    },
                  testTag = "subsystem_tile_$index",
                ),
              )
            }
            if (unitEquipments.isNotEmpty()) {
              add(
                UnitSubSectionTileModel(
                  key = "gallery",
                  title = "گالری و دیتاشیت تجهیزات",
                  subtitle = "${unitEquipments.size} تجهیز کدگذاری‌شده با مشخصات سازنده",
                  summary = "مشاهده تصاویر تجهیزات، ظرفیت نامی و دیتاشیت کامل فنی",
                  badgeText = "${unitEquipments.size} تجهیز",
                  imageRes =
                    when (content.id) {
                      "solar" -> R.drawable.img_eq_solar_inverter_1796577611695
                      "combined_cycle" -> R.drawable.img_eq_gas_turbine_1796577612988
                      "mining" -> R.drawable.img_eq_mining_mill_1796577613351
                      "pelletizing" -> R.drawable.img_eq_pellet_dri_1796577655034
                      else -> R.drawable.img_eq_substation_tx_1796577611826
                    },
                  icon = Icons.Rounded.PhotoLibrary,
                  accentColor = ChadormaluAmber,
                  testTag = "equipment_gallery_tile",
                ),
              )
            }
            if (estimatorMode == PowerEstimatorMode.SOLAR) {
              add(
                UnitSubSectionTileModel(
                  key = "accb_map",
                  title = "نقشه ۵۰ کمباینرباکس (ACCB)",
                  subtitle = "جستجو بر اساس بلوک ۱ تا ۵، روت و لاین",
                  summary = "آدرس‌یابی ۵۰ ACCB متصل به ۵ پست ۲۵۰۰kVA همراه با وضعیت کلید Spare",
                  badgeText = "۵۰ باکس ACCB",
                  imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
                  icon = Icons.Rounded.ElectricalServices,
                  accentColor = SolarSunGold,
                  testTag = "solar_accb_tile",
                ),
              )
            }
          }
        }

      val solarOperationsTiles =
        remember(content.id, content.operationalNotes.size) {
          listOf(
            UnitSubSectionTileModel(
              key = "notes",
              title = "نکات کلیدی بهره‌بردار و ایمنی",
              subtitle = "دستورالعمل‌های بهره‌برداری روزانه نیروگاه خورشیدی",
              summary = content.operationalNotes.firstOrNull() ?: "اصول بهره‌برداری و پایش عملکرد نیروگاه",
              badgeText = "${content.operationalNotes.size} نکته کلیدی",
              imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
              icon = Icons.Rounded.Engineering,
              accentColor = ChadormaluAmber,
              testTag = "solar_ops_notes_tile",
            ),
            UnitSubSectionTileModel(
              key = "sops",
              title = "۱۲ رویه عیب‌یابی میدانی",
              subtitle = "مانور پست ۲۵۰۰kVA، ترکر ۵۵ درجه، IPC و آرک DC",
              summary = "جستجو و گام‌های اجرایی رفع ۱۲ خطای رایج بهره‌برداری نیروگاه خورشیدی امید",
              badgeText = "۱۲ رویه SOP",
              imageRes = R.drawable.img_eq_weather_station_1796577653773,
              icon = Icons.Rounded.BuildCircle,
              accentColor = IronTerracotta,
              testTag = "solar_ops_sops_tile",
            ),
          )
        }

      val activeSubTopicTitle =
        when (selectedSection) {
          UnitDetailSection.EQUIPMENT ->
            equipmentTiles.firstOrNull { it.key == selectedEquipmentTopicKey }?.title
          UnitDetailSection.OPERATIONS ->
            if (estimatorMode == PowerEstimatorMode.SOLAR) {
              solarOperationsTiles.firstOrNull { it.key == selectedOperationsTopicKey }?.title
            } else null
          else -> null
        }

      BreadcrumbBar(
        items =
          buildList {
            addAll(breadcrumbs)
            if (selectedSection != null) {
              add(sectionTitle(selectedSection, estimatorMode))
              if (activeSubTopicTitle != null) {
                add(activeSubTopicTitle)
              }
            }
          },
      )

      // Hub of photo tiles when no sub-section is active, or focused section view without Chrome tabs
      AnimatedContent(
        targetState = selectedSection,
        transitionSpec = {
          fadeIn(tween(120)) togetherWith fadeOut(tween(80))
        },
        label = "unit_detail_section",
      ) { currentSection ->
        if (currentSection == null) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Compact Hero Card
            StaggeredEntrance(index = 0) {
              Surface(
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 2.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
              ) {
                val liveGalleryState by IndGalleryRepository.state.collectAsState()
                val liveUnitPhotos =
                  remember(content.id, liveGalleryState.photos) {
                    IndGalleryRepository.findPhotosForUnit(content.id, liveGalleryState.photos)
                  }
                Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
                  DrawableBannerImage(
                    imageRes = content.imageRes,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    remoteUrl = liveUnitPhotos.firstOrNull()?.imageUrl,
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

            UnitSubSectionTilesGrid(
              unitTitle = content.title,
              tiles = subSectionTiles,
              onSelectTile = { tile ->
                selectedEquipmentTopicKey = null
                selectedOperationsTopicKey = null
                selectedSectionName = tile.key
              },
            )

            if (mapPin != null) {
              GoogleMapsLocationCard(
                pin = mapPin,
                accentColor =
                  when (estimatorMode) {
                    PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> SolarSunGold
                    PowerEstimatorMode.COMBINED_CYCLE -> MapnaCyan
                    PowerEstimatorMode.NONE -> EmeraldEco
                  },
              )
            }
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SubSectionBackBar(
              title = sectionTitle(currentSection, estimatorMode),
              backLabel = "بازگشت به بخش‌های ${content.title}",
              onBackClick = {
                selectedEquipmentTopicKey = null
                selectedOperationsTopicKey = null
                selectedSectionName = null
              },
              testTag = "unit_back_to_tiles",
            )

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
              val unitAccentColor =
                when (estimatorMode) {
                  PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> SolarSunGold
                  PowerEstimatorMode.COMBINED_CYCLE -> MapnaCyan
                  PowerEstimatorMode.NONE -> EmeraldEco
                }
              val overviewStoryPhoto = remember(content.id, content.imageRes) {
                unitOverviewStoryPhoto(content.id, content.imageRes)
              }
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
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
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  val liveGalleryState by IndGalleryRepository.state.collectAsState()
                  val liveOverviewUrl =
                    remember(content.id, liveGalleryState.photos) {
                      IndGalleryRepository.findPhotosForUnit(content.id, liveGalleryState.photos).firstOrNull()?.imageUrl
                    }
                  InlineStoryPhotoBanner(
                    photo = overviewStoryPhoto,
                    accentColor = unitAccentColor,
                    liveUrlOverride = liveOverviewUrl,
                    modifier = Modifier.padding(top = 2.dp),
                  )
                }
              }

              LiveGalleryUnitSectionStrip(
                unitId = content.id,
                accentColor = unitAccentColor,
                fallbackImageRes = content.imageRes,
              )

              val unitArticles = remember(content.id) { TechnicalArticlesRepository.forUnit(content.id) }
              TechnicalArticlesSection(
                articles = unitArticles,
                headerTitle = "مقالات و منابع علمی معرفی ${content.title}",
                headerSubtitle = "برگرفته از مقالات مهندسی نیروگاه (kordizade)، فولاد ایران (ahanmadan) و فناوری PERED",
                showFiltersAndSearch = false,
              )

              // Process Flow Timeline with Inline Contextual Photos
              if (content.processStages.isNotEmpty()) {
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = "روند عملیات و زنجیره فرآیند",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    content.processStages.forEachIndexed { stageIdx, stage ->
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.size(26.dp)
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
                        Column(
                          modifier = Modifier.weight(1f),
                          verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                          Text(
                            text = stage.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                          )
                          Text(
                            text = stage.description,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                      val dividerPhoto = unitProcessStageDividerPhoto(content.id, stageIdx, content.imageRes)
                      if (dividerPhoto != null && stageIdx < content.processStages.lastIndex) {
                        InlineStoryPhotoBanner(
                          photo = dividerPhoto,
                          accentColor = unitAccentColor,
                          modifier = Modifier.padding(vertical = 2.dp),
                        )
                      }
                    }
                  }
                }
              }

              if (mapPin != null) {
                GoogleMapsLocationCard(
                  pin = mapPin,
                  accentColor =
                    when (estimatorMode) {
                      PowerEstimatorMode.SOLAR, PowerEstimatorMode.SOLAR_FIXED -> SolarSunGold
                      PowerEstimatorMode.COMBINED_CYCLE -> MapnaCyan
                      PowerEstimatorMode.NONE -> EmeraldEco
                    },
                  compact = true,
                )
              }

              // Power Estimator (Cleanly inside Overview when enabled)
              if (estimatorMode != PowerEstimatorMode.NONE && showPowerEstimator) {
                PowerGenerationEstimatorCard(mode = estimatorMode, solarCapacityMw = solarCapacityMw)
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
            AnimatedContent(
              targetState = selectedEquipmentTopicKey,
              transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) },
              label = "equipment_topic_content",
            ) { topicKey ->
              if (topicKey == null) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                  UnitSubSectionTilesGrid(
                    unitTitle = "تجهیزات ${content.title}",
                    tiles = equipmentTiles,
                    headerTitle = "زیرمجموعه‌ها و تجهیزات فنی",
                    headerSubtitle = "برای مشاهده مشخصات فنی، دیتاشیت یا نقشه، کاشی مربوطه را لمس کنید",
                    onSelectTile = { tile -> selectedEquipmentTopicKey = tile.key },
                  )

                  SectionNextButton(
                    label = "بخش بعدی: نکات بهره‌بردار",
                    onClick = {
                      selectedEquipmentTopicKey = null
                      selectedSectionName = UnitDetailSection.OPERATIONS.name
                    },
                  )
                }
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                  val topicTitle = equipmentTiles.firstOrNull { it.key == topicKey }?.title ?: "جزئیات تجهیز"
                  SubSectionBackBar(
                    title = topicTitle,
                    backLabel = "بازگشت به کاشی‌های تجهیزات",
                    onBackClick = { selectedEquipmentTopicKey = null },
                    testTag = "equipment_back_to_tiles",
                  )

                  when {
                    topicKey.startsWith("sub_") -> {
                      val idx = topicKey.removePrefix("sub_").toIntOrNull()?.coerceIn(0, content.subsystems.lastIndex) ?: 0
                      val subsystem = content.subsystems.getOrNull(idx)
                      if (subsystem != null) {
                        val heroImage = subsystemImageRes(content.id, subsystem.tabTitle, content.imageRes)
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
                            Box(
                              modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(14.dp)),
                            ) {
                              DrawableBannerImage(
                                imageRes = heroImage,
                                contentDescription = subsystem.heading,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                              )
                              Box(
                                modifier =
                                  Modifier.fillMaxSize()
                                    .background(
                                      Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                                      ),
                                    ),
                              )
                              Text(
                                text = subsystem.heading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                              )
                            }
                            Text(
                              text = subsystem.summary,
                              style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 19.sp),
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            val (firstSubPhoto, secondSubPhoto) =
                              remember(content.id, subsystem.tabTitle, heroImage) {
                                unitSubsystemStoryPhotos(content.id, subsystem.tabTitle, heroImage)
                              }
                            val subAccent =
                              when (idx % 3) {
                                0 -> MapnaCyan
                                1 -> ChadormaluAmber
                                else -> EmeraldEco
                              }
                            InlineStoryPhotoBanner(
                              photo = firstSubPhoto,
                              accentColor = subAccent,
                            )
                            subsystem.specs.forEachIndexed { specIdx, spec ->
                              Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
                                modifier = Modifier.fillMaxWidth(),
                              ) {
                                Column(
                                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                  verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                  Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                  ) {
                                    Surface(
                                      shape = RoundedCornerShape(8.dp),
                                      color = subAccent.copy(alpha = 0.16f),
                                    ) {
                                      Text(
                                        text = spec.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = subAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                      )
                                    }
                                    Text(
                                      text = spec.value,
                                      style = MaterialTheme.typography.labelLarge,
                                      fontWeight = FontWeight.Bold,
                                      color = MaterialTheme.colorScheme.onSurface,
                                      modifier = Modifier.weight(1f),
                                      textAlign = TextAlign.End,
                                    )
                                  }
                                  if (spec.unit.isNotEmpty()) {
                                    Text(
                                      text = spec.unit,
                                      style = MaterialTheme.typography.bodySmall,
                                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                  }
                                }
                              }
                              if (secondSubPhoto != null && specIdx == 1 && subsystem.specs.size >= 3) {
                                InlineStoryPhotoBanner(
                                  photo = secondSubPhoto,
                                  accentColor = subAccent,
                                )
                              }
                            }
                          }
                        }
                      }
                    }

                    topicKey == "gallery" && unitEquipments.isNotEmpty() -> {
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
                      LiveGalleryUnitSectionStrip(
                        unitId = content.id,
                        accentColor = ChadormaluAmber,
                        fallbackImageRes = content.imageRes,
                      )
                    }

                    topicKey == "accb_map" && estimatorMode == PowerEstimatorMode.SOLAR -> {
                      SolarCombinerBoxSection()
                    }
                  }
                }
              }
            }
          }

          UnitDetailSection.OPERATIONS -> {
            if (estimatorMode == PowerEstimatorMode.SOLAR) {
              AnimatedContent(
                targetState = selectedOperationsTopicKey,
                transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) },
                label = "solar_ops_topic",
              ) { opsKey ->
                if (opsKey == null) {
                  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    UnitSubSectionTilesGrid(
                      unitTitle = "بهره‌برداری نیروگاه خورشیدی",
                      tiles = solarOperationsTiles,
                      headerTitle = "بخش‌های بهره‌برداری و عیب‌یابی",
                      headerSubtitle = "برای مشاهده نکات بهره‌بردار یا ۱۲ رویه عیب‌یابی میدانی، کاشی مربوطه را لمس کنید",
                      onSelectTile = { tile -> selectedOperationsTopicKey = tile.key },
                    )

                    SectionNextButton(
                      label = "بخش بعدی: سولارواش و HSE",
                      onClick = {
                        selectedOperationsTopicKey = null
                        selectedSectionName = UnitDetailSection.SOLAR_WASH.name
                      },
                    )
                  }
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    val opsTitle = solarOperationsTiles.firstOrNull { it.key == opsKey }?.title ?: "بهره‌برداری"
                    SubSectionBackBar(
                      title = opsTitle,
                      backLabel = "بازگشت به کاشی‌های بهره‌برداری",
                      onBackClick = { selectedOperationsTopicKey = null },
                      testTag = "solar_ops_back_to_tiles",
                    )

                    if (opsKey == "notes") {
                      OperationalNotesCard(
                        unitId = content.id,
                        fallbackImageRes = content.imageRes,
                        notes = content.operationalNotes,
                      )
                    } else {
                      SolarTroubleshootingSection()
                    }
                  }
                }
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (content.operationalNotes.isNotEmpty()) {
                  OperationalNotesCard(
                    unitId = content.id,
                    fallbackImageRes = content.imageRes,
                    notes = content.operationalNotes,
                  )
                }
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
  }
}

@DrawableRes
private fun subsystemImageRes(
  unitId: String,
  tabTitle: String,
  @DrawableRes fallback: Int,
): Int {
  val lower = tabTitle.lowercase()
  return when {
    lower.contains("پنل") ->
      when (unitId) {
        "solar_parto" -> R.drawable.img_solar_parto
        "solar_bahabad" -> R.drawable.img_solar_bahabad
        "solar_khezrabad" -> R.drawable.img_solar_khezrabad
        else -> R.drawable.img_solar_power_plant
      }
    lower.contains("اینورتر") || lower.contains("کمباینر") -> R.drawable.img_eq_solar_inverter_1796577611695
    lower.contains("ترکر") || lower.contains("سنسور") || lower.contains("deger") -> R.drawable.img_eq_solar_tracker_1796577653098
    lower.contains("پست") || lower.contains("ترانس") || lower.contains("حفاظت") || lower.contains("کلیدخانه") -> R.drawable.img_eq_substation_tx_1796577611826
    lower.contains("سولارواش") || lower.contains("شستشو") -> R.drawable.img_eq_solar_wash_1796577611245
    lower.contains("بهره‌برداری") || lower.contains("حرارتی") -> R.drawable.img_eq_weather_station_1796577653773
    lower.contains("توربین گاز") || lower.contains("سوخت") || lower.contains("کمپرسور") -> R.drawable.img_eq_gas_turbine_1796577612988
    lower.contains("بویلر") || lower.contains("کندانسور") || lower.contains("acc") || lower.contains("hrsg") -> R.drawable.img_eq_steam_acc_1796577654268
    unitId == "mining" -> R.drawable.img_eq_mining_mill_1796577613351
    unitId == "pelletizing" -> R.drawable.img_eq_pellet_dri_1796577655034
    unitId == "steelmaking" -> R.drawable.img_steel_plant
    unitId == "company_ghadir" -> R.drawable.img_ghadir_dri
    unitId == "company_arfa" -> R.drawable.img_arfa_steel
    unitId == "company_arfa_substation" -> R.drawable.img_arfa_substation
    else -> fallback
  }
}

@Composable
private fun OperationalNotesCard(
  unitId: String,
  @DrawableRes fallbackImageRes: Int,
  notes: List<String>,
) {
  if (notes.isEmpty()) return
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("operational_notes_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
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
      notes.forEachIndexed { index, note ->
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
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
        }
        val inlinePhoto = unitOperationalNotePhoto(unitId, index, fallbackImageRes)
        if (inlinePhoto != null && index < notes.lastIndex) {
          InlineStoryPhotoBanner(
            photo = inlinePhoto,
            accentColor = ChadormaluAmber,
            modifier = Modifier.padding(vertical = 2.dp),
          )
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
private fun PowerGenerationEstimatorCard(
  mode: PowerEstimatorMode,
  solarCapacityMw: Int = 10,
) {
  val isSolar = mode == PowerEstimatorMode.SOLAR || mode == PowerEstimatorMode.SOLAR_FIXED
  var sliderValue by remember(mode) { mutableFloatStateOf(if (isSolar) 8.5f else 85f) }

  val dailyMwh =
    if (isSolar) {
      (solarCapacityMw.toDouble() * sliderValue * 0.85).roundToInt()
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
            if (isSolar) "برآوردگر تولید روزانه واحد $solarCapacityMw مگاواتی خورشیدی"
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
