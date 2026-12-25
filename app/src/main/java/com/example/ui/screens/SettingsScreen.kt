package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ai.GoogleAiSubscriptionHelper
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.ui.components.CompactSquareSectionCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.SubSectionBackBar
import com.example.util.AppShareExporter
import com.example.util.AutofillHelper
import com.example.util.ExportPackageFormat
import com.example.util.VpnStatusMonitor
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

enum class SettingsCategory(
  val titleFa: String,
  val titleEn: String,
  val icon: ImageVector,
  val accentColor: Color,
) {
  AI("هوش مصنوعی", "AI Studio", Icons.Rounded.AutoAwesome, Color(0xFF22D3EE)),
  APPEARANCE("ظاهر و تم", "Theme & Frames", Icons.Rounded.Palette, Color(0xFFF472B6)),
  FONTS("فونت و اندازه متن", "Fonts & Size", Icons.Rounded.FontDownload, Color(0xFF38BDF8)),
  SOUND("موسیقی، صدا و لرزش", "Audio & Haptics", Icons.Rounded.LibraryMusic, Color(0xFF93C5FD)),
  SPEED_BATTERY("سرعت و باتری", "Speed & Battery", Icons.Rounded.BatterySaver, Color(0xFF34D399)),
  LANGUAGE("زبان و رفتار برنامه", "Language & Behavior", Icons.Rounded.Language, Color(0xFF2DD4BF)),
  SHARE_EXPORT("اشتراک و خروجی", "Share & Export", Icons.Rounded.Share, Color(0xFF38BDF8)),
  RESET("بازنشانی تنظیمات", "Reset Data", Icons.Rounded.RestartAlt, Color(0xFFF87171)),
}

private enum class PendingResetType {
  NONE,
  APPEARANCE_SOUND,
  STATS_REPORT,
  FULL,
}

