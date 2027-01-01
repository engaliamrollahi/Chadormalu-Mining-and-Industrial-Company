package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DescriptiveEvaluationResult
import com.example.model.ExamBankRepository
import com.example.model.ExamDiscipline
import com.example.model.ExamDivision
import com.example.model.ExamFilterSelection
import com.example.model.ExamLevel
import com.example.model.ExamPlantUnit
import com.example.model.ExamQuestionMode
import com.example.model.ExamSector
import com.example.model.ExamSubSystem
import com.example.model.ExamSystemGroup
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.LocalAppVisualConfig
import com.example.viewmodel.AppViewModel

@Composable
fun ExamScreen(
  onAskAi: (String) -> Unit,
  appViewModel: AppViewModel? = null,
  modifier: Modifier = Modifier,
) {
  var selectedModeName by rememberSaveable { mutableStateOf(ExamQuestionMode.MULTIPLE_CHOICE.name) }
  val activeMode =
    ExamQuestionMode.entries.firstOrNull { it.name == selectedModeName }
      ?: ExamQuestionMode.MULTIPLE_CHOICE

  // Persisted filter fields via rememberSaveable-friendly primitive/enum names
  var sectorName by rememberSaveable { mutableStateOf<String?>(null) }
  var divisionName by rememberSaveable { mutableStateOf<String?>(null) }
  var plantUnitName by rememberSaveable { mutableStateOf<String?>(null) }
  var systemGroupName by rememberSaveable { mutableStateOf<String?>(null) }
  var subSystemName by rememberSaveable { mutableStateOf<String?>(null) }
  var disciplineName by rememberSaveable { mutableStateOf<String?>(null) }
  var levelName by rememberSaveable { mutableStateOf<String?>(null) }
  var onlyShiftEngineer by rememberSaveable { mutableStateOf(false) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }

  val currentFilter =
    ExamFilterSelection(
      sector = sectorName?.let { n -> ExamSector.entries.firstOrNull { it.name == n } },
      division = divisionName?.let { n -> ExamDivision.entries.firstOrNull { it.name == n } },
      plantUnit = plantUnitName?.let { n -> ExamPlantUnit.entries.firstOrNull { it.name == n } },
      systemGroup = systemGroupName?.let { n -> ExamSystemGroup.entries.firstOrNull { it.name == n } },
      subSystem = subSystemName?.let { n -> ExamSubSystem.entries.firstOrNull { it.name == n } },
      discipline = disciplineName?.let { n -> ExamDiscipline.entries.firstOrNull { it.name == n } },
      level = levelName?.let { n -> ExamLevel.entries.firstOrNull { it.name == n } },
      onlyShiftEngineer = onlyShiftEngineer,
      searchQuery = searchQuery,
    )

  fun applyFilter(next: ExamFilterSelection) {
    sectorName = next.sector?.name
    divisionName = next.division?.name
    plantUnitName = next.plantUnit?.name
    systemGroupName = next.systemGroup?.name
    subSystemName = next.subSystem?.name
    disciplineName = next.discipline?.name
    levelName = next.level?.name
    onlyShiftEngineer = next.onlyShiftEngineer
    searchQuery = next.searchQuery
  }

  val baseMcqList = remember(currentFilter) { ExamBankRepository.filterMcq(currentFilter) }
  val baseDescList = remember(currentFilter) { ExamBankRepository.filterDescriptive(currentFilter) }
  val noLevelFilter = remember(currentFilter) { currentFilter.copy(level = null) }
  val mcqAllLevels = remember(noLevelFilter) { ExamBankRepository.filterMcq(noLevelFilter) }
  val descAllLevels = remember(noLevelFilter) { ExamBankRepository.filterDescriptive(noLevelFilter) }

  val mcqQuestions =
    remember(baseMcqList, shuffleSeed) {
      if (shuffleSeed == 0) baseMcqList else baseMcqList.shuffled(kotlin.random.Random(shuffleSeed))
    }
  val descQuestions =
    remember(baseDescList, shuffleSeed) {
      if (shuffleSeed == 0) baseDescList else baseDescList.shuffled(kotlin.random.Random(shuffleSeed))
    }

  val mcqSelections = remember { mutableStateMapOf<String, Int>() }
  val rewardedMcqIds = remember { mutableStateMapOf<String, Boolean>() }
  val descAnswers = remember { mutableStateMapOf<String, String>() }
  val descEvaluations = remember { mutableStateMapOf<String, DescriptiveEvaluationResult>() }
  val rewardedDescIds = remember { mutableStateMapOf<String, Boolean>() }
  var mcqMilestoneCelebrated by rememberSaveable { mutableStateOf(false) }

  val mcqAnsweredCount by remember(mcqQuestions) {
    derivedStateOf { mcqQuestions.count { mcqSelections.containsKey(it.id) } }
  }
  val mcqCorrectCount by remember(mcqQuestions) {
    derivedStateOf { mcqQuestions.count { q -> mcqSelections[q.id] == q.correctIndex } }
  }
  val mcqWrongCount = (mcqAnsweredCount - mcqCorrectCount).coerceAtLeast(0)
  val mcqPercent =
    if (mcqAnsweredCount == 0) 0 else ((mcqCorrectCount.toFloat() / mcqAnsweredCount.toFloat()) * 100f).toInt()

  val descEvaluatedCount by remember(descQuestions) {
    derivedStateOf { descQuestions.count { descEvaluations.containsKey(it.id) } }
  }
  val descAvgPercent by remember(descQuestions) {
    derivedStateOf {
      if (descEvaluatedCount == 0) 0
      else descQuestions.mapNotNull { descEvaluations[it.id]?.scorePercent }.average().toInt()
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("exam_screen"),
    contentPadding = PaddingValues(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SectionCrownHeader(
        title = "آزمون تخصصی و ارزشیابی چادرملو",
        subtitle = "۱۰۰۰ سوال (۵۰۰ تستی + ۵۰۰ تشریحی)، فیلتر ۵ سطحی تجهیز، ۴ رشته تخصصی و بانک مهندس شیفت",
        icon = Icons.Rounded.Quiz,
        accentColor = EmeraldEco,
      )
    }

    // Two explicit Exam Mode Cards: تستی و تشریحی
    item {
      Row(
        modifier = Modifier.fillMaxWidth().testTag("exam_mode_selector"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ExamModeOptionCard(
          mode = ExamQuestionMode.MULTIPLE_CHOICE,
          selected = activeMode == ExamQuestionMode.MULTIPLE_CHOICE,
          questionCount = mcqQuestions.size,
          icon = Icons.Rounded.Checklist,
          accentColor = IndustrialCyan,
          onClick = { selectedModeName = ExamQuestionMode.MULTIPLE_CHOICE.name },
          modifier = Modifier.weight(1f),
        )
        ExamModeOptionCard(
          mode = ExamQuestionMode.DESCRIPTIVE,
          selected = activeMode == ExamQuestionMode.DESCRIPTIVE,
          questionCount = descQuestions.size,
          icon = Icons.Rounded.EditNote,
          accentColor = ChadormaluAmber,
          onClick = { selectedModeName = ExamQuestionMode.DESCRIPTIVE.name },
          modifier = Modifier.weight(1f),
        )
      }
    }

    // 4-Level Difficulty Bar: مبتدی • متوسط • سخت • خیلی سخت (+ همه سطوح)
    item {
      val visual = LocalAppVisualConfig.current
      val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
      val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
      val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
      val borderCol = visual.resolvedCardBorder(visual.primaryAccent)
      val levelCounts =
        remember(activeMode, mcqAllLevels, descAllLevels) {
          val pool =
            if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) mcqAllLevels.map { it.level }
            else descAllLevels.map { it.level }
          ExamLevel.entries.associateWith { lvl -> pool.count { it == lvl } } to pool.size
        }

      Surface(
        shape = RoundedCornerShape(visual.cornerRadius),
        color = cardBg,
        border = BorderStroke(visual.resolvedCardBorderWidth, borderCol),
        modifier = Modifier.fillMaxWidth().testTag("exam_level_selector"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "سطح دشواری آزمون (مبتدی تا خیلی سخت):",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = titleInk,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            val allSelected = currentFilter.level == null
            val allAccent = visual.resolvedActionColor(IndustrialCyan)
            Surface(
              onClick = { applyFilter(currentFilter.copy(level = null)) },
              shape = RoundedCornerShape(12.dp),
              color = if (allSelected) allAccent else Color.Transparent,
              border = BorderStroke(if (allSelected || visual.highContrast) 1.5.dp else 1.dp, if (allSelected) allAccent else borderCol),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("exam_level_ALL"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  text = "همه سطوح",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (allSelected) (if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White) else titleInk,
                )
                Text(
                  text = "${levelCounts.second} سوال",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (allSelected) (if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White.copy(alpha = 0.9f)) else subInk,
                )
              }
            }

            ExamLevel.entries.forEach { lvl ->
              val selected = currentFilter.level == lvl
              val lvlColor = visual.resolvedActionColor(Color(lvl.badgeHex))
              val count = levelCounts.first[lvl] ?: 0
              Surface(
                onClick = { applyFilter(currentFilter.withLevel(lvl)) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) lvlColor else Color.Transparent,
                border = BorderStroke(if (selected || visual.highContrast) 1.5.dp else 1.dp, if (selected) lvlColor else borderCol),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("exam_level_${lvl.name}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = lvl.titleFa,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) (if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White) else titleInk,
                  )
                  Text(
                    text = "$count سوال",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) (if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White.copy(alpha = 0.9f)) else subInk,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Cascading hierarchical filter panel (present inside BOTH تستی and تشریحی)
    item {
      ExamCascadingFilterPanel(
        filter = currentFilter,
        onFilterChange = ::applyFilter,
        matchingCount =
          if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) mcqQuestions.size else descQuestions.size,
        modeLabel = if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) "تستی" else "تشریحی",
      )
    }

    // Score & Control Bar
    item {
      Elevated3DBevelCard(
        accentColor = if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) EmeraldEco else ChadormaluAmber,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("exam_score_summary_card"),
      ) {
        if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "وضعیت بخش تستی: $mcqAnsweredCount از ${mcqQuestions.size} سوال",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "صحیح: $mcqCorrectCount • نادرست: $mcqWrongCount • درصد فعلی: $mcqPercent٪",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldEco,
              )
            }
          }
          LinearProgressIndicator(
            progress = {
              if (mcqQuestions.isEmpty()) 0f
              else (mcqAnsweredCount.toFloat() / mcqQuestions.size.toFloat()).coerceIn(0f, 1f)
            },
            color = EmeraldEco,
            modifier = Modifier.fillMaxWidth().height(7.dp),
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { shuffleSeed += 1 },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_shuffle_btn"),
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("تصادفی‌سازی", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
              onClick = {
                mcqQuestions.forEach { mcqSelections.remove(it.id) }
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_reset_mcq_btn"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("پاک‌کردن پاسخ‌ها", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
          }
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "وضعیت بخش تشریحی: $descEvaluatedCount از ${descQuestions.size} سوال ارزیابی‌شده",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "میانگین انطباق کلیدواژه‌ای پاسخ‌های ثبت‌شده: $descAvgPercent٪",
                style = MaterialTheme.typography.labelSmall,
                color = ChadormaluAmber,
              )
            }
            OutlinedButton(
              onClick = { shuffleSeed += 1 },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("exam_desc_shuffle_btn"),
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("ترتیب جدید")
            }
          }
        }
      }
    }

    if (activeMode == ExamQuestionMode.MULTIPLE_CHOICE) {
      if (mcqQuestions.isEmpty()) {
        item {
          ExamEmptyStateCard(
            pathLabel = currentFilter.activePathLabel(),
            onResetFilters = { applyFilter(ExamFilterSelection()) },
          )
        }
      } else {
        itemsIndexed(mcqQuestions, key = { _, q -> q.id }) { index, question ->
          ExamMcqQuestionCard(
            indexNumber = index + 1,
            question = question,
            selectedOptionIndex = mcqSelections[question.id],
            onSelectOption = { optIdx ->
              val wasPreviouslyUnanswered = !mcqSelections.containsKey(question.id)
              mcqSelections[question.id] = optIdx
              if (rewardedMcqIds[question.id] != true) {
                rewardedMcqIds[question.id] = true
                val isCorrect = optIdx == question.correctIndex
                appViewModel?.recordExamAnswer(isCorrect)
                if (!mcqMilestoneCelebrated) {
                  val newAnswered = if (wasPreviouslyUnanswered) mcqAnsweredCount + 1 else mcqAnsweredCount
                  val newCorrect = if (wasPreviouslyUnanswered && isCorrect) mcqCorrectCount + 1 else mcqCorrectCount
                  if (newAnswered >= 5 && newCorrect * 100 >= newAnswered * 80) {
                    mcqMilestoneCelebrated = true
                    appViewModel?.triggerExamCelebration("آفرین! ثبت دقت بالای ۸۰٪ در آزمون تستی")
                  }
                }
              }
            },
            onAskAi = onAskAi,
          )
        }
      }
    } else {
      if (descQuestions.isEmpty()) {
        item {
          ExamEmptyStateCard(
            pathLabel = currentFilter.activePathLabel(),
            onResetFilters = { applyFilter(ExamFilterSelection()) },
          )
        }
      } else {
        itemsIndexed(descQuestions, key = { _, q -> q.id }) { index, question ->
          ExamDescriptiveQuestionCard(
            indexNumber = index + 1,
            question = question,
            userAnswer = descAnswers[question.id].orEmpty(),
            evaluation = descEvaluations[question.id],
            onAnswerChange = { updated -> descAnswers[question.id] = updated },
            onEvaluateAnswer = {
              val ans = descAnswers[question.id].orEmpty()
              val eval = ExamBankRepository.evaluateDescriptiveAnswer(ans, question)
              descEvaluations[question.id] = eval
              if (rewardedDescIds[question.id] != true) {
                rewardedDescIds[question.id] = true
                val passed = eval.scorePercent >= 50
                appViewModel?.recordExamAnswer(passed)
                if (eval.scorePercent >= 85) {
                  appViewModel?.triggerExamCelebration("پاسخ تشریحی تحسین‌برانگیز (${eval.scorePercent}٪ انطباق)")
                }
              }
            },
            onAskAi = onAskAi,
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.navigationBarsPadding())
    }
  }
}

