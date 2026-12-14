package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.TechnicalArticlesRepository
import com.example.ui.components.TechnicalArticlesSection
import com.example.ui.theme.ChadormaluAmber

@Composable
fun AboutCompanyScreen(modifier: Modifier = Modifier) {
  val context = LocalContext.current

  Box(
    modifier = modifier.fillMaxSize().testTag("about_company_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 860.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, ChadormaluAmber.copy(alpha = 0.55f)),
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.5.dp, ChadormaluAmber.copy(alpha = 0.7f)),
            modifier = Modifier.size(96.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
              contentDescription = "نشان شرکت معدنی و صنعتی چادرملو",
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().padding(8.dp).clip(CircleShape),
            )
          }
          Text(
            text = "شرکت معدنی و صنعتی چادرملو (سهامی عام)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "نماد معاملاتی بورس تهران: کچاد • تأسیس ۱۳۷۱",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
          Text(
            text =
              "یکی از بزرگ‌ترین هلدینگ‌های زنجیره ارزش سنگ‌آهن تا فولاد در ایران با تلفیق معدن‌کاری پیشرفته، کارخانه‌های فرآوری، فولادسازی و نیروگاه‌های اختصاصی.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      CompanySectionCard(
        title = "تاریخچه و مشخصات شرکت",
        icon = Icons.Rounded.Business,
      ) {
        Text(
          text =
            "کانسار سنگ‌آهن چادرملو در سال ۱۳۱۹ کشف شد و شرکت معدنی و صنعتی چادرملو در خرداد ۱۳۷۱ به ثبت رسید. بهره‌برداری رسمی از مجتمع معدنی چادرملو در ۱۸۰ کیلومتری شمال شرقی یزد (حاشیه کویر ساغند) از سال ۱۳۷۶ آغاز گردید و دفتر مرکزی شرکت در سال ۱۳۷۷ به تهران منتقل شد.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        CompanyFactRow("سال کشف کانسار", "۱۳۱۹ خورشیدی")
        CompanyFactRow("ثبت شرکت", "خرداد ۱۳۷۱")
        CompanyFactRow("آغاز بهره‌برداری معدن", "۱۳۷۶ خورشیدی")
        CompanyFactRow("ذخیره استخراجی معدن", "حدود ۳۲۰ میلیون تن")
        CompanyFactRow("مساحت مجتمع صنعتی اردکان", "۷۸۰ هکتار (کیلومتر ۲۵ اردکان - نائین)")
      }

      CompanySectionCard(
        title = "زنجیره تولید و مجتمع‌ها",
        icon = Icons.Rounded.Factory,
      ) {
        CompanyUnitLine(
          icon = Icons.Rounded.Landscape,
          title = "مجتمع معدنی چادرملو",
          detail = "تولید بیش از ۱۰ میلیون تن کنسانتره سنگ‌آهن، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و محصول جانبی آپاتیت",
        )
        CompanyUnitLine(
          icon = Icons.Rounded.Factory,
          title = "گندله‌سازی، احیا مستقیم و فولادسازی اردکان",
          detail = "ظرفیت سالانه ۳.۴ میلیون تن گندله، ۱.۵۵ میلیون تن آهن اسفنجی (مگامدول) و ۱ میلیون تن شمش فولادی بیلت و بلوم",
        )
        CompanyUnitLine(
          icon = Icons.Rounded.Bolt,
          title = "نیروگاه‌های سیکل ترکیبی و خورشیدی",
          detail = "نیروگاه سیکل ترکیبی ۴۹۲ مگاواتی سرو (۲×۱۶۶ گازی + ۱۶۰ بخار با سیستم ACC) و واحدهای خورشیدی ۱۰ مگاواتی اردکان، خضرآباد و بهاباد",
        )
      }

      TechnicalArticlesSection(
        articles = TechnicalArticlesRepository.articles,
        headerTitle = "مقالات تخصصی تولید فولاد ایران، PERED و پایش وضعیت",
        headerSubtitle = "مجموعه کامل مقالات برگزیده از kordizade.com، ahanmadan.com و گزارش فناوری بومی PERED در بخش معرفی شرکت",
      )

      Button(
        onClick = {
          runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.chadormalu.com/")))
          }
        },
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("company_website_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Language,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("بازدید از وب‌سایت رسمی شرکت چادرملو")
      }
    }
  }
}

@Composable
private fun CompanySectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    tonalElevation = 2.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      content()
    }
  }
}

@Composable
private fun CompanyFactRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun CompanyUnitLine(
  icon: ImageVector,
  title: String,
  detail: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = ChadormaluAmber,
      modifier = Modifier.padding(top = 2.dp).size(20.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = detail,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
