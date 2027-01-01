package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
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

internal data class AboutSourceReference(
  val number: Int,
  val title: String,
  val url: String,
)

internal val appSourceReferences =
  listOf(
    AboutSourceReference(1, "KKS / RDS-PP — VGB PowerTech (vgbe.energy)", "https://www.vgbe.energy/en/kks-rds-pp/"),
    AboutSourceReference(2, "ANSI/ISA-5.1 P&ID Symbols — ISA (isa.org)", "https://www.isa.org/standards-and-publications/isa-standards/isa-standards-committees/isa5-1"),
    AboutSourceReference(3, "Air-Cooled Condenser (ACC) — SPX Cooling", "https://spxcooling.com/air-cooled-condensers/"),
    AboutSourceReference(4, "HP / LP Steam Turbine Bypass — Siemens Energy", "https://www.siemens-energy.com/global/en/home/products-services/product/steam-turbines.html"),
    AboutSourceReference(5, "Steam Gland Seal System (MAW) — Energy-Tech", "https://www.power-eng.com/"),
    AboutSourceReference(6, "Steam Turbine Drain System (MAL) — Power Magazine", "https://www.powermag.com/"),
    AboutSourceReference(7, "HRSG Boiler Operation — HRSG User's Group", "https://www.hrsg.org/"),
    AboutSourceReference(8, "Boiler Feed Water Pump (BFWP) — KSB", "https://www.ksb.com/en-global/applications/power-generation"),
    AboutSourceReference(9, "Steam Turbine Start-Up (SGC) — Siemens Energy", "https://www.siemens-energy.com/global/en/home/products-services/product-offerings/steam-turbines.html"),
    AboutSourceReference(10, "LP Hood Spray & Turbine Protection — GE Vernova", "https://www.gevernova.com/gas-power/products/steam-turbines"),
    AboutSourceReference(11, "Turbine Stress Evaluator (TSE) — Siemens Energy", "https://www.siemens-energy.com/global/en/home/products-services/service/power-generation.html"),
    AboutSourceReference(12, "Steam Turbine Controller (STC) — Emerson", "https://www.emerson.com/en-us/automation/control-and-safety-systems"),
    AboutSourceReference(13, "مقالات علمی فارسی سیکل ترکیبی — Civilica", "https://civilica.com/"),
    AboutSourceReference(14, "پایگاه اطلاعات علمی فارسی — SID", "https://www.sid.ir/"),
    AboutSourceReference(15, "Siemens SGT5-2000E (V94.2) Official Datasheet", "https://www.siemens-energy.com/global/en/home/products-services/product/sgt5-2000e.html"),
    AboutSourceReference(16, "وب‌سایت رسمی شرکت معدنی و صنعتی چادرملو", "https://www.chadormalu.com/"),
    AboutSourceReference(17, "پایش وضعیت و روغن توربین — Kordizade", "https://kordizade.com/"),
    AboutSourceReference(18, "روش‌های تولید فولاد در ایران — AhanMadan", "https://ahanmadan.com/"),
    AboutSourceReference(19, "فناوری احیای مستقیم پِرِد (PERED) — MME", "https://www.mme.co.ir/"),
    AboutSourceReference(20, "استاندارد کدگذاری تجهیزات IEC 81346 (KKS)", "https://www.iec.ch/"),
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
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val bodyInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val mutedInk = adaptiveColor(Color(0xFF94A3B8), Color(0xFF475569))
  val dividerColor = adaptiveColor(Color(0xFF234A6E).copy(alpha = 0.5f), Color(0xFFE2E8F0))
  val amberInk = adaptiveColor(SolarSunGold, Color(0xFFB45309))
  val blueInk = adaptiveColor(Color(0xFF93C5FD), Color(0xFF1D4ED8))
  val blueIcon = adaptiveColor(Color(0xFF38BDF8), Color(0xFF0284C7))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(1.dp, visual.resolvedCardBorder(ChadormaluAmber)),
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
  val context = LocalContext.current
  val visual = com.example.ui.theme.LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val subCardBg = adaptiveColor(Color.White.copy(alpha = 0.05f), Color(0xFFF8FAFC))
  val subCardBorder = visual.resolvedCardBorder(Color(0xFF6366F1)).copy(alpha = 0.55f)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val mutedInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val linkInk = adaptiveColor(Color(0xFF7DD3FC), Color(0xFF0284C7))
  val numBg = adaptiveColor(Color(0xFF4338CA).copy(alpha = 0.45f), Color(0xFFE0E7FF))
  val numInk = adaptiveColor(Color(0xFFE0E7FF), Color(0xFF312E81))

  Surface(
    shape = RoundedCornerShape(visual.cornerRadius),
    color = cardBg,
    border = BorderStroke(1.dp, visual.resolvedCardBorder(Color(0xFF6366F1))),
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
              text = "${appSourceReferences.size} وب‌سایت مرجع",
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
          HorizontalDivider(color = adaptiveColor(Color.White.copy(alpha = 0.14f), Color(0xFFE2E8F0)))
          appSourceReferences.forEach { src ->
            Surface(
              onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(src.url))) }
              },
              shape = RoundedCornerShape(12.dp),
              color = subCardBg,
              border = BorderStroke(1.dp, subCardBorder),
              modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("source_item_${src.number}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(shape = RoundedCornerShape(8.dp), color = numBg, modifier = Modifier.size(28.dp)) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("${src.number}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = numInk)
                  }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = src.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = titleInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = src.url,
                    style = MaterialTheme.typography.labelSmall,
                    color = linkInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                  contentDescription = "باز کردن سایت ${src.title}",
                  tint = linkInk,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
