package com.example.graphics

import com.example.data.GraphicsQuality
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Origin of a benchmark result so the UI and analytics NEVER confuse the standalone
 * Android OpenGL ES diagnostic baseline with a genuine Unity 6 LTS URP scene benchmark.
 */
enum class BenchmarkSource(val labelFa: String, val labelEn: String) {
  UNITY_SCENE("صحنه واقعی Unity", "Unity Scene"),
  ANDROID_GLES_DIAGNOSTIC("تشخیص عمومی OpenGL ES", "Android GLES Diagnostic"),
  FALLBACK_UNAVAILABLE("پیش‌فرض ایمن (عدم دسترسی)", "Safe Fallback"),
  ;

  companion object {
    fun fromStorageName(raw: String?, fallback: BenchmarkSource = ANDROID_GLES_DIAGNOSTIC): BenchmarkSource =
      entries.firstOrNull { it.name == raw } ?: fallback
  }
}

/**
 * Honest provenance label for timing metrics. Never report CPU frame delta as GPU timing.
 */
enum class MetricMeasurementSource(val labelFa: String, val labelEn: String) {
  DIRECTLY_MEASURED("اندازه‌گیری مستقیم", "Directly Measured"),
  ESTIMATED("تخمینی", "Estimated"),
  UNAVAILABLE("ناموجود در این API", "Unavailable"),
  ;

  companion object {
    fun fromStorageName(raw: String?, fallback: MetricMeasurementSource = UNAVAILABLE): MetricMeasurementSource =
      entries.firstOrNull { it.name == raw } ?: fallback
  }
}

/**
 * Centralized 10-tier graphics quality system driving the Unity 6 LTS URP scene
 * (`UnityGraphicsPresets.cs`), the OpenGL ES 3D simulation renderer, and app-wide visual effects.
 */
