package com.example.ui.components

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughPoi
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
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
  val showLabels: Boolean,
  val activePoiId: String?,
  val dust: List<WalkthroughDustParticle>,
)

internal const val ISO_PITCH = 0.58f

internal fun projectIsoPoint(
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

internal fun rotateLocalToWorld(
  cx: Float,
  cy: Float,
  lx: Float,
  ly: Float,
  angleDeg: Float,
): Pair<Float, Float> {
  if (angleDeg == 0f) return (cx + lx) to (cy + ly)
  val r = Math.toRadians(angleDeg.toDouble())
  val cs = cos(r).toFloat()
  val sn = sin(r).toFloat()
  return (cx + lx * cs - ly * sn) to (cy + lx * sn + ly * cs)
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
  val labelTextPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }
  val labelBgPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(205, 6, 19, 34)
        style = Paint.Style.FILL
      }
    }
  val labelStrokePaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
      }
    }

  Canvas(modifier = modifier.fillMaxSize()) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.52f
    val yawRad = Math.toRadians(state.cameraYawDeg.toDouble())
    val cosY = cos(yawRad).toFloat()
    val sinY = sin(yawRad).toFloat()
    val zoom = state.zoom

    fun proj(wx: Float, wy: Float, wz: Float = 0f): Offset =
      projectIsoPoint(wx, wy, wz, state.cameraX, state.cameraY, cosY, sinY, zoom, cx, cy)

    // 1. CONTINUOUS FULL-SCREEN YAZD DESERT TERRAIN (No floating postcard in blue sky!)
    val outerDesertTop =
      when (state.dayPhase) {
        WalkthroughDayPhase.DAY -> Color(0xFFCBB189)
        WalkthroughDayPhase.SUNSET -> Color(0xFFB58059)
        WalkthroughDayPhase.NIGHT -> Color(0xFF1A2233)
      }
    val outerDesertBot =
      when (state.dayPhase) {
        WalkthroughDayPhase.DAY -> world.groundBaseColor
        WalkthroughDayPhase.SUNSET -> Color(0xFF9C6948)
        WalkthroughDayPhase.NIGHT -> Color(0xFF0E1626)
      }
    drawRect(brush = Brush.verticalGradient(listOf(outerDesertTop, outerDesertBot)))

    // Soft vast desert topographic contour ridges stretching well beyond the playable boundary
    val contourColor = Color.Black.copy(alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.14f else 0.045f)
    for (ring in -12..12) {
      val wy = ring * 95f
      val p0 = proj(-1100f, wy)
      val p1 = proj(-300f, wy + sin(ring * 0.9f) * 24f)
      val p2 = proj(300f, wy - sin(ring * 1.1f) * 26f)
      val p3 = proj(1100f, wy)
      val ridge = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y) }
      drawPath(ridge, color = contourColor, style = Stroke(width = 2.2f))
    }

    // Playable perimeter site ground
    val hw = world.worldHalfWidth
    val hd = world.worldHalfDepth
    val gCorners = listOf(proj(-hw, -hd), proj(hw, -hd), proj(hw, hd), proj(-hw, hd))
    val sitePath =
      Path().apply {
        moveTo(gCorners[0].x, gCorners[0].y)
        lineTo(gCorners[1].x, gCorners[1].y)
        lineTo(gCorners[2].x, gCorners[2].y)
        lineTo(gCorners[3].x, gCorners[3].y)
        close()
      }

    // Optional matched Google Maps aerial underlay blended softly onto ground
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
        alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.2f else 0.38f,
      )
      drawPath(sitePath, color = world.groundBaseColor.copy(alpha = 0.28f))
    }

    // Subtle desert survey gravel texture specks around player
    val speckColor = Color(0xFF8C704E).copy(alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.1f else 0.16f)
    val startTileX = ((state.cameraX / 120f).toInt() - 4) * 120
    val startTileY = ((state.cameraY / 120f).toInt() - 4) * 120
    for (tx in startTileX..(startTileX + 960) step 120) {
      for (ty in startTileY..(startTileY + 960) step 120) {
        val sp = proj((tx + ((ty * 17) % 71)).toFloat(), (ty + ((tx * 13) % 61)).toFloat())
        if (sp.x in -20f..(size.width + 20f) && sp.y in -20f..(size.height + 20f)) {
          drawCircle(speckColor, radius = (2.8f * zoom).coerceAtLeast(1.4f), center = sp)
          drawCircle(Color.White.copy(alpha = 0.06f), radius = (1.6f * zoom).coerceAtLeast(1f), center = Offset(sp.x + 14f, sp.y - 6f))
        }
      }
    }

    // 2. Industrial Concrete Pads, Gravel Switchyards & Fenced Compounds
    for (apron in world.apronRects) {
      val ahw = apron.width * 0.5f
      val ahd = apron.depth * 0.5f
      val pts =
        listOf(
          rotateLocalToWorld(apron.x, apron.y, -ahw, -ahd, apron.angleDeg),
          rotateLocalToWorld(apron.x, apron.y, ahw, -ahd, apron.angleDeg),
          rotateLocalToWorld(apron.x, apron.y, ahw, ahd, apron.angleDeg),
          rotateLocalToWorld(apron.x, apron.y, -ahw, ahd, apron.angleDeg),
        ).map { proj(it.first, it.second) }

      val p =
        Path().apply {
          moveTo(pts[0].x, pts[0].y)
          lineTo(pts[1].x, pts[1].y)
          lineTo(pts[2].x, pts[2].y)
          lineTo(pts[3].x, pts[3].y)
          close()
        }
      drawPath(p, color = apron.color.copy(alpha = 0.90f))
      drawPath(
        p,
        color = if (apron.hasFenceBorder) Color(0xFF334155).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.25f),
        style = Stroke(width = if (apron.hasFenceBorder) (2.6f * zoom).coerceAtLeast(1.5f) else 1.4f),
      )
    }

    // Outer perimeter wall border
    drawPath(
      sitePath,
      color = Color(0xFF475569).copy(alpha = 0.65f),
      style = Stroke(width = (3.5f * zoom).coerceAtLeast(2f), join = StrokeJoin.Round),
    )

    // 3. Realistic Asphalt Roads, Divided Boulevards, Curbs & Lane Markings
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
      val asphalt =
        when {
          road.isDirt -> Color(0xFFB3946C)
          road.isConcrete -> Color(0xFF6B7480)
          else -> Color(0xFF2B3442)
        }
      // Sidewalk/curb shoulder
      drawPath(
        path,
        color = if (road.isDirt) Color(0xFFA0825C).copy(alpha = 0.55f) else Color(0xFFB8C1CC).copy(alpha = 0.85f),
        style = Stroke(width = roadPx + 6.5f * zoom, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawPath(
        path,
        color = asphalt,
        style = Stroke(width = roadPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      if (road.isBoulevard) {
        // Divided center median strip in light concrete!
        drawPath(
          path,
          color = Color(0xFF94A3B8).copy(alpha = 0.72f),
          style = Stroke(width = (3.8f * zoom).coerceAtLeast(1.8f), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }

      if (road.hasCenterLine && !road.isDirt) {
        for (i in 0 until road.points.lastIndex) {
          val (x1, y1) = road.points[i]
          val (x2, y2) = road.points[i + 1]
          val segLen = hypot(x2 - x1, y2 - y1)
          val dashes = (segLen / 18f).toInt().coerceAtLeast(1)
          val lineColor = if (road.isBoulevard) Color(0xFFFFFFFF).copy(alpha = 0.78f) else Color(0xFFFDE047).copy(alpha = 0.72f)
          for (d in 0 until dashes step 2) {
            val t0 = d.toFloat() / dashes
            val t1 = ((d + 1).toFloat() / dashes).coerceAtMost(1f)
            val p0 = proj(x1 + (x2 - x1) * t0, y1 + (y2 - y1) * t0)
            val p1 = proj(x1 + (x2 - x1) * t1, y1 + (y2 - y1) * t1)
            drawLine(lineColor, p0, p1, strokeWidth = (1.6f * zoom).coerceAtLeast(1f), cap = StrokeCap.Round)
          }
        }
      }
    }

    // 4. Water ponds drawn flush with ground before extruded structures
    for (s in world.structures) {
      if (s.kind == WalkthroughStructureKind.WATER_POND) {
        drawWaterPond3d(s, zoom, state.pulseTime, ::proj)
      }
    }

    // 5. Dust puff trail behind running avatar or moving vehicle
    for (p in state.dust) {
      val pos = proj(p.x, p.y, 2f)
      drawCircle(
        color = Color(0xFFEBD9BE).copy(alpha = (p.life * 0.5f).coerceIn(0f, 1f)),
        radius = p.size * zoom,
        center = pos,
      )
    }

    // 6. Headlight glow cones at sunset / night
    if (state.dayPhase != WalkthroughDayPhase.DAY) {
      val hx = cos(state.vehicleHeadingRad)
      val hy = sin(state.vehicleHeadingRad)
      val nose = proj(state.vehicleX + hx * 17f, state.vehicleY + hy * 17f, 6f)
      val sideX = -hy
      val sideY = hx
      val leftFar = proj(state.vehicleX + hx * 110f + sideX * 30f, state.vehicleY + hy * 110f + sideY * 30f, 2f)
      val rightFar = proj(state.vehicleX + hx * 110f - sideX * 30f, state.vehicleY + hy * 110f - sideY * 30f, 2f)
      val beam = Path().apply { moveTo(nose.x, nose.y); lineTo(leftFar.x, leftFar.y); lineTo(rightFar.x, rightFar.y); close() }
      drawPath(
        beam,
        brush = Brush.radialGradient(colors = listOf(Color(0x99FEF9C3), Color(0x00FEF9C3)), center = nose, radius = 110f * zoom),
      )
    }

    // 7. Depth-sorted 3D draw queue (buildings, tanks, solar rows, trees, lamps, vehicle, engineer!)
    val drawables = mutableListOf<Pair<Float, () -> Unit>>()

    // Generate trees along tree rows (like the lush entrance boulevard!)
    for (tr in world.treeRows) {
      for (i in 0 until tr.points.lastIndex) {
        val (x1, y1) = tr.points[i]
        val (x2, y2) = tr.points[i + 1]
        val dist = hypot(x2 - x1, y2 - y1)
        val count = (dist / tr.spacing).toInt().coerceAtLeast(1)
        for (k in 0..count) {
          val t = k.toFloat() / count
          val tx = x1 + (x2 - x1) * t
          val ty = y1 + (y2 - y1) * t
          val key = depthKey(tx, ty, sinY, cosY)
          drawables.add(key to { drawCypressTree3d(tx, ty, tr.radius, zoom, state.dayPhase, ::proj) })
        }
      }
    }

    for (s in world.structures) {
      if (s.kind == WalkthroughStructureKind.WATER_POND) continue
      val key = depthKey(s.x, s.y, sinY, cosY)
      drawables.add(key to { drawWalkthroughStructure3d(s, zoom, state.dayPhase, state.pulseTime, ::proj) })
    }

    // Drivable 4x4 Pickup SUV
    drawables.add(
      depthKey(state.vehicleX, state.vehicleY, sinY, cosY) to {
        drawDetailedPatrolPickup(
          vx = state.vehicleX,
          vy = state.vehicleY,
          headingRad = state.vehicleHeadingRad,
          zoom = zoom,
          accent = world.accentColor,
          highlighted = !state.inVehicle && hypot(state.playerX - state.vehicleX, state.playerY - state.vehicleY) < 46f,
          pulse = state.pulseTime,
          proj = ::proj,
        )
      },
    )

    // Stylized High-Detail 3D Engineer Avatar
    if (!state.inVehicle) {
      drawables.add(
        (depthKey(state.playerX, state.playerY, sinY, cosY) + 0.02f) to {
          drawDetailedEngineerAvatar(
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
    for ((_, fn) in drawables) fn()

    // 8. Atmospheric day/sunset/night tint
    val tint =
      when (state.dayPhase) {
        WalkthroughDayPhase.DAY -> Color.Transparent
        WalkthroughDayPhase.SUNSET -> Color(0x2CD97706)
        WalkthroughDayPhase.NIGHT -> Color(0x6C050B1C)
      }
    if (tint.alpha > 0f) drawRect(tint)

    // 9. Lamp floodlight halos at sunset/night
    if (state.dayPhase != WalkthroughDayPhase.DAY) {
      for (s in world.structures) {
        if (s.kind != WalkthroughStructureKind.LAMP) continue
        val bulb = proj(s.x, s.y, s.height)
        drawCircle(
          brush = Brush.radialGradient(colors = listOf(Color(0x99FEF08A), Color(0x00FEF08A)), center = bulb, radius = 58f * zoom),
          radius = 58f * zoom,
          center = bulb,
        )
      }
    }

    // 10. Crisp floating POI diamond beacons
    for (poi in world.pois) {
      drawPoiBeacon(poi, poi.id == state.activePoiId, state.pulseTime, zoom, ::proj)
    }

    // 11. Crisp Persian/English zone & building name pill badges (toggleable!)
    if (state.showLabels && zoom >= 0.85f) {
      labelTextPaint.textSize = (11.5f * zoom.coerceIn(0.85f, 1.35f)) * density
      drawIntoCanvas { canvas ->
        val nc = canvas.nativeCanvas
        for (s in world.structures) {
          val text = s.label ?: continue
          val pos = proj(s.x, s.y, s.height + 16f)
          if (pos.x !in -60f..(size.width + 60f) || pos.y !in -40f..(size.height + 40f)) continue
          val tw = labelTextPaint.measureText(text)
          val padH = 12f
          val bh = labelTextPaint.textSize + 12f
          val rect = RectF(pos.x - tw * 0.5f - padH, pos.y - bh * 0.5f, pos.x + tw * 0.5f + padH, pos.y + bh * 0.5f)
          labelStrokePaint.color = android.graphics.Color.argb(
            200,
            (s.accentColor.red * 255).toInt(),
            (s.accentColor.green * 255).toInt(),
            (s.accentColor.blue * 255).toInt(),
          )
          nc.drawRoundRect(rect, bh * 0.5f, bh * 0.5f, labelBgPaint)
          nc.drawRoundRect(rect, bh * 0.5f, bh * 0.5f, labelStrokePaint)
          nc.drawText(text, pos.x, pos.y + labelTextPaint.textSize * 0.34f, labelTextPaint)
        }
      }
    }
  }
}

private fun DrawScope.drawPoiBeacon(
  poi: WalkthroughPoi,
  isActive: Boolean,
  pulse: Float,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val bob = sin(pulse * 3.8f + poi.x * 0.03f) * 5.5f
  val ground = proj(poi.x, poi.y, 2f)
  val ringR = (if (isActive) 22f else 13f) * zoom + sin(pulse * 4.2f) * 2.5f * zoom
  drawOval(
    color = poi.accentColor.copy(alpha = if (isActive) 0.9f else 0.5f),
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
