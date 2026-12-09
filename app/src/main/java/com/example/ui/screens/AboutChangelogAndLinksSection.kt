package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ai.CloudTtsEngine
import com.example.data.UserPreferencesState
import com.example.model.ChangelogRepository
import com.example.ui.components.PlayDeltaUpdateCard
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.util.PlayInAppUpdateController

private data class PrivacyItemSpec(
  val title: String,
  val desc: String,
  val icon: ImageVector,
  val color: Color,
)

private val privacyItems =
  listOf(
    PrivacyItemSpec("حافظه و خروجی بسته نصب (Downloads / Import)", "صرفاً با انتخاب مستقیم کاربر برای ذخیره بسته APK / XAPK / AAB یا وارد کردن فایل فونت دلخواه استفاده می‌شود.", Icons.Rounded.Folder, Color(0xFFF59E0B)),
    PrivacyItemSpec("اینترنت و پایشگر وضعیت شبکه", "برای اتصال به سرویس‌های هوش مصنوعی، گوینده ابری، بررسی زنده GitHub Releases، پایشگر VPN و مرورگر سامانه‌ها.", Icons.Rounded.Public, Color(0xFF38BDF8)),
    PrivacyItemSpec("دوربین (CAMERA)", "فقط هنگام ورود به اسکنر زنده بارکد/QR تجهیزات فعال می‌شود و هیچ عکس یا ویدئویی ذخیره یا ارسال نمی‌گردد.", Icons.Rounded.CameraAlt, Color(0xFF94A3B8)),
    PrivacyItemSpec("انتخاب‌گر امن تصویر (Android Photo Picker)", "صرفاً برای انتخاب عکس پروفایل بدون درخواست دسترسی کامل به حافظه و سایر فایل‌های گالری.", Icons.Rounded.PhotoLibrary, Color(0xFF34D399)),
    PrivacyItemSpec("ورود گوگل و همگام‌سازی ابری اختیاری", "ورود رسمی Google (CredentialManager) برای ذخیره ابری پروفایل و دستاوردها در Cloud Firestore با کنترل کامل کاربر.", Icons.Rounded.VerifiedUser, Color(0xFF60A5FA)),
    PrivacyItemSpec("اطلاعات اختیاری سن، تاریخ تولد شمسی و جنسیت", "تنها جهت تنظیم لحن صمیمی فارسی خودمونی، خوش‌آمدگویی صوتی هوشمند و نمایش در کارنامه کاربری استفاده می‌شود.", Icons.Rounded.Person, Color(0xFFA78BFA)),
  )

