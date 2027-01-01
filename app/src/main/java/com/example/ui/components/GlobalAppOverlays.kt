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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.HelpCenter
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PanoramaHorizontal
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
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
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.IndustrialCompaniesRepository
import com.example.model.LiveWalkthroughRepository
import com.example.model.SiteView3dRepository
import com.example.model.SolarPlantsPortfolioRepository
import com.example.navigation.AppRoute
import com.example.ui.theme.LocalAppVisualConfig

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
          subtitle = "کارت هویت دیجیتال، شاخص عملکرد، مربی AI و همگام‌سازی ابری",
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
          title = "پورتال",
          subtitle = "درختواره تجهیزات CH/KKS",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "portal پورتال درختواره kks تجهیزات",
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
          title = "درباره توسعه دهنده",
          subtitle = "معرفی علی امراللهی، راه‌های ارتباطی و حمایت مالی",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "about درباره توسعه دهنده سازنده علی امراللهی",
          route = AppRoute.About,
          accentColor = Color(0xFF2563EB),
          icon = Icons.Rounded.Info,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_updates",
          title = "آپدیت و بروزرسانی برنامه",
          subtitle = "بررسی زنده گیت‌هاب، فروشگاه‌ها، گوگل‌پلی و تاریخچه نسخه‌ها",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "update اپدیت آپدیت بروزرسانی تغییرات changelog نسخه جدید",
          route = AppRoute.AppUpdates,
          accentColor = Color(0xFF0EA5E9),
          icon = Icons.Rounded.SystemUpdate,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_connected_devices",
          title = "دستگاه های متصل",
          subtitle = "مشاهده و مدیریت گوشی‌ها و نشست‌های متصل",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "devices دستگاه های متصل گوشی نشست",
          route = AppRoute.AppInfoDetail("devices"),
          accentColor = Color(0xFF10B981),
          icon = Icons.Rounded.Devices,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_privacy",
          title = "دسترسی‌ها و حریم خصوصی",
          subtitle = "توضیح شفاف مجوزهای اندروید و امنیت اطلاعات",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "privacy permissions دسترسی حریم خصوصی امنیت",
          route = AppRoute.AppInfoDetail("privacy"),
          accentColor = Color(0xFF1D4ED8),
          icon = Icons.Rounded.Security,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_sources",
          title = "منابع علمی و فنی",
          subtitle = "استانداردها، مقالات و مراجع عمومی نیروگاهی و معدنی",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "sources منابع مقالات استاندارد",
          route = AppRoute.AppInfoDetail("sources"),
          accentColor = Color(0xFF4F46E5),
          icon = Icons.AutoMirrored.Rounded.MenuBook,
        ),
      )
      add(
        GlobalSearchItem(
          id = "sec_features",
          title = "ویژگی‌ها و امکانات برنامه",
          subtitle = "مرور کامل ۲۰ قابلیت سوپر اپلیکیشن چادرملو",
          category = GlobalSearchCategory.SECTIONS,
          keywords = "features ویژگی امکانات",
          route = AppRoute.AppInfoDetail("features"),
          accentColor = Color(0xFF0284C7),
          icon = Icons.Rounded.AutoAwesome,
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
  val showDownloadBadge: Boolean = false,
  val onClick: () -> Unit,
)

@Composable
fun GlobalMenuOverlay(
  visible: Boolean,
  isDarkTheme: Boolean,
  isEn: Boolean,
  isGuestMode: Boolean,
  examInstalled: Boolean = false,
  walkthroughInstalled: Boolean = false,
  onDismiss: () -> Unit,
  onNavigate: (AppRoute) -> Unit,
  onOpenRules: () -> Unit = {},
  onOpenFaq: () -> Unit = {},
  onOpenDlcManager: () -> Unit = {},
  onExitApp: () -> Unit = {},
  onToggleTheme: () -> Unit,
  onToggleLanguage: () -> Unit,
) {
  val visual = LocalAppVisualConfig.current
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + scaleIn(initialScale = 0.96f),
    exit = fadeOut() + scaleOut(targetScale = 0.96f),
  ) {
    BackHandler(enabled = visible, onBack = onDismiss)

    val tiles =
      remember(isEn, isGuestMode, examInstalled, walkthroughInstalled) {
        listOf(
          // Row 1: Core & Account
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
            title = if (isEn) "Systems" else "سامانه‌ها",
            icon = Icons.Rounded.Language,
            tileColor = Color(0xFF06B6D4),
            testTag = "overlay_menu_systems",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.Systems) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Gemini AI" else "هوش مصنوعی",
            icon = Icons.Rounded.AutoAwesome,
            tileColor = Color(0xFFA855F7),
            testTag = "overlay_menu_ai",
            onClick = { onNavigate(AppRoute.AiStudio) },
          ),
          // Row 2: 3D & Virtual Exploration
          OverlayMenuTileSpec(
            title = if (isEn) "3D Tour" else "پیمایش ۳بعدی",
            icon = Icons.Rounded.ViewInAr,
            tileColor = Color(0xFF14B8A6),
            testTag = "overlay_menu_live_walkthrough",
            showLock = isGuestMode,
            showDownloadBadge = !walkthroughInstalled,
            onClick = { onNavigate(AppRoute.LiveWalkthrough) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "3D Sites" else "سایت‌های ۳بعدی",
            icon = Icons.Rounded.Public,
            tileColor = Color(0xFF0284C7),
            testTag = "overlay_menu_site_3d",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.SiteView3d) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "CAD Maps" else "نقشه سه‌بعدی",
            icon = Icons.Rounded.ViewInAr,
            tileColor = Color(0xFF059669),
            testTag = "overlay_menu_cad_3d",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.Cad3dBlueprints) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Panorama" else "تور مجازی",
            icon = Icons.Rounded.PanoramaHorizontal,
            tileColor = Color(0xFFF59E0B),
            testTag = "overlay_menu_virtual_tour",
            onClick = { onNavigate(AppRoute.VirtualTour) },
          ),
          // Row 3: Learning, Exam & Tools
          OverlayMenuTileSpec(
            title = if (isEn) "Portal" else "پورتال",
            icon = Icons.Rounded.AutoStories,
            tileColor = Color(0xFFE08A00),
            testTag = "overlay_menu_portal",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.Library) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Exam" else "آزمون تخصصی",
            icon = Icons.Rounded.Quiz,
            tileColor = Color(0xFFF43F5E),
            testTag = "overlay_menu_exam",
            showLock = isGuestMode,
            showDownloadBadge = !examInstalled,
            onClick = { onNavigate(AppRoute.Exam) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Barcode" else "جستجو و بارکد",
            icon = Icons.Rounded.QrCodeScanner,
            tileColor = Color(0xFF3B82F6),
            testTag = "overlay_menu_barcode",
            showLock = isGuestMode,
            onClick = { onNavigate(AppRoute.EquipmentSearch) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Stats" else "آمار تولید",
            icon = Icons.Rounded.Assessment,
            tileColor = Color(0xFF0D9488),
            testTag = "overlay_menu_production_stats",
            onClick = { onNavigate(AppRoute.ProductionStats) },
          ),
          // Row 4: News, Updates & Downloads
          OverlayMenuTileSpec(
            title = if (isEn) "News" else "اخبار",
            icon = Icons.Rounded.Campaign,
            tileColor = Color(0xFFEA580C),
            testTag = "overlay_menu_news",
            onClick = { onNavigate(AppRoute.CompanyNews) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Changes" else "تغییرات اخیر",
            icon = Icons.Rounded.History,
            tileColor = Color(0xFFEC4899),
            testTag = "overlay_menu_recent_changes",
            onClick = { onNavigate(AppRoute.RecentChanges) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Updates" else "آپدیت",
            icon = Icons.Rounded.SystemUpdate,
            tileColor = Color(0xFF0E7490),
            testTag = "overlay_menu_updates",
            onClick = { onNavigate(AppRoute.AppUpdates) },
          ),
          OverlayMenuTileSpec(
            title = "DLC Manager",
            icon = Icons.Rounded.AutoAwesomeMotion,
            tileColor = Color(0xFF0891B2),
            testTag = "overlay_menu_dlc_manager",
            onClick = onOpenDlcManager,
          ),
          // Row 5: Help, Rules & Privacy
          OverlayMenuTileSpec(
            title = if (isEn) "Guide" else "راهنما",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            tileColor = Color(0xFFD97706),
            testTag = "overlay_menu_guide",
            onClick = { onNavigate(AppRoute.Guide) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "FAQ" else "سوالات متداول",
            icon = Icons.AutoMirrored.Rounded.HelpCenter,
            tileColor = Color(0xFF10B981),
            testTag = "overlay_menu_faq",
            onClick = onOpenFaq,
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Rules" else "قوانین",
            icon = Icons.Rounded.Gavel,
            tileColor = Color(0xFF3B82F6),
            testTag = "overlay_menu_rules",
            onClick = onOpenRules,
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Privacy" else "حریم خصوصی",
            icon = Icons.Rounded.Security,
            tileColor = Color(0xFF1D4ED8),
            testTag = "overlay_menu_privacy",
            onClick = { onNavigate(AppRoute.AppInfoDetail("privacy")) },
          ),
          // Row 6: About & References
          OverlayMenuTileSpec(
            title = if (isEn) "Company" else "درباره شرکت",
            icon = Icons.Rounded.Business,
            tileColor = Color(0xFFD97706),
            testTag = "overlay_menu_company",
            onClick = { onNavigate(AppRoute.AboutCompany) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Developer" else "توسعه‌دهنده",
            icon = Icons.Rounded.Info,
            tileColor = Color(0xFF2563EB),
            testTag = "overlay_menu_about",
            onClick = { onNavigate(AppRoute.About) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Features" else "ویژگی‌ها",
            icon = Icons.Rounded.AutoAwesome,
            tileColor = Color(0xFF0284C7),
            testTag = "overlay_menu_features",
            onClick = { onNavigate(AppRoute.AppInfoDetail("features")) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Sources" else "منابع",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            tileColor = Color(0xFF4F46E5),
            testTag = "overlay_menu_sources",
            onClick = { onNavigate(AppRoute.AppInfoDetail("sources")) },
          ),
          // Row 7: Meta, Devices, Settings & Exit
          OverlayMenuTileSpec(
            title = if (isEn) "Thanks" else "تشکر ویژه",
            icon = Icons.Rounded.Favorite,
            tileColor = Color(0xFF0D9488),
            testTag = "overlay_menu_thanks",
            onClick = { onNavigate(AppRoute.AppInfoDetail("thanks")) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Devices" else "دستگاه‌ها",
            icon = Icons.Rounded.Devices,
            tileColor = Color(0xFF059669),
            testTag = "overlay_menu_connected_devices",
            onClick = { onNavigate(AppRoute.AppInfoDetail("devices")) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Settings" else "تنظیمات",
            icon = Icons.Rounded.Settings,
            tileColor = Color(0xFF64748B),
            testTag = "overlay_menu_settings",
            onClick = { onNavigate(AppRoute.Settings) },
          ),
          OverlayMenuTileSpec(
            title = if (isEn) "Exit" else "خروج",
            icon = Icons.AutoMirrored.Rounded.ExitToApp,
            tileColor = Color(0xFFDC2626),
            testTag = "overlay_menu_exit",
            onClick = onExitApp,
          ),
        )
      }

    val scrimBrush =
      when {
        visual.highContrast && isDarkTheme ->
          Brush.verticalGradient(listOf(Color(0xFF000000), Color(0xFF050505)))
        visual.highContrast && !isDarkTheme ->
          Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8FAFC)))
        isDarkTheme ->
          Brush.verticalGradient(
            listOf(
              Color(0xFF061121).copy(alpha = 0.96f),
              Color(0xFF0B1F38).copy(alpha = 0.95f),
              Color(0xFF040D1A).copy(alpha = 0.97f),
            ),
          )
        else ->
          Brush.verticalGradient(
            listOf(
              Color(0xFFF8FAFC).copy(alpha = 0.98f),
              Color(0xFFEFF4FA).copy(alpha = 0.98f),
              Color(0xFFE2E8F0).copy(alpha = 0.99f),
            ),
          )
      }
    val onOverlay =
      when {
        visual.highContrast && isDarkTheme -> Color.White
        visual.highContrast && !isDarkTheme -> Color.Black
        isDarkTheme -> Color.White
        else -> Color(0xFF0F172A)
      }

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(scrimBrush)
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Header Row: Close X Button only
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("global_menu_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = if (isEn) "Close menu" else "بستن منو",
              tint = onOverlay,
              modifier = Modifier.size(26.dp),
            )
          }
        }

        // Single-screen Non-Scrolling 4x7 Glassmorphic Tile Grid (all 28 unique tiles)
        BoxWithConstraints(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          val cols = 4
          val rowsCount = (tiles.size + cols - 1) / cols
          val gap = if (maxHeight < 520.dp) 5.dp else 7.dp
          val cellW = ((maxWidth - gap * (cols - 1)) / cols.toFloat()).coerceAtLeast(62.dp)
          val cellH = ((maxHeight - gap * (rowsCount - 1)) / rowsCount.toFloat()).coerceAtLeast(52.dp)
          val tileWidth = cellW.coerceAtMost(108.dp)
          val tileHeight = minOf(cellW * 0.96f, cellH).coerceIn(52.dp, 88.dp)

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            tiles.chunked(cols).forEach { rowTiles ->
              Row(
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                rowTiles.forEach { spec ->
                  GlassMenuSquareTile(
                    spec = spec,
                    isDarkTheme = isDarkTheme,
                    tileWidth = tileWidth,
                    tileHeight = tileHeight,
                    onClick = {
                      onDismiss()
                      spec.onClick()
                    },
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

@Composable
private fun GlassMenuSquareTile(
  spec: OverlayMenuTileSpec,
  isDarkTheme: Boolean,
  tileWidth: androidx.compose.ui.unit.Dp,
  tileHeight: androidx.compose.ui.unit.Dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val tileBg = visual.resolvedCardContainer(if (isDarkTheme) Color(0xFF0F1E33) else Color.White)
  val tileBorder = visual.resolvedCardBorder(spec.tileColor)
  val titleColor = visual.resolvedCardContentColor(if (isDarkTheme) Color.White else Color(0xFF0F172A))

  val refSize = minOf(tileWidth, tileHeight)
  val corner = (refSize * 0.22f).coerceIn(12.dp, 20.dp)
  val innerPadH = (tileWidth * 0.06f).coerceIn(4.dp, 8.dp)
  val innerPadV = (tileHeight * 0.07f).coerceIn(3.dp, 8.dp)
  val innerGap = (tileHeight * 0.06f).coerceIn(2.dp, 6.dp)
  val iconBox = (refSize * 0.44f).coerceIn(24.dp, 40.dp)
  val iconCorner = (iconBox * 0.30f).coerceIn(7.dp, 12.dp)
  val iconSize = (iconBox * 0.54f).coerceIn(14.dp, 22.dp)
  val lockPad = (refSize * 0.07f).coerceIn(3.dp, 6.dp)
  val lockSize = (refSize * 0.22f).coerceIn(14.dp, 18.dp)
  val lockIconSize = (lockSize * 0.58f).coerceIn(9.dp, 11.dp)
  val labelStyle =
    MaterialTheme.typography.labelSmall.copy(
      fontSize =
        when {
          refSize < 64.dp -> 9.5.sp
          refSize < 78.dp -> 10.5.sp
          else -> MaterialTheme.typography.labelSmall.fontSize
        },
      lineHeight =
        when {
          refSize < 64.dp -> 12.sp
          else -> MaterialTheme.typography.labelSmall.lineHeight
        },
    )

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(corner),
    color = tileBg,
    border = BorderStroke(visual.resolvedCardBorderWidth, tileBorder),
    shadowElevation = if (isDarkTheme || visual.highContrast) 0.dp else 3.dp,
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .width(tileWidth)
        .height(tileHeight)
        .testTag(spec.testTag),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      if (spec.showDownloadBadge) {
        Surface(
          shape = CircleShape,
          color = Color(0xFF0284C7),
          border = BorderStroke(1.dp, Color.White),
          modifier = Modifier.align(Alignment.TopStart).padding(lockPad).size(lockSize),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.CloudDownload,
              contentDescription = "نیاز به دانلود از DLC",
              tint = Color.White,
              modifier = Modifier.size(lockIconSize),
            )
          }
        }
      }

      if (spec.showLock) {
        Surface(
          shape = CircleShape,
          color = Color(0xFFF59E0B),
          modifier = Modifier.align(Alignment.TopEnd).padding(lockPad).size(lockSize),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = "قفل مهمان",
              tint = Color(0xFF0F172A),
              modifier = Modifier.size(lockIconSize),
            )
          }
        }
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = innerPadH, vertical = innerPadV),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(innerGap, Alignment.CenterVertically),
      ) {
        Surface(
          shape = RoundedCornerShape(iconCorner),
          color = spec.tileColor,
          shadowElevation = 4.dp,
          modifier = Modifier.size(iconBox),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = spec.icon,
              contentDescription = spec.title,
              tint = Color.White,
              modifier = Modifier.size(iconSize),
            )
          }
        }
        Text(
          text = spec.title,
          style = labelStyle,
          fontWeight = FontWeight.SemiBold,
          color = titleColor,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun GlobalSearchOverlay(
  visible: Boolean,
  isDarkTheme: Boolean = true,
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

    val visual = LocalAppVisualConfig.current
    val overlayBg =
      when {
        visual.highContrast && isDarkTheme -> Color(0xFF000000)
        visual.highContrast && !isDarkTheme -> Color(0xFFFFFFFF)
        isDarkTheme -> Color(0xFF061121).copy(alpha = 0.96f)
        else -> Color(0xFFF8FAFC).copy(alpha = 0.98f)
      }
    val cardBg = visual.resolvedCardContainer(if (isDarkTheme) Color(0xFF0F1E33) else Color.White)
    val cardBorder = visual.resolvedCardBorder(visual.primaryAccent)
    val titleInk = visual.resolvedCardContentColor(if (isDarkTheme) Color.White else Color(0xFF0F172A))
    val mutedInk = visual.resolvedCardSubtextColor(if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155))
    val accentBlue = visual.resolvedActionColor(if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7))

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(overlayBg)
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
                color = mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(Icons.Rounded.Search, contentDescription = null, tint = accentBlue)
            },
            trailingIcon = {
              if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "پاک کردن", tint = mutedInk)
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.White,
                unfocusedContainerColor = if (isDarkTheme) Color.White.copy(alpha = 0.06f) else Color.White,
                focusedBorderColor = accentBlue,
                unfocusedBorderColor = cardBorder,
                focusedTextColor = titleInk,
                unfocusedTextColor = titleInk,
                cursorColor = accentBlue,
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
              tint = titleInk,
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
                  containerColor = cardBg,
                  labelColor = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155),
                  selectedContainerColor = accentBlue.copy(alpha = if (isDarkTheme) 0.28f else 0.18f),
                  selectedLabelColor = titleInk,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = cardBorder,
                  selectedBorderColor = accentBlue,
                ),
            )
          }
        }

        if (results.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Rounded.Search, contentDescription = null, tint = mutedInk, modifier = Modifier.size(36.dp))
              Text(
                text = if (isEn) "No matching results found" else "نتیجه‌ای با این عبارت پیدا نشد",
                style = MaterialTheme.typography.titleSmall,
                color = titleInk,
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
                color = cardBg,
                border = BorderStroke(1.dp, cardBorder),
                shadowElevation = if (isDarkTheme) 0.dp else 2.dp,
                modifier = Modifier.fillMaxWidth().testTag("search_result_${item.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = item.accentColor.copy(alpha = if (isDarkTheme) 0.22f else 0.14f),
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
                      color = titleInk,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = item.subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = mutedInk,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = mutedInk,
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
