package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiProviderType
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.i18n.LocalAppLocale
import com.example.i18n.UiText
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.util.AppShareExporter
import com.example.util.AutofillHelper
import com.example.util.ExportPackageFormat
import com.example.util.VpnStatusMonitor
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

enum class SettingsCategory(val titleFa: String, val titleEn: String) {
  ALL("همه بخش‌ها", "All"),
  AI("هوش مصنوعی", "AI Studio"),
  APPEARANCE("ظاهر و فونت", "Theme & Font"),
  SOUND("صدا و لرزش", "Audio & Haptics"),
  LANGUAGE("قوانین و زبان", "Language & Rules"),
  SHARE_RESET("اشتراک و بازنشانی", "Share & Reset"),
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
  val localeCtx = LocalAppLocale.current
  val isEn = prefs.language == AppLanguage.ENGLISH
  val scope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  var activeFilter by rememberSaveable { mutableStateOf(SettingsCategory.ALL) }
  var expandAi by rememberSaveable { mutableStateOf(false) }
  var expandAppearance by rememberSaveable { mutableStateOf(false) }
  var expandSound by rememberSaveable { mutableStateOf(false) }
  var expandLanguage by rememberSaveable { mutableStateOf(false) }
  var expandShareReset by rememberSaveable { mutableStateOf(false) }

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

  fun selectFilter(cat: SettingsCategory) {
    activeFilter = cat
    expandAi = cat == SettingsCategory.AI
    expandAppearance = cat == SettingsCategory.APPEARANCE
    expandSound = cat == SettingsCategory.SOUND
    expandLanguage = cat == SettingsCategory.LANGUAGE
    expandShareReset = cat == SettingsCategory.SHARE_RESET
  }

