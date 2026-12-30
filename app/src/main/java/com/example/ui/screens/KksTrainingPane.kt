package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ChadormaluUnitKksRule
import com.example.model.KksCategory
import com.example.model.KksTableRow
import com.example.model.KksTrainingRepository
import com.example.model.KksTrainingSection
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KksTrainingPane(
  onAskAi: (prompt: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var query by rememberSaveable { mutableStateOf("") }
  var selectedCatName by rememberSaveable { mutableStateOf(KksCategory.ALL.name) }
  var selectedUnitPrefix by rememberSaveable { mutableStateOf("11") }

  val selectedCategory =
    KksCategory.entries.firstOrNull { it.name == selectedCatName } ?: KksCategory.ALL

  val units = remember { KksTrainingRepository.chadormaluUnits }
  val activeUnit = units.firstOrNull { it.kksPrefix == selectedUnitPrefix } ?: units.first()

  val filteredSections =
    remember(selectedCategory, query) {
      KksTrainingRepository.filterSections(selectedCategory, query)
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      ChadormaluKksBlockSelectorCard(
        units = units,
        activeUnit = activeUnit,
        onSelectUnit = { selectedUnitPrefix = it },
        onCopyTag = { tag -> copyKksCode(context, tag) },
      )
    }

    item {
      OutlinedTextField(
        value = query,
        onValueChange = { query = it },
        label = { Text("جستجو در تمام متن، جداول و کدهای KKS (مثلاً MPR، MBL، 10MAD، XG01...)") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(
              onClick = { query = "" },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("kks_search_clear"),
            ) {
              Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن جستجو")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("kks_search_input"),
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        KksCategory.entries.forEach { cat ->
          FilterChip(
            selected = cat == selectedCategory,
            onClick = { selectedCatName = cat.name },
            label = { Text(cat.titleFa) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("kks_filter_${cat.name}"),
          )
        }
      }
    }

    if (filteredSections.isEmpty()) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text("موردی یافت نشد", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
              "عبارت جستجو را تغییر دهید یا فیلتر دسته‌بندی را روی «همه بخش‌ها» قرار دهید.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(filteredSections, key = { it.id }) { section ->
        KksSectionCard(
          section = section,
          onCopyTag = { tag -> copyKksCode(context, tag) },
          onAskAi = {
            onAskAi(
              "درباره بخش «${section.title}» از استاندارد KKS نیروگاه سیکل ترکیبی سرو چادرملو (بلوک ۱: G11=11، G12=12، S1=10 و بلوک ۲: G21=21، G22=22، S2=20) با مثال میدانی توضیح بده.",
            )
          },
        )
      }
    }

    item { Spacer(Modifier.height(16.dp)) }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChadormaluKksBlockSelectorCard(
  units: List<ChadormaluUnitKksRule>,
  activeUnit: ChadormaluUnitKksRule,
  onSelectUnit: (String) -> Unit,
  onCopyTag: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
    border = BorderStroke(1.2.dp, IndustrialCyan.copy(alpha = 0.48f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Rounded.AccountTree, contentDescription = null, tint = IndustrialCyan)
        Column {
          Text(
            text = "آموزش جامع KKS نیروگاه سیکل ترکیبی چادرملو",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "متن کامل جزوه‌های KKS توربین گاز (۱۴ ص) و بخار (۴ ص) بدون حذف حتی یک کلمه",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        units.forEach { u ->
          FilterChip(
            selected = u.kksPrefix == activeUnit.kksPrefix,
            onClick = { onSelectUnit(u.kksPrefix) },
            label = { Text("${u.kksPrefix} • ${u.unitCode}") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("kks_unit_${u.kksPrefix}"),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${activeUnit.blockName} — پیش‌شماره F0: ${activeUnit.kksPrefix}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = IndustrialCyan,
          )
          Text(
            text = activeUnit.description,
            style = MaterialTheme.typography.bodySmall,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            activeUnit.sampleTags.forEach { tag ->
              Surface(
                onClick = { onCopyTag(tag) },
                shape = RoundedCornerShape(8.dp),
                color = EmeraldEco.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.4f)),
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                  )
                  Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی کد", modifier = Modifier.size(13.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun KksSectionCard(
  section: KksTrainingSection,
  onCopyTag: (String) -> Unit,
  onAskAi: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth().testTag("kks_section_${section.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = IndustrialCyan.copy(alpha = 0.14f),
        ) {
          Text(
            text = section.sectionNumber,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = IndustrialCyan,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        Text(
          text = section.category.badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = section.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = section.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      section.formulaLine?.let { formula ->
        Surface(
          onClick = { onCopyTag(formula) },
          shape = RoundedCornerShape(10.dp),
          color = ChadormaluAmber.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Tag, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = formula,
              style = MaterialTheme.typography.titleMedium,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.ExtraBold,
            )
          }
        }
      }

      section.paragraphs.forEach { p ->
        Text(
          text = p,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      section.diagrams.forEach { diagram ->
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          diagram.forEach { item ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = item.segment,
                  style = MaterialTheme.typography.labelMedium,
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
              Text(
                text = "← ${item.label}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      if (section.schemeNodes.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "GAS TURBINE GENERAL SCHEME",
              style = MaterialTheme.typography.labelLarge,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = IndustrialCyan,
            )
            section.schemeNodes.forEach { (nodeTitle, nodeDesc) ->
              Text(
                text = "• $nodeTitle: $nodeDesc",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }

      section.examples.forEach { ex ->
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldEco.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = ex.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = { onCopyTag(ex.fullCode) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی مثال ${ex.fullCode}", modifier = Modifier.size(16.dp))
              }
            }
            ex.parts.forEach { part ->
              Text(
                text = "${part.segment} ← ${part.label}",
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }

      if (section.tableRows.isNotEmpty()) {
        KksDataTable(
          title = section.tablesTitle,
          headers = section.tableHeaders,
          rows = section.tableRows,
        )
      }

      if (section.secondaryTableRows.isNotEmpty()) {
        KksDataTable(
          title = section.secondaryTableTitle,
          headers = section.secondaryTableHeaders,
          rows = section.secondaryTableRows,
        )
      }

      if (section.bulletNotes.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          section.bulletNotes.forEach { note ->
            Text(
              text = note,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      OutlinedButton(
        onClick = onAskAi,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("kks_ask_ai_${section.id}"),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("پرسش از هوش مصنوعی درباره این بخش KKS")
      }
    }
  }
}

@Composable
private fun KksDataTable(
  title: String?,
  headers: List<String>,
  rows: List<KksTableRow>,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    if (!title.isNullOrBlank()) {
      Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = IndustrialCyan)
    }
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (headers.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = headers.first(),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.weight(0.28f),
            )
            headers.drop(1).forEach { h ->
              Text(
                text = h,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(0.72f / (headers.size - 1).coerceAtLeast(1)),
              )
            }
          }
          HorizontalDivider()
        }
        rows.forEachIndexed { idx, row ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = row.code,
              style = MaterialTheme.typography.labelMedium,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = IndustrialCyan,
              modifier = Modifier.weight(0.28f),
            )
            if (row.col2.isBlank() && row.col3.isBlank()) {
              Text(
                text = row.col1,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(0.72f),
              )
            } else {
              Text(row.col1, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.26f))
              Text(row.col2, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.21f))
              Text(row.col3, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.25f))
            }
          }
          if (idx < rows.lastIndex) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
          }
        }
      }
    }
  }
}

private fun copyKksCode(context: Context, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText("KKS Code", text))
  Toast.makeText(context, "کد $text کپی شد", Toast.LENGTH_SHORT).show()
}
