package com.example.ui.walkthrough3d

import android.app.ActivityManager
import android.content.Context
import kotlin.math.hypot

/**
 * 3-tier Level of Detail (LOD) and mobile GPU/RAM budget manager for real-time 3D walkthroughs.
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
)

object Gl3dLodAndMemoryManager {

  /**
   * Computes optimal LOD tier from distance to camera, user quality preset, and device RAM profile.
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
    // AUTO balanced profile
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
  fun estimateVramMb(totalVertices: Int, textureAtlasMb: Float = 12.8f, hasSatelliteMosaic: Boolean = false): Float {
    val vboBytes = totalVertices.toLong() * STRIDE_BYTES
    val satMb = if (hasSatelliteMosaic) 1.4f else 0f // 512x512 RGBA8 + mipmaps ≈ 1.4 MB
    return textureAtlasMb + satMb + (vboBytes / (1024f * 1024f))
  }

  fun dist2d(x1: Float, z1: Float, x2: Float, z2: Float): Float = hypot(x2 - x1, z2 - z1)
}
