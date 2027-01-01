package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.IndustrialCyan
import com.example.util.GitHubReleaseChecker
import com.example.util.GitHubReleaseStatus
import com.example.util.PlayInAppUpdateController
import kotlinx.coroutines.launch

/**
 * صفحه متمرکز «آپدیت و بروزرسانی» شامل فقط دو مرجع رسمی گوگل‌پلی و گیت‌هاب
 * (ادغام‌شده با بررسی زنده گیت‌هاب و آپدیت تفاضلی گوگل‌پلی).
 */
@Composable
fun AppUpdatesScreen(
  playUpdateController: PlayInAppUpdateController? = null,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var githubChecking by rememberSaveable { mutableStateOf(false) }
  var githubResult by rememberSaveable { mutableStateOf("") }

  fun openUrl(url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
  }

  fun copyText(label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("app_updates_screen"),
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
      SectionCrownHeader(
        title = "مرکز آپدیت و بروزرسانی برنامه",
        subtitle = "نسخه فعلی: ${BuildConfig.VERSION_NAME} (کد ساخت ${BuildConfig.VERSION_CODE}) • گوگل‌پلی و گیت‌هاب",
        icon = Icons.Rounded.SystemUpdate,
        accentColor = IndustrialCyan,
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
        onOpenUrl = { url -> openUrl(url) },
        onCopyText = { label, value -> copyText(label, value) },
        playUpdateController = playUpdateController,
      )
    }
  }
}

/**
 * صفحه مستقل «تغییرات اخیر» (منتقل‌شده به منوی اصلی برنامه).
 */
@Composable
fun RecentChangesScreen(
  prefs: UserPreferencesState,
  onOpenChangelogGroup: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH

  var changelogExpanded by rememberSaveable { mutableStateOf(true) }
  var changelogAiLoading by rememberSaveable { mutableStateOf(false) }
  var nextReleaseAiLoading by rememberSaveable { mutableStateOf(false) }
  var groupSummaryLoadingId by rememberSaveable { mutableIntStateOf(-1) }
  var changelogAiOutput by rememberSaveable { mutableStateOf("") }

  Box(
    modifier = modifier.fillMaxSize().testTag("recent_changes_screen"),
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
      SectionCrownHeader(
        title = "تغییرات اخیر (نسخه ۱ تا ${BuildConfig.VERSION_NAME})",
        subtitle = "تاریخچه کامل نسخه‌های برنامه با تقویم شمسی و میلادی",
        icon = Icons.Rounded.History,
        accentColor = ChadormaluAmber,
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
            val allBullets =
              ChangelogRepository.allReleases.take(12).joinToString("\n") { "ن ${it.versionNumber}: ${it.headlineFa}" }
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
                "بر اساس تکامل نسخه‌های ۱ تا ${BuildConfig.VERSION_CODE} اپلیکیشن مجتمع معدنی و صنعتی چادرملو، ۳ قابلیت کاربردی برای نسخه بعدی پیشنهاد بده.",
                prefs,
              )
            changelogAiOutput = res.getOrElse { it.localizedMessage ?: "پیش‌بینی نسخه بعدی آماده نشد." }
            nextReleaseAiLoading = false
          }
        },
        onSummarizeGroup = { groupIndex ->
          val group =
            ChangelogRepository.groupedTenByTen.firstOrNull { it.groupIndex == groupIndex } ?: return@AboutChangelogAccordion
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
    }
  }
}
