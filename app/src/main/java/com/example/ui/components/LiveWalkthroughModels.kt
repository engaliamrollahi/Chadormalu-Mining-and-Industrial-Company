package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.WalkthroughDayPhase
import com.example.model.WalkthroughStructure
import com.example.model.WalkthroughStructureKind
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawWalkthroughStructure3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  pulse: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  when (s.kind) {
    WalkthroughStructureKind.CYLINDRICAL_TANK,
    WalkthroughStructureKind.THICKENER,
    WalkthroughStructureKind.DOME,
    -> drawTankOrDome3d(s, zoom, dayPhase, proj)

    WalkthroughStructureKind.SOLAR_BLOCK -> drawRotatedSolarRow3d(s, zoom, proj)
    WalkthroughStructureKind.PARKING_CANOPY -> drawParkingCanopy3d(s, zoom, proj)
    WalkthroughStructureKind.SUBSTATION_BAY -> drawSubstationBay3d(s, zoom, dayPhase, proj)
    WalkthroughStructureKind.TRANSMISSION_TOWER -> drawTransmissionTower3d(s, zoom, proj)
    WalkthroughStructureKind.ACC_BANK -> drawAccCondenserBank3d(s, zoom, pulse, proj)
    WalkthroughStructureKind.GATE_HOUSE -> drawGateHouse3d(s, zoom, dayPhase, proj)

    WalkthroughStructureKind.LAMP -> {
      val base = proj(s.x, s.y, 0f)
      val top = proj(s.x, s.y, s.height)
      val arm = proj(s.x + 6f, s.y, s.height)
      drawLine(Color(0xFF475569), base, top, strokeWidth = (2.4f * zoom).coerceAtLeast(1.4f))
      drawLine(Color(0xFF64748B), top, arm, strokeWidth = (2f * zoom).coerceAtLeast(1.2f))
      drawCircle(
        color = if (dayPhase == WalkthroughDayPhase.DAY) Color(0xFFE2E8F0) else Color(0xFFFEF08A),
        radius = (3.4f * zoom).coerceAtLeast(2f),
        center = arm,
      )
    }

    WalkthroughStructureKind.WEATHER_MAST -> {
      val base = proj(s.x, s.y, 0f)
      val top = proj(s.x, s.y, s.height)
      drawLine(Color(0xFFCBD5E1), base, top, strokeWidth = (2.2f * zoom).coerceAtLeast(1.4f))
      drawLine(Color(0xFF94A3B8).copy(alpha = 0.5f), proj(s.x - 14f, s.y + 8f, 0f), proj(s.x, s.y, s.height * 0.72f), 1f)
      drawLine(Color(0xFF94A3B8).copy(alpha = 0.5f), proj(s.x + 14f, s.y + 8f, 0f), proj(s.x, s.y, s.height * 0.72f), 1f)
      drawLine(Color(0xFF38BDF8), proj(s.x - 10f, s.y, s.height - 9f), proj(s.x + 10f, s.y, s.height - 9f), (2f * zoom).coerceAtLeast(1.2f))
      val blink = ((pulse * 4f).toInt() % 2 == 0)
      drawCircle(color = if (blink) Color(0xFFEF4444) else Color(0xFF991B1B), radius = (3.8f * zoom).coerceAtLeast(2f), center = top)
    }

    else -> drawArchitecturalBox3d(s, zoom, dayPhase, proj)
  }
}

internal fun DrawScope.drawWaterPond3d(
  s: WalkthroughStructure,
  zoom: Float,
  pulse: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val pts =
    listOf(
      proj(s.x - hw, s.y - hd, 0f),
      proj(s.x + hw, s.y - hd, 0f),
      proj(s.x + hw, s.y + hd, 0f),
      proj(s.x - hw, s.y + hd, 0f),
    )
  val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
  drawPath(path, color = s.roofColor)
  drawPath(path, color = Color(0xFF64748B), style = Stroke(width = (3.2f * zoom).coerceAtLeast(1.8f)))
  // Subtle water shimmer ripples
  val shimmerShift = sin(pulse * 1.8f + s.x * 0.05f) * 6f
  val l = proj(s.x - hw * 0.65f + shimmerShift, s.y - hd * 0.25f, 0.5f)
  val r = proj(s.x + hw * 0.55f + shimmerShift, s.y - hd * 0.25f, 0.5f)
  drawLine(Color(0xFF67E8F9).copy(alpha = 0.28f), l, r, strokeWidth = (1.8f * zoom).coerceAtLeast(1f))
}