enum class GraphicsQualityLevel(
  val tierIndex: Int,
  val titleFa: String,
  val titleEn: String,
  val summaryFa: String,
  val summaryEn: String,
) {
  VERY_LOW(
    tierIndex = 1,
    titleFa = "بسیار پایین",
    titleEn = "Very Low",
    summaryFa = "حداکثر صرفه‌جویی باتری و پایداری برای دستگاه‌های بسیار ضعیف",
    summaryEn = "Maximum battery savings and stability for entry-level devices",
  ),
  LOW(
    tierIndex = 2,
    titleFa = "پایین",
    titleEn = "Low",
    summaryFa = "رندر سبک با سایه‌های سخت کوتاه‌برد و وضوح کاهش‌یافته",
    summaryEn = "Light rendering with short hard shadows and reduced resolution",
  ),
  LOW_PLUS(
    tierIndex = 3,
    titleFa = "پایین+",
    titleEn = "Low+",
    summaryFa = "وضوح متعادل‌تر، FXAA پایه و جزئیات مناسب برای نرخ فریم پایدار",
    summaryEn = "Balanced clarity, basic FXAA, and steady frame delivery",
  ),
  MEDIUM_LOW(
    tierIndex = 4,
    titleFa = "متوسط رو به پایین",
    titleEn = "Medium-Low",
    summaryFa = "بافت‌های میان‌رده، پس‌پردازش سبک و گردوغبار محدود",
    summaryEn = "Mid-size textures, light color grading, and capped desert dust",
  ),
  MEDIUM(
    tierIndex = 5,
    titleFa = "متوسط",
    titleEn = "Medium",
    summaryFa = "تعادل بهینه بین سایه‌های نرم، HDR/ACES، گرما و مصرف باتری",
    summaryEn = "Balanced soft shadows, HDR/ACES tone mapping, thermals, and battery",
  ),
  MEDIUM_HIGH(
    tierIndex = 6,
    titleFa = "متوسط رو به بالا",
    titleEn = "Medium-High",
    summaryFa = "بازتاب پروب HDR، فیلتر ناهمسانگرد ۴x و دید دورتر",
    summaryEn = "HDR reflection probe, 4x anisotropy, and extended view distance",
  ),
  HIGH(
    tierIndex = 7,
    titleFa = "بالا",
    titleEn = "High",
    summaryFa = "سایه‌های ۲۰۴۸ نرم، SMAA متوسط و جزئیات کامل سازه‌های نیروگاه",
    summaryEn = "2048 soft shadows, SMAA Medium, and full industrial plant detail",
  ),
  VERY_HIGH(
    tierIndex = 8,
    titleFa = "بسیار بالا",
    titleEn = "Very High",
    summaryFa = "وضوح بومی کامل، ۴ آبشار سایه و بازتاب پروب ۲۵۶ HDR",
    summaryEn = "Native resolution, 4 shadow cascades, and 256 HDR reflection probe",
  ),
  ULTRA(
    tierIndex = 9,
    titleFa = "فوق‌العاده",
    titleEn = "Ultra",
    summaryFa = "SMAA بالا، فیلتر ۱۶x، تراکم بالای زمین و هدف ۹۰ فریم",
    summaryEn = "SMAA High, 16x anisotropy, dense terrain, and 90 FPS target",
  ),
  MAXIMUM(
    tierIndex = 10,
    titleFa = "حداکثر",
    titleEn = "Maximum",
    summaryFa = "تمام پارامترها فعال: سایه ۴۰۹۶، فیلتر ۱۶x، دید ۴۲۰ متر و هدف ۱۲۰ فریم",
    summaryEn = "All parameters unlocked: 4096 shadows, 16x anisotropy, 420m draw, 120 FPS",
  );

  fun label(isEnglish: Boolean): String = if (isEnglish) titleEn else titleFa
  fun summary(isEnglish: Boolean): String = if (isEnglish) summaryEn else summaryFa

  fun config(): GraphicsPresetConfig = GraphicsPresetCatalog.configFor(this)

  fun toLegacyGraphicsQuality(): GraphicsQuality =
    when (this) {
      VERY_LOW, LOW, LOW_PLUS -> GraphicsQuality.LOW
      MEDIUM_LOW, MEDIUM, MEDIUM_HIGH -> GraphicsQuality.BALANCED
      HIGH, VERY_HIGH, ULTRA, MAXIMUM -> GraphicsQuality.HIGH
    }

  companion object {
    fun fromTierIndex(tierIndex: Int): GraphicsQualityLevel {
      val clamped = tierIndex.coerceIn(1, 10)
      return entries.first { it.tierIndex == clamped }
    }

    fun fromStorageName(raw: String?, fallback: GraphicsQualityLevel = HIGH): GraphicsQualityLevel =
      entries.firstOrNull { it.name == raw } ?: fallback

    fun fromLegacyGraphicsQuality(legacy: GraphicsQuality): GraphicsQualityLevel =
      when (legacy) {
        GraphicsQuality.LOW -> LOW
        GraphicsQuality.BALANCED -> MEDIUM
        GraphicsQuality.HIGH -> HIGH
      }
  }
}

/**
 * Concrete rendering parameters mirroring Unity's `UnityGraphicsPresets.cs` 1:1 alongside
 * OpenGL ES host-app parameters.
 */
data class GraphicsPresetConfig(
  val level: GraphicsQualityLevel,
  val renderResolutionScale: Float,
  val shadowQuality: Int, // 0=Off, 1=Hard, 2=Soft, 3=High Soft
  val shadowsEnabled: Boolean,
  val shadowDistance: Float, // Legacy OpenGL scale (preserved for Gl3dWalkthroughView)
  val unityShadowDistanceM: Float, // Exact Unity URP shadow distance in meters (0..125m)
  val unityShadowResolution: Int, // 0, 512, 1024, 2048, 4096
  val unityShadowCascades: Int, // 1, 2, 4
  val antiAliasingLabel: String, // None, FXAA, SMAA Med, SMAA High
  val ssaoRequested: Boolean, // Guarded optional SSAO (off unless renderer feature & budget verified)
  val unityReflectionLabel: String, // Sky Ambient, Probe 128 LDR/HDR, Probe 256 HDR
  val unityDrawDistanceM: Float, // 130..420m
  val unityMaxDustParticles: Int, // 0..90
  val hdrEnabled: Boolean,
  val minRecommendedRamMb: Int,
  val aoStrength: Float, // 0.0..1.0
  val textureMaxSize: Int, // 128..512
  val textureMipmapLimit: Int, // 2, 1, 0
  val anisotropyLevel: Float, // 1..16
  val lodDistanceMultiplier: Float, // 0.55..1.70
  val terrainGridSize: Int, // 20..64 quads per axis
  val modelDetailTier: Int, // 0=Base, 1=Mid, 2=High, 3=Max
  val viewDistance: Float,
  val fogStart: Float,
  val fogEnd: Float,
  val propDensity: Float, // 0.35..1.0
  val reflectionQuality: Int, // 0..3
  val postProcessQuality: Int, // 0..3
  val effectsEnabled: Boolean,
  val targetFps: Int,
  val memoryBudgetMb: Int,
  val weatherParticleCount: Int,
) {
  val shadowLabelFa: String
    get() = when (shadowQuality) {
      0 -> "خاموش"
      1 -> "سخت (${unityShadowResolution})"
      2 -> "نرم (${unityShadowResolution})"
      else -> "نرم پیشرفته (${unityShadowResolution})"
    }

  val shadowLabelEn: String
    get() = when (shadowQuality) {
      0 -> "Off"
      1 -> "Hard ${unityShadowResolution}"
      2 -> "Soft ${unityShadowResolution}"
      else -> "High Soft ${unityShadowResolution}"
    }
}

