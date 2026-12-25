package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.model.IndustrialCompaniesRepository
import com.example.model.LiveWalkthroughRepository
import com.example.model.SiteView3dRepository
import com.example.model.SolarPlantsPortfolioRepository
import com.example.navigation.AppRoute

enum class GlobalSearchCategory(val labelFa: String) {
  ALL("همه"),
  SECTIONS("بخش‌ها"),
  POWER("نیروگاه‌ها"),
  COMPANIES("شرکت‌ها"),
  VIEW_3D("سه‌بعدی"),
}

data class GlobalSearchItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val category: GlobalSearchCategory,
  val keywords: String,
  val route: AppRoute,
  val accentColor: Color,
  val icon: ImageVector,
)

object GlobalSearchRepository {
  val allItems: List<GlobalSearchItem> by lazy {
    buildList {
      add(
        GlobalSearchItem(
          id = "sec_home",
          title = "صفحه اصلی (خانه)",
          subtitle = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "home خانه اصلی چادرملو کچاد",
          route = AppRoute.Home,
          accentColor = Color(0xFF0EA5E9),
          icon = Icons.Rounded.Home,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_profile",
          title = "پروفایل کاربری و هاب پرسنل",
          subtitle = "شامل پورتال (کتابخانه فنی)، پیمایش ۳بعدی و سامانه‌ها",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "profile پروفایل حساب کاربری پرسنل دستاورد کارنامه",
          route = AppRoute.Profile,
          accentColor = Color(0xFF22C55E),
          icon = Icons.Rounded.Person,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_portal",
          title = "پورتال (کتابخانه فنی)",
          subtitle = "درختواره تجهیزات CH/KKS، نمای ۳بعدی، CAD 3D و آزمون",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "portal library پورتال کتابخانه درختواره kks آزمون بارکد cad",
          route = AppRoute.Library,
          accentColor = Color(0xFFF59E0B),
          icon = Icons.Rounded.AutoStories,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_systems",
          title = "سامانه‌های چادرملو (اتوفیل)",
          subtitle = "ورزش چادرملو، تچاد، آسان خرید، بیمه و سازمانی",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "systems سامانه‌ها تچاد ورزش چادرملو vachad tachad آسان خرید بیمه",
          route = AppRoute.Systems,
          accentColor = Color(0xFF06B6D4),
          icon = Icons.Rounded.Language,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_ai",
          title = "دستیار هوش مصنوعی (Google Gemini)",
          subtitle = "پاسخ‌گویی مهندسی، تحلیل و صوت فارسی/انگلیسی",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "ai gemini هوش مصنوعی جمنای چت دستیار",
          route = AppRoute.AiStudio,
          accentColor = Color(0xFFA855F7),
          icon = Icons.Rounded.AutoAwesome,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_guide",
          title = "راهنمای جامع برنامه",
          subtitle = "روش استفاده، آزمون‌ها و مبدل‌های هوشمند متن",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "guide راهنما آموزش مبدل فینگلیش کیبورد",
          route = AppRoute.Guide,
          accentColor = Color(0xFFF59E0B),
          icon = Icons.AutoMirrored.Rounded.MenuBook,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_settings",
          title = "تنظیمات و شخصی‌سازی",
          subtitle = "۸ بخش: تم، فونت، هوش مصنوعی، صدا، سرعت، زبان و اشتراک",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "settings تنظیمات تم فونت رنگ صدا زبان سرعت باتری",
          route = AppRoute.Settings,
          accentColor = Color(0xFF64748B),
          icon = Icons.Rounded.Settings,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_about",
          title = "درباره برنامه و سازنده",
          subtitle = "معرفی توسعه‌دهنده، ویژگی‌ها، قوانین، سوالات متداول و دستگاه‌ها",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "about درباره سازنده علی امراللهی نسخه قوانین سوالات",
          route = AppRoute.About,
          accentColor = Color(0xFF2563EB),
          icon = Icons.Rounded.Info,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_changelog",
          title = "اعلانات و تاریخچه نسخه‌ها",
          subtitle = "جدیدترین تغییرات سوپر اپلیکیشن چادرملو",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "اعلانات بروزرسانی تغییرات changelog update نسخه جدید",
          route = AppRoute.ChangelogGroup(groupIndex = 5),
          accentColor = Color(0xFFEC4899),
          icon = Icons.Rounded.Notifications,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_industrial",
          title = "مجتمع صنعتی و شرکت‌ها",
          subtitle = "اردکان — کیلومتر ۲۵ جاده نائین و ابرکوه",
          category = GlobalSearchCategory.COMPANIES,
          keywords = "industrial مجتمع صنعتی اردکان شرکت‌ها",
          route = AppRoute.IndustrialComplex,
          accentColor = Color(0xFF06B6D4),
          icon = Icons.Rounded.Factory,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_mining",
          title = "مجتمع معدنی چادرملو",
          subtitle = "یزد — ۱۸۰ کیلومتری شمال شرقی، کنسانتره ۱۰+ میلیون تن",
          category = GlobalSearchCategory.COMPANIES,
          keywords = "mining معدن سنگ آهن کنسانتره ساغند آپاتیت",
          route = AppRoute.MiningComplex,
          accentColor = Color(0xFFD97706),
          icon = Icons.Rounded.Landscape,
        ),
      )
      add(
        GlobalSearchItem(
          id = "pwr_hub",
          title = "بخش نیروگاهی چادرملو",
          subtitle = "۴ نیروگاه خورشیدی (۱۳۰ MW) و سیکل ترکیبی سرو (۴۹۲ MW)",
          category = GlobalSearchCategory.POWER,
          keywords = "power نیروگاه برق تولید انرژی",
          route = AppRoute.PowerPlantHub,
          accentColor = Color(0xFF10B981),
          icon = Icons.Rounded.WbSunny,
        ),
      )
      add(
        GlobalSearchItem(
          id = "pwr_ccpp",
          title = "نیروگاه سیکل ترکیبی سرو",
          subtitle = "۴۹۲ مگاوات ISO • بلوک ۱ و ۲ (V94.2 + HRSG + ACC)",
          category = GlobalSearchCategory.POWER,
          keywords = "ccpp sarv سرو سیکل ترکیبی گازی بخار توربین hrsg v94.2",
          route = AppRoute.CombinedCyclePowerPlant,
          accentColor = Color(0xFF38BDF8),
          icon = Icons.Rounded.Factory,
        ),
      )
      add(
        GlobalSearchItem(
          id = "pwr_analytics",
          title = "نمودارها و آمار تولید انرژی",
          subtitle = "مقایسه نیروگاه‌های خورشیدی و سیکل ترکیبی",
          category = GlobalSearchCategory.POWER,
          keywords = "analytics نمودار تولید انرژی مگاوات آمار",
          route = AppRoute.PowerGenerationAnalytics,
          accentColor = Color(0xFF14B8A6),
          icon = Icons.Rounded.Public,
        ),
      )
      add(
        GlobalSearchItem(
          id = "comp_steel",
          title = "فولادسازی چادرملو",
          subtitle = "تولید ۱ میلیون تن شمش بیلت و بلوم اردکان",
          category = GlobalSearchCategory.COMPANIES,
          keywords = "steel فولاد سازی eaf lf ccm شمش بیلت",
          route = AppRoute.Steelmaking,
          accentColor = Color(0xFF60A5FA),
          icon = Icons.Rounded.Factory,
        ),
      )
      add(
        GlobalSearchItem(
          id = "comp_pellet",
          title = "گندله‌سازی و احیا مستقیم (DRI)",
          subtitle = "۳.۴ م.ت گندله و ۱.۵۵ م.ت آهن اسفنجی MIDREX",
          category = GlobalSearchCategory.COMPANIES,
          keywords = "pellet dri گندله احیا مستقیم آهن اسفنجی میدرکس",
          route = AppRoute.PelletizingDri,
          accentColor = Color(0xFFF97316),
          icon = Icons.Rounded.Factory,
        ),
      )
      SolarPlantsPortfolioRepository.allSolarPlants.forEach { plant ->
        add(
          GlobalSearchItem(
            id = "solar_${plant.id}",
            title = plant.title,
            subtitle = "${plant.capacityMw} MW • ${plant.locationSummary}",
            category = GlobalSearchCategory.POWER,
            keywords = "solar خورشیدی ${plant.title} ${plant.locationSummary}",
            route = AppRoute.SolarPlantDetail(plant.id),
            accentColor = Color(0xFFFBBF24),
            icon = Icons.Rounded.WbSunny,
          ),
        )
      }
      IndustrialCompaniesRepository.allCompanies.forEach { comp ->
        add(
          GlobalSearchItem(
            id = "comp_${comp.id}",
            title = comp.title,
            subtitle = comp.sectorBadge,
            category = GlobalSearchCategory.COMPANIES,
            keywords = "${comp.title} ${comp.sectorBadge} ${comp.shortTag} ${comp.headlineSpec}",
            route = AppRoute.IndustrialCompanyDetail(comp.id),
            accentColor = Color(0xFF38BDF8),
            icon = Icons.Rounded.Factory,
          ),
        )
      }
      add(
        GlobalSearchItem(
          id = "walk_3d",
          title = "پیمایش زنده (جهان‌باز ۳بعدی)",
          subtitle = "${LiveWalkthroughRepository.allWorlds.size} نقشه واقعی چادرملو، سرو، امید، پست و معدن",
          category = GlobalSearchCategory.VIEW_3D,
          keywords = "walkthrough پیمایش زنده سه بعدی جهان باز 3d gta جاده نقشه",
          route = AppRoute.LiveWalkthrough,
          accentColor = Color(0xFF10B981),
          icon = Icons.Rounded.ViewInAr,
        ),
      )
      SiteView3dRepository.allSites.forEach { site ->
        add(
          GlobalSearchItem(
            id = "site3d_${site.id}",
            title = "نمای سه‌بعدی: ${site.titleFa}",
            subtitle = site.subtitleFa,
            category = GlobalSearchCategory.VIEW_3D,
            keywords = "3d سه بعدی ماهواره گوگل ${site.titleFa} ${site.subtitleFa}",
            route = AppRoute.Library,
            accentColor = Color(0xFF22D3EE),
            icon = Icons.Rounded.Public,
          ),
        )
      }
    }
  }