@Composable
fun SettingsScreen(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val scope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  var selectedSectionName by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedSection = SettingsCategory.entries.firstOrNull { it.name == selectedSectionName }

  var pendingReset by remember { mutableStateOf(PendingResetType.NONE) }
  var pendingSafFormat by remember { mutableStateOf(ExportPackageFormat.APK_SINGLE) }
  var autofillStatus by remember { mutableStateOf(AutofillHelper.getStatus(context)) }
  val packageDiag = remember { AppShareExporter.inspectInstalledPackage(context) }

  val vpnMonitor = remember(context) { VpnStatusMonitor(context) }
  val vpnState by vpnMonitor.state.collectAsStateWithLifecycle()

  val safCreateLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
      if (uri != null) {
        scope.launch {
          val res = AppShareExporter.writePackageToSafUri(context, uri, pendingSafFormat)
          Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
        }
      }
    }

  DisposableEffect(lifecycleOwner, vpnMonitor) {
    vpnMonitor.start()
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          autofillStatus = AutofillHelper.getStatus(context)
          vpnMonitor.refresh()
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      vpnMonitor.stop()
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  BackHandler(enabled = selectedSection != null) {
    selectedSectionName = null
  }

  Box(modifier = modifier.fillMaxSize().testTag("settings_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (selectedSection == null) {
        SettingsStudioHeaderCard(prefs = prefs, isEn = isEn)

        SectionCrownHeader(
          title = if (isEn) "Settings Categories" else "بخش‌های تنظیمات",
          subtitle =
            if (isEn) "Each setting is organized in its own dedicated screen"
            else "هر تنظیم درون بخش اختصاصی خود برای دسترسی سریع و منظم قرار دارد",
          icon = Icons.Rounded.Tune,
          accentColor = SettingsStudioColors.CyanAccent,
        )

        // Clean 2-column compact square grid of all 8 dedicated settings categories
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          SettingsCategory.entries.chunked(2).forEach { rowCats ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              rowCats.forEach { cat ->
                CompactSquareSectionCard(
                  title = if (isEn) cat.titleEn else cat.titleFa,
                  icon = cat.icon,
                  accentColor = cat.accentColor,
                  testTag = "settings_tile_${cat.name}",
                  onClick = { selectedSectionName = cat.name },
                  modifier = Modifier.weight(1f),
                )
              }
              if (rowCats.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      } else {
        SubSectionBackBar(
          title = if (isEn) selectedSection.titleEn else selectedSection.titleFa,
          backLabel = if (isEn) "Back to Settings Menu" else "بازگشت به منوی تنظیمات",
          onBackClick = { selectedSectionName = null },
          testTag = "settings_section_back",
        )

        when (selectedSection) {
          SettingsCategory.AI -> {
            SettingsAdvisorCard(prefs = prefs)
            val activeSpec = GoogleAiSubscriptionHelper.findModel(prefs.geminiModel)
            SettingsDetailContainer {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = if (isEn) "Google Gemini AI Studio" else "هوش مصنوعی گوگل جمنای (Gemini)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SettingsStudioColors.TitleText,
                  )
                  Text(
                    text = "${if (prefs.aiEnabled) "فعال" else "خاموش"} • ${activeSpec.titleFa} (${activeSpec.tier.shortPaidBadgeFa})",
                    style = MaterialTheme.typography.labelSmall,
                    color = SettingsStudioColors.MutedText,
                  )
                }
                Switch(
                  checked = prefs.aiEnabled,
                  onCheckedChange = appViewModel::setAiEnabled,
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = Color.White,
                      checkedTrackColor = SettingsStudioColors.CyanAccent,
                    ),
                  modifier = Modifier.testTag("settings_ai_master_switch"),
                )
              }
              HorizontalDivider(color = SettingsStudioColors.SubBorder.copy(alpha = 0.7f))
              SettingsAiAccordionContent(
                prefs = prefs,
                appViewModel = appViewModel,
                vpnState = vpnState,
                onRefreshVpn = { vpnMonitor.refresh() },
              )
            }
          }

          SettingsCategory.APPEARANCE -> {
            SettingsDetailContainer {
              SettingsThemePaletteContent(prefs = prefs, appViewModel = appViewModel)
            }
          }

          SettingsCategory.FONTS -> {
            SettingsDetailContainer {
              SettingsFontsAndScaleContent(prefs = prefs, appViewModel = appViewModel)
            }
          }

          SettingsCategory.SOUND -> {
            SettingsDetailContainer {
              SettingsAudioAndHapticsContent(prefs = prefs, appViewModel = appViewModel)
            }
          }

          SettingsCategory.SPEED_BATTERY -> {
            SettingsDetailContainer {
              SettingsSpeedAndBatteryContent(prefs = prefs, appViewModel = appViewModel)
            }
          }

          SettingsCategory.LANGUAGE -> {
            SettingsDetailContainer {
              SettingsLanguageAndBehaviorContent(
                prefs = prefs,
                appViewModel = appViewModel,
                autofillStatus = autofillStatus,
                onOpenAutofill = { AutofillHelper.openSystemAutofillSettings(context) },
              )
            }
          }

          SettingsCategory.SHARE_EXPORT -> {
            SettingsDetailContainer {
              SettingsShareAndExportContent(
                packageDiag = packageDiag,
                onDirectShare = {
                  scope.launch {
                    val res = AppShareExporter.shareApplicationPackage(context, ExportPackageFormat.AUTO_UNIVERSAL)
                    Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                  }
                },
                onExportFormat = { fmt ->
                  scope.launch {
                    val res = AppShareExporter.exportToDownloads(context, fmt)
                    if (res.message == "NEEDS_SAF") {
                      pendingSafFormat = fmt
                      safCreateLauncher.launch("Chadormalu_v${BuildConfig.VERSION_CODE}.${fmt.ext}")
                    } else {
                      Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                    }
                  }
                },
              )
            }
          }

          SettingsCategory.RESET -> {
            SettingsResetDataCard(
              onResetAppearanceAndSound = { pendingReset = PendingResetType.APPEARANCE_SOUND },
              onResetStatsAndReport = { pendingReset = PendingResetType.STATS_REPORT },
              onResetAll = { pendingReset = PendingResetType.FULL },
            )
          }
        }
      }
    }
  }

  if (pendingReset != PendingResetType.NONE) {
    val (title, body) =
      when (pendingReset) {
        PendingResetType.APPEARANCE_SOUND ->
          "بازنشانی ظاهر، فونت و صدا" to "پالت رنگی، فونت، زبان، موسیقی و افکت‌های صوتی به حالت اولیه برگردند؟ (آمار و پروفایل حفظ می‌شود)"
        PendingResetType.STATS_REPORT ->
          "بازنشانی آمار و کارنامه" to "آمار آزمون‌ها، نشان‌شده‌ها، دستاوردها و سابقه بازدید واحدها صفر شوند؟"
        PendingResetType.FULL ->
          "بازنشانی کامل تنظیمات و اطلاعات" to "آیا مطمئن هستید که می‌خواهید تمامی تنظیمات، کارنامه، نشان‌شده‌ها و اطلاعات پروفایل به حالت اولیه بازگردانده شوند؟"
        PendingResetType.NONE -> "" to ""
      }
    AlertDialog(
      onDismissRequest = { pendingReset = PendingResetType.NONE },
      containerColor = SettingsStudioColors.CardBg,
      titleContentColor = SettingsStudioColors.TitleText,
      textContentColor = SettingsStudioColors.BodyText,
      title = { Text(title, fontWeight = FontWeight.Bold) },
      text = { Text(body) },
      confirmButton = {
        Button(
          onClick = {
            when (pendingReset) {
              PendingResetType.APPEARANCE_SOUND -> appViewModel.resetAppearanceAndSound()
              PendingResetType.STATS_REPORT -> appViewModel.resetStatsAndReportCard()
              PendingResetType.FULL -> appViewModel.resetPreferences()
              PendingResetType.NONE -> Unit
            }
            pendingReset = PendingResetType.NONE
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) {
          Text("بازنشانی")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingReset = PendingResetType.NONE }) {
          Text("انصراف", color = SettingsStudioColors.CyanAccent)
        }
      },
    )
  }
}

