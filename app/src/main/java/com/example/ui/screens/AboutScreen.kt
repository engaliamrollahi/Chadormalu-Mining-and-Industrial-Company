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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.theme.ChadormaluAmber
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
  var showCoinShowcaseDialog by rememberSaveable { mutableStateOf(false) }
  var showRulesDialog by rememberSaveable { mutableStateOf(false) }
  var showGiftCodeDialog by rememberSaveable { mutableStateOf(false) }
  var showFaqDialog by rememberSaveable { mutableStateOf(false) }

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
        onOpenCoinShowcase = { showCoinShowcaseDialog = true },
        onOpenUrl = { url -> openAboutUrl(context, url) },
        onCopyText = { label, value -> copyAboutText(context, label, value) },
      )

      AboutQuickActionRow(
        onOpenRules = { showRulesDialog = true },
        onOpenGiftCode = { showGiftCodeDialog = true },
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
                "۱۶ قابلیت کلیدی سوپر اپلیکیشن صنعتی و نیروگاهی شرکت معدنی و صنعتی چادرملو (از معدن ساغند تا نیروگاه خورشیدی و سیکل ترکیبی سرو، آکادمی ۱۹ دوره PDF و ۲۲ کتابچه مرجع، درختواره کاشی تجهیزات با کد CH/KKS، واژه‌نامه ۱۳۵ اصطلاحی، اسکنر QR و استودیوی AI دوگانه) را در ۳ جمله جذاب و مهندسی خلاصه کن.",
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

  if (showCoinShowcaseDialog) {
    DailyCoinShowcaseDialog(
      prefs = prefs,
      onClaimTier = { tierKey, amount ->
        appViewModel.claimDailyCoinPack(tierKey, amount) { ok ->
          val msg =
            if (ok) "تبریک! +$amount سکه به حساب شما اضافه شد."
            else "این بسته امروز قبلاً دریافت شده است."
          Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
      },
      onDismiss = { showCoinShowcaseDialog = false },
    )
  }

  if (showRulesDialog) {
    AboutRulesDialog(onDismiss = { showRulesDialog = false })
  }

  if (showGiftCodeDialog) {
    AboutGiftCodeDialog(
      prefs = prefs,
      onRedeem = { code, cb -> appViewModel.redeemGiftCode(code, cb) },
      onDismiss = { showGiftCodeDialog = false },
    )
  }

  if (showFaqDialog) {
    AboutFaqDialog(onDismiss = { showFaqDialog = false })
  }
}

private data class DailyCoinPackSpec(
  val tierKey: String,
  val title: String,
  val subtitle: String,
  val rewardCoins: Int,
  val accent: Color,
)

@Composable
private fun DailyCoinShowcaseDialog(
  prefs: UserPreferencesState,
  onClaimTier: (String, Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
  val claimedToday = if (prefs.dailyClaimedCoinDay == todayKey) prefs.dailyClaimedCoinTiers else emptySet()

  val packs =
    listOf(
      DailyCoinPackSpec("bronze", "بسته برنزی مهندسی", "پاداش ورود روزانه به بخش درباره", 15, Color(0xFFD97706)),
      DailyCoinPackSpec("silver", "بسته نقره‌ای پربازده", "هدیه ویژه همراهان نیروگاه و معدن", 50, Color(0xFF38BDF8)),
      DailyCoinPackSpec("gold", "بسته طلایی چادرملو", "پاداش ویژه روزانه برای آزمون و هوش مصنوعی", 100, Color(0xFFFBBF24)),
    )

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF0F2136),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFCBD5E1),
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = ChadormaluAmber)
          Text("ویترین سکه روزانه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Surface(shape = CircleShape, color = ChadormaluAmber.copy(alpha = 0.2f)) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
            Text("${prefs.coins}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
          }
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "هر روز می‌توانید هر سه بسته سکه حمایتی زیر را رایگان دریافت کنید (بازنشانی خودکار هر روز در ساعت ۲۴):",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF94A3B8),
        )
        packs.forEach { pack ->
          val isClaimed = pack.tierKey in claimedToday
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF152A44),
            border = BorderStroke(1.dp, (if (isClaimed) Color(0xFF10B981) else pack.accent).copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(pack.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(pack.subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
              }
              Spacer(Modifier.width(8.dp))
              if (isClaimed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = "دریافت شده", tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                  Text("دریافت شد", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                }
              } else {
                Button(
                  onClick = { onClaimTier(pack.tierKey, pack.rewardCoins) },
                  colors = ButtonDefaults.buttonColors(containerColor = pack.accent, contentColor = Color(0xFF0F172A)),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("claim_coin_${pack.tierKey}"),
                ) {
                  Text("+${pack.rewardCoins} سکه", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("بستن", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold)
      }
    },
  )
}

private fun openAboutUrl(context: Context, url: String) {
  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun copyAboutText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
}
