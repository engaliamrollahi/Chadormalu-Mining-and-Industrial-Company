package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.example.model.CombinerBoxEntry
import com.example.model.SolarFaultSop
import com.example.model.SolarOAndMRepository
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold

private enum class SolarFieldGuideTab(val title: String) {
  FAULT_SOPS("عیب‌یابی ۱۲ خطا"),
  ACCB_MAP("نقشه ۵۰ ACCB"),
  SOLAR_WASH("سولارواش و PM/HSE"),
}

@Composable
fun SolarFieldGuideCard(modifier: Modifier = Modifier) {
  var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, SolarSunGold.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("solar_field_guide_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.BuildCircle,
          contentDescription = null,
          tint = SolarSunGold,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "دفترچه میدانی نگهداری، کمباینرباکس و سولارواش",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "مرجع عملیاتی نیروگاه خورشیدی امید چادرملو (۱۰ مگاوات)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SolarFieldGuideTab.entries.forEachIndexed { index, tab ->
          FilterChip(
            selected = selectedTabIndex == index,
            onClick = { selectedTabIndex = index },
            label = { Text(tab.title, style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
            modifier = Modifier.testTag("solar_guide_tab_$index"),
          )
        }
      }

      AnimatedContent(
        targetState = SolarFieldGuideTab.entries[selectedTabIndex],
        transitionSpec = {
          (fadeIn() + slideInVertically { it / 16 }) togetherWith fadeOut()
        },
        label = "solar_guide_tab_content",
      ) { currentTab ->
        when (currentTab) {
          SolarFieldGuideTab.FAULT_SOPS -> TroubleshootingSopSection()
          SolarFieldGuideTab.ACCB_MAP -> CombinerBoxLookupSection()
          SolarFieldGuideTab.SOLAR_WASH -> SolarWashAndPmSection()
        }
      }
    }
  }
}

@Composable
fun SolarCombinerBoxSection(modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.3f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("solar_accb_section_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.ElectricalServices,
          contentDescription = null,
          tint = IndustrialCyan,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "نقشه ۵۰ کمباینرباکس (ACCB) و پست‌ها",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "جستجو بر اساس بلوک، مسیر (روت) و شماره لاین",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      CombinerBoxLookupSection()
    }
  }
}

@Composable
fun SolarTroubleshootingSection(modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("solar_sop_section_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.BuildCircle,
          contentDescription = null,
          tint = ChadormaluAmber,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "رویه‌های عیب‌یابی میدانی و مانور پست (۱۲ خطا)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "برای مشاهده گام‌های اجرایی و هشدار ایمنی هر مورد لمس کنید",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      TroubleshootingSopSection()
    }
  }
}

@Composable
fun SolarWashSection(modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, SolarSunGold.copy(alpha = 0.35f)),
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth().testTag("solar_wash_section_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SolarWashAndPmSection()
    }
  }
}

@Composable
private fun TroubleshootingSopSection() {
  var expandedSopId by rememberSaveable { mutableStateOf<String?>(null) }
  var query by rememberSaveable { mutableStateOf("") }

  val filtered =
    remember(query) {
      val clean = query.trim()
      if (clean.isEmpty()) {
        SolarOAndMRepository.troubleshootingSops
      } else {
        SolarOAndMRepository.troubleshootingSops.filter { sop ->
          sop.title.contains(clean, ignoreCase = true) ||
            sop.triggerOrCause.contains(clean, ignoreCase = true) ||
            sop.badge.contains(clean, ignoreCase = true) ||
            sop.steps.any { it.contains(clean, ignoreCase = true) }
        }
      }
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    OutlinedTextField(
      value = query,
      onValueChange = { query = it },
      placeholder = { Text("جستجوی خطا (مثلاً ۵۵ درجه، آرک، ترانس، IPC، لقمه)...") },
      leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(onClick = { query = "" }) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = "پاک کردن")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    filtered.forEach { sop ->
      SolarSopAccordionItem(
        sop = sop,
        expanded = expandedSopId == sop.id,
        onToggle = { expandedSopId = if (expandedSopId == sop.id) null else sop.id },
      )
    }
  }
}