internal fun DrawScope.drawCypressTree3d(
  tx: Float,
  ty: Float,
  radius: Float,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  val base = proj(tx, ty, 0f)
  // Elongated desert shadow
  drawOval(
    color = Color.Black.copy(alpha = 0.22f),
    topLeft = Offset(base.x + 2f * zoom, base.y - radius * 0.35f * zoom),
    size = Size(radius * 2.2f * zoom, radius * 0.9f * zoom),
  )
  // Trunk
  val trunkTop = proj(tx, ty, radius * 1.3f)
  drawLine(Color(0xFF5C3A21), base, trunkTop, strokeWidth = (2.8f * zoom).coerceAtLeast(1.5f), cap = StrokeCap.Round)
  // 3 shaded foliage tiers (cypress / olive desert trees lining Chadormalu boulevard!)
  val cDark = if (dayPhase == WalkthroughDayPhase.NIGHT) Color(0xFF0E2918) else Color(0xFF1F4E2E)
  val cMid = if (dayPhase == WalkthroughDayPhase.NIGHT) Color(0xFF143A23) else Color(0xFF2D6A3E)
  val cLit = if (dayPhase == WalkthroughDayPhase.NIGHT) Color(0xFF1C4F30) else Color(0xFF428B52)
  drawCircle(cDark, radius = (radius * 1.05f * zoom).coerceAtLeast(2.8f), center = proj(tx, ty, radius * 1.35f))
  drawCircle(cMid, radius = (radius * 0.85f * zoom).coerceAtLeast(2.3f), center = proj(tx, ty, radius * 2.15f))
  drawCircle(cLit, radius = (radius * 0.56f * zoom).coerceAtLeast(1.8f), center = proj(tx - 1f, ty - 1f, radius * 2.85f))
}