  fun filter(
    query: String,
    category: GlobalSearchCategory = GlobalSearchCategory.ALL,
  ): List<GlobalSearchItem> {
    val norm = query.trim().lowercase()
    return allItems.filter { item ->
      val catMatch = category == GlobalSearchCategory.ALL || item.category == category
      val textMatch =
        norm.isEmpty() ||
          item.title.lowercase().contains(norm) ||
          item.subtitle.lowercase().contains(norm) ||
          item.keywords.lowercase().contains(norm)
      catMatch && textMatch
    }
  }
}

private data class OverlayMenuTileSpec(
  val title: String,
  val icon: ImageVector,
  val tileColor: Color,
  val testTag: String,
  val showLock: Boolean = false,
  val onClick: () -> Unit,
)

@Composable
fun GlobalMenuOverlay(
  visible: Boolean,
  isDarkTheme: Boolean,
  isEn: Boolean,
  isGuestMode: Boolean,
  onDismiss: () -> Unit,
  onNavigate: (AppRoute) -> Unit,
  onToggleTheme: () -> Unit,
  onToggleLanguage: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.96f),
    exit = fadeOut() + scaleOut(targetScale = 0.96f),
  ) {
    BackHandler(enabled = visible, onBack = onDismiss)

    val tiles =
      remember(isEn, isGuestMode) {
        listOf(
          OverlayMenuTileSpec(
            title = if (isEn) "Home" else "صفحه اصلی",
            icon = Icons.Rounded.Home,
            tileColor = Color(0xFF0EA5E9),
            testTag = "overlay_menu_home",
            onClick = { onNavigate(AppRoute.Home) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Profile" else "پروفایل",
            icon = Icons.Rounded.Person,
            tileColor = Color(0xFF10B981),
            testTag = "overlay_menu_profile",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.Profile) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Guide" else "راهنما",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            tileColor = Color(0xFFF59E0B),
            testTag = "overlay_menu_guide",
            onClick = { onNavigate(AppRoute.Guide) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Gemini AI" else "دستیار جمنای",
            icon = Icons.Rounded.AutoAwesome,
            tileColor = Color(0xFFA855F7),
            testTag = "overlay_menu_ai",
            onClick = { onNavigate(AppRoute.AiStudio) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Settings" else "تنظیمات",
            icon = Icons.Rounded.Settings,
            tileColor = Color(0xFF64748B),
            testTag = "overlay_menu_settings",
            onClick = { onNavigate(AppRoute.Settings) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "About Us" else "درباره ما",
            icon = Icons.Rounded.Info,
            tileColor = Color(0xFF2563EB),
            testTag = "overlay_menu_about",
            onClick = { onNavigate(AppRoute.About) },
          ),
        )
      }

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color(0xFF061121).copy(alpha = 0.94f),
                Color(0xFF0B1F38).copy(alpha = 0.93f),
                Color(0xFF040D1A).copy(alpha = 0.96f),
              ),
            ),
          )
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .statusBarsPadding()
          .navigationBarsPadding()
          .testTag("global_menu_overlay"),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .align(Alignment.Center)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Header Row: App Identity Pill + Close X Button
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
            modifier = Modifier.clickable(enabled = false) {},
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                modifier = Modifier.size(26.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
                  contentDescription = null,
                  contentScale = ContentScale.Fit,
                  modifier = Modifier.fillMaxSize().padding(2.dp),
                )
              }
              Text(
                text =
                  if (isEn) "Chadormalu • v${BuildConfig.VERSION_NAME}"
                  else "چادرملو • نسخه ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("global_menu_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = if (isEn) "Close menu" else "بستن منو",
              tint = Color.White,
              modifier = Modifier.size(28.dp),
            )
          }
        }

        // Center 2×3 Glassmorphic Icon Tile Grid
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          tiles.chunked(2).forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              pair.forEach { spec ->
                GlassMenuSquareTile(
                  spec = spec,
                  onClick = {
                    onDismiss()
                    spec.onClick()
                  },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        // Bottom 3 Pill Actions: Theme Toggle, Language Toggle, Notifications/Updates
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassBottomPill(
            label =
              if (isDarkTheme) (if (isEn) "Light" else "روشن")
              else (if (isEn) "Dark" else "تاریک"),
            icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            testTag = "global_menu_theme_pill",
            onClick = onToggleTheme,
          )
          GlassBottomPill(
            label = if (isEn) "فا" else "EN",
            icon = Icons.Rounded.Translate,
            testTag = "global_menu_lang_pill",
            onClick = onToggleLanguage,
          )
          GlassBottomPill(
            label = if (isEn) "Updates" else "اعلانات",
            icon = Icons.Rounded.Notifications,
            testTag = "global_menu_notifications_pill",
            onClick = {
              onDismiss()
              onNavigate(AppRoute.ChangelogGroup(groupIndex = 5))
            },
          )
        }
      }
    }
  }
}

