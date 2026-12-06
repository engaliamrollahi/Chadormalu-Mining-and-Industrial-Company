package com.example

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.ThemeMode
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.ui.components.AppTopBar
import com.example.ui.screens.AboutCompanyScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IndustrialComplexScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PowerEstimatorMode
import com.example.ui.screens.PowerPlantHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SystemsScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.ChadormaluTheme
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel

private data class BottomTabItem(
  val route: AppSectionRoute,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

// Exact 7 bottom tabs (RTL right-to-left):
// خانه | کتابخانه | سامانه‌ها | پروفایل | راهنما | تنظیمات | درباره
private val mainTabs =
  listOf(
    BottomTabItem(
      route = AppSectionRoute.HOME,
      label = "خانه",
      selectedIcon = Icons.Rounded.Home,
      unselectedIcon = Icons.Outlined.Home,
      testTag = "nav_tab_home",
    ),
    BottomTabItem(
      route = AppSectionRoute.LIBRARY,
      label = "کتابخانه",
      selectedIcon = Icons.Rounded.AutoStories,
      unselectedIcon = Icons.Outlined.AutoStories,
      testTag = "nav_tab_library",
    ),
    BottomTabItem(
      route = AppSectionRoute.SYSTEMS,
      label = "سامانه‌ها",
      selectedIcon = Icons.Rounded.Language,
      unselectedIcon = Icons.Outlined.Language,
      testTag = "nav_tab_systems",
    ),
    BottomTabItem(
      route = AppSectionRoute.PROFILE,
      label = "پروفایل",
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = Icons.Outlined.Person,
      testTag = "nav_tab_profile",
    ),
    BottomTabItem(
      route = AppSectionRoute.GUIDE,
      label = "راهنما",
      selectedIcon = Icons.Rounded.MenuBook,
      unselectedIcon = Icons.Outlined.MenuBook,
      testTag = "nav_tab_guide",
    ),
    BottomTabItem(
      route = AppSectionRoute.SETTINGS,
      label = "تنظیمات",
      selectedIcon = Icons.Rounded.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    ),
    BottomTabItem(
      route = AppSectionRoute.ABOUT,
      label = "درباره",
      selectedIcon = Icons.Rounded.Info,
      unselectedIcon = Icons.Outlined.Info,
      testTag = "nav_tab_about",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      window.decorView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
    }
    enableEdgeToEdge()
    setContent {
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

      val baseDensity = LocalDensity.current
      val scaledDensity =
        Density(
          density = baseDensity.density,
          fontScale = baseDensity.fontScale * prefs.fontScaleMode.scale,
        )

      var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }

      CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalDensity provides scaledDensity,
      ) {
        ChadormaluTheme(darkTheme = isDarkTheme) {
          val navController = rememberNavController()
          val backStackEntry by navController.currentBackStackEntryAsState()
          val currentRouteName = backStackEntry?.destination?.route ?: AppSectionRoute.HOME.name
          val currentRoute =
            runCatching { AppSectionRoute.valueOf(currentRouteName) }
              .getOrDefault(AppSectionRoute.HOME)

          val isRootTab = mainTabs.any { it.route == currentRoute }

          val activeUnitId =
            when (currentRoute) {
              AppSectionRoute.MINING_COMPLEX -> ChadormaluRepository.miningComplexDetail.id
              AppSectionRoute.SOLAR_POWER_PLANT -> ChadormaluRepository.solarPowerPlantDetail.id
              AppSectionRoute.COMBINED_CYCLE_POWER_PLANT -> ChadormaluRepository.combinedCycleDetail.id
              AppSectionRoute.STEELMAKING -> ChadormaluRepository.steelmakingDetail.id
              AppSectionRoute.PELLETIZING_DRI -> ChadormaluRepository.pelletizingDriDetail.id
              else -> null
            }

          LaunchedEffect(activeUnitId) {
            if (activeUnitId != null) {
              appViewModel.markUnitVisited(activeUnitId)
            }
          }

          val (topTitle, topSubtitle) =
            when (currentRoute) {
              AppSectionRoute.HOME -> "شرکت چادرملو" to "مجتمع صنعتی و معدنی"
              AppSectionRoute.LIBRARY -> "کتابخانه تجهیزات" to "جستجو، بارکدخوان، بارکدساز و هوش مصنوعی"
              AppSectionRoute.SYSTEMS -> "سامانه‌ها" to "ورزش چادرملو، تچاد و آسان خرید"
              AppSectionRoute.AI_ASSISTANT -> "هوش مصنوعی" to "دستیار تخصصی چادرملو"
              AppSectionRoute.PROFILE -> "پروفایل کاربری" to prefs.userDepartment
              AppSectionRoute.GUIDE -> "راهنمای برنامه" to "آموزش بخش‌های مختلف سامانه"
              AppSectionRoute.SETTINGS -> "تنظیمات" to "پوسته، خوانایی و ترجیحات برنامه"
              AppSectionRoute.ABOUT -> "درباره برنامه و سازنده" to "معرفی سامانه چادرملو، امکانات و ارتباط مستقیم"
              AppSectionRoute.ABOUT_COMPANY -> "درباره شرکت چادرملو" to "شرکت معدنی و صنعتی چادرملو (سهامی عام)"
              AppSectionRoute.INDUSTRIAL_COMPLEX -> "مجتمع صنعتی" to "اردکان — کیلومتر ۲۵ جاده نائین"
              AppSectionRoute.MINING_COMPLEX -> "مجتمع معدنی" to "۱۸۰ کیلومتری شمال شرقی یزد"
              AppSectionRoute.POWER_PLANT_HUB -> "بخش نیروگاهی" to "خورشیدی و سیکل ترکیبی"
              AppSectionRoute.SOLAR_POWER_PLANT -> "نیروگاه خورشیدی" to "انرژی پاک و تجدیدپذیر"
              AppSectionRoute.COMBINED_CYCLE_POWER_PLANT -> "نیروگاه سیکل ترکیبی" to "بلوک ۴۹۲ مگاواتی سرو"
              AppSectionRoute.STEELMAKING -> "فولاد سازی" to "تولید شمش فولادی اردکان"
              AppSectionRoute.PELLETIZING_DRI -> "گندله‌سازی و احیا مستقیم" to "تأمین آهن اسفنجی"
            }

          fun navigateToTab(route: AppSectionRoute) {
            navController.navigate(route.name) {
              popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
              }
              launchSingleTop = true
              restoreState = true
            }
          }

          BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 720.dp

            Row(modifier = Modifier.fillMaxSize()) {
              if (useNavRail && isRootTab) {
                NavigationRail(
                  modifier = Modifier.fillMaxHeight().statusBarsPadding(),
                  containerColor = MaterialTheme.colorScheme.surface,
                ) {
                  Spacer(modifier = Modifier.weight(1f))
                  mainTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationRailItem(
                      selected = selected,
                      onClick = { navigateToTab(tab.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      },
                      label = {
                        Text(
                          text = tab.label,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      },
                      modifier = Modifier.testTag(tab.testTag),
                    )
                  }
                  Spacer(modifier = Modifier.weight(1f))
                }
              }

              Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                  AppTopBar(
                    title = topTitle,
                    subtitle = topSubtitle,
                    showBackButton = !isRootTab,
                    onBackClick = { navController.popBackStack() },
                    isBookmarked = activeUnitId?.let { it in prefs.bookmarkedUnits },
                    onToggleBookmark = activeUnitId?.let { unitId ->
                      { appViewModel.toggleBookmark(unitId) }
                    },
                    showAboutAccentBadge = currentRoute == AppSectionRoute.ABOUT,
                  )
                },
                bottomBar = {
                  if (!useNavRail && isRootTab) {
                    BottomNavBar(
                      currentRoute = currentRoute,
                      onSelectTab = ::navigateToTab,
                    )
                  }
                },
              ) { innerPadding ->
                NavHost(
                  navController = navController,
                  startDestination = AppSectionRoute.HOME.name,
                  modifier = Modifier.fillMaxSize().padding(innerPadding),
                  enterTransition = { fadeIn(tween(130)) },
                  exitTransition = { fadeOut(tween(100)) },
                  popEnterTransition = { fadeIn(tween(130)) },
                  popExitTransition = { fadeOut(tween(100)) },
                ) {
                  composable(AppSectionRoute.HOME.name) {
                    HomeScreen(
                      hapticsEnabled = prefs.hapticsEnabled,
                      onIndustrialClick = {
                        navController.navigate(AppSectionRoute.INDUSTRIAL_COMPLEX.name)
                      },
                      onMiningClick = {
                        navController.navigate(AppSectionRoute.MINING_COMPLEX.name)
                      },
                      onSolarClick = {
                        navController.navigate(AppSectionRoute.SOLAR_POWER_PLANT.name)
                      },
                      onCombinedCycleClick = {
                        navController.navigate(AppSectionRoute.COMBINED_CYCLE_POWER_PLANT.name)
                      },
                      onSteelmakingClick = {
                        navController.navigate(AppSectionRoute.STEELMAKING.name)
                      },
                      onPelletizingClick = {
                        navController.navigate(AppSectionRoute.PELLETIZING_DRI.name)
                      },
                    )
                  }

                  composable(AppSectionRoute.LIBRARY.name) {
                    LibraryScreen(aiViewModel = aiViewModel)
                  }

                  composable(AppSectionRoute.SYSTEMS.name) {
                    SystemsScreen()
                  }

                  composable(AppSectionRoute.AI_ASSISTANT.name) {
                    AiAssistantScreen(
                      viewModel = aiViewModel,
                      pendingPrompt = pendingAiPrompt,
                      onConsumePendingPrompt = { pendingAiPrompt = null },
                    )
                  }

                  composable(AppSectionRoute.PROFILE.name) {
                    ProfileScreen(
                      prefs = prefs,
                      onUpdateProfile = { name, dept, role, avatar ->
                        appViewModel.updateProfile(name, dept, role, avatar)
                      },
                      onNavigateToUnit = { route ->
                        navController.navigate(route.name)
                      },
                    )
                  }

                  composable(AppSectionRoute.GUIDE.name) {
                    GuideScreen()
                  }

                  composable(AppSectionRoute.SETTINGS.name) {
                    SettingsScreen(
                      prefs = prefs,
                      onThemeModeChange = { appViewModel.setThemeMode(it) },
                      onFontScaleChange = { appViewModel.setFontScaleMode(it) },
                      onHapticsChange = { appViewModel.setHapticsEnabled(it) },
                      onShowEstimatorChange = { appViewModel.setShowPowerEstimator(it) },
                      onResetAll = { appViewModel.resetPreferences() },
                    )
                  }

                  composable(AppSectionRoute.ABOUT.name) {
                    AboutScreen(
                      onOpenCompanyAbout = {
                        navController.navigate(AppSectionRoute.ABOUT_COMPANY.name) {
                          launchSingleTop = true
                        }
                      },
                    )
                  }

                  composable(AppSectionRoute.ABOUT_COMPANY.name) {
                    AboutCompanyScreen()
                  }

                  composable(AppSectionRoute.INDUSTRIAL_COMPLEX.name) {
                    IndustrialComplexScreen(
                      onPowerPlantClick = {
                        navController.navigate(AppSectionRoute.POWER_PLANT_HUB.name)
                      },
                      onSteelmakingClick = {
                        navController.navigate(AppSectionRoute.STEELMAKING.name)
                      },
                      onPelletizingClick = {
                        navController.navigate(AppSectionRoute.PELLETIZING_DRI.name)
                      },
                    )
                  }

                  composable(AppSectionRoute.MINING_COMPLEX.name) {
                    UnitDetailScreen(
                      content = ChadormaluRepository.miningComplexDetail,
                      breadcrumbs = listOf("خانه", "مجتمع معدنی"),
                      showPowerEstimator = prefs.showPowerEstimator,
                    )
                  }

                  composable(AppSectionRoute.POWER_PLANT_HUB.name) {
                    PowerPlantHubScreen(
                      onSolarClick = {
                        navController.navigate(AppSectionRoute.SOLAR_POWER_PLANT.name)
                      },
                      onCombinedCycleClick = {
                        navController.navigate(AppSectionRoute.COMBINED_CYCLE_POWER_PLANT.name)
                      },
                    )
                  }

                  composable(AppSectionRoute.SOLAR_POWER_PLANT.name) {
                    UnitDetailScreen(
                      content = ChadormaluRepository.solarPowerPlantDetail,
                      breadcrumbs = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه خورشیدی"),
                      estimatorMode = PowerEstimatorMode.SOLAR,
                      showPowerEstimator = prefs.showPowerEstimator,
                    )
                  }

                  composable(AppSectionRoute.COMBINED_CYCLE_POWER_PLANT.name) {
                    UnitDetailScreen(
                      content = ChadormaluRepository.combinedCycleDetail,
                      breadcrumbs = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه سیکل ترکیبی"),
                      estimatorMode = PowerEstimatorMode.COMBINED_CYCLE,
                      showPowerEstimator = prefs.showPowerEstimator,
                    )
                  }

                  composable(AppSectionRoute.STEELMAKING.name) {
                    UnitDetailScreen(
                      content = ChadormaluRepository.steelmakingDetail,
                      breadcrumbs = listOf("خانه", "مجتمع صنعتی", "فولاد سازی"),
                      showPowerEstimator = prefs.showPowerEstimator,
                    )
                  }

                  composable(AppSectionRoute.PELLETIZING_DRI.name) {
                    UnitDetailScreen(
                      content = ChadormaluRepository.pelletizingDriDetail,
                      breadcrumbs = listOf("خانه", "مجتمع صنعتی", "گندله‌سازی و احیا مستقیم"),
                      showPowerEstimator = prefs.showPowerEstimator,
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
}

@Composable
private fun BottomNavBar(
  currentRoute: AppSectionRoute,
  onSelectTab: (AppSectionRoute) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
    shadowElevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("bottom_navigation_bar"),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 4.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      mainTabs.forEach { tab ->
        val selected = currentRoute == tab.route
        val tintColor by
          animateColorAsState(
            targetValue =
              if (selected) ChadormaluAmber else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = tween(120),
            label = "nav_tint_${tab.route.name}",
          )

        Column(
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectTab(tab.route) }
              .padding(vertical = 4.dp)
              .testTag(tab.testTag),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .background(if (selected) ChadormaluAmber.copy(alpha = 0.24f) else Color.Transparent)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
              contentDescription = tab.label,
              tint = tintColor,
              modifier = Modifier.size(21.dp),
            )
          }
          Text(
            text = tab.label,
            fontSize = 9.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tintColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
