package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughWorldSpec
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.MapnaCyan
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun WalkthroughMinimapRadar(
  world: WalkthroughWorldSpec,
  playerX: Float,
  playerY: Float,
  playerHeadingRad: Float,
  vehicleX: Float,
  vehicleY: Float,
  cameraYawDeg: Float,
  activePoiId: String?,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = CircleShape,
    color = Color(0xCC061322),
    border = BorderStroke(2.dp, world.accentColor.copy(alpha = 0.72f)),
    shadowElevation = 6.dp,
    modifier = modifier.size(104.dp).testTag("walkthrough_minimap"),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f
      val radarR = size.minDimension * 0.5f
      val scale = radarR / 280f
      val yawRad = Math.toRadians(cameraYawDeg.toDouble())
      val cosY = cos(yawRad).toFloat()
      val sinY = sin(yawRad).toFloat()

      fun mapPt(wx: Float, wy: Float): Offset {
        val dx = wx - playerX
        val dy = wy - playerY
        val rx = (dx * cosY - dy * sinY) * scale
        val ry = (dx * sinY + dy * cosY) * scale
        val d = hypot(rx, ry)
        return if (d > radarR - 5f) {
          Offset(cx + rx * (radarR - 5f) / d, cy + ry * (radarR - 5f) / d)
        } else {
          Offset(cx + rx, cy + ry)
        }
      }

      // Subtle radar rings
      drawCircle(Color.White.copy(alpha = 0.08f), radius = radarR * 0.5f, center = Offset(cx, cy), style = Stroke(1f))
      drawCircle(Color.White.copy(alpha = 0.14f), radius = radarR, center = Offset(cx, cy), style = Stroke(1f))

      // Roads
      for (road in world.roads) {
        if (road.points.size < 2) continue
        val path =
          Path().apply {
            val f = mapPt(road.points.first().first, road.points.first().second)
            moveTo(f.x, f.y)
            for (i in 1 until road.points.size) {
              val p = mapPt(road.points[i].first, road.points[i].second)
              lineTo(p.x, p.y)
            }
          }
        drawPath(path, Color(0xFF94A3B8).copy(alpha = 0.55f), style = Stroke(width = 3.2f))
      }

      // Structure dots
      for (s in world.structures) {
        if (!s.collidable) continue
        val sp = mapPt(s.x, s.y)
        drawCircle(s.roofColor.copy(alpha = 0.72f), radius = 2.6f, center = sp)
      }

      // POI diamonds
      for (poi in world.pois) {
        val pp = mapPt(poi.x, poi.y)
        val isAct = poi.id == activePoiId
        drawCircle(poi.accentColor, radius = if (isAct) 5f else 3.4f, center = pp)
        if (isAct) {
          drawCircle(Color.White, radius = 5f, center = pp, style = Stroke(1.3f))
        }
      }

      // Vehicle dot
      val vp = mapPt(vehicleX, vehicleY)
      drawCircle(Color(0xFFF8FAFC), radius = 3.6f, center = vp)
      drawCircle(ChadormaluAmber, radius = 3.6f, center = vp, style = Stroke(1.3f))

      // North indicator dot on rim
      val northPos = Offset(cx + (-sinY) * (radarR - 4f), cy + (-cosY) * (radarR - 4f))
      drawCircle(Color(0xFFEF4444), radius = 3.8f, center = northPos)

      // Player heading arrow at center
      val deg = Math.toDegrees(playerHeadingRad.toDouble()).toFloat() + cameraYawDeg + 90f
      rotate(degrees = deg, pivot = Offset(cx, cy)) {
        val arrow =
          Path().apply {
            moveTo(cx, cy - 7f)
            lineTo(cx + 5f, cy + 5f)
            lineTo(cx, cy + 2f)
            lineTo(cx - 5f, cy + 5f)
            close()
          }
        drawPath(arrow, Color(0xFF22D3EE))
        drawPath(arrow, Color.White, style = Stroke(1.1f))
      }
    }
  }
}

