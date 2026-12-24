package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughPoi
import com.example.model.WalkthroughStructure
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class WalkthroughDustParticle(
  val x: Float,
  val y: Float,
  val life: Float,
  val size: Float,
)

data class WalkthroughEntityState(
  val playerX: Float,
  val playerY: Float,
  val playerHeadingRad: Float,
  val walkCycle: Float,
  val isMoving: Boolean,
  val isSprinting: Boolean,
  val inVehicle: Boolean,
  val vehicleX: Float,
  val vehicleY: Float,
  val vehicleHeadingRad: Float,
  val cameraX: Float,
  val cameraY: Float,
  val cameraYawDeg: Float,
  val zoom: Float,
  val pulseTime: Float,
  val dayPhase: WalkthroughDayPhase,
  val showAerialOverlay: Boolean,
  val activePoiId: String?,
  val dust: List<WalkthroughDustParticle>,
)

private const val ISO_PITCH = 0.54f

private fun projectPoint(
  wx: Float,
  wy: Float,
  wz: Float,
  camX: Float,
  camY: Float,
  cosYaw: Float,
  sinYaw: Float,
  zoom: Float,
  cx: Float,
  cy: Float,
): Offset {
  val dx = wx - camX
  val dy = wy - camY
  val rx = dx * cosYaw - dy * sinYaw
  val ry = dx * sinYaw + dy * cosYaw
  return Offset(
    x = cx + rx * zoom,
    y = cy + ry * ISO_PITCH * zoom - wz * zoom,
  )
}

private fun depthKey(wx: Float, wy: Float, sinYaw: Float, cosYaw: Float): Float =
  wx * sinYaw + wy * cosYaw

