package com.example.model

enum class ExamQuestionMode(val title: String, val subtitle: String, val testTag: String) {
  MULTIPLE_CHOICE(
    title = "بخش تستی (چهارگزینه‌ای)",
    subtitle = "ارزیابی سریع با امتیاز آنی و تشریح مهندسی گزینه‌ها",
    testTag = "exam_mode_mcq",
  ),
  DESCRIPTIVE(
    title = "بخش تشریحی و تحلیلی",
    subtitle = "سناریوی بهره‌برداری و عیب‌یابی با تصحیح کلیدواژه‌ای و AI",
    testTag = "exam_mode_descriptive",
  ),
}

enum class ExamDifficulty(val label: String) {
  OPERATOR("اپراتوری و مبانی"),
  ENGINEERING("مهندسی تخصصی"),
  TROUBLESHOOTING("حوادث و عیب‌یابی"),
}

enum class ExamSector(val title: String) {
  INDUSTRIAL("صنعتی"),
  MINING("معدنی"),
}

enum class ExamDivision(val title: String, val sector: ExamSector) {
  POWER_PLANT("نیروگاه", ExamSector.INDUSTRIAL),
  PELLET_DRI("گندله‌سازی و احیای مستقیم", ExamSector.INDUSTRIAL),
  STEEL_ARFA("فولادسازی و پست ۲۳۰kV ارفع", ExamSector.INDUSTRIAL),
  SAGHAND_MINE("معدن ساغند و خردایش", ExamSector.MINING),
  CONCENTRATE("کارخانه کنسانتره و تغلیظ", ExamSector.MINING),
}

enum class ExamPlantUnit(val title: String, val division: ExamDivision) {
  CCPP("سیکل ترکیبی سرو (CCPP)", ExamDivision.POWER_PLANT),
  SOLAR("خورشیدی (امید، پرتو، بهاباد، خضرآباد)", ExamDivision.POWER_PLANT),
  SOLAR_WASH("سولارواش و نگهداری پنل", ExamDivision.POWER_PLANT),
}

enum class ExamSystemGroup(val title: String, val plantUnit: ExamPlantUnit) {
  GAS_TURBINE("بخش گازی (V94.2 / TRB)", ExamPlantUnit.CCPP),
  HRSG_BFWP("بویلر HRSG و پمپ BFWP", ExamPlantUnit.CCPP),
  STEAM_TURBINE("توربین بخار، TSE، MAW/MAL و ACC", ExamPlantUnit.CCPP),
  CCPP_ELECTRICAL("برق، ترانس GSU و Key SLD", ExamPlantUnit.CCPP),
  SOLAR_PV_INV("پنل Half-Cell و اینورتر KACO", ExamPlantUnit.SOLAR),
  SOLAR_TRACKER("ترکر DEGER، برد EK-S1 و حسگرها", ExamPlantUnit.SOLAR),
  SOLAR_ACCB_POST("کمباینرباکس ACCB و پست ۲۵۰۰kVA", ExamPlantUnit.SOLAR),
}

enum class ExamSubSystem(val title: String, val systemGroup: ExamSystemGroup) {
  LUBE_OIL("لوب اویل (Lube Oil / MBV)", ExamSystemGroup.GAS_TURBINE),
  JACKING_TURNING("جکینگ اویل و ترنینگ‌گیر", ExamSystemGroup.GAS_TURBINE),
  HYDRAULIC_160("هیدرولیک ۱۶۰ بار (MBX)", ExamSystemGroup.GAS_TURBINE),
  FUEL_SYSTEM("سوخت گاز و گازوئیل (MBP/MBN)", ExamSystemGroup.GAS_TURBINE),
  AIR_COMBUSTION("هوای ورودی، Blow-Off و احتراق", ExamSystemGroup.GAS_TURBINE),
  TSI_IGNITION("حفاظت VM600، CCW و جرقه", ExamSystemGroup.GAS_TURBINE),
  HRSG_PURGE_DRUM("پرج، درام HP/LP و ۱۹ تریپ HRSG", ExamSystemGroup.HRSG_BFWP),
  BFWP_PUMPS("پمپ تغذیه بویلر BFWP", ExamSystemGroup.HRSG_BFWP),
  STEAM_SGC_TSE("استارت SGC 01-35، تنش TSE و FM458", ExamSystemGroup.STEAM_TURBINE),
  STEAM_BYPASS_MAW_MAL("بای‌پس، آب‌بند MAW، درین MAL و ACC", ExamSystemGroup.STEAM_TURBINE),
}

