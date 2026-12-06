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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.draw.clip
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentCategory
import com.example.model.EquipmentDatasheetRepository
import com.example.model.EquipmentItem
import com.example.util.BarcodeBitmapGenerator
import com.example.util.BarcodeOutputType
import com.example.viewmodel.AiAssistantViewModel

private enum class LibrarySubTab(val title: String, val testTag: String) {
  SEARCH("جستجو تجهیزات", "library_tab_search"),
  DATASHEETS("دیتاشیت‌ها", "library_tab_datasheets"),
  GLOSSARY("واژه‌نامه نیروگاه", "library_tab_glossary"),
  SCANNER("بارکدخوان", "library_tab_scanner"),
  GENERATOR("بارکد ساز", "library_tab_generator"),
  AI_CHAT("هوش مصنوعی", "library_tab_ai"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
  aiViewModel: AiAssistantViewModel,
  modifier: Modifier = Modifier,
) {
  var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
  var generatorCode by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().code) }
  var generatorLabel by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().name) }
  var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
    ) {
      SecondaryScrollableTabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = MaterialTheme.colorScheme.surface,
        edgePadding = 12.dp,
      ) {
        LibrarySubTab.entries.forEachIndexed { index, tab ->
          Tab(
            selected = selectedTabIndex == index,
            onClick = { selectedTabIndex = index },
            text = {
              Text(
                text = tab.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
              )
            },
            icon = {
              Icon(
                imageVector =
                  when (tab) {
                    LibrarySubTab.SEARCH -> Icons.Rounded.Search
                    LibrarySubTab.DATASHEETS -> Icons.Rounded.Description
                    LibrarySubTab.GLOSSARY -> Icons.Rounded.MenuBook
                    LibrarySubTab.SCANNER -> Icons.Rounded.QrCodeScanner
                    LibrarySubTab.GENERATOR -> Icons.Rounded.QrCode2
                    LibrarySubTab.AI_CHAT -> Icons.Rounded.AutoAwesome
                  },
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag(tab.testTag),
          )
        }
      }

      Box(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        when (LibrarySubTab.entries[selectedTabIndex]) {
          LibrarySubTab.SEARCH ->
            EquipmentSearchPane(
              onGenerateBarcode = { item ->
                generatorCode = item.code
                generatorLabel = item.name
                selectedTabIndex = LibrarySubTab.GENERATOR.ordinal
              },
              onAskAiAboutEquipment = { item ->
                pendingAiPrompt =
                  "مشخصات فنی، عملکرد و نکات نگهداری تجهیز ${item.name} با کد ${item.code} در ${item.location} را توضیح بده."
                selectedTabIndex = LibrarySubTab.AI_CHAT.ordinal
              },
            )

          LibrarySubTab.DATASHEETS ->
            EquipmentDatasheetPane()

          LibrarySubTab.GLOSSARY ->
            PowerPlantGlossaryPane(
              onAskAiAboutTerm = { term ->
                pendingAiPrompt =
                  "اصطلاح نیروگاهی «${term.persianTerm}» (${term.englishTerm}) به چه معناست و در نیروگاه سیکل ترکیبی چه کاربرد عملی و نکات بهره‌برداری دارد؟"
                selectedTabIndex = LibrarySubTab.AI_CHAT.ordinal
              },
            )

          LibrarySubTab.SCANNER ->
            BarcodeScannerPane(
              onOpenInGenerator = { code, label ->
                generatorCode = code
                generatorLabel = label
                selectedTabIndex = LibrarySubTab.GENERATOR.ordinal
              },
              onAskAiAboutCode = { rawCode, matchedItem ->
                pendingAiPrompt =
                  if (matchedItem != null) {
                    "تجهیز ${matchedItem.name} (کد ${matchedItem.code}) اسکن شد. کاربرد و نکات بازرسی فنی آن چیست؟"
                  } else {
                    "کد بارکد $rawCode مربوط به چه نوع تجهیز یا استانداردی در صنایع معدنی و فولادی می‌تواند باشد؟"
                  }
                selectedTabIndex = LibrarySubTab.AI_CHAT.ordinal
              },
            )

          LibrarySubTab.GENERATOR ->
            BarcodeGeneratorPane(
              codeInput = generatorCode,
              onCodeInputChange = { generatorCode = it },
              labelInput = generatorLabel,
              onLabelInputChange = { generatorLabel = it },
            )

          LibrarySubTab.AI_CHAT ->
            AiAssistantScreen(
              viewModel = aiViewModel,
              pendingPrompt = pendingAiPrompt,
              onConsumePendingPrompt = { pendingAiPrompt = null },
            )
        }
      }
    }
  }
}

@Composable
private fun EquipmentSearchPane(
  onGenerateBarcode: (EquipmentItem) -> Unit,
  onAskAiAboutEquipment: (EquipmentItem) -> Unit,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf(EquipmentCategory.ALL) }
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
            item.location.contains(query, ignoreCase = true) ||
            item.manufacturerOrType.contains(query, ignoreCase = true) ||
            item.description.contains(query, ignoreCase = true)
        matchesCategory && matchesQuery
      }
    }

  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("جستجو بر اساس نام، کد تجهیز (مثل CH-MIN-101) یا واحد...") },
      leadingIcon = {
        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("equipment_search_input"),
    )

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
            onOpenDatasheet = { activeDatasheetCode = item.code },
            onGenerateBarcode = { onGenerateBarcode(item) },
            onAskAi = { onAskAiAboutEquipment(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun EquipmentCard(
  item: EquipmentItem,
  onOpenDatasheet: () -> Unit,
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
        modifier = Modifier.fillMaxWidth().height(152.dp).clip(RoundedCornerShape(14.dp)),
      )

      Text(
        text = item.name,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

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
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("datasheet_btn_${item.code}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Description,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("دیتاشیت", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }

        FilledTonalButton(
          onClick = onGenerateBarcode,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("generate_barcode_${item.code}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.QrCode2,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("بارکد", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }

        Button(
          onClick = onAskAi,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ask_ai_${item.code}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("سؤال AI", style = MaterialTheme.typography.labelMedium, maxLines = 1)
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
  var bitmap by remember { mutableStateOf<Bitmap?>(null) }

  LaunchedEffect(codeInput, barcodeType) {
    bitmap = BarcodeBitmapGenerator.generate(codeInput, barcodeType)
  }

  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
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
          text = "انتخاب سریع تجهیز یا ورود کد دلخواه",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EquipmentCatalog.items.forEach { item ->
            AssistChip(
              onClick = {
                onCodeInputChange(item.code)
                onLabelInputChange(item.name)
              },
              label = { Text(item.code) },
            )
          }
        }

        OutlinedTextField(
          value = codeInput,
          onValueChange = onCodeInputChange,
          label = { Text("کد تجهیز یا متن بارکد") },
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
          text = "شرکت معدنی و صنعتی چادرملو — برچسب تجهیز",
          style = MaterialTheme.typography.labelMedium,
          color = Color(0xFF0F172A),
          fontWeight = FontWeight.Bold,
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