@Composable
fun LiveWalkthroughCanvas(
  world: WalkthroughWorldSpec,
  state: WalkthroughEntityState,
  modifier: Modifier = Modifier,
) {
  val aerialBitmap = ImageBitmap.imageResource(id = world.aerialRenderRes)

  Canvas(modifier = modifier.fillMaxSize()) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val yawRad = Math.toRadians(state.cameraYawDeg.toDouble())
    val cosY = cos(yawRad).toFloat()
    val sinY = sin(yawRad).toFloat()
    val zoom = state.zoom

    fun proj(wx: Float, wy: Float, wz: Float = 0f): Offset =
      projectPoint(wx, wy, wz, state.cameraX, state.cameraY, cosY, sinY, zoom, cx, cy)

    // 1. Sky / atmosphere gradient backdrop
    val skyColors =
      when (state.dayPhase) {
        WalkthroughDayPhase.DAY -> listOf(Color(0xFF0C4A6E), Color(0xFF38BDF8), Color(0xFFE0F2FE))
        WalkthroughDayPhase.SUNSET -> listOf(Color(0xFF1E1B4B), Color(0xFFB45309), Color(0xFFFDE68A))
        WalkthroughDayPhase.NIGHT -> listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B))
      }
    drawRect(brush = Brush.verticalGradient(skyColors))

    // Ambient lighting multipliers
    val shadeTint =
      when (state.dayPhase) {
        WalkthroughDayPhase.DAY -> Color.Transparent
        WalkthroughDayPhase.SUNSET -> Color(0x33D97706)
        WalkthroughDayPhase.NIGHT -> Color(0x70050B1C)
      }

    // 2. Ground boundary slab (desert plateau with thickness!)
    val hw = world.worldHalfWidth
    val hd = world.worldHalfDepth
    val gCorners = listOf(proj(-hw, -hd), proj(hw, -hd), proj(hw, hd), proj(-hw, hd))
    val groundPath =
      Path().apply {
        moveTo(gCorners[0].x, gCorners[0].y)
        lineTo(gCorners[1].x, gCorners[1].y)
        lineTo(gCorners[2].x, gCorners[2].y)
        lineTo(gCorners[3].x, gCorners[3].y)
        close()
      }
    drawPath(groundPath, color = world.groundBaseColor)

    // Optional real Google Maps / exact aerial render projected softly inside ground pad
    if (state.showAerialOverlay) {
      val minX = gCorners.minOf { it.x }.toInt()
      val minY = gCorners.minOf { it.y }.toInt()
      val maxX = gCorners.maxOf { it.x }.toInt()
      val maxY = gCorners.maxOf { it.y }.toInt()
      val boxW = (maxX - minX).coerceAtLeast(1)
      val boxH = (maxY - minY).coerceAtLeast(1)
      drawImage(
        image = aerialBitmap,
        dstOffset = IntOffset(minX, minY),
        dstSize = IntSize(boxW, boxH),
        alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.25f else 0.42f,
      )
      drawPath(groundPath, color = world.groundBaseColor.copy(alpha = 0.34f))
    }

    // Ground contour grid lines (subtle engineering survey grid)
    val gridStep = 60f
    val gridColor = Color.Black.copy(alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.14f else 0.06f)
    var gx = -hw + gridStep
    while (gx < hw) {
      drawLine(gridColor, proj(gx, -hd), proj(gx, hd), strokeWidth = 1f)
      gx += gridStep
    }
    var gy = -hd + gridStep
    while (gy < hd) {
      drawLine(gridColor, proj(-hw, gy), proj(hw, gy), strokeWidth = 1f)
      gy += gridStep
    }

    // Ground border perimeter fence line
    drawPath(
      groundPath,
      color = world.accentColor.copy(alpha = 0.72f),
      style = Stroke(width = 3f * zoom, join = StrokeJoin.Round),
    )

    // 3. Concrete Aprons / Industrial Yards
    for (apron in world.apronRects) {
      val ahw = apron.width * 0.5f
      val ahd = apron.depth * 0.5f
      val p =
        Path().apply {
          val a0 = proj(apron.x - ahw, apron.y - ahd)
          val a1 = proj(apron.x + ahw, apron.y - ahd)
          val a2 = proj(apron.x + ahw, apron.y + ahd)
          val a3 = proj(apron.x - ahw, apron.y + ahd)
          moveTo(a0.x, a0.y); lineTo(a1.x, a1.y); lineTo(a2.x, a2.y); lineTo(a3.x, a3.y); close()
        }
      drawPath(p, color = apron.color.copy(alpha = 0.88f))
      drawPath(p, color = Color.White.copy(alpha = 0.25f), style = Stroke(width = 1.6f * zoom))
    }

    // 4. Asphalt Roads & Lane Markings
    for (road in world.roads) {
      if (road.points.size < 2) continue
      val path =
        Path().apply {
          val first = proj(road.points.first().first, road.points.first().second)
          moveTo(first.x, first.y)
          for (i in 1 until road.points.size) {
            val pt = proj(road.points[i].first, road.points[i].second)
            lineTo(pt.x, pt.y)
          }
        }
      val roadPx = road.width * zoom * 0.85f
      // Shoulder curb
      drawPath(
        path,
        color = Color(0xFF94A3B8).copy(alpha = 0.65f),
        style = Stroke(width = roadPx + 5f * zoom, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      // Asphalt deck
      drawPath(
        path,
        color = if (road.isConcrete) Color(0xFF64748B) else Color(0xFF334155),
        style = Stroke(width = roadPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      // Center dashed markings
      for (i in 0 until road.points.lastIndex) {
        val (x1, y1) = road.points[i]
        val (x2, y2) = road.points[i + 1]
        val segLen = hypot(x2 - x1, y2 - y1)
        val dashes = (segLen / 18f).toInt().coerceAtLeast(1)
        for (d in 0 until dashes step 2) {
          val t0 = d.toFloat() / dashes
          val t1 = ((d + 1).toFloat() / dashes).coerceAtMost(1f)
          val p0 = proj(x1 + (x2 - x1) * t0, y1 + (y2 - y1) * t0)
          val p1 = proj(x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1)
          drawLine(
            color = Color(0xFFFDE047).copy(alpha = 0.72f),
            start = p0,
            end = p1,
            strokeWidth = (1.8f * zoom).coerceAtLeast(1f),
            cap = StrokeCap.Round,
          )
        }
      }
    }

    // 5. Dust puff trail behind running avatar or moving vehicle
    for (p in state.dust) {
      val pos = proj(p.x, p.y, 2f)
      drawCircle(
        color = Color(0xFFE7D8BF).copy(alpha = (p.life * 0.55f).coerceIn(0f, 1f)),
        radius = p.size * zoom,
        center = pos,
      )
    }

    // 6. Vehicle headlight glow cones at sunset / night
    if (state.dayPhase != WalkthroughDayPhase.DAY) {
      val hx = cos(state.vehicleHeadingRad)
      val hy = sin(state.vehicleHeadingRad)
      val nose = proj(state.vehicleX + hx * 16f, state.vehicleY + hy * 16f, 6f)
      val sideX = -hy
      val sideY = hx
      val leftFar = proj(state.vehicleX + hx * 96f + sideX * 26f, state.vehicleY + hy * 96f + sideY * 26f, 2f)
      val rightFar = proj(state.vehicleX + hx * 96f - sideX * 26f, state.vehicleY + hy * 96f - sideY * 26f, 2f)
      val beam =
        Path().apply {
          moveTo(nose.x, nose.y)
          lineTo(leftFar.x, leftFar.y)
          lineTo(rightFar.x, rightFar.y)
          close()
        }
      drawPath(
        beam,
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0x88FEF9C3), Color(0x00FEF9C3)),
            center = nose,
            radius = 96f * zoom,
          ),
      )
    }

    // 7. Painter's-algorithm depth-sorted draw queue (structures + vehicle + player!)
    val drawables = mutableListOf<Pair<Float, () -> Unit>>()

    for (s in world.structures) {
      val key = depthKey(s.x, s.y, sinY, cosY)
      drawables.add(
        key to {
          drawStructure3d(
            s = s,
            zoom = zoom,
            dayPhase = state.dayPhase,
            proj = ::proj,
          )
        },
      )
    }

    // Drivable Utility Vehicle
    val vehKey = depthKey(state.vehicleX, state.vehicleY, sinY, cosY)
    drawables.add(
      vehKey to {
        drawPatrolVehicle(
          vx = state.vehicleX,
          vy = state.vehicleY,
          headingRad = state.vehicleHeadingRad,
          zoom = zoom,
          accent = world.accentColor,
          highlighted = !state.inVehicle && hypot(state.playerX - state.vehicleX, state.playerY - state.vehicleY) < 42f,
          pulse = state.pulseTime,
          proj = ::proj,
        )
      },
    )

    // Animated Engineer Character (when on foot!)
    if (!state.inVehicle) {
      val pKey = depthKey(state.playerX, state.playerY, sinY, cosY) + 0.01f
      drawables.add(
        pKey to {
          drawEngineerAvatar(
            px = state.playerX,
            py = state.playerY,
            headingRad = state.playerHeadingRad,
            walkCycle = state.walkCycle,
            isMoving = state.isMoving,
            isSprinting = state.isSprinting,
            zoom = zoom,
            proj = ::proj,
          )
        },
      )
    }

    drawables.sortBy { it.first }
    for ((_, drawFn) in drawables) {
      drawFn()
    }

    // 8. Atmospheric day/sunset/night tint over terrain (keeping POI beacons crisp on top!)
    if (shadeTint.alpha > 0f) {
      drawRect(color = shadeTint)
    }

    // 9. Night lamp halos on top of night tint
    if (state.dayPhase != WalkthroughDayPhase.DAY) {
      for (s in world.structures) {
        if (s.kind != WalkthroughStructureKind.LAMP) continue
        val bulb = proj(s.x, s.y, s.height)
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(Color(0x99FEF08A), Color(0x00FEF08A)),
              center = bulb,
              radius = 52f * zoom,
            ),
          radius = 52f * zoom,
          center = bulb,
        )
      }
    }

    // 10. Floating animated diamond POI beacons (GTA-style objectives)
    for (poi in world.pois) {
      drawPoiBeacon(
        poi = poi,
        isActive = poi.id == state.activePoiId,
        pulse = state.pulseTime,
        zoom = zoom,
        proj = ::proj,
      )
    }
  }
}