object GraphicsPresetCatalog {
  const val BENCHMARK_SCHEMA_VERSION = 2
  const val UNITY_BENCHMARK_SCHEMA_VERSION = 1

  private val configs: Map<GraphicsQualityLevel, GraphicsPresetConfig> = mapOf(
    GraphicsQualityLevel.VERY_LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.VERY_LOW,
      renderResolutionScale = 0.55f,
      shadowQuality = 0, shadowsEnabled = false, shadowDistance = 0f,
      unityShadowDistanceM = 0f, unityShadowResolution = 0, unityShadowCascades = 1,
      antiAliasingLabel = "None", ssaoRequested = false, unityReflectionLabel = "Sky Ambient",
      unityDrawDistanceM = 130f, unityMaxDustParticles = 0, hdrEnabled = false, minRecommendedRamMb = 1024,
      aoStrength = 0.12f, textureMaxSize = 128, textureMipmapLimit = 2, anisotropyLevel = 1f,
      lodDistanceMultiplier = 0.55f, terrainGridSize = 20, modelDetailTier = 0,
      viewDistance = 1350f, fogStart = 420f, fogEnd = 1220f, propDensity = 0.35f,
      reflectionQuality = 0, postProcessQuality = 0, effectsEnabled = false,
      targetFps = 30, memoryBudgetMb = 48, weatherParticleCount = 4,
    ),
    GraphicsQualityLevel.LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.LOW,
      renderResolutionScale = 0.62f,
      shadowQuality = 1, shadowsEnabled = true, shadowDistance = 120f,
      unityShadowDistanceM = 22f, unityShadowResolution = 512, unityShadowCascades = 1,
      antiAliasingLabel = "None", ssaoRequested = false, unityReflectionLabel = "Sky Ambient",
      unityDrawDistanceM = 155f, unityMaxDustParticles = 0, hdrEnabled = false, minRecommendedRamMb = 1536,
      aoStrength = 0.22f, textureMaxSize = 160, textureMipmapLimit = 2, anisotropyLevel = 1f,
      lodDistanceMultiplier = 0.68f, terrainGridSize = 24, modelDetailTier = 0,
      viewDistance = 1550f, fogStart = 500f, fogEnd = 1420f, propDensity = 0.45f,
      reflectionQuality = 0, postProcessQuality = 0, effectsEnabled = false,
      targetFps = 30, memoryBudgetMb = 64, weatherParticleCount = 6,
    ),
    GraphicsQualityLevel.LOW_PLUS to GraphicsPresetConfig(
      level = GraphicsQualityLevel.LOW_PLUS,
      renderResolutionScale = 0.70f,
      shadowQuality = 1, shadowsEnabled = true, shadowDistance = 240f,
      unityShadowDistanceM = 32f, unityShadowResolution = 512, unityShadowCascades = 1,
      antiAliasingLabel = "FXAA", ssaoRequested = false, unityReflectionLabel = "Sky Ambient",
      unityDrawDistanceM = 180f, unityMaxDustParticles = 0, hdrEnabled = false, minRecommendedRamMb = 2048,
      aoStrength = 0.30f, textureMaxSize = 192, textureMipmapLimit = 1, anisotropyLevel = 2f,
      lodDistanceMultiplier = 0.78f, terrainGridSize = 28, modelDetailTier = 1,
      viewDistance = 1750f, fogStart = 580f, fogEnd = 1600f, propDensity = 0.55f,
      reflectionQuality = 0, postProcessQuality = 0, effectsEnabled = false,
      targetFps = 45, memoryBudgetMb = 80, weatherParticleCount = 9,
    ),
    GraphicsQualityLevel.MEDIUM_LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM_LOW,
      renderResolutionScale = 0.78f,
      shadowQuality = 1, shadowsEnabled = true, shadowDistance = 360f,
      unityShadowDistanceM = 42f, unityShadowResolution = 1024, unityShadowCascades = 1,
      antiAliasingLabel = "FXAA", ssaoRequested = false, unityReflectionLabel = "Sky Ambient",
      unityDrawDistanceM = 210f, unityMaxDustParticles = 18, hdrEnabled = false, minRecommendedRamMb = 2560,
      aoStrength = 0.40f, textureMaxSize = 256, textureMipmapLimit = 1, anisotropyLevel = 2f,
      lodDistanceMultiplier = 0.88f, terrainGridSize = 32, modelDetailTier = 1,
      viewDistance = 1950f, fogStart = 660f, fogEnd = 1800f, propDensity = 0.65f,
      reflectionQuality = 1, postProcessQuality = 1, effectsEnabled = true,
      targetFps = 45, memoryBudgetMb = 96, weatherParticleCount = 12,
    ),
    GraphicsQualityLevel.MEDIUM to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM,
      renderResolutionScale = 0.85f,
      shadowQuality = 2, shadowsEnabled = true, shadowDistance = 520f,
      unityShadowDistanceM = 54f, unityShadowResolution = 1024, unityShadowCascades = 2,
      antiAliasingLabel = "FXAA", ssaoRequested = false, unityReflectionLabel = "Probe 128 LDR",
      unityDrawDistanceM = 245f, unityMaxDustParticles = 24, hdrEnabled = true, minRecommendedRamMb = 3072,
      aoStrength = 0.50f, textureMaxSize = 256, textureMipmapLimit = 0, anisotropyLevel = 4f,
      lodDistanceMultiplier = 1.00f, terrainGridSize = 38, modelDetailTier = 1,
      viewDistance = 2200f, fogStart = 760f, fogEnd = 2050f, propDensity = 0.75f,
      reflectionQuality = 1, postProcessQuality = 1, effectsEnabled = true,
      targetFps = 60, memoryBudgetMb = 120, weatherParticleCount = 15,
    ),
    GraphicsQualityLevel.MEDIUM_HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM_HIGH,
      renderResolutionScale = 0.90f,
      shadowQuality = 2, shadowsEnabled = true, shadowDistance = 720f,
      unityShadowDistanceM = 66f, unityShadowResolution = 1024, unityShadowCascades = 2,
      antiAliasingLabel = "FXAA", ssaoRequested = false, unityReflectionLabel = "Probe 128 HDR",
      unityDrawDistanceM = 280f, unityMaxDustParticles = 34, hdrEnabled = true, minRecommendedRamMb = 3584,
      aoStrength = 0.60f, textureMaxSize = 320, textureMipmapLimit = 0, anisotropyLevel = 4f,
      lodDistanceMultiplier = 1.12f, terrainGridSize = 44, modelDetailTier = 2,
      viewDistance = 2500f, fogStart = 880f, fogEnd = 2320f, propDensity = 0.82f,
      reflectionQuality = 2, postProcessQuality = 2, effectsEnabled = true,
      targetFps = 60, memoryBudgetMb = 144, weatherParticleCount = 19,
    ),
    GraphicsQualityLevel.HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.HIGH,
      renderResolutionScale = 0.95f,
      shadowQuality = 2, shadowsEnabled = true, shadowDistance = 950f,
      unityShadowDistanceM = 78f, unityShadowResolution = 2048, unityShadowCascades = 2,
      antiAliasingLabel = "SMAA Med", ssaoRequested = true, unityReflectionLabel = "Probe 128 HDR",
      unityDrawDistanceM = 320f, unityMaxDustParticles = 46, hdrEnabled = true, minRecommendedRamMb = 4096,
      aoStrength = 0.70f, textureMaxSize = 384, textureMipmapLimit = 0, anisotropyLevel = 8f,
      lodDistanceMultiplier = 1.24f, terrainGridSize = 48, modelDetailTier = 2,
      viewDistance = 2850f, fogStart = 1020f, fogEnd = 2640f, propDensity = 0.90f,
      reflectionQuality = 2, postProcessQuality = 2, effectsEnabled = true,
      targetFps = 60, memoryBudgetMb = 176, weatherParticleCount = 24,
    ),
    GraphicsQualityLevel.VERY_HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.VERY_HIGH,
      renderResolutionScale = 1.00f,
      shadowQuality = 3, shadowsEnabled = true, shadowDistance = 1220f,
      unityShadowDistanceM = 92f, unityShadowResolution = 2048, unityShadowCascades = 4,
      antiAliasingLabel = "SMAA Med", ssaoRequested = true, unityReflectionLabel = "Probe 256 HDR",
      unityDrawDistanceM = 355f, unityMaxDustParticles = 58, hdrEnabled = true, minRecommendedRamMb = 5120,
      aoStrength = 0.80f, textureMaxSize = 512, textureMipmapLimit = 0, anisotropyLevel = 8f,
      lodDistanceMultiplier = 1.38f, terrainGridSize = 54, modelDetailTier = 3,
      viewDistance = 3150f, fogStart = 1140f, fogEnd = 2920f, propDensity = 0.95f,
      reflectionQuality = 3, postProcessQuality = 2, effectsEnabled = true,
      targetFps = 60, memoryBudgetMb = 208, weatherParticleCount = 28,
    ),
    GraphicsQualityLevel.ULTRA to GraphicsPresetConfig(
      level = GraphicsQualityLevel.ULTRA,
      renderResolutionScale = 1.00f,
      shadowQuality = 3, shadowsEnabled = true, shadowDistance = 1500f,
      unityShadowDistanceM = 108f, unityShadowResolution = 2048, unityShadowCascades = 4,
      antiAliasingLabel = "SMAA High", ssaoRequested = true, unityReflectionLabel = "Probe 256 HDR",
      unityDrawDistanceM = 390f, unityMaxDustParticles = 72, hdrEnabled = true, minRecommendedRamMb = 6144,
      aoStrength = 0.90f, textureMaxSize = 512, textureMipmapLimit = 0, anisotropyLevel = 16f,
      lodDistanceMultiplier = 1.54f, terrainGridSize = 58, modelDetailTier = 3,
      viewDistance = 3400f, fogStart = 1260f, fogEnd = 3180f, propDensity = 1.00f,
      reflectionQuality = 3, postProcessQuality = 3, effectsEnabled = true,
      targetFps = 90, memoryBudgetMb = 232, weatherParticleCount = 32,
    ),
    GraphicsQualityLevel.MAXIMUM to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MAXIMUM,
      renderResolutionScale = 1.00f,
      shadowQuality = 3, shadowsEnabled = true, shadowDistance = 1800f,
      unityShadowDistanceM = 125f, unityShadowResolution = 4096, unityShadowCascades = 4,
      antiAliasingLabel = "SMAA High", ssaoRequested = true, unityReflectionLabel = "Probe 256 HDR",
      unityDrawDistanceM = 420f, unityMaxDustParticles = 90, hdrEnabled = true, minRecommendedRamMb = 8192,
      aoStrength = 1.00f, textureMaxSize = 512, textureMipmapLimit = 0, anisotropyLevel = 16f,
      lodDistanceMultiplier = 1.70f, terrainGridSize = 64, modelDetailTier = 3,
      viewDistance = 3650f, fogStart = 1380f, fogEnd = 3450f, propDensity = 1.00f,
      reflectionQuality = 3, postProcessQuality = 3, effectsEnabled = true,
      targetFps = 120, memoryBudgetMb = 256, weatherParticleCount = 36,
    ),
  )

  fun configFor(level: GraphicsQualityLevel): GraphicsPresetConfig =
    configs.getValue(level)

  fun allConfigs(): List<GraphicsPresetConfig> =
    GraphicsQualityLevel.entries.map { configFor(it) }
}