@Composable
fun VirtualWalkJoystick(
  onVectorChanged: (Offset) -> Unit,
  modifier: Modifier = Modifier,
) {
  val sizeDp = 128.dp
  val maxOffsetPx = with(LocalDensity.current) { 40.dp.toPx() }
  var thumb by remember { mutableStateOf(Offset.Zero) }

  Surface(
    shape = CircleShape,
    color = Color(0x88061322),
    border = BorderStroke(1.8.dp, Color(0xFF38BDF8).copy(alpha = 0.52f)),
    modifier =
      modifier
        .size(sizeDp)
        .testTag("walkthrough_joystick")
        .pointerInput(Unit) {
          detectDragGestures(
            onDragEnd = {
              thumb = Offset.Zero
              onVectorChanged(Offset.Zero)
            },
            onDragCancel = {
              thumb = Offset.Zero
              onVectorChanged(Offset.Zero)
            },
            onDrag = { change, dragAmount ->
              change.consume()
              val candidate = thumb + dragAmount
              val d = hypot(candidate.x, candidate.y)
              val clamped =
                if (d > maxOffsetPx && d > 0.001f) {
                  Offset(candidate.x * maxOffsetPx / d, candidate.y * maxOffsetPx / d)
                } else {
                  candidate
                }
              thumb = clamped
              onVectorChanged(Offset(clamped.x / maxOffsetPx, clamped.y / maxOffsetPx))
            },
          )
        },
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f
      val ringR = size.minDimension * 0.36f
      drawCircle(Color.White.copy(alpha = 0.10f), radius = ringR, center = Offset(cx, cy), style = Stroke(1.5f))
      // Directional ticks
      drawLine(Color.White.copy(alpha = 0.25f), Offset(cx, cy - ringR - 6f), Offset(cx, cy - ringR + 4f), 2f)
      drawLine(Color.White.copy(alpha = 0.25f), Offset(cx, cy + ringR - 4f), Offset(cx, cy + ringR + 6f), 2f)
      drawLine(Color.White.copy(alpha = 0.25f), Offset(cx - ringR - 6f, cy), Offset(cx - ringR + 4f, cy), 2f)
      drawLine(Color.White.copy(alpha = 0.25f), Offset(cx + ringR - 4f, cy), Offset(cx + ringR + 6f, cy), 2f)

      val knobCenter = Offset(cx + thumb.x, cy + thumb.y)
      val active = hypot(thumb.x, thumb.y) > 4f
      drawCircle(
        color = if (active) Color(0xFF0EA5E9).copy(alpha = 0.92f) else Color(0xFF1E3A5F).copy(alpha = 0.92f),
        radius = 22.dp.toPx(),
        center = knobCenter,
      )
      drawCircle(
        color = Color.White.copy(alpha = if (active) 0.9f else 0.5f),
        radius = 22.dp.toPx(),
        center = knobCenter,
        style = Stroke(2.2.dp.toPx()),
      )
    }
  }
}

