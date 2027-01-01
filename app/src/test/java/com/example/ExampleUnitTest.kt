package com.example

import com.example.ai.GOOGLE_AI_ALL_MODELS
import com.example.ai.GoogleAiSubscriptionHelper
import com.example.ai.GoogleAiSubscriptionTier
import com.example.data.ConnectedDevicesRepository
import com.example.data.GiftCodeCatalog
import com.example.data.LevelEconomyHelper
import com.example.graphics.GraphicsBenchmarkClassifier
import com.example.graphics.GraphicsPresetCatalog
import com.example.graphics.GraphicsQualityLevel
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
    assertEquals("مدیر نیروگاه خورشیدی", validPersian.matchedPersonnel?.role)
    assertEquals("توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو", validPersian.matchedPersonnel?.secondaryRole)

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
    val current =
      ConnectedDeviceRecord(
        deviceId = "DEV_CURRENT",
        accountKey = "4440101992",
        accountLabel = "مهندس علی امراللهی",
        deviceFullName = "Samsung Galaxy S26 Ultra",
        brandName = "Samsung",
        appVersion = "69.0",
        serialNumber = "RFGL546JJXH",
        modelName = "SM-S948B",
        androidVersion = "Android 16",
        deviceLocation = "Yazd, Iran",
        deviceIp = "192.168.1.20",
        simNetwork = "همراه اول (IR-MCI)",
        deviceImageUrl = "https://stale-unrelated.example/person.jpg",
        lastSeenMillis = 1000L,
      )
    val sanitizedCurrent = DeviceTelemetryHelper.sanitizeRecord(current)
    assertEquals("", sanitizedCurrent.deviceImageUrl)
    assertEquals("smartphone", DeviceTelemetryHelper.resolveDeviceThumbnailKey(current))
    assertEquals("foldable", DeviceTelemetryHelper.resolveDeviceThumbnailKey(current.copy(deviceFullName = "Galaxy Z Fold 6")))
    assertEquals("tablet", DeviceTelemetryHelper.resolveDeviceThumbnailKey(current.copy(deviceFullName = "Galaxy Tab S10")))

    val other =
      current.copy(
        deviceId = "DEV_SECOND",
        deviceFullName = "Xiaomi 14",
        brandName = "Xiaomi",
        modelName = "23127PN0CG",
        deviceImageUrl = "https://old-wiki.example/unrelated.png",
        lastSeenMillis = 2000L,
      )

    val encoded = ConnectedDevicesRepository.encodeList(listOf(other))
    val decoded = ConnectedDevicesRepository.decodeList(encoded)
    assertTrue("Decoded records must strip legacy remote URLs", decoded.all { it.deviceImageUrl.isEmpty() })
    val merged =
      ConnectedDevicesRepository.mergeDevices(
        localCached = decoded,
        cloudDevices = emptyList(),
        currentDevice = current,
        activeAccountKey = "4440101992",
      )
    assertEquals(2, merged.size)
    assertEquals("DEV_CURRENT", merged.first().deviceId)
    assertTrue("Merged records must strip legacy remote URLs", merged.all { it.deviceImageUrl.isEmpty() })
  }

  @Test
  fun profileRoleCatalog_separatesMiningAndIndustrialAndFiltersRoles() {
    val mining = com.example.model.ProfileRoleCatalog.unitsFor(com.example.model.ProfileSectorCategory.MINING)
    val industrial = com.example.model.ProfileRoleCatalog.unitsFor(com.example.model.ProfileSectorCategory.INDUSTRIAL)
    assertTrue("Expected substantial mining units", mining.size >= 10)
    assertTrue("Expected substantial industrial units", industrial.size >= 15)
    assertTrue(industrial.any { it.titleFa.contains("فولادسازی - ارفع") })
    assertTrue(industrial.any { it.titleFa.contains("نیروگاه - سیکل ترکیبی سرو") })
    assertTrue(industrial.any { it.titleFa.contains("نیروگاه - خورشیدی") })
    assertTrue("Expected rich role catalog across categories", com.example.model.ProfileRoleCatalog.allRoles.size >= 70)
    val managers = com.example.model.ProfileRoleCatalog.filterRoles(com.example.model.ProfileRoleGroup.MANAGEMENT, "")
    val services = com.example.model.ProfileRoleCatalog.filterRoles(com.example.model.ProfileRoleGroup.SERVICES, "")
    assertTrue(managers.isNotEmpty() && services.isNotEmpty())
    val filtered = com.example.model.ProfileRoleCatalog.filterRoles(com.example.model.ProfileRoleGroup.ALL, "برق")
    assertTrue(filtered.isNotEmpty())
  }

  @Test
  fun loginValidation_splitsOwnerDualRolesCorrectly() {
    val owner = com.example.util.LoginValidationUtil.findVerifiedPersonnel("4440101992", "09135283922")
    assertNotNull("Expected verified owner record", owner)
    assertEquals("صنعتی", owner!!.sector)
    assertEquals("مدیر نیروگاه خورشیدی", owner.role)
    assertEquals("نیروگاه - خورشیدی", owner.department)
    assertEquals("صنعتی", owner.secondarySector)
    assertEquals("توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو", owner.secondaryRole)
    assertEquals("دفتر مرکزی / ستادی صنعتی", owner.secondaryDepartment)
  }

  @Test
  fun smartGreeting_readsFullNameAndBothRolesAndDefaultTtsIsOnline() {
    val prefs =
      com.example.data.UserPreferencesState(
        isGuestMode = false,
        userName = "مهندس علی امراللهی",
        userRole = "مدیر نیروگاه خورشیدی",
        userSecondaryRole = "توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو",
        language = com.example.data.AppLanguage.PERSIAN_FORMAL,
      )
    val script = com.example.ai.SmartGreetingHelper.buildGreetingScript(prefs)
    assertTrue(script.contains("علی امراللهی"))
    assertTrue(script.contains("مدیر نیروگاه خورشیدی"))
    assertTrue(script.contains("توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو"))
    assertEquals(com.example.data.TtsEngineMode.ONLINE, prefs.ttsEngineMode)
  }

  @Test
  fun walkthrough3dUpdater_enforcesSafeDataOnlyPathsAndParsesManifest() {
    assertTrue(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("models/pv_tracker_table_lod0.glb"))
    assertTrue(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("textures/tex_solar_pv_albedo.png"))
    assertTrue(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("maps/worlds_index.json"))
    // Reject traversal and executable payloads
    assertFalse(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("../evil.glb"))
    assertFalse(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("/abs/model.glb"))
    assertFalse(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("models/patch.dex"))
    assertFalse(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("models/app.apk"))
    assertFalse(com.example.walkthrough.Walkthrough3dContentUpdater.isSafeRelativeAssetPath("libs/libfoo.so"))
    assertEquals(
      "https://raw.githubusercontent.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company/main/dlc/walkthrough_3d/source/manifest.json",
      com.example.walkthrough.Walkthrough3dContentUpdater.MANIFEST_URL,
    )
    val parsed =
      com.example.walkthrough.Walkthrough3dContentUpdater.parseManifestJson(
        """
        {
          "contentVersion": 2,
          "versionLabel": "2.0.0",
          "updatedAt": "2026-12-29",
          "files": [
            {"path": "models/test.glb", "category": "models", "sizeBytes": 1234, "sha256": "abcd"},
            {"path": "models/hack.dex", "category": "models", "sizeBytes": 100, "sha256": "ffff"}
          ]
        }
        """.trimIndent(),
      )
    assertNotNull(parsed)
    assertEquals(2, parsed!!.contentVersion)
    assertEquals(1, parsed.files.size)
    assertEquals("models/test.glb", parsed.files.first().path)
  }

  @Test
  fun homeHierarchyCatalog_resolvesIndustrialPowerSolarOmidAndMining() {
    val rootIndustrial = com.example.model.HomeHierarchyCatalog.industrialRootNode
    val rootMining = com.example.model.HomeHierarchyCatalog.miningRootNode
    assertTrue("Expected industrial units including power plants", rootIndustrial.children.size >= 6)
    assertTrue("Expected mining sub-units", rootMining.children.size >= 4)

    val path =
      com.example.model.HomeHierarchyCatalog.resolvePath(
        listOf("division_industrial", "ind_power_plants", "power_solar_group", "solar_omid"),
      )
    assertEquals(4, path.size)
    assertEquals("division_industrial", path[0].id)
    assertEquals("ind_power_plants", path[1].id)
    assertEquals("power_solar_group", path[2].id)
    val omid = path[3]
    assertEquals("solar_omid", omid.id)
    assertTrue("Omid solar plant must expose multiple gallery photos", omid.galleryRes.size >= 3)
    assertTrue("Omid solar plant must expose verified technical specs", omid.specs.size >= 4)
    val solarNode = path[2]
    assertEquals("Expected all 4 solar sites under solar_plants", 4, solarNode.children.size)
  }

  @Test
  fun powerplantGlossaryCourse_usesNeutralIdWithoutRestrictedThirdPartyTerms() {
    val allCourses = com.example.model.TrainingPdfCoursesRepository.courses
    assertTrue("Expected renamed pdf_powerplant_glossary course", allCourses.any { it.id == "pdf_powerplant_glossary" })
    assertTrue(
      "Expected public web references without legacy booklet identifiers",
      allCourses.none { it.id.contains("ma" + "pna", ignoreCase = true) },
    )
    val gtCourse = allCourses.firstOrNull { it.id == "pdf_drive_gas_book" }
    assertNotNull(gtCourse)
    assertTrue(gtCourse!!.authorsOrOrigin.contains("siemens-energy.com"))
  }

  @Test
  fun voicePackDlcManager_enforcesDataOnlyAndParsesManifest() {
    assertTrue(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/fa-IR/cue_ready.wav"))
    assertTrue(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/en-US/phrases.json"))
    assertTrue(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/en-GB/voice_01.ogg"))
    // Strictly reject executable Android payloads & path traversal
    assertFalse(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/fa-IR/voice.apk"))
    assertFalse(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/fa-IR/engine.dex"))
    assertFalse(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("packs/fa-IR/libtts.so"))
    assertFalse(com.example.ai.VoicePackDlcManager.isSafeRelativeAssetPath("../evil.wav"))
    assertEquals(
      "https://raw.githubusercontent.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company/main/dlc/voice_packs/manifest.json",
      com.example.ai.VoicePackDlcManager.MANIFEST_URL,
    )
    assertEquals(4, com.example.ai.VoicePackDlcManager.defaultCatalogSpecs.size)
    val parsed =
      com.example.ai.VoicePackDlcManager.parseManifestJson(
        """
        {
          "schemaVersion": 1,
          "updatedAt": "2026-12-30",
          "packs": [
            {
              "packId": "fa_ir",
              "locale": "fa-IR",
              "titleFa": "فارسی",
              "version": 2,
              "versionLabel": "1.1.0",
              "files": [
                {"path": "packs/fa-IR/cue_ready.wav", "sizeBytes": 1024, "sha256": "abcd"},
                {"path": "packs/fa-IR/evil.apk", "sizeBytes": 999, "sha256": "ffff"}
              ]
            }
          ]
        }
        """.trimIndent(),
      )
    assertNotNull(parsed)
    assertEquals(1, parsed!!.packs.size)
    assertEquals(1, parsed.packs.first().files.size)
    assertEquals("packs/fa-IR/cue_ready.wav", parsed.packs.first().files.first().path)
    assertEquals(2, parsed.packs.first().version)
  }

  @Test
  fun dlcHubManager_enforcesDataOnlyAndParsesMasterManifest() {
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("exam/exam_catalog.json"))
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("library/courses/pdf_v94_2_ccpp.json"))
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("walkthrough_3d/source/models/inverter.glb"))
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("voice_packs/packs/fa-IR/cue_ready.wav"))
    // Strictly reject executable Android payloads & path traversal
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("exam/exam_plugin.apk"))
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("library/reader.dex"))
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("walkthrough_3d/libunity.so"))
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("voice_packs/plugin.jar"))
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("../secret.json"))
    assertEquals(
      "https://raw.githubusercontent.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company/main/dlc/manifest.json",
      com.example.dlc.DlcHubManager.MANIFEST_URL,
    )
    assertEquals(5, com.example.dlc.DlcHubManager.defaultModuleSummaries.size)
    assertTrue(com.example.dlc.DlcHubManager.defaultModuleSummaries.any { it.moduleId == "graphic_engine" })
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("graphic_engine/unity/2023/engine_profile.json"))
    assertTrue(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("graphic_engine/unreal/ue5/scene_manifest.json"))
    assertFalse(com.example.dlc.DlcHubManager.isSafeRelativeAssetPath("graphic_engine/unity/2024/libunity.so"))
    val parsed =
      com.example.dlc.DlcHubManager.parseMasterManifest(
        """
        {
          "schemaVersion": 1,
          "updatedAt": "2026-12-30",
          "policyCompliance": "DATA_ONLY_NO_EXECUTABLE_APK_FROM_GITHUB",
          "descriptionFa": "مرکز DLC",
          "modules": [
            {
              "moduleId": "exam",
              "titleFa": "آزمون",
              "titleEn": "Exam",
              "version": 2,
              "versionLabel": "1.1.0",
              "files": [
                {"path": "exam/exam_catalog.json", "sizeBytes": 512, "sha256": "abcd1234"},
                {"path": "exam/evil.apk", "sizeBytes": 999, "sha256": "ffff"}
              ]
            }
          ]
        }
        """.trimIndent(),
      )
    assertNotNull(parsed)
    assertEquals(1, parsed!!.modules.size)
    assertEquals(1, parsed.modules.first().files.size)
    assertEquals("exam/exam_catalog.json", parsed.modules.first().files.first().path)
    assertEquals(2, parsed.modules.first().version)
    assertEquals("DATA_ONLY_NO_EXECUTABLE_APK_FROM_GITHUB", parsed.policyCompliance)
  }

  @Test
  fun cloudTtsEngine_detectsAudioContainerMagicBytes() {
    val wavBytes = "RIFF\u0024\u0000\u0000\u0000WAVEfmt ".toByteArray(Charsets.ISO_8859_1)
    assertEquals("wav", com.example.ai.CloudTtsEngine.detectAudioFormat("audio/pcm", wavBytes))
    val oggBytes = "OggS\u0000\u0002\u0000\u0000".toByteArray(Charsets.ISO_8859_1)
    assertEquals("ogg", com.example.ai.CloudTtsEngine.detectAudioFormat("application/octet-stream", oggBytes))
    val mp3Bytes = "ID3\u0003\u0000\u0000".toByteArray(Charsets.ISO_8859_1)
    assertEquals("mp3", com.example.ai.CloudTtsEngine.detectAudioFormat("audio/raw", mp3Bytes))
    val pcmBytes = ByteArray(16) { 1 }
    assertEquals("pcm", com.example.ai.CloudTtsEngine.detectAudioFormat("audio/L16;codec=pcm;rate=24000", pcmBytes))
  }

  @Test
  fun productionStatsRepository_containsValidAnnualSeriesAndGrowth() {
    val series = com.example.model.ProductionStatsRepository.annualSeries
    assertTrue("Expected multi-year production series", series.size >= 6)
    assertEquals(1398, series.first().jalaliYear)
    assertEquals(1404, series.last().jalaliYear)
    assertTrue(com.example.model.ProductionStatsRepository.totalNominalSolidMt() > 15f)
    val slices = com.example.model.ProductionStatsRepository.valueChainSlices()
    assertEquals(5, slices.size)
    assertTrue(slices.all { it.latestMt > 0f && it.nominalMt > 0f })
  }

  @Test
  fun virtualTourCatalog_exposesPanoramicScenesWithHotspots() {
    val scenes = com.example.model.VirtualTourCatalog.scenes
    assertEquals(4, scenes.size)
    assertTrue(scenes.all { it.isConceptualIllustration })
    assertTrue(scenes.all { it.hotspots.size >= 3 })
    assertTrue(
      scenes.flatMap { it.hotspots }.all { it.xFraction in 0f..1f && it.yFraction in 0f..1f },
    )
    assertEquals(
      1,
      com.example.model.VirtualTourCatalog.filterByCategory(com.example.model.PanoramaCategory.MINING).size,
    )
  }

  @Test
  fun companyNewsRepository_parsesJsonAndEnforcesHttpsUrls() {
    assertTrue(com.example.model.CompanyNewsRepository.isSafeExternalUrl("https://codal.ir"))
    assertTrue(com.example.model.CompanyNewsRepository.isSafeExternalUrl("https://www.chadormalu.com/news"))
    assertFalse(com.example.model.CompanyNewsRepository.isSafeExternalUrl("http://insecure.example.com"))
    assertFalse(com.example.model.CompanyNewsRepository.isSafeExternalUrl("javascript:alert(1)"))
    assertFalse(com.example.model.CompanyNewsRepository.isSafeExternalUrl("https://bad url.com"))

    val parsed =
      com.example.model.CompanyNewsRepository.parseNewsFeedJson(
        """
        {
          "schemaVersion": 1,
          "updatedAtFa": "دی ۱۴۰۵",
          "items": [
            {
              "id": "n1",
              "titleFa": "خبر عادی",
              "summaryFa": "خلاصه",
              "category": "mining",
              "publishedDateFa": "۱۴۰۵",
              "sourceNameFa": "کدال",
              "sourceUrl": "http://unsafe.example.com",
              "isPinned": false
            },
            {
              "id": "n2",
              "titleFa": "اطلاعیه مهم",
              "summaryFa": "سنجاق‌شده",
              "category": "announcement",
              "publishedDateFa": "۱۴۰۵",
              "sourceNameFa": "کچاد",
              "sourceUrl": "https://www.chadormalu.com",
              "isPinned": true
            }
          ]
        }
        """.trimIndent(),
      )
    assertEquals(2, parsed.items.size)
    // Pinned item sorted first with safe https URL retained
    assertEquals("n2", parsed.items.first().id)
    assertEquals("https://www.chadormalu.com", parsed.items.first().sourceUrl)
    // Unsafe http URL stripped
    assertEquals("", parsed.items.last().sourceUrl)
    assertEquals(
      com.example.model.NewsCategory.MINING,
      parsed.items.last().resolvedCategory(),
    )
  }

  @Test
  fun persianNameGenderDetector_infersMaleAndFemaleFromNamesAndHonorifics() {
    assertEquals(
      com.example.data.UserGender.MALE,
      com.example.util.PersianNameGenderDetector.inferGender("مهندس علی امراللهی"),
    )
    assertEquals(
      com.example.data.UserGender.FEMALE,
      com.example.util.PersianNameGenderDetector.inferGender("خانم مریم رضایی"),
    )
    assertEquals(
      com.example.data.UserGender.FEMALE,
      com.example.util.PersianNameGenderDetector.inferGender("زهرا حسینی"),
    )
    assertEquals(
      com.example.data.UserGender.MALE,
      com.example.util.PersianNameGenderDetector.inferGender("محمدرضا کمالی"),
    )
    assertEquals(
      com.example.data.UserGender.FEMALE,
      com.example.util.PersianNameGenderDetector.inferGender("سیده فاطمه موسوی"),
    )
    assertEquals(
      com.example.data.UserGender.UNSPECIFIED,
      com.example.util.PersianNameGenderDetector.inferGender("بازدید کننده سازمانی"),
    )
    assertEquals(
      com.example.data.UserGender.MALE,
      com.example.util.LoginValidationUtil.findVerifiedPersonnel("4440101992", "09135283922")?.gender,
    )
  }

  @Test
  fun roleBasedAiPrompts_personalizesForDualRolesAndOrganizationalVisitor() {
    val guestPrefs =
      com.example.data.UserPreferencesState(
        isGuestMode = true,
        userName = "بازدید کننده سازمانی",
        userRole = "بازدید کننده سازمانی",
      )
    val guestSet = com.example.ai.RoleBasedAiPrompts.buildForUser(guestPrefs)
    assertTrue(guestSet.isVisitor)
    assertTrue(guestSet.suggestions.isNotEmpty())
    assertTrue(guestSet.activeRoleBadges.contains("بازدید کننده سازمانی"))

    val dualRolePrefs =
      com.example.data.UserPreferencesState(
        isGuestMode = false,
        userName = "مهندس علی امراللهی",
        userRole = "مدیر نیروگاه خورشیدی",
        userSecondaryRole = "توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو",
      )
    val dualSet = com.example.ai.RoleBasedAiPrompts.buildForUser(dualRolePrefs)
    assertFalse(dualSet.isVisitor)
    assertEquals(2, dualSet.activeRoleBadges.size)
    assertTrue(dualSet.suggestions.size >= 4)
    assertTrue(
      "Expected both primary and secondary role prompts",
      dualSet.suggestions.any { it.roleTag == "مدیر نیروگاه خورشیدی" } &&
        dualSet.suggestions.any { it.roleTag == "توسعه‌دهنده و برنامه‌نویس سوپر اپلیکیشن چادرملو" },
    )
  }

  @Test
  fun walkthroughWorlds_useRealGoogleMapsMetricScaleAndMatchingSatelliteZoom() {
    val worlds = com.example.model.LiveWalkthroughRepository.allWorlds
    val master = worlds.first { it.id == "walk_chadormalu_master" }
    val sarv = worlds.first { it.id == "walk_ccpp_sarv" }
    val solar = worlds.first { it.id == "walk_solar_omid" }
    val sub = worlds.first { it.id == "walk_substation_sarv" }
    val mine = worlds.first { it.id == "walk_mining_chadormalu" }

    // Master complex spans ~4.4 km x 3.9 km, well above the cramped pre-v93 layout
    assertTrue("Master real width expected >= 4000m, got ${master.realWidthMeters}", master.realWidthMeters >= 4000)
    assertTrue("Master worldHalfWidth expected >= 1400, got ${master.worldHalfWidth}", master.worldHalfWidth >= 1400f)
    assertEquals(14, com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.recommendedSatelliteZoom(master))
    assertEquals(15, com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.recommendedSatelliteZoom(mine))
    assertEquals(15, com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.recommendedSatelliteZoom(solar))
    assertEquals(16, com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.recommendedSatelliteZoom(sarv))
    assertEquals(16, com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.recommendedSatelliteZoom(sub))

    worlds.forEach { w ->
      assertTrue("Scale label missing on ${w.id}", w.mapScaleLabelFa.contains("گوگل‌مپ"))
      assertTrue("metersPerUnit must be positive on ${w.id}", w.metersPerUnit > 0.3f)
      val bounds = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.computeWorldGeoBounds(w)
      assertTrue("Lat bounds inverted on ${w.id}", bounds.maxLat > bounds.minLat)
      assertTrue("Lng bounds inverted on ${w.id}", bounds.maxLng > bounds.minLng)
    }
  }

  @Test
  fun changelogRepository_containsVersion98Through69() {
    val v98 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 98 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 98", v98)
    assertEquals("98.0", v98!!.versionLabel)
    assertTrue(v98.highlightsFa.isNotEmpty())
    val v97 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 97 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 97", v97)
    assertEquals("97.0", v97!!.versionLabel)
    assertTrue(v97.highlightsFa.isNotEmpty())
    val v96 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 96 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 96", v96)
    assertEquals("96.0", v96!!.versionLabel)
    assertTrue(v96.highlightsFa.isNotEmpty())
    val v95 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 95 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 95", v95)
    assertEquals("95.0", v95!!.versionLabel)
    assertTrue(v95.highlightsFa.isNotEmpty())
    val v94 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 94 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 94", v94)
    assertEquals("94.0", v94!!.versionLabel)
    assertTrue(v94.highlightsFa.isNotEmpty())
    val brandPalette = com.example.data.AppColorPalette.CHADORMALU_IDENTITY
    assertEquals("#1D5B8C", brandPalette.primaryHex)
    assertEquals("#E5A93B", brandPalette.secondaryHex)
    assertEquals("#2EA8E0", brandPalette.accentHex)
    val v93 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 93 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 93", v93)
    assertEquals("93.0", v93!!.versionLabel)
    assertTrue(v93.highlightsFa.isNotEmpty())
    val v92 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 92 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 92", v92)
    assertEquals("92.0", v92!!.versionLabel)
    assertTrue(v92.highlightsFa.isNotEmpty())
    val v91 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 91 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 91", v91)
    assertEquals("91.0", v91!!.versionLabel)
    assertTrue(v91.highlightsFa.isNotEmpty())
    val v90 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 90 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 90", v90)
    assertEquals("90.0", v90!!.versionLabel)
    assertTrue(v90.highlightsFa.isNotEmpty())
    val v89 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 89 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 89", v89)
    assertEquals("89.0", v89!!.versionLabel)
    assertTrue(v89.highlightsFa.isNotEmpty())
    val v88 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 88 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 88", v88)
    assertEquals("88.0", v88!!.versionLabel)
    assertTrue(v88.highlightsFa.isNotEmpty())
    val v87 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 87 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 87", v87)
    assertEquals("87.0", v87!!.versionLabel)
    assertTrue(v87.highlightsFa.isNotEmpty())
    val v86 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 86 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 86", v86)
    assertEquals("86.0", v86!!.versionLabel)
    assertTrue(v86.highlightsFa.isNotEmpty())
    val v85 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 85 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 85", v85)
    assertEquals("85.0", v85!!.versionLabel)
    assertTrue(v85.highlightsFa.isNotEmpty())
    val v84 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 84 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 84", v84)
    assertEquals("84.0", v84!!.versionLabel)
    assertTrue(v84.highlightsFa.isNotEmpty())
    val v83 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 83 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 83", v83)
    assertEquals("83.0", v83!!.versionLabel)
    assertTrue(v83.highlightsFa.isNotEmpty())
    val v82 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 82 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 82", v82)
    assertEquals("82.0", v82!!.versionLabel)
    assertTrue(v82.highlightsFa.isNotEmpty())
    val v81 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 81 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 81", v81)
    assertEquals("81.0", v81!!.versionLabel)
    assertTrue(v81.highlightsFa.isNotEmpty())
    val v80 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 80 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 80", v80)
    assertEquals("80.0", v80!!.versionLabel)
    assertTrue(v80.highlightsFa.isNotEmpty())
    val v79 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 79 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 79", v79)
    assertEquals("79.0", v79!!.versionLabel)
    assertTrue(v79.highlightsFa.isNotEmpty())
    val v78 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 78 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 78", v78)
    assertEquals("78.0", v78!!.versionLabel)
    assertTrue(v78.highlightsFa.isNotEmpty())
    val v77 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 77 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 77", v77)
    assertEquals("77.0", v77!!.versionLabel)
    assertTrue(v77.highlightsFa.isNotEmpty())
    val v76 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 76 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 76", v76)
    assertEquals("76.0", v76!!.versionLabel)
    assertTrue(v76.highlightsFa.isNotEmpty())
    val v75 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 75 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 75", v75)
    assertEquals("75.0", v75!!.versionLabel)
    assertTrue(v75.highlightsFa.isNotEmpty())
    val v74 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 74 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 74", v74)
    assertEquals("74.0", v74!!.versionLabel)
    assertTrue(v74.highlightsFa.isNotEmpty())
    val v73 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 73 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 73", v73)
    assertEquals("73.0", v73!!.versionLabel)
    assertTrue(v73.highlightsFa.isNotEmpty())
    val v72 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 72 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 72", v72)
    assertEquals("72.0", v72!!.versionLabel)
    assertTrue(v72.highlightsFa.isNotEmpty())
    val v71 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 71 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 71", v71)
    assertEquals("71.0", v71!!.versionLabel)
    assertTrue(v71.highlightsFa.isNotEmpty())
    val v70 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 70 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 70", v70)
    assertEquals("70.0", v70!!.versionLabel)
    val v69 = ChangelogRepository.allReleases.firstOrNull { it.versionNumber == 69 }
    assertNotNull("Expected explicit ChangelogReleaseEntry for version 69", v69)
    assertEquals("69.0", v69!!.versionLabel)
    val group6 = ChangelogRepository.groupedTenByTen.firstOrNull { it.groupIndex == 6 }
    assertNotNull("Expected group 6 (versions 61..70)", group6)
    assertTrue(group6!!.entries.any { it.versionNumber == 70 })
    assertTrue(group6.entries.any { it.versionNumber == 69 })
  }

  @Test
  fun defaultPreferences_matchSystemThemeWeatherOffAndTurboSpeed() {
    val defaults = com.example.data.UserPreferencesState()
    assertEquals(com.example.data.ThemeMode.SYSTEM, defaults.themeMode)
    assertEquals(com.example.data.WeatherEnvironmentMode.OFF, defaults.weatherMode)
    assertEquals(com.example.data.AppSpeedPreset.TURBO, defaults.speedPreset)
  }

  @Test
  fun globalSearchRepository_indexesSectionsPlantsCompaniesAnd3dSites() {
    val all = com.example.ui.components.GlobalSearchRepository.allItems
    assertTrue("Expected at least 25 searchable items", all.size >= 25)
    assertEquals(all.size, all.map { it.id }.toSet().size)

    val sarvMatches = com.example.ui.components.GlobalSearchRepository.filter("سرو")
    assertTrue("Expected Sarv matches", sarvMatches.isNotEmpty())

    val powerOnly =
      com.example.ui.components.GlobalSearchRepository.filter(
        query = "",
        category = com.example.ui.components.GlobalSearchCategory.POWER,
      )
    assertTrue(powerOnly.all { it.category == com.example.ui.components.GlobalSearchCategory.POWER })
    assertTrue(powerOnly.size >= 4)

    val emptyMatches = com.example.ui.components.GlobalSearchRepository.filter("zzzz_nonexistent_xyz")
    assertTrue(emptyMatches.isEmpty())
  }

  @Test
  fun v59_portalRenameGalleryRemovedAndAutofillHostValidation() {
    val locale = com.example.i18n.AppLocaleContext()
    assertEquals("پورتال", com.example.i18n.UiText.tabLibrary(locale))
    assertEquals("سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو", com.example.i18n.UiText.homeSectionsTitle(locale))

    assertTrue(com.example.model.ChadormaluSystemsRepository.allPortals.none { it.id == "ind_gallery" })

    assertTrue(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://vachad.com"))
    assertTrue(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://tachad.app/login"))
    assertTrue(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://ind.chadormalu.ir"))
    assertTrue(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("http://my.mic.co.ir/portal"))
    assertFalse(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://evil-vachad.com"))
    assertFalse(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://vachad.com.evil.example"))
    assertFalse(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("javascript:alert(1)"))
    assertFalse(com.example.util.AutofillHelper.isTrustedChadormaluPortalUrl("https://google.com"))

    val js = com.example.util.AutofillHelper.buildAutoFillPortalJs("۰۹۱۳۵۲۸۳۹۲۲", "۴۴۴۰۱۰۱۹۹۲\";alert(1)//")
    assertTrue(js.contains("var phone = \"09135283922\";"))
    assertTrue(js.contains("var nat = \"44401019921\";"))
    assertFalse(js.contains("alert(1)"))
    assertFalse(js.contains(".submit()"))
  }

  @Test
  fun liveWalkthrough_coversFiveRealLayoutWorldsWithSafeSpawnsAndCollisions() {
    val worlds = com.example.model.LiveWalkthroughRepository.allWorlds
    assertEquals(5, worlds.size)
    assertEquals(5, worlds.map { it.id }.toSet().size)
    val expectedIds = setOf(
      "walk_chadormalu_master",
      "walk_ccpp_sarv",
      "walk_solar_omid",
      "walk_substation_sarv",
      "walk_mining_chadormalu",
    )
    assertEquals(expectedIds, worlds.map { it.id }.toSet())
    assertFalse(worlds.first { it.id == "walk_chadormalu_master" }.hasExactAerialMatch)
    assertTrue(worlds.first { it.id == "walk_ccpp_sarv" }.hasExactAerialMatch)
    assertTrue(worlds.first { it.id == "walk_solar_omid" }.hasExactAerialMatch)
    assertFalse(worlds.first { it.id == "walk_substation_sarv" }.hasExactAerialMatch)
    assertFalse(worlds.first { it.id == "walk_mining_chadormalu" }.hasExactAerialMatch)

    worlds.forEach { w ->
      assertTrue("Structures required for ${w.id}", w.structures.size >= 5)
      assertTrue("Roads required for ${w.id}", w.roads.isNotEmpty())
      assertTrue("POIs required for ${w.id}", w.pois.size >= 3)
      val spawnRes = com.example.model.LiveWalkthroughRepository.resolveCollision(w, w.spawnX, w.spawnY, 7.5f)
      assertFalse("Player spawn collides in ${w.id} at (${w.spawnX}, ${w.spawnY})", spawnRes.collided)
      val vehRes = com.example.model.LiveWalkthroughRepository.resolveCollision(w, w.vehicleSpawnX, w.vehicleSpawnY, 14f)
      assertFalse("Vehicle spawn collides in ${w.id} at (${w.vehicleSpawnX}, ${w.vehicleSpawnY})", vehRes.collided)
      val (lat, lng) = com.example.model.LiveWalkthroughRepository.worldToLatLng(w, w.spawnX, w.spawnY)
      assertTrue("Mapped lat valid in ${w.id}", lat in 25.0..40.0)
      assertTrue("Mapped lng valid in ${w.id}", lng in 44.0..63.5)
      val edge = com.example.model.LiveWalkthroughRepository.resolveCollision(w, w.worldHalfWidth + 100f, 0f, 7.5f)
      assertTrue("Boundary clamp failed in ${w.id}", edge.collided && edge.x <= w.worldHalfWidth)
    }
  }

  @Test
  fun siteView3d_coversAll13FacilitiesWithValidCoordsAndExactRenders() {
    val sites = com.example.model.SiteView3dRepository.allSites
    assertEquals(13, sites.size)
    assertEquals(13, sites.map { it.id }.toSet().size)
    assertEquals(2, sites.count { it.isExactSatelliteRender })
    assertTrue(sites.first { it.id == "view3d_ccpp_sarv" }.isExactSatelliteRender)
    assertTrue(sites.first { it.id == "view3d_solar_omid" }.isExactSatelliteRender)
    com.example.model.SiteView3dCategory.entries.forEach { cat ->
      assertTrue("Missing sites for $cat", sites.any { it.category == cat })
    }
    sites.forEach { site ->
      assertTrue("Invalid latitude on ${site.id}", site.mapPin.latitude in 25.0..40.0)
      assertTrue("Invalid longitude on ${site.id}", site.mapPin.longitude in 44.0..63.5)
      assertTrue("Expected Google Earth 3D URL on ${site.id}", site.googleEarth3dUrl.startsWith("https://earth.google.com/web/@"))
      assertTrue("Expected Google Maps satellite URL on ${site.id}", site.googleMapsSatelliteUrl.startsWith("https://www.google.com/maps/@"))
      assertTrue("Expected >= 5 hotspots on ${site.id}", site.hotspots.size >= 5)
      site.hotspots.forEach { h ->
        assertTrue("xNorm out of bounds on ${site.id}#${h.number}", h.xNorm in 0.05f..0.95f)
        assertTrue("yNorm out of bounds on ${site.id}#${h.number}", h.yNorm in 0.05f..0.95f)
        assertTrue("Blank label on ${site.id}#${h.number}", h.labelFa.isNotBlank())
      }
      val html =
        com.example.ui.components.SiteView3dHtmlBuilder.buildLiveSatelliteHtml(
          site = site,
          tilt3d = true,
          tileMode = "google_hybrid",
          tiltDegrees = 52,
          bearingDegrees = 120,
        )
      assertTrue("Leaflet HTML missing maxZoom 21 on ${site.id}", html.contains("maxZoom: 21"))
      assertTrue("Leaflet HTML missing 3D tilt transform on ${site.id}", html.contains("rotateX(52deg)"))
      assertTrue("Leaflet HTML missing compass rotation on ${site.id}", html.contains("rotateZ(120deg)"))
      assertFalse("Live satellite HTML must not render guessed equipment pin class", html.contains("ch-pin"))
    }
  }

  @Test
  fun cad3dBlueprints_coverAllCcppAndSolarSectionsWithValidPins() {
    val all = com.example.model.Cad3dBlueprintsRepository.allBlueprints
    assertEquals(12, all.size)
    assertEquals(8, com.example.model.Cad3dBlueprintsRepository.ccppBlueprints.size)
    assertEquals(4, com.example.model.Cad3dBlueprintsRepository.solarBlueprints.size)
    assertEquals(all.size, all.map { it.id }.toSet().size)
    all.forEach { bp ->
      assertTrue("Blueprint ${bp.id} must have callouts", bp.callouts.size >= 6)
      assertTrue("Blueprint ${bp.id} must have KKS group", bp.kksGroup.isNotBlank())
      bp.callouts.forEach { pin ->
        assertTrue("Pin xNorm out of bounds on ${bp.id}#${pin.number}", pin.xNorm in 0.02f..0.98f)
        assertTrue("Pin yNorm out of bounds on ${bp.id}#${pin.number}", pin.yNorm in 0.02f..0.98f)
        assertTrue("Pin label empty on ${bp.id}#${pin.number}", pin.labelFa.isNotBlank())
        assertTrue("Pin KKS empty on ${bp.id}#${pin.number}", pin.kksCode.isNotBlank())
      }
    }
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
    val heliumModel = GoogleAiSubscriptionHelper.findModel("gemini-4-helium")
    assertEquals("gemini-4-helium", heliumModel.id)
    assertEquals(GoogleAiSubscriptionTier.FREE, heliumModel.tier)
    assertTrue(heliumModel.supportsChat)
    val proModel = GoogleAiSubscriptionHelper.findModel("gemini-4-argon")
    assertTrue(GoogleAiSubscriptionHelper.isModelUnlocked(freeModel, GoogleAiSubscriptionTier.FREE))
    assertTrue(GoogleAiSubscriptionHelper.isModelUnlocked(heliumModel, GoogleAiSubscriptionTier.FREE))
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

  @Test
  fun walkthrough3d_glbParser_parsesMinimalValidGlbAndRejectsCorruptData() {
    val invalid = com.example.ui.walkthrough3d.GlbGltfLoader.parseGlbBytes(ByteArray(8))
    assertTrue(invalid.isFailure)

    // Construct a minimal valid binary glTF 2.0 triangle (.glb)
    val json =
      """{"asset":{"version":"2.0"},"buffers":[{"byteLength":36}],"bufferViews":[{"buffer":0,"byteOffset":0,"byteLength":36}],"accessors":[{"bufferView":0,"componentType":5126,"count":3,"type":"VEC3"}],"materials":[{"pbrMetallicRoughness":{"baseColorFactor":[0.2,0.6,0.9,1.0],"metallicFactor":0.5,"roughnessFactor":0.3}}],"meshes":[{"name":"TestTri","primitives":[{"attributes":{"POSITION":0},"material":0}]}]}"""
    val rawJson = json.toByteArray(Charsets.UTF_8)
    val paddedJsonLen = (rawJson.size + 3) and 3.inv()
    val jsonChunk = java.util.Arrays.copyOf(rawJson, paddedJsonLen)
    for (i in rawJson.size until paddedJsonLen) jsonChunk[i] = ' '.code.toByte()

    val binBytes = java.nio.ByteBuffer.allocate(36).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
      putFloat(0f); putFloat(0f); putFloat(0f)
      putFloat(1f); putFloat(0f); putFloat(0f)
      putFloat(0f); putFloat(1f); putFloat(0f)
    }.array()

    val totalLen = 12 + 8 + jsonChunk.size + 8 + binBytes.size
    val glb =
      java.nio.ByteBuffer.allocate(totalLen).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.GLB_MAGIC)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.GLB_VERSION)
        putInt(totalLen)
        putInt(jsonChunk.size)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.CHUNK_JSON)
        put(jsonChunk)
        putInt(binBytes.size)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.CHUNK_BIN)
        put(binBytes)
      }.array()

    val parsed = com.example.ui.walkthrough3d.GlbGltfLoader.parseGlbBytes(glb).getOrThrow()
    assertEquals("TestTri", parsed.name)
    assertEquals(3, parsed.totalVertices)
    assertEquals(1, parsed.primitives.size)
    assertEquals(0.5f, parsed.primitives.first().material.metallic, 0.01f)
    assertEquals(0.3f, parsed.primitives.first().material.roughness, 0.01f)
  }

  @Test
  fun walkthrough3d_geoTerrainLodSkeletalRigAndWallSlide_workAccurately() {
    val world = com.example.model.LiveWalkthroughRepository.allWorlds.first()
    val tile = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.latLngToTile(world.mapPin.latitude, world.mapPin.longitude, 16)
    val (latNw, lngNw) = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.tileToLatLngNorthWest(tile)
    assertTrue("Expected realistic Yazd lat", latNw in 28.0..36.0)
    assertTrue("Expected realistic Yazd lng", lngNw in 50.0..58.0)

    val padElev = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.sampleElevationMeters(world, 0f, 0f)
    val mountainElev = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.sampleElevationMeters(world, world.worldHalfWidth + 600f, 0f)
    assertTrue("Mountain ring should rise above industrial pad", mountainElev > padElev + 50f)

    assertEquals(
      com.example.ui.walkthrough3d.Gl3dLodTier.HIGH,
      com.example.ui.walkthrough3d.Gl3dLodAndMemoryManager.selectLod(120f, com.example.ui.walkthrough3d.Gl3dQualityPreset.AUTO),
    )
    assertEquals(
      com.example.ui.walkthrough3d.Gl3dLodTier.LOW,
      com.example.ui.walkthrough3d.Gl3dLodAndMemoryManager.selectLod(650f, com.example.ui.walkthrough3d.Gl3dQualityPreset.TURBO),
    )

    val walkPose = com.example.ui.walkthrough3d.EngineerSkeletonRig.samplePose(walkCycle = 0.2f, isMoving = true, isSprinting = false)
    val sprintPose = com.example.ui.walkthrough3d.EngineerSkeletonRig.samplePose(walkCycle = 0.2f, isMoving = true, isSprinting = true)
    assertTrue("Sprint lean should exceed walk lean", sprintPose.spineLeanDeg > walkPose.spineLeanDeg)

    val slid =
      com.example.model.LiveWalkthroughRepository.resolveCollisionWithSlide(
        world = world,
        fromX = world.spawnX,
        fromY = world.spawnY,
        toX = world.worldHalfWidth + 50f,
        toY = world.spawnY + 12f,
        radius = 7.5f,
      )
    assertTrue("Boundary slide should preserve Y movement", slid.collided && slid.y > world.spawnY)
  }

  @Test
  fun walkthrough3d_v68_mercatorUvAlignment_cameraCollision_wheelSpin_jumpPose_andGlbNodesWarnings() {
    val world = com.example.model.LiveWalkthroughRepository.allWorlds.first()
    val bounds = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.computeWorldGeoBounds(world)
    val centerTile = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.latLngToTile(world.mapPin.latitude, world.mapPin.longitude, 16)
    val uv = com.example.ui.walkthrough3d.Gl3dTerrainGeoProvider.computeMosaicUvRect(bounds, centerTile, gridRadiusTiles = 1)
    assertTrue("UV u0 must be in [0,1) and < u1", uv.u0 >= 0f && uv.u0 < uv.u1 && uv.u1 <= 1f)
    assertTrue("UV v0 must be in [0,1) and < v1", uv.v0 >= 0f && uv.v0 < uv.v1 && uv.v1 <= 1f)

    // Camera collision clamps height above terrain and pulls inside obstacle LOS
    val (_, safeY, _) =
      com.example.model.LiveWalkthroughRepository.resolveCameraCollision(
        world = world,
        targetX = world.spawnX,
        targetZ = world.spawnY,
        desiredCamX = world.spawnX,
        desiredCamY = -5f,
        desiredCamZ = world.spawnY + 80f,
        minTerrainY = 12f,
        clearance = 8f,
      )
    assertTrue("Camera height must stay >= minTerrainY + clearance", safeY >= 20f)

    // Wheel spin angle strictly proportional to linear speed & dt
    val spinSlow = com.example.ui.walkthrough3d.EngineerSkeletonRig.computeWheelSpinDeltaDeg(10f, 2.7f, 0.1f)
    val spinFast = com.example.ui.walkthrough3d.EngineerSkeletonRig.computeWheelSpinDeltaDeg(20f, 2.7f, 0.1f)
    assertEquals(spinSlow * 2f, spinFast, 0.05f)

    // Airborne jump & landing squash poses differ from grounded idle
    val airPose = com.example.ui.walkthrough3d.EngineerSkeletonRig.samplePose(0f, isMoving = false, isSprinting = false, isAirborne = true, verticalVel = 50f)
    val landPose = com.example.ui.walkthrough3d.EngineerSkeletonRig.samplePose(0f, isMoving = false, isSprinting = false, isAirborne = false, landingSquash = 1f)
    assertTrue("Airborne rising pose should raise hip/knee tuck", airPose.leftKneeBend > 30f)
    assertTrue("Landing squash should dip pelvis below idle", landPose.pelvisBob < 0f)

    // GLB node hierarchy TRS translation + warning reporting for skins/animations
    val json =
      """{"asset":{"version":"2.0"},"skins":[{}],"animations":[{}],"buffers":[{"byteLength":36}],"bufferViews":[{"buffer":0,"byteOffset":0,"byteLength":36}],"accessors":[{"bufferView":0,"componentType":5126,"count":3,"type":"VEC3"}],"nodes":[{"mesh":0,"translation":[10.0,5.0,-2.0]}],"scenes":[{"nodes":[0]}],"scene":0,"meshes":[{"name":"TranslatedTri","primitives":[{"attributes":{"POSITION":0}}]}]}"""
    val rawJson = json.toByteArray(Charsets.UTF_8)
    val paddedJsonLen = (rawJson.size + 3) and 3.inv()
    val jsonChunk = java.util.Arrays.copyOf(rawJson, paddedJsonLen)
    for (i in rawJson.size until paddedJsonLen) jsonChunk[i] = ' '.code.toByte()
    val binBytes = java.nio.ByteBuffer.allocate(36).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
      putFloat(0f); putFloat(0f); putFloat(0f)
      putFloat(1f); putFloat(0f); putFloat(0f)
      putFloat(0f); putFloat(1f); putFloat(0f)
    }.array()
    val totalLen = 12 + 8 + jsonChunk.size + 8 + binBytes.size
    val glb =
      java.nio.ByteBuffer.allocate(totalLen).order(java.nio.ByteOrder.LITTLE_ENDIAN).apply {
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.GLB_MAGIC)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.GLB_VERSION)
        putInt(totalLen)
        putInt(jsonChunk.size)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.CHUNK_JSON)
        put(jsonChunk)
        putInt(binBytes.size)
        putInt(com.example.ui.walkthrough3d.GlbGltfLoader.CHUNK_BIN)
        put(binBytes)
      }.array()

    val parsed = com.example.ui.walkthrough3d.GlbGltfLoader.parseGlbBytes(glb).getOrThrow()
    val verts = parsed.primitives.first().vertices
    assertEquals(10f, verts[0], 0.01f)
    assertEquals(5f, verts[1], 0.01f)
    assertEquals(-2f, verts[2], 0.01f)
    assertTrue("GLB should report explicit skins/animations warnings", parsed.warnings.size >= 2)
  }

  @Test
  fun graphicsPresetSystem_has10DistinctMonotonicLevelsAndLabels() {
    val levels = GraphicsQualityLevel.entries
    assertEquals(10, levels.size)
    assertEquals((1..10).toList(), levels.map { it.tierIndex })
    assertEquals(10, levels.map { it.titleFa }.toSet().size)
    assertEquals(10, levels.map { it.titleEn }.toSet().size)

    val configs = GraphicsPresetCatalog.allConfigs()
    for (i in 1 until configs.size) {
      val prev = configs[i - 1]
      val curr = configs[i]
      assertTrue("renderResolutionScale monotonic ${curr.level}", curr.renderResolutionScale >= prev.renderResolutionScale)
      assertTrue("viewDistance strictly increases ${curr.level}", curr.viewDistance > prev.viewDistance)
      assertTrue("terrainGridSize strictly increases ${curr.level}", curr.terrainGridSize > prev.terrainGridSize)
      assertTrue("textureMaxSize monotonic ${curr.level}", curr.textureMaxSize >= prev.textureMaxSize)
      assertTrue("anisotropyLevel monotonic ${curr.level}", curr.anisotropyLevel >= prev.anisotropyLevel)
      assertTrue("lodDistanceMultiplier strictly increases ${curr.level}", curr.lodDistanceMultiplier > prev.lodDistanceMultiplier)
      assertTrue("memoryBudgetMb strictly increases ${curr.level}", curr.memoryBudgetMb > prev.memoryBudgetMb)
      assertTrue("weatherParticleCount strictly increases ${curr.level}", curr.weatherParticleCount > prev.weatherParticleCount)
    }

    assertEquals(
      GraphicsQualityLevel.VERY_LOW,
      GraphicsQualityLevel.fromStorageName("NON_EXISTENT", fallback = GraphicsQualityLevel.VERY_LOW),
    )
    assertEquals(GraphicsQualityLevel.MEDIUM, GraphicsQualityLevel.fromStorageName("MEDIUM"))
  }

  @Test
  fun graphicsBenchmarkClassifier_handlesPerformanceSafeguardsAndRerunPolicy() {
    assertTrue(GraphicsBenchmarkClassifier.shouldRunFirstLaunchBenchmark(benchmarkCompleted = false, savedSchemaVersion = 0))
    assertFalse(
      GraphicsBenchmarkClassifier.shouldRunFirstLaunchBenchmark(
        benchmarkCompleted = true,
        savedSchemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION,
      ),
    )
    assertTrue(
      GraphicsBenchmarkClassifier.shouldRunFirstLaunchBenchmark(
        benchmarkCompleted = true,
        savedSchemaVersion = GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION - 1,
      ),
    )

    val highEnd = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { 8.8f }, // ~113 FPS steady
      thermalStatus = 0,
      isLowRam = false,
      isGl3Supported = true,
      durationMs = 800L,
      glRenderer = "TestGPU",
      glVersion = "OpenGL ES 3.2",
      timestampMs = 1234L,
    )
    assertEquals(GraphicsQualityLevel.MAXIMUM, highEnd.recommendedLevel)

    val es2Capped = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { 8.8f },
      thermalStatus = 0,
      isLowRam = false,
      isGl3Supported = false,
      durationMs = 800L,
      glRenderer = "ES2GPU",
      glVersion = "OpenGL ES 2.0",
      timestampMs = 1234L,
    )
    assertTrue("ES2 should cap at <= VERY_HIGH", es2Capped.recommendedLevel.tierIndex <= 8)

    val jittery = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { if (it % 2 == 0) 8f else 36f },
      thermalStatus = 0,
      isLowRam = false,
      isGl3Supported = true,
      durationMs = 1200L,
      glRenderer = "JitterGPU",
      glVersion = "OpenGL ES 3.0",
      timestampMs = 1234L,
    )
    assertTrue("High variance must penalize tier", jittery.frameVarianceMs > 12f && jittery.recommendedLevel.tierIndex <= 5)

    val lowRam = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { 9f },
      thermalStatus = 0,
      isLowRam = true,
      isGl3Supported = true,
      durationMs = 800L,
      glRenderer = "LowRamGPU",
      glVersion = "OpenGL ES 3.1",
      timestampMs = 1234L,
    )
    assertTrue("Low RAM must cap at <= MEDIUM_LOW (tier 4)", lowRam.recommendedLevel.tierIndex <= 4)

    val thermalCritical = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { 10f },
      thermalStatus = 4, // CRITICAL
      isLowRam = false,
      isGl3Supported = true,
      durationMs = 800L,
      glRenderer = "HotGPU",
      glVersion = "OpenGL ES 3.2",
      timestampMs = 1234L,
    )
    assertTrue("Critical thermal status must cap at <= LOW_PLUS (tier 3)", thermalCritical.recommendedLevel.tierIndex <= 3)

    val lowEnd = GraphicsBenchmarkClassifier.classify(
      samplesMs = List(50) { 62f }, // ~16 FPS
      thermalStatus = 0,
      isLowRam = false,
      isGl3Supported = true,
      durationMs = 2400L,
      glRenderer = "SlowGPU",
      glVersion = "OpenGL ES 2.0",
      timestampMs = 1234L,
    )
    assertEquals(GraphicsQualityLevel.VERY_LOW, lowEnd.recommendedLevel)
  }

  @Test
  fun lodManager_scalesWith10TierPresetConfigAndCapsLowRam() {
    assertEquals(
      com.example.ui.walkthrough3d.Gl3dLodTier.LOW,
      com.example.ui.walkthrough3d.Gl3dLodAndMemoryManager.selectLod(
        distanceToCamera = 180f,
        config = GraphicsQualityLevel.VERY_LOW.config(),
        isLowRamDevice = false,
      ),
    )
    assertEquals(
      com.example.ui.walkthrough3d.Gl3dLodTier.HIGH,
      com.example.ui.walkthrough3d.Gl3dLodAndMemoryManager.selectLod(
        distanceToCamera = 260f,
        config = GraphicsQualityLevel.MAXIMUM.config(),
        isLowRamDevice = false,
      ),
    )
    assertTrue(
      com.example.ui.walkthrough3d.Gl3dLodAndMemoryManager.selectLod(
        distanceToCamera = 120f,
        config = GraphicsQualityLevel.MAXIMUM.config(),
        isLowRamDevice = true,
      ) != com.example.ui.walkthrough3d.Gl3dLodTier.HIGH,
    )
  }

  @Test
  fun graphicsEngineCatalog_definesOpenGlUnity2022To2026AndUnreal456() {
    val all = com.example.graphics.GraphicsEngineCatalog.allVariants
    assertEquals(9, all.size)
    assertEquals(com.example.graphics.GraphicsEngineType.OPENGL, com.example.graphics.GraphicsEngineCatalog.findVariant(null).engineType)
    assertTrue(com.example.graphics.GraphicsEngineCatalog.findVariant("opengl_es").isBuiltIn)

    val unity = com.example.graphics.GraphicsEngineCatalog.variantsFor(com.example.graphics.GraphicsEngineType.UNITY)
    assertEquals(listOf("2022", "2023", "2024", "2025", "2026"), unity.map { it.versionLabel })
    assertTrue(unity.none { it.isBuiltIn })

    val unreal = com.example.graphics.GraphicsEngineCatalog.variantsFor(com.example.graphics.GraphicsEngineType.UNREAL)
    assertEquals(listOf("ue4", "ue5", "ue6"), unreal.map { it.variantId })
    assertTrue(unreal.none { it.isBuiltIn })

    val fakeModule =
      com.example.dlc.DlcHubManager.DlcModuleDescriptor(
        moduleId = "graphic_engine",
        titleFa = "گرافیک انجین",
        titleEn = "Graphics",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "",
        playDeliveryNoteFa = "",
        fileCount = 3,
        totalBytes = 300L,
        files =
          listOf(
            com.example.dlc.DlcHubManager.DlcFileEntry("graphic_engine/unity/2023/engine_profile.json", 100L),
            com.example.dlc.DlcHubManager.DlcFileEntry("graphic_engine/unity/2024/engine_profile.json", 100L),
            com.example.dlc.DlcHubManager.DlcFileEntry("graphic_engine/unreal/ue5/engine_profile.json", 100L),
          ),
      )
    assertEquals(1, com.example.dlc.DlcHubManager.filesForEngineVariant(fakeModule, "unity_2023").size)
    assertEquals(1, com.example.dlc.DlcHubManager.filesForEngineVariant(fakeModule, "ue5").size)
  }

  @Test
  fun v96Features_glassDefaultStyleSourcesAndAiTokenCountdown() {
    assertEquals(
      com.example.data.CardFrameStyle.LIGHT_GLASS,
      com.example.data.UserPreferencesState().cardFrameStyle,
    )
    assertEquals(20, com.example.ui.screens.appSourceReferences.size)
    assertTrue(
      com.example.ui.screens.appSourceReferences.all { src ->
        src.url.startsWith("https://")
      },
    )
    val now = 1_000_000L
    val later = now + (2L * 3600L + 5L * 60L + 9L) * 1000L
    assertEquals("02:05:09", com.example.ai.AiTokenQuotaManager.formatCountdown(later, now))
  }

  @Test
  fun graphicsProfileApplier_appliesUnity2022And2026ProfilesDifferently() {
    val base = GraphicsQualityLevel.HIGH.config()
    val u2022 =
      com.example.graphics.GraphicsProfileApplier.parseFromJson(
        variantId = "unity_2022",
        engineProfileJson =
          """
          {
            "unityEditorTarget": "2022.1.24f1",
            "runtimeHints": {
              "renderScaleMultiplier": 0.92,
              "fogMultiplier": 0.90,
              "aoMultiplier": 0.85,
              "maxShadowResolution": 1024,
              "anisotropyCap": 4,
              "reflectionQualityFloor": 1,
              "targetFpsHint": 30
            }
          }
          """.trimIndent(),
        renderPipelineJson = """{"pipeline": "URP 14 • Forward"}""",
      )
    val u2026 =
      com.example.graphics.GraphicsProfileApplier.parseFromJson(
        variantId = "unity_2026",
        engineProfileJson =
          """
          {
            "unityEditorTarget": "6000.3.0f1",
            "runtimeHints": {
              "renderScaleMultiplier": 1.0,
              "fogMultiplier": 1.18,
              "aoMultiplier": 1.25,
              "maxShadowResolution": 4096,
              "anisotropyCap": 16,
              "reflectionQualityFloor": 3,
              "targetFpsHint": 60
            }
          }
          """.trimIndent(),
        renderPipelineJson = """{"pipeline": "URP Next-Gen • Dynamic"}""",
      )
    val applied2022 = com.example.graphics.GraphicsProfileApplier.applyToPresetConfig(base, u2022)
    val applied2026 = com.example.graphics.GraphicsProfileApplier.applyToPresetConfig(base, u2026)

    assertTrue(u2022.isLoadedFromDlc)
    assertTrue(u2026.isLoadedFromDlc)
    assertTrue(applied2026.renderResolutionScale > applied2022.renderResolutionScale)
    assertTrue(applied2026.fogEnd > applied2022.fogEnd)
    assertTrue(applied2026.aoStrength > applied2022.aoStrength)
    assertEquals(1024, applied2022.unityShadowResolution)
    assertTrue(applied2026.reflectionQuality >= 3)
  }

  @Test
  fun v99Features_fourExamLevelsAndHighContrastConfig() {
    val allMcq = com.example.model.ExamBankRepository.filterMcq(com.example.model.ExamFilterSelection())
    val allDesc = com.example.model.ExamBankRepository.filterDescriptive(com.example.model.ExamFilterSelection())
    assertEquals(500, allMcq.size)
    assertEquals(500, allDesc.size)

    com.example.model.ExamLevel.entries.forEach { lvl ->
      val mcqForLevel = com.example.model.ExamBankRepository.filterMcq(com.example.model.ExamFilterSelection(level = lvl))
      val descForLevel = com.example.model.ExamBankRepository.filterDescriptive(com.example.model.ExamFilterSelection(level = lvl))
      assertTrue("Expected non-empty MCQ for $lvl", mcqForLevel.isNotEmpty())
      assertTrue("Expected non-empty Descriptive for $lvl", descForLevel.isNotEmpty())
      assertTrue(mcqForLevel.all { it.level == lvl })
      assertTrue(descForLevel.all { it.level == lvl })
    }

    assertFalse(com.example.data.UserPreferencesState().highContrastMode)
    val hcDark = com.example.ui.theme.AppVisualConfig(isDarkTheme = true, highContrast = true)
    val hcLight = com.example.ui.theme.AppVisualConfig(isDarkTheme = false, highContrast = true)
    assertEquals(androidx.compose.ui.graphics.Color(0xFFFFFFFF), hcDark.resolvedCardContentColor(androidx.compose.ui.graphics.Color.Gray))
    assertEquals(androidx.compose.ui.graphics.Color(0xFF000000), hcLight.resolvedCardContentColor(androidx.compose.ui.graphics.Color.Gray))
    assertEquals(2f, hcDark.resolvedCardBorderWidth.value)
    assertTrue(com.example.model.ChangelogRepository.allReleases.any { it.versionNumber == 99 })
  }
}
