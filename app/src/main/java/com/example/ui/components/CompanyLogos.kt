package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.CobaltAccent
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.MapnaCyan
import com.example.ui.theme.MapnaDeepBlue
import com.example.ui.theme.MoltenGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom crisp vector emblem for Chadormalu Industrial & Mining Company
 * (شرکت صنعتی و معدنی چادرملو)
 */
@Composable
fun ChadormaluLogoMark(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  val desc = stringResource(R.string.chadormalu_logo_desc)
  Canvas(
    modifier =
      modifier.size(size).semantics { contentDescription = desc }
  ) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h / 2f
    val outerR = w * 0.46f

    // Outer hexagonal ore crystal frame
    val hexPath = Path()
    for (i in 0 until 6) {
      val angle = (PI / 3.0 * i) - (PI / 2.0)
      val x = cx + outerR * cos(angle).toFloat()
      val y = cy + outerR * sin(angle).toFloat()
      if (i == 0) hexPath.moveTo(x, y) else hexPath.lineTo(x, y)
    }
    hexPath.close()

    drawPath(
      path = hexPath,
      brush =
        Brush.linearGradient(
          colors = listOf(DeepNavy, CobaltAccent),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        ),
    )
    drawPath(
      path = hexPath,
      color = MoltenGold,
      style = Stroke(width = w * 0.055f),
    )

    // Inner stylized iron-ore / steel mountain & crystal prism
    val innerPeak =
      Path().apply {
        moveTo(cx, cy - outerR * 0.56f)
        lineTo(cx + outerR * 0.48f, cy + outerR * 0.25f)
        lineTo(cx, cy + outerR * 0.52f)
        lineTo(cx - outerR * 0.48f, cy + outerR * 0.25f)
        close()
      }
    drawPath(
      path = innerPeak,
      brush =
        Brush.verticalGradient(
          colors = listOf(MoltenGold, ChadormaluAmber),
        ),
    )

    // Core steel diamond spark
    drawCircle(
      color = Color.White,
      radius = outerR * 0.14f,
      center = Offset(cx, cy),
    )
  }
}

/**
 * Custom crisp vector emblem for MAPNA Group
 * (گروه مپنا - MAPNA Group)
 */
@Composable
fun MapnaLogoMark(
  modifier: Modifier = Modifier,
  size: Dp = 40.dp,
) {
  val desc = stringResource(R.string.mapna_logo_desc)
  Canvas(
    modifier =
      modifier.size(size).semantics { contentDescription = desc }
  ) {
    val w = this.size.width
    val h = this.size.height
    val cx = w / 2f
    val cy = h / 2f
    val r = w * 0.45f

    // Clean deep blue circular badge
    drawCircle(
      brush =
        Brush.linearGradient(
          colors = listOf(MapnaDeepBlue, Color(0xFF002D5A)),
          start = Offset(0f, 0f),
          end = Offset(w, h),
        ),
      radius = r,
      center = Offset(cx, cy),
    )

    // Dynamic 6-blade turbine swirl inspired by MAPNA engineering emblem
    val bladeCount = 6
    for (i in 0 until bladeCount) {
      val baseAngle = (2.0 * PI / bladeCount) * i - PI / 2.0
      val tipAngle = baseAngle + 0.45
      val startX = cx + r * 0.24f * cos(baseAngle).toFloat()
      val startY = cy + r * 0.24f * sin(baseAngle).toFloat()
      val ctrlX = cx + r * 0.62f * cos(baseAngle + 0.15).toFloat()
      val ctrlY = cy + r * 0.62f * sin(baseAngle + 0.15).toFloat()
      val endX = cx + r * 0.80f * cos(tipAngle).toFloat()
      val endY = cy + r * 0.80f * sin(tipAngle).toFloat()

      val blade =
        Path().apply {
          moveTo(startX, startY)
          quadraticTo(ctrlX, ctrlY, endX, endY)
        }
      drawPath(
        path = blade,
        color = if (i % 2 == 0) MapnaCyan else Color(0xFF7DD3FC),
        style = Stroke(width = w * 0.085f, cap = StrokeCap.Round),
      )
    }

    // Center turbine hub
    drawCircle(
      color = Color.White,
      radius = r * 0.20f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = MapnaCyan,
      radius = r * 0.09f,
      center = Offset(cx, cy),
    )
  }
}

/**
 * Persistent top corporate header displaying both Chadormalu and MAPNA Group logos prominently
 * at the top of the app, with optional back button on sub-screens and theme toggle.
 */
@Composable
fun CorporateTopBar(
  showBackButton: Boolean,
  onBackClick: () -> Unit,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("corporate_top_bar"),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
    shadowElevation = 6.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
      // Top row: Dual Corporate Logos (Chadormalu + MAPNA)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        // Right side (Start in RTL): Chadormalu Industrial & Mining Company Logo
        Row(
          modifier = Modifier.weight(1f).testTag("chadormalu_logo_badge"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (showBackButton) {
            IconButton(
              onClick = onBackClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.back_button_desc),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
          }

          ChadormaluLogoMark(size = 38.dp)
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "شرکت صنعتی و معدنی چادرملو",
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "CHADORMLU (CMIC)",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
              color = ChadormaluAmber,
              maxLines = 1,
            )
          }
        }

        // Subtle metallic divider
        Box(
          modifier =
            Modifier.padding(horizontal = 8.dp)
              .width(1.dp)
              .height(30.dp)
              .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        )

        // Left side (End in RTL): MAPNA Group Logo + Theme toggle
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.testTag("mapna_logo_badge"),
        ) {
          MapnaLogoMark(size = 36.dp)
          Spacer(modifier = Modifier.width(7.dp))
          Column(horizontalAlignment = Alignment.Start) {
            Text(
              text = "گروه مپنا",
              style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.5.sp),
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            Text(
              text = "MAPNA GROUP",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
              color = MapnaCyan,
              maxLines = 1,
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          IconButton(
            onClick = onToggleTheme,
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .testTag("theme_toggle_button"),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = stringResource(R.string.theme_toggle_desc),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      // Subtle status & version bar
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(8.dp)) {
              drawRoundRect(
                color = Color(0xFF16A34A),
                cornerRadius = CornerRadius(4f, 4f),
                size = Size(size.width, size.height),
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "سامانه معرفی مجتمع‌های صنعتی، معدنی و نیروگاهی",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = "نسخه ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }
  }
}
