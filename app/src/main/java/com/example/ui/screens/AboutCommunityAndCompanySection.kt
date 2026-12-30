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
import com.example.ui.theme.IndustrialCyan
import com.example.ui.theme.SolarSunGold
import com.example.ui.theme.adaptiveColor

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
    AboutSourceReference(5, "استاندارد بین‌المللی کدگذاری نیروگاهی KKS / RDS-PP (vgbe.energy)", "مستندات عمومی انجمن بین‌المللی VGB PowerTech در زمینه ساختار نام‌گذاری تجهیزات نیروگاهی (IEC 81346-10 / KKS) و واژگان پایه بهره‌برداری", "وب‌سایت رسمی"),
    AboutSourceReference(6, "نقشه تک‌خطی برق عمومی سایت (Common Key SLD)", "معماری عمومی توزیع شینه‌های ۶.۶kV و ۴۰۰V تابلوهای مصرف داخلی مشترک (00BCC تا 00BUB)", "مرجع فنی"),
    AboutSourceReference(7, "نقشه تک‌خطی برق توربین‌های گاز (GT 11-12 SLD)", "ساختار عمومی باس‌های 11/12BBE، 11/12BJA–BJB و 11/12BUB–BUE واحدهای گازی", "مرجع فنی"),
    AboutSourceReference(8, "نقشه تک‌خطی برق بلوک بخار (Steam Key SLD)", "ساختار عمومی کلیدخانه‌های بلوک بخار 2GTG/1STG شامل 10BBE و 10BFA–BUB", "مرجع فنی"),
    AboutSourceReference(9, "استاندارد بین‌المللی نقشه‌خوانی P&ID و علائم ANSI/ISA-5.1 (isa.org)", "وب‌سایت رسمی انجمن بین‌المللی اتوماسیون (ISA) — استاندارد جهانی نمادهای ابزاردقیق ۲۶ حرفی، شیرآلات و دیاگرام‌های فرآیندی P&ID", "استاندارد جهانی"),
    AboutSourceReference(10, "سیستم خنک‌کاری اصلی، کندانسور هواخنک ACC و خلأ", "مستندات و مقالات مهندسی عمومی درباره داکت MAG، تانک‌های VDT/CRT، پمپ CEP، اجکتورها و گیربکس فن‌های ACC", "مقالات مهندسی"),
    AboutSourceReference(11, "سیستم بای‌پس فشارقوی (HP) و فشارپایین (LP) توربین بخار", "تحلیل فنی شیرهای MAN42/43/62، مدهای ASA/USP، اسپری و حفاظت‌های بای‌پس سیکل ترکیبی", "مرجع فنی"),
    AboutSourceReference(12, "سیستم بخار آب‌بند و گلند استیم توربین بخار (MAW)", "مبانی مهندسی کنترل هدر +۳۵/-۵ mbar، حلقه PI، تگ‌های KKS و منطق SGC آب‌بند", "مرجع فنی"),
    AboutSourceReference(13, "سیستم درین و تخلیه کندانس توربین بخار (MAL)", "مبانی بهره‌برداری مخزن فلاش و نقاط تخلیه کندانس توربین بخار سری E-Type", "مرجع فنی"),
    AboutSourceReference(14, "آماده‌سازی، استارت، شات‌دان و حفاظت بویلر بازیاب (HRSG)", "مقالات فنی کنترل سه‌عنصری، پرج سرد/گرم، توالی استارت و تریپ‌های حفاظتی بویلرهای بازیاب حرارت", "مقالات تخصصی"),
    AboutSourceReference(15, "سیستم پمپ آب تغذیه بویلر دوفشاره (BFWP)", "مبانی بهره‌برداری پمپ‌های چندمرحله‌ای دوفشاره HP/LP، سوئیچ‌های KKS و حفاظت‌های کاویتاسیون", "مرجع فنی"),
    AboutSourceReference(16, "مجوزهای استارت توربین بخار (SGC Turbine Release)", "مرور شروط عمومی صدور مجوز راه‌اندازی و ایمنی توربین‌های بخار سیکل ترکیبی", "مرجع فنی"),
    AboutSourceReference(17, "برنامه استارت توربین بخار، حفاظت‌ها و LP Hood Spray", "مبانی توالی‌های استارت خودکار، حفاظت‌های ارتعاشی/حرارتی و کنترل دمای محفظه خروجی", "مرجع فنی"),
    AboutSourceReference(18, "سامانه کنترل تنش حرارتی توربین بخار (TSE)", "مبانی مهندسی محاسبه تنش حرارتی روتور و پوسته و محدودیت نرخ بارگیری توربین بخار", "مرجع فنی"),
    AboutSourceReference(19, "کنترلر دیجیتال توربین بخار (STC) و Start-Up Device", "اصول کنترل سرعت، بار و راه‌اندازی دیجیتال توربین‌های بخار نیروگاهی", "مرجع فنی"),
    AboutSourceReference(20, "مقالات علمی فارسی نیروگاه سیکل ترکیبی (civilica.com & sid.ir)", "مقالات پژوهشی پایگاه‌های سیویلیکا و SID درباره تحلیل انرژی و اگزرژی، سیستم خنک‌کاری هوای ورودی، پایش وضعیت و راندمان سیکل ترکیبی", "مقالات فارسی"),
    AboutSourceReference(21, "کتاب‌ها و منابع عمومی بهره‌برداری توربین بخار E-Type", "مراجع آموزشی عمومی نیروگاه‌های بخار شامل دایورتر دمپر، کنترلرهای ACS/MCS، تست شیرها و بویلر کمکی", "مرجع آموزشی"),
    AboutSourceReference(22, "مشخصات فنی رسمی توربین گاز SGT5-2000E (siemens-energy.com)", "وب‌سایت رسمی زیمنس انرژی — دیتاشیت و ویژگی‌های عمومی توربین گاز SGT5-2000E (V94.2): کمپرسور ۱۶ طبقه، ۲ محفظه احتراق سیلو، توان و راندمان سیکل ترکیبی", "وب‌سایت رسمی"),
    AboutSourceReference(23, "پورتال و منابع رسمی شرکت معدنی و صنعتی چادرملو", "اطلاعات رسمی مجتمع‌های معدن ساغند، صنعتی اردکان، پست ارفع و سایت chadormalu.com", "مرجع رسمی"),
    AboutSourceReference(24, "مقالات مهندسی پایش وضعیت و روغن توربین (kordizade.com)", "۹ مقاله تخصصی شامل پایش روغن، وارنیش و BCA، تخلیه الکترواستاتیکی ESD، تمیزی ISO 4406، ویسکوزیته ISO VG، فیلتر و ITP، فیلتراسیون هوای V94.2، ارتعاشات ISO 10816 و بازدید برنرها", "۹ مقاله"),
    AboutSourceReference(25, "روش‌های تولید فولاد در ایران (ahanmadan.com)", "تحلیل جامع زنجیره کوره بلند (BF-BOF) و احیای مستقیم + کوره قوس الکتریکی (DRI-EAF) و جایگاه فولادسازی اردکان", "۲ مقاله"),
    AboutSourceReference(26, "فناوری بومی احیای مستقیم پِرِد (PERED)", "مقالات و پژوهش‌های عمومی درباره فناوری احیای مستقیم ایرانی Persian Reduction: تزریق دو داکته گاز، کاهش ۱۰ تا ۲۰٪ آب و انرژی و متالیزاسیون >۹۵٪", "مقاله علمی"),
    AboutSourceReference(27, "مراجع آموزشی استاندارد کدگذاری KKS (IEC 81346)", "مبانی استاندارد بین‌المللی کدگذاری KKS توربین گاز و بخار منطبق با ساختار بلوک ۱ (11/12/10) و بلوک ۲ (21/22/20)", "استاندارد فنی"),
  )

