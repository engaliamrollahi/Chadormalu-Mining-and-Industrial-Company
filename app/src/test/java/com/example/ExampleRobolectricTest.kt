package com.example

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.UserPreferencesRepository
import com.example.graphics.GraphicsBenchmarkResult
import com.example.graphics.GraphicsPresetCatalog
import com.example.graphics.GraphicsQualityLevel
import com.example.model.PdfLibraryAssetLoader
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("شرکت معدنی و صنعتی چادرملو", appName)
  }

  @Test
  fun `connected device local smartphone drawables resolve cleanly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertNotNull(ContextCompat.getDrawable(context, R.drawable.img_connected_phone_1798443156746))
    assertNotNull(ContextCompat.getDrawable(context, R.drawable.ic_connected_phone_vector))
  }

  @Test
  fun `graphics preferences persist manual override and benchmark recommendation`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = UserPreferencesRepository(context)

    val autoResult = GraphicsBenchmarkResult(
      schemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
      timestampMs = 1700000000000L,
      durationMs = 950L,
      sampleFrames = 54,
      avgFps = 62.5f,
      avgFrameMs = 16.0f,
      p95FrameMs = 19.2f,
      frameVarianceMs = 2.1f,
      recommendedLevel = GraphicsQualityLevel.MEDIUM_HIGH,
      thermalStatus = 0,
      isLowRam = false,
      glRenderer = "RobolectricGL",
      glVersion = "OpenGL ES 3.0",
      reasonFa = "تست بنچمارک",
      reasonEn = "Test benchmark",
    )

    // First auto-apply applies recommendation when no manual override exists
    repo.saveBenchmarkResult(autoResult, applyRecommendedIfNoOverride = true)
    val afterAuto = repo.preferencesFlow.first()
    assertTrue(afterAuto.benchmarkCompleted)
    assertEquals(GraphicsQualityLevel.MEDIUM_HIGH, afterAuto.graphicsQualityLevel)
    assertEquals(GraphicsQualityLevel.MEDIUM_HIGH, afterAuto.benchmarkRecommendedLevel)
    assertFalse(afterAuto.graphicsManualOverride)

    // User chooses manual override -> subsequent auto benchmark preserves manual choice
    repo.setGraphicsQualityLevel(GraphicsQualityLevel.ULTRA, isManualOverride = true)
    repo.saveBenchmarkResult(autoResult.copy(recommendedLevel = GraphicsQualityLevel.LOW), applyRecommendedIfNoOverride = true)
    val afterManual = repo.preferencesFlow.first()
    assertTrue(afterManual.graphicsManualOverride)
    assertEquals(GraphicsQualityLevel.ULTRA, afterManual.graphicsQualityLevel)
    assertEquals(GraphicsQualityLevel.LOW, afterManual.benchmarkRecommendedLevel)

    // Restoring recommended clears manual override and applies latest recommendation
    repo.restoreRecommendedGraphics()
    val afterRestore = repo.preferencesFlow.first()
    assertFalse(afterRestore.graphicsManualOverride)
    assertEquals(GraphicsQualityLevel.LOW, afterRestore.graphicsQualityLevel)
  }

  @Test
  fun `verbatim pdf assets load complete pages and omit instructor names`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()

    val v94 = PdfLibraryAssetLoader.loadCourse(context, "pdf_v94_2_ccpp")
    assertNotNull(v94)
    assertEquals(171, v94!!.totalPages)
    assertEquals(171, v94.pages.size)
    assertTrue(v94.pages.first().text.isNotBlank())

    val onboarding = PdfLibraryAssetLoader.loadCourse(context, "pdf_onboarding_syllabus")
    assertNotNull(onboarding)
    assertEquals(6, onboarding!!.totalPages)
    assertEquals(6, onboarding.pages.size)
    val joinedOnboarding = onboarding.pages.joinToString("\n") { it.text }
    assertFalse(joinedOnboarding.contains("احسان دهقانی"))
    assertFalse(joinedOnboarding.contains("محمدرضا کمالی"))
    assertFalse(joinedOnboarding.contains("میرحیدری"))
  }
}