private fun DrawScope.drawArchitecturalBox3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val h = s.height

  val baseWorld =
    listOf(
      rotateLocalToWorld(s.x, s.y, -hw, -hd, s.angleDeg),
      rotateLocalToWorld(s.x, s.y, hw, -hd, s.angleDeg),
      rotateLocalToWorld(s.x, s.y, hw, hd, s.angleDeg),
      rotateLocalToWorld(s.x, s.y, -hw, hd, s.angleDeg),
    )

  // Ground shadow offset
  val sh = baseWorld.map { proj(it.first + h * 0.34f, it.second + h * 0.2f, 0f) }
  drawPath(Path().apply { moveTo(sh[0].x, sh[0].y); sh.drop(1).forEach { lineTo(it.x, it.y) }; close() }, Color.Black.copy(alpha = 0.22f))

  val b = baseWorld.map { proj(it.first, it.second, 0f) }
  val t = baseWorld.map { proj(it.first, it.second, h) }

  val faces =
    listOf(
      Triple(listOf(b[0], b[1], t[1], t[0]), s.wallColor.shade(0.18f), b[0].y + b[1].y),
      Triple(listOf(b[1], b[2], t[2], t[1]), s.wallColor.shade(0.28f), b[1].y + b[2].y),
      Triple(listOf(b[2], b[3], t[3], t[2]), s.wallColor, b[2].y + b[3].y),
      Triple(listOf(b[3], b[0], t[0], t[3]), s.wallColor.shade(0.08f), b[3].y + b[0].y),
    ).sortedBy { it.third }

  for ((pts, col, _) in faces) {
    val fp = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    drawPath(fp, color = col)
    drawPath(fp, color = Color.Black.copy(alpha = 0.25f), style = Stroke(width = 1f))
    // Subtle industrial horizontal cladding stripes + lit windows
    if (h >= 18f && s.kind != WalkthroughStructureKind.CONVEYOR) {
      val winColor = if (dayPhase == WalkthroughDayPhase.DAY) Color(0xFF1E3A5F).copy(alpha = 0.42f) else Color(0xDDFEF08A)
      val midL = Offset((pts[0].x + pts[3].x) * 0.5f, (pts[0].y + pts[3].y) * 0.5f)
      val midR = Offset((pts[1].x + pts[2].x) * 0.5f, (pts[1].y + pts[2].y) * 0.5f)
      drawLine(winColor, midL, midR, strokeWidth = (3.0f * zoom).coerceAtLeast(1.4f))
    }
  }

  // Roof deck with parapet border
  val roof = Path().apply { moveTo(t[0].x, t[0].y); t.drop(1).forEach { lineTo(it.x, it.y) }; close() }
  drawPath(roof, color = s.roofColor)
  drawPath(roof, color = Color.White.copy(alpha = 0.42f), style = Stroke(width = (1.6f * zoom).coerceAtLeast(1f)))

  // Architectural roof details (ribs, ridge, HVAC, stacks!)
  when (s.kind) {
    WalkthroughStructureKind.TURBINE_HALL,
    WalkthroughStructureKind.BLUE_SHED,
    -> {
      // Corrugated metal roof ribs
      val ribs = (s.width / 16f).toInt().coerceIn(3, 8)
      for (i in 1 until ribs) {
        val lx = -hw + s.width * (i.toFloat() / ribs)
        val p0 = rotateLocalToWorld(s.x, s.y, lx, -hd, s.angleDeg)
        val p1 = rotateLocalToWorld(s.x, s.y, lx, hd, s.angleDeg)
        drawLine(Color.Black.copy(alpha = 0.14f), proj(p0.first, p0.second, h + 1f), proj(p1.first, p1.second, h + 1f), strokeWidth = 1.2f)
      }
      // Pitched ridge beam
      val r0 = rotateLocalToWorld(s.x, s.y, -hw, 0f, s.angleDeg)
      val r1 = rotateLocalToWorld(s.x, s.y, hw, 0f, s.angleDeg)
      drawLine(s.roofColor.brighten(0.18f), proj(r0.first, r0.second, h + 6f), proj(r1.first, r1.second, h + 6f), strokeWidth = (3f * zoom).coerceAtLeast(1.6f))
    }
    WalkthroughStructureKind.HRSG_BLOCK -> {
      // Tall red-white striped exhaust stack!
      val sb = proj(s.x, s.y, h)
      val st = proj(s.x, s.y, h + 44f)
      drawLine(Color(0xFFE2E8F0), sb, st, strokeWidth = (9f * zoom).coerceAtLeast(4f), cap = StrokeCap.Round)
      val mid1 = proj(s.x, s.y, h + 28f)
      val mid2 = proj(s.x, s.y, h + 36f)
      drawLine(Color(0xFFDC2626), mid1, mid2, strokeWidth = (9.2f * zoom).coerceAtLeast(4f))
      drawCircle(Color(0xFFEF4444), radius = (4.5f * zoom).coerceAtLeast(2.2f), center = st)
    }
    WalkthroughStructureKind.FURNACE_TOWER -> {
      val topCap = proj(s.x, s.y, h + 22f)
      drawLine(Color(0xFFE2E8F0), proj(s.x, s.y, h), topCap, strokeWidth = (12f * zoom).coerceAtLeast(6f))
      drawCircle(s.accentColor, radius = (6.8f * zoom).coerceAtLeast(3f), center = topCap)
    }
    WalkthroughStructureKind.BUILDING -> {
      // Rooftop HVAC unit
      val hv = proj(s.x + hw * 0.25f, s.y, h + 5f)
      drawRect(Color(0xFF94A3B8), Offset(hv.x - 5f * zoom, hv.y - 3f * zoom), Size(10f * zoom, 6f * zoom))
    }
    else -> Unit
  }
}

private fun DrawScope.drawGateHouse3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  drawArchitecturalBox3d(s, zoom, dayPhase, proj)
  // Security barrier arm
  val armBase = proj(s.x + s.width * 0.5f, s.y, 6f)
  val armTip = proj(s.x + s.width * 0.5f + 22f, s.y, 7f)
  drawLine(Color(0xFFEF4444), armBase, armTip, strokeWidth = (2.6f * zoom).coerceAtLeast(1.6f), cap = StrokeCap.Round)
}

