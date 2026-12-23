package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.ConnectedDevicesRepository
import com.example.data.FirebaseSyncRepository
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.theme.ChadormaluAmber
import com.example.util.DeviceTelemetryHelper
import com.example.util.GitHubReleaseChecker
import com.example.util.GitHubReleaseStatus
import com.example.util.PlayInAppUpdateController
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  onOpenCompanyAbout: () -> Unit,
  onOpenChangelogGroup: (Int) -> Unit,
  playUpdateController: PlayInAppUpdateController? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH

  var companyExpanded by rememberSaveable { mutableStateOf(false) }
  var sourcesExpanded by rememberSaveable { mutableStateOf(false) }
  var featuresExpanded by rememberSaveable { mutableStateOf(false) }
  var changelogExpanded by rememberSaveable { mutableStateOf(false) }
  var permissionsExpanded by rememberSaveable { mutableStateOf(false) }
  var connectedDevicesExpanded by rememberSaveable { mutableStateOf(false) }
  var devicesRefreshing by rememberSaveable { mutableStateOf(false) }
  var showRulesDialog by rememberSaveable { mutableStateOf(false) }
  var showFaqDialog by rememberSaveable { mutableStateOf(false) }

  val currentDeviceId = remember(context) { DeviceTelemetryHelper.resolveSafeDeviceIdAndSerial(context).first }
  val activeAccountKey = if (prefs.isGuestMode || prefs.personnelNationalCode.isBlank()) "guest" else prefs.personnelNationalCode
  val activeAccountLabel = if (prefs.isGuestMode) "کاربر مهمان" else prefs.userName
  val fallbackCurrentDevice =
    remember(context, activeAccountKey, activeAccountLabel) {
      DeviceTelemetryHelper.collectLocalSnapshot(
        context = context,
        accountKey = activeAccountKey,
        accountLabel = activeAccountLabel,
      )
    }
  val connectedDevices =
    remember(prefs.connectedDevicesJson, activeAccountKey, fallbackCurrentDevice) {
      val cached = ConnectedDevicesRepository.decodeList(prefs.connectedDevicesJson)
      val filtered = cached.filter { it.accountKey == activeAccountKey || it.deviceId == currentDeviceId }
      if (filtered.any { it.deviceId == currentDeviceId }) {
        filtered.sortedByDescending { it.deviceId == currentDeviceId }
      } else {
        listOf(fallbackCurrentDevice) + filtered
      }
    }

  LaunchedEffect(activeAccountKey) {
    devicesRefreshing = true
    appViewModel.refreshConnectedDevices {
      devicesRefreshing = false
    }
  }

  var featuresAiLoading by rememberSaveable { mutableStateOf(false) }
  var featuresAiOutput by rememberSaveable { mutableStateOf("") }

  var changelogAiLoading by rememberSaveable { mutableStateOf(false) }
  var nextReleaseAiLoading by rememberSaveable { mutableStateOf(false) }
  var groupSummaryLoadingId by rememberSaveable { mutableIntStateOf(-1) }
  var changelogAiOutput by rememberSaveable { mutableStateOf("") }

  var privacyAiLoading by rememberSaveable { mutableStateOf(false) }
  var privacyAiOutput by rememberSaveable { mutableStateOf("") }

  var githubChecking by rememberSaveable { mutableStateOf(false) }
  var githubResult by rememberSaveable { mutableStateOf("") }

  Box(modifier = modifier.fillMaxSize().testTag("about_screen"), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AboutHeroDeveloperCard(
        onOpenUrl = { url -> openAboutUrl(context, url) },
        onCopyText = { label, value -> copyAboutText(context, label, value) },
      )

      AboutQuickActionRow(
        onOpenRules = { showRulesDialog = true },
        onOpenFaq = { showFaqDialog = true },
      )

      AboutSpecialThanksCard()

      AboutCompanyAccordion(
        expanded = companyExpanded,
        onToggleExpand = { companyExpanded = !companyExpanded },
        onOpenCompanyAbout = onOpenCompanyAbout,
        onOpenUrl = { url -> openAboutUrl(context, url) },
      )

      AboutSourcesAccordion(
        expanded = sourcesExpanded,
        onToggleExpand = { sourcesExpanded = !sourcesExpanded },
      )

      AboutFeaturesAccordion(
        expanded = featuresExpanded,
        onToggleExpand = { featuresExpanded = !featuresExpanded },
        aiLoading = featuresAiLoading,
        aiSummaryText = featuresAiOutput,
        onRunAiSummary = {
          featuresExpanded = true
          featuresAiLoading = true
          scope.launch {
            val res =
              DualAiRepository.generateOneShot(
                "۱۶ قابلیت کلیدی سوپر اپلیکیشن صنعتی و نیروگاهی شرکت معدنی و صنعتی چادرملو (صفحه اصلی بدون تب با منوی مربعی دوتایی، تنظیمات منظم در ۸ بخش مجزا، بارگذاری سریع صفحات داخلی، صفحه اول واحدها با معرفی و لوکیشن گوگل‌مپ، کتابخانه درختواره تجهیزات، اسکنر و بارکدساز QR و استودیوی کامل Google Gemini با تمام مدل‌های رایگان و پولی) را در ۳ جمله جذاب و مهندسی خلاصه کن.",
                prefs,
              )
            featuresAiOutput = res.getOrElse { it.localizedMessage ?: "خلاصه هوشمند آماده نشد." }
            featuresAiLoading = false
          }
        },
        context = context,
        prefs = prefs,
      )

      AboutChangelogAccordion(
        expanded = changelogExpanded,
        onToggleExpand = { changelogExpanded = !changelogExpanded },
        isEn = isEn,
        aiSummaryLoading = changelogAiLoading,
        aiPredictionLoading = nextReleaseAiLoading,
        groupSummaryLoadingId = groupSummaryLoadingId,
        changelogAiOutput = changelogAiOutput,
        onSummarizeAll = {
          changelogExpanded = true
          changelogAiLoading = true
          scope.launch {
            val allBullets = ChangelogRepository.allReleases.take(12).joinToString("\n") { "ن ${it.versionNumber}: ${it.headlineFa}" }
            val res =
              DualAiRepository.generateOneShot(
                "تغییرات کلیدی نسخه‌های اخیر اپلیکیشن شرکت چادرملو تا نسخه ${BuildConfig.VERSION_NAME} را در ۴ نکته کوتاه خلاصه کن:\n$allBullets",
                prefs,
              )
            changelogAiOutput = res.getOrElse { it.localizedMessage ?: "خلاصه کل تغییرات آماده نشد." }
            changelogAiLoading = false
          }
        },
        onPredictNextRelease = {
          changelogExpanded = true
          nextReleaseAiLoading = true
          scope.launch {
            val res =
              DualAiRepository.generateOneShot(
                "بر اساس تکامل نسخه‌های ۱ تا ${BuildConfig.VERSION_CODE} اپلیکیشن مجتمع معدنی و صنعتی چادرملو (معدن، فولادسازی، نیروگاه خورشیدی و سیکل ترکیبی، اسکنر QR و هوش مصنوعی دوگانه)، ۳ قابلیت کاربردی برای نسخه بعدی پیشنهاد بده.",
                prefs,
              )
            changelogAiOutput = res.getOrElse { it.localizedMessage ?: "پیش‌بینی نسخه بعدی آماده نشد." }
            nextReleaseAiLoading = false
          }
        },
        onSummarizeGroup = { groupIndex ->
          val group = ChangelogRepository.groupedTenByTen.firstOrNull { it.groupIndex == groupIndex } ?: return@AboutChangelogAccordion
          groupSummaryLoadingId = groupIndex
          scope.launch {
            val bullets = group.entries.joinToString("\n") { "${it.versionLabel}: ${it.headlineFa}" }
            val res =
              DualAiRepository.generateOneShot(
                "تغییرات زیر را در ۳ نکته مهندسی کوتاه خلاصه کن:\n$bullets",
                prefs,
              )
            changelogAiOutput = res.getOrElse { it.localizedMessage ?: "خلاصه این مجموعه آماده نشد." }
            groupSummaryLoadingId = -1
          }
        },
        onOpenFullGroupScreen = onOpenChangelogGroup,
        context = context,
        prefs = prefs,
      )

      AboutPrivacyAccordion(
        expanded = permissionsExpanded,
        onToggleExpand = { permissionsExpanded = !permissionsExpanded },
        aiLoading = privacyAiLoading,
        aiSummaryText = privacyAiOutput,
        onRunAiSummary = {
          permissionsExpanded = true
          privacyAiLoading = true
          scope.launch {
            val res =
              DualAiRepository.generateOneShot(
                "سیاست دسترسی‌های کم‌حجم و شفاف این اپلیکیشن (دوربین فقط برای اسکن بارکد، اینترنت برای AI و بروزرسانی گیتهاب، Photo Picker ایمن بدون دسترسی گالری و نبود هرگونه SDK تبلیغاتی) را در ۲ جمله مطمئن برای کاربر توضیح بده.",
                prefs,
              )
            privacyAiOutput = res.getOrElse { it.localizedMessage ?: "خلاصه حریم خصوصی آماده نشد." }
            privacyAiLoading = false
          }
        },
        context = context,
        prefs = prefs,
      )

      AboutConnectedDevicesAccordion(
        expanded = connectedDevicesExpanded,
        onToggleExpand = { connectedDevicesExpanded = !connectedDevicesExpanded },
        devices = connectedDevices,
        currentDeviceId = currentDeviceId,
        accountLabel = activeAccountLabel,
        isCloudSyncActive = FirebaseSyncRepository.currentUser() != null,
        refreshing = devicesRefreshing,
        onRefresh = {
          devicesRefreshing = true
          appViewModel.refreshConnectedDevices { err ->
            devicesRefreshing = false
            Toast.makeText(
              context,
              if (err == null) "اطلاعات دستگاه‌های متصل بروزرسانی شد" else err,
              Toast.LENGTH_SHORT,
            ).show()
          }
        },
        onRemoveDevice = { devId ->
          appViewModel.removeConnectedDevice(devId)
          Toast.makeText(context, "نشست دستگاه انتخاب‌شده حذف شد", Toast.LENGTH_SHORT).show()
        },
        onCopyValue = { label, value -> copyAboutText(context, label, value) },
      )

      AboutOfficialLinksSection(
        githubChecking = githubChecking,
        githubResult = githubResult,
        onCheckGithub = {
          githubChecking = true
          scope.launch {
            val status: GitHubReleaseStatus = GitHubReleaseChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
            githubResult = status.messageFa
            githubChecking = false
          }
        },
        onOpenUrl = { url -> openAboutUrl(context, url) },
        onCopyText = { label, value -> copyAboutText(context, label, value) },
        playUpdateController = playUpdateController,
      )
    }
  }

  if (showRulesDialog) {
    AboutRulesDialog(onDismiss = { showRulesDialog = false })
  }

  if (showFaqDialog) {
    AboutFaqDialog(onDismiss = { showFaqDialog = false })
  }
}

private fun openAboutUrl(context: Context, url: String) {
  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun copyAboutText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
}
