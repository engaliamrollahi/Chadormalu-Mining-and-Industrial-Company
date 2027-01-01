package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.model.ExamDescriptiveQuestion
import com.example.model.ExamDiscipline
import com.example.model.ExamDivision
import com.example.model.ExamFilterSelection
import com.example.model.ExamMcqQuestion
import com.example.model.ExamPlantUnit
import com.example.model.ExamSector
import com.example.model.ExamSubSystem
import com.example.model.ExamSystemGroup
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan

@Composable
internal fun ExamCascadingFilterPanel(
  filter: ExamFilterSelection,
  onFilterChange: (ExamFilterSelection) -> Unit,
  matchingCount: Int,
  modeLabel: String,
) {
  var expanded by rememberSaveable { mutableStateOf(true) }

  val divisions = ExamBankRepository.availableDivisions(filter.sector)
  val plantUnits = ExamBankRepository.availablePlantUnits(filter.division)
  val systemGroups = ExamBankRepository.availableSystemGroups(filter.plantUnit)
  val subSystems = ExamBankRepository.availableSubSystems(filter.systemGroup)

  Elevated3DBevelCard(
    accentColor = IndustrialCyan,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth().testTag("exam_filter_panel"),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { expanded = !expanded },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(Icons.Rounded.FilterAlt, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "فیلترهای تخصصی $modeLabel",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = filter.activePathLabel(),
            style = MaterialTheme.typography.labelSmall,
            color = IndustrialCyan,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(shape = RoundedCornerShape(50), color = EmeraldEco.copy(alpha = 0.16f)) {
          Text(
            text = "$matchingCount سوال",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = EmeraldEco,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "بستن فیلتر" else "باز کردن فیلتر",
        )
      }
    }

    AnimatedVisibility(visible = expanded) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

        OutlinedTextField(
          value = filter.searchQuery,
          onValueChange = { onFilterChange(filter.copy(searchQuery = it)) },
          placeholder = { Text("جستجو در سوالات یا کد KKS (مثلاً لوب اویل، MBV22، DEGER، HRSG)") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (filter.searchQuery.isNotBlank()) {
              IconButton(onClick = { onFilterChange(filter.copy(searchQuery = "")) }) {
                Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن جستجو")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("exam_search_input"),
        )

        // Quick 1-tap presets for multi-level technical filtering
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "دسترسی سریع مسیرهای پرکاربرد:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = !filter.hasAnyFilter,
              onClick = { onFilterChange(ExamFilterSelection()) },
              label = { Text("همه سوالات") },
              modifier = Modifier.testTag("exam_preset_all"),
            )
            FilterChip(
              selected = filter.onlyShiftEngineer,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(onlyShiftEngineer = !filter.onlyShiftEngineer),
                )
              },
              label = { Text("بانک مهندس شیفت (۳۶)") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ChadormaluAmber.copy(alpha = 0.22f),
                  selectedLabelColor = ChadormaluAmber,
                ),
              modifier = Modifier.testTag("exam_preset_shift_engineer"),
            )
            FilterChip(
              selected = filter.subSystem == ExamSubSystem.LUBE_OIL,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.GAS_TURBINE,
                    subSystem = ExamSubSystem.LUBE_OIL,
                  ),
                )
              },
              label = { Text("صنعتی ← نیروگاه ← سیکل ترکیبی ← گازی ← لوب اویل") },
              modifier = Modifier.testTag("exam_preset_lube_oil"),
            )
            FilterChip(
              selected = filter.systemGroup == ExamSystemGroup.HRSG_BFWP && filter.subSystem == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.HRSG_BFWP,
                  ),
                )
              },
              label = { Text("سیکل ترکیبی ← بویلر HRSG و BFWP") },
              modifier = Modifier.testTag("exam_preset_hrsg"),
            )
            FilterChip(
              selected = filter.systemGroup == ExamSystemGroup.STEAM_TURBINE && filter.subSystem == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.STEAM_TURBINE,
                  ),
                )
              },
              label = { Text("سیکل ترکیبی ← توربین بخار") },
              modifier = Modifier.testTag("exam_preset_steam"),
            )
            FilterChip(
              selected = filter.systemGroup == ExamSystemGroup.CCPP_ELECTRICAL && filter.subSystem == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.CCPP_ELECTRICAL,
                    discipline = ExamDiscipline.ELECTRICAL,
                  ),
                )
              },
              label = { Text("الکتریک و نقشه SLD") },
              modifier = Modifier.testTag("exam_preset_electrical"),
            )
            FilterChip(
              selected = filter.systemGroup == ExamSystemGroup.INSTRUMENTATION_CONTROL && filter.subSystem == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.INSTRUMENTATION_CONTROL,
                    discipline = ExamDiscipline.INSTRUMENTATION,
                  ),
                )
              },
              label = { Text("ابزار دقیق و MAPCS") },
              modifier = Modifier.testTag("exam_preset_ic"),
            )
            FilterChip(
              selected = filter.systemGroup == ExamSystemGroup.CCPP_COMMON_UTILITIES && filter.subSystem == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.CCPP,
                    systemGroup = ExamSystemGroup.CCPP_COMMON_UTILITIES,
                  ),
                )
              },
              label = { Text("مشترکات و BOP") },
              modifier = Modifier.testTag("exam_preset_common"),
            )
            FilterChip(
              selected = filter.plantUnit == ExamPlantUnit.SOLAR && filter.systemGroup == null,
              onClick = {
                onFilterChange(
                  ExamFilterSelection(
                    sector = ExamSector.INDUSTRIAL,
                    division = ExamDivision.POWER_PLANT,
                    plantUnit = ExamPlantUnit.SOLAR,
                  ),
                )
              },
              label = { Text("نیروگاه خورشیدی و ترکر") },
              modifier = Modifier.testTag("exam_preset_solar"),
            )
            FilterChip(
              selected = filter.sector == ExamSector.MINING && filter.division == null,
              onClick = {
                onFilterChange(ExamFilterSelection(sector = ExamSector.MINING))
              },
              label = { Text("حوزه معدنی و تغلیظ") },
              modifier = Modifier.testTag("exam_preset_mining"),
            )
          }
        }

        // Discipline + Shift Engineer filter row
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "رشته تخصصی و سطح مهندس شیفت:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = filter.discipline == null,
              onClick = { onFilterChange(filter.copy(discipline = null)) },
              label = { Text("همه رشته‌ها") },
              modifier = Modifier.testTag("exam_filter_discipline_all"),
            )
            ExamDiscipline.entries.forEach { disc ->
              FilterChip(
                selected = filter.discipline == disc,
                onClick = { onFilterChange(filter.withDiscipline(disc)) },
                label = { Text(disc.title) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldEco.copy(alpha = 0.22f),
                    selectedLabelColor = EmeraldEco,
                  ),
                modifier = Modifier.testTag("exam_filter_discipline_${disc.name.lowercase()}"),
              )
            }
            FilterChip(
              selected = filter.onlyShiftEngineer,
              onClick = { onFilterChange(filter.copy(onlyShiftEngineer = !filter.onlyShiftEngineer)) },
              label = { Text("فقط سوالات مهندس شیفت (۳۶)") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ChadormaluAmber.copy(alpha = 0.22f),
                  selectedLabelColor = ChadormaluAmber,
                ),
              modifier = Modifier.testTag("exam_filter_shift_engineer"),
            )
          }
        }

        // Level 1: Sector
        FilterChipRowLevel(
          levelTitle = "سطح ۱ — حوزه اصلی:",
          items = ExamSector.entries,
          selectedItem = filter.sector,
          itemLabel = { it.title },
          itemTag = { "exam_filter_sector_${it.name.lowercase()}" },
          onSelect = { onFilterChange(filter.withSector(it)) },
        )

        // Level 2: Division
        if (divisions.isNotEmpty()) {
          FilterChipRowLevel(
            levelTitle = "سطح ۲ — بخش / مجتمع:",
            items = divisions,
            selectedItem = filter.division,
            itemLabel = { it.title },
            itemTag = { "exam_filter_division_${it.name.lowercase()}" },
            onSelect = { onFilterChange(filter.withDivision(it)) },
          )
        }

        // Level 3: Plant Unit (under Power Plant)
        if (plantUnits.isNotEmpty()) {
          FilterChipRowLevel(
            levelTitle = "سطح ۳ — نوع نیروگاه:",
            items = plantUnits,
            selectedItem = filter.plantUnit,
            itemLabel = { it.title },
            itemTag = { "exam_filter_plant_${it.name.lowercase()}" },
            onSelect = { onFilterChange(filter.withPlantUnit(it)) },
          )
        }

        // Level 4: System Group
        if (systemGroups.isNotEmpty()) {
          FilterChipRowLevel(
            levelTitle = "سطح ۴ — بخش تخصصی:",
            items = systemGroups,
            selectedItem = filter.systemGroup,
            itemLabel = { it.title },
            itemTag = { "exam_filter_system_${it.name.lowercase()}" },
            onSelect = { onFilterChange(filter.withSystemGroup(it)) },
          )
        }

        // Level 5: Sub-System (e.g. Lube Oil, Jacking, Hydraulic, Fuel...)
        if (subSystems.isNotEmpty()) {
          FilterChipRowLevel(
            levelTitle = "سطح ۵ — زیرسامانه دقیق:",
            items = subSystems,
            selectedItem = filter.subSystem,
            itemLabel = { it.title },
            itemTag = { "exam_filter_subsystem_${it.name.lowercase()}" },
            onSelect = { onFilterChange(filter.withSubSystem(it)) },
          )
        }

        if (filter.hasAnyFilter) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
              onClick = { onFilterChange(ExamFilterSelection()) },
              modifier = Modifier.testTag("exam_clear_filters_btn"),
            ) {
              Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("پاک کردن همه فیلترها")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun <T> FilterChipRowLevel(
  levelTitle: String,
  items: List<T>,
  selectedItem: T?,
  itemLabel: (T) -> String,
  itemTag: (T) -> String,
  onSelect: (T) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = levelTitle,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontWeight = FontWeight.Bold,
    )
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items.forEach { item ->
        val selected = item == selectedItem
        FilterChip(
          selected = selected,
          onClick = { onSelect(item) },
          label = { Text(itemLabel(item)) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = IndustrialCyan.copy(alpha = 0.22f),
              selectedLabelColor = IndustrialCyan,
            ),
          modifier = Modifier.testTag(itemTag(item)),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExamMcqQuestionCard(
  indexNumber: Int,
  question: ExamMcqQuestion,
  selectedOptionIndex: Int?,
  onSelectOption: (Int) -> Unit,
  onAskAi: (String) -> Unit,
) {
  val answered = selectedOptionIndex != null
  val isCorrect = selectedOptionIndex == question.correctIndex
  val accentColor =
    when {
      !answered -> IndustrialCyan
      isCorrect -> EmeraldEco
      else -> IronTerracotta
    }

  Elevated3DBevelCard(
    accentColor = accentColor,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth().testTag("exam_mcq_card_${question.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      FlowRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = accentColor.copy(alpha = 0.16f)) {
          Text(
            text = "سوال $indexNumber",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        val levelColor = Color(question.level.badgeHex)
        Surface(shape = RoundedCornerShape(8.dp), color = levelColor.copy(alpha = 0.18f)) {
          Text(
            text = "سطح: ${question.level.titleFa}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = levelColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = EmeraldEco.copy(alpha = 0.14f)) {
          Text(
            text = question.discipline.title,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldEco,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        if (question.isShiftEngineer) {
          Surface(shape = RoundedCornerShape(8.dp), color = IronTerracotta.copy(alpha = 0.16f)) {
            Text(
              text = "مهندس شیفت",
              style = MaterialTheme.typography.labelSmall,
              color = IronTerracotta,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Spacer(Modifier.width(6.dp))
      Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
          text = question.kksOrCode,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }

    Text(
      text = question.scope.breadcrumbText(),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Text(
      text = question.question,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Bold,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      question.options.forEachIndexed { idx, optText ->
        val isThisSelected = selectedOptionIndex == idx
        val isThisCorrect = idx == question.correctIndex

        val containerColor =
          when {
            !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            isThisCorrect -> EmeraldEco.copy(alpha = 0.16f)
            isThisSelected && !isThisCorrect -> IronTerracotta.copy(alpha = 0.16f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
          }

        val borderColor =
          when {
            !answered -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            isThisCorrect -> EmeraldEco
            isThisSelected && !isThisCorrect -> IronTerracotta
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
          }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = containerColor,
          border = BorderStroke(if (isThisSelected || (answered && isThisCorrect)) 1.5.dp else 1.dp, borderColor),
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable(enabled = !answered) { onSelectOption(idx) }
              .testTag("exam_mcq_${question.id}_opt_$idx"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val badgeLabel = listOf("الف", "ب", "ج", "د").getOrElse(idx) { "${idx + 1}" }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (answered && isThisCorrect) EmeraldEco else if (isThisSelected) IronTerracotta else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            ) {
              Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if ((answered && isThisCorrect) || isThisSelected) Color.White else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
            Text(
              text = optText,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.weight(1f),
            )
            if (answered && isThisCorrect) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = "گزینه صحیح", tint = EmeraldEco, modifier = Modifier.size(20.dp))
            } else if (answered && isThisSelected) {
              Icon(Icons.Rounded.Cancel, contentDescription = "گزینه اشتباه", tint = IronTerracotta, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = answered) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = (if (isCorrect) EmeraldEco else IndustrialCyan).copy(alpha = 0.11f),
          border = BorderStroke(1.dp, (if (isCorrect) EmeraldEco else IndustrialCyan).copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = if (isCorrect) "پاسخ صحیح است — تحلیل فنی:" else "تحلیل پاسخ صحیح:",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = if (isCorrect) EmeraldEco else IronTerracotta,
            )
            Text(text = question.explanation, style = MaterialTheme.typography.bodySmall)
          }
        }

        OutlinedButton(
          onClick = {
            onAskAi(
              "درباره این سوال آزمون تخصصی چادرملو (${question.kksOrCode}) توضیح کامل‌تر و مثال عملی بده:\n${question.question}\nپاسخ صحیح: ${question.options[question.correctIndex]}",
            )
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("exam_mcq_ask_ai_${question.id}"),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(Modifier.width(6.dp))
          Text("توضیح بیشتر با دستیار هوشمند AI")
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExamDescriptiveQuestionCard(
  indexNumber: Int,
  question: ExamDescriptiveQuestion,
  userAnswer: String,
  evaluation: DescriptiveEvaluationResult?,
  onAnswerChange: (String) -> Unit,
  onEvaluateAnswer: () -> Unit,
  onAskAi: (String) -> Unit,
) {
  var showHint by rememberSaveable(question.id) { mutableStateOf(false) }
  var showModelAnswer by rememberSaveable(question.id) { mutableStateOf(false) }

  Elevated3DBevelCard(
    accentColor = ChadormaluAmber,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.fillMaxWidth().testTag("exam_desc_card_${question.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      FlowRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = ChadormaluAmber.copy(alpha = 0.16f)) {
          Text(
            text = "تشریحی $indexNumber",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ChadormaluAmber,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        val levelColor = Color(question.level.badgeHex)
        Surface(shape = RoundedCornerShape(8.dp), color = levelColor.copy(alpha = 0.18f)) {
          Text(
            text = "سطح: ${question.level.titleFa}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = levelColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = EmeraldEco.copy(alpha = 0.14f)) {
          Text(
            text = question.discipline.title,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldEco,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        if (question.isShiftEngineer) {
          Surface(shape = RoundedCornerShape(8.dp), color = IronTerracotta.copy(alpha = 0.16f)) {
            Text(
              text = "مهندس شیفت",
              style = MaterialTheme.typography.labelSmall,
              color = IronTerracotta,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Spacer(Modifier.width(6.dp))
      Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
          text = question.kksOrCode,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }

    Text(
      text = question.scope.breadcrumbText(),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Text(
      text = question.question,
      style = MaterialTheme.typography.bodyLarge,
      fontWeight = FontWeight.Bold,
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = { showHint = !showHint },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_desc_hint_${question.id}"),
      ) {
        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(if (showHint) "بستن راهنما" else "راهنمای نکات", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = { showModelAnswer = !showModelAnswer },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_desc_model_${question.id}"),
      ) {
        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(if (showModelAnswer) "مخفی‌کردن پاسخ" else "پاسخ مرجع", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }

    AnimatedVisibility(visible = showHint) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ChadormaluAmber.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "نکات کلیدی مورد انتظار: ${question.rubricHint}",
          style = MaterialTheme.typography.bodySmall,
          modifier = Modifier.padding(10.dp),
        )
      }
    }

    OutlinedTextField(
      value = userAnswer,
      onValueChange = onAnswerChange,
      label = { Text("پاسخ تشریحی خود را بنویسید") },
      placeholder = { Text("گام‌های فنی، فشارها، کد KKS و منطق حفاظتی را اینجا بنویسید...") },
      minLines = 3,
      maxLines = 6,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().testTag("exam_desc_input_${question.id}"),
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = onEvaluateAnswer,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_desc_grade_${question.id}"),
      ) {
        Icon(Icons.Rounded.TaskAlt, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("ثبت و تصحیح هوشمند")
      }
      OutlinedButton(
        onClick = {
          val written = userAnswer.trim().ifEmpty { "(کاربر هنوز متنی ننوشته است؛ لطفاً راهنمایی و پاسخ تشریحی جامع ارائه کن)" }
          onAskAi(
            "به عنوان ممتحن فنی ارشد نیروگاه و صنعت چادرملو، پاسخ تشریحی من به این سوال (${question.kksOrCode}) را ارزیابی کن و نمره از ۲۰ بده:\nسوال: ${question.question}\nپاسخ من: $written\nمعیار مرجع: ${question.sampleModelAnswer}",
          )
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("exam_desc_ai_grade_${question.id}"),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("تصحیح با AI")
      }
    }

    if (evaluation != null) {
      val evalColor =
        when {
          evaluation.scorePercent >= 75 -> EmeraldEco
          evaluation.scorePercent >= 40 -> ChadormaluAmber
          else -> IronTerracotta
        }
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = evalColor.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, evalColor.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "انطباق با کلیدواژه‌های تخصصی:",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = evalColor,
            )
            Text(
              text = "${evaluation.scorePercent}٪",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = evalColor,
            )
          }
          LinearProgressIndicator(
            progress = { (evaluation.scorePercent / 100f).coerceIn(0f, 1f) },
            color = evalColor,
            modifier = Modifier.fillMaxWidth().height(7.dp),
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            evaluation.matchedConcepts.forEach { hit ->
              Surface(shape = RoundedCornerShape(50), color = EmeraldEco.copy(alpha = 0.18f)) {
                Text(
                  text = "✓ $hit",
                  style = MaterialTheme.typography.labelSmall,
                  color = EmeraldEco,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            evaluation.missingConcepts.forEach { miss ->
              Surface(shape = RoundedCornerShape(50), color = IronTerracotta.copy(alpha = 0.15f)) {
                Text(
                  text = "• جاافتاده: $miss",
                  style = MaterialTheme.typography.labelSmall,
                  color = IronTerracotta,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = showModelAnswer) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldEco.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "پاسخ تشریحی مرجع چادرملو:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EmeraldEco,
          )
          Text(text = question.sampleModelAnswer, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }
}