private fun DrawScope.drawParkingCanopy3d(
  s: WalkthroughStructure,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val roofPts = listOf(proj(s.x - hw, s.y - hd, s.height), proj(s.x + hw, s.y - hd, s.height), proj(s.x + hw, s.y + hd, s.height), proj(s.x - hw, s.y + hd, s.height))
  // Support poles
  for (sy in listOf(-hd + 4f, 0f, hd - 4f)) {
    drawLine(Color(0xFF334155), proj(s.x, s.y + sy, 0f), proj(s.x, s.y + sy, s.height), strokeWidth = (2f * zoom).coerceAtLeast(1f))
  }
  // Tiny parked cars underneath canopy!
  val cars = (s.depth / 12f).toInt().coerceIn(2, 5)
  for (i in 0 until cars) {
    val cy = s.y - hd + 6f + i * ((s.depth - 12f) / (cars - 1).coerceAtLeast(1))
    val cp = proj(s.x, cy, 2f)
    val carCol = if (i % 3 == 0) Color(0xFFF8FAFC) else if (i % 3 == 1) Color(0xFFCBD5E1) else Color(0xFF475569)
    drawRect(carCol, Offset(cp.x - 4.5f * zoom, cp.y - 2.4f * zoom), Size(9f * zoom, 4.8f * zoom))
  }
  // Canopy blue roof
  val p = Path().apply { moveTo(roofPts[0].x, roofPts[0].y); roofPts.drop(1).forEach { lineTo(it.x, it.y) }; close() }
  drawPath(p, color = s.roofColor.copy(alpha = 0.94f))
  drawPath(p, color = Color(0xFF93C5FD).copy(alpha = 0.7f), style = Stroke(width = 1.2f))
}

private fun DrawScope.drawAccCondenserBank3d(
  s: WalkthroughStructure,
  zoom: Float,
  pulse: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  drawArchitecturalBox3d(s, zoom, WalkthroughDayPhase.DAY, proj)
  // Row of spinning ACC fan bays on top deck
  val cols = 2
  val rows = 4
  for (r in 0 until rows) {
    for (c in 0 until cols) {
      val fx = s.x - s.width * 0.25f + c * s.width * 0.5f
      val fy = s.y - s.depth * 0.36f + r * s.depth * 0.24f
      val fc = proj(fx, fy, s.height + 1f)
      drawOval(
        color = Color(0xFF0F172A),
        topLeft = Offset(fc.x - 6f * zoom, fc.y - 3.6f * zoom),
        size = Size(12f * zoom, 7.2f * zoom),
      )
      drawOval(
        color = Color(0xFF38BDF8).copy(alpha = 0.45f),
        topLeft = Offset(fc.x - 6f * zoom, fc.y - 3.6f * zoom),
        size = Size(12f * zoom, 7.2f * zoom),
        style = Stroke(width = 1f),
      )
      val ang = pulse * 8f + r + c
      drawLine(Color(0xFFCBD5E1), Offset(fc.x - cos(ang) * 4f * zoom, fc.y - sin(ang) * 2f * zoom), Offset(fc.x + cos(ang) * 4f * zoom, fc.y + sin(ang) * 2f * zoom), 1.4f)
    }
  }
}

