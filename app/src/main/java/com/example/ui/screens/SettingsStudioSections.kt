package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AnimationLevel
import com.example.data.AppLanguage
import com.example.data.AppSpeedPreset
import com.example.data.UserPreferencesState
import com.example.util.AutofillProviderStatus
import com.example.util.ExportPackageFormat
import com.example.util.LoginValidationUtil
import com.example.util.PackageDiagnostics
import com.example.ui.theme.adaptiveColor
import com.example.viewmodel.AppViewModel

@Composable
internal fun SettingsSpeedAndBatteryContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onOpenDlcHub: () -> Unit = {},
) {
  val isEn = prefs.language == AppLanguage.ENGLISH

  StudioSubLabel(icon = Icons.Rounded.Speed, text = if (isEn) "App Speed & Responsiveness:" else "سرعت اجرا و پاسخ‌دهی برنامه:", tint = Color(0xFF34D399))
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
      AppSpeedPreset.NORMAL to "عادی",
      AppSpeedPreset.FAST to "سریع",
      AppSpeedPreset.TURBO to "توربو (حداکثر سرعت)",
    ).forEach { (preset, label) ->
      StudioSelectPill(
        label = if (isEn) preset.titleEn else label,
        selected = prefs.speedPreset == preset,
        onClick = { appViewModel.setSpeedPreset(preset) },
        modifier = Modifier.weight(1f),
      )
    }
  }

  StudioToggleRow(
    icon = Icons.Rounded.Animation,
    title = if (isEn) "Animations & Motion Effects" else "انیمیشن‌های جذاب و افکت‌های حرکتی",
    subtitle = "انتقال تب‌ها، انیمیشن کارت‌ها و نمودارها با خاموش کردن همه افکت‌ها متوقف می‌شوند",
    checked = prefs.animationLevel != AnimationLevel.OFF,
    onCheckedChange = { enabled ->
      appViewModel.setAnimationLevel(if (enabled) AnimationLevel.FULL else AnimationLevel.OFF)
    },
    testTag = "animations_master_switch",
  )

  StudioSubLabel(icon = Icons.Rounded.Tune, text = "سطح دقیق انیمیشن‌ها:")
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf(
      AnimationLevel.FULL to "کامل و جذاب",
      AnimationLevel.REDUCED to "کاهش‌یافته",
      AnimationLevel.OFF to "کاملاً خاموش",
    ).forEach { (level, label) ->
      StudioSelectPill(
        label = if (isEn) level.titleEn else label,
        selected = prefs.animationLevel == level,
        onClick = { appViewModel.setAnimationLevel(level) },
        modifier = Modifier.weight(1f),
      )
    }
  }

  StudioToggleRow(
    icon = Icons.Rounded.ViewInAr,
    title = if (isEn) "3D Beveled Cards & Tiles" else "کادرها و کاشی‌های سه‌بعدی",
    subtitle =
      if (isEn) "Top bright rim, bottom shadow lip, press sink & shimmer sheen"
      else "افزودن عمق سه‌بعدی، لبه پایینی و درخشش سطح به کارت‌ها و کاشی‌های برنامه",
    checked = prefs.tiles3dEnabled,
    onCheckedChange = appViewModel::setTiles3dEnabled,
    testTag = "tiles_3d_switch",
  )

  SettingsGraphicsSection(
    prefs = prefs,
    appViewModel = appViewModel,
    onOpenDlcHub = onOpenDlcHub,
  )

  StudioToggleRow(
    icon = Icons.Rounded.BatterySaver,
    title = "حالت ذخیره هوشمند باتری",
    subtitle = "کاهش انیمیشن، غیرفعال‌سازی پس‌زمینه هندسی و افت کیفیت سایه برای دوام بیشتر باتری",
    checked = prefs.batterySaver,
    onCheckedChange = appViewModel::setBatterySaver,
    testTag = "battery_saver_switch",
    iconTint = Color(0xFF34D399),
  )

  StudioToggleRow(
    icon = Icons.Rounded.Bolt,
    title = "برآوردگر تولید نیروگاهی",
    subtitle = "نمایش ماشین‌حساب برآورد تولید برق در صفحات نیروگاه خورشیدی و سیکل ترکیبی",
    checked = prefs.showPowerEstimator,
    onCheckedChange = appViewModel::setShowPowerEstimator,
    testTag = "estimator_switch",
    iconTint = Color(0xFFFBBF24),
  )
}

