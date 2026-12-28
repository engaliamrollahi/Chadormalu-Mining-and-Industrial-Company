package com.example.ui.walkthrough3d

import android.app.ActivityManager
import android.content.Context
import com.example.graphics.GraphicsPresetConfig
import kotlin.math.hypot

/**
 * Legacy 3-tier selector retained for unit test compatibility; runtime 3D rendering
 * now uses the centralized 10-level [com.example.graphics.GraphicsQualityLevel].
 */
enum class Gl3dQualityPreset(val titleFa: String) {
  AUTO("خودکار"),
  HIGH("کیفیت بالا"),
  TURBO("توربو (کم‌مصرف)"),
}

enum class Gl3dLodTier(val labelFa: String, val cylinderSegments: Int, val treeCrownTiers: Int, val includeSmallProps: Boolean) {
  HIGH("بالا", 24, 3, true),
  MEDIUM("متوسط", 14, 2, true),
  LOW("سبک", 8, 1, false),
}

data class Gl3dPerformanceStats(
  val fps: Int = 60,
  val drawCalls: Int = 0,
  val totalVertices: Int = 0,
  val estimatedVramMb: Float = 0f,
  val activeLod: Gl3dLodTier = Gl3dLodTier.HIGH,
  val loadedGlbCount: Int = 0,
  val satelliteActive: Boolean = false,
  val loadProgress: Float = 1f,
  val activePresetLabel: String = "بالا",
  val renderScale: Float = 1.0f,
  val anisotropyApplied: Float = 1f,
)

object Gl3dLodAndMemoryManager {

  /**
   * Computes optimal LOD tier from camera distance, centralized 10-level [GraphicsPresetConfig],
   * and device RAM profile.
   */
  fun selectLod(
    distanceToCamera: Float,
    config: GraphicsPresetConfig,
    isLowRamDevice: Boolean = false,
  ): Gl3dLodTier {
    val mult = (if (isLowRamDevice) config.lodDistanceMultiplier * 0.65f else config.lodDistanceMultiplier)
      .coerceAtLeast(0.4f)
    if (config.modelDetailTier <= 0 && !isLowRamDevice) {
      return if (distanceToCamera < 120f * mult) Gl3dLodTier.MEDIUM else Gl3dLodTier.LOW
    }
    if (isLowRamDevice) {
      return if (distanceToCamera < 160f * mult) Gl3dLodTier.MEDIUM else Gl3dLodTier.LOW
    }
    val highCutoff = 220f * mult
    val midCutoff = 520f * mult
    return when {
      distanceToCamera < highCutoff && config.modelDetailTier >= 2 -> Gl3dLodTier.HIGH
      distanceToCamera < midCutoff -> Gl3dLodTier.MEDIUM
      else -> Gl3dLodTier.LOW
    }
  }

  /**
   * Legacy overload retained for backward-compatible unit testing.
   */
  fun selectLod(
    distanceToCamera: Float,
    preset: Gl3dQualityPreset,
    isLowRamDevice: Boolean = false,
  ): Gl3dLodTier {
    if (preset == Gl3dQualityPreset.TURBO || isLowRamDevice) {
      return when {
        distanceToCamera < 190f -> Gl3dLodTier.MEDIUM
        else -> Gl3dLodTier.LOW
      }
    }
    if (preset == Gl3dQualityPreset.HIGH) {
      return when {
        distanceToCamera < 360f -> Gl3dLodTier.HIGH
        distanceToCamera < 720f -> Gl3dLodTier.MEDIUM
        else -> Gl3dLodTier.LOW
      }
    }
    return when {
      distanceToCamera < 250f -> Gl3dLodTier.HIGH
      distanceToCamera < 560f -> Gl3dLodTier.MEDIUM
      else -> Gl3dLodTier.LOW
    }
  }

  fun detectLowRamDevice(context: Context): Boolean {
    val am = context.getSystemService(ActivityManager::class.java) ?: return false
    return am.isLowRamDevice || am.memoryClass < 192
  }

  /**
   * Estimates total GPU VRAM usage in megabytes across mipmapped textures and VBO vertex buffers.
   */
  fun estimateVramMb(
    totalVertices: Int,
    textureMaxSize: Int = 512,
    hasSatelliteMosaic: Boolean = false,
  ): Float {
    val vboBytes = totalVertices.toLong() * STRIDE_BYTES
    val ratio = (textureMaxSize.coerceIn(128, 512) / 512f)
    val textureAtlasMb = 12.8f * ratio * ratio
    val satMb = if (hasSatelliteMosaic) 1.4f else 0f
    return textureAtlasMb + satMb + (vboBytes / (1024f * 1024f))
  }

  fun dist2d(x1: Float, z1: Float, x2: Float, z2: Float): Float = hypot(x2 - x1, z2 - z1)
}
