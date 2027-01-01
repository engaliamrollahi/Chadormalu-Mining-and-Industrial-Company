package com.example.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {
  @Serializable data object Home : AppRoute
  @Serializable data object LiveWalkthrough : AppRoute
  @Serializable data object Library : AppRoute
  @Serializable data object Systems : AppRoute
  @Serializable data object Profile : AppRoute
  @Serializable data object Guide : AppRoute
  @Serializable data object Settings : AppRoute
  @Serializable data object About : AppRoute
  @Serializable data object AboutCompany : AppRoute
  @Serializable data object IndustrialComplex : AppRoute
  @Serializable data object MiningComplex : AppRoute
  @Serializable data object PowerPlantHub : AppRoute
  @Serializable data object SolarPlantsHub : AppRoute
  @Serializable data class SolarPlantDetail(val plantId: String) : AppRoute
  @Serializable data object SolarPowerPlant : AppRoute
  @Serializable data object CombinedCyclePowerPlant : AppRoute
  @Serializable data object PowerGenerationAnalytics : AppRoute
  @Serializable data object Steelmaking : AppRoute
  @Serializable data object PelletizingDri : AppRoute
  @Serializable data class IndustrialCompanyDetail(val companyId: String) : AppRoute
  @Serializable data object AiStudio : AppRoute
  @Serializable data object AchievementsHall : AppRoute
  @Serializable data object ProductionStats : AppRoute
  @Serializable data object VirtualTour : AppRoute
  @Serializable data object CompanyNews : AppRoute
  @Serializable data object SiteView3d : AppRoute
  @Serializable data object Cad3dBlueprints : AppRoute
  @Serializable data object Exam : AppRoute
  @Serializable data object EquipmentSearch : AppRoute
  @Serializable data object RecentChanges : AppRoute
  @Serializable data object AppUpdates : AppRoute
  @Serializable data object Faq : AppRoute
  @Serializable data object Rules : AppRoute
  @Serializable data class AppInfoDetail(val sectionId: String) : AppRoute
  @Serializable data class ChangelogGroup(val groupIndex: Int) : AppRoute
}
