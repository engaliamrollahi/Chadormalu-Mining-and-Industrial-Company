package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.SolarSunGold

private data class AboutSourceReference(
  val number: Int,
  val title: String,
  val detail: String,
  val badge: String,
)

private val appSourceReferences =
  listOf(
    AboutSourceReference(1, "توربین گاز Siemens SGT5-2000E (V94.2)", "جزوه تخصصی بهره‌برداری عمومی و تخصصی توربین گاز V94.2 نیروگاه سرو", "۱۷۱ صفحه"),
    AboutSourceReference(2, "نگهداری و بهره‌برداری نیروگاه خورشیدی امید", "کتابچه نسخه ۱ و ۱۲ SOP — علی امراللهی، عبدالرحمان امین، چنگیز رحمتی", "۴۵ صفحه"),
    AboutSourceReference(3, "نگهداری و بهره‌برداری دستگاه سولارواش سی‌پی‌جی پارس", "کتابچه نسخه ۱ و برنامه PM — علی امراللهی، حمید پایدار، عباس بختیارپور", "۲۰ صفحه"),
    AboutSourceReference(4, "فیزیک فتوولتائیک و نیروگاه‌های حرارتی خورشیدی", "جزوه تئوری سیستم‌های انرژی خورشیدی، منحنی I-V و مقایسه PV با CSP", "۸ صفحه"),
    AboutSourceReference(5, "مرجع واژگان فنی و غیرفنی نیروگاهی مپنا و صنعتی", "جزوه ۶۳ اصطلاح غیرفنی مپنا و واژگان تخصصی نیروگاه سیکل ترکیبی و خورشیدی", "۴ صفحه"),
    AboutSourceReference(6, "نقشه تک‌خطی برق عمومی سایت (Common Key SLD)", "فایل Common.pdf — توزیع شینه‌های ۶.۶kV و ۴۰۰V تابلوهای 00BCC تا 00BUB", "Key SLD"),
    AboutSourceReference(7, "نقشه تک‌خطی برق توربین‌های گاز (GT 11-12 SLD)", "فایل GT 11-12.pdf — باس‌های 11/12BBE، 11/12BJA–BJB و 11/12BUB–BUE", "Key SLD"),
    AboutSourceReference(8, "نقشه تک‌خطی برق بلوک بخار (Steam SLD)", "فایل steam sld.pdf (MP-ACC-EM-02-E00-100) — کلیدخانه‌های 10BBE و 10BFA–BUB", "Key SLD"),
    AboutSourceReference(9, "نقشه‌خوانی مهندسی P&ID و استاندارد ISA S5.1", "فایل نقشه خوانی و P&ID — علائم تجهیزات، ابزاردقیق ۲۶ حرفی و استاندارد مپنا", "۱۲ صفحه"),
    AboutSourceReference(10, "سیستم خنک‌کاری اصلی، کندانسور هواخنک ACC و خلأ", "فایل ACC.pdf — داکت MAG، تانک‌های VDT/CRT، پمپ CEP، اجکتورها و گیربکس ۴ استریت", "۷۹ صفحه"),
    AboutSourceReference(11, "سیستم بای‌پس فشارقوی (HP) و فشارپایین (LP) توربین بخار", "فایل bypass.pdf — شیرهای MAN42/43/62، مدهای ASA/USP، اسپری و حفاظت‌ها", "۳۴ صفحه"),
    AboutSourceReference(12, "سیستم بخار آب‌بند و گلند استیم توربین بخار (MAW)", "فایل MAW.pdf — هدر +۳۵/-۵ mbar، کنترل PI، ۱۴ تگ KKS و SGC آب‌بند", "۲۶ صفحه"),
    AboutSourceReference(13, "سیستم درین و تخلیه کندانس توربین بخار (MAL)", "فایل MAL.pdf — مهندس رضا علیمردانی (پاییز ۱۴۰۴)، مخزن فلاش و ۱۱ نقطه E-Type", "۲۵ صفحه"),
    AboutSourceReference(14, "آماده‌سازی، استارت، شات‌دان و حفاظت بویلر HRSG", "فایل HRSG Start.pdf — کنترل سه‌عنصری، پرج سرد/گرم، SGC 01–58 و ۱۹ تریپ", "۷۵ صفحه"),
    AboutSourceReference(15, "سیستم پمپ آب تغذیه بویلر دوفشاره Hyosung (BFWP)", "فایل FWP.pdf — پمپ دوفشاره HP/LP، ۱۰ سوئیچ KKS، SGC و ۱۲ تریپ حفاظتی", "۲۰ صفحه"),
    AboutSourceReference(16, "مجوزهای استارت توربین بخار (SGC Turbine Release)", "فایل SGC Turbin release.pdf — ۱۳ شرط اصلی صدور مجوز راه‌اندازی توربین بخار", "۱۰ صفحه"),
    AboutSourceReference(17, "برنامه استارت توربین بخار، حفاظت‌ها و LP Hood Spray", "فایل SGC Turbine 1.pdf — مهندس رضا علیمردانی (پاییز ۱۴۰۴)، SGC 01–35", "۸۱ صفحه"),
    AboutSourceReference(18, "سامانه کنترل تنش حرارتی توربین بخار (TSE / WIN_TS)", "فایل Turbine Stress.pdf — مهندس رضا علیمردانی (تابستان ۱۴۰۲)، X1–X10 و Z1–Z5", "۳۰ صفحه"),
    AboutSourceReference(19, "کنترلر دیجیتال توربین بخار STC و Start-Up Device", "فایل SGC Turbine Controller.pdf — مهندس رضا علیمردانی (پاییز ۱۴۰۴)، FM458", "۳۹ صفحه"),
    AboutSourceReference(20, "جزوه جامع دست‌نویس بهره‌برداری نیروگاه سیکل ترکیبی", "یادداشت‌های مهندسی میدانی (فروردین تا اسفند ۱۳۹۵): واحدها، KKS، لوب‌اویل، SFC، AVR/PSS، FUM و CBM", "۲۶۸ صفحه"),
    AboutSourceReference(21, "کتاب جامع بهره‌برداری از توربین بخار سری زیمنس E-Type", "تهیه و تنظیم سید خلیل سبحانی (۱۹ فصل کامل): از E30-16 و دایورتر دمپر تا ACS/MCS، ATT و بویلر کمکی پکمن", "۵۸۹ صفحه"),
    AboutSourceReference(22, "کتاب آموزش بهره‌برداری از توربین گاز (مپنا O&M)", "ترجمه و تألیف مهرداد اسدی‌زاده (۱۶ فصل + پیوست اختصارات): MBL10، IGV/Blow-Off، MBV/MBX، MBN/MBP و OverSpeed", "۳۶۹ صفحه"),
    AboutSourceReference(23, "پورتال و منابع رسمی شرکت معدنی و صنعتی چادرملو", "اطلاعات رسمی مجتمع‌های معدن ساغند، صنعتی اردکان، پست ارفع و سایت chadormalu.com", "مرجع رسمی"),
    AboutSourceReference(24, "مقالات مهندسی پایش وضعیت و روغن توربین (kordizade.com)", "۹ مقاله تخصصی شامل پایش روغن، وارنیش و BCA، تخلیه الکترواستاتیکی ESD، تمیزی ISO 4406، ویسکوزیته ISO VG، فیلتر و ITP، فیلتراسیون هوای V94.2، ارتعاشات ISO 10816 و بازدید برنرها", "۹ مقاله"),
    AboutSourceReference(25, "روش‌های تولید فولاد در ایران (ahanmadan.com)", "تحلیل جامع زنجیره کوره بلند (BF-BOF) و احیای مستقیم + کوره قوس الکتریکی (DRI-EAF) و جایگاه فولادسازی اردکان", "۲ مقاله"),
    AboutSourceReference(26, "فناوری بومی احیای مستقیم پِرِد (PERED - Pered.pdf)", "پژوهش فنی فناوری ایرانی Persian Reduction ثبت‌شده در آلمان و ایران: تزریق دو داکته گاز، کاهش ۱۰ تا ۲۰٪ آب و انرژی و متالیزاسیون >۹۵٪", "گزارش PERED"),
    AboutSourceReference(27, "جزوه‌های رسمی آموزش کدگذاری KKS توربین گاز و بخار", "۱۴ صفحه استاندارد KKS توربین گاز (طرح نیام + سیگنال‌های DCS XG01–XG54) و ۴ صفحه KKS توربین بخار مطابق ساختار بلوک ۱ (11/12/10) و بلوک ۲ (21/22/20) چادرملو", "۱۸ صفحه KKS"),
  )

