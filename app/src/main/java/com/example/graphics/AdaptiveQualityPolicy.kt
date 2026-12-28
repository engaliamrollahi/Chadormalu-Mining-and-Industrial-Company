package com.example.graphics

/**
 * Kotlin mirror of Unity's `AdaptiveQualityPolicy.cs`.
 * Uses hysteresis counters and cooldown timers so a single transient frame spike NEVER drops quality
 * and oscillation around a threshold is prevented.
 */
data class AdaptiveQualityDecision(
  val shouldChange: Boolean,
  val newLevel: GraphicsQualityLevel,
  val reason: String,
)

class AdaptiveQualityPolicy {
  private var badWindows = 0
  private var goodWindows = 0
  private var lastChangeTimeSec = -999f

  fun reset(nowSec: Float = 0f) {
    badWindows = 0
    goodWindows = 0
    lastChangeTimeSec = nowSec - DOWNGRADE_COOLDOWN_SEC
  }

  fun evaluateWindow(
    adaptiveEnabled: Boolean,
    currentLevel: GraphicsQualityLevel,
    ceilingLevel: GraphicsQualityLevel,
    windowFrameTimesMs: List<Float>,
    thermalStatus: Int,
    isLowRamDevice: Boolean,
    isPowerSaveMode: Boolean,
    nowSec: Float,
  ): AdaptiveQualityDecision {
    if (!adaptiveEnabled) {
      badWindows = 0
      goodWindows = 0
      return AdaptiveQualityDecision(false, currentLevel, "adaptive_disabled")
    }

    if (thermalStatus >= 4 && currentLevel.tierIndex > 3) {
      badWindows = 0
      goodWindows = 0
      lastChangeTimeSec = nowSec
      return AdaptiveQualityDecision(true, GraphicsQualityLevel.LOW_PLUS, "critical_thermal_cap")
    }
    if (thermalStatus == 3 && currentLevel.tierIndex > 5 && (nowSec - lastChangeTimeSec) >= 3.0f) {
      badWindows = 0
      goodWindows = 0
      lastChangeTimeSec = nowSec
      return AdaptiveQualityDecision(true, GraphicsQualityLevel.MEDIUM, "severe_thermal_cap")
    }
    if (isLowRamDevice && currentLevel.tierIndex > 4) {
      badWindows = 0
      goodWindows = 0
      lastChangeTimeSec = nowSec
      return AdaptiveQualityDecision(true, GraphicsQualityLevel.MEDIUM_LOW, "low_ram_cap")
    }

    if (windowFrameTimesMs.size < MIN_SAMPLES_PER_WINDOW) {
      return AdaptiveQualityDecision(false, currentLevel, "insufficient_samples")
    }

    val dist = GraphicsBenchmarkClassifier.summarizeFrameTimesDetailed(windowFrameTimesMs)
    val budgetMs = 1000f / currentLevel.config().targetFps.coerceAtLeast(30)

    val sustainedMiss = dist.avgMs > budgetMs * 1.18f || dist.p95Ms > budgetMs * 1.45f
    val comfortableHeadroom =
      dist.avgMs < budgetMs * 0.78f &&
        dist.p95Ms < budgetMs * 0.95f &&
        thermalStatus <= 1 &&
        !isPowerSaveMode

    when {
      sustainedMiss -> {
        badWindows++
        goodWindows = 0
        if (
          badWindows >= DOWNGRADE_WINDOWS_REQUIRED &&
          currentLevel.tierIndex > 1 &&
          (nowSec - lastChangeTimeSec) >= DOWNGRADE_COOLDOWN_SEC
        ) {
          badWindows = 0
          lastChangeTimeSec = nowSec
          return AdaptiveQualityDecision(
            shouldChange = true,
            newLevel = GraphicsQualityLevel.fromTierIndex(currentLevel.tierIndex - 1),
            reason = "sustained_miss_avg_${"%.1f".format(dist.avgMs)}ms_p95_${"%.1f".format(dist.p95Ms)}ms",
          )
        }
      }
      comfortableHeadroom -> {
        goodWindows++
        badWindows = 0
        if (
          goodWindows >= UPGRADE_WINDOWS_REQUIRED &&
          currentLevel.tierIndex < ceilingLevel.tierIndex &&
          (nowSec - lastChangeTimeSec) >= UPGRADE_COOLDOWN_SEC
        ) {
          goodWindows = 0
          lastChangeTimeSec = nowSec
          return AdaptiveQualityDecision(
            shouldChange = true,
            newLevel = GraphicsQualityLevel.fromTierIndex(currentLevel.tierIndex + 1),
            reason = "sustained_headroom_avg_${"%.1f".format(dist.avgMs)}ms_p95_${"%.1f".format(dist.p95Ms)}ms",
          )
        }
      }
      else -> {
        if (badWindows > 0) badWindows--
        if (goodWindows > 0) goodWindows--
      }
    }

    return AdaptiveQualityDecision(false, currentLevel, "steady")
  }

  companion object {
    const val DOWNGRADE_WINDOWS_REQUIRED = 3
    const val UPGRADE_WINDOWS_REQUIRED = 6
    const val DOWNGRADE_COOLDOWN_SEC = 8.0f
    const val UPGRADE_COOLDOWN_SEC = 15.0f
    const val MIN_SAMPLES_PER_WINDOW = 45
  }
}