@Composable
internal fun SettingsLanguageAndBehaviorContent(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  autofillStatus: AutofillProviderStatus,
  onOpenAutofill: () -> Unit,
) {
  val isEn = prefs.language == AppLanguage.ENGLISH

  StudioSubLabel(icon = Icons.Rounded.Language, text = "زبان و لحن برنامه / App Language:", tint = Color(0xFF34D399))
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    AppLanguage.entries.forEach { lang ->
      StudioSelectPill(
        label = if (isEn) lang.labelEn else lang.labelFa,
        selected = prefs.language == lang,
        onClick = { appViewModel.setLanguage(lang) },
        modifier = Modifier.weight(1f),
        testTag = "lang_chip_${lang.name}",
      )
    }
  }

  StudioToggleRow(
    icon = Icons.Rounded.Visibility,
    title = "روشن ماندن صفحه هنگام کار",
    subtitle = "جلوگیری از خاموش شدن صفحه حین بررسی تجهیزات و نمودارها",
    checked = prefs.keepScreenOn,
    onCheckedChange = appViewModel::setKeepScreenOn,
    testTag = "keep_screen_switch",
  )

  StudioToggleRow(
    icon = Icons.Rounded.PhonelinkLock,
    title = "تأیید قبل از خروج از برنامه",
    subtitle = "نمایش سؤال تأیید هنگام زدن دکمه بازگشت در صفحه اصلی",
    checked = prefs.confirmBeforeExit,
    onCheckedChange = appViewModel::setConfirmBeforeExit,
    testTag = "confirm_exit_switch",
  )

  StudioSubLabel(
    icon = Icons.Rounded.Security,
    text = if (isEn) "Portals Connection Mode (HTTPS / HTTP):" else "نسخه اتصال سامانه‌ها (HTTPS / بدون HTTPS):",
    tint = Color(0xFF38BDF8),
  )
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    StudioSelectPill(
      label = if (isEn) "HTTPS (Continue Default)" else "HTTPS (پیش‌فرض ادامه)",
      selected = !prefs.preferHttpForPortals,
      onClick = { appViewModel.setPreferHttpForPortals(false) },
      modifier = Modifier.weight(1f),
      testTag = "portal_mode_https_pill",
    )
    StudioSelectPill(
      label = if (isEn) "HTTP (No HTTPS)" else "نسخه بدون HTTPS (HTTP)",
      selected = prefs.preferHttpForPortals,
      onClick = { appViewModel.setPreferHttpForPortals(true) },
      modifier = Modifier.weight(1f),
      testTag = "portal_mode_http_pill",
    )
  }

  StudioToggleRow(
    icon = Icons.Rounded.Security,
    title = if (isEn) "Use Non-HTTPS (HTTP) for Portals" else "استفاده از نسخه بدون HTTPS در سامانه‌ها",
    subtitle =
      if (isEn) "Open portals via http:// directly when HTTPS certificates fail"
      else "باز کردن مستقیم سامانه‌ها با نشانی http:// برای دور زدن خطاهای گواهی SSL",
    checked = prefs.preferHttpForPortals,
    onCheckedChange = appViewModel::setPreferHttpForPortals,
    testTag = "prefer_http_portals_switch",
    iconTint = Color(0xFF38BDF8),
  )

  // Autofill Row for web portals
  Surface(
    onClick = { if (autofillStatus.isSupported) onOpenAutofill() },
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth().testTag("settings_autofill_row"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          Icons.Rounded.Key,
          contentDescription = null,
          tint = if (autofillStatus.isEnabled) Color(0xFF34D399) else Color(0xFFFBBF24),
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text("اتوفیل گذرواژه (گوگل و سامسونگ)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
          Text(autofillStatus.providerLabel, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
        }
      }
      if (autofillStatus.isSupported) {
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = SettingsStudioColors.MutedText)
      }
    }
  }

  // Active Access Mode (Personnel vs Guest) Switch Card
  Surface(
    onClick = { appViewModel.logoutLoginGate() },
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, if (prefs.isGuestMode) Color(0xFFF59E0B).copy(alpha = 0.55f) else Color(0xFF10B981).copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("settings_switch_login_mode_row"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
          imageVector = if (prefs.isGuestMode) Icons.Rounded.Lock else Icons.Rounded.VerifiedUser,
          contentDescription = null,
          tint = if (prefs.isGuestMode) Color(0xFFFBBF24) else Color(0xFF34D399),
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text =
              if (prefs.isGuestMode) "حساب فعلی: مهمان (پورتال، سامانه‌ها و پروفایل قفل)"
              else "حساب فعلی: ${prefs.userName} (${LoginValidationUtil.maskNationalCode(prefs.personnelNationalCode)})",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = SettingsStudioColors.TitleText,
          )
          Text(
            text =
              if (prefs.isGuestMode) "لمس کنید تا با ورود پرسنل پورتال، سامانه‌ها و پروفایل را باز کنید"
              else "${prefs.userRole} • مدیریت کادرهای دستگاه‌های متصل در صفحه درباره • لمس برای تغییر حساب",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
        }
      }
      Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "تغییر حساب", tint = SettingsStudioColors.CyanAccent, modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