@Composable
internal fun AboutSpecialThanksCard() {
  val honorees =
    listOf(
      "۱" to "جناب آقای مهندس عبدالرحمان امین",
      "۲" to "جناب آقای مهندس حسین قانعی",
    )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF10253A),
    border = BorderStroke(1.2.dp, Color(0xFF14B8A6).copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("about_special_thanks_card"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(Color(0xFF122C42), Color(0xFF0E1F33))))
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF0F766E).copy(alpha = 0.35f),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = null,
              tint = Color(0xFF2DD4BF),
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column {
          Text(
            text = "تشکر ویژه",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = "سپاس از همراهی و حمایت همکاران گرامی",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF5EEAD4),
          )
        }
      }

      Text(
        text = "از تمامی دوستان و همکاران عزیز که در این راه مرا یاری کردید قدردانی می کنم.",
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFFE2E8F0),
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        honorees.forEach { (num, name) ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF152E49),
            border = BorderStroke(1.dp, Color(0xFF26537A)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(shape = CircleShape, color = Color(0xFF0D9488), modifier = Modifier.size(26.dp)) {
                Box(contentAlignment = Alignment.Center) {
                  Text(num, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                }
              }
              Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun AboutCompanyAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
  onOpenCompanyAbout: () -> Unit,
  onOpenUrl: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_company"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = CircleShape, color = Color.White, border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.7f)), modifier = Modifier.size(40.dp)) {
            Image(
              painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
              contentDescription = "نشان شرکت چادرملو",
              contentScale = ContentScale.Fit,
              modifier = Modifier.padding(4.dp).clip(CircleShape),
            )
          }
          Column {
            Text("درباره شرکت معدنی و صنعتی چادرملو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(if (expanded) "سهامی عام (کچاد) • برای بستن لمس کنید" else "سهامی عام (کچاد) • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = ChadormaluAmber.copy(alpha = 0.22f)) {
            Text("کچاد", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SolarSunGold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8))
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))
          Text(
            text = "یکی از بزرگ‌ترین هلدینگ‌های زنجیره ارزش سنگ‌آهن تا فولاد و تولید انرژی پاک و سیکل ترکیبی در ایران؛ تأسیس خرداد ۱۳۷۱ با بهره‌برداری از معدن ساغند (ذخیره حدود ۳۲۰ میلیون تن) و مجتمع ۷۸۰ هکتاری صنعتی اردکان.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
          )
          CompanyAccordionItem(Icons.Rounded.Landscape, "مجتمع معدنی ساغند و کنسانتره", "بیش از ۱۰ میلیون تن کنسانتره، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و محصول جانبی آپاتیت.", MapnaCyan)
          CompanyAccordionItem(Icons.Rounded.Factory, "صنایع فولاد و گندله اردکان", "۳.۴ میلیون تن گندله، ۱.۵۵ میلیون تن آهن اسفنجی و ۱ میلیون تن شمش فولادی بیلت و بلوم.", ChadormaluAmber)
          CompanyAccordionItem(Icons.Rounded.Bolt, "نیروگاه‌های سیکل ترکیبی، خورشیدی و پست ارفع", "نیروگاه ۴۹۲ MW سرو (بلوک ۱: G11/G12/S1 و بلوک ۲: G21/G22/S2 با ACC)، ۵۰۲ مگاوات ظرفیت ترکیبی/خورشیدی امید و پست ۲۳۰ کیلوولت ارفع.", EmeraldEco)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onOpenCompanyAbout,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_company_shortcut_button"),
            ) {
              Icon(Icons.Rounded.Business, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text("صفحه کامل شرکت", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93C5FD))
            }
            OutlinedButton(
              onClick = { onOpenUrl("https://www.chadormalu.com/") },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_company_website_btn"),
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = SolarSunGold, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text("سایت چادرملو", style = MaterialTheme.typography.labelSmall, color = SolarSunGold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CompanyAccordionItem(
  icon: ImageVector,
  title: String,
  detail: String,
  tint: Color,
) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Surface(shape = RoundedCornerShape(10.dp), color = tint.copy(alpha = 0.16f), border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)), modifier = Modifier.size(34.dp)) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
      }
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
      Text(detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
    }
  }
}

