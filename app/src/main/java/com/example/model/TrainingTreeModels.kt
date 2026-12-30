package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class SchematicType {
  LUBE_OIL_PUMP_DC,
  JACKING_OIL_PUMP,
  LUBE_OIL_SYSTEM_MAIN,
  TURNING_GEAR_HYD,
  HYDRAULIC_160_BAR,
  FUEL_GAS_SKID,
  FUEL_OIL_200KW,
  AIR_INTAKE_BLOWOFF,
  CCW_CLOSED_LOOP,
  IGNITION_PROPANE,
  TSI_VM600_PROTECTION,
  HRSG_BOILER_DRUM,
  STEAM_ACC_CYCLE,
  SUBSTATION_SWY,
  SOLAR_PV_INVERTER,
  SOLAR_TRACKER_EKS1,
  SOLAR_WASH_HYDRAULIC,
  METEO_IPC_NETWORK,
  MINING_ORE_PLANT,
  PELLET_DRI_STEEL,
}

data class TreeEquipmentDetail(
  val chadormaluCode: String,
  val siemensKksCode: String,
  val codeBreakdown: String,
  val kksBreakdown: String,
  val overview: String,
  val roleInSystem: String,
  val workingPrinciple: String,
  val operationNotes: List<String>,
  val sgcAndTrips: List<String>,
  val pidNotes: List<String>,
  val electricalNotes: List<String>,
  val instrumentationNotes: List<String>,
  val schematicType: SchematicType,
)

data class TrainingTreeNode(
  val id: String,
  val codeSegment: String,
  val title: String,
  val subtitle: String,
  val summary: String,
  val badgeText: String,
  @DrawableRes val imageRes: Int,
  val accentColor: Color,
  val children: List<TrainingTreeNode> = emptyList(),
  val detail: TreeEquipmentDetail? = null,
)

object TrainingTreeRepository {

  val roots: List<TrainingTreeNode> by lazy {
    listOf(
      TrainingTreeNode(
        id = "IND",
        codeSegment = "CH-IND",
        title = "بخش صنعتی چادرملو (IND)",
        subtitle = "نیروگاه سیکل ترکیبی سرو، خورشیدی امید، گندله، احیا، فولاد و پست ارفع",
        summary = "ساختار درختی کامل مجتمع‌های صنعتی و نیروگاهی اردکان از کل پلنت تا تک‌تجهیز همراه با کد دوگانه، دیتاشیت و سه نقشه مهندسی.",
        badgeText = "کد IND",
        imageRes = com.example.R.drawable.img_combined_cycle_plant,
        accentColor = com.example.ui.theme.IndustrialCyan,
        children = buildIndustrialTreeChildren(),
      ),
      TrainingTreeNode(
        id = "MIN",
        codeSegment = "CH-MIN",
        title = "بخش معدنی چادرملو (MIN)",
        subtitle = "سنگ‌شکنی اولیه ساغند/معدن، آسیاب‌های SAG و پرعیارسازی تغلیظ",
        summary = "ساختار درختی تجهیزات بهره‌برداری معدن روباز، خردایش سنگین، خطوط ۱ تا ۶ تغلیظ و بازیابی مغناطیسی مگنتیت و هماتیت.",
        badgeText = "کد MIN",
        imageRes = com.example.R.drawable.img_mining_complex,
        accentColor = com.example.ui.theme.ChadormaluAmber,
        children = buildMiningTreeChildren(),
      ),
    )
  }

  private fun buildIndustrialTreeChildren(): List<TrainingTreeNode> =
    listOf(
      ccppTreeNode(),
      solarTreeNode(),
      pelletAndDriTreeNode(),
      steelAndArfaSubstationTreeNode(),
    )

  fun findPathByCode(code: String): List<TrainingTreeNode>? {
    val clean = code.trim()
    if (clean.isEmpty()) return null
    val resolvedCatalogCode = EquipmentCatalog.findByCode(clean)?.code ?: clean
    for (root in roots) {
      val path = findDfs(root, resolvedCatalogCode, clean)
      if (path != null) return path
    }
    return null
  }

  private fun findDfs(
    node: TrainingTreeNode,
    catalogCode: String,
    rawCode: String,
  ): List<TrainingTreeNode>? {
    val d = node.detail
    if (d != null &&
      (d.chadormaluCode.equals(catalogCode, ignoreCase = true) ||
        d.chadormaluCode.equals(rawCode, ignoreCase = true) ||
        d.siemensKksCode.contains(rawCode, ignoreCase = true))
    ) {
      return listOf(node)
    }
    for (child in node.children) {
      val found = findDfs(child, catalogCode, rawCode)
      if (found != null) return listOf(node) + found
    }
    return null
  }
}