@Composable
internal fun AboutSpecialThanksCard() {
  val honorees =
    listOf(
      "۱" to "جناب آقای مهندس عبدالرحمان امین",
      "۲" to "جناب آقای مهندس حسین قانعی",
    )

  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val bodyInk = adaptiveColor(Color(0xFFE2E8F0), Color(0xFF1E293B))
  val subAccent = adaptiveColor(Color(0xFF5EEAD4), Color(0xFF0F766E))
  val gradTop = adaptiveColor(Color(0xFF122C42), Color(0xFFF0FDFA))
  val gradBottom = adaptiveColor(Color(0xFF0E1F33), Color.White)
  val itemBg = adaptiveColor(Color(0xFF152E49), Color.White)
  val itemBorder = adaptiveColor(Color(0xFF26537A), Color(0xFF99F6E4))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = adaptiveColor(Color(0xFF10253A), Color.White),
    border = BorderStroke(1.2.dp, Color(0xFF14B8A6).copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("about_special_thanks_card"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Brush.verticalGradient(listOf(gradTop, gradBottom)))
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = adaptiveColor(Color(0xFF0F766E).copy(alpha = 0.35f), Color(0xFFCCFBF1)),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = null,
              tint = adaptiveColor(Color(0xFF2DD4BF), Color(0xFF0F766E)),
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column {
          Text(
            text = "تشکر ویژه",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = titleInk,
          )
          Text(
            text = "سپاس از همراهی و حمایت همکاران گرامی",
            style = MaterialTheme.typography.labelSmall,
            color = subAccent,
          )
        }
      }

      Text(
        text = "از تمامی دوستان و همکاران عزیز که در این راه مرا یاری کردید قدردانی می کنم.",
        style = MaterialTheme.typography.bodySmall,
        color = bodyInk,
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        honorees.forEach { (num, name) ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = itemBg,
            border = BorderStroke(1.dp, itemBorder),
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
                color = titleInk,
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
  val cardBg = adaptiveColor(Color(0xFF0F2136), Color.White)
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val bodyInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF334155))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val dividerColor = adaptiveColor(Color(0xFF234A6E).copy(alpha = 0.5f), Color(0xFFE2E8F0))
  val amberInk = adaptiveColor(SolarSunGold, Color(0xFFB45309))
  val blueInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF1D4ED8))
  val blueIcon = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardBg,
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
            Text("درباره شرکت معدنی و صنعتی چادرملو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(if (expanded) "سهامی عام (کچاد) • برای بستن لمس کنید" else "سهامی عام (کچاد) • برای باز کردن لمس کنید", style = MaterialTheme.typography.labelSmall, color = mutedInk)
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = adaptiveColor(ChadormaluAmber.copy(alpha = 0.22f), Color(0xFFFEF3C7))) {
            Text("کچاد", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = amberInk, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk)
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = dividerColor)
          Text(
            text = "یکی از بزرگ‌ترین هلدینگ‌های زنجیره ارزش سنگ‌آهن تا فولاد و تولید انرژی پاک و سیکل ترکیبی در ایران؛ تأسیس خرداد ۱۳۷۱ با بهره‌برداری از معدن ساغند (ذخیره حدود ۳۲۰ میلیون تن) و مجتمع ۷۸۰ هکتاری صنعتی اردکان.",
            style = MaterialTheme.typography.bodySmall,
            color = bodyInk,
          )
          CompanyAccordionItem(Icons.Rounded.Landscape, "مجتمع معدنی ساغند و کنسانتره", "بیش از ۱۰ میلیون تن کنسانتره، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و محصول جانبی آپاتیت.", IndustrialCyan)
          CompanyAccordionItem(Icons.Rounded.Factory, "صنایع فولاد و گندله اردکان", "۳.۴ میلیون تن گندله، ۱.۵۵ میلیون تن آهن اسفنجی و ۱ میلیون تن شمش فولادی بیلت و بلوم.", ChadormaluAmber)
          CompanyAccordionItem(Icons.Rounded.Bolt, "نیروگاه‌های سیکل ترکیبی، خورشیدی و پست ارفع", "نیروگاه ۴۹۲ MW سرو (بلوک ۱: G11/G12/S1 و بلوک ۲: G21/G22/S2 با ACC)، ۵۰۲ مگاوات ظرفیت ترکیبی/خورشیدی امید و پست ۲۳۰ کیلوولت ارفع.", EmeraldEco)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onOpenCompanyAbout,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, blueIcon.copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_company_shortcut_button"),
            ) {
              Icon(Icons.Rounded.Business, contentDescription = null, tint = blueIcon, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text("صفحه کامل شرکت", style = MaterialTheme.typography.labelSmall, color = blueInk)
            }
            OutlinedButton(
              onClick = { onOpenUrl("https://www.chadormalu.com/") },
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, ChadormaluAmber.copy(alpha = 0.55f)),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("about_company_website_btn"),
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, tint = amberInk, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(5.dp))
              Text("سایت چادرملو", style = MaterialTheme.typography.labelSmall, color = amberInk)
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
      Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = adaptiveColor(Color.White, Color(0xFF0F172A)))
      Text(detail, style = MaterialTheme.typography.bodySmall, color = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569)))
    }
  }
}

