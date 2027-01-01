package com.example.graphics

import android.content.Context
import com.example.dlc.DlcHubManager
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject

/**
 * Runtime profile loaded from the downloaded Play-safe JSON/GLB files inside
 * `dlc_cache/graphic_engine/{engine}/{version}/`.
 *
 * When a user downloads e.g. Unity 2026 or Unity 2022 (and any rendered GLB/texture assets
 * dropped inside its `renders/` folder), these parameters are applied directly onto the
 * app's native OpenGL ES 3D walkthrough renderer.
 */
data class AppliedGraphicsEngineProfile(
  val variantId: String,
  val engineType: GraphicsEngineType,
  val isLoadedFromDlc: Boolean,
  val pipelineLabel: String,
  val unityEditorTarget: String = "",
  val renderScaleMultiplier: Float = 1.0f,
  val fogMultiplier: Float = 1.0f,
  val aoMultiplier: Float = 1.0f,
  val maxShadowResolution: Int = 4096,
  val anisotropyCap: Float = 16f,
  val reflectionQualityFloor: Int = 0,
  val targetFpsHint: Int = 0,
  val rendersAssetsCount: Int = 0,
  val primaryGlbFile: File? = null,
) {
  val summaryFa: String
    get() =
      if (isLoadedFromDlc) {
        val glbNote = if (primaryGlbFile != null) " • مدل رندر فعال" else ""
        "پروفایل DLC اعمال شد: $pipelineLabel$glbNote"
      } else {
        "موتور بومی $pipelineLabel"
      }
}

object GraphicsProfileApplier {
  private val jsonCodec = Json { ignoreUnknownKeys = true }