private fun DrawScope.drawSubstationBay3d(
  s: WalkthroughStructure,
  zoom: Float,
  dayPhase: WalkthroughDayPhase,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  // Lattice steel gantry A-frames & overhead busbars (matching real HV switchyard!)
  val cols = (s.width / 32f).toInt().coerceIn(3, 6)
  for (i in 0..cols) {
    val lx = s.x - hw + s.width * (i.toFloat() / cols)
    drawLine(Color(0xFF64748B), proj(lx, s.y - hd, 0f), proj(lx, s.y - hd, s.height), (2f * zoom).coerceAtLeast(1.2f))
    drawLine(Color(0xFF64748B), proj(lx, s.y + hd, 0f), proj(lx, s.y + hd, s.height), (2f * zoom).coerceAtLeast(1.2f))
    drawLine(Color(0xFFCBD5E1), proj(lx, s.y - hd, s.height), proj(lx, s.y + hd, s.height), (2f * zoom).coerceAtLeast(1.2f))
  }
  // Overhead busbar conductors
  val busColor = if (dayPhase == WalkthroughDayPhase.NIGHT) s.accentColor.copy(alpha = 0.7f) else Color(0xFF1E293B).copy(alpha = 0.85f)
  for (fy in listOf(-hd * 0.6f, 0f, hd * 0.6f)) {
    drawLine(busColor, proj(s.x - hw, s.y + fy, s.height - 2f), proj(s.x + hw, s.y + fy, s.height - 2f), (1.3f * zoom).coerceAtLeast(0.8f))
  }
  // Ceramic insulator stacks
  for (i in 0 until cols) {
    val lx = s.x - hw + s.width * ((i + 0.5f) / cols)
    drawLine(Color(0xFFE2E8F0), proj(lx, s.y, 0f), proj(lx, s.y, 12f), (2.2f * zoom).coerceAtLeast(1.3f))
    drawCircle(s.accentColor, radius = (2.2f * zoom).coerceAtLeast(1.2f), center = proj(lx, s.y, 12.5f))
  }
}

private fun DrawScope.drawTransmissionTower3d(
  s: WalkthroughStructure,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val b0 = proj(s.x - 7f, s.y - 7f, 0f)
  val b1 = proj(s.x + 7f, s.y - 7f, 0f)
  val b2 = proj(s.x + 7f, s.y + 7f, 0f)
  val b3 = proj(s.x - 7f, s.y + 7f, 0f)
  val top = proj(s.x, s.y, s.height)
  val steel = Color(0xFF64748B)
  for (bp in listOf(b0, b1, b2, b3)) {
    drawLine(steel, bp, top, strokeWidth = (1.6f * zoom).coerceAtLeast(1f))
  }
  // Double HV cross-arms
  for (ah in listOf(s.height * 0.68f, s.height * 0.88f)) {
    drawLine(Color(0xFF94A3B8), proj(s.x - 16f, s.y, ah), proj(s.x + 16f, s.y, ah), (2f * zoom).coerceAtLeast(1.1f))
    drawCircle(Color(0xFFE2E8F0), radius = (1.6f * zoom).coerceAtLeast(1f), center = proj(s.x - 16f, s.y, ah - 3f))
    drawCircle(Color(0xFFE2E8F0), radius = (1.6f * zoom).coerceAtLeast(1f), center = proj(s.x + 16f, s.y, ah - 3f))
  }
}

private fun DrawScope.drawRotatedSolarRow3d(
  s: WalkthroughStructure,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val hw = s.width * 0.5f
  val hd = s.depth * 0.5f
  val c0 = rotateLocalToWorld(s.x, s.y, -hw, -hd, s.angleDeg)
  val c1 = rotateLocalToWorld(s.x, s.y, hw, -hd, s.angleDeg)
  val c2 = rotateLocalToWorld(s.x, s.y, hw, hd, s.angleDeg)
  val c3 = rotateLocalToWorld(s.x, s.y, -hw, hd, s.angleDeg)

  // Soft shadow on sand
  val sh = listOf(c0, c1, c2, c3).map { proj(it.first + 2f, it.second + 3f, 0f) }
  drawPath(Path().apply { moveTo(sh[0].x, sh[0].y); sh.drop(1).forEach { lineTo(it.x, it.y) }; close() }, Color.Black.copy(alpha = 0.22f))

  // Tilted glossy photovoltaic table
  val p0 = proj(c0.first, c0.second, s.height + 5f)
  val p1 = proj(c1.first, c1.second, s.height + 5f)
  val p2 = proj(c2.first, c2.second, s.height - 1f)
  val p3 = proj(c3.first, c3.second, s.height - 1f)

  val panel = Path().apply { moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close() }
  drawPath(panel, color = Color(0xFF132D52))
  // Specular sun strip
  drawPath(
    panel,
    brush = Brush.linearGradient(colors = listOf(Color(0x5538BDF8), Color(0x00000000), Color(0x2860A5FA)), start = p0, end = p2),
  )
  drawPath(panel, color = Color(0xFF93C5FD).copy(alpha = 0.72f), style = Stroke(width = 1.1f))
}

