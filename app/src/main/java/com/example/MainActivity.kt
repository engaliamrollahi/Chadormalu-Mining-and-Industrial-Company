package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppSectionRoute
import com.example.model.ChadormaluRepository
import com.example.ui.components.CorporateTopBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IndustrialComplexScreen
import com.example.ui.screens.PowerEstimatorMode
import com.example.ui.screens.PowerPlantHubScreen
import com.example.ui.screens.UnitDetailScreen
import com.example.ui.theme.ChadormaluTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val systemDark = isSystemInDarkTheme()
      var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ChadormaluTheme(darkTheme = isDarkTheme) {
          val navController = rememberNavController()
          val backStackEntry by navController.currentBackStackEntryAsState()
          val currentRoute = backStackEntry?.destination?.route
          val showBack = currentRoute != null && currentRoute != AppSectionRoute.HOME.name

          Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
              CorporateTopBar(
                showBackButton = showBack,
                onBackClick = { navController.popBackStack() },
                isDarkTheme = isDarkTheme,
                onToggleTheme = { isDarkTheme = !isDarkTheme },
              )
            },
          ) { innerPadding ->
            NavHost(
              navController = navController,
              startDestination = AppSectionRoute.HOME.name,
              modifier = Modifier.fillMaxSize().padding(innerPadding),
              enterTransition = { slideInHorizontally { -it / 4 } + fadeIn() },
              exitTransition = { slideOutHorizontally { it / 4 } + fadeOut() },
              popEnterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
              popExitTransition = { slideOutHorizontally { -it / 4 } + fadeOut() },
            ) {
              composable(AppSectionRoute.HOME.name) {
                HomeScreen(
                  onIndustrialClick = {
                    navController.navigate(AppSectionRoute.INDUSTRIAL_COMPLEX.name)
                  },
                  onMiningClick = {
                    navController.navigate(AppSectionRoute.MINING_COMPLEX.name)
                  },
                )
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
                )
              }

              composable(AppSectionRoute.COMBINED_CYCLE_POWER_PLANT.name) {
                UnitDetailScreen(
                  content = ChadormaluRepository.combinedCycleDetail,
                  breadcrumbs = listOf("خانه", "مجتمع صنعتی", "نیروگاه", "نیروگاه سیکل ترکیبی"),
                  estimatorMode = PowerEstimatorMode.COMBINED_CYCLE,
                )
              }

              composable(AppSectionRoute.STEELMAKING.name) {
                UnitDetailScreen(
                  content = ChadormaluRepository.steelmakingDetail,
                  breadcrumbs = listOf("خانه", "مجتمع صنعتی", "فولاد سازی"),
                )
              }

              composable(AppSectionRoute.PELLETIZING_DRI.name) {
                UnitDetailScreen(
                  content = ChadormaluRepository.pelletizingDriDetail,
                  breadcrumbs = listOf("خانه", "مجتمع صنعتی", "گندله‌سازی و احیا مستقیم"),
                )
              }
            }
          }
        }
      }
    }
  }
}
