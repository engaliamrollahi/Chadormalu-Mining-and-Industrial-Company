package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpCenter
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppVisualConfig

private data class FaqEntry(
  val category: String,
  val question: String,
  val answer: String,
  val icon: ImageVector,
  val accent: Color,
)

private data class RuleEntry(
  val number: Int,
  val category: String,
  val title: String,
  val body: String,
  val icon: ImageVector,
  val accent: Color,
)

private val v99FaqItems =
  listOf(
    FaqEntry(
      category = "DLC و دانلود",
      question = "چرا آزمون و پیمایش ۳بعدی نیاز به دانلود دارند؟",
      answer =
        "برای سبک‌تر شدن برنامه، فایل‌های آزمون و پیمایش سه‌بعدی به‌صورت پیش‌فرض روی گوشی نصب نیستند. کنار آیکون این بخش‌ها در منو علامت دانلود نمایش داده می‌شود و در صورت نیاز می‌توانید آن‌ها را یک‌بار از «DLC Manager» دریافت کنید.",
      icon = Icons.Rounded.CloudDownload,
      accent = Color(0xFF0EA5E9),
    ),
    FaqEntry(
      category = "آزمون",
      question = "سطح‌بندی سوالات آزمون چگونه است؟",
      answer =
        "بانک ۱۰۰۰ سوالی آزمون (تستی و تشریحی) به ۴ سطح مشخص تقسیم شده است: مبتدی، متوسط، سخت و خیلی سخت. در بالای صفحه آزمون می‌توانید هر سطح یا «همه سطوح» را انتخاب کنید تا تعداد دقیق سوالات آن سطح نمایش داده شود.",
      icon = Icons.Rounded.Quiz,
      accent = Color(0xFF10B981),
    ),
    FaqEntry(
      category = "ظاهر و تم",
      question = "اگر متن در تم انتخابی من خوانا نبود چه کار کنم؟",
      answer =
        "در تنظیمات ← ظاهر و تم می‌توانید «حالت کنتراست بالا» را فعال کنید. با این گزینه، پس‌زمینه‌ها کاملاً شفاف/یکدست، کادرها پررنگ و متن‌ها کاملاً مشکی یا سفید می‌شوند. همچنین خوانایی تمام تم‌های شیشه‌ای و آبی کوییز در نسخه ۹۹.۰ بهبود یافته است.",
      icon = Icons.Rounded.Contrast,
      accent = Color(0xFFF59E0B),
    ),
    FaqEntry(
      category = "حساب کاربری",
      question = "تفاوت دسترسی پرسنل و مهمان چیست؟",
      answer =
        "پرسنل تاییدشده با کد ملی و شماره همراه ثبت‌شده به تمام بخش‌ها دسترسی دارند؛ در حالت مهمان بخش‌های پروفایل، پورتال، پیمایش ۳بعدی، سامانه‌ها و ابزارهای تخصصی با علامت قفل مشخص می‌شوند.",
      icon = Icons.Rounded.Lock,
      accent = Color(0xFF8B5CF6),
    ),
    FaqEntry(
      category = "موتور گرافیکی",
      question = "سه موتور گرافیکی (OpenGL، Unity و Unreal Engine) چطور کار می‌کنند؟",
      answer =
        "OpenGL ES موتور پیش‌فرض داخل برنامه است. بسته‌های سالانه Unity (2022 تا 2026) و Unreal Engine (UE4/UE5/UE6) در پوشه dlc/graphic_engine قرار دارند و پس از دانلود از DLC Manager، تنظیمات رندر و فایل‌های .glb پوشه renders/ روی نمای ۳بعدی اعمال می‌شوند.",
      icon = Icons.Rounded.ViewInAr,
      accent = Color(0xFF06B6D4),
    ),
    FaqEntry(
      category = "هوش مصنوعی",
      question = "سهمیه و شمارنده توکن‌های هوش مصنوعی چگونه ریست می‌شود؟",
      answer =
        "در بالای صفحه دستیار هوش مصنوعی، تعداد توکن باقی‌مانده روزانه و تایمر معکوس تا زمان شارژ مجدد خودکار در نیمه‌شب نمایش داده می‌شود. اتصال از طریق Firebase AI Logic و App Check محافظت می‌شود.",
      icon = Icons.Rounded.AutoAwesome,
      accent = Color(0xFFA855F7),
    ),
    FaqEntry(
      category = "DLC و دانلود",
      question = "منوی ۴ ستونه جدید چطور مرتب شده است؟",
      answer =
        "تمام ۲۸ بخش برنامه بدون نیاز به اسکرول در یک صفحه ۴×۷ دسته‌بندی شده‌اند: هسته و حساب، دنیای سه‌بعدی و نقشه‌ها، آموزش و ابزارها، اخبار و آپدیت، راهنما و قوانین، درباره و منابع، و تنظیمات و کنترل‌ها.",
      icon = Icons.AutoMirrored.Rounded.HelpCenter,
      accent = Color(0xFF14B8A6),
    ),
  )

