package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

enum class Cad3dPlantCategory(
  val titleFa: String,
  val shortTitleFa: String,
  val accentColor: Color,
) {
  CCPP(
    titleFa = "نیروگاه سیکل ترکیبی سرو",
    shortTitleFa = "سیکل ترکیبی",
    accentColor = IndustrialCyan,
  ),
  SOLAR(
    titleFa = "نیروگاه‌های خورشیدی چادرملو",
    shortTitleFa = "خورشیدی",
    accentColor = SolarSunGold,
  ),
}

data class Cad3dCalloutPin(
  val number: Int,
  val labelFa: String,
  val kksCode: String,
  val description: String,
  /** Normalized horizontal coordinate [0f..1f] on the blueprint image. */
  val xNorm: Float,
  /** Normalized vertical coordinate [0f..1f] on the blueprint image. */
  val yNorm: Float,
)

data class Cad3dBlueprint(
  val id: String,
  val titleFa: String,
  val subtitleFa: String,
  val kksGroup: String,
  val sourceRef: String,
  val category: Cad3dPlantCategory,
  @DrawableRes val imageRes: Int,
  /** Width / Height ratio matching the generated drawable asset. */
  val aspectRatio: Float,
  val linkedSchematicTypes: List<SchematicType>,
  val callouts: List<Cad3dCalloutPin>,
  val engineeringNote: String,
)

object Cad3dBlueprintsRepository {
  val allBlueprints: List<Cad3dBlueprint> by lazy {
    ccppCad3dBlueprints() + solarCad3dBlueprints()
  }

  val ccppBlueprints: List<Cad3dBlueprint> by lazy {
    allBlueprints.filter { it.category == Cad3dPlantCategory.CCPP }
  }

  val solarBlueprints: List<Cad3dBlueprint> by lazy {
    allBlueprints.filter { it.category == Cad3dPlantCategory.SOLAR }
  }

  fun findById(id: String): Cad3dBlueprint? = allBlueprints.firstOrNull { it.id == id }

  fun findBySchematicType(type: SchematicType): Cad3dBlueprint =
    allBlueprints.firstOrNull { type in it.linkedSchematicTypes }
      ?: allBlueprints.first()
}
