package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.AppLanguage
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.components.Elevated3DBevelCard
import com.example.ui.components.SectionCrownHeader
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.EspressoCaramel
import com.example.ui.theme.MapnaCyan
import com.example.util.GitHubReleaseChecker
import com.example.util.GitHubReleaseStatus
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(
  prefs: UserPreferencesState,
  onOpenCompanyAbout: () -> Unit,
  onOpenChangelogGroup: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val isEn = prefs.language == AppLanguage.ENGLISH

  var changelogExpanded by rememberSaveable { mutableStateOf(true) }
  var permissionsExpanded by rememberSaveable { mutableStateOf(false) }

  var githubChecking by rememberSaveable { mutableStateOf(false) }
  var githubResult by rememberSaveable { mutableStateOf("") }

  var aiPredictionLoading by rememberSaveable { mutableStateOf(false) }
  var aiPredictionText by rememberSaveable { mutableStateOf("") }

  var groupSummaryLoadingId by rememberSaveable { mutableStateOf(-1) }
  var groupSummaryText by rememberSaveable { mutableStateOf("") }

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
      // Developer Hero Card
      Elevated3DBevelCard(accentColor = ChadormaluAmber, contentPadding = PaddingValues(18.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "سامانه چادرملو", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Surface(shape = CircleShape, color = ChadormaluAmber) {
              Text(
                text = "نسخه ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B1404),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }
          }

          Box(
            modifier =
              Modifier
                .size(92.dp)
                .clip(CircleShape)
                .border(2.5.dp, ChadormaluAmber, CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF1F3C54), Color(0xFF0E2030)))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Person, contentDescription = "علی امراللهی", tint = Color.White, modifier = Modifier.size(50.dp))
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("علی امراللهی", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Icon(Icons.Rounded.Verified, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(20.dp))
          }

          Text(
            text = "طراح و توسعه‌دهنده اندروید • همراه هوشمند مجتمع معدنی و صنعتی چادرملو",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )

          AboutQuickLinkRow("تلگرام سازنده", "@EngAliAmr", Icons.Rounded.Send, Color(0xFF29B6F6), { openUrl(context, "https://t.me/EngAliAmr") }, { copyText(context, "تلگرام", "@EngAliAmr") }, "about_telegram_card")
          AboutQuickLinkRow("وب‌سایت رسمی", "engaliamrollahi.github.io", Icons.Rounded.Public, EmeraldEco, { openUrl(context, "https://engaliamrollahi.github.io") }, { copyText(context, "وب‌سایت", "https://engaliamrollahi.github.io") }, "about_dev_website_card")

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = {
                val shareText = "اپلیکیشن شرکت معدنی و صنعتی چادرملو (نسخه ${BuildConfig.VERSION_NAME}) — طراحی توسط علی امراللهی"
                val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
                runCatching { context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری برنامه")) }
              },
              colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF1B1404)),
              modifier = Modifier.weight(1f).testTag("about_share_button"),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(Modifier.width(4.dp))
              Text("اشتراک برنامه", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(onClick = onOpenCompanyAbout, modifier = Modifier.weight(1f).testTag("about_company_shortcut_button")) {
              Text("درباره شرکت چادرملو", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Side-by-Side CafeTea Support Card + Developer Showcase Card
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // CafeTea Card
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = EspressoCaramel.copy(alpha = 0.22f),
          border = BorderStroke(1.5.dp, EspressoCaramel),
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(20.dp))
              .clickable { openUrl(context, "https://coffeete.ir/EngAliAmrollahi") },
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Coffee, contentDescription = "حمایت کافه‌تی", tint = Color(0xFFFDE6C4), modifier = Modifier.size(28.dp))
            Text("یک فنجان چای یا قهوه مهمونم کن ☕", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("حمایت معنوی و ارتباط مستقیم با سازنده برای توسعه نسخه‌های آینده", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }

        // Developer Showcase Card
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MapnaCyan.copy(alpha = 0.14f),
          border = BorderStroke(1.5.dp, MapnaCyan.copy(alpha = 0.65f)),
          modifier =
            Modifier
              .weight(1f)
              .clip(RoundedCornerShape(20.dp))
              .clickable { openUrl(context, "https://github.com/EngAliAmrollahi") },
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Apps, contentDescription = "ساخته شده توسط من", tint = MapnaCyan, modifier = Modifier.size(28.dp))
            Text("پروژه‌ها و برنامه‌های ساخته شده", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("مشاهده سایر ابزارهای مهندسی، هوش مصنوعی و صنعتی توسعه‌یافته در گیتهاب", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      // 10-by-10 Grouped Changelog + AI Summary + AI Next-Release Prediction
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth().testTag("accordion_changelog"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().clickable { changelogExpanded = !changelogExpanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.History, contentDescription = null, tint = ChadormaluAmber)
              Column {
                Text("تاریخچه نسخه‌ها (گروه‌بندی ۱۰تایی ۱ تا ۲۷)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("خلاصه‌سازی با AI + جزئیات کامل با تاریخ شمسی و میلادی", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Icon(if (changelogExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null)
          }

          AnimatedVisibility(visible = changelogExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
              ChangelogRepository.groupedTenByTen.forEach { group ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isEn) group.rangeTitleEn else group.rangeTitleFa, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(group.shortSummaryFa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      OutlinedButton(
                        onClick = {
                          groupSummaryLoadingId = group.groupIndex
                          scope.launch {
                            val bullets = group.entries.joinToString("\n") { "${it.versionLabel}: ${it.headlineFa}" }
                            val res = DualAiRepository.generateOneShot("تغییرات زیر را در ۳ نکته مهندسی کوتاه خلاصه کن:\n$bullets", prefs)
                            groupSummaryText = res.getOrElse { it.localizedMessage ?: "خلاصه آماده نشد" }
                            groupSummaryLoadingId = -1
                          }
                        },
                        enabled = groupSummaryLoadingId == -1,
                        modifier = Modifier.weight(1f).testTag("changelog_ai_sum_${group.groupIndex}"),
                      ) {
                        if (groupSummaryLoadingId == group.groupIndex) {
                          CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                          Spacer(Modifier.width(4.dp))
                          Text("هوش مصنوعی خلاصه", style = MaterialTheme.typography.labelSmall)
                        }
                      }
                      Button(
                        onClick = { onOpenChangelogGroup(group.groupIndex) },
                        modifier = Modifier.weight(1f).testTag("changelog_detail_${group.groupIndex}"),
                      ) {
                        Text("جزئیات کامل (${group.entries.size})", style = MaterialTheme.typography.labelSmall)
                      }
                    }
                  }
                }
              }

              if (groupSummaryText.isNotBlank()) {
                Surface(shape = RoundedCornerShape(14.dp), color = MapnaCyan.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                  Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(groupSummaryText, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { CloudTtsEngine.speak(context, groupSummaryText, prefs) }, modifier = Modifier.size(28.dp)) {
                      Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی خلاصه", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                    }
                  }
                }
              }

              // AI Next Release Prediction Card
              Elevated3DBevelCard(accentColor = MapnaCyan, contentPadding = PaddingValues(12.dp)) {
                Text("پیش‌بینی هوشمند نسخه آینده (AI Roadmap)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MapnaCyan)
                Button(
                  onClick = {
                    aiPredictionLoading = true
                    scope.launch {
                      val res = DualAiRepository.generateOneShot("بر اساس روند نسخه‌های ۲۵ تا ۲۷ اپلیکیشن صنعتی و نیروگاهی چادرملو، ۳ قابلیت خلاقانه برای نسخه ۲۸ پیش‌بینی و پیشنهاد کن.", prefs)
                      aiPredictionText = res.getOrElse { it.localizedMessage ?: "پیش‌بینی در دسترس نیست" }
                      aiPredictionLoading = false
                    }
                  },
                  enabled = !aiPredictionLoading,
                  modifier = Modifier.fillMaxWidth().testTag("ai_next_release_predict_btn"),
                ) {
                  if (aiPredictionLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                  else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("پیش‌بینی امکانات نسخه ۲۸ با هوش مصنوعی")
                  }
                }
                if (aiPredictionText.isNotBlank()) {
                  Text(aiPredictionText, style = MaterialTheme.typography.bodySmall)
                }
              }
            }
          }
        }
      }

      // Live GitHub Releases Checker + Store Cards (Rate & Review on the LEFT of Check Updates)
      SectionCrownHeader(title = "فروشگاه‌ها، امتیاز و بروزرسانی زنده", icon = Icons.Rounded.Language, accentColor = EmeraldEco)
      Elevated3DBevelCard(accentColor = EmeraldEco, contentPadding = PaddingValues(14.dp)) {
        // GitHub live API check card
        Button(
          onClick = {
            githubChecking = true
            scope.launch {
              val status: GitHubReleaseStatus = GitHubReleaseChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
              githubResult = status.messageFa
              githubChecking = false
            }
          },
          enabled = !githubChecking,
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco),
          modifier = Modifier.fillMaxWidth().testTag("github_live_update_btn"),
        ) {
          if (githubChecking) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
          else {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("بررسی زنده آخرین انتشار از GitHub Releases")
          }
        }
        if (githubResult.isNotBlank()) {
          Text(githubResult, style = MaterialTheme.typography.bodySmall, color = EmeraldEco, fontWeight = FontWeight.Medium)
        }

        val stores =
          listOf(
            Triple("گوگل پلی (Google Play)", "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}", Icons.Rounded.Shop),
            Triple("کافه بازار (CafeBazaar)", "https://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}", Icons.Rounded.Storefront),
            Triple("مایکت (Myket)", "https://myket.ir/app/${BuildConfig.APPLICATION_ID}", Icons.Rounded.Storefront),
            Triple("گیتهاب (GitHub)", "https://github.com/EngAliAmrollahi", Icons.Rounded.Code),
          )
        stores.forEach { (storeTitle, url, icon) ->
          StoreUpdateAndRateCard(
            title = storeTitle,
            url = url,
            icon = icon,
            isRtl = !isEn,
            context = context,
          )
        }
      }

      // Transparent Permissions & Privacy Accordion
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth().clickable { permissionsExpanded = !permissionsExpanded }.testTag("accordion_permissions"),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = MapnaCyan)
              Text("دسترسی‌های شفاف و حریم خصوصی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Icon(if (permissionsExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null)
          }
          AnimatedVisibility(visible = permissionsExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
              Text("• دوربین (CAMERA): صرفاً هنگام اسکن بارکد/QR تجهیزات فعال می‌شود و هیچ تصویری ذخیره نمی‌گردد.", style = MaterialTheme.typography.bodySmall)
              Text("• اینترنت و شبکه: برای اتصال سرویس‌های AI، پایش زنده VPN، Cloud TTS و همگام‌سازی ابری اختیاری.", style = MaterialTheme.typography.bodySmall)
              Text("• هیچ دسترسی حساسی به پیامک، مخاطبین یا حافظه عمومی درخواست نمی‌شود؛ عکس پروفایل با Photo Picker ایمن اندروید انتخاب می‌گردد.", style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF3B2818).copy(alpha = 0.7f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("ساخته‌شده با عشق برای صنعت ایران • علی امراللهی", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFDE6C4))
        }
      }
    }
  }
}