private fun DrawScope.drawStructure3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  when (s.kind) {
    WalkthroughStructureKind.CYLINDRICAL_TANK,
    WalkthroughStructureKind.THICKENER,
    WalkthroughStructureKind.DOME,
    -> drawCylinder3d(s, zoom, dayPhase, proj)

    WalkthroughStructureKind.LAMP -> {
      val base = proj(s.x, s.y, 0f)
      val top = proj(s.x, s.y, s.height)
      drawLine(Color(0xFF475569), base, top, strokeWidth = (2.4f * zoom).coerceAtLeast(1.4f))
      drawCircle(color = if (dayPhase == WalkthroughDayPhase.DAY) Color(0xFFE2E8F0) else Color(0xFFFEF08A), radius = (3.6f * zoom).coerceAtLeast(2.2f), center = top)
    }

    WalkthroughStructureKind.WEATHER_MAST -> {
      val base = proj(s.x, s.y, 0f)
      val top = proj(s.x, s.y, s.height)
      drawLine(Color(0xFFCBD5E1), base, top, strokeWidth = (2.2f * zoom).coerceAtLeast(1.5f))
      val crossL = proj(s.x - 10f, s.y, s.height - 10f)
      val crossR = proj(s.x + 10f, s.y, s.height - 10f)
      drawLine(Color(0xFF38BDF8), crossL, crossR, strokeWidth = (2f * zoom).coerceAtLeast(1.2f))
      drawCircle(color = Color(0xFFEF4444), radius = (3.5f * zoom).coerceAtLeast(2f), center = top)
    }

    WalkthroughStructureKind.SOLAR_BLOCK -> drawSolarBlock3d(s, zoom, proj)

    else -> drawExtrudedBox3d(s, zoom, dayPhase, proj)
  }
}

