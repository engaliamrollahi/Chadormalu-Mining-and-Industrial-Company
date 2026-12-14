package com.example

import com.example.data.GiftCodeCatalog
import com.example.data.LevelEconomyHelper
import com.example.model.ArticleSourceCategory
import com.example.model.ExamBankRepository
import com.example.model.ExamDiscipline
import com.example.model.ExamFilterSelection
import com.example.model.OnboardingSyllabusRepository
import com.example.model.TechnicalArticlesRepository
import com.example.model.TrainingDiscipline
import com.example.model.TrainingPdfCoursesRepository
import com.example.model.coursesForDiscipline
import com.example.model.examDescriptiveBankQuestions
import com.example.model.examMcqBankQuestions
import com.example.util.LoginValidationUtil
import com.example.util.TextConvertersUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun keyboardLayoutConverter_fixesMistypedPersianAndEnglish() {
    assertEquals("سلام", TextConvertersUtil.fixKeyboardEnToFa("sghl"))
    assertEquals("sghl", TextConvertersUtil.fixKeyboardFaToEn("سلام"))
  }

  @Test
  fun mirrorConverter_reversesPerLine() {
    assertEquals("مالس\nیدمأ", TextConvertersUtil.mirrorText("سلام\nأمدی"))
  }

  @Test
  fun finglishConverter_convertsCommonWords() {
    val fa = TextConvertersUtil.finglishToPersian("chador")
    assertTrue(fa.startsWith("چ"))
    val en = TextConvertersUtil.persianToFinglish("چادر")
    assertTrue(en.startsWith("ch"))
  }

  @Test
  fun levelEconomyHelper_computesLevelsAndIncrementalRecovery() {
    assertEquals(1, LevelEconomyHelper.levelForXp(1650))
    assertEquals(1650, LevelEconomyHelper.xpProgressInLevel(1650))
    assertEquals(2, LevelEconomyHelper.levelForXp(2000))
    assertEquals(1, LevelEconomyHelper.nextRecoveryMinutes(0))
    assertEquals(3, LevelEconomyHelper.nextRecoveryMinutes(1))
    assertEquals(19, LevelEconomyHelper.nextRecoveryMinutes(20))
  }

  @Test
  fun giftCodeCatalog_matchesCaseInsensitiveCodes() {
    assertNotNull(GiftCodeCatalog.findReward("new"))
    assertNotNull(GiftCodeCatalog.findReward(" sarv38 "))
    assertNull(GiftCodeCatalog.findReward("INVALID_CODE"))
  }

  @Test
  fun examBank_contains1000UniqueValidQuestionsAcrossMcqAndDescriptive() {
    assertEquals(500, examMcqBankQuestions.size)
    assertEquals(500, examDescriptiveBankQuestions.size)
    assertEquals(1000, examMcqBankQuestions.size + examDescriptiveBankQuestions.size)

    assertEquals(500, examMcqBankQuestions.map { it.id }.toSet().size)
    assertEquals(500, examDescriptiveBankQuestions.map { it.id }.toSet().size)

    examMcqBankQuestions.forEach { q ->
      assertEquals("Question ${q.id} options", 4, q.options.size)
      assertTrue("Question ${q.id} correctIndex", q.correctIndex in 0..3)
      assertTrue("Question ${q.id} text", q.question.isNotBlank())
      assertTrue("Question ${q.id} explanation", q.explanation.isNotBlank())
    }

    examDescriptiveBankQuestions.forEach { q ->
      assertTrue("Desc ${q.id} text", q.question.isNotBlank())
      assertTrue("Desc ${q.id} model answer", q.sampleModelAnswer.isNotBlank())
      assertTrue("Desc ${q.id} keyConcepts", q.keyConcepts.isNotEmpty())
    }
  }

  @Test
  fun examBank_supportsShiftEngineerAndDisciplineFilters() {
    assertEquals(36, examMcqBankQuestions.count { it.isShiftEngineer })
    assertEquals(36, examDescriptiveBankQuestions.count { it.isShiftEngineer })

    assertEquals(
      36,
      ExamBankRepository.filterDescriptive(ExamFilterSelection(onlyShiftEngineer = true)).size,
    )
    assertEquals(
      36,
      ExamBankRepository.filterMcq(ExamFilterSelection(onlyShiftEngineer = true)).size,
    )

    ExamDiscipline.entries.forEach { discipline ->
      assertTrue(
        "MCQ discipline $discipline",
        ExamBankRepository.filterMcq(ExamFilterSelection(discipline = discipline)).isNotEmpty(),
      )
      assertTrue(
        "Descriptive discipline $discipline",
        ExamBankRepository.filterDescriptive(ExamFilterSelection(discipline = discipline)).isNotEmpty(),
      )
    }

    val gcbOrHouseLoadMatches =
      ExamBankRepository.filterDescriptive(ExamFilterSelection(searchQuery = "12BAC01")) +
        ExamBankRepository.filterMcq(ExamFilterSelection(searchQuery = "House Load")) +
        ExamBankRepository.filterDescriptive(ExamFilterSelection(searchQuery = "CUN01"))
    assertTrue(gcbOrHouseLoadMatches.isNotEmpty())
  }

  @Test
  fun trainingCatalog_hasFiveTracks20CoursesAndZeroInstructorNames() {
    assertEquals(20, TrainingPdfCoursesRepository.courses.size)
    assertEquals(
      "pdf_v94_2_ccpp",
      TrainingPdfCoursesRepository.coursesForDiscipline(TrainingDiscipline.OPERATIONS).first().id,
    )
    TrainingDiscipline.entries.forEach { discipline ->
      assertTrue(
        "Courses for $discipline",
        TrainingPdfCoursesRepository.coursesForDiscipline(discipline).isNotEmpty(),
      )
      assertTrue(
        "Onboarding modules for $discipline",
        OnboardingSyllabusRepository.forDiscipline(discipline).isNotEmpty(),
      )
    }

    val forbiddenNames =
      listOf(
        "احسان دهقانی",
        "سعید آسیاب",
        "محمدرضا کمالی",
        "محمد جواد خلیلی",
        "حمید فلاح",
        "حسین رضایی",
        "محمدعلی اکبریان",
        "محمد علی اکبریان",
        "یاسین دهقانی",
        "محمد آزموده",
        "وحید ناصریان",
        "مصطفی کمالی",
        "کریم اسماعیلی",
        "امین طحان",
        "محمد زارعی",
        "داود نصیری",
        "میرحیدری",
        "مرتضی و میثم",
        "سجاد رفیعی",
      )

    val corpus =
      buildString {
        TrainingPdfCoursesRepository.courses.forEach { c ->
          appendLine(c.title)
          appendLine(c.sourceDocumentTitle)
          appendLine(c.authorsOrOrigin)
          appendLine(c.overview)
          c.lessons.forEach { l ->
            appendLine(l.title)
            appendLine(l.summary)
            l.keyPoints.forEach { appendLine(it) }
          }
        }
        OnboardingSyllabusRepository.modules.forEach { m ->
          appendLine(m.title)
          m.topics.forEach { appendLine(it) }
        }
        examMcqBankQuestions.forEach { q ->
          appendLine(q.question)
          q.options.forEach { appendLine(it) }
          appendLine(q.explanation)
        }
        examDescriptiveBankQuestions.forEach { q ->
          appendLine(q.question)
          appendLine(q.rubricHint)
          appendLine(q.sampleModelAnswer)
        }
        TechnicalArticlesRepository.articles.forEach { a ->
          appendLine(a.title)
          appendLine(a.sourceName)
          appendLine(a.summary)
          a.keyHighlights.forEach { appendLine(it) }
          a.sections.forEach { (heading, body) ->
            appendLine(heading)
            appendLine(body)
          }
        }
      }

    forbiddenNames.forEach { name ->
      assertFalse("Forbidden instructor/personal name found: $name", corpus.contains(name))
    }
  }

  @Test
  fun loginValidation_acceptsValidPersianAndAsciiAndRejectsInvalid() {
    val validPersian = LoginValidationUtil.validatePersonnelCredentials("۴۴۳۰۱۲۳۴۵۶", "۰۹۱۳۱۲۳۴۵۶۷")
    assertTrue(validPersian.isValid)
    assertEquals("4430123456", validPersian.normalizedNationalCode)
    assertEquals("09131234567", validPersian.normalizedPhoneNumber)

    val validAscii = LoginValidationUtil.validatePersonnelCredentials("4430123456", "09123456789")
    assertTrue(validAscii.isValid)

    assertFalse(LoginValidationUtil.validatePersonnelCredentials("12345", "09131234567").isValid)
    assertFalse(LoginValidationUtil.validatePersonnelCredentials("1111111111", "09131234567").isValid)
    assertFalse(LoginValidationUtil.validatePersonnelCredentials("4430123456", "08131234567").isValid)
    assertFalse(LoginValidationUtil.validatePersonnelCredentials("4430123456", "0913123").isValid)
  }

  @Test
  fun technicalArticlesRepository_coversAllThreeWebSourcesWithFullSections() {
    assertEquals(12, TechnicalArticlesRepository.articles.size)
    assertEquals(12, TechnicalArticlesRepository.articles.map { it.id }.toSet().size)

    listOf(
      ArticleSourceCategory.KORDIZADE_CM,
      ArticleSourceCategory.IRAN_STEELMAKING,
      ArticleSourceCategory.PERED_DRI,
    ).forEach { source ->
      val filtered = TechnicalArticlesRepository.filterArticles(category = source)
      assertTrue("Missing articles for $source", filtered.isNotEmpty())
      filtered.forEach { article ->
        assertTrue("Blank highlights for ${article.id}", article.keyHighlights.isNotEmpty())
        assertTrue("Blank sections for ${article.id}", article.sections.isNotEmpty())
        assertTrue("Blank URL for ${article.id}", article.sourceUrl.startsWith("https://"))
      }
    }
  }
}