  /**
   * Loads the downloaded JSON profile and optional primary GLB render asset for [variantId]
   * from the app's DLC cache directory. Safe on missing files or malformed JSON.
   */
  fun loadDownloadedProfile(context: Context, variantId: String): AppliedGraphicsEngineProfile {
    val variant = GraphicsEngineCatalog.findVariant(variantId)
    val root = DlcHubManager.storageRoot(context).canonicalFile
    val folder = File(root, variant.dlcFolderRelative).canonicalFile
    if (!folder.path.startsWith(root.path + File.separator) || !folder.exists()) {
      return fallbackProfile(variant)
    }

    val engineJson = readJsonObject(File(folder, "engine_profile.json"))
    val pipelineJson = readJsonObject(File(folder, "render_pipeline.json"))
    val rendersJson = readJsonObject(File(folder, "renders/renders_index.json"))
    if (engineJson == null && pipelineJson == null && rendersJson == null) {
      return fallbackProfile(variant)
    }

    val hints = engineJson?.get("runtimeHints") as? JsonObject
    val primaryGlbName = (rendersJson?.get("primaryGlbModel") as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
    val safeGlbFile =
      if (primaryGlbName.isNotEmpty() && !primaryGlbName.contains("..") && !primaryGlbName.startsWith("/")) {
        val lower = primaryGlbName.lowercase()
        if (lower.endsWith(".glb") || lower.endsWith(".gltf")) {
          val candidate = File(File(folder, "renders"), primaryGlbName).canonicalFile
          if (candidate.path.startsWith(folder.path + File.separator) && candidate.isFile) candidate else null
        } else {
          null
        }
      } else {
        null
      }

    val assetsArray = rendersJson?.get("assets") as? JsonArray
    val rendersCount =
      (assetsArray?.size ?: 0) + (if (safeGlbFile != null && (assetsArray?.isEmpty() != false)) 1 else 0)

    return AppliedGraphicsEngineProfile(
      variantId = variant.variantId,
      engineType = variant.engineType,
      isLoadedFromDlc = true,
      pipelineLabel =
        (pipelineJson?.get("pipeline") as? JsonPrimitive)?.contentOrNull
          ?.takeIf { it.isNotBlank() } ?: variant.pipelineLabel,
      unityEditorTarget =
        (engineJson?.get("unityEditorTarget") as? JsonPrimitive)?.contentOrNull.orEmpty(),
      renderScaleMultiplier =
        ((hints?.get("renderScaleMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.65f, 1.15f),
      fogMultiplier =
        ((hints?.get("fogMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.70f, 1.50f),
      aoMultiplier =
        ((hints?.get("aoMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.60f, 1.45f),
      maxShadowResolution =
        ((hints?.get("maxShadowResolution") as? JsonPrimitive)?.intOrNull ?: 4096).coerceIn(512, 4096),
      anisotropyCap =
        ((hints?.get("anisotropyCap") as? JsonPrimitive)?.floatOrNull ?: 16f).coerceIn(1f, 16f),
      reflectionQualityFloor =
        ((hints?.get("reflectionQualityFloor") as? JsonPrimitive)?.intOrNull ?: 0).coerceIn(0, 3),
      targetFpsHint =
        ((hints?.get("targetFpsHint") as? JsonPrimitive)?.intOrNull ?: 0).coerceIn(0, 120),
      rendersAssetsCount = rendersCount,
      primaryGlbFile = safeGlbFile,
    )
  }

  /**
   * Parses a pure JSON string into an [AppliedGraphicsEngineProfile] (used by JVM unit tests
   * and offline verification without Android Context).
   */
  fun parseFromJson(
    variantId: String,
    engineProfileJson: String?,
    renderPipelineJson: String? = null,
    rendersIndexJson: String? = null,
  ): AppliedGraphicsEngineProfile {
    val variant = GraphicsEngineCatalog.findVariant(variantId)
    val engineJson = engineProfileJson?.let { runCatching { jsonCodec.parseToJsonElement(it).jsonObject }.getOrNull() }
    val pipelineJson = renderPipelineJson?.let { runCatching { jsonCodec.parseToJsonElement(it).jsonObject }.getOrNull() }
    val rendersJson = rendersIndexJson?.let { runCatching { jsonCodec.parseToJsonElement(it).jsonObject }.getOrNull() }
    if (engineJson == null && pipelineJson == null && rendersJson == null) return fallbackProfile(variant)

    val hints = engineJson?.get("runtimeHints") as? JsonObject
    val assetsCount = (rendersJson?.get("assets") as? JsonArray)?.size ?: 0
    return AppliedGraphicsEngineProfile(
      variantId = variant.variantId,
      engineType = variant.engineType,
      isLoadedFromDlc = true,
      pipelineLabel =
        (pipelineJson?.get("pipeline") as? JsonPrimitive)?.contentOrNull
          ?.takeIf { it.isNotBlank() } ?: variant.pipelineLabel,
      unityEditorTarget = (engineJson?.get("unityEditorTarget") as? JsonPrimitive)?.contentOrNull.orEmpty(),
      renderScaleMultiplier =
        ((hints?.get("renderScaleMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.65f, 1.15f),
      fogMultiplier =
        ((hints?.get("fogMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.70f, 1.50f),
      aoMultiplier =
        ((hints?.get("aoMultiplier") as? JsonPrimitive)?.floatOrNull ?: 1.0f).coerceIn(0.60f, 1.45f),
      maxShadowResolution =
        ((hints?.get("maxShadowResolution") as? JsonPrimitive)?.intOrNull ?: 4096).coerceIn(512, 4096),
      anisotropyCap =
        ((hints?.get("anisotropyCap") as? JsonPrimitive)?.floatOrNull ?: 16f).coerceIn(1f, 16f),
      reflectionQualityFloor =
        ((hints?.get("reflectionQualityFloor") as? JsonPrimitive)?.intOrNull ?: 0).coerceIn(0, 3),
      targetFpsHint =
        ((hints?.get("targetFpsHint") as? JsonPrimitive)?.intOrNull ?: 0).coerceIn(0, 120),
      rendersAssetsCount = assetsCount,
      primaryGlbFile = null,
    )
  }

  /**
   * Applies a downloaded [AppliedGraphicsEngineProfile] onto a base [GraphicsPresetConfig]
   * so switching between downloaded Unity 2022 vs Unity 2026 (or Unreal UE4/UE5/UE6)
   * visibly adapts render scale, shadows, fog distance, AO, anisotropy, reflections, and target FPS.
   */
  fun applyToPresetConfig(
    base: GraphicsPresetConfig,
    profile: AppliedGraphicsEngineProfile?,
  ): GraphicsPresetConfig {
    if (profile == null || !profile.isLoadedFromDlc) return base
    val scaledRes = (base.renderResolutionScale * profile.renderScaleMultiplier).coerceIn(0.50f, 1.0f)
    val scaledFogStart = (base.fogStart * profile.fogMultiplier).coerceAtLeast(180f)
    val scaledFogEnd = (base.fogEnd * profile.fogMultiplier).coerceAtLeast(scaledFogStart + 260f)
    val scaledAo = (base.aoStrength * profile.aoMultiplier).coerceIn(0.08f, 1.0f)
    val cappedShadow =
      if (base.unityShadowResolution <= 0) 0 else minOf(base.unityShadowResolution, profile.maxShadowResolution)
    val cappedAniso = minOf(base.anisotropyLevel, profile.anisotropyCap).coerceAtLeast(1f)
    val mergedReflection = maxOf(base.reflectionQuality, profile.reflectionQualityFloor).coerceIn(0, 3)
    val mergedFps =
      if (profile.targetFpsHint > 0) minOf(maxOf(base.targetFps, profile.targetFpsHint), 120) else base.targetFps

    return base.copy(
      renderResolutionScale = scaledRes,
      fogStart = scaledFogStart,
      fogEnd = scaledFogEnd,
      aoStrength = scaledAo,
      unityShadowResolution = cappedShadow,
      anisotropyLevel = cappedAniso,
      reflectionQuality = mergedReflection,
      targetFps = mergedFps,
    )
  }

  private fun fallbackProfile(variant: GraphicsEngineVariant): AppliedGraphicsEngineProfile =
    AppliedGraphicsEngineProfile(
      variantId = variant.variantId,
      engineType = variant.engineType,
      isLoadedFromDlc = false,
      pipelineLabel = variant.pipelineLabel,
    )

  private fun readJsonObject(file: File): JsonObject? {
    if (!file.isFile) return null
    return runCatching {
      jsonCodec.parseToJsonElement(file.readText(Charsets.UTF_8)).jsonObject
    }.getOrNull()
  }
}
