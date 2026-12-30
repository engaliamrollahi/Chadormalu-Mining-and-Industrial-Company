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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontWeight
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
 * صفحه متمرکز «آپدیت و بروزرسانی» شامل تمام قابلیت‌های بروزرسانی، تاریخچه نسخه‌ها،
 * بررسی زنده گیت‌هاب، آپدیت گوگل‌پلی، لینک فروشگاه‌ها و دسترسی سریع به DLC Manager.
 */
@Composable
fun AppUpdatesScreen(
  prefs: UserPreferencesState,
  onOpenChangelogGroup: (Int) -> Unit,
  onOpenDlcManager: () -> Unit,
  playUpdateController: PlayInAppUpdateController? = null,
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
        subtitle = "نسخه فعلی: ${BuildConfig.VERSION_NAME} (کد ساخت ${BuildConfig.VERSION_CODE}) • بررسی زنده گیت‌هاب، فروشگاه‌ها و تغییرات",
        icon = Icons.Rounded.SystemUpdate,
        accentColor = IndustrialCyan,
      )

      // Quick DLC Manager shortcut for data/3D/voice updates
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = IndustrialCyan.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "بروزرسانی محتوای درون‌برنامه‌ای (DLC)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "آپدیت آزمون، کتابخانه، سورس سه‌بعدی و بسته‌های صوتی بدون نصب نسخه جدید",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.width(8.dp))
          Button(
            onClick = onOpenDlcManager,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("updates_open_dlc_manager_btn"),
          ) {
            Icon(Icons.Rounded.AutoAwesomeMotion, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("DLC Manager", style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      // All store links, Play In-App Update card, and GitHub live release checker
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

      // Full release changelog with AI summaries and 10-by-10 group links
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

      // Bottom padding spacer
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ChadormaluAmber.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "نکته: تمامی بخش‌های مربوط به آپدیت، فروشگاه‌ها و تاریخچه تغییرات در این صفحه متمرکز شده‌اند تا صفحه «درباره توسعه دهنده» خلوت و مرتب بماند.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(12.dp),
        )
      }
    }
  }
}
