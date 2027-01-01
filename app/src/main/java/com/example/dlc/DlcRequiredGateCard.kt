package com.example.dlc

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAppVisualConfig

/**
 * Reusable gate card displayed when a DLC-only feature (such as Exam or 3D Walkthrough)
 * has not been downloaded yet from the GitHub data-only DLC Manager.
 */
@Composable
fun DlcRequiredGateCard(
  moduleId: String,
  sectionTitle: String,
  description: String,
  moduleBadge: String,
  icon: ImageVector,
  accentColor: Color,
  testTagPrefix: String,
  onOpenDlcManager: () -> Unit,
  onRecheck: () -> Unit,
  onGoBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val visual = LocalAppVisualConfig.current
  val cardBg = visual.resolvedCardContainer(MaterialTheme.colorScheme.surface)
  val border = visual.resolvedCardBorder(accentColor)
  val titleInk = visual.resolvedCardContentColor(MaterialTheme.colorScheme.onSurface)
  val subInk = visual.resolvedCardSubtextColor(MaterialTheme.colorScheme.onSurfaceVariant)
  val actionInk = visual.resolvedActionColor(accentColor)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 24.dp)
        .navigationBarsPadding()
        .testTag("${testTagPrefix}_dlc_gate"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(visual.cornerRadius),
      color = cardBg,
      border = BorderStroke(visual.resolvedCardBorderWidth, border),
      shadowElevation = if (visual.highContrast) 0.dp else 8.dp,
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(72.dp)
              .background(actionInk.copy(alpha = if (visual.highContrast) 0.22f else 0.14f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = sectionTitle,
            tint = actionInk,
            modifier = Modifier.size(36.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = actionInk.copy(alpha = if (visual.highContrast) 0.22f else 0.12f),
          border = BorderStroke(1.dp, actionInk.copy(alpha = 0.55f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CloudDownload,
              contentDescription = null,
              tint = actionInk,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = moduleBadge,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = actionInk,
            )
          }
        }

        Text(
          text = "بخش «$sectionTitle» نیاز به دانلود دارد",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = titleInk,
          textAlign = TextAlign.Center,
        )

        Text(
          text = description,
          style = MaterialTheme.typography.bodyMedium,
          color = subInk,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (visual.highContrast) Color.Transparent else actionInk.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, border.copy(alpha = 0.7f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.VerifiedUser,
              contentDescription = null,
              tint = actionInk,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "شناسه ماژول: dlc/$moduleId • فایل‌های داده و رسانه ایمن بدون کد اجرایی (Play-Safe)",
              style = MaterialTheme.typography.labelSmall,
              color = subInk,
            )
          }
        }

        Button(
          onClick = onOpenDlcManager,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = actionInk,
              contentColor = if (visual.isDarkTheme && visual.highContrast) Color.Black else Color.White,
            ),
          contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("${testTagPrefix}_open_dlc_btn"),
        ) {
          Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("دانلود از DLC Manager", fontWeight = FontWeight.Bold)
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onRecheck,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, border),
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_recheck_dlc_btn"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = titleInk, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("بررسی مجدد", color = titleInk, maxLines = 1)
          }

          OutlinedButton(
            onClick = onGoBack,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, border),
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_dlc_back_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = null,
              tint = titleInk,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text("بازگشت", color = titleInk, maxLines = 1)
          }
        }
      }
    }
  }
}
