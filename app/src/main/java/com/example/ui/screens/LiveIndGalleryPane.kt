package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Precision
import com.example.data.IndGalleryPhoto
import com.example.data.IndGalleryRepository
import com.example.ui.components.SubSectionBackBar
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import kotlinx.coroutines.launch

@Composable
fun LiveIndGalleryPane(
  onBack: () -> Unit,
  onOpenInWebView: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val galleryState by IndGalleryRepository.state.collectAsState()
  var selectedPhoto by remember { mutableStateOf<IndGalleryPhoto?>(null) }

  BackHandler {
    if (selectedPhoto != null) selectedPhoto = null else onBack()
  }

  LaunchedEffect(Unit) {
    IndGalleryRepository.ensureLoadedFromCache(context)
    IndGalleryRepository.syncGallery(context, forceRefresh = false)
  }

  Box(
    modifier = modifier.fillMaxSize().testTag("live_ind_gallery_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 920.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SubSectionBackBar(
        title = "گالری زنده تصاویر مجتمع صنعتی",
        backLabel = "بازگشت به بخش سامانه‌های سازمانی",
        onBackClick = onBack,
        testTag = "live_gallery_back_button",
      )

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.38f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              tint = EmeraldEco,
              modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "همگام‌سازی مستقیم از ind.chadormalu.ir/gallery",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (galleryState.photos.isNotEmpty()) {
                    "${galleryState.photos.size} تصویر دریافت و در بخش‌های مختلف اعمال شد"
                  } else {
                    "با اتصال اینترنت داخلی، تمام تصاویر گالری مجتمع صنعتی دریافت و در بخش‌های برنامه نمایش داده می‌شوند"
                  },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                scope.launch { IndGalleryRepository.syncGallery(context, forceRefresh = true) }
              },
              enabled = !galleryState.isLoading,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("live_gallery_sync_btn"),
            ) {
              if (galleryState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("در حال دریافت...")
              } else {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("بروزرسانی تصاویر")
              }
            }
            OutlinedButton(
              onClick = onOpenInWebView,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("live_gallery_webview_btn"),
            ) {
              Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("باز کردن در مرورگر")
            }
          }

          galleryState.errorMessage?.let { err ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(10.dp),
              )
            }
          }
        }
      }

      if (galleryState.photos.isNotEmpty()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val cols = if (maxWidth >= 640.dp) 3 else 2
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            galleryState.photos.chunked(cols).forEach { rowPhotos ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowPhotos.forEach { photo ->
                  GalleryPhotoCard(
                    photo = photo,
                    onClick = { selectedPhoto = photo },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(cols - rowPhotos.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }
    }
  }

  selectedPhoto?.let { photo ->
    Dialog(onDismissRequest = { selectedPhoto = null }) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MapnaCyan.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = photo.sectionTag,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MapnaCyan,
            )
            IconButton(
              onClick = { selectedPhoto = null },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "بستن پیش‌نمایش تصویر")
            }
          }
          AsyncImage(
            model =
              ImageRequest.Builder(context)
                .data(photo.imageUrl)
                .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) ChadormaluApp/35.0")
                .crossfade(true)
                .build(),
            contentDescription = photo.title,
            placeholder = ColorPainter(Color(0xFF152233)),
            error = ColorPainter(Color(0xFF152233)),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(14.dp)),
          )
          Text(
            text = photo.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun GalleryPhotoCard(
  photo: IndGalleryPhoto,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val req =
    remember(photo.imageUrl) {
      ImageRequest.Builder(context)
        .data(photo.imageUrl)
        .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) ChadormaluApp/35.0")
        .precision(Precision.INEXACT)
        .crossfade(120)
        .build()
    }
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
    modifier = modifier.minimumInteractiveComponentSize().clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        AsyncImage(
          model = req,
          contentDescription = photo.title,
          placeholder = ColorPainter(Color(0xFF152233)),
          error = ColorPainter(Color(0xFF152233)),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize().background(
              Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))),
            ),
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = EmeraldEco.copy(alpha = 0.88f),
          modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
        ) {
          Text(
            text = photo.sectionTag,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        text = photo.title,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
      )
    }
  }
}