@Composable
private fun SolarSopAccordionItem(
  sop: SolarFaultSop,
  expanded: Boolean,
  onToggle: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border =
      BorderStroke(
        1.dp,
        if (expanded) ChadormaluAmber.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      ),
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onToggle),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ChadormaluAmber.copy(alpha = 0.2f),
          ) {
            Text(
              text = sop.code,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = ChadormaluAmber,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
          Column {
            Text(
              text = sop.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = sop.badge,
              style = MaterialTheme.typography.labelSmall,
              color = IndustrialCyan,
            )
          }
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = if (expanded) "بستن" else "باز کردن",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          Text(
            text = "علت/شرط وقوع: ${sop.triggerOrCause}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          sop.steps.forEachIndexed { idx, step ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                modifier = Modifier.size(22.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
              Text(
                text = step,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ChadormaluAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = ChadormaluAmber,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = sop.safetyNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CombinerBoxLookupSection() {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedBlock by rememberSaveable { mutableStateOf("همه") }
  val blockFilters = listOf("همه", "بلوک ۱", "بلوک ۲", "بلوک ۳", "بلوک ۴", "بلوک ۵")

  val filteredBoxes =
    remember(searchQuery, selectedBlock) {
      val q = searchQuery.trim()
      SolarOAndMRepository.combinerBoxes.filter { box ->
        val matchesBlock = selectedBlock == "همه" || box.block == selectedBlock
        val matchesQuery =
          q.isEmpty() ||
            box.tag.contains(q, ignoreCase = true) ||
            box.lineRange.contains(q, ignoreCase = true) ||
            box.route.contains(q, ignoreCase = true) ||
            box.index.toString() == q
        matchesBlock && matchesQuery
      }
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "هر ۱۰ کمباینرباکس به ۱ پست کمپکت ۲۵۰۰kVA متصل است (۴ اینورتر ← ۱ ACCB با ۵ کلید + فیوز ۱۰A ترکر). توجه: باکس‌های ۳۴ (ACCB 137) و ۵۰ (ACCB 202) فاقد کلید Spare هستند.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("جستجوی شماره ACCB، شماره لاین یا روت (مثلاً 137 یا روت ۲)...") },
      leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = "پاک کردن")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      blockFilters.forEach { block ->
        FilterChip(
          selected = selectedBlock == block,
          onClick = { selectedBlock = block },
          label = { Text(block, style = MaterialTheme.typography.labelSmall) },
        )
      }
    }

    Text(
      text = "نمایش ${filteredBoxes.size} از ۵۰ کمباینرباکس",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.primary,
      fontWeight = FontWeight.SemiBold,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      filteredBoxes.take(25).forEach { box ->
        CombinerBoxRow(box = box)
      }
      if (filteredBoxes.size > 25) {
        Text(
          text = "برای مشاهده موارد بیشتر از فیلتر بلوک یا جستجو استفاده کنید (${filteredBoxes.size - 25} مورد دیگر).",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun CombinerBoxRow(box: CombinerBoxEntry) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.ElectricalServices,
          contentDescription = null,
          tint = IndustrialCyan,
          modifier = Modifier.size(18.dp),
        )
        Column {
          Text(
            text = "${box.index}. ${box.tag}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${box.lineRange} • ${box.block} • ${box.route}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(50),
        color =
          if (box.hasSpareSwitch) EmeraldEco.copy(alpha = 0.18f)
          else Color(0xFFEF5350).copy(alpha = 0.18f),
      ) {
        Text(
          text = if (box.hasSpareSwitch) "دارای Spare" else "بدون Spare",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = if (box.hasSpareSwitch) EmeraldEco else Color(0xFFEF5350),
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
private fun SolarWashAndPmSection() {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // 6 Hydraulic Jacks
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Rounded.CleaningServices,
        contentDescription = null,
        tint = IndustrialCyan,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "معرفی ۶ جک هیدرولیک سولارواش (C.P.G Pars • تراکتور تبریز ۴۷۵)",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    SolarOAndMRepository.solarWashJacks.forEach { jack ->
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = jack.title,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = jack.range,
              style = MaterialTheme.typography.labelSmall,
              color = ChadormaluAmber,
              fontWeight = FontWeight.SemiBold,
            )
          }
          Text(
            text = jack.function,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Remote Control keys
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
          text = "نقشه کلیدهای ریموت کنترل سولارواش",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        SolarOAndMRepository.remoteControlKeys.forEach { line ->
          Text(
            text = "• $line",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    // Periodic Maintenance Checklists
    Text(
      text = "چک‌لیست نگهداری دوره‌ای تراکتور و سولارواش",
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )

    SolarOAndMRepository.pmChecklists.forEach { group ->
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = group.period,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ChadormaluAmber,
          )
          Text(
            text = "تراکتور ۴۷۵:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          group.tractorTasks.forEach { task ->
            Text(
              text = "• $task",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "دستگاه سولارواش:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          group.washerTasks.forEach { task ->
            Text(
              text = "• $task",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // HSE Mandatory Rules
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = EmeraldEco.copy(alpha = 0.12f),
      border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.4f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.HealthAndSafety,
            contentDescription = null,
            tint = EmeraldEco,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "الزامات ایمنی و HSE نیروگاه خورشیدی و سولارواش",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = EmeraldEco,
          )
        }
        SolarOAndMRepository.hseRules.forEach { rule ->
          Text(
            text = "• $rule",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
