package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BuildCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schema
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Cad3dBlueprintsRepository
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentDatasheetRepository
import com.example.model.TrainingTreeNode
import com.example.model.TreeEquipmentDetail
import com.example.ui.components.Cad3dBlueprintViewer
import com.example.ui.components.MiniSquareMenuTile
import com.example.ui.components.TrainingSchematicsBoard
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IronTerracotta
import com.example.ui.theme.IndustrialCyan

private enum class EquipmentDetailTab(
  val title: String,
  val icon: ImageVector,
  val accentColor: Color,
) {
  INTRO("معرفی و نحوه کار", Icons.Rounded.Info, IndustrialCyan),
  DATASHEET("دیتاشیت و کدگذاری", Icons.Rounded.Description, ChadormaluAmber),
  OPERATION("بهره‌برداری و تریپ", Icons.Rounded.Engineering, EmeraldEco),
  SCHEMATICS("نقشه P&ID / SLD", Icons.Rounded.Schema, IronTerracotta),
  CAD_3D("نقشه سه‌بعدی CAD", Icons.Rounded.ViewInAr, Color(0xFF38BDF8)),
}

@Composable
fun TrainingEquipmentDetailPane(
  node: TrainingTreeNode,
  detail: TreeEquipmentDetail,
  onGenerateBarcode: (code: String, label: String) -> Unit,
  onAskAiAboutNode: (node: TrainingTreeNode, detail: TreeEquipmentDetail) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var activeTab by rememberSaveable(node.id) { mutableStateOf(EquipmentDetailTab.INTRO) }
  val datasheet =
    remember(detail.chadormaluCode) {
      EquipmentDatasheetRepository.findByCode(detail.chadormaluCode)
    }
  val catalogItem =
    remember(detail.chadormaluCode) {
      EquipmentCatalog.findByCode(detail.chadormaluCode)
    }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Dual-Code Identity Banner
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.2.dp, node.accentColor.copy(alpha = 0.45f)),
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth().testTag("tree_detail_header_${node.id}"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = node.accentColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, node.accentColor.copy(alpha = 0.42f)),
            modifier = Modifier.size(52.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.PrecisionManufacturing,
                contentDescription = node.title,
                tint = node.accentColor,
                modifier = Modifier.size(28.dp),
              )
            }
          }
          Text(
            text = node.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          DualCodeBadge(
            title = "کدگذاری چادرملو",
            code = detail.chadormaluCode,
            accentColor = IndustrialCyan,
            onCopy = { copyText(context, "کد چادرملو", detail.chadormaluCode) },
            modifier = Modifier.weight(1f),
          )
          DualCodeBadge(
            title = "کدگذاری زیمنس (KKS)",
            code = detail.siemensKksCode,
            accentColor = ChadormaluAmber,
            onCopy = { copyText(context, "کد KKS", detail.siemensKksCode) },
            modifier = Modifier.weight(1f),
          )
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "ساختار کد چادرملو: ${detail.codeBreakdown}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "ساختار کد KKS: ${detail.kksBreakdown}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // 5-Section Compact Square Tile Menu (3 + 2 grid — zero horizontal clipping)
    Column(
      modifier = Modifier.fillMaxWidth().testTag("tree_detail_tabs_square_grid"),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EquipmentDetailTab.entries.take(3).forEach { tab ->
          MiniSquareMenuTile(
            title = tab.title,
            icon = tab.icon,
            accentColor = tab.accentColor,
            selected = activeTab == tab,
            testTag = "tree_detail_tab_${tab.name}",
            onClick = { activeTab = tab },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EquipmentDetailTab.entries.drop(3).forEach { tab ->
          MiniSquareMenuTile(
            title = tab.title,
            icon = tab.icon,
            accentColor = tab.accentColor,
            selected = activeTab == tab,
            testTag = "tree_detail_tab_${tab.name}",
            onClick = { activeTab = tab },
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      }
    }

    when (activeTab) {
      EquipmentDetailTab.INTRO -> {
        DetailInfoCard(
          title = "معرفی کامل تجهیز",
          body = detail.overview,
          accentColor = IndustrialCyan,
        )
        DetailInfoCard(
          title = "وظیفه و نقش حیاتی در سیستم",
          body = detail.roleInSystem,
          accentColor = EmeraldEco,
        )
        DetailInfoCard(
          title = "نحوه کار و مکانیزم عملکرد",
          body = detail.workingPrinciple,
          accentColor = ChadormaluAmber,
        )
      }

      EquipmentDetailTab.DATASHEET -> {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = datasheet?.modelName ?: catalogItem?.manufacturerOrType ?: node.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = datasheet?.summary ?: catalogItem?.description ?: node.summary,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

            val specs = datasheet?.specs.orEmpty()
            if (specs.isNotEmpty()) {
              specs.forEachIndexed { idx, spec ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = spec.parameter,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.9f),
                  )
                  Text(
                    text = spec.value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.1f),
                  )
                }
                if (idx != specs.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                }
              }
            } else if (catalogItem != null) {
              Text(
                text = "ظرفیت و مشخصات نامی: ${catalogItem.capacityOrRating}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "موقعیت استقرار: ${catalogItem.location}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      EquipmentDetailTab.OPERATION -> {
        DetailBulletCard(
          title = "نکات کلیدی بهره‌برداری و نگهداری",
          items = detail.operationNotes,
          icon = Icons.Rounded.BuildCircle,
          accentColor = EmeraldEco,
        )
        DetailBulletCard(
          title = "منطق ترتیبی (SGC)، اینترلاک‌ها و تریپ‌های حفاظتی",
          items = detail.sgcAndTrips,
          icon = Icons.Rounded.WarningAmber,
          accentColor = IronTerracotta,
        )
      }

      EquipmentDetailTab.SCHEMATICS -> {
        TrainingSchematicsBoard(detail = detail)
      }

      EquipmentDetailTab.CAD_3D -> {
        val matchedBlueprint =
          remember(detail.schematicType) {
            Cad3dBlueprintsRepository.findBySchematicType(detail.schematicType)
          }
        Cad3dBlueprintViewer(blueprint = matchedBlueprint)
      }
    }

    // Bottom Actions: Barcode Generator (CH or KKS) + AI Engineering Assistant
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = { onGenerateBarcode(detail.chadormaluCode, node.title) },
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tree_barcode_btn_${node.id}"),
      ) {
        Icon(imageVector = Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("تولید برچسب بارکد", style = MaterialTheme.typography.labelMedium, maxLines = 1)
      }

      Button(
        onClick = { onAskAiAboutNode(node, detail) },
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("tree_ai_btn_${node.id}"),
      ) {
        Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("پرسش از هوش مصنوعی", style = MaterialTheme.typography.labelMedium, maxLines = 1)
      }
    }
  }
}

@Composable
private fun DualCodeBadge(
  title: String,
  code: String,
  accentColor: Color,
  onCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onCopy,
    shape = RoundedCornerShape(12.dp),
    color = accentColor.copy(alpha = 0.13f),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    modifier = modifier.minimumInteractiveComponentSize(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
          fontWeight = FontWeight.Bold,
        )
        Icon(
          imageVector = Icons.Rounded.ContentCopy,
          contentDescription = "کپی $title",
          tint = accentColor,
          modifier = Modifier.size(13.dp),
        )
      }
      Text(
        text = code,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun DetailInfoCard(
  title: String,
  body: String,
  accentColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = accentColor,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun DetailBulletCard(
  title: String,
  items: List<String>,
  icon: ImageVector,
  accentColor: Color,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.32f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
      }
      items.forEach { text ->
        Text(
          text = "• $text",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

private fun copyText(context: Context, label: String, text: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
  Toast.makeText(context, "$label کپی شد: $text", Toast.LENGTH_SHORT).show()
}
