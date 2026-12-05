package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.theme.ChadormaluTheme
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

private data class BottomTabItem(
  val route: AppSectionRoute,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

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
      selectedIcon = Icons.Rounded.MenuBook,
      unselectedIcon = Icons.Outlined.MenuBook,
      testTag = "nav_tab_library",
    ),
    BottomTabItem(
      route = AppSectionRoute.AI_ASSISTANT,
      label = "هوش مصنوعی",
      selectedIcon = Icons.Rounded.AutoAwesome,
      unselectedIcon = Icons.Outlined.AutoAwesome,
      testTag = "nav_tab_ai",
    ),
    BottomTabItem(
      route = AppSectionRoute.PROFILE,
      label = "پروفایل",
      selectedIcon = Icons.Rounded.Person,
      unselectedIcon = Icons.Outlined.Person,
      testTag = "nav_tab_profile",
    ),
    BottomTabItem(
      route = AppSectionRoute.SETTINGS,
      label = "تنظیمات",
      selectedIcon = Icons.Rounded.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      testTag = "nav_tab_settings",
    ),
  )

private val drawerExtraItems =
  listOf(
    BottomTabItem(
      route = AppSectionRoute.GUIDE,
      label = "راهنمای برنامه",
      selectedIcon = Icons.AutoMirrored.Rounded.HelpOutline,
      unselectedIcon = Icons.AutoMirrored.Rounded.HelpOutline,
      testTag = "drawer_item_guide",
    ),
    BottomTabItem(
      route = AppSectionRoute.ABOUT,
      label = "درباره برنامه و شرکت",
      selectedIcon = Icons.Rounded.Info,
      unselectedIcon = Icons.Outlined.Info,
      testTag = "drawer_item_about",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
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
          val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
          val scope = rememberCoroutineScope()
          val backStackEntry by navController.currentBackStackEntryAsState()
          val currentRouteName = backStackEntry?.destination?.route ?: AppSectionRoute.HOME.name
          val currentRoute =
            runCatching { AppSectionRoute.valueOf(currentRouteName) }
              .getOrDefault(AppSectionRoute.HOME)

          val isRootTab =
            currentRoute == AppSectionRoute.HOME ||
              currentRoute == AppSectionRoute.LIBRARY ||
              currentRoute == AppSectionRoute.AI_ASSISTANT ||
              currentRoute == AppSectionRoute.PROFILE ||
              currentRoute == AppSectionRoute.SETTINGS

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
              AppSectionRoute.HOME -> "چادرملو" to "شرکت معدنی و صنعتی"
              AppSectionRoute.LIBRARY -> "کتابخانه" to "جستجو، بارکدخوان و بارکدساز"
              AppSectionRoute.AI_ASSISTANT -> "هوش مصنوعی" to "دستیار تخصصی چادرملو"
              AppSectionRoute.PROFILE -> "پروفایل" to prefs.userDepartment
              AppSectionRoute.SETTINGS -> "تنظیمات" to "پوسته و ترجیحات"
              AppSectionRoute.ABOUT -> "درباره" to "معرفی شرکت و مشخصات برنامه"
              AppSectionRoute.GUIDE -> "راهنما" to "آموزش بخش‌های مختلف سامانه"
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

          fun navigateFromDrawer(route: AppSectionRoute) {
            scope.launch { drawerState.close() }
            if (route == AppSectionRoute.ABOUT || route == AppSectionRoute.GUIDE) {
              navController.navigate(route.name) {
                launchSingleTop = true
              }
            } else {
              navigateToTab(route)
            }
          }

          ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = isRootTab,
            drawerContent = {
              AppDrawerContent(
                currentRoute = currentRoute,
                onSelectDestination = ::navigateFromDrawer,
              )
            },
          ) {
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
                      onMenuClick =
                        if (isRootTab) {
                          { scope.launch { drawerState.open() } }
                        } else {
                          null
                        },
                      isBookmarked = activeUnitId?.let { it in prefs.bookmarkedUnits },
                      onToggleBookmark = activeUnitId?.let { unitId ->
                        { appViewModel.toggleBookmark(unitId) }
                      },
                      showUtilityActions = isRootTab,
                      onGuideClick = {
                        navController.navigate(AppSectionRoute.GUIDE.name) {
                          launchSingleTop = true
                        }
                      },
                      onAboutClick = {
                        navController.navigate(AppSectionRoute.ABOUT.name) {
                          launchSingleTop = true
                        }
                      },
                      isDarkTheme = isDarkTheme,
                      onToggleTheme = {
                        appViewModel.setThemeMode(if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                      },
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
                    enterTransition = { fadeIn() },
                    exitTransition = { fadeOut() },
                  ) {
                    composable(AppSectionRoute.HOME.name) {
                      HomeScreen(
                        userName = prefs.userName,
                        visitedCount = prefs.visitedUnits.size,
                        totalUnitsCount = ChadormaluRepository.allUnits.size,
                        hapticsEnabled = prefs.hapticsEnabled,
                        onIndustrialClick = {
                          navController.navigate(AppSectionRoute.INDUSTRIAL_COMPLEX.name)
                        },
                        onMiningClick = {
                          navController.navigate(AppSectionRoute.MINING_COMPLEX.name)
                        },
                      )
                    }

                    composable(AppSectionRoute.LIBRARY.name) {
                      LibraryScreen(
                        onAskAi = { prompt ->
                          pendingAiPrompt = prompt
                          navigateToTab(AppSectionRoute.AI_ASSISTANT)
                        },
                      )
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

                    composable(AppSectionRoute.SETTINGS.name) {
                      SettingsScreen(
                        prefs = prefs,
                        onThemeModeChange = { appViewModel.setThemeMode(it) },
                        onFontScaleChange = { appViewModel.setFontScaleMode(it) },
                        onHapticsChange = { appViewModel.setHapticsEnabled(it) },
                        onShowEstimatorChange = { appViewModel.setShowPowerEstimator(it) },
                        onOpenGuide = {
                          navController.navigate(AppSectionRoute.GUIDE.name) {
                            launchSingleTop = true
                          }
                        },
                        onOpenAbout = {
                          navController.navigate(AppSectionRoute.ABOUT.name) {
                            launchSingleTop = true
                          }
                        },
                        onResetAll = { appViewModel.resetPreferences() },
                      )
                    }

                    composable(AppSectionRoute.ABOUT.name) {
                      AboutScreen(
                        onOpenGuide = {
                          navController.navigate(AppSectionRoute.GUIDE.name) {
                            launchSingleTop = true
                          }
                        },
                      )
                    }

                    composable(AppSectionRoute.GUIDE.name) {
                      GuideScreen()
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
}

@Composable
private fun AppDrawerContent(
  currentRoute: AppSectionRoute,
  onSelectDestination: (AppSectionRoute) -> Unit,
) {
  ModalDrawerSheet(
    modifier = Modifier.widthIn(max = 310.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .padding(vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
          modifier = Modifier.size(58.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
            contentDescription = "نشان شرکت معدنی و صنعتی چادرملو",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape),
          )
        }
        Column {
          Text(
            text = "شرکت معدنی و صنعتی چادرملو",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "نسخه ${BuildConfig.VERSION_NAME} • کچاد",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
      )

      mainTabs.forEach { tab ->
        val selected = currentRoute == tab.route
        NavigationDrawerItem(
          label = { Text(tab.label, style = MaterialTheme.typography.titleSmall) },
          selected = selected,
          onClick = { onSelectDestination(tab.route) },
          icon = {
            Icon(
              imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
              contentDescription = null,
            )
          },
          modifier = Modifier.padding(horizontal = 12.dp).testTag("drawer_${tab.route.name}"),
        )
      }

      HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
      )

      drawerExtraItems.forEach { item ->
        val selected = currentRoute == item.route
        NavigationDrawerItem(
          label = { Text(item.label, style = MaterialTheme.typography.titleSmall) },
          selected = selected,
          onClick = { onSelectDestination(item.route) },
          icon = {
            Icon(
              imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
              contentDescription = null,
            )
          },
          modifier = Modifier.padding(horizontal = 12.dp).testTag(item.testTag),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun BottomNavBar(
  currentRoute: AppSectionRoute,
  onSelectTab: (AppSectionRoute) -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
    modifier = Modifier.testTag("bottom_navigation_bar"),
  ) {
    mainTabs.forEach { tab ->
      val selected = currentRoute == tab.route
      NavigationBarItem(
        selected = selected,
        onClick = { onSelectTab(tab.route) },
        icon = {
          Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
          )
        },
        label = {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        modifier = Modifier.testTag(tab.testTag),
      )
    }
  }
}