@Composable
private fun ExamModeOptionCard(
  mode: ExamQuestionMode,
  selected: Boolean,
  questionCount: Int,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  accentColor: androidx.compose.ui.graphics.Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (selected) accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        width = if (selected) 1.8.dp else 1.dp,
        color = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
      ),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag(mode.testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = accentColor.copy(alpha = 0.2f),
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = mode.title, tint = accentColor, modifier = Modifier.size(19.dp))
          }
        }
        Surface(shape = RoundedCornerShape(50), color = accentColor.copy(alpha = 0.18f)) {
          Text(
            text = "$questionCount سوال",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = mode.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = mode.subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ExamEmptyStateCard(
  pathLabel: String,
  onResetFilters: () -> Unit,
) {
  Elevated3DBevelCard(
    accentColor = IronTerracotta,
    contentPadding = PaddingValues(18.dp),
    modifier = Modifier.fillMaxWidth().testTag("exam_empty_state_card"),
  ) {
    Text(
      text = "سوالی در مسیر «$pathLabel» یافت نشد",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
    )
    Text(
      text = "می‌توانید فیلترهای سطح پایین‌تر یا عبارت جستجو را پاک کنید تا سوالات بخش والد نمایش داده شوند.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Button(
      onClick = onResetFilters,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("exam_empty_reset_btn"),
    ) {
      Text("نمایش همه سوالات این بخش")
    }
  }
}