@Composable
internal fun AboutSourcesAccordion(
  expanded: Boolean,
  onToggleExpand: () -> Unit,
) {
  val cardBg = adaptiveColor(Color(0xFF0F2136), Color.White)
  val subCardBg = adaptiveColor(Color(0xFF142740), Color(0xFFF8FAFC))
  val subCardBorder = adaptiveColor(Color(0xFF25456B), Color(0xFFCBD5E1))
  val titleInk = adaptiveColor(Color.White, Color(0xFF0F172A))
  val bodyInk = adaptiveColor(Color(0xFFCBD5E1), Color(0xFF334155))
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val badgeBg = adaptiveColor(Color(0xFF1E3A5F), Color(0xFFE0E7FF))
  val badgeInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF3730A3))
  val numBg = adaptiveColor(Color(0xFF4338CA).copy(alpha = 0.45f), Color(0xFFE0E7FF))
  val numInk = adaptiveColor(Color(0xFFE0E7FF), Color(0xFF312E81))

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = cardBg,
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
          Surface(shape = RoundedCornerShape(12.dp), color = adaptiveColor(Color(0xFF4F46E5).copy(alpha = 0.25f), Color(0xFFE0E7FF)), modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = adaptiveColor(Color(0xFFA5B4FC), Color(0xFF4338CA)), modifier = Modifier.size(21.dp))
            }
          }
          Column {
            Text("منابع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = titleInk)
            Text(
              text = if (expanded) "فهرست کامل منابع فنی و مهندسی مرجع مجموعه چادرملو • برای بستن لمس کنید" else "فهرست منابع مرجع مجموعه و معرفی شرکت چادرملو • برای باز کردن لمس کنید",
              style = MaterialTheme.typography.labelSmall,
              color = mutedInk,
            )
          }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(50), color = adaptiveColor(Color(0xFF312E81).copy(alpha = 0.65f), Color(0xFFE0E7FF))) {
            Text("${appSourceReferences.size}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = numInk, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
          }
          Icon(if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = mutedInk)
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HorizontalDivider(color = adaptiveColor(Color(0xFF234A6E).copy(alpha = 0.5f), Color(0xFFE2E8F0)))
          Text(
            text = "تمامی مستندات مهندسی، کتابچه‌های بهره‌برداری و نقشه‌های ارسالی زیر به عنوان منبع علمی و فنی در ساخت محتوای آموزشی، درختواره تجهیزات و واژه‌نامه استفاده شده‌اند:",
            style = MaterialTheme.typography.bodySmall,
            color = bodyInk,
          )
          appSourceReferences.forEach { src ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = subCardBg,
              border = BorderStroke(1.dp, subCardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(shape = RoundedCornerShape(8.dp), color = numBg, modifier = Modifier.size(28.dp)) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("${src.number}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = numInk)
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
                      color = titleInk,
                      modifier = Modifier.weight(1f),
                    )
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                      Text(
                        text = src.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeInk,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Text(src.detail, style = MaterialTheme.typography.bodySmall, color = mutedInk)
                }
              }
            }
          }
        }
      }
    }
  }
}
