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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughPoi
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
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

private data class LabelCandidate(
  val text: String,
  val anchor: Offset,
  val accentColor: Color,
  val priority: Float,
  val isPoi: Boolean,
)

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
        color = android.graphics.Color.argb(218, 6, 17, 30)
        style = Paint.Style.FILL
      }
    }
  val labelStrokePaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
      }
    }
  val leaderLinePaint =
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

    if (state.showAerialOverlay) {
      renderPhotorealisticAerialMode(
        world = world,
        state = state,
        aerialBitmap = aerialBitmap,
        cx = cx,
        cy = cy,
        cosY = cosY,
        sinY = sinY,
        labelTextPaint = labelTextPaint,
        labelBgPaint = labelBgPaint,
        labelStrokePaint = labelStrokePaint,
        leaderLinePaint = leaderLinePaint,
      )
    } else {
      renderSchematic3dMode(
        world = world,
        state = state,
        cx = cx,
        cy = cy,
        cosY = cosY,
        sinY = sinY,
        zoom = zoom,
        labelTextPaint = labelTextPaint,
        labelBgPaint = labelBgPaint,
        labelStrokePaint = labelStrokePaint,
        leaderLinePaint = leaderLinePaint,
      )
    }
  }
}

private fun DrawScope.renderPhotorealisticAerialMode(
  world: WalkthroughWorldSpec,
  state: WalkthroughEntityState,
  aerialBitmap: ImageBitmap,
  cx: Float,
  cy: Float,
  cosY: Float,
  sinY: Float,
  labelTextPaint: Paint,
  labelBgPaint: Paint,
  labelStrokePaint: Paint,
  leaderLinePaint: Paint,
) {
  val imgW = aerialBitmap.width.toFloat().coerceAtLeast(1f)
  val imgH = aerialBitmap.height.toFloat().coerceAtLeast(1f)
  val coverScale = max(size.width / imgW, size.height / imgH)

  // Deep atmospheric fallback backdrop (prevents blank seams during camera rotation/zoom-out)
  drawRect(
    brush =
      Brush.verticalGradient(
        when (state.dayPhase) {
          WalkthroughDayPhase.DAY -> listOf(Color(0xFF0E1B2A), Color(0xFF1F2B38), Color(0xFF0E1B2A))
          WalkthroughDayPhase.SUNSET -> listOf(Color(0xFF2B1814), Color(0xFF432316), Color(0xFF1B1218))
          WalkthroughDayPhase.NIGHT -> listOf(Color(0xFF030712), Color(0xFF0A1424), Color(0xFF020617))
        },
      ),
  )

  // Static full-bleed ambient copy so corners are always rich aerial imagery even at 45° rotation
  val bgW = (imgW * coverScale * 1.06f).toInt().coerceAtLeast(1)
  val bgH = (imgH * coverScale * 1.06f).toInt().coerceAtLeast(1)
  drawImage(
    image = aerialBitmap,
    dstOffset = IntOffset(((size.width - bgW) * 0.5f).toInt(), ((size.height - bgH) * 0.5f).toInt()),
    dstSize = IntSize(bgW, bgH),
    alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.25f else 0.42f,
    filterQuality = FilterQuality.Medium,
  )

  // World-locked ultra-crisp 100%-opacity photorealistic 3D aerial render
  val zoomRatio = (state.zoom / world.defaultZoom).coerceIn(0.72f, 2.55f)
  val imgScale = coverScale * 1.24f * zoomRatio
  val drawW = imgW * imgScale
  val drawH = imgH * imgScale
  val pxPerWorldX = (drawW * 0.78f) / (world.worldHalfWidth * 2f)
  val pxPerWorldY = (drawH * 0.78f) / (world.worldHalfDepth * 2f)

  fun proj(wx: Float, wy: Float, wz: Float = 0f): Offset {
    val dx = (wx - state.cameraX) * pxPerWorldX
    val dy = (wy - state.cameraY) * pxPerWorldY
    val rx = dx * cosY - dy * sinY
    val ry = dx * sinY + dy * cosY
    return Offset(
      x = cx + rx,
      y = cy + ry - wz * zoomRatio * 0.95f,
    )
  }

  withTransform({
    translate(cx, cy)
    rotate(degrees = state.cameraYawDeg, pivot = Offset.Zero)
    translate(-state.cameraX * pxPerWorldX, -state.cameraY * pxPerWorldY)
  }) {
    drawImage(
      image = aerialBitmap,
      dstOffset = IntOffset((-drawW * 0.5f).toInt(), (-drawH * 0.5f).toInt()),
      dstSize = IntSize(drawW.toInt().coerceAtLeast(1), drawH.toInt().coerceAtLeast(1)),
      alpha = 1.0f,
      filterQuality = FilterQuality.High,
    )

    // Subtle crisp site boundary survey frame (delicate dashed glowing perimeter)
    val siteW = world.worldHalfWidth * 2f * pxPerWorldX
    val siteH = world.worldHalfDepth * 2f * pxPerWorldY
    drawRect(
      color = world.accentColor.copy(alpha = 0.28f),
      topLeft = Offset(-siteW * 0.5f, -siteH * 0.5f),
      size = Size(siteW, siteH),
      style = Stroke(width = 2.2f),
    )
  }

  // Atmospheric Day/Sunset/Night grading (subtle enough to preserve crisp photorealistic detail)
  when (state.dayPhase) {
    WalkthroughDayPhase.DAY -> Unit
    WalkthroughDayPhase.SUNSET -> drawRect(Color(0x36D97706))
    WalkthroughDayPhase.NIGHT -> drawRect(Color(0x78040B1A))
  }

  // Soft edge vignette so floating HUD glass pills pop cleanly over the bright aerial world
  drawRect(
    brush =
      Brush.radialGradient(
        colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.34f)),
        center = Offset(cx, cy),
        radius = size.maxDimension * 0.68f,
      ),
  )
  drawRect(
    brush = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.30f), Color.Transparent), startY = 0f, endY = 140.dp.toPx()),
  )
  drawRect(
    brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.28f)), startY = size.height - 160.dp.toPx(), endY = size.height),
  )

  val entityZoom = (zoomRatio * 1.16f).coerceIn(0.88f, 1.85f)

  // Dust trail particles
  for (p in state.dust) {
    val pos = proj(p.x, p.y, 2f)
    drawCircle(
      color = Color(0xFFF3E4CA).copy(alpha = (p.life * 0.55f).coerceIn(0f, 1f)),
      radius = p.size * entityZoom,
      center = pos,
    )
  }

  // Headlight glow cone at Sunset / Night
  if (state.dayPhase != WalkthroughDayPhase.DAY) {
    val hx = cos(state.vehicleHeadingRad)
    val hy = sin(state.vehicleHeadingRad)
    val nose = proj(state.vehicleX + hx * 14f, state.vehicleY + hy * 14f, 6f)
    val sideX = -hy
    val sideY = hx
    val leftFar = proj(state.vehicleX + hx * 120f + sideX * 34f, state.vehicleY + hy * 120f + sideY * 34f, 2f)
    val rightFar = proj(state.vehicleX + hx * 120f - sideX * 34f, state.vehicleY + hy * 120f - sideY * 34f, 2f)
    val beam = Path().apply { moveTo(nose.x, nose.y); lineTo(leftFar.x, leftFar.y); lineTo(rightFar.x, rightFar.y); close() }
    drawPath(
      beam,
      brush = Brush.radialGradient(colors = listOf(Color(0xBBFEF9C3), Color(0x00FEF9C3)), center = nose, radius = 140f * entityZoom),
    )
  }

  // Crisp glowing night floodlight halos at site lamp positions
  if (state.dayPhase != WalkthroughDayPhase.DAY) {
    for (s in world.structures) {
      if (s.kind != WalkthroughStructureKind.LAMP) continue
      val bulb = proj(s.x, s.y, s.height)
      if (bulb.x !in -80f..(size.width + 80f) || bulb.y !in -80f..(size.height + 80f)) continue
      drawCircle(
        brush = Brush.radialGradient(colors = listOf(Color(0x88FEF08A), Color(0x00FEF08A)), center = bulb, radius = 56f * entityZoom),
        radius = 56f * entityZoom,
        center = bulb,
      )
    }
  }

  // POI glowing rings and floating 3D diamond beacons
  for (poi in world.pois) {
    drawPoiBeacon(poi, poi.id == state.activePoiId, state.pulseTime, entityZoom, ::proj)
  }

  // Depth-sorted foreground hero entities (Patrol Pickup SUV + HSE Engineer)
  val nearVehicle = !state.inVehicle && hypot(state.playerX - state.vehicleX, state.playerY - state.vehicleY) < 48f
  val entityQueue = mutableListOf<Pair<Float, () -> Unit>>()
  entityQueue.add(
    depthKey(state.vehicleX, state.vehicleY, sinY, cosY) to {
      drawDetailedPatrolPickup(
        vx = state.vehicleX,
        vy = state.vehicleY,
        headingRad = state.vehicleHeadingRad,
        zoom = entityZoom * 1.12f,
        accent = world.accentColor,
        highlighted = nearVehicle,
        pulse = state.pulseTime,
        proj = ::proj,
      )
    },
  )
  if (!state.inVehicle) {
    entityQueue.add(
      (depthKey(state.playerX, state.playerY, sinY, cosY) + 0.05f) to {
        drawDetailedEngineerAvatar(
          px = state.playerX,
          py = state.playerY,
          headingRad = state.playerHeadingRad,
          walkCycle = state.walkCycle,
          isMoving = state.isMoving,
          isSprinting = state.isSprinting,
          zoom = entityZoom * 1.16f,
          proj = ::proj,
        )
      },
    )
  }
  entityQueue.sortBy { it.first }
  for ((_, drawFn) in entityQueue) drawFn()

  // Smart collision-culled floating POI/building pills (zero overlap, HUD safe zones respected!)
  if (state.showLabels) {
    val candidates = buildList {
      world.pois.forEach { poi ->
        val dist = hypot(poi.x - state.playerX, poi.y - state.playerY)
        val anchor = proj(poi.x, poi.y, if (poi.id == state.activePoiId) 68f else 54f)
        add(
          LabelCandidate(
            text = poi.titleFa,
            anchor = anchor,
            accentColor = poi.accentColor,
            priority = if (poi.id == state.activePoiId) -10000f else dist,
            isPoi = true,
          ),
        )
      }
      world.structures.forEach { s ->
        val label = s.label ?: return@forEach
        val dist = hypot(s.x - state.playerX, s.y - state.playerY)
        val anchor = proj(s.x, s.y, s.height + 16f)
        add(
          LabelCandidate(
            text = label,
            anchor = anchor,
            accentColor = s.accentColor,
            priority = 600f + dist,
            isPoi = false,
          ),
        )
      }
    }
    drawNonOverlappingLabels(
      candidates = candidates,
      maxCount = 5,
      labelTextPaint = labelTextPaint,
      labelBgPaint = labelBgPaint,
      labelStrokePaint = labelStrokePaint,
      leaderLinePaint = leaderLinePaint,
    )
  }
}