  Box(modifier = modifier.fillMaxSize().testTag("settings_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SectionCrownHeader(
        title = UiText.settingsTitle(localeCtx),
        subtitle = UiText.settingsSubtitle(localeCtx),
        icon = Icons.Rounded.Tune,
        accentColor = MaterialTheme.colorScheme.primary,
        badgeText = if (prefs.aiEnabled) "AI ON" else "AI OFF",
      )

      // Live Status Strip
      Elevated3DBevelCard(accentColor = MaterialTheme.colorScheme.primary, contentPadding = PaddingValues(12.dp)) {
        val activeModel =
          if (prefs.aiProvider == AiProviderType.GEMINI) prefs.geminiModel else prefs.openAiModel
        Text(
          text =
            if (isEn) {
              "Status: ${if (prefs.aiEnabled) "AI Ready ($activeModel)" else "AI Off"} • ${prefs.aiPersona.titleEn} • ${prefs.colorPalette.titleEn} • ${prefs.speedPreset.titleEn}${if (prefs.batterySaver) " • Battery Saver" else ""}"
            } else {
              "وضعیت زنده: ${if (prefs.aiEnabled) "هوش مصنوعی فعال ($activeModel)" else "هوش مصنوعی خاموش"} • لحن ${prefs.aiPersona.titleFa} • زبان ${prefs.language.labelFa} • تم ${prefs.colorPalette.titleFa} • سرعت ${prefs.speedPreset.titleFa}${if (prefs.batterySaver) " • ذخیره باتری" else ""}"
            },
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      // Live VPN / Network Monitor Banner
      val vpnAccent =
        when {
          !vpnState.hasBaseInternet && !vpnState.isVpnActive -> MaterialTheme.colorScheme.error
          vpnState.isVpnActive -> EmeraldEco
          else -> ChadormaluAmber
        }
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = vpnAccent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, vpnAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("vpn_status_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
              imageVector =
                when {
                  !vpnState.hasBaseInternet -> Icons.Rounded.WifiOff
                  vpnState.isVpnActive -> Icons.Rounded.VpnLock
                  else -> Icons.Rounded.CloudDone
                },
              contentDescription = null,
              tint = vpnAccent,
              modifier = Modifier.size(22.dp),
            )
            Column {
              Text(
                text =
                  if (isEn) {
                    "Network: ${vpnState.transportLabelEn} • VPN: ${if (vpnState.isVpnActive) "Connected" else "Inactive"}"
                  } else {
                    "پایش شبکه: ${vpnState.transportLabelFa} • تونل VPN: ${if (vpnState.isVpnActive) "فعال و متصل" else "خاموش"}"
                  },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (isEn) {
                    "Separated NetworkCallback monitor for AI & cloud services"
                  } else {
                    if (vpnState.isVpnActive) "تحریم‌شکن برقرار است؛ دسترسی OpenAI و وب‌سایت‌ها باز است."
                    else "Google Gemini + App Check مستقیم فعال است؛ برای OpenAI به VPN نیاز دارید."
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          IconButton(onClick = { vpnMonitor.refresh() }) {
            Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی وضعیت شبکه", tint = vpnAccent)
          }
        }
      }

      // 6 Horizontal Category Filter Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SettingsCategory.entries) { cat ->
          FilterChip(
            selected = activeFilter == cat,
            onClick = { selectFilter(cat) },
            label = { Text(if (isEn) cat.titleEn else cat.titleFa, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
            modifier = Modifier.testTag("settings_filter_${cat.name}"),
          )
        }
      }

      // 1. AI Studio & Cloud TTS Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.AI) {
        SettingsAccordionCard(
          title = if (isEn) "AI Studio & Cloud Voice" else "استودیوی هوش مصنوعی و گوینده صوتی",
          subtitle = if (isEn) "Gemini + OpenAI ChatGPT, 7 Personas & TTS" else "Gemini و OpenAI، عمق تفکر، ۷ لحن، گوینده داخلی و مشاور",
          icon = Icons.Rounded.AutoAwesome,
          accentColor = MapnaCyan,
          expanded = expandAi,
          onToggle = { expandAi = !expandAi },
          testTag = "settings_accordion_ai",
        ) {
          AiStudioSettingsContent(prefs = prefs, appViewModel = appViewModel)
        }
      }

      // 2. Appearance, Fonts, Colors, Speed & Battery Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.APPEARANCE) {
        SettingsAccordionCard(
          title = if (isEn) "Theme, Colors, Fonts & Speed" else "ظاهر، ۱۱ پالت رنگی، فونت‌ها و باتری",
          subtitle = if (isEn) "10+1 Palettes, Hex Picker, 6 Fonts, Corner & Speed" else "تم تیره/روشن، رنگ دلخواه Hex، فونت دلخواه، سرعت و ذخیره باتری",
          icon = Icons.Rounded.Palette,
          accentColor = MaterialTheme.colorScheme.primary,
          expanded = expandAppearance,
          onToggle = { expandAppearance = !expandAppearance },
          testTag = "settings_accordion_appearance",
        ) {
          ThemeAndPerformanceSettingsContent(prefs = prefs, appViewModel = appViewModel)
        }
      }

      // 3. Sound, Music, SFX & Haptics Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.SOUND) {
        SettingsAccordionCard(
          title = if (isEn) "Sound, 20 Music Tracks & Haptics" else "موسیقی، افکت صوتی، لرزش و اتوفیل",
          subtitle = if (isEn) "5 genres, 8 SFX packs, Keep-Screen-On" else "۲۰ قطعه موسیقی، ۸ پک صدا با تست زنده و تایید خروج",
          icon = Icons.Rounded.MusicNote,
          accentColor = ChadormaluAmber,
          expanded = expandSound,
          onToggle = { expandSound = !expandSound },
          testTag = "settings_accordion_sound",
        ) {
          SoundAndAudioSettingsContent(
            prefs = prefs,
            appViewModel = appViewModel,
            autofillStatus = autofillStatus,
            onOpenAutofill = { AutofillHelper.openSystemAutofillSettings(context) },
          )
        }
      }

      // 4. Language & Rules Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.LANGUAGE) {
        SettingsAccordionCard(
          title = if (isEn) "3 Languages & Complex Rules" else "زبان زنده سه‌گانه و قوانین سامانه",
          subtitle = if (isEn) "Persian Formal / Casual / English (RTL/LTR)" else "تغییر لحظه‌ای جهت و لحن متناسب با سن و جنسیت",
          icon = Icons.Rounded.Language,
          accentColor = EmeraldEco,
          expanded = expandLanguage,
          onToggle = { expandLanguage = !expandLanguage },
          testTag = "settings_accordion_language",
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              AppLanguage.entries.forEach { lang ->
                FilterChip(
                  selected = prefs.language == lang,
                  onClick = { appViewModel.setLanguage(lang) },
                  label = { Text(if (isEn) lang.labelEn else lang.labelFa, style = MaterialTheme.typography.labelSmall) },
                  modifier = Modifier.weight(1f).testTag("lang_chip_${lang.name}"),
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  if (isEn) {
                    "• Persian Casual automatically adapts tone to your age & gender when set in Profile (kept neutral if unspecified).\n• All personal data stays local in DataStore unless you explicitly sign in with Google."
                  } else {
                    "• در حالت «فارسی خودمونی»، لحن پیام‌ها و گوینده به‌صورت خودکار با سن و جنسیت پروفایل تطبیق می‌یابد (در صورت نامشخص بودن تغییر نمی‌کند).\n• داده‌های فنی نیروگاه و معدن به‌صورت آفلاین در دسترس است و همگام‌سازی ابری کاملاً اختیاری و امن است."
                  },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
      }

      // 5. Direct App Sharing, Universal Export & 3-Tier Reset Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.SHARE_RESET) {
        SettingsAccordionCard(
          title = if (isEn) "Share Package & Separate Resets" else "اشتراک مستقیم برنامه و بازنشانی",
          subtitle = if (isEn) "Share APK/XAPK, Export to Downloads, 3-Tier Reset" else "ارسال مستقیم فایل نصب، خروجی APK/XAPK/AAB و بازنشانی تفکیک‌شده",
          icon = Icons.Rounded.Share,
          accentColor = ChadormaluAmber,
          expanded = expandShareReset,
          onToggle = { expandShareReset = !expandShareReset },
          testTag = "settings_accordion_share_reset",
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "${if (packageDiag.zipHealthValid) "✓" else "!"} ${packageDiag.summaryFa}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }

            Button(
              onClick = {
                scope.launch {
                  val res = AppShareExporter.shareApplicationPackage(context, ExportPackageFormat.AUTO_UNIVERSAL)
                  Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("share_apk_direct_button"),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Share App Package Directly" else "اشتراک‌گذاری مستقیم فایل نصبی (Quick Share / تلگرام)")
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(
                ExportPackageFormat.APK_SINGLE to "ذخیره APK",
                ExportPackageFormat.XAPK_BUNDLE to "ذخیره XAPK",
                ExportPackageFormat.AAB_ARCHIVE to "ذخیره AAB",
              ).forEach { (fmt, label) ->
                OutlinedButton(
                  onClick = {
                    scope.launch {
                      val res = AppShareExporter.exportToDownloads(context, fmt)
                      if (res.message == "NEEDS_SAF") {
                        pendingSafFormat = fmt
                        safCreateLauncher.launch("Chadormalu_v27.${fmt.ext}")
                      } else {
                        Toast.makeText(context, res.message, Toast.LENGTH_LONG).show()
                      }
                    }
                  },
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(label, style = MaterialTheme.typography.labelSmall)
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Text(
              text = if (isEn) "Separate Resets" else "بازنشانی تفکیک‌شده تنظیمات و کارنامه",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = { pendingReset = PendingResetType.APPEARANCE_SOUND },
                modifier = Modifier.weight(1f).testTag("reset_appearance_sound_button"),
              ) {
                Text(if (isEn) "Appearance & Audio" else "بازنشانی ظاهر و صدا", style = MaterialTheme.typography.labelSmall)
              }
              OutlinedButton(
                onClick = { pendingReset = PendingResetType.STATS_REPORT },
                modifier = Modifier.weight(1f).testTag("reset_stats_button"),
              ) {
                Text(if (isEn) "Stats & Report" else "بازنشانی آمار و کارنامه", style = MaterialTheme.typography.labelSmall)
              }
            }

            OutlinedButton(
              onClick = { pendingReset = PendingResetType.FULL },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth().testTag("reset_settings_button"),
            ) {
              Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (isEn) "Full Reset (All Data & Settings)" else "بازنشانی کامل تنظیمات و اطلاعات")
            }
          }
        }
      }
    }
  }

  if (pendingReset != PendingResetType.NONE) {
    val (title, body) =
      when (pendingReset) {
        PendingResetType.APPEARANCE_SOUND ->
          "بازنشانی ظاهر و صدا" to "پالت رنگی، فونت، زبان، موسیقی و افکت‌های صوتی به حالت اولیه برگردند؟ (آمار و پروفایل حفظ می‌شود)"
        PendingResetType.STATS_REPORT ->
          "بازنشانی آمار و کارنامه" to "سکه‌ها، انرژی روزانه، نشان‌شده‌ها، دستاوردها و سابقه بازدید واحدها صفر شوند؟"
        PendingResetType.FULL ->
          "بازنشانی کامل تنظیمات و اطلاعات" to "آیا مطمئن هستید که می‌خواهید تمامی تنظیمات، کارنامه، نشان‌شده‌ها و اطلاعات پروفایل به حالت اولیه بازگردانده شوند؟"
        PendingResetType.NONE -> "" to ""
      }
    AlertDialog(
      onDismissRequest = { pendingReset = PendingResetType.NONE },
      title = { Text(title) },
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
          Text("انصراف")
        }
      },
    )
  }
}

@Composable
private fun SettingsAccordionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  expanded: Boolean,
  onToggle: () -> Unit,
  testTag: String,
  content: @Composable () -> Unit,
) {
  Elevated3DBevelCard(
    accentColor = accentColor,
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .clickable(onClick = onToggle),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = accentColor.copy(alpha = 0.16f),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(21.dp))
          }
        }
        Column {
          Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      Icon(
        imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
        contentDescription = if (expanded) "بستن" else "باز کردن",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    AnimatedVisibility(visible = expanded) {
      Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        content()
      }
    }
  }
}
