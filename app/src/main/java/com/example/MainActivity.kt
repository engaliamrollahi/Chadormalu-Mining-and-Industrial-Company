package com.example

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ai.SmartGreetingHelper
import com.example.ai.configureAppCheck
import com.example.audio.SfxEventType
import com.example.audio.SoundMusicEngine
import com.example.data.AnimationLevel
import com.example.data.AppLanguage
import com.example.data.FirebaseSyncRepository
import com.example.data.ThemeMode
import com.example.graphics.GraphicsBenchmarkClassifier
import com.example.graphics.GraphicsBenchmarkOverlay
import com.example.ui.components.GlobalMenuOverlay
import com.example.ui.components.GlobalSearchOverlay
import com.example.ui.components.GuestLockedSectionGate
import com.example.i18n.AppLocaleContext
import com.example.i18n.LocalAppLocale
import com.example.i18n.UiText
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.model.IndustrialCompaniesRepository
import com.example.model.SolarPlantsPortfolioRepository
import com.example.navigation.AppRoute
import com.example.ui.components.AppTopBar
import com.example.ui.components.PlayInAppUpdateHost
import com.example.ui.components.RoyalGeometricBackdrop
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.ViewInAr
import com.example.dlc.DlcHubManager
import com.example.dlc.DlcRequiredGateCard
import com.example.ui.screens.AboutCompanyScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AchievementsHallScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AppInfoSectionIds
import com.example.ui.screens.AppInfoSectionsScreen
import com.example.ui.screens.AppUpdatesScreen
import com.example.ui.screens.Cad3dBlueprintsGalleryPane
import com.example.ui.screens.ChangelogDetailScreen
import com.example.ui.screens.CompanyNewsScreen
import com.example.ui.screens.EquipmentSearchPane
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.FaqScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RulesScreen
import com.example.ui.screens.IndustrialComplexScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.LiveWalkthroughScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PowerEstimatorMode
import com.example.ui.screens.PowerPlantHubScreen
import com.example.ui.screens.PowerPlantsShowcaseScreen
import com.example.ui.screens.ProductionStatsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecentChangesScreen
import com.example.ui.screens.SearchSubMode
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SiteView3dPane
import com.example.ui.screens.SolarPlantsHubScreen
import com.example.ui.screens.SystemsScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.screens.VirtualTourScreen
import com.example.ui.theme.ChadormaluTheme
import com.example.util.LoginValidationUtil
import com.example.util.PlayInAppUpdateController
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.delay

