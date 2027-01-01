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
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.adaptiveColor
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

  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val cardBorder = visual.resolvedCardBorder(Color(0xFFD97706))
  val subCardBg = adaptiveColor(Color(0xFF142740), Color(0xFFF8FAFC))
  val subCardBorder = adaptiveColor(Color(0xFF23476D), Color(0xFFCBD5E1))
  val innerCardBg = adaptiveColor(Color(0xFF132C4A), Color.White)
  val pillBg = adaptiveColor(Color(0xFF1B314D), Color(0xFFE2E8F0))
  val aiPillBg = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE))
  val aiPillText = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7))
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val subBodyInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF334155))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val dividerColor = adaptiveColor(Color(0xFF234A6E).copy(alpha = 0.5f), Color(0xFFE2E8F0))
  val amberText = adaptiveColor(Color(0xFFFBBF24), Color(0xFFB45309))
  val greenText = adaptiveColor(Color(0xFF34D399), Color(0xFF047857))
  val linkBlue = adaptiveColor(Color(0xFF93C5FD), Color(0xFF1D4ED8))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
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
          Surface(shape = RoundedCornerShape(12.dp), color = adaptiveColor(Color(0xFFD97706).copy(alpha = 0.2f), Color(0xFFFEF3C7)), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.History, contentDescription = null, tint = adaptiveColor(Color(0xFFF59E0B), Color(0xFFD97706)), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("تغییرات اخیر (نسخه ۱ تا ${BuildConfig.VERSION_NAME})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(if (expanded) "تاریخچه کامل به‌روزرسانی‌ها با تاریخ • برای بستن لمس کنید" else "تاریخچه کامل به‌روزرسانی‌ها با تاریخ • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = mutedInk)
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = adaptiveColor(Color(0xFFD97706).copy(alpha = 0.22f), Color(0xFFFEF3C7))) {
            Text("ن ${BuildConfig.VERSION_CODE}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = amberText, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onSummarizeAll,
            shape = RoundedCornerShape(50),
            color = aiPillBg,
            border = BorderStroke(1.dp, aiPillText.copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiPillText, modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk)
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = dividerColor)

          // 2 Global AI Buttons Side-by-Side
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onSummarizeAll,
              enabled = !aiSummaryLoading,
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, aiPillText.copy(alpha = 0.65f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ai_summarize_all_changes_btn"),
            ) {
              if (aiSummaryLoading) CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
              else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiPillText, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("AI • خلاصه کل تغییرات", style = MaterialTheme.typography.labelSmall, color = titleInk, maxLines = 1)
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
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = greenText, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("AI • نسخه بعدی", style = MaterialTheme.typography.labelSmall, color = greenText, maxLines = 1)
              }
            }
          }

          if (changelogAiOutput.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = IndustrialCyan.copy(alpha = 0.14f), border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(changelogAiOutput, style = MaterialTheme.typography.bodySmall, color = titleInk, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, changelogAiOutput, prefs) }, modifier = Modifier.size(30.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          // Group Label + Sort Order Pill
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("دسته‌بندی ۱۰ تایی (${groups.size} مجموعه):", style = MaterialTheme.typography.labelMedium, color = mutedInk)
            Surface(
              onClick = { sortNewestFirst = !sortNewestFirst },
              shape = RoundedCornerShape(10.dp),
              color = adaptiveColor(Color(0xFF162C46), Color(0xFFF1F5F9)),
              border = BorderStroke(1.dp, adaptiveColor(Color(0xFF2B527A), Color(0xFFCBD5E1))),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.SwapVert, contentDescription = null, tint = linkBlue, modifier = Modifier.size(14.dp))
                Text(
                  text = if (sortNewestFirst) "از ${BuildConfig.VERSION_CODE} به ۱" else "از ۱ به ${BuildConfig.VERSION_CODE}",
                  style = MaterialTheme.typography.labelSmall,
                  color = titleInk,
                )
              }
            }
          }

          // 10-by-10 Grouped Changelog Cards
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
              color = subCardBg,
              border = BorderStroke(1.dp, subCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    Surface(shape = RoundedCornerShape(10.dp), color = pillBg) {
                      Text(
                        text = "${group.entries.size} نسخه",
                        style = MaterialTheme.typography.labelSmall,
                        color = subBodyInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = pillBg) {
                      Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(dateRangeLabel, style = MaterialTheme.typography.labelSmall, color = subBodyInk)
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = mutedInk, modifier = Modifier.size(13.dp))
                      }
                    }
                  }
                }

                Text(group.shortSummaryFa, style = MaterialTheme.typography.bodySmall, color = bodyInk)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { onSummarizeGroup(group.groupIndex) },
                    enabled = groupSummaryLoadingId == -1,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, aiPillText.copy(alpha = 0.55f)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("changelog_ai_sum_${group.groupIndex}"),
                  ) {
                    if (groupSummaryLoadingId == group.groupIndex) {
                      CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                      Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiPillText, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("هوش مصنوعی خلاصه", style = MaterialTheme.typography.labelSmall, color = aiPillText)
                    }
                  }
                  OutlinedButton(
                    onClick = { expandedGroupId = if (isGroupExpanded) null else group.groupIndex },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, adaptiveColor(Color(0xFF33577F), Color(0xFFCBD5E1))),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("changelog_detail_${group.groupIndex}"),
                  ) {
                    Icon(if (isGroupExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("جزئیات کامل", style = MaterialTheme.typography.labelSmall, color = titleInk)
                  }
                }

                AnimatedVisibility(visible = isGroupExpanded) {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    group.entries.forEach { release ->
                      val isLatest = release.versionNumber == BuildConfig.VERSION_CODE
                      Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = innerCardBg,
                        border = BorderStroke(1.dp, (if (isLatest) Color(0xFF14B8A6) else adaptiveColor(Color(0xFF28537E), Color(0xFFCBD5E1))).copy(alpha = 0.7f)),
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
                              Text(release.jalaliDate, style = MaterialTheme.typography.labelSmall, color = mutedInk)
                            }
                            Text(
                              text = release.headlineFa,
                              style = MaterialTheme.typography.titleSmall,
                              fontWeight = FontWeight.Bold,
                              color = titleInk,
                              modifier = Modifier.weight(1f),
                            )
                          }
                          release.highlightsFa.forEach { bullet ->
                            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = subBodyInk)
                          }
                        }
                      }
                    }
                    OutlinedButton(
                      onClick = { onOpenFullGroupScreen(group.groupIndex) },
                      shape = RoundedCornerShape(10.dp),
                      border = BorderStroke(1.dp, aiPillText.copy(alpha = 0.45f)),
                      modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = aiPillText, modifier = Modifier.size(15.dp))
                      Spacer(Modifier.width(5.dp))
                      Text("باز کردن صفحه مستقل این مجموعه (تاریخ شمسی و میلادی)", style = MaterialTheme.typography.labelSmall, color = linkBlue)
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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val cardBorder = visual.resolvedCardBorder(Color(0xFF38BDF8))
  val pillBg = adaptiveColor(Color(0xFF1A3550), Color(0xFFE0F2FE))
  val aiAccent = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7))
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val countInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF0369A1))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(1.dp, cardBorder),
    modifier = Modifier.fillMaxWidth().testTag("accordion_permissions"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = adaptiveColor(Color(0xFF1D4ED8).copy(alpha = 0.25f), Color(0xFFDBEAFE)), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Security, contentDescription = null, tint = adaptiveColor(Color(0xFF60A5FA), Color(0xFF1D4ED8)), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("دسترسی‌ها و حریم خصوصی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(if (expanded) "توضیح شفاف دسترسی‌ها • برای بستن لمس کنید" else "توضیح شفاف دسترسی‌ها • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = mutedInk)
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = pillBg) {
            Text("${privacyItems.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = countInk, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Surface(
            onClick = onRunAiSummary,
            shape = RoundedCornerShape(50),
            color = pillBg,
            border = BorderStroke(1.dp, aiAccent.copy(alpha = 0.65f)),
          ) {
            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiAccent, modifier = Modifier.size(13.dp))
              Text("AI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
            }
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk)
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = cardBorder.copy(alpha = 0.6f))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("خلاصه حریم خصوصی با جمنای:", style = MaterialTheme.typography.labelMedium, color = bodyInk)
            Surface(
              onClick = { if (!aiLoading) onRunAiSummary() },
              shape = RoundedCornerShape(50),
              color = adaptiveColor(Color(0xFF132E4A), Color(0xFFE0F2FE)),
              border = BorderStroke(1.dp, aiAccent.copy(alpha = 0.65f)),
            ) {
              Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (aiLoading) CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp, color = aiAccent)
                else Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiAccent, modifier = Modifier.size(14.dp))
                Text("AI • خلاصه دسترسی‌ها", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
              }
            }
          }

          if (aiSummaryText.isNotBlank()) {
            Surface(shape = RoundedCornerShape(14.dp), color = IndustrialCyan.copy(alpha = 0.14f), border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
              Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Text(aiSummaryText, style = MaterialTheme.typography.bodySmall, color = titleInk, modifier = Modifier.weight(1f))
                IconButton(onClick = { CloudTtsEngine.speak(context, aiSummaryText, prefs) }, modifier = Modifier.size(30.dp)) {
                  Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "پخش صوتی", tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                }
              }
            }
          }

          privacyItems.forEach { item ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(shape = RoundedCornerShape(10.dp), color = item.color.copy(alpha = 0.16f), border = BorderStroke(1.dp, item.color.copy(alpha = 0.35f)), modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(18.dp))
                }
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = titleInk)
                Text(item.desc, style = MaterialTheme.typography.bodySmall, color = mutedInk)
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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val cardBorder = visual.resolvedCardBorder(IndustrialCyan)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val amberBtnBg = adaptiveColor(Color(0xFF3A2711), Color(0xFFFEF3C7))
  val amberBtnInk = adaptiveColor(Color(0xFFFBBF24), Color(0xFFB45309))
  val githubBadgeBg = adaptiveColor(Color(0xFF065F46), Color(0xFFD1FAE5))
  val githubInk = adaptiveColor(Color(0xFF6EE7B7), Color(0xFF047857))
  val playStoreUrl = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
  val githubRepoUrl = "https://github.com/EngAliAmrollahi/ChadormaluApp"
  val githubReleasesUrl = "$githubRepoUrl/releases"

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(Icons.Rounded.Public, contentDescription = null, tint = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7)), modifier = Modifier.size(20.dp))
      Text("منابع رسمی دریافت و بروزرسانی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = titleInk)
    }
    Text(
      text = "بروزرسانی و امتیازدهی از دو مرجع رسمی گوگل‌پلی و گیت‌هاب در کارت‌های یکپارچه زیر:",
      style = MaterialTheme.typography.bodySmall,
      color = mutedInk,
    )

    // Unified Google Play Card (store link + copy + rate + delta in-app update checker)
    Surface(
      shape = RoundedCornerShape(visual.cornerRadius),
      color = cardBg,
      border = BorderStroke(1.2.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
      modifier = Modifier.fillMaxWidth().testTag("unified_google_play_card"),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(shape = CircleShape, color = Color(0xFF10B981).copy(alpha = 0.16f), modifier = Modifier.size(42.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Shop, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(22.dp))
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text("گوگل پلی (Google Play)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(playStoreUrl, style = MaterialTheme.typography.labelSmall, color = mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SquareActionIconButton(Icons.AutoMirrored.Rounded.OpenInNew, "باز کردن گوگل پلی") { onOpenUrl(playStoreUrl) }
            SquareActionIconButton(Icons.Rounded.ContentCopy, "کپی لینک گوگل پلی") { onCopyText("گوگل پلی", playStoreUrl) }
          }
        }

        if (playUpdateController != null) {
          HorizontalDivider(color = cardBorder.copy(alpha = 0.45f))
          PlayDeltaUpdateCard(controller = playUpdateController, embedded = true)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { onOpenUrl(playStoreUrl) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("صفحه گوگل پلی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = titleInk)
          }
          OutlinedButton(
            onClick = { onOpenUrl(playStoreUrl) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = amberBtnBg, contentColor = amberBtnInk),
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

    // Unified GitHub Card (repo link + copy + live release checker + releases link)
    Surface(
      shape = RoundedCornerShape(visual.cornerRadius),
      color = cardBg,
      border = BorderStroke(1.2.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
      modifier = Modifier.fillMaxWidth().testTag("unified_github_card"),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Surface(shape = CircleShape, color = Color(0xFF38BDF8).copy(alpha = 0.16f), modifier = Modifier.size(42.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.Code, contentDescription = null, tint = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0284C7)), modifier = Modifier.size(22.dp))
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("گیت‌هاب (GitHub)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
              Surface(shape = RoundedCornerShape(50), color = githubBadgeBg) {
                Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = githubInk, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
              }
            }
            Text(githubRepoUrl, style = MaterialTheme.typography.labelSmall, color = mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SquareActionIconButton(Icons.AutoMirrored.Rounded.OpenInNew, "باز کردن گیت‌هاب") { onOpenUrl(githubRepoUrl) }
            SquareActionIconButton(Icons.Rounded.ContentCopy, "کپی لینک گیت‌هاب") { onCopyText("گیت‌هاب", githubRepoUrl) }
          }
        }

        HorizontalDivider(color = cardBorder.copy(alpha = 0.45f))

        Text(
          text = githubResult.ifBlank { "آماده بررسی زنده آخرین انتشار در گیت‌هاب (نسخه فعلی: ${BuildConfig.VERSION_NAME})" },
          style = MaterialTheme.typography.bodySmall,
          color = if (githubResult.isNotBlank()) githubInk else mutedInk,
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
              Text("بررسی آپدیت زنده", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
          OutlinedButton(
            onClick = { onOpenUrl(githubReleasesUrl) },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, githubInk.copy(alpha = 0.55f)),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = titleInk, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text("صفحه انتشارها", style = MaterialTheme.typography.labelSmall, color = titleInk, maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
internal fun AboutDeveloperFooter() {
  val footerBg = adaptiveColor(Color(0xFF102B38), Color(0xFFF1F5F9))
  val footerBorder = adaptiveColor(Color(0xFF1F5468), Color(0xFFCBD5E1))
  val footerInk = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B))

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = footerBg,
    border = BorderStroke(1.dp, footerBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("با آرزوی بهترین‌ها برای خانواده بزرگ چادرملو • علی امراللهی", style = MaterialTheme.typography.bodySmall, color = footerInk)
    }
  }
}