private fun DrawScope.drawTankOrDome3d(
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
    color = Color.Black.copy(alpha = 0.26f),
    topLeft = Offset(base.x - rx + 10f * zoom, base.y - ry + 5f * zoom),
    size = Size(rx * 2f, ry * 2f),
  )

  val bodyBrush =
    Brush.horizontalGradient(
      colors = listOf(s.wallColor.shade(0.24f), s.wallColor.brighten(0.10f), s.wallColor.shade(0.32f)),
      startX = base.x - rx,
      endX = base.x + rx,
    )
  drawRect(bodyBrush, Offset(top.x - rx, top.y), Size(rx * 2f, base.y - top.y))
  drawOval(bodyBrush, Offset(base.x - rx, base.y - ry), Size(rx * 2f, ry * 2f))

  // Horizontal weld bands on storage tanks
  if (s.kind == WalkthroughStructureKind.CYLINDRICAL_TANK) {
    for (frac in listOf(0.33f, 0.66f)) {
      val bandY = base.y - (base.y - top.y) * frac
      drawLine(Color.Black.copy(alpha = 0.14f), Offset(base.x - rx, bandY), Offset(base.x + rx, bandY), 1.2f)
    }
  }

  // Roof deck / water surface
  drawOval(
    color = if (s.kind == WalkthroughStructureKind.THICKENER) Color(0xFF0E7490) else s.roofColor,
    topLeft = Offset(top.x - rx, top.y - ry),
    size = Size(rx * 2f, ry * 2f),
  )
  // Safety perimeter handrail ring
  drawOval(
    color = if (dayPhase == WalkthroughDayPhase.NIGHT) s.accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.68f),
    topLeft = Offset(top.x - rx, top.y - ry),
    size = Size(rx * 2f, ry * 2f),
    style = Stroke(width = (1.8f * zoom).coerceAtLeast(1f)),
  )

  if (s.kind == WalkthroughStructureKind.THICKENER) {
    drawLine(Color(0xFFE2E8F0), Offset(top.x - rx * 0.96f, top.y), Offset(top.x + rx * 0.96f, top.y), (2.8f * zoom).coerceAtLeast(1.6f))
  } else {
    drawCircle(s.roofColor.shade(0.18f), radius = (4.2f * zoom).coerceAtLeast(2.2f), center = top)
  }
}