@Composable
private fun SettingsDetailContainer(
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_detail_container"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      content()
    }
  }
}

@Composable
private fun SettingsStudioHeaderCard(
  prefs: UserPreferencesState,
  isEn: Boolean,
) {
  val activeSpec = GoogleAiSubscriptionHelper.findModel(prefs.geminiModel)

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    shadowElevation = 5.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_header_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(14.dp), color = SettingsStudioColors.SelectedBlueBg, modifier = Modifier.size(46.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Settings, contentDescription = null, tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(25.dp))
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (isEn) "Settings & Personalization Studio" else "استودیو تنظیمات و شخصی‌سازی",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
          Text(
            text =
              if (isEn) "8 organized sections: Gemini AI, theme, fonts, audio, speed, language, share & reset"
              else "۸ بخش مجزا و منظم: هوش مصنوعی جمنای، ظاهر، فونت، صدا، سرعت، زبان، اشتراک و بازنشانی",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
        }
      }

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Key,
            text = "${if (prefs.aiEnabled) "جمنای:" else "AI خاموش:"} ${activeSpec.id} (${activeSpec.tier.shortPaidBadgeFa})",
            bgColor = SettingsStudioColors.SubCardBg,
            borderColor = SettingsStudioColors.TealBorder.copy(alpha = 0.55f),
            tint = SettingsStudioColors.TealBorder,
          )
        }
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Palette,
            text = if (isEn) prefs.colorPalette.titleEn else prefs.colorPalette.titleFa,
            bgColor = SettingsStudioColors.SubCardBg,
            borderColor = SettingsStudioColors.SubBorder,
            tint = SettingsStudioColors.CyanAccent,
          )
        }
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Bolt,
            text = "${prefs.speedPreset.titleFa} • ${prefs.language.labelFa.substringBefore(" ")}",
            bgColor = SettingsStudioColors.SubCardBg,
            borderColor = SettingsStudioColors.SubBorder,
            tint = SettingsStudioColors.CyanAccent,
          )
        }
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Tune,
            text = if (isEn) "Full Light/Dark Theme • v62.0" else "تم روشن/تاریک کامل • نسخه ۶۲.۰",
            bgColor = SettingsStudioColors.SubCardBg,
            borderColor = SettingsStudioColors.TealBorder.copy(alpha = 0.5f),
            tint = SettingsStudioColors.TealBorder,
          )
        }
      }
    }
  }
}

@Composable
private fun HeaderStatusBadgeChip(
  icon: ImageVector,
  text: String,
  bgColor: Color,
  borderColor: Color,
  tint: Color,
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bgColor,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = tint,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
