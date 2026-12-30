package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughWorldSpec
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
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
  val northPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }

  Surface(
    shape = CircleShape,
    color = Color(0xDC061322),
    border = BorderStroke(1.8.dp, world.accentColor.copy(alpha = 0.8f)),
    shadowElevation = 8.dp,
    modifier = modifier.size(74.dp).testTag("walkthrough_minimap"),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
      val cx = size.width * 0.5f
      val cy = size.height * 0.5f
      val radarR = size.minDimension * 0.5f
      val radarWorldRange = (maxOf(world.worldHalfWidth, world.worldHalfDepth) * 0.68f).coerceAtLeast(320f)
      val scale = radarR / radarWorldRange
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

      // Soft radar glass concentric rings & crosshair
      drawCircle(
        brush = Brush.radialGradient(listOf(world.accentColor.copy(alpha = 0.14f), Color.Transparent), Offset(cx, cy), radarR),
        radius = radarR,
        center = Offset(cx, cy),
      )
      drawCircle(Color.White.copy(alpha = 0.10f), radius = radarR * 0.52f, center = Offset(cx, cy), style = Stroke(1f))
      drawCircle(Color.White.copy(alpha = 0.18f), radius = radarR, center = Offset(cx, cy), style = Stroke(1f))
      drawLine(Color.White.copy(alpha = 0.08f), Offset(cx - radarR, cy), Offset(cx + radarR, cy), 1f)
      drawLine(Color.White.copy(alpha = 0.08f), Offset(cx, cy - radarR), Offset(cx, cy + radarR), 1f)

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
        drawPath(path, Color(0xFF94A3B8).copy(alpha = 0.55f), style = Stroke(width = 2.6f))
      }

      // Structure footprints
      for (s in world.structures) {
        if (!s.collidable) continue
        val sp = mapPt(s.x, s.y)
        drawCircle(s.roofColor.copy(alpha = 0.65f), radius = 2.2f, center = sp)
      }

      // POI diamonds
      for (poi in world.pois) {
        val pp = mapPt(poi.x, poi.y)
        val isAct = poi.id == activePoiId
        drawCircle(poi.accentColor, radius = if (isAct) 4.6f else 3.1f, center = pp)
        if (isAct) {
          drawCircle(Color.White, radius = 4.6f, center = pp, style = Stroke(1.3f))
        }
      }

      // Vehicle dot
      val vp = mapPt(vehicleX, vehicleY)
      drawCircle(Color(0xFFF8FAFC), radius = 3.2f, center = vp)
      drawCircle(ChadormaluAmber, radius = 3.2f, center = vp, style = Stroke(1.4f))

      // Rotating North pill badge on rim
      val northPos = Offset(cx + (-sinY) * (radarR - 6f), cy + (-cosY) * (radarR - 6f))
      drawCircle(Color(0xFFEF4444), radius = 6.2f, center = northPos)
      northPaint.textSize = 8.5f * density
      drawIntoCanvas { canvas ->
        canvas.nativeCanvas.drawText("N", northPos.x, northPos.y + northPaint.textSize * 0.34f, northPaint)
      }

      // Player heading arrow at center
      val deg = Math.toDegrees(playerHeadingRad.toDouble()).toFloat() + cameraYawDeg + 90f
      rotate(degrees = deg, pivot = Offset(cx, cy)) {
        val arrow =
          Path().apply {
            moveTo(cx, cy - 6.8f)
            lineTo(cx + 4.8f, cy + 4.8f)
            lineTo(cx, cy + 2f)
            lineTo(cx - 4.8f, cy + 4.8f)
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
  val sizeDp = 104.dp
  val maxOffsetPx = with(LocalDensity.current) { 32.dp.toPx() }
  var thumb by remember { mutableStateOf(Offset.Zero) }

  Surface(
    shape = CircleShape,
    color = Color(0x88061322),
    border = BorderStroke(1.6.dp, Color(0xFF38BDF8).copy(alpha = 0.58f)),
    shadowElevation = 6.dp,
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
      drawCircle(Color.White.copy(alpha = 0.12f), radius = ringR, center = Offset(cx, cy), style = Stroke(1.5f))

      // Directional chevron hints
      val chevColor = Color(0xFFBAE6FD).copy(alpha = 0.55f)
      val cOff = ringR + 2f
      val chSz = 4.5f * density
      drawPath(Path().apply { moveTo(cx - chSz, cy - cOff + chSz * 0.5f); lineTo(cx, cy - cOff - chSz * 0.5f); lineTo(cx + chSz, cy - cOff + chSz * 0.5f) }, chevColor, style = Stroke(2f, cap = StrokeCap.Round))
      drawPath(Path().apply { moveTo(cx - chSz, cy + cOff - chSz * 0.5f); lineTo(cx, cy + cOff + chSz * 0.5f); lineTo(cx + chSz, cy + cOff - chSz * 0.5f) }, chevColor, style = Stroke(2f, cap = StrokeCap.Round))
      drawPath(Path().apply { moveTo(cx - cOff + chSz * 0.5f, cy - chSz); lineTo(cx - cOff - chSz * 0.5f, cy); lineTo(cx - cOff + chSz * 0.5f, cy + chSz) }, chevColor, style = Stroke(2f, cap = StrokeCap.Round))
      drawPath(Path().apply { moveTo(cx + cOff - chSz * 0.5f, cy - chSz); lineTo(cx + cOff + chSz * 0.5f, cy); lineTo(cx + cOff - chSz * 0.5f, cy + chSz) }, chevColor, style = Stroke(2f, cap = StrokeCap.Round))

      val knobCenter = Offset(cx + thumb.x, cy + thumb.y)
      val active = hypot(thumb.x, thumb.y) > 4f
      val knobR = 20.dp.toPx()
      if (active) {
        drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.28f), radius = knobR * 1.35f, center = knobCenter)
      }
      drawCircle(
        color = if (active) Color(0xFF0EA5E9).copy(alpha = 0.94f) else Color(0xFF1E3A5F).copy(alpha = 0.92f),
        radius = knobR,
        center = knobCenter,
      )
      drawCircle(
        color = Color.White.copy(alpha = if (active) 0.95f else 0.55f),
        radius = knobR,
        center = knobCenter,
        style = Stroke(2.2.dp.toPx()),
      )
    }
  }
}

