package com.example

import com.example.graphics.AdaptiveQualityPolicy
import com.example.graphics.BenchmarkSource
import com.example.graphics.GraphicsBenchmarkClassifier
import com.example.graphics.GraphicsPresetCatalog
import com.example.graphics.GraphicsQualityLevel
import com.example.graphics.MetricMeasurementSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnityGraphicsPresetsAndBenchmarkTest {

  @Test
  fun presets_containExactlyTenMonotonicLevelsAlignedWithUnity() {
    val all = GraphicsPresetCatalog.allConfigs()
    assertEquals(10, all.size)

    all.forEachIndexed { idx, cfg ->
      assertEquals(idx + 1, cfg.level.tierIndex)
      if (idx > 0) {
        val prev = all[idx - 1]
        assertTrue(cfg.renderResolutionScale >= prev.renderResolutionScale)
        assertTrue(cfg.unityShadowDistanceM >= prev.unityShadowDistanceM)
        assertTrue(cfg.unityShadowResolution >= prev.unityShadowResolution)
        assertTrue(cfg.unityShadowCascades >= prev.unityShadowCascades)
        assertTrue(cfg.unityDrawDistanceM >= prev.unityDrawDistanceM)
        assertTrue(cfg.unityMaxDustParticles >= prev.unityMaxDustParticles)
        assertTrue(cfg.lodDistanceMultiplier >= prev.lodDistanceMultiplier)
        assertTrue(cfg.anisotropyLevel >= prev.anisotropyLevel)
        assertTrue(cfg.targetFps >= prev.targetFps)
        assertTrue(cfg.minRecommendedRamMb >= prev.minRecommendedRamMb)
        assertTrue(cfg.textureMipmapLimit <= prev.textureMipmapLimit)
      }
    }
  }

  @Test
  fun classifier_labelsUnavailableGpuTimingHonestlyAndComputesP50P95P99() {
    val steady = List(60) { 16.0f }
    val result = GraphicsBenchmarkClassifier.classify(
      samplesMs = steady,
      thermalStatus = 0,
      isLowRam = false,
      isGl3Supported = true,
      durationMs = 2000L,
      glRenderer = "Adreno 740",
      glVersion = "OpenGL ES 3.2",
      timestampMs = 1L,
      benchmarkSource = BenchmarkSource.UNITY_SCENE,
      systemRamMb = 8192,
      usedMemoryMb = 180f,
      deviceModel = "Test Device",
      androidVersion = "Android 15",
      screenWidth = 1080,
      screenHeight = 2400,
      refreshRateHz = 120f,
      isPowerSaveMode = false,
      gpuFrameMsIfDirectlyMeasured = -1f,
    )
    assertEquals(BenchmarkSource.UNITY_SCENE, result.benchmarkSource)
    assertEquals(MetricMeasurementSource.DIRECTLY_MEASURED, result.cpuTimingSource)
    assertEquals(MetricMeasurementSource.UNAVAILABLE, result.gpuTimingSource)
    assertEquals(-1f, result.gpuFrameMs, 0.01f)
    assertEquals(16.0f, result.medianFrameMs, 0.2f)
    assertEquals(16.0f, result.p95FrameMs, 0.2f)
    assertEquals(16.0f, result.p99FrameMs, 0.2f)
    assertTrue(result.sustainedPacingScore > 90f)
    assertEquals(GraphicsQualityLevel.HIGH, result.recommendedLevel)
  }

  @Test
  fun classifier_appliesHardwareRamThermalAndPowerSaveCaps() {
    val fast = List(60) { 9.0f }
    val powerSave = GraphicsBenchmarkClassifier.classify(
      samplesMs = fast, thermalStatus = 0, isLowRam = false, isGl3Supported = true,
      durationMs = 1000L, glRenderer = "GPU", glVersion = "ES 3.2", timestampMs = 1L,
      systemRamMb = 8192, isPowerSaveMode = true,
    )
    assertTrue(powerSave.recommendedLevel.tierIndex <= 4)

    val criticalThermal = GraphicsBenchmarkClassifier.classify(
      samplesMs = fast, thermalStatus = 4, isLowRam = false, isGl3Supported = true,
      durationMs = 1000L, glRenderer = "GPU", glVersion = "ES 3.2", timestampMs = 1L,
      systemRamMb = 8192, isPowerSaveMode = false,
    )
    assertTrue(criticalThermal.recommendedLevel.tierIndex <= 3)

    val lowRam = GraphicsBenchmarkClassifier.classify(
      samplesMs = fast, thermalStatus = 0, isLowRam = true, isGl3Supported = true,
      durationMs = 1000L, glRenderer = "GPU", glVersion = "ES 3.2", timestampMs = 1L,
      systemRamMb = 3072, isPowerSaveMode = false,
    )
    assertTrue(lowRam.recommendedLevel.tierIndex <= 4)

    val es2Only = GraphicsBenchmarkClassifier.classify(
      samplesMs = fast, thermalStatus = 0, isLowRam = false, isGl3Supported = false,
      durationMs = 1000L, glRenderer = "GPU", glVersion = "ES 2.0", timestampMs = 1L,
      systemRamMb = 8192, isPowerSaveMode = false,
    )
    assertTrue(es2Only.recommendedLevel.tierIndex <= 6)
  }

  @Test
  fun fallbackOnFailure_returnsSafeConservativeLevelAndMarksProvenance() {
    val cancelled = GraphicsBenchmarkClassifier.fallbackOnFailure(
      isLowRam = false, thermalStatus = 0, cancelled = true,
      reasonFa = "لغو شد", reasonEn = "Cancelled", timestampMs = 1L,
    )
    assertTrue(cancelled.cancelled)
    assertFalse(cancelled.failed)
    assertEquals(BenchmarkSource.FALLBACK_UNAVAILABLE, cancelled.benchmarkSource)
    assertEquals(GraphicsQualityLevel.MEDIUM, cancelled.recommendedLevel)

    val critical = GraphicsBenchmarkClassifier.fallbackOnFailure(
      isLowRam = true, thermalStatus = 4, cancelled = false,
      reasonFa = "خطا", reasonEn = "Failed", timestampMs = 1L,
    )
    assertTrue(critical.failed)
    assertEquals(GraphicsQualityLevel.LOW_PLUS, critical.recommendedLevel)
  }

  @Test
  fun adaptivePolicy_ignoresSingleSpikeAndEnforcesHysteresisAndCooldown() {
    val policy = AdaptiveQualityPolicy()
    policy.reset(0f)

    // Single slow window with a spike does NOT lower quality
    val slowWindow = List(60) { 29.0f }
    assertFalse(policy.evaluateWindow(true, GraphicsQualityLevel.HIGH, GraphicsQualityLevel.HIGH, slowWindow, 0, false, false, 2f).shouldChange)
    assertFalse(policy.evaluateWindow(true, GraphicsQualityLevel.HIGH, GraphicsQualityLevel.HIGH, slowWindow, 0, false, false, 4f).shouldChange)

    // Third consecutive slow window downgrades once cooldown passed
    val drop = policy.evaluateWindow(true, GraphicsQualityLevel.HIGH, GraphicsQualityLevel.HIGH, slowWindow, 0, false, false, 10f)
    assertTrue(drop.shouldChange)
    assertEquals(GraphicsQualityLevel.MEDIUM_HIGH, drop.newLevel)

    // Disabled adaptive policy never changes quality
    assertFalse(policy.evaluateWindow(false, GraphicsQualityLevel.HIGH, GraphicsQualityLevel.HIGH, slowWindow, 4, true, true, 20f).shouldChange)
  }
}
