package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.model.EquipmentCatalog
import com.example.model.EquipmentCategory
import com.example.model.EquipmentDatasheet
import com.example.model.EquipmentDatasheetRepository
import com.example.model.EquipmentItem
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan

private val BannerPlaceholderPainter = ColorPainter(Color(0xFF152233))

@Composable
fun DrawableBannerImage(
  @DrawableRes imageRes: Int,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  contentScale: ContentScale = ContentScale.Crop,
  remoteUrl: String? = null,
) {
  val context = LocalContext.current
  var remoteFailed by remember(remoteUrl) { mutableStateOf(false) }
  val activeModel: Any =
    if (!remoteFailed && !remoteUrl.isNullOrBlank()) remoteUrl else imageRes
  val imageModel =
    remember(imageRes, activeModel) {
      val builder =
        ImageRequest.Builder(context)
          .data(activeModel)
          .precision(Precision.INEXACT)
          .crossfade(120)
      if (activeModel is String) {
        builder.addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) ChadormaluApp/35.0")
      }
      builder.build()
    }
  AsyncImage(
    model = imageModel,
    contentDescription = contentDescription,
    placeholder = BannerPlaceholderPainter,
    error = BannerPlaceholderPainter,
    onError = {
      if (!remoteFailed && !remoteUrl.isNullOrBlank()) {
        remoteFailed = true
      }
    },
    contentScale = contentScale,
    modifier = modifier,
  )
}

@Composable
fun EquipmentPhotoBanner(
  item: EquipmentItem,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var remoteFailed by remember(item.code) { mutableStateOf(false) }
  val activeModelData: Any =
    if (!remoteFailed && !item.imageUrl.isNullOrBlank()) item.imageUrl else item.imageRes

  val imageModel =
    remember(item.code, activeModelData) {
      val builder =
        ImageRequest.Builder(context)
          .data(activeModelData)
          .precision(Precision.INEXACT)
          .crossfade(120)
      if (activeModelData is String) {
        builder.addHeader("User-Agent", "ChadormaluIndustrialApp/23.0 (Android)")
      }
      builder.build()
    }

  Box(modifier = modifier) {
    AsyncImage(
      model = imageModel,
      contentDescription = item.name,
      placeholder = BannerPlaceholderPainter,
      error = BannerPlaceholderPainter,
      onError = {
        if (!remoteFailed && !item.imageUrl.isNullOrBlank()) {
          remoteFailed = true
        }
      },
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color.Black.copy(alpha = 0.08f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.55f),
              ),
            ),
          ),
    )
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color.Black.copy(alpha = 0.68f),
      modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
    ) {
      Text(
        text = item.code,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = ChadormaluAmber.copy(alpha = 0.92f),
      modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
    ) {
      Text(
        text = item.category.label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1A1203),
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      )
    }
  }
}

