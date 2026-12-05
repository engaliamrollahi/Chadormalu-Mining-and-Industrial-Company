package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.QrCodeScanner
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize().testTag("about_screen"),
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
      // App Identity Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        tonalElevation = 2.dp,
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
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier.size(88.dp),
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_chadormalu_emblem),
              contentDescription = "نشان شرکت معدنی و صنعتی چادرملو",
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().padding(8.dp).clip(CircleShape),
            )
          }
          Text(
            text = "شرکت معدنی و صنعتی چادرملو",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "نسخه ${BuildConfig.VERSION_NAME} • نماد بورسی: کچاد",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
          Text(
            text = "سامانه جامع معرفی مجتمع‌های معدنی و صنعتی، کتابخانه تجهیزات، اسکنر و بارکدساز فنی و دستیار هوشمند چادرملو.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Corporate Overview Card
      AboutSectionCard(
        title = "معرفی شرکت معدنی و صنعتی چادرملو (سهامی عام)",
        icon = Icons.Rounded.Business,
      ) {
        Text(
          text =
            "شرکت معدنی و صنعتی چادرملو در خرداد ۱۳۷۱ به ثبت رسید و بهره‌برداری از معدن سنگ‌آهن چادرملو در ۱۸۰ کیلومتری شمال شرقی یزد (حاشیه کویر ساغند) از سال ۱۳۷۶ آغاز شد. امروز چادرملو یکی از بزرگ‌ترین زنجیره‌های یکپارچه معدن تا فولاد در ایران را شامل مجتمع معدنی، کارخانه‌های گندله‌سازی، احیا مستقیم (مگامدول)، فولادسازی، نیروگاه سیکل ترکیبی ۴۹۲ مگاواتی سرو و نیروگاه‌های خورشیدی در اختیار دارد.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        AboutFactRow(label = "سال کشف کانسار", value = "۱۳۱۹ خورشیدی")
        AboutFactRow(label = "تاریخ ثبت شرکت", value = "خرداد ۱۳۷۱")
        AboutFactRow(label = "موقعیت مجتمع صنعتی", value = "کیلومتر ۲۵ جاده اردکان - نائین")
        AboutFactRow(label = "موقعیت مجتمع معدنی", value = "۱۸۰ کیلومتری شمال شرقی یزد")
      }

      // App Modules Overview
      AboutSectionCard(
        title = "امکانات اصلی برنامه",
        icon = Icons.Rounded.Info,
      ) {
        AboutFeatureLine(
          icon = Icons.Rounded.Factory,
          title = "معرفی مجتمع صنعتی و معدنی",
          detail = "نمای کامل نیروگاه خورشیدی و سیکل ترکیبی، فولادسازی، گندله‌سازی و معدن چادرملو",
        )
        AboutFeatureLine(
          icon = Icons.Rounded.QrCodeScanner,
          title = "کتابخانه تجهیزات و بارکد",
          detail = "جستجو در فهرست تجهیزات صنعتی، اسکن بارکد با دوربین و تولید برچسب QR / Code-128",
        )
        AboutFeatureLine(
          icon = Icons.Rounded.AutoAwesome,
          title = "دستیار هوش مصنوعی",
          detail = "پاسخگویی برخط به پرسش‌های فنی درباره ظرفیت‌ها، فرآیندها و تجهیزات چادرملو",
        )
      }
    }
  }
}

@Composable
private fun AboutSectionCard(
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
private fun AboutFactRow(label: String, value: String) {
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
private fun AboutFeatureLine(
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
      tint = MaterialTheme.colorScheme.secondary,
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