data class FrameTimeDistribution(
  val sampleCount: Int,
  val avgMs: Float,
  val medianMs: Float,
  val p95Ms: Float,
  val p99Ms: Float,
  val stdDevMs: Float,
  val sustainedPacingScore: Float, // 0..100
)

/**
 * Persisted result produced either by the real Unity scene benchmark (`UNITY_SCENE`) or by the
 * standalone Android OpenGL ES baseline diagnostic (`ANDROID_GLES_DIAGNOSTIC`).
 */
data class GraphicsBenchmarkResult(
  val schemaVersion: Int,
  val timestampMs: Long,
  val durationMs: Long,
  val sampleFrames: Int,
  val avgFps: Float,
  val avgFrameMs: Float,
  val p95FrameMs: Float,
  val frameVarianceMs: Float,
  val recommendedLevel: GraphicsQualityLevel,
  val thermalStatus: Int, // PowerManager.THERMAL_STATUS_* or -1 if unavailable
  val isLowRam: Boolean,
  val glRenderer: String,
  val glVersion: String,
  val reasonFa: String,
  val reasonEn: String,
  val cancelled: Boolean = false,
  val failed: Boolean = false,
  // v75.0 provenance, distribution, hardware & honest timing labels
  val benchmarkSource: BenchmarkSource = BenchmarkSource.ANDROID_GLES_DIAGNOSTIC,
  val medianFrameMs: Float = avgFrameMs,
  val p99FrameMs: Float = p95FrameMs,
  val sustainedPacingScore: Float = 0f,
  val cpuFrameMs: Float = -1f,
  val cpuTimingSource: MetricMeasurementSource = MetricMeasurementSource.DIRECTLY_MEASURED,
  val gpuFrameMs: Float = -1f,
  val gpuTimingSource: MetricMeasurementSource = MetricMeasurementSource.UNAVAILABLE,
  val usedMemoryMb: Float = 0f,
  val systemRamMb: Int = 0,
  val deviceModel: String = "",
  val androidVersion: String = "",
  val screenWidth: Int = 0,
  val screenHeight: Int = 0,
  val refreshRateHz: Float = 0f,
  val isPowerSaveMode: Boolean = false,
)

