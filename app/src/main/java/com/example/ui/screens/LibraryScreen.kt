package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EquipmentCatalog
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SubSectionBackBar
import com.example.ui.components.UnitSubSectionTileModel
import com.example.ui.components.UnitSubSectionTilesGrid
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan
import com.example.util.LoginValidationUtil
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.AppViewModel

private enum class LibrarySubTab(val title: String, val testTag: String) {
  TRAINING("آموزش جامع و درختی", "library_tab_training"),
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
    GuestLibraryLockedGate(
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

@Composable
private fun GuestLibraryLockedGate(
  initialNationalCode: String,
  initialPhoneNumber: String,
  onUnlockAsPersonnel: (nationalCode: String, phoneNumber: String) -> Unit,
  onGoToHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var nationalCode by rememberSaveable { mutableStateOf(initialNationalCode) }
  var phoneNumber by rememberSaveable { mutableStateOf(initialPhoneNumber) }
  var natError by rememberSaveable { mutableStateOf<String?>(null) }
  var phoneError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize().testTag("library_locked_guest_card"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 560.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 20.dp)
          .navigationBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Elevated3DBevelCard(
        accentColor = ChadormaluAmber,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = ChadormaluAmber.copy(alpha = 0.18f),
            border = BorderStroke(1.5.dp, ChadormaluAmber.copy(alpha = 0.7f)),
            modifier = Modifier.size(64.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "بخش کتابخانه قفل است",
                tint = ChadormaluAmber,
                modifier = Modifier.size(32.dp),
              )
            }
          }
          Text(
            text = "بخش کتابخانه برای مهمان قفل است",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "دسترسی به کتابخانه، آموزش تخصصی PDF، آزمون تستی و تشریحی، جستجوی کدگذاری CH/KKS و بارکدخوان ویژه پرسنل رسمی شرکت چادرملو است.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }

        OutlinedTextField(
          value = nationalCode,
          onValueChange = { input ->
            nationalCode = LoginValidationUtil.normalizeDigits(input).take(10)
            natError = null
          },
          label = { Text("کد ملی پرسنل (۱۰ رقمی)") },
          leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = MapnaCyan) },
          isError = natError != null,
          supportingText = natError?.let { err -> { Text(err) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
          modifier = Modifier.fillMaxWidth().testTag("library_unlock_national_code_input"),
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { input ->
            phoneNumber = LoginValidationUtil.normalizeDigits(input).take(11)
            phoneError = null
          },
          label = { Text("شماره همراه پرسنل (۱۱ رقمی)") },
          leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = MapnaCyan) },
          isError = phoneError != null,
          supportingText = phoneError?.let { err -> { Text(err) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
          modifier = Modifier.fillMaxWidth().testTag("library_unlock_phone_input"),
        )

        Button(
          onClick = {
            val res = LoginValidationUtil.validatePersonnelCredentials(nationalCode, phoneNumber)
            natError = res.nationalCodeError
            phoneError = res.phoneNumberError
            if (res.isValid) {
              onUnlockAsPersonnel(res.normalizedNationalCode, res.normalizedPhoneNumber)
            }
          },
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco, contentColor = Color(0xFF062018)),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("library_unlock_personnel_btn"),
        ) {
          Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("ورود پرسنل و باز کردن کتابخانه", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
          onClick = onGoToHome,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("library_locked_back_home_btn"),
        ) {
          Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("بازگشت به صفحه اصلی (خانه)")
        }
      }
    }
  }
}