private fun DrawScope.renderSchematic3dMode(
  world: WalkthroughWorldSpec,
  state: WalkthroughEntityState,
  cx: Float,
  cy: Float,
  cosY: Float,
  sinY: Float,
  zoom: Float,
  labelTextPaint: Paint,
  labelBgPaint: Paint,
  labelStrokePaint: Paint,
  leaderLinePaint: Paint,
) {
  fun proj(wx: Float, wy: Float, wz: Float = 0f): Offset =
    projectIsoPoint(wx, wy, wz, state.cameraX, state.cameraY, cosY, sinY, zoom, cx, cy)

  // Upgraded rich desert terrain gradient with horizon atmospheric depth
  val outerDesertTop =
    when (state.dayPhase) {
      WalkthroughDayPhase.DAY -> Color(0xFFBFA176)
      WalkthroughDayPhase.SUNSET -> Color(0xFF9E6440)
      WalkthroughDayPhase.NIGHT -> Color(0xFF111B2E)
    }
  val outerDesertBot =
    when (state.dayPhase) {
      WalkthroughDayPhase.DAY -> world.groundBaseColor
      WalkthroughDayPhase.SUNSET -> Color(0xFF7C4D30)
      WalkthroughDayPhase.NIGHT -> Color(0xFF070D19)
    }
  drawRect(brush = Brush.verticalGradient(listOf(outerDesertTop, outerDesertBot)))

  // Topographic survey contour lines
  val contourColor = Color.Black.copy(alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.16f else 0.05f)
  for (ring in -12..12) {
    val wy = ring * 95f
    val p0 = proj(-1100f, wy)
    val p1 = proj(-300f, wy + sin(ring * 0.9f) * 24f)
    val p2 = proj(300f, wy - sin(ring * 1.1f) * 26f)
    val p3 = proj(1100f, wy)
    val ridge = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y) }
    drawPath(ridge, color = contourColor, style = Stroke(width = 2.0f))
  }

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

  // Subtle desert gravel texture specks
  val speckColor = Color(0xFF8C704E).copy(alpha = if (state.dayPhase == WalkthroughDayPhase.NIGHT) 0.12f else 0.16f)
  val startTileX = ((state.cameraX / 120f).toInt() - 4) * 120
  val startTileY = ((state.cameraY / 120f).toInt() - 4) * 120
  for (tx in startTileX..(startTileX + 960) step 120) {
    for (ty in startTileY..(startTileY + 960) step 120) {
      val sp = proj((tx + ((ty * 17) % 71)).toFloat(), (ty + ((tx * 13) % 61)).toFloat())
      if (sp.x in -20f..(size.width + 20f) && sp.y in -20f..(size.height + 20f)) {
        drawCircle(speckColor, radius = (2.8f * zoom).coerceAtLeast(1.4f), center = sp)
      }
    }
  }

  // Industrial concrete pads & fenced compounds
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
      style = Stroke(width = if (apron.hasFenceBorder) (2.4f * zoom).coerceAtLeast(1.4f) else 1.4f),
    )
  }

  drawPath(
    sitePath,
    color = Color(0xFF475569).copy(alpha = 0.65f),
    style = Stroke(width = (3.2f * zoom).coerceAtLeast(2f), join = StrokeJoin.Round),
  )

  // Roads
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
    drawPath(
      path,
      color = if (road.isDirt) Color(0xFFA0825C).copy(alpha = 0.55f) else Color(0xFFB8C1CC).copy(alpha = 0.85f),
      style = Stroke(width = roadPx + 6.5f * zoom, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(path, color = asphalt, style = Stroke(width = roadPx, cap = StrokeCap.Round, join = StrokeJoin.Round))

    if (road.isBoulevard) {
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
        val lineColor = if (road.isBoulevard) Color.White.copy(alpha = 0.78f) else Color(0xFFFDE047).copy(alpha = 0.72f)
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

  for (s in world.structures) {
    if (s.kind == WalkthroughStructureKind.WATER_POND) {
      drawWaterPond3d(s, zoom, state.pulseTime, ::proj)
    }
  }

  for (p in state.dust) {
    val pos = proj(p.x, p.y, 2f)
    drawCircle(color = Color(0xFFEBD9BE).copy(alpha = (p.life * 0.5f).coerceIn(0f, 1f)), radius = p.size * zoom, center = pos)
  }

  if (state.dayPhase != WalkthroughDayPhase.DAY) {
    val hx = cos(state.vehicleHeadingRad)
    val hy = sin(state.vehicleHeadingRad)
    val nose = proj(state.vehicleX + hx * 17f, state.vehicleY + hy * 17f, 6f)
    val sideX = -hy
    val sideY = hx
    val leftFar = proj(state.vehicleX + hx * 110f + sideX * 30f, state.vehicleY + hy * 110f + sideY * 30f, 2f)
    val rightFar = proj(state.vehicleX + hx * 110f - sideX * 30f, state.vehicleY + hy * 110f - sideY * 30f, 2f)
    val beam = Path().apply { moveTo(nose.x, nose.y); lineTo(leftFar.x, leftFar.y); lineTo(rightFar.x, rightFar.y); close() }
    drawPath(beam, brush = Brush.radialGradient(colors = listOf(Color(0x99FEF9C3), Color(0x00FEF9C3)), center = nose, radius = 110f * zoom))
  }

  val drawables = mutableListOf<Pair<Float, () -> Unit>>()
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
        drawables.add(depthKey(tx, ty, sinY, cosY) to { drawCypressTree3d(tx, ty, tr.radius, zoom, state.dayPhase, ::proj) })
      }
    }
  }

  for (s in world.structures) {
    if (s.kind == WalkthroughStructureKind.WATER_POND) continue
    drawables.add(depthKey(s.x, s.y, sinY, cosY) to { drawWalkthroughStructure3d(s, zoom, state.dayPhase, state.pulseTime, ::proj) })
  }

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

  val tint =
    when (state.dayPhase) {
      WalkthroughDayPhase.DAY -> Color.Transparent
      WalkthroughDayPhase.SUNSET -> Color(0x2CD97706)
      WalkthroughDayPhase.NIGHT -> Color(0x6C050B1C)
    }
  if (tint.alpha > 0f) drawRect(tint)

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

  // Subtle vignette for crisp depth
  drawRect(
    brush =
      Brush.radialGradient(
        colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.25f)),
        center = Offset(cx, cy),
        radius = size.maxDimension * 0.72f,
      ),
  )

  for (poi in world.pois) {
    drawPoiBeacon(poi, poi.id == state.activePoiId, state.pulseTime, zoom, ::proj)
  }

  // Collision-culled non-overlapping labels in schematic mode too!
  if (state.showLabels && zoom >= 0.75f) {
    val candidates = buildList {
      world.structures.forEach { s ->
        val text = s.label ?: return@forEach
        val dist = hypot(s.x - state.playerX, s.y - state.playerY)
        add(
          LabelCandidate(
            text = text,
            anchor = proj(s.x, s.y, s.height + 16f),
            accentColor = s.accentColor,
            priority = dist,
            isPoi = false,
          ),
        )
      }
      world.pois.forEach { poi ->
        val dist = hypot(poi.x - state.playerX, poi.y - state.playerY)
        add(
          LabelCandidate(
            text = poi.titleFa,
            anchor = proj(poi.x, poi.y, 58f),
            accentColor = poi.accentColor,
            priority = if (poi.id == state.activePoiId) -10000f else dist * 0.7f,
            isPoi = true,
          ),
        )
      }
    }
    drawNonOverlappingLabels(
      candidates = candidates,
      maxCount = 6,
      labelTextPaint = labelTextPaint,
      labelBgPaint = labelBgPaint,
      labelStrokePaint = labelStrokePaint,
      leaderLinePaint = leaderLinePaint,
    )
  }
}