private fun DrawScope.drawExtrudedBox3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val h = s.height

  // Soft directional drop shadow
  val sh = proj(s.x + h * 0.35f, s.y + h * 0.18f, 0f)
  drawOval(
    color = Color.Black.copy(alpha = 0.22f),
    topLeft = Offset(sh.x - hw * zoom, sh.y - hd * ISO_PITCH * zoom),
    size = Size(s.width * zoom, s.depth * ISO_PITCH * zoom),
  )

  val b0 = proj(s.x - hw, s.y - hd, 0f)
  val b1 = proj(s.x + hw, s.y - hd, 0f)
  val b2 = proj(s.x + hw, s.y + hd, 0f)
  val b3 = proj(s.x - hw, s.y + hd, 0f)

  val t0 = proj(s.x - hw, s.y - hd, h)
  val t1 = proj(s.x + hw, s.y - hd, h)
  val t2 = proj(s.x + hw, s.y + hd, h)
  val t3 = proj(s.x - hw, s.y + hd, h)

  // Draw the 4 side walls sorted so front-facing ones paint last cleanly
  val faces =
    listOf(
      Triple(listOf(b0, b1, t1, t0), s.wallColor.darken(0.18f), (b0.y + b1.y)),
      Triple(listOf(b1, b2, t2, t1), s.wallColor.darken(0.28f), (b1.y + b2.y)),
      Triple(listOf(b2, b3, t3, t2), s.wallColor, (b2.y + b3.y)),
      Triple(listOf(b3, b0, t0, t3), s.wallColor.darken(0.10f), (b3.y + b0.y)),
    ).sortedBy { it.third }

  for ((pts, color, _) in faces) {
    val p =
      Path().apply {
        moveTo(pts[0].x, pts[0].y)
        lineTo(pts[1].x, pts[1].y)
        lineTo(pts[2].x, pts[2].y)
        lineTo(pts[3].x, pts[3].y)
        close()
      }
    drawPath(p, color = color)
    drawPath(p, color = Color.Black.copy(alpha = 0.22f), style = Stroke(width = 1f))
    // Glowing industrial window strip at night on major halls
    if (dayPhase != WalkthroughDayPhase.DAY && s.height >= 20f && s.kind != WalkthroughStructureKind.CONVEYOR) {
      val winColor = Color(0xCCFEF08A)
      val wl = Offset((pts[0].x + pts[3].x) * 0.5f, (pts[0].y + pts[3].y) * 0.5f)
      val wr = Offset((pts[1].x + pts[2].x) * 0.5f, (pts[1].y + pts[2].y) * 0.5f)
      drawLine(winColor, wl, wr, strokeWidth = (2.2f * zoom).coerceAtLeast(1.2f))
    }
  }

  // Roof deck
  val roof =
    Path().apply {
      moveTo(t0.x, t0.y); lineTo(t1.x, t1.y); lineTo(t2.x, t2.y); lineTo(t3.x, t3.y); close()
    }
  drawPath(roof, color = s.roofColor)
  drawPath(roof, color = Color.White.copy(alpha = 0.35f), style = Stroke(width = 1.2f))

  // Extra architectural detail: ridge line for blue sheds/turbine halls, exhaust stacks for HRSG
  when (s.kind) {
    WalkthroughStructureKind.HRSG_BLOCK -> {
      val stackBase = proj(s.x, s.y, h)
      val stackTop = proj(s.x, s.y, h + 38f)
      drawLine(Color(0xFF94A3B8), stackBase, stackTop, strokeWidth = (9f * zoom).coerceAtLeast(4f), cap = StrokeCap.Round)
      drawCircle(color = Color(0xFFEF4444), radius = (4.8f * zoom).coerceAtLeast(2.4f), center = stackTop)
    }
    WalkthroughStructureKind.FURNACE_TOWER -> {
      val topCap = proj(s.x, s.y, h + 18f)
      drawLine(Color(0xFFE2E8F0), proj(s.x, s.y, h), topCap, strokeWidth = (12f * zoom).coerceAtLeast(6f))
      drawCircle(color = s.accentColor, radius = (7f * zoom).coerceAtLeast(3f), center = topCap)
    }
    WalkthroughStructureKind.BLUE_SHED,
    WalkthroughStructureKind.TURBINE_HALL,
    -> {
      val r0 = proj(s.x - hw, s.y, h + 6f)
      val r1 = proj(s.x + hw, s.y, h + 6f)
      drawLine(s.roofColor.lighten(0.14f), r0, r1, strokeWidth = (2.6f * zoom).coerceAtLeast(1.4f))
    }
    else -> Unit
  }
}