@Composable
fun WalkthroughCameraControlsColumn(
  dayPhase: WalkthroughDayPhase,
  aerialOverlayEnabled: Boolean,
  onCycleDayPhase: () -> Unit,
  onToggleAerialOverlay: () -> Unit,
  onRotateLeft: () -> Unit,
  onRotateRight: () -> Unit,
  onZoomIn: () -> Unit,
  onZoomOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val phaseIcon =
    when (dayPhase) {
      WalkthroughDayPhase.DAY -> Icons.Rounded.WbSunny
      WalkthroughDayPhase.SUNSET -> Icons.Rounded.WbTwilight
      WalkthroughDayPhase.NIGHT -> Icons.Rounded.DarkMode
    }
  val phaseColor =
    when (dayPhase) {
      WalkthroughDayPhase.DAY -> Color(0xFFFACC15)
      WalkthroughDayPhase.SUNSET -> Color(0xFFFB923C)
      WalkthroughDayPhase.NIGHT -> Color(0xFF93C5FD)
    }

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = Color(0xB8061322),
    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.35f)),
    modifier = modifier,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(onClick = onCycleDayPhase, modifier = Modifier.testTag("walkthrough_day_phase_button")) {
        Icon(phaseIcon, contentDescription = "چرخه روز و شب (${dayPhase.titleFa})", tint = phaseColor, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onToggleAerialOverlay, modifier = Modifier.testTag("walkthrough_aerial_overlay_button")) {
        Icon(
          Icons.Rounded.Layers,
          contentDescription = "لایه هوایی گوگل",
          tint = if (aerialOverlayEnabled) EmeraldEco else Color(0xFF94A3B8),
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onRotateLeft, modifier = Modifier.testTag("walkthrough_rotate_left_button")) {
        Icon(Icons.Rounded.RotateLeft, contentDescription = "چرخش دوربین به چپ", tint = Color.White, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onRotateRight, modifier = Modifier.testTag("walkthrough_rotate_right_button")) {
        Icon(Icons.Rounded.RotateRight, contentDescription = "چرخش دوربین به راست", tint = Color.White, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onZoomIn, modifier = Modifier.testTag("walkthrough_zoom_in_button")) {
        Icon(Icons.Rounded.Add, contentDescription = "بزرگ‌نمایی", tint = MapnaCyan, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onZoomOut, modifier = Modifier.testTag("walkthrough_zoom_out_button")) {
        Icon(Icons.Rounded.Remove, contentDescription = "کوچک‌نمایی", tint = MapnaCyan, modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
fun WalkthroughActionButtonsCluster(
  isSprinting: Boolean,
  nearVehicle: Boolean,
  inVehicle: Boolean,
  nearPoiTitle: String?,
  onToggleSprint: () -> Unit,
  onToggleVehicle: () -> Unit,
  onInspectPoi: () -> Unit,
  onOpenFastTravel: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.End,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (nearPoiTitle != null) {
      Surface(
        onClick = onInspectPoi,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xE60E7490),
        border = BorderStroke(1.2.dp, Color(0xFF67E8F9)),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_inspect_poi_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Rounded.Info, contentDescription = "اطلاعات بخش", tint = Color.White, modifier = Modifier.size(18.dp))
          Text("بازرسی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }
    }

    if (nearVehicle || inVehicle) {
      Surface(
        onClick = onToggleVehicle,
        shape = RoundedCornerShape(16.dp),
        color = if (inVehicle) Color(0xE6B45309) else Color(0xE6065F46),
        border = BorderStroke(1.2.dp, if (inVehicle) ChadormaluAmber else EmeraldEco),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_vehicle_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            if (inVehicle) Icons.Rounded.DirectionsWalk else Icons.Rounded.DirectionsCar,
            contentDescription = if (inVehicle) "پیاده شدن" else "سوار شدن به خودرو",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Text(
            if (inVehicle) "پیاده شو" else "سوار شو",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Surface(
        onClick = onOpenFastTravel,
        shape = CircleShape,
        color = Color(0xD60F2136),
        border = BorderStroke(1.2.dp, MapnaCyan.copy(alpha = 0.72f)),
        modifier = Modifier.size(50.dp).testTag("walkthrough_teleport_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.NearMe, contentDescription = "پرش سریع به بخش‌ها", tint = MapnaCyan, modifier = Modifier.size(22.dp))
        }
      }

      Surface(
        onClick = onToggleSprint,
        shape = CircleShape,
        color = if (isSprinting) Color(0xE6D97706) else Color(0xD60F2136),
        border = BorderStroke(1.4.dp, if (isSprinting) Color(0xFFFDE047) else Color(0xFF94A3B8).copy(alpha = 0.65f)),
        modifier = Modifier.size(50.dp).testTag("walkthrough_sprint_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            if (inVehicle) Icons.Rounded.DirectionsCar else Icons.Rounded.DirectionsRun,
            contentDescription = if (isSprinting) "توقف دویدن سریع" else "حرکت سریع",
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}