@Composable
fun WalkthroughSpeedometerDial(
  speedKmh: Int,
  inVehicle: Boolean,
  isSprinting: Boolean,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val maxSpeed = if (inVehicle) 60f else 14f
  val fraction = (speedKmh.toFloat() / maxSpeed).coerceIn(0f, 1f)
  val modeLabel =
    when {
      speedKmh == 0 -> "ایستاده"
      inVehicle && isSprinting -> "توربو"
      inVehicle -> "پیکاپ"
      isSprinting -> "دویدن"
      else -> "پیاده"
    }
  val gaugeColor =
    when {
      inVehicle && isSprinting -> ChadormaluAmber
      inVehicle -> EmeraldEco
      isSprinting -> Color(0xFFFACC15)
      else -> accent
    }

  Surface(
    shape = CircleShape,
    color = Color(0xD8061322),
    border = BorderStroke(1.2.dp, gaugeColor.copy(alpha = 0.65f)),
    shadowElevation = 6.dp,
    modifier = modifier.size(64.dp).testTag("walkthrough_speedometer"),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
        val stroke = 4.5.dp.toPx()
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(stroke * 0.5f, stroke * 0.5f)
        drawArc(
          color = Color.White.copy(alpha = 0.14f),
          startAngle = 140f,
          sweepAngle = 260f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
          color = gaugeColor,
          startAngle = 140f,
          sweepAngle = 260f * fraction.coerceAtLeast(0.03f),
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = speedKmh.toString(),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          lineHeight = 16.sp,
        )
        Text(
          text = "km/h",
          style = MaterialTheme.typography.labelSmall,
          fontSize = 8.sp,
          color = Color(0xFF93C5FD),
          lineHeight = 9.sp,
        )
        Text(
          text = modeLabel,
          style = MaterialTheme.typography.labelSmall,
          fontSize = 8.5.sp,
          fontWeight = FontWeight.Bold,
          color = gaugeColor,
          lineHeight = 10.sp,
        )
      }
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
    shape = RoundedCornerShape(18.dp),
    color = Color(0xDD061322),
    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.42f)),
    shadowElevation = 6.dp,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(onClick = onCycleDayPhase, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_day_phase_button")) {
        Icon(phaseIcon, contentDescription = "چرخه روز و شب (${dayPhase.titleFa})", tint = phaseColor, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onToggleAerialOverlay, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_aerial_overlay_button")) {
        Icon(
          Icons.Rounded.Layers,
          contentDescription = if (aerialOverlayEnabled) "تغییر به نمای ۳بعدی تعقیبی" else "تغییر به نمای هوایی ۳بعدی",
          tint = if (aerialOverlayEnabled) EmeraldEco else IndustrialCyan,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onRotateLeft, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_rotate_left_button")) {
        Icon(Icons.AutoMirrored.Rounded.RotateLeft, contentDescription = "چرخش دوربین به چپ", tint = Color.White, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onRotateRight, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_rotate_right_button")) {
        Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = "چرخش دوربین به راست", tint = Color.White, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onZoomIn, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_zoom_in_button")) {
        Icon(Icons.Rounded.Add, contentDescription = "بزرگ‌نمایی", tint = IndustrialCyan, modifier = Modifier.size(20.dp))
      }
      IconButton(onClick = onZoomOut, modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_zoom_out_button")) {
        Icon(Icons.Rounded.Remove, contentDescription = "کوچک‌نمایی", tint = IndustrialCyan, modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
fun WalkthroughActionButtonsCluster(
  speedKmh: Int,
  accent: Color,
  isSprinting: Boolean,
  nearVehicle: Boolean,
  inVehicle: Boolean,
  nearPoiTitle: String?,
  onToggleSprint: () -> Unit,
  onJump: () -> Unit = {},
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
        color = Color(0xE80E7490),
        border = BorderStroke(1.2.dp, Color(0xFF67E8F9)),
        shadowElevation = 6.dp,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_inspect_poi_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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
        color = if (inVehicle) Color(0xE8B45309) else Color(0xE8065F46),
        border = BorderStroke(1.2.dp, if (inVehicle) ChadormaluAmber else EmeraldEco),
        shadowElevation = 6.dp,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("walkthrough_vehicle_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            if (inVehicle) Icons.AutoMirrored.Rounded.DirectionsWalk else Icons.Rounded.DirectionsCar,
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

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.Bottom,
    ) {
      WalkthroughSpeedometerDial(
        speedKmh = speedKmh,
        inVehicle = inVehicle,
        isSprinting = isSprinting,
        accent = accent,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
          onClick = onOpenFastTravel,
          shape = CircleShape,
          color = Color(0xDC0F2136),
          border = BorderStroke(1.2.dp, IndustrialCyan.copy(alpha = 0.78f)),
          shadowElevation = 6.dp,
          modifier = Modifier.size(48.dp).testTag("walkthrough_teleport_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.NearMe, contentDescription = "پرش سریع به بخش‌ها", tint = IndustrialCyan, modifier = Modifier.size(20.dp))
          }
        }

        if (!inVehicle) {
          Surface(
            onClick = onJump,
            shape = CircleShape,
            color = Color(0xDC0E7490),
            border = BorderStroke(1.3.dp, Color(0xFF67E8F9)),
            shadowElevation = 6.dp,
            modifier = Modifier.size(48.dp).testTag("walkthrough_jump_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.ArrowUpward, contentDescription = "پرش", tint = Color.White, modifier = Modifier.size(20.dp))
            }
          }
        }

        Surface(
          onClick = onToggleSprint,
          shape = CircleShape,
          color = if (isSprinting) Color(0xEAD97706) else Color(0xDC0F2136),
          border = BorderStroke(1.4.dp, if (isSprinting) Color(0xFFFDE047) else Color(0xFF94A3B8).copy(alpha = 0.65f)),
          shadowElevation = 6.dp,
          modifier = Modifier.size(48.dp).testTag("walkthrough_sprint_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              if (inVehicle) Icons.Rounded.DirectionsCar else if (isSprinting) Icons.AutoMirrored.Rounded.DirectionsRun else Icons.AutoMirrored.Rounded.DirectionsWalk,
              contentDescription = if (isSprinting) "تغییر به پیاده‌روی" else "تغییر به دویدن",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}