data class ExamQuestionScope(
  val sector: ExamSector,
  val division: ExamDivision,
  val plantUnit: ExamPlantUnit? = null,
  val systemGroup: ExamSystemGroup? = null,
  val subSystem: ExamSubSystem? = null,
) {
  fun matches(filter: ExamFilterSelection): Boolean {
    if (filter.sector != null && sector != filter.sector) return false
    if (filter.division != null && division != filter.division) return false
    if (filter.plantUnit != null && plantUnit != filter.plantUnit) return false
    if (filter.systemGroup != null && systemGroup != filter.systemGroup) return false
    if (filter.subSystem != null && subSystem != filter.subSystem) return false
    return true
  }

  fun breadcrumbText(): String =
    buildList {
      add(sector.title)
      add(division.title)
      plantUnit?.let { add(it.title) }
      systemGroup?.let { add(it.title) }
      subSystem?.let { add(it.title) }
    }.joinToString(" ← ")
}

data class ExamFilterSelection(
  val sector: ExamSector? = null,
  val division: ExamDivision? = null,
  val plantUnit: ExamPlantUnit? = null,
  val systemGroup: ExamSystemGroup? = null,
  val subSystem: ExamSubSystem? = null,
  val searchQuery: String = "",
) {
  val hasAnyFilter: Boolean
    get() =
      sector != null ||
        division != null ||
        plantUnit != null ||
        systemGroup != null ||
        subSystem != null ||
        searchQuery.isNotBlank()

  fun withSector(next: ExamSector?): ExamFilterSelection =
    if (next == sector) ExamFilterSelection(searchQuery = searchQuery)
    else ExamFilterSelection(sector = next, searchQuery = searchQuery)

  fun withDivision(next: ExamDivision?): ExamFilterSelection =
    if (next == division) copy(division = null, plantUnit = null, systemGroup = null, subSystem = null)
    else copy(sector = next?.sector ?: sector, division = next, plantUnit = null, systemGroup = null, subSystem = null)

  fun withPlantUnit(next: ExamPlantUnit?): ExamFilterSelection =
    if (next == plantUnit) copy(plantUnit = null, systemGroup = null, subSystem = null)
    else copy(
      sector = next?.division?.sector ?: sector,
      division = next?.division ?: division,
      plantUnit = next,
      systemGroup = null,
      subSystem = null,
    )

  fun withSystemGroup(next: ExamSystemGroup?): ExamFilterSelection =
    if (next == systemGroup) copy(systemGroup = null, subSystem = null)
    else copy(
      sector = next?.plantUnit?.division?.sector ?: sector,
      division = next?.plantUnit?.division ?: division,
      plantUnit = next?.plantUnit ?: plantUnit,
      systemGroup = next,
      subSystem = null,
    )

  fun withSubSystem(next: ExamSubSystem?): ExamFilterSelection =
    if (next == subSystem) copy(subSystem = null)
    else copy(
      sector = next?.systemGroup?.plantUnit?.division?.sector ?: sector,
      division = next?.systemGroup?.plantUnit?.division ?: division,
      plantUnit = next?.systemGroup?.plantUnit ?: plantUnit,
      systemGroup = next?.systemGroup ?: systemGroup,
      subSystem = next,
    )

  fun activePathLabel(): String {
    val parts =
      buildList {
        sector?.let { add(it.title) }
        division?.let { add(it.title) }
        plantUnit?.let { add(it.title) }
        systemGroup?.let { add(it.title) }
        subSystem?.let { add(it.title) }
      }
    return if (parts.isEmpty()) "تمام حوزه‌های صنعتی و معدنی" else parts.joinToString(" ← ")
  }
}

