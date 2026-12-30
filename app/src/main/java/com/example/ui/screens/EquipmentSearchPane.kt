package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentCategory
import com.example.model.EquipmentDatasheetRepository
import com.example.model.EquipmentItem
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import com.example.util.BarcodeBitmapGenerator
import com.example.util.BarcodeOutputType

enum class SearchSubMode(val title: String, val icon: ImageVector) {
  CATALOG("جستجو و کدگذاری دوگانه", Icons.Rounded.Search),
  SCANNER("بارکدخوان زنده", Icons.Rounded.QrCodeScanner),
  GENERATOR("بارکد ساز (CH / KKS)", Icons.Rounded.QrCode2),
}

enum class CodingStandardFilter(val title: String) {
  BOTH("هر دو کد (چادرملو + زیمنس)"),
  CHADORMALU("کد چادرملو (CH-*)"),
  SIEMENS_KKS("کد زیمنس (KKS)"),
}

@Composable
fun EquipmentSearchPane(
  activeMode: SearchSubMode,
  onModeChange: (SearchSubMode) -> Unit,
  generatorCode: String,
  onGeneratorCodeChange: (String) -> Unit,
  generatorLabel: String,
  onGeneratorLabelChange: (String) -> Unit,
  onOpenInTrainingTree: (EquipmentItem) -> Unit,
  onAskAiAboutEquipment: (EquipmentItem) -> Unit,
  onAskAiAboutRawCode: (rawCode: String, matchedItem: EquipmentItem?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf(EquipmentCategory.ALL) }
  var codingFilter by rememberSaveable { mutableStateOf(CodingStandardFilter.BOTH) }
  var activeDatasheetCode by rememberSaveable { mutableStateOf<String?>(null) }

  val activeDatasheetItem =
    remember(activeDatasheetCode) {
      activeDatasheetCode?.let { EquipmentCatalog.findByCode(it) }
    }
  val activeDatasheet =
    remember(activeDatasheetCode) {
      activeDatasheetCode?.let { EquipmentDatasheetRepository.findByCode(it) }
    }
  if (activeDatasheetItem != null && activeDatasheet != null) {
    EquipmentDatasheetBottomSheet(
      item = activeDatasheetItem,
      datasheet = activeDatasheet,
      onDismiss = { activeDatasheetCode = null },
    )
  }

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Unified Search / Scanner / Generator Mode Switcher
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SearchSubMode.entries.forEach { mode ->
        FilterChip(
          selected = activeMode == mode,
          onClick = { onModeChange(mode) },
          leadingIcon = {
            Icon(imageVector = mode.icon, contentDescription = null, modifier = Modifier.size(16.dp))
          },
          label = { Text(mode.title, style = MaterialTheme.typography.labelMedium) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("search_mode_${mode.name}"),
        )
      }
    }

    when (activeMode) {
      SearchSubMode.CATALOG -> {
        val filteredItems =
          remember(searchQuery, selectedCategory) {
            val query = searchQuery.trim()
            EquipmentCatalog.items.filter { item ->
              val matchesCategory =
                selectedCategory == EquipmentCategory.ALL || item.category == selectedCategory
              val matchesQuery =
                query.isEmpty() ||
                  item.name.contains(query, ignoreCase = true) ||
                  item.code.contains(query, ignoreCase = true) ||
                  item.siemensKksCode.contains(query, ignoreCase = true) ||
                  item.chadormaluBreakdown.contains(query, ignoreCase = true) ||
                  item.kksBreakdown.contains(query, ignoreCase = true) ||
                  item.legacyCodes.any { it.contains(query, ignoreCase = true) } ||
                  item.location.contains(query, ignoreCase = true) ||
                  item.manufacturerOrType.contains(query, ignoreCase = true) ||
                  item.description.contains(query, ignoreCase = true)
              matchesCategory && matchesQuery
            }
          }

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("جستجو با نام، کد چادرملو (CH-IND-...) یا زیمنس KKS (11MBV22AP001)...") },
          leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(imageVector = Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
                }
              }
              IconButton(
                onClick = { onModeChange(SearchSubMode.SCANNER) },
                modifier = Modifier.testTag("search_inline_scan_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.QrCodeScanner,
                  contentDescription = "بازکردن بارکدخوان",
                  tint = IndustrialCyan,
                )
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("equipment_search_input"),
        )

        // Coding Standard Filter Pills
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CodingStandardFilter.entries.forEach { std ->
            FilterChip(
              selected = codingFilter == std,
              onClick = { codingFilter = std },
              label = { Text(std.title, style = MaterialTheme.typography.labelSmall) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = IndustrialCyan.copy(alpha = 0.2f),
                  selectedLabelColor = IndustrialCyan,
                ),
              modifier = Modifier.testTag("coding_std_${std.name}"),
            )
          }
        }

        // Plant Category Chips
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EquipmentCategory.entries.forEach { category ->
            FilterChip(
              selected = selectedCategory == category,
              onClick = { selectedCategory = category },
              label = { Text(category.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.testTag("equipment_filter_${category.name}"),
            )
          }
        }

        if (filteredItems.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.PrecisionManufacturing,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = "تجهیزی با این مشخصات یافت نشد.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(filteredItems, key = { it.code }) { item ->
              EquipmentCard(
                item = item,
                codingFilter = codingFilter,
                onOpenDatasheet = { activeDatasheetCode = item.code },
                onOpenInTrainingTree = { onOpenInTrainingTree(item) },
                onGenerateBarcode = {
                  onGeneratorCodeChange(
                    if (codingFilter == CodingStandardFilter.SIEMENS_KKS) {
                      item.siemensKksCode.substringBefore(" /").trim()
                    } else {
                      item.code
                    },
                  )
                  onGeneratorLabelChange(item.name)
                  onModeChange(SearchSubMode.GENERATOR)
                },
                onAskAi = { onAskAiAboutEquipment(item) },
              )
            }
          }
        }
      }

      SearchSubMode.SCANNER -> {
        BarcodeScannerPane(
          onOpenInGenerator = { code, label ->
            onGeneratorCodeChange(code)
            onGeneratorLabelChange(label)
            onModeChange(SearchSubMode.GENERATOR)
          },
          onAskAiAboutCode = onAskAiAboutRawCode,
          onApplyToSearch = { matchedCode ->
            searchQuery = matchedCode
            onModeChange(SearchSubMode.CATALOG)
          },
        )
      }

      SearchSubMode.GENERATOR -> {
        BarcodeGeneratorPane(
          codeInput = generatorCode,
          onCodeInputChange = onGeneratorCodeChange,
          labelInput = generatorLabel,
          onLabelInputChange = onGeneratorLabelChange,
        )
      }
    }
  }
}