@Composable
fun EquipmentDatasheetPane(
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf(EquipmentCategory.ALL) }
  var expandedCode by rememberSaveable { mutableStateOf<String?>(null) }

  val filteredItems =
    remember(searchQuery, selectedCategory) {
      val query = searchQuery.trim()
      EquipmentCatalog.items.mapNotNull { item ->
        val datasheet = EquipmentDatasheetRepository.findByCode(item.code) ?: return@mapNotNull null
        val matchesCategory =
          selectedCategory == EquipmentCategory.ALL || item.category == selectedCategory
        val matchesQuery =
          query.isEmpty() ||
            item.name.contains(query, ignoreCase = true) ||
            item.code.contains(query, ignoreCase = true) ||
            item.siemensKksCode.contains(query, ignoreCase = true) ||
            datasheet.modelName.contains(query, ignoreCase = true) ||
            datasheet.manufacturer.contains(query, ignoreCase = true) ||
            datasheet.standardOrCode.contains(query, ignoreCase = true) ||
            datasheet.specs.any {
              it.parameter.contains(query, ignoreCase = true) ||
                it.value.contains(query, ignoreCase = true)
            }
        if (matchesCategory && matchesQuery) item to datasheet else null
      }
    }

  Column(
    modifier = modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
      border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.35f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = null,
          tint = IndustrialCyan,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = "مرجع دیتاشیت فنی و کاتالوگ سازندگان (${filteredItems.size} تجهیز صنعتی و نیروگاهی)",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("جستجوی دیتاشیت (مدل KACO، SGT5، DEGER، VM600، Lufft، کد تجهیز...)") },
      leadingIcon = {
        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Rounded.Close, contentDescription = "پاک کردن جستجو")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth().testTag("datasheet_search_input"),
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EquipmentCategory.entries.forEach { category ->
        FilterChip(
          selected = selectedCategory == category,
          onClick = { selectedCategory = category },
          label = { Text(category.label, style = MaterialTheme.typography.labelMedium) },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("datasheet_filter_${category.name}"),
        )
      }
    }

    if (filteredItems.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = "دیتاشیتی با این مشخصات یافت نشد.",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(filteredItems, key = { it.first.code }) { (item, datasheet) ->
          val expanded = expandedCode == item.code
          DatasheetCard(
            item = item,
            datasheet = datasheet,
            expanded = expanded,
            onToggleExpand = {
              expandedCode = if (expanded) null else item.code
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DatasheetCard(
  item: EquipmentItem,
  datasheet: EquipmentDatasheet,
  expanded: Boolean,
  onToggleExpand: () -> Unit,
) {
  val context = LocalContext.current

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        1.dp,
        if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
      ),
    tonalElevation = if (expanded) 4.dp else 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("datasheet_card_${datasheet.equipmentCode}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleExpand),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        EquipmentPhotoBanner(
          item = item,
          modifier = Modifier.size(width = 108.dp, height = 84.dp).clip(RoundedCornerShape(14.dp)),
        )

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = datasheet.modelName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${item.code}  |  KKS: ${item.siemensKksCode}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = IndustrialCyan,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = datasheet.manufacturer,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = datasheet.standardOrCode,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }

        IconButton(
          onClick = onToggleExpand,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector =
              if (expanded) Icons.Rounded.KeyboardArrowUp
              else Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (expanded) "بستن جدول مشخصات" else "نمایش جدول مشخصات",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = datasheet.summary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              datasheet.specs.forEachIndexed { idx, spec ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Text(
                    text = spec.parameter,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(0.95f),
                  )
                  Text(
                    text = spec.value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.05f),
                  )
                }
                if (idx != datasheet.specs.lastIndex) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { copyDatasheetToClipboard(context, datasheet) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("datasheet_copy_${datasheet.equipmentCode}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("کپی مشخصات", style = MaterialTheme.typography.labelMedium)
            }

            Button(
              onClick = { openDatasheetSource(context, datasheet.referenceUrl) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("datasheet_source_${datasheet.equipmentCode}"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("منبع اینترنتی", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDatasheetBottomSheet(
  item: EquipmentItem,
  datasheet: EquipmentDatasheet,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 8.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      EquipmentPhotoBanner(
        item = item,
        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(18.dp)),
      )

      Text(
        text = datasheet.modelName,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = "${datasheet.manufacturer}  •  ${datasheet.standardOrCode}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )

      Text(
        text = datasheet.summary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          datasheet.specs.forEachIndexed { idx, spec ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Text(
                text = spec.parameter,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.95f),
              )
              Text(
                text = spec.value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1.05f),
              )
            }
            if (idx != datasheet.specs.lastIndex) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
            }
          }
        }
      }

      Text(
        text = "مرجع فنی: ${datasheet.referenceSource}",
        style = MaterialTheme.typography.labelSmall,
        color = EmeraldEco,
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { copyDatasheetToClipboard(context, datasheet) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("کپی دیتاشیت", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = { openDatasheetSource(context, datasheet.referenceUrl) },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("باز کردن منبع اینترنتی", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

private fun copyDatasheetToClipboard(context: Context, datasheet: EquipmentDatasheet) {
  val text =
    buildString {
      appendLine("${datasheet.equipmentCode} — ${datasheet.modelName}")
      appendLine("${datasheet.manufacturer} (${datasheet.standardOrCode})")
      appendLine(datasheet.summary)
      appendLine()
      datasheet.specs.forEach { appendLine("• ${it.parameter}: ${it.value}") }
      appendLine("Reference: ${datasheet.referenceUrl}")
    }
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
  clipboard?.setPrimaryClip(ClipData.newPlainText(datasheet.equipmentCode, text))
  Toast.makeText(context, "دیتاشیت ${datasheet.equipmentCode} کپی شد.", Toast.LENGTH_SHORT).show()
}

private fun openDatasheetSource(context: Context, url: String) {
  val launched =
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.isSuccess
  if (!launched) {
    Toast.makeText(context, "مرورگر برای باز کردن نشانی در دسترس نیست.", Toast.LENGTH_SHORT).show()
  }
}