data class ExamMcqQuestion(
  val id: String,
  val scope: ExamQuestionScope,
  val difficulty: ExamDifficulty,
  val kksOrCode: String,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
)

data class ExamDescriptiveQuestion(
  val id: String,
  val scope: ExamQuestionScope,
  val difficulty: ExamDifficulty,
  val kksOrCode: String,
  val question: String,
  val rubricHint: String,
  val keyConcepts: List<String>,
  val sampleModelAnswer: String,
)

data class DescriptiveEvaluationResult(
  val matchedConcepts: List<String>,
  val missingConcepts: List<String>,
  val scorePercent: Int,
)

object ExamBankRepository {
  fun availableDivisions(sector: ExamSector?): List<ExamDivision> =
    if (sector == null) emptyList() else ExamDivision.entries.filter { it.sector == sector }

  fun availablePlantUnits(division: ExamDivision?): List<ExamPlantUnit> =
    if (division == null) emptyList() else ExamPlantUnit.entries.filter { it.division == division }

  fun availableSystemGroups(plantUnit: ExamPlantUnit?): List<ExamSystemGroup> =
    if (plantUnit == null) emptyList() else ExamSystemGroup.entries.filter { it.plantUnit == plantUnit }

  fun availableSubSystems(systemGroup: ExamSystemGroup?): List<ExamSubSystem> =
    if (systemGroup == null) emptyList() else ExamSubSystem.entries.filter { it.systemGroup == systemGroup }

  fun filterMcq(filter: ExamFilterSelection): List<ExamMcqQuestion> {
    val q = filter.searchQuery.trim()
    return examMcqBankQuestions.filter { item ->
      item.scope.matches(filter) &&
        (
          q.isEmpty() ||
            item.question.contains(q, ignoreCase = true) ||
            item.kksOrCode.contains(q, ignoreCase = true) ||
            item.explanation.contains(q, ignoreCase = true) ||
            item.scope.breadcrumbText().contains(q, ignoreCase = true)
          )
    }
  }

  fun filterDescriptive(filter: ExamFilterSelection): List<ExamDescriptiveQuestion> {
    val q = filter.searchQuery.trim()
    return examDescriptiveBankQuestions.filter { item ->
      item.scope.matches(filter) &&
        (
          q.isEmpty() ||
            item.question.contains(q, ignoreCase = true) ||
            item.kksOrCode.contains(q, ignoreCase = true) ||
            item.sampleModelAnswer.contains(q, ignoreCase = true) ||
            item.scope.breadcrumbText().contains(q, ignoreCase = true)
          )
    }
  }

  fun evaluateDescriptiveAnswer(
    answerText: String,
    question: ExamDescriptiveQuestion,
  ): DescriptiveEvaluationResult {
    val normalized =
      answerText
        .lowercase()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace("‌", " ")
        .trim()
    if (normalized.isEmpty()) {
      return DescriptiveEvaluationResult(
        matchedConcepts = emptyList(),
        missingConcepts = question.keyConcepts,
        scorePercent = 0,
      )
    }
    val matched = mutableListOf<String>()
    val missing = mutableListOf<String>()
    question.keyConcepts.forEach { concept ->
      val tokens =
        concept
          .lowercase()
          .replace('ي', 'ی')
          .replace('ك', 'ک')
          .split('/', '،', ' ')
          .map { it.trim() }
          .filter { it.length >= 2 }
      val hit = tokens.any { token -> normalized.contains(token) }
      if (hit) matched.add(concept) else missing.add(concept)
    }
    val score =
      if (question.keyConcepts.isEmpty()) 100
      else ((matched.size.toFloat() / question.keyConcepts.size.toFloat()) * 100f).toInt().coerceIn(0, 100)
    return DescriptiveEvaluationResult(
      matchedConcepts = matched,
      missingConcepts = missing,
      scorePercent = score,
    )
  }
}