object GraphicsBenchmarkClassifier {

  fun shouldRunFirstLaunchBenchmark(
    benchmarkCompleted: Boolean,
    savedSchemaVersion: Int,
    currentSchemaVersion: Int = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
  ): Boolean {
    if (!benchmarkCompleted) return true
    return savedSchemaVersion < currentSchemaVersion
  }

  /**
   * Computes mean, p95, and population standard deviation of measured frame times in ms.
   * Retained for backward compatibility with existing callers/tests.
   */
  fun summarizeFrameTimesMs(samplesMs: List<Float>): Triple<Float, Float, Float> {
    val d = summarizeFrameTimesDetailed(samplesMs)
    return Triple(d.avgMs, d.p95Ms, d.stdDevMs)
  }

  fun summarizeFrameTimesDetailed(samplesMs: List<Float>): FrameTimeDistribution {
    val clean = samplesMs.filter { it.isFinite() && it > 0.25f && it < 500f }
    if (clean.isEmpty()) {
      return FrameTimeDistribution(0, 33.3f, 33.3f, 50.0f, 66.7f, 10.0f, 0f)
    }
    val sorted = clean.sorted()
    val avg = sorted.sum() / sorted.size
    val median = percentileSorted(sorted, 0.50)
    val p95 = percentileSorted(sorted, 0.95)
    val p99 = percentileSorted(sorted, 0.99)
    val variance = sorted.map { (it - avg) * (it - avg) }.sum() / sorted.size
    val stdDev = sqrt(variance)

    val tailRatio = p95 / median.coerceAtLeast(1f)
    val jitterPenalty = (stdDev * 2.5f).coerceIn(0f, 45f)
    val tailPenalty = ((tailRatio - 1.0f) * 35f).coerceIn(0f, 45f)
    val pacing = (100f - jitterPenalty - tailPenalty).coerceIn(0f, 100f)

    return FrameTimeDistribution(clean.size, avg, median, p95, p99, stdDev, pacing)
  }

