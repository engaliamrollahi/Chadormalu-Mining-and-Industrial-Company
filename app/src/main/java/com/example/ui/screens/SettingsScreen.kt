package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.audio.BUILT_IN_MUSIC_TRACKS
import com.example.audio.BUILT_IN_SFX_PACKS
import com.example.data.AiProviderType
import com.example.data.AnimationLevel
import com.example.data.AppLanguage
import com.example.data.GraphicsQuality
import com.example.data.UserPreferencesState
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
) {
  ALL("همه بخش‌ها", "All", Icons.Rounded.Apps),
  AI("هوش مصنوعی", "AI Studio", Icons.Rounded.AutoAwesome),
  APPEARANCE("ظاهر و فونت", "Theme & Font", Icons.Rounded.Palette),
  SPEED_BATTERY("سرعت و باتری", "Speed & Battery", Icons.Rounded.Speed),
  SOUND("صدا و لرزش", "Audio & Haptics", Icons.Rounded.LibraryMusic),
  LANGUAGE("زبان و رفتار", "Language & Behavior", Icons.Rounded.Translate),
  SHARE_RESET("اشتراک و بازنشانی", "Share & Reset", Icons.Rounded.Share),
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

  var activeFilter by rememberSaveable { mutableStateOf(SettingsCategory.ALL) }
  var expandAi by rememberSaveable { mutableStateOf(false) }
  var expandAppearance by rememberSaveable { mutableStateOf(false) }
  var expandFonts by rememberSaveable { mutableStateOf(false) }
  var expandSound by rememberSaveable { mutableStateOf(false) }
  var expandSpeedBattery by rememberSaveable { mutableStateOf(false) }
  var expandLanguage by rememberSaveable { mutableStateOf(false) }
  var expandShareExport by rememberSaveable { mutableStateOf(false) }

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
    expandFonts = cat == SettingsCategory.APPEARANCE
    expandSound = cat == SettingsCategory.SOUND
    expandSpeedBattery = cat == SettingsCategory.SPEED_BATTERY
    expandLanguage = cat == SettingsCategory.LANGUAGE
    expandShareExport = cat == SettingsCategory.SHARE_RESET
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
      // Studio Hero Header Card + Live Status Strip Pills (exact match to Screenshot 1!)
      SettingsStudioHeaderCard(prefs = prefs, isEn = isEn)

      // Horizontal Category Filter Pills
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SettingsCategory.entries) { cat ->
          val selected = activeFilter == cat
          Surface(
            onClick = { selectFilter(cat) },
            shape = RoundedCornerShape(14.dp),
            color = if (selected) Color(0xFF1E5D8B) else SettingsStudioColors.SubCardBg,
            border = BorderStroke(1.dp, if (selected) SettingsStudioColors.CyanAccent else SettingsStudioColors.SubBorder),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("settings_filter_${cat.name}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(cat.icon, contentDescription = null, tint = if (selected) Color.White else Color(0xFF93C5FD), modifier = Modifier.size(16.dp))
              Text(
                text = if (isEn) cat.titleEn else cat.titleFa,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else SettingsStudioColors.BodyText,
              )
            }
          }
        }
      }

      // Embedded AI Advisor Card (top card below filters matching Screenshot 1!)
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.AI) {
        SettingsAdvisorCard(prefs = prefs)
      }

      // 1. AI Studio & Cloud TTS Accordion (with Master AI Switch right in header!)
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.AI) {
        val aiModelName = if (prefs.aiProvider == AiProviderType.GEMINI) prefs.geminiModel else prefs.openAiModel
        val aiProviderLabel = if (prefs.aiProvider == AiProviderType.GEMINI) "Gemini" else "ChatGPT"
        StudioAccordionCard(
          title = if (isEn) "AI Studio ($aiProviderLabel)" else "هوش مصنوعی ($aiProviderLabel)",
          subtitle = "${if (prefs.aiEnabled) "فعال" else "خاموش"} • $aiModelName • ${prefs.aiPersona.titleFa}",
          icon = Icons.Rounded.AutoAwesome,
          iconTint = SettingsStudioColors.CyanAccent,
          expanded = expandAi,
          onToggle = { expandAi = !expandAi },
          headerSwitchChecked = prefs.aiEnabled,
          onHeaderSwitchChanged = appViewModel::setAiEnabled,
          testTag = "settings_accordion_ai",
        ) {
          SettingsAiAccordionContent(
            prefs = prefs,
            appViewModel = appViewModel,
            vpnState = vpnState,
            onRefreshVpn = { vpnMonitor.refresh() },
          )
        }
      }

      // 2. Theme, Brightness & 11 Color Palettes Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.APPEARANCE) {
        StudioAccordionCard(
          title = if (isEn) "Theme, Frame Styles & Weather (11 Palettes)" else "ظاهر، قاب‌های ۳بعدی و آب‌وهوای زنده",
          subtitle = "${prefs.colorPalette.titleFa} • ${prefs.cardFrameStyle.titleFa} • ${prefs.weatherMode.titleFa}",
          icon = Icons.Rounded.Palette,
          iconTint = Color(0xFFF472B6),
          expanded = expandAppearance,
          onToggle = { expandAppearance = !expandAppearance },
          testTag = "settings_accordion_appearance",
        ) {
          SettingsThemePaletteContent(prefs = prefs, appViewModel = appViewModel)
        }

        // 3. Fonts, Live Preview, File Manager Import & Text Scale Accordion
        StudioAccordionCard(
          title = if (isEn) "Font, Custom .ttf & Text Size" else "فونت، فونت دلخواه و اندازه متن",
          subtitle = "${prefs.fontChoice.titleFa.substringBefore(" (")} • ${prefs.fontScaleMode.label}",
          icon = Icons.Rounded.FontDownload,
          iconTint = Color(0xFF38BDF8),
          expanded = expandFonts,
          onToggle = { expandFonts = !expandFonts },
          testTag = "settings_accordion_fonts",
        ) {
          SettingsFontsAndScaleContent(prefs = prefs, appViewModel = appViewModel)
        }
      }

      // 4. Music (20 tracks), SFX (8 packs) & Haptics Accordion (matches Screenshots 2 & 3!)
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.SOUND) {
        val trackTitle = BUILT_IN_MUSIC_TRACKS.getOrNull(prefs.selectedTrackIndex)?.titleFa ?: ""
        val sfxPackTitle = BUILT_IN_SFX_PACKS.getOrNull(prefs.selectedSfxPackIndex)?.titleFa ?: ""
        StudioAccordionCard(
          title = if (isEn) "Music, SFX & Haptics" else "موسیقی، افکت صوتی و لرزش",
          subtitle = "${if (prefs.musicEnabled) trackTitle else "موزیک خاموش"} • $sfxPackTitle",
          icon = Icons.Rounded.LibraryMusic,
          iconTint = Color(0xFF93C5FD),
          expanded = expandSound,
          onToggle = { expandSound = !expandSound },
          testTag = "settings_accordion_sound",
        ) {
          SettingsAudioAndHapticsContent(prefs = prefs, appViewModel = appViewModel)
        }
      }

      // 5. Speed, Animations, 3D Tiles & Battery Accordion
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.APPEARANCE || activeFilter == SettingsCategory.SPEED_BATTERY) {
        val animDesc =
          when (prefs.animationLevel) {
            AnimationLevel.FULL -> "کامل و جذاب"
            AnimationLevel.REDUCED -> "کاهش‌یافته"
            AnimationLevel.OFF -> "خاموش"
          }
        val tileDesc = if (prefs.tiles3dEnabled && prefs.graphicsQuality != GraphicsQuality.LOW) "کاشی سه‌بعدی" else "نمای سبک"
        StudioAccordionCard(
          title = if (isEn) "Speed, Motion, 3D & Battery" else "سرعت، انیمیشن، سه‌بعدی و باتری",
          subtitle = "${prefs.speedPreset.titleFa} ⚡ • $animDesc • $tileDesc",
          icon = Icons.Rounded.BatterySaver,
          iconTint = Color(0xFF34D399),
          expanded = expandSpeedBattery,
          onToggle = { expandSpeedBattery = !expandSpeedBattery },
          testTag = "settings_accordion_speed_battery",
        ) {
          SettingsSpeedAndBatteryContent(prefs = prefs, appViewModel = appViewModel)
        }
      }

      // 6. Language & Behavior Accordion (WITHOUT Game Rules as requested!)
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.LANGUAGE) {
        StudioAccordionCard(
          title = if (isEn) "Language & App Behavior" else "زبان و رفتار برنامه",
          subtitle = "${prefs.language.labelFa} • ${if (prefs.keepScreenOn) "صفحه بیدار" else "خاموشی خودکار"} • ${if (prefs.confirmBeforeExit) "تأیید خروج" else "خروج سریع"}",
          icon = Icons.Rounded.Language,
          iconTint = Color(0xFF34D399),
          expanded = expandLanguage,
          onToggle = { expandLanguage = !expandLanguage },
          testTag = "settings_accordion_language",
        ) {
          SettingsLanguageAndBehaviorContent(
            prefs = prefs,
            appViewModel = appViewModel,
            autofillStatus = autofillStatus,
            onOpenAutofill = { AutofillHelper.openSystemAutofillSettings(context) },
          )
        }
      }

      // 7. Share & Installable Export Accordion (APK / XAPK / AAB)
      if (activeFilter == SettingsCategory.ALL || activeFilter == SettingsCategory.SHARE_RESET) {
        StudioAccordionCard(
          title = if (isEn) "Share & Package Export" else "اشتراک‌گذاری و خروجی نصبی",
          subtitle = "ارسال مستقیم یا ذخیره فایل ... APK / XAPK / AAB",
          icon = Icons.Rounded.Share,
          iconTint = Color(0xFF38BDF8),
          expanded = expandShareExport,
          onToggle = { expandShareExport = !expandShareExport },
          testTag = "settings_accordion_share_reset",
        ) {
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

        // 8. Reset Settings & Data Card (bottom card matching Screenshot 1!)
        SettingsResetDataCard(
          onResetAppearanceAndSound = { pendingReset = PendingResetType.APPEARANCE_SOUND },
          onResetStatsAndReport = { pendingReset = PendingResetType.STATS_REPORT },
          onResetAll = { pendingReset = PendingResetType.FULL },
        )
      }
    }
  }

  if (pendingReset != PendingResetType.NONE) {
    val (title, body) =
      when (pendingReset) {
        PendingResetType.APPEARANCE_SOUND ->
          "بازنشانی ظاهر، فونت و صدا" to "پالت رنگی، فونت، زبان، موسیقی و افکت‌های صوتی به حالت اولیه برگردند؟ (آمار و پروفایل حفظ می‌شود)"
        PendingResetType.STATS_REPORT ->
          "بازنشانی آمار و کارنامه" to "سکه‌ها، انرژی روزانه، نشان‌شده‌ها، دستاوردها و سابقه بازدید واحدها صفر شوند؟"
        PendingResetType.FULL ->
          "بازنشانی کامل تنظیمات و اطلاعات" to "آیا مطمئن هستید که می‌خواهید تمامی تنظیمات، کارنامه، نشان‌شده‌ها و اطلاعات پروفایل به حالت اولیه بازگردانده شوند؟"
        PendingResetType.NONE -> "" to ""
      }
    AlertDialog(
      onDismissRequest = { pendingReset = PendingResetType.NONE },
      containerColor = SettingsStudioColors.CardBg,
      titleContentColor = Color.White,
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
          Text("انصراف", color = Color(0xFF93C5FD))
        }
      },
    )
  }
}

