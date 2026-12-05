package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.BuildConfig
import com.example.R

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(
  onOpenGuide: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current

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
      // App Identity & Official Chadormalu Emblem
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
            modifier = Modifier.size(92.dp),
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
              text = "نسخه ${BuildConfig.VERSION_NAME} (کد ساخت ${BuildConfig.VERSION_CODE}) • نماد: کچاد",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
          }
          Text(
            text =
              "سامانه جامع معرفی مجتمع‌های معدنی و صنعتی، کتابخانه تجهیزات، بارکدخوان و بارکدساز فنی و دستیار هوشمند چادرملو.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Corporate Overview Card
      AboutSectionCard(
        title = "درباره شرکت معدنی و صنعتی چادرملو (سهامی عام)",
        icon = Icons.Rounded.Business,
      ) {
        Text(
          text =
            "کانسار سنگ‌آهن چادرملو در سال ۱۳۱۹ کشف شد و شرکت معدنی و صنعتی چادرملو در خرداد ۱۳۷۱ به ثبت رسید. بهره‌برداری از مجتمع معدنی چادرملو در ۱۸۰ کیلومتری شمال شرقی یزد از سال ۱۳۷۶ آغاز گردید و مجتمع صنعتی اردکان در کیلومتر ۲۵ جاده اردکان - نائین زنجیره تولید را با کارخانه‌های گندله‌سازی (۳.۴ میلیون تن)، احیا مستقیم مگامدول (۱.۵۵ میلیون تن)، فولادسازی (۱ میلیون تن)، نیروگاه سیکل ترکیبی ۴۹۲ مگاواتی سرو و نیروگاه‌های خورشیدی تکمیل می‌کند.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        AboutFactRow(label = "سال کشف کانسار", value = "۱۳۱۹ خورشیدی")
        AboutFactRow(label = "تاریخ ثبت شرکت", value = "خرداد ۱۳۷۱")
        AboutFactRow(label = "آغاز بهره‌برداری", value = "۱۳۷۶ خورشیدی")
        AboutFactRow(label = "موقعیت مجتمع صنعتی", value = "کیلومتر ۲۵ جاده اردکان - نائین")
        AboutFactRow(label = "موقعیت مجتمع معدنی", value = "۱۸۰ کیلومتری شمال شرقی یزد")
      }

      // App Modules Overview
      AboutSectionCard(
        title = "درباره امکانات برنامه",
        icon = Icons.Rounded.Info,
      ) {
        AboutFeatureLine(
          icon = Icons.Rounded.Factory,
          title = "معرفی مجتمع صنعتی و معدنی",
          detail = "مشخصات کامل نیروگاه خورشیدی و سیکل ترکیبی سرو، فولادسازی، گندله‌سازی و معدن چادرملو",
        )
        AboutFeatureLine(
          icon = Icons.Rounded.QrCodeScanner,
          title = "کتابخانه تجهیزات، بارکدخوان و بارکدساز",
          detail = "جستجو و فیلتر تجهیزات، اسکن زنده بارکد و QR با دوربین و ساخت برچسب تجهیز",
        )
        AboutFeatureLine(
          icon = Icons.Rounded.AutoAwesome,
          title = "دستیار هوش مصنوعی",
          detail = "پاسخگویی تخصصی برخط درباره فرآیندها، ظرفیت‌ها و تجهیزات مجتمع‌ها",
        )
      }

      // Technology Stack & Privacy
      AboutSectionCard(
        title = "فناوری‌ها و حریم خصوصی",
        icon = Icons.Rounded.Code,
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            "Kotlin",
            "Jetpack Compose",
            "Material Design 3",
            "CameraX & ML Kit",
            "ZXing Barcode",
            "DataStore",
            "Firebase AI Logic",
          ).forEach { tech ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = tech,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.PrivacyTip,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 2.dp).size(20.dp),
          )
          Text(
            text =
              "دسترسی دوربین تنها هنگام استفاده از بخش بارکدخوان کتابخانه فعال می‌شود و هیچ تصویر یا ویدئویی ذخیره نمی‌گردد. تنظیمات و نشان‌شده‌های شما به صورت امن در دستگاه نگهداری می‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Quick Actions: Website, Share, Guide
      AboutSectionCard(
        title = "ارتباط و دسترسی سریع",
        icon = Icons.Rounded.Language,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = {
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.chadormalu.com/"))
              runCatching { context.startActivity(intent) }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("about_website_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Language,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("وب‌سایت چادرملو", style = MaterialTheme.typography.labelLarge)
          }

          FilledTonalButton(
            onClick = {
              val shareText =
                "اپلیکیشن شرکت معدنی و صنعتی چادرملو (نسخه ${BuildConfig.VERSION_NAME}) — معرفی مجتمع‌های صنعتی و معدنی، کتابخانه تجهیزات، بارکدخوان و دستیار هوش مصنوعی"
              val sendIntent =
                Intent(Intent.ACTION_SEND).apply {
                  type = "text/plain"
                  putExtra(Intent.EXTRA_TEXT, shareText)
                }
              runCatching {
                context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری برنامه"))
              }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("about_share_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Share,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("اشتراک‌گذاری", style = MaterialTheme.typography.labelLarge)
          }
        }

        OutlinedButton(
          onClick = onOpenGuide,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("about_open_guide_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("مشاهده راهنمای کامل برنامه", style = MaterialTheme.typography.labelLarge)
        }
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
