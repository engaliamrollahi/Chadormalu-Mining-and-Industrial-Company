package com.example.graphics

import com.example.data.GraphicsQuality
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Centralized 10-tier graphics quality system driving both the OpenGL ES 3D simulation
 * renderer and app-wide visual effects/compositing quality.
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
    summaryFa = "رندر سبک با سایه‌های حداقلی و وضوح کاهش‌یافته",
    summaryEn = "Light rendering with minimal shadows and reduced resolution",
  ),
  LOW_PLUS(
    tierIndex = 3,
    titleFa = "پایین+",
    titleEn = "Low+",
    summaryFa = "وضوح متعادل‌تر و جزئیات پایه برای نرخ فریم پایدار",
    summaryEn = "Slightly higher clarity and base detail for steady frame rate",
  ),
  MEDIUM_LOW(
    tierIndex = 4,
    titleFa = "متوسط رو به پایین",
    titleEn = "Medium-Low",
    summaryFa = "فعال‌سازی سایه‌های تماسی ساده و بافت‌های میان‌رده",
    summaryEn = "Basic contact shadows and mid-size procedural textures",
  ),
  MEDIUM(
    tierIndex = 5,
    titleFa = "متوسط",
    titleEn = "Medium",
    summaryFa = "تعادل مناسب بین کیفیت بصری، گرما و مصرف باتری",
    summaryEn = "Balanced visual fidelity, thermals, and battery usage",
  ),
  MEDIUM_HIGH(
    tierIndex = 6,
    titleFa = "متوسط رو به بالا",
    titleEn = "Medium-High",
    summaryFa = "بازتاب‌های آسمان، فیلتر ناهمسانگرد پایه و دید دورتر",
    summaryEn = "Sky reflections, basic anisotropy, and extended view distance",
  ),
  HIGH(
    tierIndex = 7,
    titleFa = "بالا",
    titleEn = "High",
    summaryFa = "جزئیات کامل سازه‌ها، سایه‌های نرم و پس‌پردازش متعادل",
    summaryEn = "Full architectural detail, soft shadows, and balanced tone mapping",
  ),
  VERY_HIGH(
    tierIndex = 8,
    titleFa = "بسیار بالا",
    titleEn = "Very High",
    summaryFa = "وضوح کامل، سایه‌های با فاصله زیاد و فیلتر بافت پیشرفته",
    summaryEn = "Native resolution, long shadow distance, and high anisotropic filtering",
  ),
  ULTRA(
    tierIndex = 9,
    titleFa = "فوق‌العاده",
    titleEn = "Ultra",
    summaryFa = "حداکثر تراکم شبکه زمین و بازتاب‌های دقیق سطحی",
    summaryEn = "Dense terrain mesh, rich prop density, and crisp surface reflections",
  ),
  MAXIMUM(
    tierIndex = 10,
    titleFa = "حداکثر",
    titleEn = "Maximum",
    summaryFa = "تمام پارامترهای رندر، فیلتر ۱۶x و فاصله دید کامل بدون محدودیت",
    summaryEn = "Every rendering parameter unlocked including 16x anisotropy and max view",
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
 * Concrete rendering parameters consumed by the OpenGL ES engine, texture atlas,
 * LOD/memory manager, and Compose visual backdrop/weather layers.
 */
data class GraphicsPresetConfig(
  val level: GraphicsQualityLevel,
  val renderResolutionScale: Float,
  val shadowQuality: Int, // 0=Off, 1=Contact, 2=Soft, 3=High
  val shadowsEnabled: Boolean,
  val shadowDistance: Float,
  val aoStrength: Float, // 0.0..1.0
  val textureMaxSize: Int, // 128..512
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
      1 -> "تماسی ساده"
      2 -> "نرم استاندارد"
      else -> "نرم با فاصله زیاد"
    }

  val shadowLabelEn: String
    get() = when (shadowQuality) {
      0 -> "Off"
      1 -> "Contact"
      2 -> "Soft"
      else -> "High Soft"
    }
}

object GraphicsPresetCatalog {
  const val BENCHMARK_SCHEMA_VERSION = 1