private fun DrawScope.drawSolarBlock3d(
  s: WalkthroughStructure,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val shadow = proj(s.x + 2f, s.y + 3f, 0f)
  drawOval(
    color = Color.Black.copy(alpha = 0.2f),
    topLeft = Offset(shadow.x - hw * zoom, shadow.y - hd * ISO_PITCH * zoom),
    size = Size(s.width * zoom, s.depth * ISO_PITCH * zoom),
  )

  // Tilted photovoltaic table
  val p0 = proj(s.x - hw, s.y - hd, s.height + 5f)
  val p1 = proj(s.x + hw, s.y - hd, s.height + 5f)
  val p2 = proj(s.x + hw, s.y + hd, s.height - 2f)
  val p3 = proj(s.x - hw, s.y + hd, s.height - 2f)

  val panel =
    Path().apply {
      moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
    }
  drawPath(panel, color = Color(0xFF15345E))
  drawPath(panel, color = Color(0xFF93C5FD).copy(alpha = 0.72f), style = Stroke(width = 1.1f))
  // Cell grid dividers
  val midTop = Offset((p0.x + p1.x) * 0.5f, (p0.y + p1.y) * 0.5f)
  val midBot = Offset((p3.x + p2.x) * 0.5f, (p3.y + p2.y) * 0.5f)
  drawLine(Color(0xFF93C5FD).copy(alpha = 0.45f), midTop, midBot, strokeWidth = 0.9f)
}

private fun DrawScope.drawCylinder3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  val rx = s.width * 0.5f * zoom
  val ry = rx * ISO_PITCH
  val base = proj(s.x, s.y, 0f)
  val top = proj(s.x, s.y, s.height)

  // Drop shadow
  drawOval(
    color = Color.Black.copy(alpha = 0.24f),
    topLeft = Offset(base.x - rx + 8f * zoom, base.y - ry + 4f * zoom),
    size = Size(rx * 2f, ry * 2f),
  )

  // Shaded cylinder body
  val bodyBrush =
    Brush.horizontalGradient(
      colors = listOf(s.wallColor.darken(0.22f), s.wallColor.lighten(0.08f), s.wallColor.darken(0.32f)),
      startX = base.x - rx,
      endX = base.x + rx,
    )
  drawRect(
    brush = bodyBrush,
    topLeft = Offset(top.x - rx, top.y),
    size = Size(rx * 2f, base.y - top.y),
  )
  drawOval(
    brush = bodyBrush,
    topLeft = Offset(base.x - rx, base.y - ry),
    size = Size(rx * 2f, ry * 2f),
  )

  // Top roof disk / water surface for thickener
  drawOval(
    color = if (s.kind == WalkthroughStructureKind.THICKENER) Color(0xFF0E7490) else s.roofColor,
    topLeft = Offset(top.x - rx, top.y - ry),
    size = Size(rx * 2f, ry * 2f),
  )
  drawOval(
    color = if (dayPhase == WalkthroughDayPhase.NIGHT) s.accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.55f),
    topLeft = Offset(top.x - rx, top.y - ry),
    size = Size(rx * 2f, ry * 2f),
    style = Stroke(width = 1.6f * zoom.coerceAtLeast(0.8f)),
  )

  // Tank center dome ring / thickener bridge
  if (s.kind == WalkthroughStructureKind.THICKENER) {
    drawLine(
      color = Color(0xFFE2E8F0),
      start = Offset(top.x - rx * 0.95f, top.y),
      end = Offset(top.x + rx * 0.95f, top.y),
      strokeWidth = (2.6f * zoom).coerceAtLeast(1.5f),
    )
  } else {
    drawCircle(color = s.roofColor.darken(0.16f), radius = (3.8f * zoom).coerceAtLeast(2f), center = top)
  }
}

