package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EquipmentCatalog
import com.example.model.TechnicalArticlesRepository
import com.example.ui.components.GuestLockedSectionGate
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.TechnicalArticlesSection
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel

private enum class LibrarySubTab(val title: String, val testTag: String) {
  TRAINING("آموزش جامع و درختی", "library_tab_training"),
  KKS_TRAINING("آموزش KKS (کدگذاری تجهیزات نیروگاه)", "library_tab_kks"),
  ARTICLES("مقالات تخصصی (پایش روغن، فولاد ایران و PERED)", "library_tab_articles"),
  EXAM("آزمون و ارزشیابی تخصصی (تستی و تشریحی)", "library_tab_exam"),
  SEARCH("جستجوی تجهیزات، بارکدخوان و بارکدساز", "library_tab_search"),
  AI_CHAT("دستیار هوش مصنوعی", "library_tab_ai"),
}

@Composable
fun LibraryScreen(
  aiViewModel: AiAssistantViewModel,
  appViewModel: AppViewModel? = null,
  isGuestLocked: Boolean = false,
  initialNationalCode: String = "",
  initialPhoneNumber: String = "",
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit = { _, _ -> },
  onGoToHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (isGuestLocked) {
    GuestLockedSectionGate(
      sectionTitle = "کتابخانه",
      testTagPrefix = "library",
      initialNationalCode = initialNationalCode,
      initialPhoneNumber = initialPhoneNumber,
      onUnlockAsPersonnel = onUnlockAsPersonnel,
      onGoToHome = onGoToHome,
      modifier = modifier,
    )
    return
  }

  var activeTabName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeTab =
    activeTabName?.let { name -> LibrarySubTab.entries.firstOrNull { it.name == name } }

  var searchSubModeName by rememberSaveable { mutableStateOf(SearchSubMode.CATALOG.name) }
  val searchSubMode =
    SearchSubMode.entries.firstOrNull { it.name == searchSubModeName } ?: SearchSubMode.CATALOG

  var generatorCode by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().code) }
  var generatorLabel by rememberSaveable { mutableStateOf(EquipmentCatalog.items.first().name) }
  var trainingCodeToOpen by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingAiPrompt by rememberSaveable { mutableStateOf<String?>(null) }

  BackHandler(enabled = activeTab != null) {
    activeTabName = null
  }

  val libraryTiles =
    remember {
      listOf(
        UnitSubSectionTileModel(
          key = LibrarySubTab.TRAINING.name,
          title = "آموزش تخصصی (۵ شاخه + ۲۰ PDF)",
          subtitle = "آموزش کامل، بهره‌برداری، الکتریک، مکانیک، ابزاردقیق • متن کامل بدون خلاصه PDFها",
          summary = "۵ مسیر آموزشی مجزا + سرفصل‌های دوره بدو استخدام + ۲۰ کتابچه تمام‌متن PDF و درختواره تجهیزات CH & KKS",
          badgeText = "۵ شاخه • ۲۰ PDF",
          imageRes = R.drawable.img_combined_cycle_plant,
          icon = Icons.Rounded.School,
          accentColor = EmeraldEco,
          testTag = LibrarySubTab.TRAINING.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.KKS_TRAINING.name,
          title = "آموزش KKS (استاندارد کامل کدگذاری)",
          subtitle = "بلوک ۱ (G11=11, G12=12, S1=10) و بلوک ۲ (G21=21, G22=22, S2=20) • متن کامل توربین گاز و بخار",
          summary = "تمام جداول F0..F3، F11، A1+A2، An، تجهیزات فرعی B1+B2+BN، سیگنال‌های DCS و ۶۹ سامانه بدون حذف یک کلمه",
          badgeText = "۱۸ صفحه KKS",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          icon = Icons.Rounded.Tag,
          accentColor = ChadormaluAmber,
          testTag = LibrarySubTab.KKS_TRAINING.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.ARTICLES.name,
          title = "مقالات تخصصی (${TechnicalArticlesRepository.articles.size} مقاله)",
          subtitle = "روغن توربین و پایش وضعیت (kordizade)، تولید فولاد ایران و فناوری بومی PERED",
          summary = "مجموعه مقالات مهندسی روغن و ارتعاشات V94.2، مسیرهای تولید فولاد در ایران و جزئیات فناوری بومی احیای مستقیم PERED",
          badgeText = "${TechnicalArticlesRepository.articles.size} مقاله علمی",
          imageRes = R.drawable.img_steel_plant,
          icon = Icons.Rounded.Article,
          accentColor = MapnaCyan,
          testTag = LibrarySubTab.ARTICLES.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.EXAM.name,
          title = "آزمون تخصصی (۱۰۰۰ سوال تستی و تشریحی)",
          subtitle = "۵۰۰ سوال تستی + ۵۰۰ سوال تشریحی با فیلتر ۵ سطحی و مهندس شیفت",
          summary = "بانک جامع ۱۰۰۰ سوالی از الکتریک، مکانیک، ابزاردقیق، گازی، بخار، بویلر، کولینگ، خورشیدی و معدن با تصحیح هوشمند و AI",
          badgeText = "۱۰۰۰ سوال",
          imageRes = R.drawable.img_arfa_substation,
          icon = Icons.Rounded.Quiz,
          accentColor = IronTerracotta,
          testTag = LibrarySubTab.EXAM.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.SEARCH.name,
          title = "جستجوی تجهیزات، بارکدخوان و بارکدساز",
          subtitle = "کدگذاری دوگانه چادرملو (CH-*) و زیمنس (KKS) + اسکن و ساخت QR",
          summary = "جستجوی سریع با نام یا کد دوگانه، اسکن زنده دوربین، تولید برچسب QR/Code-128 و پرش مستقیم به درختواره و AI",
          badgeText = "${EquipmentCatalog.items.size} تجهیز + بارکد",
          imageRes = R.drawable.img_eq_gas_turbine_1796577612988,
          icon = Icons.Rounded.QrCodeScanner,
          accentColor = MapnaCyan,
          testTag = LibrarySubTab.SEARCH.testTag,
        ),
        UnitSubSectionTileModel(
          key = LibrarySubTab.AI_CHAT.name,
          title = "دستیار هوش مصنوعی",
          subtitle = "پاسخگویی تخصصی و برخط به پرسش‌های فنی چادرملو",
          summary = "تحلیل مهندسی تجهیزات V94.2، نیروگاه خورشیدی امید، سولارواش، معدن و فولادسازی",
          badgeText = "دستیار هوشمند",
          imageRes = R.drawable.img_solar_power_plant,
          icon = Icons.Rounded.AutoAwesome,
          accentColor = ChadormaluAmber,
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
            unitTitle = "کتابخانه و آموزش چادرملو",
            tiles = libraryTiles,
            headerTitle = "بخش‌های کتابخانه، آموزش و آزمون",
            headerSubtitle = "آموزش جامع، آزمون تستی و تشریحی فیلتردار، جستجوی دوگانه با بارکد و دستیار هوشمند را انتخاب کنید",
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
              LibrarySubTab.TRAINING ->
                TrainingScreen(
                  initialEquipmentCodeToOpen = trainingCodeToOpen,
                  onConsumeInitialEquipmentCode = { trainingCodeToOpen = null },
                  onGenerateBarcode = { code, label ->
                    generatorCode = code
                    generatorLabel = label
                    searchSubModeName = SearchSubMode.GENERATOR.name
                    activeTabName = LibrarySubTab.SEARCH.name
                  },
                  onAskAi = { prompt ->
                    pendingAiPrompt = prompt
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                )

              LibrarySubTab.KKS_TRAINING ->
                KksTrainingPane(
                  onAskAi = { prompt ->
                    pendingAiPrompt = prompt
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                )

              LibrarySubTab.ARTICLES ->
                Column(
                  modifier =
                    Modifier
                      .fillMaxSize()
                      .verticalScroll(rememberScrollState())
                      .padding(bottom = 24.dp),
                ) {
                  TechnicalArticlesSection(
                    articles = TechnicalArticlesRepository.articles,
                    headerTitle = "مقالات و پژوهش‌های تخصصی چادرملو",
                    headerSubtitle = "پایش وضعیت و روغن توربین (kordizade.com)، تولید فولاد ایران (ahanmadan.com) و فناوری بومی PERED",
                    onAskAiAboutArticle = { article ->
                      pendingAiPrompt =
                        "درباره مقاله تخصصی «${article.title}» (${article.sourceName}) توضیح مهندسی و نکات کاربردی آن در مجتمع چادرملو را شرح بده:\n${article.summary}"
                      activeTabName = LibrarySubTab.AI_CHAT.name
                    },
                  )
                }

              LibrarySubTab.EXAM ->
                ExamScreen(
                  appViewModel = appViewModel,
                  onAskAi = { prompt ->
                    pendingAiPrompt = prompt
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                )

              LibrarySubTab.SEARCH ->
                EquipmentSearchPane(
                  activeMode = searchSubMode,
                  onModeChange = { searchSubModeName = it.name },
                  generatorCode = generatorCode,
                  onGeneratorCodeChange = { generatorCode = it },
                  generatorLabel = generatorLabel,
                  onGeneratorLabelChange = { generatorLabel = it },
                  onOpenInTrainingTree = { item ->
                    trainingCodeToOpen = item.code
                    activeTabName = LibrarySubTab.TRAINING.name
                  },
                  onAskAiAboutEquipment = { item ->
                    pendingAiPrompt =
                      "مشخصات فنی، عملکرد و نکات نگهداری تجهیز ${item.name} با کد چادرملو ${item.code} و کد زیمنس ${item.siemensKksCode} در ${item.location} را توضیح بده."
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
                  onAskAiAboutRawCode = { rawCode, matchedItem ->
                    pendingAiPrompt =
                      if (matchedItem != null) {
                        "تجهیز ${matchedItem.name} (کد چادرملو ${matchedItem.code} / KKS ${matchedItem.siemensKksCode}) اسکن شد. کاربرد و نکات بازرسی فنی آن چیست؟"
                      } else {
                        "کد بارکد $rawCode مربوط به چه نوع تجهیز یا استانداردی در صنایع معدنی، نیروگاهی یا KKS زیمنس می‌تواند باشد؟"
                      }
                    activeTabName = LibrarySubTab.AI_CHAT.name
                  },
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