  private val configs: Map<GraphicsQualityLevel, GraphicsPresetConfig> = mapOf(
    GraphicsQualityLevel.VERY_LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.VERY_LOW,
      renderResolutionScale = 0.55f,
      shadowQuality = 0,
      shadowsEnabled = false,
      shadowDistance = 0f,
      aoStrength = 0.12f,
      textureMaxSize = 128,
      anisotropyLevel = 1f,
      lodDistanceMultiplier = 0.55f,
      terrainGridSize = 20,
      modelDetailTier = 0,
      viewDistance = 1350f,
      fogStart = 420f,
      fogEnd = 1220f,
      propDensity = 0.35f,
      reflectionQuality = 0,
      postProcessQuality = 0,
      effectsEnabled = false,
      targetFps = 30,
      memoryBudgetMb = 48,
      weatherParticleCount = 4,
    ),
    GraphicsQualityLevel.LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.LOW,
      renderResolutionScale = 0.62f,
      shadowQuality = 0,
      shadowsEnabled = false,
      shadowDistance = 120f,
      aoStrength = 0.22f,
      textureMaxSize = 160,
      anisotropyLevel = 1f,
      lodDistanceMultiplier = 0.68f,
      terrainGridSize = 24,
      modelDetailTier = 0,
      viewDistance = 1550f,
      fogStart = 500f,
      fogEnd = 1420f,
      propDensity = 0.45f,
      reflectionQuality = 0,
      postProcessQuality = 0,
      effectsEnabled = false,
      targetFps = 30,
      memoryBudgetMb = 64,
      weatherParticleCount = 6,
    ),
    GraphicsQualityLevel.LOW_PLUS to GraphicsPresetConfig(
      level = GraphicsQualityLevel.LOW_PLUS,
      renderResolutionScale = 0.70f,
      shadowQuality = 1,
      shadowsEnabled = true,
      shadowDistance = 240f,
      aoStrength = 0.30f,
      textureMaxSize = 192,
      anisotropyLevel = 2f,
      lodDistanceMultiplier = 0.78f,
      terrainGridSize = 28,
      modelDetailTier = 1,
      viewDistance = 1750f,
      fogStart = 580f,
      fogEnd = 1600f,
      propDensity = 0.55f,
      reflectionQuality = 0,
      postProcessQuality = 1,
      effectsEnabled = false,
      targetFps = 45,
      memoryBudgetMb = 80,
      weatherParticleCount = 9,
    ),
    GraphicsQualityLevel.MEDIUM_LOW to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM_LOW,
      renderResolutionScale = 0.78f,
      shadowQuality = 1,
      shadowsEnabled = true,
      shadowDistance = 360f,
      aoStrength = 0.40f,
      textureMaxSize = 256,
      anisotropyLevel = 2f,
      lodDistanceMultiplier = 0.88f,
      terrainGridSize = 32,
      modelDetailTier = 1,
      viewDistance = 1950f,
      fogStart = 660f,
      fogEnd = 1800f,
      propDensity = 0.65f,
      reflectionQuality = 1,
      postProcessQuality = 1,
      effectsEnabled = true,
      targetFps = 45,
      memoryBudgetMb = 96,
      weatherParticleCount = 12,
    ),
    GraphicsQualityLevel.MEDIUM to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM,
      renderResolutionScale = 0.85f,
      shadowQuality = 1,
      shadowsEnabled = true,
      shadowDistance = 520f,
      aoStrength = 0.50f,
      textureMaxSize = 256,
      anisotropyLevel = 4f,
      lodDistanceMultiplier = 1.00f,
      terrainGridSize = 38,
      modelDetailTier = 1,
      viewDistance = 2200f,
      fogStart = 760f,
      fogEnd = 2050f,
      propDensity = 0.75f,
      reflectionQuality = 1,
      postProcessQuality = 1,
      effectsEnabled = true,
      targetFps = 60,
      memoryBudgetMb = 120,
      weatherParticleCount = 15,
    ),
    GraphicsQualityLevel.MEDIUM_HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MEDIUM_HIGH,
      renderResolutionScale = 0.90f,
      shadowQuality = 2,
      shadowsEnabled = true,
      shadowDistance = 720f,
      aoStrength = 0.60f,
      textureMaxSize = 320,
      anisotropyLevel = 4f,
      lodDistanceMultiplier = 1.12f,
      terrainGridSize = 44,
      modelDetailTier = 2,
      viewDistance = 2500f,
      fogStart = 880f,
      fogEnd = 2320f,
      propDensity = 0.82f,
      reflectionQuality = 2,
      postProcessQuality = 2,
      effectsEnabled = true,
      targetFps = 60,
      memoryBudgetMb = 144,
      weatherParticleCount = 19,
    ),
    GraphicsQualityLevel.HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.HIGH,
      renderResolutionScale = 0.95f,
      shadowQuality = 2,
      shadowsEnabled = true,
      shadowDistance = 950f,
      aoStrength = 0.70f,
      textureMaxSize = 384,
      anisotropyLevel = 8f,
      lodDistanceMultiplier = 1.24f,
      terrainGridSize = 48,
      modelDetailTier = 2,
      viewDistance = 2850f,
      fogStart = 1020f,
      fogEnd = 2640f,
      propDensity = 0.90f,
      reflectionQuality = 2,
      postProcessQuality = 2,
      effectsEnabled = true,
      targetFps = 60,
      memoryBudgetMb = 176,
      weatherParticleCount = 24,
    ),
    GraphicsQualityLevel.VERY_HIGH to GraphicsPresetConfig(
      level = GraphicsQualityLevel.VERY_HIGH,
      renderResolutionScale = 1.00f,
      shadowQuality = 3,
      shadowsEnabled = true,
      shadowDistance = 1220f,
      aoStrength = 0.80f,
      textureMaxSize = 512,
      anisotropyLevel = 8f,
      lodDistanceMultiplier = 1.38f,
      terrainGridSize = 54,
      modelDetailTier = 3,
      viewDistance = 3150f,
      fogStart = 1140f,
      fogEnd = 2920f,
      propDensity = 0.95f,
      reflectionQuality = 3,
      postProcessQuality = 2,
      effectsEnabled = true,
      targetFps = 60,
      memoryBudgetMb = 208,
      weatherParticleCount = 28,
    ),
    GraphicsQualityLevel.ULTRA to GraphicsPresetConfig(
      level = GraphicsQualityLevel.ULTRA,
      renderResolutionScale = 1.00f,
      shadowQuality = 3,
      shadowsEnabled = true,
      shadowDistance = 1500f,
      aoStrength = 0.90f,
      textureMaxSize = 512,
      anisotropyLevel = 16f,
      lodDistanceMultiplier = 1.54f,
      terrainGridSize = 58,
      modelDetailTier = 3,
      viewDistance = 3400f,
      fogStart = 1260f,
      fogEnd = 3180f,
      propDensity = 1.00f,
      reflectionQuality = 3,
      postProcessQuality = 3,
      effectsEnabled = true,
      targetFps = 90,
      memoryBudgetMb = 232,
      weatherParticleCount = 32,
    ),
    GraphicsQualityLevel.MAXIMUM to GraphicsPresetConfig(
      level = GraphicsQualityLevel.MAXIMUM,
      renderResolutionScale = 1.00f,
      shadowQuality = 3,
      shadowsEnabled = true,
      shadowDistance = 1800f,
      aoStrength = 1.00f,
      textureMaxSize = 512,
      anisotropyLevel = 16f,
      lodDistanceMultiplier = 1.70f,
      terrainGridSize = 64,
      modelDetailTier = 3,
      viewDistance = 3650f,
      fogStart = 1380f,
      fogEnd = 3450f,
      propDensity = 1.00f,
      reflectionQuality = 3,
      postProcessQuality = 3,
      effectsEnabled = true,
      targetFps = 120,
      memoryBudgetMb = 256,
      weatherParticleCount = 36,
    ),
  )

  fun configFor(level: GraphicsQualityLevel): GraphicsPresetConfig =
    configs.getValue(level)

  fun allConfigs(): List<GraphicsPresetConfig> =
    GraphicsQualityLevel.entries.map { configFor(it) }
}