private fun DrawScope.drawPatrolVehicle(
  vx: Float,
  vy: Float,
  headingRad: Float,
  zoom: Float,
  accent: Color,
  highlighted: Boolean,
  pulse: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val center = proj(vx, vy, 0f)
  if (highlighted) {
    val ringR = (26f + sin(pulse * 5f) * 3f) * zoom
    drawOval(
      color = accent.copy(alpha = 0.55f),
      topLeft = Offset(center.x - ringR, center.y - ringR * ISO_PITCH),
      size = Size(ringR * 2f, ringR * 2f * ISO_PITCH),
      style = Stroke(width = 2.4f),
    )
  }

  val base = proj(vx, vy, 2f)
  val top = proj(vx, vy, 12f)
  val deg = Math.toDegrees(headingRad.toDouble()).toFloat()

  // Shadow
  drawOval(
    color = Color.Black.copy(alpha = 0.32f),
    topLeft = Offset(base.x - 16f * zoom, base.y - 9f * zoom),
    size = Size(32f * zoom, 18f * zoom),
  )

  rotate(degrees = deg, pivot = base) {
    // Lower SUV chassis
    drawRoundRect(
      color = Color(0xFFF8FAFC),
      topLeft = Offset(base.x - 15f * zoom, base.y - 8f * zoom),
      size = Size(30f * zoom, 16f * zoom),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * zoom),
    )
    // Accent racing stripe
    drawRect(
      color = accent,
      topLeft = Offset(base.x - 15f * zoom, base.y - 2.2f * zoom),
      size = Size(30f * zoom, 4.4f * zoom),
    )
    // Front headlights
    drawCircle(Color(0xFFFEF08A), radius = 2.1f * zoom, center = Offset(base.x + 14.5f * zoom, base.y - 4.8f * zoom))
    drawCircle(Color(0xFFFEF08A), radius = 2.1f * zoom, center = Offset(base.x + 14.5f * zoom, base.y + 4.8f * zoom))
  }

  rotate(degrees = deg, pivot = top) {
    // Roof cab
    drawRoundRect(
      color = Color(0xFF0F172A),
      topLeft = Offset(top.x - 8f * zoom, top.y - 6f * zoom),
      size = Size(16f * zoom, 12f * zoom),
      cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * zoom),
    )
    // Safety beacon bar
    val blink = ((pulse * 6f).toInt() % 2 == 0)
    drawCircle(
      color = if (blink) Color(0xFFF59E0B) else Color(0xFF38BDF8),
      radius = 2.4f * zoom,
      center = top,
    )
  }
}