internal fun DrawScope.drawDetailedPatrolPickup(
  vx: Float,
  vy: Float,
  headingRad: Float,
  zoom: Float,
  accent: Color,
  highlighted: Boolean,
  pulse: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val ground = proj(vx, vy, 0f)
  if (highlighted) {
    val ringR = (28f + sin(pulse * 5.2f) * 3f) * zoom
    drawOval(accent.copy(alpha = 0.68f), Offset(ground.x - ringR, ground.y - ringR * ISO_PITCH), Size(ringR * 2f, ringR * 2f * ISO_PITCH), style = Stroke(2.6f))
  }
  val base = proj(vx, vy, 2.5f)
  val cab = proj(vx, vy, 12.5f)
  val deg = Math.toDegrees(headingRad.toDouble()).toFloat()

  drawOval(Color.Black.copy(alpha = 0.34f), Offset(base.x - 18f * zoom, base.y - 10f * zoom), Size(36f * zoom, 20f * zoom))

  rotate(deg, base) {
    // 4 rubber tires
    for ((tx, ty) in listOf(-10f to -8.5f, 10f to -8.5f, -10f to 8.5f, 10f to 8.5f)) {
      drawRoundRect(Color(0xFF0F172A), Offset(base.x + (tx - 3.6f) * zoom, base.y + (ty - 2f) * zoom), Size(7.2f * zoom, 4f * zoom), CornerRadius(1.5f * zoom))
    }
    // Pickup chassis
    drawRoundRect(Color(0xFFF8FAFC), Offset(base.x - 17f * zoom, base.y - 8.5f * zoom), Size(34f * zoom, 17f * zoom), CornerRadius(4.2f * zoom))
    // Rear dark cargo bed liner
    drawRoundRect(Color(0xFF334155), Offset(base.x - 15.5f * zoom, base.y - 6.8f * zoom), Size(12.5f * zoom, 13.6f * zoom), CornerRadius(2f * zoom))
    // Side industrial safety stripe
    drawRect(accent, Offset(base.x - 17f * zoom, base.y - 1.8f * zoom), Size(34f * zoom, 3.6f * zoom))
    // Headlights & Taillights
    drawCircle(Color(0xFFFEF08A), 2.1f * zoom, Offset(base.x + 16.5f * zoom, base.y - 5.2f * zoom))
    drawCircle(Color(0xFFFEF08A), 2.1f * zoom, Offset(base.x + 16.5f * zoom, base.y + 5.2f * zoom))
    drawCircle(Color(0xFFEF4444), 1.8f * zoom, Offset(base.x - 16.5f * zoom, base.y - 5.2f * zoom))
    drawCircle(Color(0xFFEF4444), 1.8f * zoom, Offset(base.x - 16.5f * zoom, base.y + 5.2f * zoom))
  }
  rotate(deg, cab) {
    // Double cab roof + reflective windshield
    drawRoundRect(Color(0xFFE2E8F0), Offset(cab.x - 3f * zoom, cab.y - 6.8f * zoom), Size(13f * zoom, 13.6f * zoom), CornerRadius(3f * zoom))
    drawRoundRect(Color(0xFF0F172A), Offset(cab.x + 6f * zoom, cab.y - 5.8f * zoom), Size(4.2f * zoom, 11.6f * zoom), CornerRadius(1.5f * zoom))
    // Amber/cyan safety roof beacon
    val blink = ((pulse * 6f).toInt() % 2 == 0)
    drawCircle(if (blink) Color(0xFFF59E0B) else Color(0xFF38BDF8), 2.4f * zoom, Offset(cab.x + 2f * zoom, cab.y))
  }
}