private fun DrawScope.drawNonOverlappingLabels(
  candidates: List<LabelCandidate>,
  maxCount: Int,
  labelTextPaint: Paint,
  labelBgPaint: Paint,
  labelStrokePaint: Paint,
  leaderLinePaint: Paint,
) {
  if (candidates.isEmpty()) return
  val sorted = candidates.sortedBy { it.priority }
  labelTextPaint.textSize = (9.5f * density).coerceIn(22f, 34f)
  val padH = 9f * density
  val padGap = 7f * density
  val pillH = labelTextPaint.textSize + 9f * density

  // HUD safe-zone exclusion rects so floating labels NEVER collide with top bar, radar, rail, joystick, or actions
  val safeZones =
    listOf(
      RectF(0f, 0f, size.width, 138f * density), // Top HUD bar + minimap
      RectF(0f, 138f * density, 62f * density, size.height - 170f * density), // Left camera rail
      RectF(0f, size.height - 180f * density, 165f * density, size.height), // Bottom-left joystick
      RectF(size.width - 175f * density, size.height - 220f * density, size.width, size.height), // Bottom-right speedometer & actions
    )

  val placedRects = mutableListOf<RectF>()
  placedRects.addAll(safeZones)
  var drawn = 0

  drawIntoCanvas { canvas ->
    val nc = canvas.nativeCanvas
    for (c in sorted) {
      if (drawn >= maxCount) break
      if (c.anchor.x !in 16f..(size.width - 16f) || c.anchor.y !in 16f..(size.height - 16f)) continue

      val textWidth = labelTextPaint.measureText(c.text)
      val halfW = textWidth * 0.5f + padH
      val pillY = c.anchor.y - 16f * density
      val rect = RectF(c.anchor.x - halfW, pillY - pillH * 0.5f, c.anchor.x + halfW, pillY + pillH * 0.5f)
      val paddedRect = RectF(rect.left - padGap, rect.top - padGap, rect.right + padGap, rect.bottom + padGap)

      if (rect.left < 6f * density || rect.right > size.width - 6f * density || rect.top < 8f * density || rect.bottom > size.height - 8f * density) {
        continue
      }
      if (placedRects.any { RectF.intersects(it, paddedRect) }) continue

      val argbColor =
        android.graphics.Color.argb(
          220,
          (c.accentColor.red * 255).toInt(),
          (c.accentColor.green * 255).toInt(),
          (c.accentColor.blue * 255).toInt(),
        )
      leaderLinePaint.color = argbColor
      labelStrokePaint.color = argbColor

      // Thin leader line + crisp anchor dot
      nc.drawLine(c.anchor.x, c.anchor.y, c.anchor.x, rect.bottom, leaderLinePaint)
      nc.drawCircle(c.anchor.x, c.anchor.y, 3f * density, labelStrokePaint)

      // Sleek frosted pill badge
      nc.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, labelBgPaint)
      nc.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, labelStrokePaint)
      nc.drawText(c.text, c.anchor.x, pillY + labelTextPaint.textSize * 0.34f, labelTextPaint)

      placedRects.add(paddedRect)
      drawn++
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
  val bob = sin(pulse * 3.8f + poi.x * 0.03f) * 5.0f
  val ground = proj(poi.x, poi.y, 0f)
  val pulseScale = 1f + sin(pulse * 4.2f) * 0.14f
  val ringR = (if (isActive) 24f else 15f) * zoom * pulseScale

  // Soft ground beacon glow halo
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(poi.accentColor.copy(alpha = if (isActive) 0.45f else 0.25f), Color.Transparent),
        center = ground,
        radius = ringR * 1.45f,
      ),
    radius = ringR * 1.45f,
    center = ground,
  )

  drawOval(
    color = poi.accentColor.copy(alpha = if (isActive) 0.95f else 0.65f),
    topLeft = Offset(ground.x - ringR, ground.y - ringR * 0.62f),
    size = Size(ringR * 2f, ringR * 1.24f),
    style = Stroke(width = if (isActive) 3.2f else 2.2f),
  )

  val tip = proj(poi.x, poi.y, (if (isActive) 54f else 42f) + bob)
  // Subtle vertical beacon stem connecting ground ring to floating diamond
  drawLine(
    brush = Brush.verticalGradient(listOf(poi.accentColor.copy(alpha = 0.85f), poi.accentColor.copy(alpha = 0.12f)), startY = tip.y, endY = ground.y),
    start = tip,
    end = ground,
    strokeWidth = if (isActive) 2.4f else 1.5f,
  )

  val sz = (if (isActive) 12f else 9f) * zoom.coerceIn(0.85f, 1.35f)
  val diamond =
    Path().apply {
      moveTo(tip.x, tip.y - sz)
      lineTo(tip.x + sz * 0.86f, tip.y)
      lineTo(tip.x, tip.y + sz)
      lineTo(tip.x - sz * 0.86f, tip.y)
      close()
    }
  drawPath(diamond, color = poi.accentColor)
  drawPath(diamond, color = Color.White, style = Stroke(width = 1.8f))
}