internal fun SettingsShareAndExportContent(
  packageDiag: PackageDiagnostics,
  onDirectShare: (ExportPackageFormat) -> Unit,
  onExportFormat: (ExportPackageFormat) -> Unit,
) {
  var shareExpanded by rememberSaveable { mutableStateOf(true) }
  var exportExpanded by rememberSaveable { mutableStateOf(true) }

  // Package Status Info Box
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = adaptiveColor(Color(0xFF282010), Color(0xFFFFFBEB)),
    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = "${if (packageDiag.zipHealthValid) "✓" else "•"} ${packageDiag.summaryFa}",
      style = MaterialTheme.typography.labelSmall,
      color = adaptiveColor(Color(0xFFFDE68A), Color(0xFF78350F)),
      modifier = Modifier.padding(12.dp),
    )
  }

  // Direct Share Card with 3 Updated Formats (APK, XAPK, AAB)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.2.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("share_apk_direct_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { shareExpanded = !shareExpanded },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(11.dp), color = adaptiveColor(Color(0xFF065F46), Color(0xFF059669)), modifier = Modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
            }
          }
          Column {
            Text("ارسال مستقیم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
            Text("انتخاب یکی از ۳ فرمت APK، XAPK یا AAB برای ارسال سریع به دیگران", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
          }
        }
        Icon(
          imageVector = if (shareExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = SettingsStudioColors.MutedText,
        )
      }

      AnimatedVisibility(visible = shareExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "فرمت دلخواه را برای ارسال مستقیم انتخاب کنید (Quick Share، تلگرام، بلوتوث و...):",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportFormatTile(
              title = "APK",
              subtitle = "ارسال نصبی",
              icon = Icons.Rounded.Android,
              tint = Color(0xFF34D399),
              onClick = { onDirectShare(ExportPackageFormat.APK_SINGLE) },
              modifier = Modifier.weight(1f).testTag("share_apk_direct_button"),
            )
            ExportFormatTile(
              title = "XAPK",
              subtitle = "پکیج کامل",
              icon = Icons.Rounded.FolderZip,
              tint = Color(0xFF38BDF8),
              onClick = { onDirectShare(ExportPackageFormat.XAPK_BUNDLE) },
              modifier = Modifier.weight(1f).testTag("share_xapk_direct_button"),
            )
            ExportFormatTile(
              title = "AAB",
              subtitle = "بسته باندل",
              icon = Icons.Rounded.Inventory2,
              tint = Color(0xFFFBBF24),
              onClick = { onDirectShare(ExportPackageFormat.AAB_ARCHIVE) },
              modifier = Modifier.weight(1f).testTag("share_aab_direct_button"),
            )
          }
        }
      }
    }
  }

  // Save File Card + 3 Side-by-Side Format Cards (APK, XAPK, AAB — matches Screenshot 1!)
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = SettingsStudioColors.SubCardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.SubBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { exportExpanded = !exportExpanded },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Icon(Icons.Rounded.SaveAlt, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(22.dp))
          Column {
            Text("ذخیره فایل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
            Text("انتخاب فرمت APK، XAPK یا AAB و ذخیره خودکار در پوشه Download", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
          }
        }
        Icon(
          imageVector = if (exportExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = SettingsStudioColors.MutedText,
        )
      }

      AnimatedVisibility(visible = exportExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "فرمت دلخواه را انتخاب کنید (ذخیره خودکار در پوشه Download حافظه داخلی):",
            style = MaterialTheme.typography.labelSmall,
            color = SettingsStudioColors.MutedText,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportFormatTile(
              title = "APK",
              subtitle = "نصب مستقیم",
              icon = Icons.Rounded.Android,
              tint = Color(0xFF34D399),
              onClick = { onExportFormat(ExportPackageFormat.APK_SINGLE) },
              modifier = Modifier.weight(1f),
            )
            ExportFormatTile(
              title = "XAPK",
              subtitle = "پکیج کامل",
              icon = Icons.Rounded.FolderZip,
              tint = Color(0xFF38BDF8),
              onClick = { onExportFormat(ExportPackageFormat.XAPK_BUNDLE) },
              modifier = Modifier.weight(1f),
            )
            ExportFormatTile(
              title = "AAB",
              subtitle = "بسته باندل",
              icon = Icons.Rounded.Inventory2,
              tint = Color(0xFFFBBF24),
              onClick = { onExportFormat(ExportPackageFormat.AAB_ARCHIVE) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExportFormatTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  tint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(14.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, tint.copy(alpha = 0.55f)),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
      Text(subtitle, style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText, textAlign = TextAlign.Center)
    }
  }
}

@Composable
internal fun SettingsResetDataCard(
  onResetAppearanceAndSound: () -> Unit,
  onResetStatsAndReport: () -> Unit,
  onResetAll: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = SettingsStudioColors.CardBg,
    border = BorderStroke(1.dp, SettingsStudioColors.CardBorder),
    shadowElevation = 4.dp,
    modifier = Modifier.fillMaxWidth().testTag("settings_reset_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFEF4444).copy(alpha = 0.16f), modifier = Modifier.size(40.dp)) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(21.dp))
          }
        }
        Column {
          Text("بازنشانی تنظیمات و داده‌ها", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = SettingsStudioColors.TitleText)
          Text("بازگردانی ظاهر، فونت و صدا یا پاک‌سازی آمار و کارنامه پیشرفت", style = MaterialTheme.typography.labelSmall, color = SettingsStudioColors.MutedText)
        }
      }

      OutlinedButton(
        onClick = onResetAppearanceAndSound,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, SettingsStudioColors.CyanAccent.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SettingsStudioColors.SubCardBg, contentColor = SettingsStudioColors.CyanAccent),
        contentPadding = PaddingValues(vertical = 10.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_appearance_sound_button"),
      ) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("بازگردانی ظاهر، فونت و صدا به حالت پیش‌فرض", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = onResetStatsAndReport,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = adaptiveColor(Color(0xFF281620), Color(0xFFFEF2F2)), contentColor = adaptiveColor(Color(0xFFFCA5A5), Color(0xFFB91C1C))),
        contentPadding = PaddingValues(vertical = 10.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_stats_button"),
      ) {
        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("بازنشانی آمار و کارنامه پیشرفت", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = onResetAll,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF87171)),
        contentPadding = PaddingValues(vertical = 9.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_settings_button"),
      ) {
        Text("بازنشانی کامل تنظیمات و اطلاعات", style = MaterialTheme.typography.labelSmall)
      }
    }
  }
}