@Composable
internal fun AboutChangelogAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  isEn: Boolean,
  aiSummaryLoading: Boolean,
  aiPredictionLoading: Boolean,
  groupSummaryLoadingId: Int,
  changelogAiOutput: String,
  onSummarizeAll: () -> Unit,
  onPredictNextRelease: () -> Unit,
  onSummarizeGroup: (Int) -> Unit,
  onOpenFullGroupScreen: (Int) -> Unit,
  context: Context,
  prefs: UserPreferencesState,
) {
  var sortNewestFirst by rememberSaveable { mutableStateOf(true) }
  var expandedGroupId by rememberSaveable { mutableStateOf<Int?>(null) }

  val groups =
    if (sortNewestFirst) ChangelogRepository.groupedTenByTen
    else ChangelogRepository.groupedTenByTen.reversed()

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_changelog"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Accordion Header
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFD97706).copy(alpha = 0.2f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.History, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("تغییرات اخیر (نسخه ۱ تا ${BuildConfig.VERSION_NAME})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(if (expanded) "تاریخچه کامل به‌روزرسانی‌ها با تاریخ • برای بستن لمس کنید" else "تاریخچه کامل به‌روزرسانی‌ها با تاریخ • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = Color(0xFFD97706).copy(alpha = 0.22f)) {
            Text("ن ${BuildConfig.VERSION_CODE}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onSummarizeAll,
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A3550),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8))
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))

          // 2 Global AI Buttons Side-by-Side (Exact match to Screenshot 1)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onSummarizeAll,
              enabled = !aiSummaryLoading,
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_summarize_all_changes_btn"),
            ) {
              if (aiSummaryLoading) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
              else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("AI • خلاصه کل تغییرات", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
              }
            }
            OutlinedButton(
              onClick = onPredictNextRelease,
              enabled = !aiPredictionLoading,
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.65f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_next_release_predict_btn"),
            ) {
              if (aiPredictionLoading) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
              else {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("AI • نسخه بعدی", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399), maxLines = 1)
              }
            }
          }

          if (changelogAiOutput.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = MapnaCyan.copy(alpha = 0.16f), border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(changelogAiOutput, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, changelogAiOutput, prefs) }, modifier = Modifier.size(30.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          // Group Label + Sort Order Pill
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("دسته‌بندی ۱۰ تایی (${groups.size} مجموعه):", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
            Surface(
              onClick = { sortNewestFirst = !sortNewestFirst },
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF162C46),
              border = BorderStroke(1.dp, Color(0xFF2B527A)),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.SwapVert, contentDescription = null, tint = Color(0xFF93C5FD), modifier = Modifier.size(14.dp))
                Text(
                  text = if (sortNewestFirst) "از ${BuildConfig.VERSION_CODE} به ۱" else "از ۱ به ${BuildConfig.VERSION_CODE}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                )
              }
            }
          }

          // 10-by-10 Grouped Changelog Cards (Matching Screenshot 1 & Screenshot 2 inline expansion!)
          groups.forEach { group ->
            val firstEntry = group.entries.firstOrNull()
            val lastEntry = group.entries.lastOrNull()
            val isGroupExpanded = expandedGroupId == group.groupIndex
            val dateRangeLabel =
              if (firstEntry != null && lastEntry != null && firstEntry.jalaliDate != lastEntry.jalaliDate) {
                "${lastEntry.jalaliDate} – ${firstEntry.jalaliDate}"
              } else {
                firstEntry?.jalaliDate ?: ""
              }

            Surface(
              shape = RoundedCornerShape(18.dp),
              color = Color(0xFF142740),
              border = BorderStroke(1.dp, Color(0xFF23476D)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header Row: Right Teal Range Pill, Middle Count Pill, Left Jalali Date Pill
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF0E6E66)) {
                    Text(
                      text = if (isEn) group.rangeTitleEn else group.rangeTitleFa.substringBefore(" ("),
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                  }
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF1B314D)) {
                      Text(
                        text = "${group.entries.size} نسخه",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF1B314D)) {
                      Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(dateRangeLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(13.dp))
                      }
                    }
                  }
                }

                Text(group.shortSummaryFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))

                // Bottom Action Buttons Row: Right AI Summarize, Left Full Details Toggle
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { onSummarizeGroup(group.groupIndex) },
                    enabled = groupSummaryLoadingId == -1,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("changelog_ai_sum_${group.groupIndex}"),
                  ) {
                    if (groupSummaryLoadingId == group.groupIndex) {
                      CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                      Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("هوش مصنوعی خلاصه", style = MaterialTheme.typography.labelSmall, color = Color(0xFF38BDF8))
                    }
                  }
                  OutlinedButton(
                    onClick = { expandedGroupId = if (isGroupExpanded) null else group.groupIndex },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF33577F)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("changelog_detail_${group.groupIndex}"),
                  ) {
                    Icon(if (isGroupExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("جزئیات کامل", style = MaterialTheme.typography.labelSmall, color = Color.White)
                  }
                }

                // Inline Expanded Release Cards (EXACT match to Screenshot 2!)
                AnimatedVisibility(visible = isGroupExpanded) {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    group.entries.forEach { release ->
                      val isLatest = release.versionNumber == BuildConfig.VERSION_CODE
                      Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF132C4A),
                        border = BorderStroke(1.dp, (if (isLatest) Color(0xFF14B8A6) else Color(0xFF28537E)).copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                              Surface(shape = RoundedCornerShape(10.dp), color = if (isLatest) Color(0xFF0E6E66) else Color(0xFF9B6515)) {
                                Text(
                                  text = "ن ${release.versionNumber}",
                                  style = MaterialTheme.typography.labelSmall,
                                  fontWeight = FontWeight.Bold,
                                  color = Color.White,
                                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                              }
                              Text(release.jalaliDate, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            }
                            Text(
                              text = release.headlineFa,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.Bold,
                              color = Color.White,
                              modifier = Modifier.weight(1f),
                            )
                          }
                          release.highlightsFa.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                          }
                        }
                      }
                    }
                    OutlinedButton(
                      onClick = { onOpenFullGroupScreen(group.groupIndex) },
                      shape = RoundedCornerShape(10.dp),
                      border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                      modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(5.dp))
                      Text("باز کردن صفحه مستقل این مجموعه (تاریخ شمسی و میلادی)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AboutPrivacyAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  aiLoading: Boolean,
  aiSummaryText: String,
  onRunAiSummary: () -> Unit,
  context: Context,
  prefs: UserPreferencesState,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, Color(0xFF234A6E)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_permissions"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF1D4ED8).copy(alpha = 0.25f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("دسترسی‌ها و حریم خصوصی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(if (expanded) "توضیح شفاف دسترسی‌ها • برای بستن لمس کنید" else "توضیح شفاف دسترسی‌ها • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF1A3550)) {
            Text("${privacyItems.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onRunAiSummary,
            shape = RoundedCornerShape(50),
            color = Color(0xFF1A3550),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8))
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("خلاصه حریم خصوصی با جمنای:", style = MaterialTheme.typography.labelMedium, color = Color(0xFFCBD5E1))
            Surface(
              onClick = { if (!aiLoading) onRunAiSummary() },
              shape = RoundedCornerShape(50),
              color = Color(0xFF132E4A),
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = Color(0xFF38BDF8))
                else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                Text("AI • خلاصه دسترسی‌ها", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }

          if (aiSummaryText.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = MapnaCyan.copy(alpha = 0.16f), border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(aiSummaryText, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, aiSummaryText, prefs) }, modifier = Modifier.size(30.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = MapnaCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          privacyItems.forEach { item ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(shape = RoundedCornerShape(10.dp), color = item.color.copy(alpha = 0.18f), border = BorderStroke(1.dp, item.color.copy(alpha = 0.35f)), modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(18.dp))
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(item.desc, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AboutOfficialLinksSection(
  githubChecking: Boolean,
  githubResult: String,
  onCheckGithub: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onCopyText: (String, String) -> Unit,
  playUpdateController: PlayInAppUpdateController? = null,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
      Text("لینک‌های رسمی، امتیاز و بروزرسانی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
    Text(
      text = "برای دریافت آخرین نسخه، ثبت امتیاز ستاره‌ای و بررسی آپدیت از پیوندهای رسمی زیر استفاده کنید:",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val stores =
      listOf(
        Triple("صفحه برنامه در گوگل پلی", "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}", Icons.Rounded.Shop to Color(0xFF34D399)),
        Triple("صفحه برنامه در کافه بازار", "https://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}", Icons.Rounded.Storefront to Color(0xFF10B981)),
        Triple("صفحه برنامه در مایکت", "https://myket.ir/app/${BuildConfig.APPLICATION_ID}", Icons.Rounded.Storefront to Color(0xFF38BDF8)),
        Triple("گیتهاب توسعه‌دهنده و بروزرسانی", "https://github.com/EngAliAmrollahi/ChadormaluApp", Icons.Rounded.Code to Color(0xFFE2E8F0)),
      )

    stores.forEach { (title, url, iconPair) ->
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0F2136),
        border = BorderStroke(1.dp, Color(0xFF234A6E)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = CircleShape, color = iconPair.second.copy(alpha = 0.16f), modifier = Modifier.size(40.dp)) {
              Box(contentAlignment = Alignment.Center) {
                Icon(iconPair.first, contentDescription = null, tint = iconPair.second, modifier = Modifier.size(21.dp))
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
              Text(url, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              SquareActionIconButton(Icons.AutoMirrored.Rounded.OpenInNew, "باز کردن $title") { onOpenUrl(url) }
              SquareActionIconButton(Icons.Rounded.ContentCopy, "کپی لینک $title") { onCopyText(title, url) }
            }
          }

          // RTL: First item on RIGHT (Check Updates), second item on LEFT (Rate & Review)
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = { onOpenUrl(url) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF0F353A), contentColor = Color(0xFF2DD4BF)),
              border = BorderStroke(1.dp, Color(0xFF14B8A6).copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("بررسی بروزرسانی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { onOpenUrl(url) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFF3A2711), contentColor = Color(0xFFFBBF24)),
              border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.65f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("ثبت نظر و امتیاز", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    if (playUpdateController != null) {
      PlayDeltaUpdateCard(controller = playUpdateController)
    }

    // Live GitHub Update Card (Green border matching Screenshot 1 bottom!)
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0E2C2C),
      border = BorderStroke(1.2.dp, Color(0xFF10B981).copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Code, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(20.dp))
            Text("بخش بروزرسانی گیت‌هاب", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
          }
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF065F46)) {
            Text("نسخه ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF6EE7B7), modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
          }
        }

        Text(
          text = githubResult.ifBlank { "برنامه آماده بررسی زنده مخزن گیتهاب است! نسخه فعلی: ${BuildConfig.VERSION_NAME}" },
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF6EE7B7),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = onCheckGithub,
            enabled = !githubChecking,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("github_live_update_btn"),
          ) {
            if (githubChecking) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            else {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("بررسی مجدد", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
          OutlinedButton(
            onClick = { onOpenUrl("https://github.com/EngAliAmrollahi/ChadormaluApp/releases") },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text("صفحه انتشار گیت‌هاب", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
          }
        }
      }
    }

    // Bottom Heart Footer
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF102B38),
      border = BorderStroke(1.dp, Color(0xFF1F5468)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("با آرزوی بهترین‌ها برای خانواده بزرگ چادرملو • علی امراللهی", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
      }
    }
  }
}
