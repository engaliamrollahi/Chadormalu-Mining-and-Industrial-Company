package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PanoramaHorizontal
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.PanoramaCategory
import com.example.model.PanoramaHotspot
import com.example.model.PanoramaScene
import com.example.model.VirtualTourCatalog
import com.example.ui.components.SectionCrownHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun VirtualTourScreen(
  initialSceneId: String? = null,
  modifier: Modifier = Modifier,
) {
  var selectedCategoryName by rememberSaveable { mutableStateOf(PanoramaCategory.ALL.name) }
  val selectedCategory =
    remember(selectedCategoryName) {
      PanoramaCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: PanoramaCategory.ALL
    }
  val filteredScenes =
    remember(selectedCategory) { VirtualTourCatalog.filterByCategory(selectedCategory) }

  var selectedSceneId by rememberSaveable {
    mutableStateOf(initialSceneId ?: VirtualTourCatalog.scenes.first().id)
  }
  val activeScene =
    remember(selectedSceneId, filteredScenes) {
      filteredScenes.firstOrNull { it.id == selectedSceneId } ?: filteredScenes.firstOrNull()
        ?: VirtualTourCatalog.scenes.first()
    }

  var activeHotspotId by rememberSaveable(activeScene.id) {
    mutableStateOf(activeScene.hotspots.firstOrNull()?.id)
  }
  val activeHotspot =
    remember(activeScene, activeHotspotId) {
      activeScene.hotspots.firstOrNull { it.id == activeHotspotId }
    }

  var showFullscreen by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = modifier.fillMaxSize().testTag("virtual_tour_screen"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 960.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      BreadcrumbBar(items = listOf("خانه", "مجتمع صنعتی و معدنی", "تور مجازی و گالری پانوراما"))

      StaggeredEntrance(index = 0) {
        SectionCrownHeader(
          title = "تور مجازی و گالری پانورامای چادرملو",
          subtitle = "کاوش تعاملی با چرخش، بزرگ‌نمایی و نقاط اطلاعاتی تجهیزات معدن تا فولادسازی",
          icon = Icons.Rounded.PanoramaHorizontal,
          accentColor = EmeraldEco,
        )
      }

      // Category chips
      StaggeredEntrance(index = 1) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("virtual_tour_category_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PanoramaCategory.entries.forEach { cat ->
            val isSelected = cat == selectedCategory
            FilterChip(
              selected = isSelected,
              onClick = {
                selectedCategoryName = cat.name
                val firstInCat = VirtualTourCatalog.filterByCategory(cat).firstOrNull()
                if (firstInCat != null) selectedSceneId = firstInCat.id
              },
              label = { Text(cat.labelFa, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = EmeraldEco.copy(alpha = 0.2f),
                  selectedLabelColor = EmeraldEco,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("tour_cat_${cat.name.lowercase()}"),
            )
          }
        }
      }

      // Main Interactive Panorama Viewport
      StaggeredEntrance(index = 2) {
        InteractivePanoramaViewer(
          scene = activeScene,
          selectedHotspotId = activeHotspotId,
          onSelectHotspot = { activeHotspotId = it.id },
          onRequestFullscreen = { showFullscreen = true },
          modifier = Modifier.fillMaxWidth().height(270.dp),
        )
      }

      // Active Hotspot Info Card
      AnimatedVisibility(visible = activeHotspot != null) {
        activeHotspot?.let { hotspot ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("tour_active_hotspot_card"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(18.dp))
                  Text(
                    text = hotspot.titleFa,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = IndustrialCyan.copy(alpha = 0.16f),
                ) {
                  Text(
                    text = hotspot.specBadgeFa,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = IndustrialCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
              Text(
                text = hotspot.summaryFa,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Scene Details & Coordinates Card
      StaggeredEntrance(index = 3) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = activeScene.titleFa,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = activeScene.subtitleFa,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = ChadormaluAmber.copy(alpha = 0.18f),
              ) {
                Text(
                  text = "تصویرسازی مفهومی",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = ChadormaluAmber,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = activeScene.descriptionFa,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = EmeraldEco, modifier = Modifier.size(16.dp))
              Text(
                text = "${activeScene.locationFa} • ${activeScene.coordinatesFa} • ${activeScene.altitudeFa}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Panorama Gallery Strip
      StaggeredEntrance(index = 4) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "گالری صحنه‌های پانوراما (${filteredScenes.size} نما)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("virtual_tour_gallery_strip"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            filteredScenes.forEach { scene ->
              val isSelected = scene.id == activeScene.id
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border =
                  BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) EmeraldEco else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                  ),
                modifier =
                  Modifier
                    .width(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { selectedSceneId = scene.id }
                    .testTag("tour_scene_card_${scene.id}"),
              ) {
                Column {
                  Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
                    AsyncImage(
                      model = scene.imageRes,
                      contentDescription = scene.titleFa,
                      placeholder = if (LocalInspectionMode.current) painterResource(scene.imageRes) else null,
                      error = painterResource(scene.imageRes),
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = Color.Black.copy(alpha = 0.62f),
                      modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                    ) {
                      Text(
                        text = scene.category.labelFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                      )
                    }
                  }
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = scene.titleFa,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${scene.hotspots.size} نقطه تعاملی تجهیزات",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) EmeraldEco else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Honest Conceptual Artwork Notice
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(Icons.Rounded.Info, contentDescription = null, tint = ChadormaluAmber, modifier = Modifier.size(18.dp))
          Text(
            text = VirtualTourCatalog.HONEST_MEDIA_NOTE_FA,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  if (showFullscreen) {
    Dialog(
      onDismissRequest = { showFullscreen = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        InteractivePanoramaViewer(
          scene = activeScene,
          selectedHotspotId = activeHotspotId,
          onSelectHotspot = { activeHotspotId = it.id },
          onRequestFullscreen = null,
          modifier = Modifier.fillMaxSize(),
        )
        IconButton(
          onClick = { showFullscreen = false },
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .padding(16.dp)
              .background(Color.Black.copy(alpha = 0.6f), CircleShape)
              .testTag("tour_close_fullscreen"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "بستن تمام‌صفحه", tint = Color.White)
        }
      }
    }
  }
}

@Composable
private fun InteractivePanoramaViewer(
  scene: PanoramaScene,
  selectedHotspotId: String?,
  onSelectHotspot: (PanoramaHotspot) -> Unit,
  onRequestFullscreen: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  var zoom by remember(scene.id) { mutableFloatStateOf(1.35f) }
  var panFractionX by remember(scene.id) { mutableFloatStateOf(0.5f) } // 0..1 across overflow
  var panFractionY by remember(scene.id) { mutableFloatStateOf(0.5f) }
  var autoPan by remember(scene.id) { mutableStateOf(false) }
  var panDirection by remember(scene.id) { mutableFloatStateOf(1f) }

  LaunchedEffect(autoPan, scene.id) {
    while (autoPan) {
      delay(32L)
      val next = panFractionX + panDirection * 0.0045f
      if (next >= 1f) {
        panFractionX = 1f
        panDirection = -1f
      } else if (next <= 0f) {
        panFractionX = 0f
        panDirection = 1f
      } else {
        panFractionX = next
      }
    }
  }

  val headingDeg = (panFractionX * 360f).roundToInt().coerceIn(0, 360)

  BoxWithConstraints(
    modifier =
      modifier
        .clip(RoundedCornerShape(22.dp))
        .background(Color(0xFF0A111A))
        .border(1.dp, EmeraldEco.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
        .testTag("virtual_tour_viewport"),
  ) {
    val density = LocalDensity.current
    val viewW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
    val viewH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

    // Maintain wide panoramic canvas inside viewport (16:9 image scaled by zoom + extra horizontal sweep)
    val baseAspect = 16f / 9f
    val renderedW = maxOf(viewW * zoom, viewH * baseAspect * zoom)
    val renderedH = maxOf(viewH * zoom, renderedW / baseAspect)
    val maxOffsetX = (renderedW - viewW).coerceAtLeast(0f)
    val maxOffsetY = (renderedH - viewH).coerceAtLeast(0f)
    val offsetX = -panFractionX * maxOffsetX
    val offsetY = -panFractionY * maxOffsetY

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .pointerInput(scene.id) {
            detectTransformGestures { _, pan, gestureZoom, _ ->
              autoPan = false
              val nextZoom = (zoom * gestureZoom).coerceIn(1.05f, 2.6f)
              zoom = nextZoom
              val curRenderedW = maxOf(viewW * nextZoom, viewH * baseAspect * nextZoom)
              val curRenderedH = maxOf(viewH * nextZoom, curRenderedW / baseAspect)
              val curMaxX = (curRenderedW - viewW).coerceAtLeast(1f)
              val curMaxY = (curRenderedH - viewH).coerceAtLeast(1f)
              panFractionX = (panFractionX - pan.x / curMaxX).coerceIn(0f, 1f)
              panFractionY = (panFractionY - pan.y / curMaxY).coerceIn(0f, 1f)
            }
          },
    ) {
      val imageWdp = with(density) { renderedW.toDp() }
      val imageHdp = with(density) { renderedH.toDp() }

      AsyncImage(
        model = scene.imageRes,
        contentDescription = scene.titleFa,
        placeholder = if (LocalInspectionMode.current) painterResource(scene.imageRes) else null,
        error = painterResource(scene.imageRes),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(width = imageWdp, height = imageHdp)
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) },
      )

      // Interactive Hotspot Pins
      scene.hotspots.forEach { spot ->
        val pinX = offsetX + spot.xFraction * renderedW
        val pinY = offsetY + spot.yFraction * renderedH
        val isVisible = pinX in -32f..(viewW + 32f) && pinY in -32f..(viewH + 32f)
        if (isVisible) {
          val isSelected = spot.id == selectedHotspotId
          Box(
            modifier =
              Modifier
                .offset { IntOffset((pinX - 24.dp.toPx()).roundToInt(), (pinY - 24.dp.toPx()).roundToInt()) }
                .size(48.dp)
                .clickable { onSelectHotspot(spot) }
                .testTag("tour_hotspot_${spot.id}"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .size(if (isSelected) 30.dp else 24.dp)
                  .background(
                    if (isSelected) EmeraldEco else Color.Black.copy(alpha = 0.65f),
                    CircleShape,
                  )
                  .border(2.dp, if (isSelected) Color.White else IndustrialCyan, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Box(modifier = Modifier.size(8.dp).background(Color.White, CircleShape))
            }
          }
        }
      }
    }

    // Top scrim & compass HUD
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(64.dp)
          .align(Alignment.TopCenter)
          .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent))),
    )
    Row(
      modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.58f)) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Rounded.Explore, contentDescription = null, tint = IndustrialCyan, modifier = Modifier.size(14.dp))
          Text("زاویه دید $headingDeg°", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
      }
      Surface(shape = RoundedCornerShape(10.dp), color = ChadormaluAmber.copy(alpha = 0.85f)) {
        Text(
          text = "پانورامای مفهومی",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = Color.Black,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
        )
      }
    }

    // Bottom interactive toolbar (Zoom / Auto-Pan / Fullscreen)
    Row(
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .padding(10.dp)
          .background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(24.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(
        onClick = { autoPan = !autoPan },
        modifier = Modifier.testTag("tour_autopan_toggle"),
      ) {
        Icon(
          imageVector = if (autoPan) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = if (autoPan) "توقف حرکت خودکار" else "شروع حرکت پانوراما",
          tint = if (autoPan) EmeraldEco else Color.White,
        )
      }
      IconButton(
        onClick = { zoom = (zoom + 0.25f).coerceAtMost(2.6f) },
        modifier = Modifier.testTag("tour_zoom_in"),
      ) {
        Icon(Icons.Rounded.ZoomIn, contentDescription = "بزرگ‌نمایی", tint = Color.White)
      }
      IconButton(
        onClick = { zoom = (zoom - 0.25f).coerceAtLeast(1.05f) },
        modifier = Modifier.testTag("tour_zoom_out"),
      ) {
        Icon(Icons.Rounded.ZoomOut, contentDescription = "کوچک‌نمایی", tint = Color.White)
      }
      if (onRequestFullscreen != null) {
        IconButton(
          onClick = onRequestFullscreen,
          modifier = Modifier.testTag("tour_open_fullscreen"),
        ) {
          Icon(Icons.Rounded.Fullscreen, contentDescription = "نمای تمام‌صفحه", tint = Color.White)
        }
      }
    }
  }
}