private fun DrawScope.drawEngineerAvatar(
  px: Float,
  py: Float,
  headingRad: Float,
  walkCycle: Float,
  isMoving: Boolean,
  isSprinting: Boolean,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val footCenter = proj(px, py, 0f)
  val stride = if (isMoving) sin(walkCycle * 10f) * (if (isSprinting) 5.5f else 3.8f) else 0f
  val bob = if (isMoving) kotlin.math.abs(sin(walkCycle * 10f)) * (if (isSprinting) 3.4f else 2.2f) else 0f

  // Soft elliptical shadow + glowing cyan player marker ring under feet
  drawOval(
    color = Color(0xFF22D3EE).copy(alpha = 0.42f),
    topLeft = Offset(footCenter.x - 11f * zoom, footCenter.y - 6.5f * zoom),
    size = Size(22f * zoom, 13f * zoom),
    style = Stroke(width = 2f),
  )
  drawOval(
    color = Color.Black.copy(alpha = 0.34f),
    topLeft = Offset(footCenter.x - 7f * zoom, footCenter.y - 4f * zoom),
    size = Size(14f * zoom, 8f * zoom),
  )

  val sideX = -sin(headingRad)
  val sideY = cos(headingRad)
  val fwdX = cos(headingRad)
  val fwdY = sin(headingRad)

  // Legs
  val lFoot = proj(px + sideX * 3.2f + fwdX * stride, py + sideY * 3.2f + fwdY * stride, 0f)
  val rFoot = proj(px - sideX * 3.2f - fwdX * stride, py - sideY * 3.2f - fwdY * stride, 0f)
  val hip = proj(px, py, 10f + bob)
  drawLine(Color(0xFF1E293B), lFoot, hip, strokeWidth = (3.6f * zoom).coerceAtLeast(2f), cap = StrokeCap.Round)
  drawLine(Color(0xFF0F172A), rFoot, hip, strokeWidth = (3.6f * zoom).coerceAtLeast(2f), cap = StrokeCap.Round)

  // High-vis torso vest
  val chest = proj(px, py, 19f + bob)
  drawLine(Color(0xFF0284C7), hip, chest, strokeWidth = (9.5f * zoom).coerceAtLeast(5f), cap = StrokeCap.Round)
  drawLine(Color(0xFFF97316), proj(px, py, 13f + bob), proj(px, py, 17f + bob), strokeWidth = (9.5f * zoom).coerceAtLeast(5f))

  // Swinging arms
  val lHand = proj(px + sideX * 6.5f - fwdX * stride * 0.8f, py + sideY * 6.5f - fwdY * stride * 0.8f, 12f + bob)
  val rHand = proj(px - sideX * 6.5f + fwdX * stride * 0.8f, py - sideY * 6.5f + fwdY * stride * 0.8f, 12f + bob)
  val shoulder = proj(px, py, 18.5f + bob)
  drawLine(Color(0xFFFDE68A), shoulder, lHand, strokeWidth = (2.8f * zoom).coerceAtLeast(1.8f), cap = StrokeCap.Round)
  drawLine(Color(0xFFFDE68A), shoulder, rHand, strokeWidth = (2.8f * zoom).coerceAtLeast(1.8f), cap = StrokeCap.Round)

  // Head + bright yellow safety hard hat!
  val head = proj(px, py, 25f + bob)
  drawCircle(color = Color(0xFFFDE68A), radius = (4.6f * zoom).coerceAtLeast(2.8f), center = head)
  val hat = proj(px, py, 27f + bob)
  drawCircle(color = Color(0xFFFACC15), radius = (5.4f * zoom).coerceAtLeast(3.2f), center = hat)
  val visor = proj(px + fwdX * 4.5f, py + fwdY * 4.5f, 26.2f + bob)
  drawCircle(color = Color(0xFFEAB308), radius = (2.6f * zoom).coerceAtLeast(1.6f), center = visor)
}

private fun DrawScope.drawPoiBeacon(
  poi: WalkthroughPoi,
  isActive: Boolean,
  pulse: Float,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val bob = sin(pulse * 3.8f + poi.x * 0.03f) * 6f
  val ground = proj(poi.x, poi.y, 2f)
  val ringR = (if (isActive) 22f else 13f) * zoom + sin(pulse * 4.2f) * 2.5f * zoom
  drawOval(
    color = poi.accentColor.copy(alpha = if (isActive) 0.85f else 0.48f),
    topLeft = Offset(ground.x - ringR, ground.y - ringR * ISO_PITCH),
    size = Size(ringR * 2f, ringR * 2f * ISO_PITCH),
    style = Stroke(width = if (isActive) 3f else 2f),
  )

  val tip = proj(poi.x, poi.y, (if (isActive) 62f else 48f) + bob)
  val sz = (if (isActive) 11f else 8f) * zoom.coerceIn(0.85f, 1.35f)
  val diamond =
    Path().apply {
      moveTo(tip.x, tip.y - sz)
      lineTo(tip.x + sz * 0.85f, tip.y)
      lineTo(tip.x, tip.y + sz)
      lineTo(tip.x - sz * 0.85f, tip.y)
      close()
    }
  drawPath(diamond, color = poi.accentColor)
  drawPath(diamond, color = Color.White, style = Stroke(width = 1.6f))
}

private fun Color.darken(amount: Float): Color =
  Color(
    red = (red * (1f - amount)).coerceIn(0f, 1f),
    green = (green * (1f - amount)).coerceIn(0f, 1f),
    blue = (blue * (1f - amount)).coerceIn(0f, 1f),
    alpha = alpha,
  )

private fun Color.lighten(amount: Float): Color =
  Color(
    red = (red + (1f - red) * amount).coerceIn(0f, 1f),
    green = (green + (1f - green) * amount).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
    alpha = alpha,
  )