private val v99RuleItems =
  listOf(
    RuleEntry(
      number = 1,
      category = "آموزشی و فنی",
      title = "کاربرد محتوای مهندسی و آزمون‌ها",
      body =
        "محتوای آموزشی داخل برنامه (درختواره CH/KKS، نقشه‌های ۳بعدی، آمار تولید و ۱۰۰۰ سوال آزمون سطح‌بندی‌شده) صرفاً برای آموزش، مرور فنی و ارتقای مهارت پرسنل و علاقه‌مندان ارائه می‌شود.",
      icon = Icons.Rounded.Quiz,
      accent = Color(0xFF0EA5E9),
    ),
    RuleEntry(
      number = 2,
      category = "حساب و دسترسی",
      title = "احراز هویت پرسنلی و محدودیت حالت مهمان",
      body =
        "ورود پرسنل با تطبیق کد ملی و شماره همراه ثبت‌شده انجام می‌شود. در حالت مهمان بخش‌های پروفایل، پورتال، پیمایش زنده ۳بعدی، سامانه‌ها و آزمون تخصصی قفل هستند و تنها بخش‌های عمومی در دسترس است.",
      icon = Icons.Rounded.Lock,
      accent = Color(0xFFF59E0B),
    ),
    RuleEntry(
      number = 3,
      category = "سامانه‌ها و امنیت",
      title = "اتصال مستقیم به درگاه‌های رسمی سازمانی",
      body =
        "در بخش سامانه‌های سازمانی، رفاهی و بیمه‌ای، اتصال مستقیماً به درگاه رسمی همان سازمان برقرار می‌شود. پرکردن خودکار تنها در دامنه‌های معتبر چادرملو فعال است و دکمه ورود هرگز به‌صورت خودکار فشرده نمی‌شود.",
      icon = Icons.Rounded.VerifiedUser,
      accent = Color(0xFF10B981),
    ),
    RuleEntry(
      number = 4,
      category = "بسته‌های دانلودی",
      title = "سیاست دریافت بسته‌های DLC (فقط داده ایمن)",
      body =
        "بخش‌های حجیم مانند آزمون تخصصی، پیمایش ۳بعدی و موتورهای گرافیکی از مسیر DLC Manager دریافت می‌شوند. تمام فایل‌های دانلودی صرفاً داده و رسانه ایمن (JSON، GLB، تصاویر و صوت) با اعتبارسنجی SHA-256 هستند و هیچ کد اجرایی (APK/DEX/SO) دریافت نمی‌شود.",
      icon = Icons.Rounded.CloudDownload,
      accent = Color(0xFF06B6D4),
    ),
    RuleEntry(
      number = 5,
      category = "حریم خصوصی",
      title = "مجوزهای حداقلی و نبود تبلیغات",
      body =
        "برنامه تنها از مجوزهای ضروری (دوربین برای اسکن بارکد و اینترنت برای AI، اخبار و DLC) استفاده می‌کند، هیچ SDK تبلیغاتی ندارد و تمام تنظیمات ظاهری از جمله حالت کنتراست بالا به‌صورت محلی روی دستگاه شما ذخیره می‌شود.",
      icon = Icons.Rounded.PrivacyTip,
      accent = Color(0xFF8B5CF6),
    ),
  )