@Composable
internal fun AboutSourcesAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = Color(0xFF0F2136),
    border = BorderStroke(1.dp, Color(0xFF6366F1).copy(alpha = 0.45f)),
    modifier = Modifier.fillMaxWidth().testTag("accordion_sources"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
          Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF4F46E5).copy(alpha = 0.25f), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = Color(0xFFA5B4FC), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("منابع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
              text = if (expanded) "فهرست کامل جزوه‌ها، آموزش KKS، مقالات تخصصی و منابع مرجع • برای بستن لمس کنید" else "فهرست ۲۰ دوره PDF، آموزش KKS، مقالات تخصصی و منابع مرجع • برای باز کردن لمس کنید",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = Color(0xFF312E81).copy(alpha = 0.65f)) {
            Text("${appSourceReferences.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFC7D2FE), modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF94A3B8))
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HorizontalDivider(color = Color(0xFF234A6E).copy(alpha = 0.5f))
          Text(
            text = "تمامی مستندات مهندسی، کتابچه‌های بهره‌برداری و نقشه‌های ارسالی زیر به عنوان منبع علمی و فنی در ساخت محتوای آموزشی، درختواره تجهیزات و واژه‌نامه استفاده شده‌اند:",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFCBD5E1),
          )
          appSourceReferences.forEach { src ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF142740),
              border = BorderStroke(1.dp, Color(0xFF25456B)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF4338CA).copy(alpha = 0.45f), modifier = Modifier.size(28.dp)) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("${src.number}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFE0E7FF))
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = src.title,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      modifier = Modifier.weight(1f),
                    )
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E3A5F)) {
                      Text(
                        text = src.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF93C5FD),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(src.detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
              }
            }
          }
        }
      }
    }
  }
}