@Composable
private fun StoreUpdateAndRateCard(
  title: String,
  url: String,
  icon: ImageVector,
  isRtl: Boolean,
  context: Context,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = null, tint = EmeraldEco)
        Column(modifier = Modifier.weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
      // In RTL, first item is on the RIGHT and second item is on the LEFT -> Rate & Review sits to the LEFT of Check Updates
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isRtl) {
          OutlinedButton(
            onClick = { openUrl(context, url) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("بررسی بروزرسانی", style = MaterialTheme.typography.labelSmall)
          }
          Button(
            onClick = { openUrl(context, url) },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF1A1203)),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("ثبت نظر و امتیاز", style = MaterialTheme.typography.labelSmall)
          }
        } else {
          Button(
            onClick = { openUrl(context, url) },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ChadormaluAmber, contentColor = Color(0xFF1A1203)),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Rate & Review", style = MaterialTheme.typography.labelSmall)
          }
          OutlinedButton(
            onClick = { openUrl(context, url) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Check Updates", style = MaterialTheme.typography.labelSmall)
          }
        }
      }
    }
  }
}

@Composable
private fun AboutQuickLinkRow(
  title: String,
  value: String,
  icon: ImageVector,
  tint: Color,
  onOpen: () -> Unit,
  onCopy: () -> Unit,
  tag: String,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag(tag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Column {
          Text(title, style = MaterialTheme.typography.labelSmall, color = tint)
          Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
      }
      Row {
        IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی $title", modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = onOpen, modifier = Modifier.size(34.dp)) {
          Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "باز کردن $title", modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

private fun openUrl(context: Context, url: String) {
  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private fun copyText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
}