internal fun DrawScope.drawDetailedEngineerAvatar(
  px: Float,
  py: Float,
  headingRad: Float,
  walkCycle: Float,
  isMoving: Boolean,
  isSprinting: Boolean,
  zoom: Float,
  proj: (Float, Float, Float) -> Offset,
) {
  val z = zoom * 1.16f // Slightly larger crisp stylized character!
  val footCenter = proj(px, py, 0f)
  val stride = if (isMoving) sin(walkCycle * 10.5f) * (if (isSprinting) 6.5f else 4.4f) else 0f
  val bob = if (isMoving) abs(sin(walkCycle * 10.5f)) * (if (isSprinting) 3.8f else 2.2f) else sin(walkCycle * 2.2f) * 0.4f

  // Crisp glowing player ground halo + shadow
  drawOval(Color(0xFF22D3EE).copy(alpha = 0.52f), Offset(footCenter.x - 12f * z, footCenter.y - 7f * z), Size(24f * z, 14f * z), style = Stroke(2.2f))
  drawOval(Color.Black.copy(alpha = 0.36f), Offset(footCenter.x - 8f * z, footCenter.y - 4.5f * z), Size(16f * z, 9f * z))

  val sx = -sin(headingRad)
  val sy = cos(headingRad)
  val fx = cos(headingRad)
  val fy = sin(headingRad)

  // Navy safety boots & trousers
  val lFoot = proj(px + sx * 3.8f + fx * stride, py + sy * 3.8f + fy * stride, 0f)
  val rFoot = proj(px - sx * 3.8f - fx * stride, py - sy * 3.8f - fy * stride, 0f)
  val lHip = proj(px + sx * 3.2f, py + sy * 3.2f, 11f + bob)
  val rHip = proj(px - sx * 3.2f, py - sy * 3.2f, 11f + bob)
  drawLine(Color(0xFF1E3A5F), lFoot, lHip, strokeWidth = (4.8f * z).coerceAtLeast(2.6f), cap = StrokeCap.Round)
  drawLine(Color(0xFF162C49), rFoot, rHip, strokeWidth = (4.8f * z).coerceAtLeast(2.6f), cap = StrokeCap.Round)
  drawCircle(Color(0xFF451A03), (2.7f * z).coerceAtLeast(1.6f), lFoot)
  drawCircle(Color(0xFF451A03), (2.7f * z).coerceAtLeast(1.6f), rFoot)

  // Layered torso + high-visibility orange HSE safety vest with silver reflective stripes!
  val pelvis = proj(px, py, 10.5f + bob)
  val shoulder = proj(px, py, 20.5f + bob)
  drawLine(Color(0xFF0369A1), pelvis, shoulder, strokeWidth = (12f * z).coerceAtLeast(6f), cap = StrokeCap.Round)
  drawLine(Color(0xFFF97316), proj(px, py, 12.5f + bob), proj(px, py, 19f + bob), strokeWidth = (12.2f * z).coerceAtLeast(6f), cap = StrokeCap.Round)
  drawLine(Color(0xFFE2E8F0), proj(px + sx * 5f, py + sy * 5f, 14f + bob), proj(px - sx * 5f, py - sy * 5f, 14f + bob), strokeWidth = (1.8f * z).coerceAtLeast(1.2f))

  // Swinging gloved arms
  val lSh = proj(px + sx * 6.2f, py + sy * 6.2f, 19.5f + bob)
  val rSh = proj(px - sx * 6.2f, py - sy * 6.2f, 19.5f + bob)
  val lHand = proj(px + sx * 7.2f - fx * stride * 0.85f, py + sy * 7.2f - fy * stride * 0.85f, 12f + bob)
  val rHand = proj(px - sx * 7.2f + fx * stride * 0.85f, py - sy * 7.2f + fy * stride * 0.85f, 12f + bob)
  drawLine(Color(0xFF0284C7), lSh, lHand, strokeWidth = (3.8f * z).coerceAtLeast(2.2f), cap = StrokeCap.Round)
  drawLine(Color(0xFF0284C7), rSh, rHand, strokeWidth = (3.8f * z).coerceAtLeast(2.2f), cap = StrokeCap.Round)
  drawCircle(Color(0xFF334155), (2.2f * z).coerceAtLeast(1.4f), lHand)
  drawCircle(Color(0xFF334155), (2.2f * z).coerceAtLeast(1.4f), rHand)

  // Sculpted head, sunglasses/visor, and bright 3D yellow engineering hard hat with brim + headlamp!
  val head = proj(px, py, 26f + bob)
  drawCircle(Color(0xFFF3C89B), radius = (5.4f * z).coerceAtLeast(3.2f), center = head)
  val glasses = proj(px + fx * 3.8f, py + fy * 3.8f, 26.2f + bob)
  drawCircle(Color(0xFF0F172A), radius = (2.1f * z).coerceAtLeast(1.3f), center = glasses)

  // Hard hat brim + dome + headlamp
  val brim = proj(px + fx * 1.4f, py + fy * 1.4f, 28.2f + bob)
  drawOval(Color(0xFFEAB308), Offset(brim.x - 6.8f * z, brim.y - 4.4f * z), Size(13.6f * z, 8.8f * z))
  val crown = proj(px, py, 29.8f + bob)
  drawCircle(Color(0xFFFACC15), radius = (5.8f * z).coerceAtLeast(3.4f), center = crown)
  drawCircle(Color(0xFFFEF9C3), radius = (1.9f * z).coerceAtLeast(1.1f), center = proj(px + fx * 5.2f, py + fy * 5.2f, 29.4f + bob))
}

private fun Color.shade(amount: Float): Color =
  Color((red * (1f - amount)).coerceIn(0f, 1f), (green * (1f - amount)).coerceIn(0f, 1f), (blue * (1f - amount)).coerceIn(0f, 1f), alpha)

private fun Color.brighten(amount: Float): Color =
  Color((red + (1f - red) * amount).coerceIn(0f, 1f), (green + (1f - green) * amount).coerceIn(0f, 1f), (blue + (1f - blue) * amount).coerceIn(0f, 1f), alpha)