  private fun percentileSorted(sorted: List<Float>, q: Double): Float {
    val idx = (ceil(sorted.size * q) - 1).toInt().coerceIn(0, sorted.lastIndex)
    return sorted[idx]
  }

  fun classify(
    samplesMs: List<Float>,
    thermalStatus: Int,
    isLowRam: Boolean,
    isGl3Supported: Boolean,
    durationMs: Long,
    glRenderer: String,
    glVersion: String,
    timestampMs: Long,
    benchmarkSource: BenchmarkSource = BenchmarkSource.ANDROID_GLES_DIAGNOSTIC,
    systemRamMb: Int = 0,
    usedMemoryMb: Float = 0f,
    deviceModel: String = "",
    androidVersion: String = "",
    screenWidth: Int = 0,
    screenHeight: Int = 0,
    refreshRateHz: Float = 0f,
    isPowerSaveMode: Boolean = false,
    gpuFrameMsIfDirectlyMeasured: Float = -1f,
  ): GraphicsBenchmarkResult {
    val dist = summarizeFrameTimesDetailed(samplesMs)
    val avgFps = (1000f / dist.avgMs.coerceAtLeast(1f)).coerceIn(1f, 240f)

    val effectiveP95 =
      if (gpuFrameMsIfDirectlyMeasured > 0.25f && gpuFrameMsIfDirectlyMeasured < 500f) {
        maxOf(dist.p95Ms, gpuFrameMsIfDirectlyMeasured * 1.08f)
      } else {
        dist.p95Ms
      }

    var tierIndex =
      when {
        avgFps >= 105f && effectiveP95 <= 12.5f && dist.p99Ms <= 16.0f -> 10
        avgFps >= 88f && effectiveP95 <= 15.0f && dist.p99Ms <= 19.0f -> 9
        avgFps >= 72f && effectiveP95 <= 18.0f && dist.p99Ms <= 24.0f -> 8
        avgFps >= 58f && effectiveP95 <= 21.0f && dist.p99Ms <= 28.0f -> 7
        avgFps >= 49f && effectiveP95 <= 25.0f -> 6
        avgFps >= 41f && effectiveP95 <= 30.0f -> 5
        avgFps >= 34f && effectiveP95 <= 36.0f -> 4
        avgFps >= 27f && effectiveP95 <= 45.0f -> 3
        avgFps >= 20f && effectiveP95 <= 60.0f -> 2
        else -> 1
      }

    val notesFa = mutableListOf<String>()
    val notesEn = mutableListOf<String>()

    if (dist.stdDevMs > 12f || dist.sustainedPacingScore < 55f) {
      tierIndex -= 2
      notesFa += "نوسان بالای زمان فریم"
      notesEn += "high frame-time jitter"
    } else if (dist.stdDevMs > 6.5f || dist.sustainedPacingScore < 72f) {
      tierIndex -= 1
      notesFa += "نوسان متوسط زمان فریم"
      notesEn += "moderate frame-time jitter"
    }

    if (!isGl3Supported && tierIndex > 6) {
      tierIndex = 6
      notesFa += "محدود به OpenGL ES 2.0"
      notesEn += "capped for OpenGL ES 2.0"
    }

    if (isLowRam && tierIndex > 4) {
      tierIndex = 4
      notesFa += "محدودیت حافظه رم کم"
      notesEn += "low-RAM memory cap"
    } else if (systemRamMb > 0) {
      val ramCap = when {
        systemRamMb < 2200 -> 3
        systemRamMb < 3200 -> 5
        systemRamMb < 4200 -> 7
        systemRamMb < 5500 -> 8
        else -> 10
      }
      if (tierIndex > ramCap) {
        tierIndex = ramCap
        notesFa += "محدودیت ظرفیت رم (${systemRamMb}MB)"
        notesEn += "RAM headroom cap (${systemRamMb}MB)"
      }
    }

    if (isPowerSaveMode && tierIndex > 4) {
      tierIndex = 4
      notesFa += "حالت ذخیره باتری فعال"
      notesEn += "power-saver cap"
    }

    if (thermalStatus >= 4 && tierIndex > 3) {
      tierIndex = 3
      notesFa += "دمای بحرانی دستگاه"
      notesEn += "critical thermal throttling"
    } else if (thermalStatus >= 3 && tierIndex > 5) {
      tierIndex = 5
      notesFa += "محدودیت دمایی شدید"
      notesEn += "severe thermal throttling"
    } else if (thermalStatus == 2 && tierIndex > 7) {
      tierIndex = 7
      notesFa += "کاهش به‌دلیل دمای متوسط"
      notesEn += "moderate thermal headroom"
    }

    val recommended = GraphicsQualityLevel.fromTierIndex(tierIndex)
    val srcTagFa = if (benchmarkSource == BenchmarkSource.UNITY_SCENE) "صحنه Unity" else "تشخیص OpenGL ES"
    val srcTagEn = if (benchmarkSource == BenchmarkSource.UNITY_SCENE) "Unity scene" else "OpenGL ES diagnostic"

    val reasonFa =
      if (notesFa.isEmpty()) {
        "$srcTagFa: میانگین ${avgFps.toInt()} FPS (میانه ${"%.1f".format(dist.medianMs)}ms، صدک ۹۵ ${"%.1f".format(dist.p95Ms)}ms، پایداری ${dist.sustainedPacingScore.toInt()}/100)"
      } else {
        "$srcTagFa: میانگین ${avgFps.toInt()} FPS؛ تعدیل‌شده برای ${notesFa.joinToString(" و ")}"
      }
    val reasonEn =
      if (notesEn.isEmpty()) {
        "$srcTagEn: ${avgFps.toInt()} FPS avg (p50 ${"%.1f".format(dist.medianMs)}ms, p95 ${"%.1f".format(dist.p95Ms)}ms, p99 ${"%.1f".format(dist.p99Ms)}ms, pacing ${dist.sustainedPacingScore.toInt()}/100)"
      } else {
        "$srcTagEn: ${avgFps.toInt()} FPS avg; adjusted for ${notesEn.joinToString(", ")}"
      }

    val gpuDirectlyMeasured = gpuFrameMsIfDirectlyMeasured > 0.25f && gpuFrameMsIfDirectlyMeasured < 500f

    return GraphicsBenchmarkResult(
      schemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
      timestampMs = timestampMs,
      durationMs = durationMs,
      sampleFrames = dist.sampleCount,
      avgFps = avgFps,
      avgFrameMs = dist.avgMs,
      p95FrameMs = dist.p95Ms,
      frameVarianceMs = dist.stdDevMs,
      recommendedLevel = recommended,
      thermalStatus = thermalStatus,
      isLowRam = isLowRam,
      glRenderer = glRenderer,
      glVersion = glVersion,
      reasonFa = reasonFa,
      reasonEn = reasonEn,
      benchmarkSource = benchmarkSource,
      medianFrameMs = dist.medianMs,
      p99FrameMs = dist.p99Ms,
      sustainedPacingScore = dist.sustainedPacingScore,
      cpuFrameMs = dist.medianMs,
      cpuTimingSource = MetricMeasurementSource.DIRECTLY_MEASURED,
      gpuFrameMs = if (gpuDirectlyMeasured) gpuFrameMsIfDirectlyMeasured else -1f,
      gpuTimingSource = if (gpuDirectlyMeasured) MetricMeasurementSource.DIRECTLY_MEASURED else MetricMeasurementSource.UNAVAILABLE,
      usedMemoryMb = usedMemoryMb,
      systemRamMb = systemRamMb,
      deviceModel = deviceModel,
      androidVersion = androidVersion,
      screenWidth = screenWidth,
      screenHeight = screenHeight,
      refreshRateHz = refreshRateHz,
      isPowerSaveMode = isPowerSaveMode,
    )
  }

