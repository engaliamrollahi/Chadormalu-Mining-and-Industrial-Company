package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentCategory
import com.example.model.EquipmentDatasheetRepository
import com.example.model.EquipmentItem
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold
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

@Composable
fun LibraryScreen(
  aiViewModel: AiAssistantViewModel,
  modifier: Modifier = Modifier,
) {
  var activeTabName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeTab =
    activeTabName?.let { name -> LibrarySubTab.entries.firstOrNull { it.name == name } }
  var generatorCode by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().code) }
  var generatorLabel by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().name) }
  var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }

  BackHandler(enabled = activeTab != null) {
    activeTabName = null
  }

  val libraryTiles =
    remember {
      listOf(
        UnitSubSectionTileModel(
          key = LibrarySubTab.SEARCH.name,
          title = "جستجوی تجهیزات",
          subtitle = "فهرست کدگذاری‌شده CH-* و مشخصات فنی",
          summary = "جستجو بر اساس نام، کد تجهیز، واحد و دسترسی سریع به دیتاشیت و بارکد",
          badgeText = "${EquipmentCatalog.items.size} تجهیز",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          icon = Icons.Rounded.Search,
          accentColor = MapnaCyan,
          testTag = LibrarySubTab.SEARCH.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.DATASHEETS.name,
          title = "دیتاشیت‌های فنی",
          subtitle = "KACO، DEGER، Trina، Lufft، SGT5، VM600 و MIDREX",
          summary = "مشخصات مهندسی سازندگان، استانداردها، کپی سریع و پیوند مرجع اینترنتی",
          badgeText = "دیتاشیت سازندگان",
          imageRes = R.drawable.img_eq_solar_inverter_1796577611695,
          icon = Icons.Rounded.Description,
          accentColor = ChadormaluAmber,
          testTag = LibrarySubTab.DATASHEETS.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.GLOSSARY.name,
          title = "واژه‌نامه نیروگاه",
          subtitle = "۷۵ اصطلاح تخصصی سیکل ترکیبی و نیروگاه خورشیدی",
          summary = "جستجوی فارسی و انگلیسی با تلفظ IPA، تعریف دقیق و توضیح هوش مصنوعی",
          badgeText = "۷۵ اصطلاح",
          imageRes = R.drawable.img_combined_cycle_plant,
          icon = Icons.Rounded.MenuBook,
          accentColor = EmeraldEco,
          testTag = LibrarySubTab.GLOSSARY.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.SCANNER.name,
          title = "بارکدخوان زنده",
          subtitle = "پویش QR Code و بارکد صنعتی تجهیزات با دوربین",
          summary = "اسکن زنده با دوربین دستگاه یا استعلام دستی کد تجهیز و اتصال به هوش مصنوعی",
          badgeText = "دوربین و استعلام",
          imageRes = R.drawable.img_eq_accb_combiner_1796577654071,
          icon = Icons.Rounded.QrCodeScanner,
          accentColor = IronTerracotta,
          testTag = LibrarySubTab.SCANNER.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.GENERATOR.name,
          title = "بارکد ساز صنعتی",
          subtitle = "تولید برچسب QR Code و Code-128 برای دارایی‌ها",
          summary = "ساخت آنی برچسب کد تجهیز همراه با عنوان و پیش‌نمایش آماده چاپ",
          badgeText = "QR / Code-128",
          imageRes = R.drawable.img_eq_substation_tx_1796577611826,
          icon = Icons.Rounded.QrCode2,
          accentColor = SolarSunGold,
          testTag = LibrarySubTab.GENERATOR.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.AI_CHAT.name,
          title = "دستیار هوش مصنوعی",
          subtitle = "پاسخگویی تخصصی و برخط به پرسش‌های فنی چادرملو",
          summary = "تحلیل مهندسی تجهیزات، فرآیندهای معدن و نیروگاه و نکات بهره‌برداری",
          badgeText = "دستیار هوشمند",
          imageRes = R.drawable.img_solar_power_plant,
          icon = Icons.Rounded.AutoAwesome,
          accentColor = MapnaCyan,
          testTag = LibrarySubTab.AI_CHAT.testTag,
        ),
      )
    }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AnimatedContent(
      targetState = activeTab,
      transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(80)) },
      label = "library_tile_transition",
      modifier = Modifier.widthIn(max = 920.dp).fillMaxSize(),
    ) { currentTab ->
      if (currentTab == null) {
        Column(
          modifier =
            Modifier.fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 14.dp)
              .navigationBarsPadding(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          UnitSubSectionTilesGrid(
            unitTitle = "کتابخانه تجهیزات",
            tiles = libraryTiles,
            headerTitle = "بخش‌های کتابخانه و ابزارها",
            headerSubtitle = "برای ورود به هر بخش، کاشی عکس‌دار مربوطه را لمس کنید",
            onSelectTile = { tile -> activeTabName = tile.key },
          )
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SubSectionBackBar(
            title = currentTab.title,
            backLabel = "بازگشت به کاشی‌های کتابخانه",
            onBackClick = { activeTabName = null },
            testTag = "library_back_to_tiles",
          )

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (currentTab) {
              LibrarySubTab.SEARCH ->
                EquipmentSearchPane(
                  onGenerateBarcode = { item ->
                    generatorCode = item.code
                    generatorLabel = item.name
                    activeTabName = LibrarySubTab.GENERATOR.name
                  },
                  onAskAiAboutEquipment = { item ->
                    pendingAiPrompt =
                      "مشخصات فنی، عملکرد و نکات نگهداری تجهیز ${item.name} با کد ${item.code} در ${item.location} را توضیح بده."
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                )

              LibrarySubTab.DATASHEETS ->
                EquipmentDatasheetPane()

              LibrarySubTab.GLOSSARY ->
                PowerPlantGlossaryPane(
                  onAskAiAboutTerm = { term ->
                    pendingAiPrompt =
                      "اصطلاح نیروگاهی «${term.persianTerm}» (${term.englishTerm}) به چه معناست و در نیروگاه سیکل ترکیبی چه کاربرد عملی و نکات بهره‌برداری دارد؟"
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                )

              LibrarySubTab.SCANNER ->
                BarcodeScannerPane(
                  onOpenInGenerator = { code, label ->
                    generatorCode = code
                    generatorLabel = label
                    activeTabName = LibrarySubTab.GENERATOR.name
                  },
                  onAskAiAboutCode = { rawCode, matchedItem ->
                    pendingAiPrompt =
                      if (matchedItem != null) {
                        "تجهیز ${matchedItem.name} (کد ${matchedItem.code}) اسکن شد. کاربرد و نکات بازرسی فنی آن چیست؟"
                      } else {
                        "کد بارکد $rawCode مربوط به چه نوع تجهیز یا استانداردی در صنایع معدنی و فولادی می‌تواند باشد؟"
                      }
                    activeTabName = LibrarySubTab.AI_CHAT.name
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
