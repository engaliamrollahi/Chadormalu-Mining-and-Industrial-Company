package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.DualAiRepository
import com.example.data.ConnectedDevicesRepository
import com.example.data.FirebaseSyncRepository
import com.example.data.UserPreferencesState
import com.example.util.DeviceTelemetryHelper
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch

/**
 * شناسه‌های بخش‌های منتقل‌شده از صفحه درباره به منوی سه‌خطی
 */
object AppInfoSectionIds {
  const val THANKS = "thanks"
  const val SOURCES = "sources"
  const val FEATURES = "features"
  const val PRIVACY = "privacy"
  const val DEVICES = "devices"

  fun titleFor(sectionId: String): Pair<String, String> =
    when (sectionId) {
      THANKS -> "تشکر ویژه" to "سپاس از همراهی و حمایت همکاران گرامی"
      SOURCES -> "منابع علمی و فنی" to "مراجع استاندارد، مقالات و وب‌سایت‌های رسمی"
      FEATURES -> "ویژگی‌ها و امکانات برنامه" to "معرفی کامل ۲۳ قابلیت سوپر اپلیکیشن چادرملو"
      PRIVACY -> "دسترسی‌ها و حریم خصوصی" to "توضیح شفاف دسترسی‌های اندروید و امنیت اطلاعات"
      DEVICES -> "دستگاه های متصل" to "مدیریت نشست‌ها و مشخصات گوشی‌های متصل"
      else -> "اطلاعات برنامه" to "سوپر اپلیکیشن چادرملو"
    }
}

@Composable
fun AppInfoSectionsScreen(
  sectionId: String,
  prefs: UserPreferencesState,
  appViewModel: AppViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var expanded by rememberSaveable(sectionId) { mutableStateOf(true) }
  var featuresAiLoading by rememberSaveable { mutableStateOf(false) }
  var featuresAiOutput by rememberSaveable { mutableStateOf("") }
  var privacyAiLoading by rememberSaveable { mutableStateOf(false) }
  var privacyAiOutput by rememberSaveable { mutableStateOf("") }
  var devicesRefreshing by rememberSaveable { mutableStateOf(false) }

  val currentDeviceId = remember(context) { DeviceTelemetryHelper.resolveSafeDeviceIdAndSerial(context).first }
  val activeAccountKey =
    if (prefs.isGuestMode || prefs.personnelNationalCode.isBlank()) "guest" else prefs.personnelNationalCode
  val activeAccountLabel = if (prefs.isGuestMode) "بازدید کننده سازمانی" else prefs.userName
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

  LaunchedEffect(sectionId, activeAccountKey) {
    if (sectionId == AppInfoSectionIds.DEVICES) {
      devicesRefreshing = true
      appViewModel.refreshConnectedDevices {
        devicesRefreshing = false
      }
    }
  }

  fun copyValue(label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("app_info_section_screen_$sectionId"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 880.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (sectionId) {
        AppInfoSectionIds.THANKS -> AboutSpecialThanksCard()

        AppInfoSectionIds.SOURCES ->
          AboutSourcesAccordion(
            expanded = expanded,
            onToggleExpand = { expanded = !expanded },
          )

        AppInfoSectionIds.FEATURES ->
          AboutFeaturesAccordion(
            expanded = expanded,
            onToggleExpand = { expanded = !expanded },
            aiLoading = featuresAiLoading,
            aiSummaryText = featuresAiOutput,
            onRunAiSummary = {
              expanded = true
              featuresAiLoading = true
              scope.launch {
                val res =
                  DualAiRepository.generateOneShot(
                    "۲۳ قابلیت کلیدی سوپر اپلیکیشن صنعتی و نیروگاهی شرکت معدنی و صنعتی چادرملو (نسخه ۹۸.۰ شامل ۳ موتور گرافیکی OpenGL پیش‌فرض، Unity 2022–2026 با پروژه‌های مجزای unity_project و پوشه renders و Unreal Engine 4/5/6 در dlc/graphic_engine و اعمال زنده پروفایل‌های دانلودی، رفع App Check و نمایشگر توکن هوش مصنوعی، سبک کادر «شیشه‌ای» و «آبی کوییز»، منوی ۴×۷ بدون اسکرول، آموزش ۰ تا ۱۰۰ مبتدی، ارسال مستقیم ۳ فرمتی، آپدیت گوگل‌پلی/گیت‌هاب و ۲۰ منبع لینک‌دار) را در ۳ جمله جذاب و مهندسی خلاصه کن.",
                    prefs,
                  )
                featuresAiOutput = res.getOrElse { it.localizedMessage ?: "خلاصه هوشمند آماده نشد." }
                featuresAiLoading = false
              }
            },
            context = context,
            prefs = prefs,
          )

        AppInfoSectionIds.PRIVACY ->
          AboutPrivacyAccordion(
            expanded = expanded,
            onToggleExpand = { expanded = !expanded },
            aiLoading = privacyAiLoading,
            aiSummaryText = privacyAiOutput,
            onRunAiSummary = {
              expanded = true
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

        AppInfoSectionIds.DEVICES ->
          AboutConnectedDevicesAccordion(
            expanded = expanded,
            onToggleExpand = { expanded = !expanded },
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
            onCopyValue = { label, value -> copyValue(label, value) },
          )
      }
    }
  }
}