/**
 * Persisted result produced by an actual OpenGL ES benchmark run.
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
)

object GraphicsBenchmarkClassifier {

  /**
   * Determines whether the app should automatically kick off the first-launch benchmark.
   * Never reruns once completed for the current benchmark schema version.
   */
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
   */
  fun summarizeFrameTimesMs(samplesMs: List<Float>): Triple<Float, Float, Float> {
    val clean = samplesMs.filter { it.isFinite() && it > 0.25f && it < 500f }
    if (clean.isEmpty()) return Triple(33.3f, 50.0f, 10.0f)
    val sorted = clean.sorted()
    val avg = sorted.sum() / sorted.size
    val p95Index = (ceil(sorted.size * 0.95) - 1).toInt().coerceIn(0, sorted.lastIndex)
    val p95 = sorted[p95Index]
    val variance = sorted.map { (it - avg) * (it - avg) }.sum() / sorted.size
    return Triple(avg, p95, sqrt(variance))
  }

  /**
   * Classifies real measured frame timing and device safeguards into one of the 10
   * centralized [GraphicsQualityLevel] presets without hardcoding device names or fake scores.
   */
  fun classify(
    samplesMs: List<Float>,
    thermalStatus: Int,
    isLowRam: Boolean,
    isGl3Supported: Boolean,
    durationMs: Long,
    glRenderer: String,
    glVersion: String,
    timestampMs: Long,
  ): GraphicsBenchmarkResult {
    val (avgMs, p95Ms, stdDevMs) = summarizeFrameTimesMs(samplesMs)
    val avgFps = (1000f / avgMs.coerceAtLeast(1f)).coerceIn(1f, 240f)

    // Base tier derived directly from sustained FPS + p95 frame pacing budget
    var tierIndex =
      when {
        avgFps >= 105f && p95Ms <= 12.5f -> 10
        avgFps >= 88f && p95Ms <= 15.0f -> 9
        avgFps >= 72f && p95Ms <= 18.0f -> 8
        avgFps >= 58f && p95Ms <= 21.0f -> 7
        avgFps >= 49f && p95Ms <= 25.0f -> 6
        avgFps >= 41f && p95Ms <= 30.0f -> 5
        avgFps >= 34f && p95Ms <= 36.0f -> 4
        avgFps >= 27f && p95Ms <= 45.0f -> 3
        avgFps >= 20f && p95Ms <= 60.0f -> 2
        else -> 1
      }

    val notesFa = mutableListOf<String>()
    val notesEn = mutableListOf<String>()

    // Frame-time instability penalty (stutters degrade perceived smoothness)
    if (stdDevMs > 12f) {
      tierIndex -= 2
      notesFa += "نوسان بالای زمان فریم"
      notesEn += "high frame-time variance"
    } else if (stdDevMs > 6.5f) {
      tierIndex -= 1
      notesFa += "نوسان متوسط زمان فریم"
      notesEn += "moderate frame-time jitter"
    }

    // OpenGL ES 2.0-only safeguard
    if (!isGl3Supported && tierIndex > 8) {
      tierIndex = 8
      notesFa += "محدود به OpenGL ES 2.0"
      notesEn += "capped for OpenGL ES 2.0"
    }

    // Low-RAM memory safeguard
    if (isLowRam && tierIndex > 4) {
      tierIndex = 4
      notesFa += "محدودیت حافظه رم کم"
      notesEn += "low-RAM memory cap"
    }

    // Thermal throttling safeguard (API 29+: 3=SEVERE, 4=CRITICAL, 5=EMERGENCY, 6=SHUTDOWN)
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
      notesFa += "کاهش یک‌پله به‌دلیل دمای متوسط"
      notesEn += "moderate thermal headroom"
    }

    val clampedTier = tierIndex.coerceIn(1, 10)
    val recommended = GraphicsQualityLevel.entries.first { it.tierIndex == clampedTier }

    val reasonFa =
      if (notesFa.isEmpty()) {
        "بر اساس نرخ فریم واقعی اندازه‌گیری‌شده (${avgFps.toInt()} FPS، صدک ۹۵: ${"%.1f".format(p95Ms)}ms)"
      } else {
        "میانگین ${avgFps.toInt()} FPS؛ تعدیل‌شده برای ${notesFa.joinToString(" و ")}"
      }
    val reasonEn =
      if (notesEn.isEmpty()) {
        "Measured ${avgFps.toInt()} FPS avg (p95: ${"%.1f".format(p95Ms)}ms)"
      } else {
        "Measured ${avgFps.toInt()} FPS avg; adjusted for ${notesEn.joinToString(", ")}"
      }

    return GraphicsBenchmarkResult(
      schemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
      timestampMs = timestampMs,
      durationMs = durationMs,
      sampleFrames = samplesMs.size,
      avgFps = avgFps,
      avgFrameMs = avgMs,
      p95FrameMs = p95Ms,
      frameVarianceMs = stdDevMs,
      recommendedLevel = recommended,
      thermalStatus = thermalStatus,
      isLowRam = isLowRam,
      glRenderer = glRenderer,
      glVersion = glVersion,
      reasonFa = reasonFa,
      reasonEn = reasonEn,
    )
  }

  fun fallbackOnFailure(
    isLowRam: Boolean,
    thermalStatus: Int,
    cancelled: Boolean,
    reasonFa: String,
    reasonEn: String,
    timestampMs: Long,
  ): GraphicsBenchmarkResult {
    val safeLevel =
      when {
        isLowRam || thermalStatus >= 4 -> GraphicsQualityLevel.LOW_PLUS
        thermalStatus >= 3 -> GraphicsQualityLevel.MEDIUM_LOW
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
    )
  }
}
