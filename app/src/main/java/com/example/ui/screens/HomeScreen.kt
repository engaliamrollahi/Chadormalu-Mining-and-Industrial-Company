package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.MapnaCyan

@Composable
fun HomeScreen(
  userName: String,
  visitedCount: Int,
  totalUnitsCount: Int,
  hapticsEnabled: Boolean,
  onIndustrialClick: () -> Unit,
  onMiningClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val haptics = LocalHapticFeedback.current

  fun triggerHaptic() {
    if (hapticsEnabled) {
      haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 900.dp)
          .fillMaxWidth()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Personalized Welcome & Exploration Progress Banner
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = ChadormaluAmber,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "خوش آمدید، $userName",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surface,
            ) {
              Text(
                text = "$visitedCount از $totalUnitsCount واحد",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Text(
            text = "بخش‌های اصلی چادرملو",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              "تکمیل زنجیره ارزش از استخراج سنگ‌آهن و تولید کنسانتره در مجتمع معدنی تا گندله‌سازی، آهن اسفنجی، فولادسازی و نیروگاه‌ها در مجتمع صنعتی اردکان.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          LinearProgressIndicator(
            progress = { if (totalUnitsCount > 0) visitedCount.toFloat() / totalUnitsCount else 0f },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
            color = ChadormaluAmber,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
        }
      }

      // Two Main Divisions: مجتمع صنعتی & مجتمع معدنی
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 600.dp
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            DivisionCard(
              title = "مجتمع صنعتی",
              subtitle =
                "کیلومتر ۲۵ جاده اردکان - نائین؛ شامل نیروگاه‌ها (خورشیدی و سیکل ترکیبی)، فولادسازی، گندله‌سازی و احیا مستقیم",
              badgeText = "صنعت و نیروگاه",
              imageRes = R.drawable.img_steel_plant,
              icon = Icons.Rounded.Factory,
              accentColor = MapnaCyan,
              chips = listOf("نیروگاه", "فولاد سازی", "گندله و احیا مستقیم"),
              buttonText = "ورود به مجتمع صنعتی",
              testTag = "industrial_complex_card",
              onClick = {
                triggerHaptic()
                onIndustrialClick()
              },
              modifier = Modifier.weight(1f),
            )
            DivisionCard(
              title = "مجتمع معدنی",
              subtitle =
                "۱۸۰ کیلومتری شمال شرقی یزد؛ استخراج روباز سنگ‌آهن، تولید بیش از ۱۰ میلیون تن کنسانتره و ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی",
              badgeText = "معدن و فرآوری",
              imageRes = R.drawable.img_mining_complex,
              icon = Icons.Rounded.Landscape,
              accentColor = ChadormaluAmber,
              chips = listOf("ذخیره ۳۲۰ میلیون تن", "کنسانتره ۱۰+ میلیون تن", "آپاتیت"),
              buttonText = "ورود به مجتمع معدنی",
              testTag = "mining_complex_card",
              onClick = {
                triggerHaptic()
                onMiningClick()
              },
              modifier = Modifier.weight(1f),
            )
          }
        } else {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            DivisionCard(
              title = "مجتمع صنعتی",
              subtitle =
                "کیلومتر ۲۵ جاده اردکان - نائین؛ شامل نیروگاه‌ها (خورشیدی و سیکل ترکیبی)، فولادسازی، گندله‌سازی و احیا مستقیم",
              badgeText = "صنعت و نیروگاه",
              imageRes = R.drawable.img_steel_plant,
              icon = Icons.Rounded.Factory,
              accentColor = MapnaCyan,
              chips = listOf("نیروگاه", "فولاد سازی", "گندله و احیا مستقیم"),
              buttonText = "ورود به مجتمع صنعتی",
              testTag = "industrial_complex_card",
              onClick = {
                triggerHaptic()
                onIndustrialClick()
              },
              modifier = Modifier.fillMaxWidth(),
            )
            DivisionCard(
              title = "مجتمع معدنی",
              subtitle =
                "۱۸۰ کیلومتری شمال شرقی یزد؛ استخراج روباز سنگ‌آهن، تولید بیش از ۱۰ میلیون تن کنسانتره و ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی",
              badgeText = "معدن و فرآوری",
              imageRes = R.drawable.img_mining_complex,
              icon = Icons.Rounded.Landscape,
              accentColor = ChadormaluAmber,
              chips = listOf("ذخیره ۳۲۰ میلیون تن", "کنسانتره ۱۰+ میلیون تن", "آپاتیت"),
              buttonText = "ورود به مجتمع معدنی",
              testTag = "mining_complex_card",
              onClick = {
                triggerHaptic()
                onMiningClick()
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DivisionCard(
  title: String,
  subtitle: String,
  badgeText: String,
  @DrawableRes imageRes: Int,
  icon: ImageVector,
  accentColor: Color,
  chips: List<String>,
  buttonText: String,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    modifier = modifier.testTag(testTag),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier.fillMaxWidth().height(172.dp),
      ) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Black.copy(alpha = 0.15f),
                      Color.Black.copy(alpha = 0.72f),
                    ),
                ),
              ),
        )

        Surface(
          shape = RoundedCornerShape(50),
          color = accentColor.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          chips.forEach { chip ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = chip,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        Button(
          onClick = onClick,
          modifier = Modifier.fillMaxWidth().height(48.dp),
          shape = RoundedCornerShape(14.dp),
          contentPadding = PaddingValues(horizontal = 16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (accentColor == ChadormaluAmber) IronTerracotta else CobaltAccent,
              contentColor = Color.White,
            ),
        ) {
          Text(
            text = buttonText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