  fun fallbackOnFailure(
    isLowRam: Boolean,
    thermalStatus: Int,
    cancelled: Boolean,
    reasonFa: String,
    reasonEn: String,
    timestampMs: Long,
    isPowerSaveMode: Boolean = false,
  ): GraphicsBenchmarkResult {
    val safeLevel =
      when {
        isLowRam || thermalStatus >= 4 -> GraphicsQualityLevel.LOW_PLUS
        thermalStatus >= 3 || isPowerSaveMode -> GraphicsQualityLevel.MEDIUM_LOW
        else -> GraphicsQualityLevel.MEDIUM
      }
    return GraphicsBenchmarkResult(
      schemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
      timestampMs = timestampMs,
      durationMs = 0L,
      sampleFrames = 0,
      avgFps = 0f,
      avgFrameMs = 0f,
      p95FrameMs = 0f,
      frameVarianceMs = 0f,
      recommendedLevel = safeLevel,
      thermalStatus = thermalStatus,
      isLowRam = isLowRam,
      glRenderer = "",
      glVersion = "",
      reasonFa = reasonFa,
      reasonEn = reasonEn,
      cancelled = cancelled,
      failed = !cancelled,
      benchmarkSource = BenchmarkSource.FALLBACK_UNAVAILABLE,
      medianFrameMs = 0f,
      p99FrameMs = 0f,
      sustainedPacingScore = 0f,
      cpuFrameMs = -1f,
      cpuTimingSource = MetricMeasurementSource.UNAVAILABLE,
      gpuFrameMs = -1f,
      gpuTimingSource = MetricMeasurementSource.UNAVAILABLE,
      isPowerSaveMode = isPowerSaveMode,
    )
  }
}