@Composable
private fun EquipmentCard(
  item: EquipmentItem,
  codingFilter: CodingStandardFilter,
  onOpenDatasheet: () -> Unit,
  onOpenInTrainingTree: () -> Unit,
  onGenerateBarcode: () -> Unit,
  onAskAi: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("equipment_card_${item.code}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EquipmentPhotoBanner(
        item = item,
        modifier = Modifier.fillMaxWidth().height(148.dp).clip(RoundedCornerShape(14.dp)),
      )

      Text(
        text = item.name,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Dual Coding Badges
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (codingFilter != CodingStandardFilter.SIEMENS_KKS) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = IndustrialCyan.copy(alpha = 0.13f),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
              Text(
                text = "کد چادرملو: ${item.code}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = IndustrialCyan,
              )
              Text(
                text = item.chadormaluBreakdown,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        if (codingFilter != CodingStandardFilter.CHADORMALU) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = ChadormaluAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.38f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
              Text(
                text = "کد زیمنس (KKS): ${item.siemensKksCode}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ChadormaluAmber,
              )
              Text(
                text = item.kksBreakdown,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Text(
        text = "${item.location} • ${item.capacityOrRating}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )

      Text(
        text = item.description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilledTonalButton(
          onClick = onOpenDatasheet,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("datasheet_btn_${item.code}"),
        ) {
          Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text("دیتاشیت", style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }

        OutlinedButton(
          onClick = onOpenInTrainingTree,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tree_btn_${item.code}"),
        ) {
          Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text("درخت/نقشه", style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilledTonalButton(
          onClick = onGenerateBarcode,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("generate_barcode_${item.code}"),
        ) {
          Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text("تولید بارکد", style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }

        Button(
          onClick = onAskAi,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ask_ai_${item.code}"),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(Modifier.width(4.dp))
          Text("سؤال AI", style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
      }
    }
  }
}

@Composable
private fun BarcodeGeneratorPane(
  codeInput: String,
  onCodeInputChange: (String) -> Unit,
  labelInput: String,
  onLabelInputChange: (String) -> Unit,
) {
  var barcodeType by rememberSaveable { mutableStateOf(BarcodeOutputType.QR_CODE) }
  var useKksCode by rememberSaveable { mutableStateOf(false) }
  var bitmap by remember { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(codeInput, barcodeType) {
    bitmap = BarcodeBitmapGenerator.generate(codeInput, barcodeType)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding(),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "ساخت برچسب کدگذاری دوگانه (چادرملو CH-* و زیمنس KKS)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = !useKksCode,
            onClick = { useKksCode = false },
            label = { Text("کد چادرملو (CH-*)", style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = IndustrialCyan,
                selectedLabelColor = Color(0xFF0A141E),
              ),
            modifier = Modifier.weight(1f),
          )
          FilterChip(
            selected = useKksCode,
            onClick = { useKksCode = true },
            label = { Text("کد زیمنس (KKS)", style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = ChadormaluAmber,
                selectedLabelColor = Color(0xFF0A141E),
              ),
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EquipmentCatalog.items.forEach { item ->
            val chipCode = if (useKksCode) item.siemensKksCode.substringBefore(" /").trim() else item.code
            AssistChip(
              onClick = {
                onCodeInputChange(chipCode)
                onLabelInputChange(item.name)
              },
              label = { Text(chipCode) },
            )
          }
        }

        OutlinedTextField(
          value = codeInput,
          onValueChange = onCodeInputChange,
          label = { Text("کد تجهیز (CH-* یا KKS) / متن بارکد") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("barcode_code_input"),
        )

        OutlinedTextField(
          value = labelInput,
          onValueChange = onLabelInputChange,
          label = { Text("عنوان تجهیز روی برچسب") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("barcode_label_input"),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BarcodeOutputType.entries.forEach { type ->
            FilterChip(
              selected = barcodeType == type,
              onClick = { barcodeType = type },
              label = { Text(type.label, style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier = Modifier.weight(1f).testTag("barcode_type_${type.name}"),
            )
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Color.White,
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth().testTag("generated_barcode_card"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو — برچسب تجهیز",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFF0F172A),
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )

        val generated = bitmap
        if (generated != null) {
          Image(
            bitmap = generated.asImageBitmap(),
            contentDescription = "بارکد تولیدشده برای $codeInput",
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth()
                .height(if (barcodeType == BarcodeOutputType.QR_CODE) 220.dp else 130.dp)
                .background(Color.White),
          )
        } else {
          Box(
            modifier = Modifier.fillMaxWidth().height(120.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "کد تجهیز را وارد کنید تا بارکد ساخته شود",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF475569),
            )
          }
        }

        if (codeInput.isNotBlank()) {
          Text(
            text = codeInput.trim(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0B192C),
            textAlign = TextAlign.Center,
          )
        }
        val matched = remember(codeInput) { EquipmentCatalog.findByCode(codeInput) }
        if (matched != null) {
          Text(
            text = "چادرملو: ${matched.code}  |  زیمنس KKS: ${matched.siemensKksCode}",
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldEco,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
          )
        }
        if (labelInput.isNotBlank()) {
          Text(
            text = labelInput.trim(),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF334155),
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
