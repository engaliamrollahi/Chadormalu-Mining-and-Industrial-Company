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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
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
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.MoltenGold

@Composable
fun AboutScreen(
  onOpenCompanyAbout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var featuresExpanded by rememberSaveable { mutableStateOf(false) }
  var changelogExpanded by rememberSaveable { mutableStateOf(false) }
  var permissionsExpanded by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize().testTag("about_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Developer Hero Card (Inspired directly by Esm-Famil About Screen)
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, ChadormaluAmber.copy(alpha = 0.65f)),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  listOf(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    MaterialTheme.colorScheme.surface,
                  ),
                ),
              ),
        ) {
          // Decorative subtle circles matching screenshot
          Box(
            modifier =
              Modifier.size(160.dp)
                .offset(x = (-30).dp, y = (-30).dp)
                .clip(CircleShape)
                .background(MapnaCyan.copy(alpha = 0.12f)),
          )
          Box(
            modifier =
              Modifier.size(130.dp)
                .align(Alignment.TopEnd)
                .offset(x = 24.dp, y = 24.dp)
                .clip(CircleShape)
                .background(ChadormaluAmber.copy(alpha = 0.10f)),
          )

          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MenuBook,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "سامانه چادرملو",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              Surface(
                shape = RoundedCornerShape(50),
                color = ChadormaluAmber,
              ) {
                Text(
                  text = "نسخه ${BuildConfig.VERSION_NAME}",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1B1404),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Developer Avatar with gold ring
            Box(
              modifier =
                Modifier.size(98.dp)
                  .clip(CircleShape)
                  .border(2.5.dp, ChadormaluAmber, CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(Color(0xFF1F3C54), Color(0xFF0E2030)),
                    ),
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "علی امراللهی",
                tint = Color.White,
                modifier = Modifier.size(54.dp),
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "علی امراللهی",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "توسعه‌دهنده تاییدشده",
                tint = ChadormaluAmber,
                modifier = Modifier.size(20.dp),
              )
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Code,
                  contentDescription = null,
                  tint = MapnaCyan,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "طراح و توسعه‌دهنده اندروید",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Text(
              text =
                "این برنامه با عشق به صنعت و فناوری ایران توسط علی امراللهی طراحی و ساخته شده است تا تجربه‌ای مدرن، سریع و دلنشین از معرفی مجتمع‌های معدنی و صنعتی چادرملو، کتابخانه تجهیزات و هوش مصنوعی ارائه دهد.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 6.dp),
            )

            // Contact links matching Screenshot 2
            DeveloperLinkCard(
              title = "تلگرام سازنده",
              value = "@EngAliAmr",
              icon = Icons.Rounded.Send,
              iconTint = Color(0xFF29B6F6),
              onOpen = { openUrl(context, "https://t.me/EngAliAmr") },
              onCopy = { copyText(context, "تلگرام سازنده", "@EngAliAmr") },
              testTag = "about_telegram_card",
            )

            DeveloperLinkCard(
              title = "وب‌سایت رسمی سازنده",
              value = "engaliamrollahi.github.io",
              icon = Icons.Rounded.Public,
              iconTint = EmeraldEco,
              onOpen = { openUrl(context, "https://engaliamrollahi.github.io") },
              onCopy = { copyText(context, "وب‌سایت سازنده", "https://engaliamrollahi.github.io") },
              testTag = "about_dev_website_card",
            )

            HorizontalDivider(
              modifier = Modifier.padding(top = 4.dp),
              color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = {
                  val shareText =
                    "اپلیکیشن شرکت معدنی و صنعتی چادرملو (نسخه ${BuildConfig.VERSION_NAME}) — طراحی و توسعه توسط علی امراللهی"
                  val intent =
                    Intent(Intent.ACTION_SEND).apply {
                      type = "text/plain"
                      putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                  runCatching {
                    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری برنامه"))
                  }
                },
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = ChadormaluAmber,
                    contentColor = Color(0xFF1A1203),
                  ),
                modifier = Modifier.weight(1f).testTag("about_share_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Share,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("اشتراک‌گذاری برنامه", style = MaterialTheme.typography.labelLarge)
              }

              OutlinedButton(
                onClick = onOpenCompanyAbout,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.weight(1f).testTag("about_company_shortcut_button"),
              ) {
                Text("درباره شرکت چادرملو", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }

      // Expandable Section 1: Features
      ExpandableAboutAccordion(
        title = "ویژگی‌ها و امکانات برنامه",
        subtitle = "برای مشاهده قابلیت‌ها لمس کنید • ۱۲ ویژگی شاخص",
        countBadge = "۱۲",
        showAiBadge = true,
        icon = Icons.Rounded.AutoAwesome,
        iconTint = MapnaCyan,
        expanded = featuresExpanded,
        onToggle = { featuresExpanded = !featuresExpanded },
        testTag = "accordion_features",
      ) {
        val features =
          listOf(
            "معرفی جامع مجتمع صنعتی اردکان (نیروگاه سیکل ترکیبی، خورشیدی، فولادسازی، گندله‌سازی)",
            "معرفی مجتمع معدنی سنگ‌آهن چادرملو با مشخصات فنی و مراحل فرآیند",
            "کتابخانه تجهیزات صنعتی با جستجوی آنی و فیلتر دسته‌بندی",
            "اسکنر زنده بارکد و رمزینه QR با دوربین + استعلام دستی کد",
            "تولید برچسب بارکد QR و Code-128 برای تجهیزات",
            "دستیار هوش مصنوعی تخصصی چادرملو با پاسخگویی برخط",
            "نوار ناوبری ۶ بخشی، پروفایل کاربری، راهنما و برآوردگر نیروگاهی",
          )
        features.forEach { item ->
          Text(
            text = "• $item",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Expandable Section 2: Recent Changes
      ExpandableAboutAccordion(
        title = "تغییرات اخیر\n(نسخه ۱ تا ${BuildConfig.VERSION_NAME})",
        subtitle = "مشاهده تاریخچه نسخه‌های ۱ تا ${BuildConfig.VERSION_NAME}",
        countBadge = "ن ${BuildConfig.VERSION_NAME}",
        badgeColor = ChadormaluAmber.copy(alpha = 0.25f),
        badgeTextColor = MoltenGold,
        showAiBadge = true,
        icon = Icons.Rounded.History,
        iconTint = ChadormaluAmber,
        expanded = changelogExpanded,
        onToggle = { changelogExpanded = !changelogExpanded },
        testTag = "accordion_changelog",
      ) {
        val logs =
          listOf(
            "نسخه ۲۳.۰: بهینه‌سازی اساسی سرعت و روانی برنامه (کاهش ۸ برابری حجم تصاویر از ۱۴ به ۱.۷ مگابایت، بارگذاری غیرهم‌زمان با کش اختصاصی Coil و حذف بازترسیم‌های مداوم انیمیشن) + تفکیک کامل تک‌تک بخش‌های نیروگاه سیکل ترکیبی در ۱۸ اسلاید مجزا و تعاملی (قسمت ۱: گاز و HRSG، قسمت ۲: کندانسور، اجکتور، فلش‌تانک، اکستراکشن، CPP، دی‌اریتور، BFP و کولینگ ACC/هلر، قسمت ۳: کولینگ کمکی، روغن، تصفیه آب، نمونه‌گیری، بویلر کمکی، هوا و نیتروژن، سوخت و پساب)",
            "نسخه ۲۲.۰: افزودن تصویر اختصاصی برای تک‌تک ۲۶ تجهیز صنعتی و نیروگاهی (بارگذاری ترکیبی با Coil و تصاویر اختصاصی داخلی در کتابخانه و بخش تجهیزات واحدها) به همراه تب کامل «دیتاشیت‌ها» شامل مشخصات واقعی سازندگان (KACO، DEGER، Trina، Lufft، SGT5-2000E، VM600، Metso و MIDREX)، استانداردها، کپی و پیوند مرجع اینترنتی",
            "نسخه ۲۱.۰: بازطراحی و بخش‌بندی رابط کاربری صفحه اصلی (بخش‌های اصلی + دسترسی سریع واحدها)، خلوت‌سازی صفحات مجتمع صنعتی و نیروگاه، و تفکیک صفحات جزئیات واحدها (به‌ویژه نیروگاه خورشیدی) به بخش‌های منظم «معرفی»، «معرفی تجهیزات»، «نکات بهره‌بردار» و «سولارواش و HSE»",
            "نسخه ۲۰.۰: افزودن کامل داده‌ها و دستورالعمل‌های نگهداری و بهره‌برداری نیروگاه خورشیدی امید چادرملو (۲۸٬۶۸۴ پنل، ۲۰۲ اینورتر KACO، ۵۰ کمباینرباکس ACCB، ۱۲ رویه عیب‌یابی میدانی و ربات شستشوی سولارواش ۶ جکه سی‌پی‌جی پارس روی تراکتور ۴۷۵) به همراه ارتقای واژه‌نامه به ۷۵ اصطلاح، کاتالوگ تجهیزات و هوش مصنوعی",
            "نسخه ۱۹.۰: فعال‌سازی سامانه اتوفیل گذرواژه گوگل و سامسونگ، رفع خطای بارگذاری سایت ورزش چادرملو (vachad.com) با نشست و کوکی کامل، ارتقای رابط کاربری و انیمیشن‌های پله‌ای و شفق‌نما در کل برنامه و ساده‌سازی بخش بازنشانی تنظیمات",
            "نسخه ۱۸.۰: مستندسازی جامع پروژه در مخزن (Readme.MD) و تثبیت انتشار",
            "نسخه ۱۷.۰: افزودن واژه‌نامه جامع ۶۳ اصطلاحی نیروگاه به کتابخانه با جستجو و دسته‌بندی؛ و تشریح تخصصی توربین گاز (IGV، مدهای Premix/Diffusion، سیستم روغن و ترنینگ‌گیر، هیدرولیک، سوخت، ایر اینتک پالس‌جت، CCW، شستشوی کمپرسور، پایش TSI/VM600 و کنترل فرکانس Droop) در بخش سیکل ترکیبی و تجهیزات",
            "نسخه ۱۶.۰: توسعه کامل بخش مهندسی نیروگاه خورشیدی (پنل، اینورتر، سازه، ترانس، نکات بهره‌برداری و حرارتی-خورشیدی) و بازکردن بخش‌های فنی معدن، سیکل ترکیبی، گندله، احیا و فولادسازی",
            "نسخه ۱۳.۰–۱۵.۰: افزودن تب «سامانه‌ها» با مرورگر درون‌برنامه‌ای و بهینه‌سازی صفحه اصلی",
            "نسخه ۱۲.۰: بازطراحی نوار ناوبری و جداسازی درباره سازنده از درباره شرکت در تم تیره",
            "نسخه ۱۰.۰–۱۱.۰: بررسی انطباق انتشار و ارتقای پایداری ساخت",
            "نسخه ۸.۰–۹.۰: افزودن کتابخانه تجهیزات، بارکدخوان و بارکدساز، هوش مصنوعی و راهنما",
            "نسخه ۶.۰–۷.۰: افزودن بخش پروفایل و تنظیمات همراه با ذخیره‌سازی DataStore",
            "نسخه ۱.۰–۵.۰: معرفی مجتمع صنعتی و معدنی چادرملو و تنظیم نشان رسمی شرکت",
          )
        logs.forEach { log ->
          Text(
            text = "• $log",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Expandable Section 3: Permissions & Privacy
      ExpandableAboutAccordion(
        title = "دسترسی‌ها و حریم خصوصی",
        subtitle = "مشاهده فهرست دسترسی‌های گوشی و دلیل نیاز به هر کدام",
        countBadge = "۲",
        showAiBadge = true,
        icon = Icons.Rounded.Security,
        iconTint = MapnaCyan,
        expanded = permissionsExpanded,
        onToggle = { permissionsExpanded = !permissionsExpanded },
        testTag = "accordion_permissions",
      ) {
        Text(
          text = "• دسترسی دوربین (CAMERA): صرفاً هنگام استفاده از بارکدخوان در کتابخانه فعال می‌شود و هیچ تصویر یا ویدئویی ذخیره یا ارسال نمی‌گردد.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = "• دسترسی اینترنت (INTERNET): جهت ارتباط دستیار هوش مصنوعی و باز کردن پیوندهای رسمی وب‌سایت استفاده می‌شود.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Section Heading: Official Links
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = ChadormaluAmber.copy(alpha = 0.2f),
          modifier = Modifier.size(32.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Language,
              contentDescription = null,
              tint = ChadormaluAmber,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        Text(
          text = "لینک‌های رسمی، امتیاز و بروزرسانی",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // Official Links Container Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, ChadormaluAmber.copy(alpha = 0.55f)),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "برای دریافت آخرین نسخه، ثبت امتیاز ستاره‌ای و بررسی آپدیت از پیوندهای رسمی زیر استفاده کنید:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OfficialStoreLinkCard(
            title = "صفحه برنامه در\nگوگل پلی",
            subtitle = "play.google.com/store/apps/...",
            icon = Icons.Rounded.Shop,
            iconTint = Color(0xFF34A853),
            url = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}",
            context = context,
          )

          OfficialStoreLinkCard(
            title = "صفحه برنامه در\nکافه بازار",
            subtitle = "cafebazaar.ir/app/...",
            icon = Icons.Rounded.Storefront,
            iconTint = EmeraldEco,
            url = "https://cafebazaar.ir/app/${BuildConfig.APPLICATION_ID}",
            context = context,
          )

          OfficialStoreLinkCard(
            title = "گیتهاب\nتوسعه‌دهنده و بروزرسانی",
            subtitle = "github.com/EngAliAmrollahi",
            icon = Icons.Rounded.Code,
            iconTint = Color.White,
            url = "https://github.com/EngAliAmrollahi",
            context = context,
          )
        }
      }

      // Warm Footer Card
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF3B2818).copy(alpha = 0.65f),
        border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = Color(0xFFEF5350),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "با آرزوی لحظاتی پربار در مسیر صنعت و فناوری • علی امراللهی",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFFDE6C4),
          )
        }
      }
    }
  }
}

@Composable
private fun DeveloperLinkCard(
  title: String,
  value: String,
  icon: ImageVector,
  iconTint: Color,
  onOpen: () -> Unit,
  onCopy: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, iconTint.copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = CircleShape,
          color = iconTint.copy(alpha = 0.18f),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = iconTint,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column {
          Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = iconTint,
          )
          Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        IconButton(onClick = onCopy, modifier = Modifier.size(38.dp)) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = "کپی $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(onClick = onOpen, modifier = Modifier.size(38.dp)) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "باز کردن $title",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun ExpandableAboutAccordion(
  title: String,
  subtitle: String,
  countBadge: String,
  showAiBadge: Boolean,
  icon: ImageVector,
  iconTint: Color,
  expanded: Boolean,
  onToggle: () -> Unit,
  testTag: String,
  badgeColor: Color = MaterialTheme.colorScheme.surfaceVariant,
  badgeTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onToggle).testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconTint.copy(alpha = 0.16f),
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
              )
            }
          }
          Column {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          if (showAiBadge) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color(0xFF1E3A5F),
              border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "AI",
                style = MaterialTheme.typography.labelSmall,
                color = MapnaCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(50),
            color = badgeColor,
          ) {
            Text(
              text = countBadge,
              style = MaterialTheme.typography.labelSmall,
              color = badgeTextColor,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "بستن" else "باز کردن",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
          content()
        }
      }
    }
  }
}

@Composable
private fun OfficialStoreLinkCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconTint: Color,
  url: String,
  context: Context,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
              )
            }
          }
          Column {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = ChadormaluAmber,
            modifier = Modifier.size(18.dp),
          )
          IconButton(
            onClick = { copyText(context, title.replace("\n", " "), url) },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "کپی نشانی",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(17.dp),
            )
          }
          IconButton(
            onClick = { openUrl(context, url) },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = "باز کردن پیوند",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(17.dp),
            )
          }
        }
      }

      OutlinedButton(
        onClick = {
          Toast.makeText(
            context,
            "نسخه ${BuildConfig.VERSION_NAME} نصب است. برای بررسی آخرین انتشار به پیوند رسمی مراجعه کنید.",
            Toast.LENGTH_SHORT,
          ).show()
          openUrl(context, url)
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, EmeraldEco.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          tint = EmeraldEco,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "بررسی بروزرسانی",
          style = MaterialTheme.typography.labelMedium,
          color = EmeraldEco,
        )
      }
    }
  }
}

private fun openUrl(context: Context, url: String) {
  runCatching {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
  }
}

private fun copyText(context: Context, label: String, value: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
  Toast.makeText(context, "کپی شد: $value", Toast.LENGTH_SHORT).show()
}
