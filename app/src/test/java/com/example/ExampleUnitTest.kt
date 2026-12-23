package com.example

import com.example.ai.GOOGLE_AI_ALL_MODELS
import com.example.ai.GoogleAiSubscriptionHelper
import com.example.ai.GoogleAiSubscriptionTier
import com.example.data.ConnectedDevicesRepository
import com.example.data.GiftCodeCatalog
import com.example.data.LevelEconomyHelper
import com.example.model.ArticleSourceCategory
import com.example.model.ChangelogRepository
import com.example.model.ExamBankRepository
import com.example.model.ExamDiscipline
import com.example.model.ExamFilterSelection
import com.example.model.KksCategory
import com.example.model.KksTrainingRepository
import com.example.model.OnboardingSyllabusRepository
import com.example.model.TechnicalArticlesRepository
import com.example.model.TrainingDiscipline
import com.example.model.TrainingPdfCoursesRepository
import com.example.model.coursesForDiscipline
import com.example.model.examDescriptiveBankQuestions
import com.example.model.examMcqBankQuestions
import com.example.util.ConnectedDeviceRecord
import com.example.util.DeviceTelemetryHelper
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
  fun loginValidation_acceptsVerifiedPersonnelAndProducesExactMismatchErrors() {
    val validPersian = LoginValidationUtil.validatePersonnelCredentials("۴۴۴۰۱۰۱۹۹۲", "۰۹۱۳۵۲۸۳۹۲۲")
    assertTrue(validPersian.isValid)
    assertEquals("4440101992", validPersian.normalizedNationalCode)
    assertEquals("09135283922", validPersian.normalizedPhoneNumber)
    assertEquals("مهندس علی امراللهی", validPersian.matchedPersonnel?.fullName)
    assertEquals("توسعه دهنده برنامه و مدیر نیروگاه خورشیدی", validPersian.matchedPersonnel?.role)

    val validAscii = LoginValidationUtil.validatePersonnelCredentials("4440101992", "09135283922")
    assertTrue(validAscii.isValid)

    val wrongPhone = LoginValidationUtil.validatePersonnelCredentials("4440101992", "09120000000")
    assertFalse(wrongPhone.isValid)
    assertEquals("شماره همراه اشتباه است.", wrongPhone.phoneNumberError)
    assertNull(wrongPhone.nationalCodeError)
    assertFalse(wrongPhone.canReportError)

    val wrongNational = LoginValidationUtil.validatePersonnelCredentials("4430123456", "09135283922")
    assertFalse(wrongNational.isValid)
    assertEquals("کد ملی اشتباه است.", wrongNational.nationalCodeError)
    assertNull(wrongNational.phoneNumberError)
    assertFalse(wrongNational.canReportError)

    val bothWrong = LoginValidationUtil.validatePersonnelCredentials("4430123456", "09120000000")
    assertFalse(bothWrong.isValid)
    assertEquals("شما جز پرسنل نمی باشید", bothWrong.notPersonnelMessage)
    assertTrue(bothWrong.canReportError)

    val report =
      LoginValidationUtil.buildDeveloperErrorReport(
        nationalCode = "4430123456",
        phoneNumber = "09120000000",
        description = "درخواست ثبت کد پرسنلی جدید",
        versionName = "43.0",
      )
    assertTrue(report.contains("4430123456"))
    assertTrue(report.contains("09120000000"))
    assertTrue(report.contains("درخواست ثبت کد پرسنلی جدید"))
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

  @Test
  fun deviceTelemetryAndConnectedDevices_resolveNamesCarriersAndMergeOrder() {
    assertEquals(
      "Samsung Galaxy S26 Ultra",
      DeviceTelemetryHelper.resolveMarketingName("samsung", "SM-S948B"),
    )
    assertEquals(
      "همراه اول (IR-MCI)",
      DeviceTelemetryHelper.normalizeSimOperatorName("IR-MCI", "43211", "شبکه همراه"),
    )
    assertEquals(
      "ایرانسل (MTN Irancell)",
      DeviceTelemetryHelper.normalizeSimOperatorName("Irancell", "43235", "شبکه همراه"),
    )
    assertTrue(
      DeviceTelemetryHelper.resolveFallbackPhoneImageUrl("Samsung Galaxy S26 Ultra", "SM-S948B")
        .startsWith("https://"),
    )
    assertTrue(
      DeviceTelemetryHelper.resolveManufacturerPhoneImageUrls("Samsung Galaxy S26 Ultra", "SM-S948B")
        .any { "samsung.com" in it },
    )

    val current =
      ConnectedDeviceRecord(
        deviceId = "DEV_CURRENT",
        accountKey = "4440101992",
        accountLabel = "مهندس علی امراللهی",
        deviceFullName = "Samsung Galaxy S26 Ultra",
        brandName = "Samsung",
        appVersion = "52.0",
        serialNumber = "RFGL546JJXH",
        modelName = "SM-S948B",
        androidVersion = "Android 16",
        deviceLocation = "Yazd, Iran",
        deviceIp = "192.168.1.20",
        simNetwork = "همراه اول (IR-MCI)",
        lastSeenMillis = 1000L,
      )
    val candidates = DeviceTelemetryHelper.buildImageCandidateUrls(current)
    assertTrue("Expected multiple image candidates (manufacturer + direct CDN)", candidates.size >= 3)
    assertTrue(candidates.all { it.startsWith("https://") })

    val other =
      current.copy(
        deviceId = "DEV_SECOND",
        deviceFullName = "Xiaomi 14",
        brandName = "Xiaomi",
        modelName = "23127PN0CG",
        lastSeenMillis = 2000L,
      )

    val encoded = ConnectedDevicesRepository.encodeList(listOf(other))
    val decoded = ConnectedDevicesRepository.decodeList(encoded)
    val merged =
      ConnectedDevicesRepository.mergeDevices(
        localCached = decoded,
        cloudDevices = emptyList(),
        currentDevice = current,
        activeAccountKey = "4440101992",
      )
    assertEquals(2, merged.size)
    assertEquals("DEV_CURRENT", merged.first().deviceId)
  }

  @Test
  fun changelogRepository_containsVersion52AndGroup5() {
    val v52 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 52 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 52", v52)
    assertEquals("52.0", v52!!.versionLabel)
    assertTrue(v52.highlightsFa.isNotEmpty())
    val group5 = ChangelogRepository.groupedTenByTen.firstOrNull { it.groupIndex == 5 }
    assertNotNull("Expected group 5 (versions 51..60)", group5)
    assertTrue(group5!!.entries.any { it.versionNumber == 52 })
  }

  @Test
  fun googleAiCatalog_hasAllTiersAndZeroChatGptModels() {
    assertTrue(GOOGLE_AI_ALL_MODELS.size >= 10)
    assertEquals(GOOGLE_AI_ALL_MODELS.size, GOOGLE_AI_ALL_MODELS.map { it.id }.toSet().size)
    GOOGLE_AI_ALL_MODELS.forEach { m ->
      assertFalse("ChatGPT/OpenAI model should be removed: ${m.id}", m.id.contains("gpt", ignoreCase = true) || m.id.contains("o4", ignoreCase = true))
    }

    GoogleAiSubscriptionTier.entries.forEach { tier ->
      assertTrue("Missing models for tier $tier", GOOGLE_AI_ALL_MODELS.any { it.tier == tier })
    }

    assertEquals(GoogleAiSubscriptionTier.FREE, GoogleAiSubscriptionHelper.parseTierFromServerValue(null))
    assertEquals(GoogleAiSubscriptionTier.PLUS, GoogleAiSubscriptionHelper.parseTierFromServerValue("google_ai_plus"))
    assertEquals(GoogleAiSubscriptionTier.PRO, GoogleAiSubscriptionHelper.parseTierFromServerValue("AI Pro"))
    assertEquals(GoogleAiSubscriptionTier.ULTRA, GoogleAiSubscriptionHelper.parseTierFromServerValue("ULTRA"))

    val freeModel = GoogleAiSubscriptionHelper.findModel("gemini-4-hydrogen")
    val proModel = GoogleAiSubscriptionHelper.findModel("gemini-4-argon")
    assertTrue(GoogleAiSubscriptionHelper.isModelUnlocked(freeModel, GoogleAiSubscriptionTier.FREE))
    assertFalse(GoogleAiSubscriptionHelper.isModelUnlocked(proModel, GoogleAiSubscriptionTier.FREE))
    assertTrue(GoogleAiSubscriptionHelper.isModelUnlocked(proModel, GoogleAiSubscriptionTier.PRO))
  }

  @Test
  fun kksTrainingRepository_coversChadormaluBlocksAndCleanCcppCodes() {
    val units = KksTrainingRepository.chadormaluUnits
    assertEquals(7, units.size)
    assertEquals(listOf("00", "11", "12", "10", "21", "22", "20"), units.map { it.kksPrefix })

    KksCategory.entries.forEach { category ->
      val filtered = KksTrainingRepository.filterSections(category, "")
      if (category != KksCategory.CHADORMLU_BLOCKS) {
        assertTrue("Expected KKS sections for $category", filtered.isNotEmpty())
      }
    }

    val wrongTags = listOf("10MBV22AP001", "10PGC", "10HBK", "10BCT")
    examMcqBankQuestions.forEach { q ->
      wrongTags.forEach { bad ->
        assertFalse("Stale wrong KKS '$bad' in MCQ ${q.id}", q.question.contains(bad) || q.explanation.contains(bad))
      }
    }
    examDescriptiveBankQuestions.forEach { q ->
      wrongTags.forEach { bad ->
        assertFalse("Stale wrong KKS '$bad' in Desc ${q.id}", q.question.contains(bad) || q.sampleModelAnswer.contains(bad))
      }
    }
  }
}