@Composable
private fun SettingsStudioHeaderCard(
  prefs: UserPreferencesState,
  isEn: Boolean,
) {
  val activeModel =
    if (prefs.aiProvider == AiProviderType.GEMINI) prefs.geminiModel else prefs.openAiModel

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    shadowElevation = 5.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_header_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF173654), modifier = Modifier.size(46.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(25.dp))
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = if (isEn) "Settings & Personalization Studio" else "استودیو تنظیمات و شخصی‌سازی",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text =
              if (isEn) "Theme, custom fonts, audio, AI studio, language & APK sharing"
              else "ظاهر، فونت دلخواه، صدا، هوش مصنوعی، زبان و اشتراک‌گذاری به صورت دسته‌بندی‌شده",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
        }
      }

      // Horizontally scrollable live status pills (exact match to Screenshot 1!)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          val providerBadge = if (prefs.aiProvider == AiProviderType.GEMINI) "جمنای:" else "ChatGPT:"
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Key,
            text = "${if (prefs.aiEnabled) providerBadge else "AI خاموش:"} $activeModel • ${prefs.aiPersona.titleFa}",
            bgColor = Color(0xFF0E2D2C),
            borderColor = Color(0xFF14B8A6).copy(alpha = 0.55f),
            tint = Color(0xFF5EEAD4),
          )
        }
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Palette,
            text = if (isEn) prefs.colorPalette.titleEn else prefs.colorPalette.titleFa,
            bgColor = Color(0xFF142A48),
            borderColor = SettingsStudioColors.SubBorder,
            tint = Color(0xFF93C5FD),
          )
        }
        item {
          HeaderStatusBadgeChip(
            icon = Icons.Rounded.Bolt,
            text = "${prefs.speedPreset.titleFa} • ${prefs.language.labelFa.substringBefore(" ")}",
            bgColor = Color(0xFF142A48),
            borderColor = SettingsStudioColors.SubBorder,
            tint = Color(0xFF38BDF8),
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