@Composable
fun FaqScreen(
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val border = visual.resolvedCardBorder(visual.primaryAccent)
  val actionInk = visual.resolvedActionColor(visual.primaryAccent)

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf("همه") }
  var expandedIndex by rememberSaveable { mutableStateOf(0) }

  val categories = remember { listOf("همه") + v99FaqItems.map { it.category }.distinct() }
  val filtered =
    remember(searchQuery, selectedCategory) {
      val q = searchQuery.trim().lowercase()
      v99FaqItems.filter { item ->
        (selectedCategory == "همه" || item.category == selectedCategory) &&
          (q.isEmpty() || item.question.lowercase().contains(q) || item.answer.lowercase().contains(q))
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("faq_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth().navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          shape = RoundedCornerShape(visual.cornerRadius),
          color = cardBg,
          border = BorderStroke(visual.resolvedCardBorderWidth, border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier = Modifier.size(44.dp).background(actionInk.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  Icons.AutoMirrored.Rounded.HelpCenter,
                  contentDescription = null,
                  tint = actionInk,
                  modifier = Modifier.size(24.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "پاسخ سریع به سوالات پرتکرار",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = titleInk,
                )
                Text(
                  text = "${filtered.size} مورد از ${v99FaqItems.size} سوال • نسخه ۹۹.۰",
                  style = MaterialTheme.typography.labelSmall,
                  color = subInk,
                )
              }
            }

            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              singleLine = true,
              placeholder = { Text("جستجو در سوالات متداول...", color = subInk) },
              leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = actionInk) },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جستجو", tint = subInk)
                  }
                }
              },
              shape = RoundedCornerShape(14.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedTextColor = titleInk,
                  unfocusedTextColor = titleInk,
                  focusedBorderColor = actionInk,
                  unfocusedBorderColor = border,
                  cursorColor = actionInk,
                ),
              modifier = Modifier.fillMaxWidth().testTag("faq_search_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              categories.forEach { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                  selected = isSelected,
                  onClick = { selectedCategory = cat },
                  label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = cardBg,
                      labelColor = titleInk,
                      selectedContainerColor = actionInk,
                      selectedLabelColor = if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White,
                    ),
                  border =
                    FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = isSelected,
                      borderColor = border,
                      selectedBorderColor = actionInk,
                    ),
                  modifier = Modifier.minimumInteractiveComponentSize(),
                )
              }
            }
          }
        }
      }

      if (filtered.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(visual.cornerRadius),
            color = cardBg,
            border = BorderStroke(visual.resolvedCardBorderWidth, border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "سوالی با این عبارت پیدا نشد. فیلتر را روی «همه» بگذارید یا عبارت دیگری جستجو کنید.",
              style = MaterialTheme.typography.bodyMedium,
              color = subInk,
              modifier = Modifier.padding(18.dp),
            )
          }
        }
      } else {
        itemsIndexed(filtered, key = { idx, item -> "${idx}_${item.question}" }) { idx, item ->
          val isExpanded = expandedIndex == idx
          val itemAccent = visual.resolvedActionColor(item.accent)
          Surface(
            shape = RoundedCornerShape(visual.cornerRadius),
            color = cardBg,
            border =
              BorderStroke(
                if (isExpanded || visual.highContrast) visual.resolvedCardBorderWidth else 1.dp,
                if (isExpanded) itemAccent else border,
              ),
            modifier =
              Modifier
                .fillMaxWidth()
                .testTag("faq_card_$idx"),
          ) {
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable { expandedIndex = if (isExpanded) -1 else idx }
                  .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier.size(38.dp).background(itemAccent.copy(alpha = 0.16f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(item.icon, contentDescription = null, tint = itemAccent, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = itemAccent,
                  )
                  Text(
                    text = item.question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleInk,
                  )
                }
                Icon(
                  imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                  contentDescription = if (isExpanded) "بستن پاسخ" else "نمایش پاسخ",
                  tint = itemAccent,
                )
              }
              AnimatedVisibility(visible = isExpanded) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (visual.highContrast) Color.Transparent
                    else itemAccent.copy(alpha = if (visual.isDarkTheme) 0.10f else 0.07f),
                  border = if (visual.highContrast) BorderStroke(1.dp, border) else null,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = item.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = titleInk,
                    modifier = Modifier.padding(12.dp),
                  )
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
fun RulesScreen(
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val border = visual.resolvedCardBorder(visual.primaryAccent)
  val actionInk = visual.resolvedActionColor(visual.primaryAccent)

  Box(
    modifier = modifier.fillMaxSize().testTag("rules_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth().navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(
          shape = RoundedCornerShape(visual.cornerRadius),
          color = cardBg,
          border = BorderStroke(visual.resolvedCardBorderWidth, border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier.size(48.dp).background(actionInk.copy(alpha = 0.16f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                Icons.Rounded.Gavel,
                contentDescription = null,
                tint = actionInk,
                modifier = Modifier.size(26.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "قوانین و مقررات استفاده",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = titleInk,
              )
              Text(
                text = "${v99RuleItems.size} اصل شفاف درباره دسترسی، امنیت سامانه‌ها، بسته‌های DLC و حریم خصوصی",
                style = MaterialTheme.typography.bodySmall,
                color = subInk,
              )
            }
          }
        }
      }

      itemsIndexed(v99RuleItems, key = { _, rule -> rule.number }) { _, rule ->
        val ruleAccent = visual.resolvedActionColor(rule.accent)
        Surface(
          shape = RoundedCornerShape(visual.cornerRadius),
          color = cardBg,
          border = BorderStroke(visual.resolvedCardBorderWidth, border),
          modifier = Modifier.fillMaxWidth().testTag("rule_card_${rule.number}"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = ruleAccent,
                modifier = Modifier.size(32.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = rule.number.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White,
                  )
                }
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = rule.category,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ruleAccent,
                )
                Text(
                  text = rule.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = titleInk,
                )
              }
              Icon(rule.icon, contentDescription = null, tint = ruleAccent, modifier = Modifier.size(22.dp))
            }
            Text(
              text = rule.body,
              style = MaterialTheme.typography.bodyMedium,
              color = subInk,
            )
          }
        }
      }
    }
  }
}
