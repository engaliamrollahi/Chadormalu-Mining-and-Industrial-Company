package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.PdfLibraryAssetLoader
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