@Composable
private fun GlassMenuSquareTile(
  spec: OverlayMenuTileSpec,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(26.dp),
    color = Color.White.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
    modifier = modifier.aspectRatio(1.06f).minimumInteractiveComponentSize().testTag(spec.testTag),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (spec.showLock) {
        Surface(
          shape = CircleShape,
          color = Color(0xFFF59E0B),
          modifier = Modifier.align(Alignment.TopEnd).padding(12.dp).size(22.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = "قفل مهمان",
              tint = Color(0xFF0F172A),
              modifier = Modifier.size(13.dp),
            )
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
      ) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = spec.tileColor,
          shadowElevation = 6.dp,
          modifier = Modifier.size(58.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = spec.icon,
              contentDescription = spec.title,
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }
        }
        Text(
          text = spec.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = Color.White,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun GlassBottomPill(
  label: String,
  icon: ImageVector,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(50),
    color = Color.White.copy(alpha = 0.11f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
    modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color.White,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun GlobalSearchOverlay(
  visible: Boolean,
  isEn: Boolean,
  onDismiss: () -> Unit,
  onSelectRoute: (AppRoute) -> Unit,
  onAskAi: () -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.97f),
    exit = fadeOut() + scaleOut(targetScale = 0.97f),
  ) {
    BackHandler(enabled = visible, onBack = onDismiss)

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(GlobalSearchCategory.ALL) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(visible) {
      if (visible) {
        runCatching { focusRequester.requestFocus() }
      }
    }

    val results = remember(query, selectedCategory) {
      GlobalSearchRepository.filter(query, selectedCategory)
    }

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Color(0xFF061121).copy(alpha = 0.95f))
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding()
          .testTag("global_search_overlay"),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .align(Alignment.TopCenter)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Search Input Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
              Text(
                text = if (isEn) "Search plants, units, 3D maps, tools..." else "جستجو در نیروگاه‌ها، شرکت‌ها، ۳بعدی و ابزارها...",
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF38BDF8))
            },
            trailingIcon = {
              if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = Color(0xFFCBD5E1))
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.08f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                focusedBorderColor = Color(0xFF38BDF8),
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color(0xFF38BDF8),
              ),
            modifier = Modifier.weight(1f).focusRequester(focusRequester).testTag("global_search_input"),
          )

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("global_search_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = if (isEn) "Close search" else "بستن جستجو",
              tint = Color.White,
            )
          }
        }

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(GlobalSearchCategory.entries) { cat ->
            val selected = selectedCategory == cat
            FilterChip(
              selected = selected,
              onClick = { selectedCategory = cat },
              label = { Text(cat.labelFa, maxLines = 1) },
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = Color.White.copy(alpha = 0.07f),
                  labelColor = Color(0xFFCBD5E1),
                  selectedContainerColor = Color(0xFF0EA5E9).copy(alpha = 0.28f),
                  selectedLabelColor = Color.White,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = Color.White.copy(alpha = 0.15f),
                  selectedBorderColor = Color(0xFF38BDF8),
                ),
            )
          }
        }

        if (results.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.Search, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(36.dp))
              Text(
                text = if (isEn) "No matching results found" else "نتیجه‌ای با این عبارت پیدا نشد",
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
              Button(
                onClick = {
                  onDismiss()
                  onAskAi()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isEn) "Ask Gemini AI" else "پرسیدن از دستیار هوش مصنوعی")
              }
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
          ) {
            items(results, key = { it.id }) { item ->
              Surface(
                onClick = {
                  onDismiss()
                  onSelectRoute(item.route)
                },
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.07f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth().testTag("search_result_${item.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = item.accentColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, item.accentColor.copy(alpha = 0.5f)),
                    modifier = Modifier.size(42.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(item.icon, contentDescription = null, tint = item.accentColor, modifier = Modifier.size(22.dp))
                    }
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = Color.White,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = item.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF94A3B8),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