import com.example.data.UiCelebrationEvent
import com.example.ui.components.CelebrationConfettiOverlay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
    }
    enableEdgeToEdge()
    setContent {
      val context = LocalContext.current
      val appViewModel: AppViewModel = viewModel()
      val aiViewModel: AiAssistantViewModel = viewModel()
      val prefs by appViewModel.uiState.collectAsStateWithLifecycle()

      val systemDark = isSystemInDarkTheme()
      val isDarkTheme =
        when (prefs.themeMode) {
          ThemeMode.SYSTEM -> systemDark
          ThemeMode.DARK -> true
          ThemeMode.LIGHT -> false
        }

      LaunchedEffect(isDarkTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            if (isDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
          navigationBarStyle =
            if (isDarkTheme) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
      }

      // Dynamic Keep Screen On
      LaunchedEffect(prefs.keepScreenOn) {
        if (prefs.keepScreenOn) {
          window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
          window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
      }

      // Live Music & Audio Volume Sync
      LaunchedEffect(prefs.musicEnabled, prefs.selectedTrackIndex, prefs.musicVolume, prefs.sfxVolume) {
        SoundMusicEngine.updateVolumes(prefs.musicVolume, prefs.sfxVolume)
        SoundMusicEngine.syncMusicPlayback(prefs.musicEnabled, prefs.selectedTrackIndex, prefs.musicVolume)
      }

      // Smart Voice Greeting on cold app launch
      var launchGreetingPlayed by rememberSaveable { mutableStateOf(false) }
      LaunchedEffect(Unit) {
        if (!launchGreetingPlayed) {
          delay(750L)
          val latest = appViewModel.uiState.value
          if (latest.voiceGreetingEnabled) {
            SmartGreetingHelper.speakGreeting(context, latest)
          }
          launchGreetingPlayed = true
        }
      }

      val layoutDir = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
      val localeCtx =
        remember(prefs.language, prefs.userGender, prefs.computedAge) {
          AppLocaleContext(language = prefs.language, gender = prefs.userGender, age = prefs.computedAge)
        }

      val baseDensity = LocalDensity.current
      val scaledDensity =
        Density(
          density = baseDensity.density,
          fontScale = baseDensity.fontScale * prefs.fontScaleMode.scale,
        )

      var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }
      var showExitConfirm by remember { mutableStateOf(false) }
      var showGlobalDlcHub by remember { mutableStateOf(false) }
      var expandGraphicEngineDlc by remember { mutableStateOf(false) }
      var dlcRefreshTick by remember { mutableStateOf(0) }
      val dlcStatuses = remember(dlcRefreshTick) { DlcHubManager.readAllLocalStatuses(context) }
      val examInstalled = dlcStatuses["exam"]?.installed == true
      val walkthroughInstalled = dlcStatuses["walkthrough_3d"]?.installed == true
      var activeCelebration by remember { mutableStateOf<UiCelebrationEvent?>(null) }
      var showGraphicsBenchmark by rememberSaveable { mutableStateOf(false) }
      var autoBenchmarkAttempted by rememberSaveable { mutableStateOf(false) }

      LaunchedEffect(appViewModel) {
        appViewModel.celebrations.collect { ev ->
          activeCelebration = ev
          val latest = appViewModel.uiState.value
          SoundMusicEngine.playSfx(SfxEventType.WIN, latest.selectedSfxPackIndex, latest.sfxEnabled, latest.sfxVolume)
        }
      }

      LaunchedEffect(appViewModel) {
        appViewModel.manualBenchmarkRequest.collect {
          if (!showGraphicsBenchmark) {
            showGraphicsBenchmark = true
          }
        }
      }

      LaunchedEffect(prefs.prefsLoaded, prefs.loginCompleted, prefs.benchmarkCompleted, prefs.benchmarkSchemaVersion) {
        if (prefs.prefsLoaded && prefs.loginCompleted && !autoBenchmarkAttempted) {
          val shouldRun =
            GraphicsBenchmarkClassifier.shouldRunFirstLaunchBenchmark(
              benchmarkCompleted = prefs.benchmarkCompleted,
              savedSchemaVersion = prefs.benchmarkSchemaVersion,
            )
          autoBenchmarkAttempted = true
          if (shouldRun && !showGraphicsBenchmark) {
            delay(500L)
            showGraphicsBenchmark = true
          }
        }
      }

      CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalDensity provides scaledDensity,
        LocalAppLocale provides localeCtx,
      ) {
        ChadormaluTheme(
          darkTheme = isDarkTheme,
          highContrast = prefs.highContrastMode,
          palette = prefs.colorPalette,
          customPrimaryHex = prefs.customPrimaryHex,
          customSecondaryHex = prefs.customSecondaryHex,
          fontChoice = prefs.fontChoice,
          customFontPath = prefs.customFontPath,
          cornerStyle = prefs.cardCornerStyle,
          frameStyle = prefs.cardFrameStyle,
          weatherMode = prefs.weatherMode,
          tiles3dEnabled = prefs.tiles3dEnabled,
          speedPreset = prefs.speedPreset,
          animationLevel = prefs.animationLevel,
          graphicsQuality = prefs.graphicsQuality,
          graphicsQualityLevel = prefs.graphicsQualityLevel,
          batterySaver = prefs.batterySaver,
          hapticsEnabled = prefs.hapticsEnabled,
        ) {
          val playUpdateController = remember(context) { PlayInAppUpdateController(context) }
          if (!prefs.prefsLoaded) {
            RoyalGeometricBackdrop {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF38BDF8))
              }
            }
          } else if (!prefs.loginCompleted) {
            BackHandler {
              if (prefs.confirmBeforeExit) showExitConfirm = true else finish()
            }
            LoginScreen(
              initialNationalCode = prefs.personnelNationalCode,
              initialPhoneNumber = prefs.personnelPhoneNumber,
              onPersonnelLogin = { natCode, phone ->
                appViewModel.loginAsPersonnel(natCode, phone)
                val verified = LoginValidationUtil.findVerifiedPersonnel(natCode, phone)
                val msg =
                  if (verified != null) "خوش آمدید ${verified.fullName} • ${verified.role}"
                  else "ورود پرسنل با موفقیت انجام شد"
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
              },
              onGuestLogin = {
                appViewModel.loginAsGuest()
                Toast.makeText(context, "ورود به عنوان مهمان • بخش پروفایل قفل است", Toast.LENGTH_SHORT).show()
              },
            )
          } else {
          val navController = rememberNavController()
          val backStackEntry by navController.currentBackStackEntryAsState()
          val dest = backStackEntry?.destination
          val isHome = dest == null || dest.hasRoute<AppRoute.Home>()
          var showGlobalMenu by rememberSaveable { mutableStateOf(false) }
          var showGlobalSearch by rememberSaveable { mutableStateOf(false) }

          BackHandler(enabled = isHome && !showGlobalMenu && !showGlobalSearch) {
            if (prefs.confirmBeforeExit) showExitConfirm = true else finish()
          }

          val activeUnitId =
            when {
              dest?.hasRoute<AppRoute.MiningComplex>() == true -> ChadormaluRepository.miningComplexDetail.id
              dest?.hasRoute<AppRoute.SolarPowerPlant>() == true -> ChadormaluRepository.solarPowerPlantDetail.id
              dest?.hasRoute<AppRoute.SolarPlantDetail>() == true ->
                backStackEntry?.toRoute<AppRoute.SolarPlantDetail>()?.plantId
              dest?.hasRoute<AppRoute.CombinedCyclePowerPlant>() == true -> ChadormaluRepository.combinedCycleDetail.id
              dest?.hasRoute<AppRoute.Steelmaking>() == true -> ChadormaluRepository.steelmakingDetail.id
              dest?.hasRoute<AppRoute.PelletizingDri>() == true -> ChadormaluRepository.pelletizingDriDetail.id
              dest?.hasRoute<AppRoute.IndustrialCompanyDetail>() == true ->
                backStackEntry?.toRoute<AppRoute.IndustrialCompanyDetail>()?.companyId
              else -> null
            }

          LaunchedEffect(activeUnitId) {
            if (activeUnitId != null) {
              appViewModel.markUnitVisited(activeUnitId)
              if (FirebaseSyncRepository.currentUser() != null) {
                FirebaseSyncRepository.syncVisitedUnit(context, activeUnitId, activeUnitId in prefs.bookmarkedUnits)
              }
            }
          }

          val (topTitle, topSubtitle) =
            when {
              dest == null || dest.hasRoute<AppRoute.Home>() ->
                "سوپر اپلیکیشن چادرملو" to "کچاد • مجتمع معدنی و صنعتی"
              dest.hasRoute<AppRoute.LiveWalkthrough>() ->
                "پیمایش زنده (جهان‌باز ۳بعدی)" to "قدم زدن و رانندگی در نیروگاه‌ها و مجتمع‌های چادرملو"
              dest.hasRoute<AppRoute.Library>() ->
                "پورتال" to "درختواره CH/KKS تجهیزات مجتمع‌ها و نیروگاه‌ها"
              dest.hasRoute<AppRoute.Systems>() -> "سامانه‌ها" to "رفاهی (تچاد، ورزش، بیمه) و سازمانی (ind.chadormalu.ir)"
              dest.hasRoute<AppRoute.SiteView3d>() -> "سایت‌های ۳بعدی" to "نمای سه‌بعدی ۱۳ سایت صنعتی و معدنی"
              dest.hasRoute<AppRoute.Cad3dBlueprints>() -> "نقشه سه‌بعدی" to "گالری ۱۲ نقشه سه‌بعدی CAD"
              dest.hasRoute<AppRoute.Exam>() -> "آزمون تخصصی" to "بانک ۱۰۰۰ سوال ارزشیابی صنعتی و نیروگاهی"
              dest.hasRoute<AppRoute.EquipmentSearch>() -> "جستجو و بارکد" to "اسکنر زنده، کاتالوگ CH/KKS و بارکدساز"
              dest.hasRoute<AppRoute.RecentChanges>() -> "تغییرات اخیر" to "تاریخچه نسخه‌های ۱ تا ${BuildConfig.VERSION_NAME}"
              dest.hasRoute<AppRoute.AiStudio>() -> UiText.aiStudioTitle(localeCtx) to UiText.aiStudioSubtitle(localeCtx)
              dest.hasRoute<AppRoute.Profile>() -> UiText.tabProfile(localeCtx) to prefs.userDepartment
              dest.hasRoute<AppRoute.AchievementsHall>() -> "تالار افتخارات" to "۱۰۰ دستاورد و نشان مهندسی"
              dest.hasRoute<AppRoute.ProductionStats>() -> "نمودار آمار تولید سالانه" to "مقایسه روند تولید ۱۳۹۸ تا ۱۴۰۴ و ظرفیت اسمی"
              dest.hasRoute<AppRoute.VirtualTour>() -> "تور مجازی و گالری پانوراما" to "نماهای تعاملی معدن، کنسانتره، گندله و فولادسازی"
              dest.hasRoute<AppRoute.CompanyNews>() -> "آخرین اخبار و اطلاعیه‌ها" to "به‌روزرسانی آنلاین فید شرکت معدنی و صنعتی چادرملو"
              dest.hasRoute<AppRoute.Guide>() -> UiText.tabGuide(localeCtx) to "آموزش ۰ تا ۱۰۰ کار با نسخه ${BuildConfig.VERSION_NAME}"
              dest.hasRoute<AppRoute.Settings>() -> UiText.settingsTitle(localeCtx) to UiText.settingsSubtitle(localeCtx)
              dest.hasRoute<AppRoute.About>() -> UiText.tabAbout(localeCtx) to "معرفی علی امراللهی، راه‌های ارتباطی و حمایت مالی"
              dest.hasRoute<AppRoute.AppUpdates>() -> "آپدیت و بروزرسانی" to "دریافت و بررسی نسخه جدید از گوگل‌پلی و گیت‌هاب"
              dest.hasRoute<AppRoute.Faq>() -> "سوالات متداول" to "راهنمای سریع پاسخ به سوالات پرتکرار نسخه ${BuildConfig.VERSION_NAME}"
              dest.hasRoute<AppRoute.Rules>() -> "قوانین و مقررات" to "اصول دسترسی، امنیت، DLC ایمن و حریم خصوصی"
              dest.hasRoute<AppRoute.AppInfoDetail>() -> {
                val sid = backStackEntry?.toRoute<AppRoute.AppInfoDetail>()?.sectionId ?: AppInfoSectionIds.FEATURES
                AppInfoSectionIds.titleFor(sid)
              }
              dest.hasRoute<AppRoute.ChangelogGroup>() -> "تاریخچه کامل نسخه‌ها" to "مشاهده با تقویم جلالی و میلادی"
              dest.hasRoute<AppRoute.AboutCompany>() -> "درباره شرکت چادرملو" to "شرکت معدنی و صنعتی چادرملو (سهامی عام)"
              dest.hasRoute<AppRoute.IndustrialComplex>() -> "مجتمع صنعتی و شرکت‌ها" to "اردکان — کیلومتر ۲۵ نائین و ابرکوه"
              dest.hasRoute<AppRoute.MiningComplex>() -> "مجتمع معدنی" to "۱۸۰ کیلومتری شمال شرقی یزد"
              dest.hasRoute<AppRoute.PowerPlantHub>() -> "بخش نیروگاهی" to "۴ خورشیدی (۱۳۰ MW) و سیکل ترکیبی (۴۹۲ MW)"
              dest.hasRoute<AppRoute.SolarPlantsHub>() -> "نیروگاه‌های خورشیدی چادرملو" to "۴ نیروگاه تفکیک‌شده (امید، پرتو، بهاباد و خضرآباد)"
              dest.hasRoute<AppRoute.SolarPlantDetail>() -> {
                val plantId = backStackEntry?.toRoute<AppRoute.SolarPlantDetail>()?.plantId ?: "solar_omid"
                val plant = SolarPlantsPortfolioRepository.findById(plantId)
                plant.title to plant.locationSummary
              }
              dest.hasRoute<AppRoute.PowerGenerationAnalytics>() -> "نیروگاه‌ها و نمودار تولید انرژی" to "کارت‌های اطلاعاتی ۱۳۰ MW خورشیدی و ۴۹۲ MW سرو"
              dest.hasRoute<AppRoute.SolarPowerPlant>() -> "نیروگاه خورشیدی امید" to "انرژی پاک و تجدیدپذیر"
              dest.hasRoute<AppRoute.CombinedCyclePowerPlant>() -> "نیروگاه سیکل ترکیبی" to "بلوک ۴۹۲ مگاواتی سرو"
              dest.hasRoute<AppRoute.Steelmaking>() -> "فولاد سازی چادرملو" to "تولید شمش فولادی اردکان"
              dest.hasRoute<AppRoute.PelletizingDri>() -> "گندله‌سازی و احیا مستقیم" to "تأمین آهن اسفنجی کچاد"
              dest.hasRoute<AppRoute.IndustrialCompanyDetail>() -> {
                val cid = backStackEntry?.toRoute<AppRoute.IndustrialCompanyDetail>()?.companyId ?: ""
                val comp = IndustrialCompaniesRepository.findCompanyById(cid)
                (comp?.title ?: "شرکت صنعتی") to (comp?.sectorBadge ?: "گروه صنعتی چادرملو")
              }
              else -> UiText.superAppTitle(localeCtx) to ""
            }

          fun mapSectionRoute(section: AppSectionRoute): AppRoute =
            when (section) {
              AppSectionRoute.HOME -> AppRoute.Home
              AppSectionRoute.LIBRARY -> AppRoute.Library
              AppSectionRoute.SYSTEMS -> AppRoute.Systems
              AppSectionRoute.AI_ASSISTANT -> AppRoute.AiStudio
              AppSectionRoute.PROFILE -> AppRoute.Profile
              AppSectionRoute.SETTINGS -> AppRoute.Settings
              AppSectionRoute.ABOUT -> AppRoute.About
              AppSectionRoute.ABOUT_COMPANY -> AppRoute.AboutCompany
              AppSectionRoute.GUIDE -> AppRoute.Guide
              AppSectionRoute.INDUSTRIAL_COMPLEX -> AppRoute.IndustrialComplex
              AppSectionRoute.MINING_COMPLEX -> AppRoute.MiningComplex
              AppSectionRoute.POWER_PLANT_HUB -> AppRoute.PowerPlantHub
              AppSectionRoute.SOLAR_POWER_PLANT -> AppRoute.SolarPlantsHub
              AppSectionRoute.COMBINED_CYCLE_POWER_PLANT -> AppRoute.CombinedCyclePowerPlant
              AppSectionRoute.POWER_GENERATION_ANALYTICS -> AppRoute.PowerGenerationAnalytics
              AppSectionRoute.STEELMAKING -> AppRoute.Steelmaking
              AppSectionRoute.PELLETIZING_DRI -> AppRoute.PelletizingDri
            }

          fun navigateToTab(route: AppRoute) {
            SoundMusicEngine.playSfx(SfxEventType.TICK, prefs.selectedSfxPackIndex, prefs.sfxEnabled, prefs.sfxVolume)
            navController.navigate(route) {
              popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
              }
              launchSingleTop = true
            }
          }

          val animMs =
            when {
              prefs.batterySaver || prefs.animationLevel == AnimationLevel.OFF -> 0
              prefs.animationLevel == AnimationLevel.REDUCED -> (110 * prefs.speedPreset.durationScale).toInt()
              else -> (220 * prefs.speedPreset.durationScale).toInt()
            }

          val isLiveWalkthrough = dest?.hasRoute<AppRoute.LiveWalkthrough>() == true

          RoyalGeometricBackdrop {
            Box(modifier = Modifier.fillMaxSize()) {
              Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                  if (!isLiveWalkthrough) {
                    AppTopBar(
                      title = topTitle,
                      subtitle = topSubtitle,
                      showBackButton = !isHome,
                      onBackClick = { navController.popBackStack() },
                      isBookmarked = activeUnitId?.let { it in prefs.bookmarkedUnits },
                      onToggleBookmark = activeUnitId?.let { unitId -> { appViewModel.toggleBookmark(unitId) } },
                      showAboutAccentBadge = dest?.hasRoute<AppRoute.About>() == true,
                      isDarkTheme = isDarkTheme,
                      versionName = BuildConfig.VERSION_NAME,
                      onSearchClick = { showGlobalSearch = true },
                      onToggleTheme = {
                        appViewModel.setThemeMode(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                      },
                      onMenuClick = { showGlobalMenu = true },
                      hudContent = null,
                    )
                  }
                },
              ) { innerPadding ->
                  Box(
                    modifier =
                      if (isLiveWalkthrough) Modifier.fillMaxSize()
                      else Modifier.fillMaxSize().padding(innerPadding),
                  ) {
                  NavHost(
                    navController = navController,
                    startDestination = AppRoute.Home,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                      if (animMs <= 0) fadeIn(tween(0))
                      else fadeIn(tween(animMs)) + slideInHorizontally(tween(animMs)) { it / 6 }
                    },
                    exitTransition = {
                      if (animMs <= 0) fadeOut(tween(0))
                      else fadeOut(tween(animMs)) + slideOutHorizontally(tween(animMs)) { -it / 6 }
                    },
                    popEnterTransition = {
                      if (animMs <= 0) fadeIn(tween(0))
                      else fadeIn(tween(animMs)) + slideInHorizontally(tween(animMs)) { -it / 6 }
                    },
                    popExitTransition = {
                      if (animMs <= 0) fadeOut(tween(0))
                      else fadeOut(tween(animMs)) + slideOutHorizontally(tween(animMs)) { it / 6 }
                    },
                  ) {
                    composable<AppRoute.Home> {
                      HomeScreen(
                        prefs = prefs,
                        hapticsEnabled = prefs.hapticsEnabled,
                        isGuestMode = prefs.isGuestMode,
                        onIndustrialClick = { navController.navigate(AppRoute.IndustrialComplex) },
                        onMiningClick = { navController.navigate(AppRoute.MiningComplex) },
                        onLiveWalkthroughClick = { navigateToTab(AppRoute.LiveWalkthrough) },
                        onLibraryClick = { navigateToTab(AppRoute.Library) },
                        onSystemsClick = { navigateToTab(AppRoute.Systems) },
                        onGuideClick = { navigateToTab(AppRoute.Guide) },
                        onSettingsClick = { navigateToTab(AppRoute.Settings) },
                        onAboutClick = { navigateToTab(AppRoute.About) },
                        onSolarClick = { navController.navigate(AppRoute.SolarPlantsHub) },
                        onCombinedCycleClick = { navController.navigate(AppRoute.CombinedCyclePowerPlant) },
                        onPowerShowcaseClick = { navController.navigate(AppRoute.PowerGenerationAnalytics) },
                        onSteelmakingClick = { navController.navigate(AppRoute.Steelmaking) },
                        onPelletizingClick = { navController.navigate(AppRoute.PelletizingDri) },
                        onAiStudioClick = { navController.navigate(AppRoute.AiStudio) },
                        onProfileClick = { navigateToTab(AppRoute.Profile) },
                      )
                    }

                    composable<AppRoute.LiveWalkthrough> {
                      if (prefs.isGuestMode) {
                        GuestLockedSectionGate(
                          sectionTitle = "نمای سه‌بعدی",
                          testTagPrefix = "live_walkthrough",
                          initialNationalCode = prefs.personnelNationalCode,
                          initialPhoneNumber = prefs.personnelPhoneNumber,
                          onUnlockAsPersonnel = { natCode, phone ->
                            appViewModel.loginAsPersonnel(natCode, phone)
                            Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                          },
                          onGoToHome = { navigateToTab(AppRoute.Home) },
                        )
                      } else if (!walkthroughInstalled) {
                        DlcRequiredGateCard(
                          moduleId = "walkthrough_3d",
                          sectionTitle = "پیمایش زنده ۳بعدی",
                          description = "برای سبک نگه‌داشتن برنامه، فایل‌های مدل، بافت و نقشه‌های پیمایش سه‌بعدی داخل برنامه ذخیره نشده‌اند. در صورت نیاز این بسته را یک‌بار از DLC Manager دانلود کنید.",
                          moduleBadge = "نیاز به دانلود بسته پیمایش ۳بعدی",
                          icon = Icons.Rounded.ViewInAr,
                          accentColor = Color(0xFF14B8A6),
                          testTagPrefix = "walkthrough_3d",
                          onOpenDlcManager = { showGlobalDlcHub = true },
                          onRecheck = { dlcRefreshTick++ },
                          onGoBack = { navController.popBackStack() },
                        )
                      } else {
                        LiveWalkthroughScreen(
                          onBack = { navController.popBackStack() },
                          globalGraphicsLevel = prefs.graphicsQualityLevel,
                          onSelectGlobalGraphicsLevel = { lvl ->
                            appViewModel.setGraphicsQualityLevel(lvl, isManualOverride = true)
                          },
                          onUnityBenchmarkCompleted = { result ->
                            appViewModel.saveBenchmarkResult(result, applyRecommendedIfNoOverride = true)
                          },
                          onUnityRuntimeActiveTierChanged = { activeTier ->
                            appViewModel.setRuntimeActiveQualityLevel(activeTier)
                          },
                          graphicsEngineType = prefs.graphicsEngineType,
                          graphicsEngineVariantId = prefs.graphicsEngineVariantId,
                          onOpenGraphicEngineDlc = {
                            expandGraphicEngineDlc = true
                            showGlobalDlcHub = true
                          },
                        )
                      }
                    }

                    composable<AppRoute.Library> {
                      LibraryScreen(
                        aiViewModel = aiViewModel,
                        appViewModel = appViewModel,
                        prefs = prefs,
                        isGuestLocked = prefs.isGuestMode,
                        initialNationalCode = prefs.personnelNationalCode,
                        initialPhoneNumber = prefs.personnelPhoneNumber,
                        onUnlockAsPersonnel = { natCode, phone ->
                          appViewModel.loginAsPersonnel(natCode, phone)
                          Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                        },
                        onGoToHome = { navigateToTab(AppRoute.Home) },
                      )
                    }
                    composable<AppRoute.Systems> {
                      SystemsScreen(
                        preferHttpForPortals = prefs.preferHttpForPortals,
                        onSetPreferHttpForPortals = appViewModel::setPreferHttpForPortals,
                        isGuestLocked = prefs.isGuestMode,
                        initialNationalCode = prefs.personnelNationalCode,
                        initialPhoneNumber = prefs.personnelPhoneNumber,
                        onUnlockAsPersonnel = { natCode, phone ->
                          appViewModel.loginAsPersonnel(natCode, phone)
                          Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                        },
                        onGoToHome = { navigateToTab(AppRoute.Home) },
                      )
                    }
                    composable<AppRoute.SiteView3d> {
                      BackHandler { navController.popBackStack() }
                      if (prefs.isGuestMode) {
                        GuestLockedSectionGate(
                          sectionTitle = "سایت‌های ۳بعدی",
                          testTagPrefix = "site_view_3d",
                          initialNationalCode = prefs.personnelNationalCode,
                          initialPhoneNumber = prefs.personnelPhoneNumber,
                          onUnlockAsPersonnel = { natCode, phone ->
                            appViewModel.loginAsPersonnel(natCode, phone)
                            Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                          },
                          onGoToHome = { navigateToTab(AppRoute.Home) },
                        )
                      } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                          SiteView3dPane()
                        }
                      }
                    }
                    composable<AppRoute.Cad3dBlueprints> {
                      BackHandler { navController.popBackStack() }
                      if (prefs.isGuestMode) {
                        GuestLockedSectionGate(
                          sectionTitle = "نقشه سه‌بعدی",
                          testTagPrefix = "cad_3d_blueprints",
                          initialNationalCode = prefs.personnelNationalCode,
                          initialPhoneNumber = prefs.personnelPhoneNumber,
                          onUnlockAsPersonnel = { natCode, phone ->
                            appViewModel.loginAsPersonnel(natCode, phone)
                            Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                          },
                          onGoToHome = { navigateToTab(AppRoute.Home) },
                        )
                      } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                          Cad3dBlueprintsGalleryPane()
                        }
                      }
                    }
                    composable<AppRoute.Exam> {
                      BackHandler { navController.popBackStack() }
                      if (prefs.isGuestMode) {
                        GuestLockedSectionGate(
                          sectionTitle = "آزمون تخصصی",
                          testTagPrefix = "exam_standalone",
                          initialNationalCode = prefs.personnelNationalCode,
                          initialPhoneNumber = prefs.personnelPhoneNumber,
                          onUnlockAsPersonnel = { natCode, phone ->
                            appViewModel.loginAsPersonnel(natCode, phone)
                            Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                          },
                          onGoToHome = { navigateToTab(AppRoute.Home) },
                        )
                      } else if (!examInstalled) {
                        DlcRequiredGateCard(
                          moduleId = "exam",
                          sectionTitle = "آزمون تخصصی (۴ سطح)",
                          description = "بسته بانک سوالات آزمون تخصصی به‌صورت پیش‌فرض در برنامه نصب نیست تا حجم برنامه کم بماند. برای دسترسی به سطوح مبتدی، متوسط، سخت و خیلی سخت، این بسته را از DLC Manager دانلود کنید.",
                          moduleBadge = "نیاز به دانلود بسته آزمون (Exam DLC)",
                          icon = Icons.Rounded.Quiz,
                          accentColor = Color(0xFFF43F5E),
                          testTagPrefix = "exam",
                          onOpenDlcManager = { showGlobalDlcHub = true },
                          onRecheck = { dlcRefreshTick++ },
                          onGoBack = { navController.popBackStack() },
                        )
                      } else {
                        ExamScreen(
                          appViewModel = appViewModel,
                          onAskAi = { prompt ->
                            pendingAiPrompt = prompt
                            navController.navigate(AppRoute.AiStudio)
                          },
                        )
                      }
                    }
                    composable<AppRoute.EquipmentSearch> {
                      BackHandler { navController.popBackStack() }
                      if (prefs.isGuestMode) {
                        GuestLockedSectionGate(
                          sectionTitle = "جستجو و بارکد",
                          testTagPrefix = "equipment_search_standalone",
                          initialNationalCode = prefs.personnelNationalCode,
                          initialPhoneNumber = prefs.personnelPhoneNumber,
                          onUnlockAsPersonnel = { natCode, phone ->
                            appViewModel.loginAsPersonnel(natCode, phone)
                            Toast.makeText(context, "دسترسی پرسنل فعال شد", Toast.LENGTH_SHORT).show()
                          },
                          onGoToHome = { navigateToTab(AppRoute.Home) },
                        )
                      } else {
                        var mode by rememberSaveable { mutableStateOf(SearchSubMode.CATALOG) }
                        var genCode by rememberSaveable { mutableStateOf(com.example.model.EquipmentCatalog.items.first().code) }
                        var genLabel by rememberSaveable { mutableStateOf(com.example.model.EquipmentCatalog.items.first().name) }
                        EquipmentSearchPane(
                          activeMode = mode,
                          onModeChange = { mode = it },
                          generatorCode = genCode,
                          onGeneratorCodeChange = { genCode = it },
                          generatorLabel = genLabel,
                          onGeneratorLabelChange = { genLabel = it },
                          onOpenInTrainingTree = { navController.navigate(AppRoute.Library) },
                          onAskAiAboutEquipment = { item ->
                            pendingAiPrompt =
                              "مشخصات فنی، عملکرد و نکات نگهداری تجهیز ${item.name} با کد چادرملو ${item.code} و کد زیمنس ${item.siemensKksCode} در ${item.location} را توضیح بده."
                            navController.navigate(AppRoute.AiStudio)
                          },
                          onAskAiAboutRawCode = { rawCode, matchedItem ->
                            pendingAiPrompt =
                              if (matchedItem != null) {
                                "تجهیز ${matchedItem.name} (کد چادرملو ${matchedItem.code} / KKS ${matchedItem.siemensKksCode}) اسکن شد. کاربرد و نکات بازرسی فنی آن چیست؟"
                              } else {
                                "کد بارکد $rawCode مربوط به چه نوع تجهیز یا استانداردی در صنایع معدنی، نیروگاهی یا KKS زیمنس می‌تواند باشد؟"
                              }
                            navController.navigate(AppRoute.AiStudio)
                          },
                        )
                      }
                    }

                    composable<AppRoute.AiStudio> {
                      BackHandler { navController.popBackStack() }
                      AiAssistantScreen(
                        viewModel = aiViewModel,
                        prefs = prefs,
                        pendingPrompt = pendingAiPrompt,
                        onConsumePendingPrompt = { pendingAiPrompt = null },
                        onQueryConsumed = { appViewModel.consumeEnergyForAi() },
                      )
                    }

                    composable<AppRoute.Profile> {
                      ProfileScreen(
                        prefs = prefs,
                        appViewModel = appViewModel,
                        onNavigateToUnit = { secRoute -> navController.navigate(mapSectionRoute(secRoute)) },
                        onOpenAchievementsHall = { navController.navigate(AppRoute.AchievementsHall) },
                        onOpenLiveWalkthrough = { navController.navigate(AppRoute.LiveWalkthrough) },
                        onOpenSystems = { navController.navigate(AppRoute.Systems) },
                        onOpenLibrary = { navController.navigate(AppRoute.Library) },
                        isGuestLocked = prefs.isGuestMode,
                        initialNationalCode = prefs.personnelNationalCode,
                        initialPhoneNumber = prefs.personnelPhoneNumber,
                        onUnlockAsPersonnel = { natCode, phone ->
                          appViewModel.loginAsPersonnel(natCode, phone)
                          val verified = LoginValidationUtil.findVerifiedPersonnel(natCode, phone)
                          val msg =
                            if (verified != null) "خوش آمدید ${verified.fullName} • پروفایل باز شد"
                            else "دسترسی پرسنل فعال شد • پروفایل باز شد"
                          Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        onGoToHome = { navigateToTab(AppRoute.Home) },
                      )
                    }

                    composable<AppRoute.AchievementsHall> {
                      AchievementsHallScreen(
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                      )
                    }

                    composable<AppRoute.ProductionStats> {
                      BackHandler { navController.popBackStack() }
                      ProductionStatsScreen(
                        animateCharts = !prefs.batterySaver && prefs.animationLevel != AnimationLevel.OFF,
                      )
                    }

                    composable<AppRoute.VirtualTour> {
                      BackHandler { navController.popBackStack() }
                      VirtualTourScreen()
                    }

                    composable<AppRoute.CompanyNews> {
                      BackHandler { navController.popBackStack() }
                      CompanyNewsScreen()
                    }

                    composable<AppRoute.Guide> { GuideScreen(prefs = prefs) }

                    composable<AppRoute.Settings> {
                      SettingsScreen(prefs = prefs, appViewModel = appViewModel)
                    }

                    composable<AppRoute.About> {
                      AboutScreen()
                    }

                    composable<AppRoute.AppUpdates> {
                      BackHandler { navController.popBackStack() }
                      AppUpdatesScreen(
                        playUpdateController = playUpdateController,
                      )
                    }
                    composable<AppRoute.RecentChanges> {
                      BackHandler { navController.popBackStack() }
                      RecentChangesScreen(
                        prefs = prefs,
                        onOpenChangelogGroup = { groupIdx ->
                          navController.navigate(AppRoute.ChangelogGroup(groupIdx))
                        },
                      )
                    }

                    composable<AppRoute.Faq> {
                      BackHandler { navController.popBackStack() }
                      FaqScreen()
                    }

                    composable<AppRoute.Rules> {
                      BackHandler { navController.popBackStack() }
                      RulesScreen()
                    }

                    composable<AppRoute.AppInfoDetail> { backEntry ->
                      BackHandler { navController.popBackStack() }
                      val args = backEntry.toRoute<AppRoute.AppInfoDetail>()
                      AppInfoSectionsScreen(
                        sectionId = args.sectionId,
                        prefs = prefs,
                        appViewModel = appViewModel,
                      )
                    }

                    composable<AppRoute.ChangelogGroup> { backEntry ->
                      val args = backEntry.toRoute<AppRoute.ChangelogGroup>()
                      ChangelogDetailScreen(
                        groupIndex = args.groupIndex,
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                      )
                    }

                    composable<AppRoute.AboutCompany> {
                      BackHandler { navController.popBackStack() }
                      AboutCompanyScreen()
                    }

                    composable<AppRoute.IndustrialComplex> {
                      BackHandler { navController.popBackStack() }
                      IndustrialComplexScreen(
                        onPowerPlantClick = { navController.navigate(AppRoute.PowerPlantHub) },
                        onProductionStatsClick = { navController.navigate(AppRoute.ProductionStats) },
                        onVirtualTourClick = { navController.navigate(AppRoute.VirtualTour) },
                        onCompanyClick = { companyId ->
                          when (companyId) {
                            "steelmaking" -> navController.navigate(AppRoute.Steelmaking)
                            "pelletizing" -> navController.navigate(AppRoute.PelletizingDri)
                            else -> navController.navigate(AppRoute.IndustrialCompanyDetail(companyId))
                          }
                        },
                      )
                    }

                    composable<AppRoute.IndustrialCompanyDetail> { backEntry ->
                      BackHandler { navController.popBackStack() }
                      val args = backEntry.toRoute<AppRoute.IndustrialCompanyDetail>()
                      val company = IndustrialCompaniesRepository.findCompanyById(args.companyId)
                        ?: IndustrialCompaniesRepository.allCompanies.first()
                      UnitDetailScreen(
                        content = company.detailContent,
                        breadcrumbs = listOf("خانه", "مجتمع صنعتی و شرکت‌ها", company.title),
                        showPowerEstimator = false,
                        mapPin = company.mapPin,
                      )
                    }

                    composable<AppRoute.MiningComplex> {
                      BackHandler { navController.popBackStack() }
                      UnitDetailScreen(
                        content = ChadormaluRepository.miningComplexDetail,
                        breadcrumbs = listOf("خانه", "مجتمع معدنی"),
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = IndustrialCompaniesRepository.miningComplexPin,
                      )
                    }

                    composable<AppRoute.PowerPlantHub> {
                      BackHandler { navController.popBackStack() }
                      PowerPlantHubScreen(
                        onSolarClick = { navController.navigate(AppRoute.SolarPlantsHub) },
                        onCombinedCycleClick = { navController.navigate(AppRoute.CombinedCyclePowerPlant) },
                        onPowerShowcaseClick = { navController.navigate(AppRoute.PowerGenerationAnalytics) },
                      )
                    }

                    composable<AppRoute.SolarPlantsHub> {
                      BackHandler { navController.popBackStack() }
                      SolarPlantsHubScreen(
                        onSelectPlant = { plantId -> navController.navigate(AppRoute.SolarPlantDetail(plantId)) },
                      )
                    }

                    composable<AppRoute.SolarPlantDetail> { backEntry ->
                      BackHandler { navController.popBackStack() }
                      val args = backEntry.toRoute<AppRoute.SolarPlantDetail>()
                      val plant = SolarPlantsPortfolioRepository.findById(args.plantId)
                      UnitDetailScreen(
                        content = plant.detailContent,
                        breadcrumbs = listOf("خانه", "نیروگاه", "نیروگاه‌های خورشیدی", plant.title),
                        estimatorMode = if (plant.id == "solar_omid") PowerEstimatorMode.SOLAR else PowerEstimatorMode.SOLAR_FIXED,
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = plant.mapPin,
                        solarCapacityMw = plant.capacityMw,
                      )
                    }

                    composable<AppRoute.PowerGenerationAnalytics> {
                      BackHandler { navController.popBackStack() }
                      LaunchedEffect(Unit) {
                        appViewModel.unlockAchievement("ach_018", 25)
                      }
                      PowerPlantsShowcaseScreen(
                        prefs = prefs,
                        onOpenSolarUnit = { plantId -> navController.navigate(AppRoute.SolarPlantDetail(plantId)) },
                        onOpenCombinedCycleUnit = { navController.navigate(AppRoute.CombinedCyclePowerPlant) },
                      )
                    }

                    composable<AppRoute.SolarPowerPlant> {
                      BackHandler { navController.popBackStack() }
                      UnitDetailScreen(
                        content = ChadormaluRepository.solarPowerPlantDetail,
                        breadcrumbs = listOf("خانه", "نیروگاه", "نیروگاه‌های خورشیدی", "نیروگاه خورشیدی امید"),
                        estimatorMode = PowerEstimatorMode.SOLAR,
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = SolarPlantsPortfolioRepository.omidMapPin,
                        solarCapacityMw = 10,
                      )
                    }

                    composable<AppRoute.CombinedCyclePowerPlant> {
                      BackHandler { navController.popBackStack() }
                      UnitDetailScreen(
                        content = ChadormaluRepository.combinedCycleDetail,
                        breadcrumbs = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه سیکل ترکیبی سرو"),
                        estimatorMode = PowerEstimatorMode.COMBINED_CYCLE,
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = IndustrialCompaniesRepository.sarvCcppPin,
                      )
                    }

                    composable<AppRoute.Steelmaking> {
                      BackHandler { navController.popBackStack() }
                      UnitDetailScreen(
                        content = ChadormaluRepository.steelmakingDetail,
                        breadcrumbs = listOf("خانه", "مجتمع صنعتی", "فولاد سازی چادرملو"),
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = IndustrialCompaniesRepository.mapPinForUnitId("steelmaking"),
                      )
                    }

                    composable<AppRoute.PelletizingDri> {
                      BackHandler { navController.popBackStack() }
                      UnitDetailScreen(
                        content = ChadormaluRepository.pelletizingDriDetail,
                        breadcrumbs = listOf("خانه", "مجتمع صنعتی", "گندله‌سازی و احیا مستقیم کچاد"),
                        showPowerEstimator = prefs.showPowerEstimator,
                        mapPin = IndustrialCompaniesRepository.mapPinForUnitId("pelletizing"),
                      )
                    }
                  }
                  PlayInAppUpdateHost(
                    controller = playUpdateController,
                    modifier = Modifier.align(Alignment.BottomCenter),
                  )
                  }
              }
              GlobalMenuOverlay(
                visible = showGlobalMenu && !isLiveWalkthrough,
                isDarkTheme = isDarkTheme,
                isEn = prefs.language == AppLanguage.ENGLISH,
                isGuestMode = prefs.isGuestMode,
                examInstalled = examInstalled,
                walkthroughInstalled = walkthroughInstalled,
                onDismiss = { showGlobalMenu = false },
                onNavigate = { targetRoute ->
                  when (targetRoute) {
                    AppRoute.Home,
                    AppRoute.Profile,
                    AppRoute.Library,
                    AppRoute.Systems,
                    AppRoute.LiveWalkthrough,
                    AppRoute.Guide,
                    AppRoute.Settings,
                    AppRoute.About,
                    AppRoute.AppUpdates,
                    AppRoute.AiStudio -> navigateToTab(targetRoute)
                    else -> navController.navigate(targetRoute)
                  }
                },
                onOpenRules = { navController.navigate(AppRoute.Rules) },
                onOpenFaq = { navController.navigate(AppRoute.Faq) },
                onOpenDlcManager = { showGlobalDlcHub = true },
                onExitApp = { showExitConfirm = true },
                onToggleTheme = {
                  appViewModel.setThemeMode(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                },
                onToggleLanguage = {
                  val nextLang =
                    if (prefs.language == AppLanguage.ENGLISH) AppLanguage.PERSIAN_FORMAL
                    else AppLanguage.ENGLISH
                  appViewModel.setLanguage(nextLang)
                },
              )
              GlobalSearchOverlay(
                visible = showGlobalSearch && !isLiveWalkthrough,
                isDarkTheme = isDarkTheme,
                isEn = prefs.language == AppLanguage.ENGLISH,
                onDismiss = { showGlobalSearch = false },
                onSelectRoute = { targetRoute ->
                  if (targetRoute == AppRoute.Home) navigateToTab(AppRoute.Home)
                  else navController.navigate(targetRoute)
                },
                onAskAi = { navController.navigate(AppRoute.AiStudio) },
              )
            }
            CelebrationConfettiOverlay(
              event = activeCelebration,
              onDismiss = { activeCelebration = null },
            )
          }
          }

          if (showGraphicsBenchmark) {
            GraphicsBenchmarkOverlay(
              isEnglish = prefs.language == AppLanguage.ENGLISH,
              onComplete = { result ->
                showGraphicsBenchmark = false
                appViewModel.saveBenchmarkResult(
                  result = result,
                  applyRecommendedIfNoOverride = true,
                )
                val msg =
                  if (prefs.language == AppLanguage.ENGLISH) {
                    "Recommended preset: ${result.recommendedLevel.titleEn} (${result.avgFps.toInt()} FPS)"
                  } else {
                    "پیشنهاد گرافیک: ${result.recommendedLevel.titleFa} (${result.avgFps.toInt()} FPS)"
                  }
                runOnUiThread {
                  Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
              },
              onDismissCancelled = {
                showGraphicsBenchmark = false
                if (!prefs.benchmarkCompleted) {
                  appViewModel.skipFirstLaunchBenchmark()
                }
              },
            )
          }

          if (showExitConfirm) {
            AlertDialog(
              onDismissRequest = { showExitConfirm = false },
              title = { Text("خروج از برنامه") },
              text = { Text("آیا مایل به بستن سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو هستید؟") },
              confirmButton = {
                Button(onClick = { showExitConfirm = false; finish() }) { Text("خروج") }
              },
              dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("ماندن در برنامه") }
              },
            )
          }

          if (showGlobalDlcHub) {
            com.example.dlc.DlcHubDialog(
              initialExpandGraphicEngine = expandGraphicEngineDlc,
              onDismiss = {
                showGlobalDlcHub = false
                expandGraphicEngineDlc = false
                dlcRefreshTick++
              },
            )
          }
        }
      }
    }
  }
}

