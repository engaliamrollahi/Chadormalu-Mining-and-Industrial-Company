package com.example.ui.walkthrough3d

import android.opengl.GLES20
import androidx.compose.ui.graphics.Color
import com.example.model.WalkthroughStructure
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal const val STRIDE_FLOATS = 12 // x, y, z, nx, ny, nz, u, v, r, g, b, a
internal const val STRIDE_BYTES = STRIDE_FLOATS * 4

internal class GpuMesh(
  val vboId: Int,
  val vertexCount: Int,
  val texture: GlMatTex,
  val shininess: Float = 16f,
  val specStrength: Float = 0.2f,
  val emissive: Float = 0f,
  val metallic: Float = 0.05f,
  val roughness: Float = 0.72f,
)

internal class MeshAccumulator(
  val texture: GlMatTex,
  val shininess: Float = 16f,
  val specStrength: Float = 0.2f,
  val emissive: Float = 0f,
  val metallic: Float = 0.05f,
  val roughness: Float = 0.72f,
) {
  private var data = FloatArray(1024)
  var floatCount = 0
    private set

  private fun ensureCapacity(extra: Int) {
    if (floatCount + extra > data.size) {
      data = data.copyOf((data.size * 2).coerceAtLeast(floatCount + extra))
    }
  }

  fun addVertex(
    x: Float,
    y: Float,
    z: Float,
    nx: Float,
    ny: Float,
    nz: Float,
    u: Float,
    v: Float,
    r: Float,
    g: Float,
    b: Float,
    a: Float = 1f,
  ) {
    ensureCapacity(STRIDE_FLOATS)
    data[floatCount++] = x
    data[floatCount++] = y
    data[floatCount++] = z
    data[floatCount++] = nx
    data[floatCount++] = ny
    data[floatCount++] = nz
    data[floatCount++] = u
    data[floatCount++] = v
    data[floatCount++] = r
    data[floatCount++] = g
    data[floatCount++] = b
    data[floatCount++] = a
  }

  fun addTri(
    x0: Float, y0: Float, z0: Float, u0: Float, v0: Float,
    x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
    x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
    nx: Float, ny: Float, nz: Float,
    c: Color,
    a: Float = 1f,
  ) {
    addVertex(x0, y0, z0, nx, ny, nz, u0, v0, c.red, c.green, c.blue, a)
    addVertex(x1, y1, z1, nx, ny, nz, u1, v1, c.red, c.green, c.blue, a)
    addVertex(x2, y2, z2, nx, ny, nz, u2, v2, c.red, c.green, c.blue, a)
  }

  fun addQuad(
    x0: Float, y0: Float, z0: Float, u0: Float, v0: Float,
    x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
    x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
    x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
    nx: Float, ny: Float, nz: Float,
    c: Color,
    a: Float = 1f,
  ) {
    addTri(x0, y0, z0, u0, v0, x1, y1, z1, u1, v1, x2, y2, z2, u2, v2, nx, ny, nz, c, a)
    addTri(x0, y0, z0, u0, v0, x2, y2, z2, u2, v2, x3, y3, z3, u3, v3, nx, ny, nz, c, a)
  }

  fun addTransformedBox(
    cx: Float,
    cy: Float,
    cz: Float,
    w: Float,
    h: Float,
    d: Float,
    yawRad: Float,
    color: Color,
    uvScale: Float = 0.04f,
    pitchXRad: Float = 0f,
  ) {
    val hw = w * 0.5f
    val hh = h * 0.5f
    val hd = d * 0.5f
    val cyaw = cos(yawRad)
    val syaw = sin(yawRad)
    val cp = cos(pitchXRad)
    val sp = sin(pitchXRad)

    fun xf(lx: Float, ly: Float, lz: Float): Triple<Float, Float, Float> {
      // Pitch around local X first (for tilted solar panels & canopies)
      val py = ly * cp - lz * sp
      val pz = ly * sp + lz * cp
      // Then yaw around world Y
      val rx = lx * cyaw - pz * syaw
      val rz = lx * syaw + pz * cyaw
      return Triple(cx + rx, cy + py, cz + rz)
    }

    fun xfn(nx: Float, ny: Float, nz: Float): Triple<Float, Float, Float> {
      val py = ny * cp - nz * sp
      val pz = ny * sp + nz * cp
      return Triple(nx * cyaw - pz * syaw, py, nx * syaw + pz * cyaw)
    }

    val p000 = xf(-hw, -hh, -hd)
    val p100 = xf(hw, -hh, -hd)
    val p110 = xf(hw, hh, -hd)
    val p010 = xf(-hw, hh, -hd)
    val p001 = xf(-hw, -hh, hd)
    val p101 = xf(hw, -hh, hd)
    val p111 = xf(hw, hh, hd)
    val p011 = xf(-hw, hh, hd)

    val uw = w * uvScale
    val vh = h * uvScale
    val vd = d * uvScale

    // Front (+Z)
    val nf = xfn(0f, 0f, 1f)
    addQuad(p001.first, p001.second, p001.third, 0f, vh, p101.first, p101.second, p101.third, uw, vh, p111.first, p111.second, p111.third, uw, 0f, p011.first, p011.second, p011.third, 0f, 0f, nf.first, nf.second, nf.third, color)
    // Back (-Z)
    val nb = xfn(0f, 0f, -1f)
    addQuad(p100.first, p100.second, p100.third, 0f, vh, p000.first, p000.second, p000.third, uw, vh, p010.first, p010.second, p010.third, uw, 0f, p110.first, p110.second, p110.third, 0f, 0f, nb.first, nb.second, nb.third, color)
    // Right (+X)
    val nr = xfn(1f, 0f, 0f)
    addQuad(p101.first, p101.second, p101.third, 0f, vh, p100.first, p100.second, p100.third, vd, vh, p110.first, p110.second, p110.third, vd, 0f, p111.first, p111.second, p111.third, 0f, 0f, nr.first, nr.second, nr.third, color)
    // Left (-X)
    val nl = xfn(-1f, 0f, 0f)
    addQuad(p000.first, p000.second, p000.third, 0f, vh, p001.first, p001.second, p001.third, vd, vh, p011.first, p011.second, p011.third, vd, 0f, p010.first, p010.second, p010.third, 0f, 0f, nl.first, nl.second, nl.third, color)
    // Top (+Y)
    val nt = xfn(0f, 1f, 0f)
    addQuad(p011.first, p011.second, p011.third, 0f, vd, p111.first, p111.second, p111.third, uw, vd, p110.first, p110.second, p110.third, uw, 0f, p010.first, p010.second, p010.third, 0f, 0f, nt.first, nt.second, nt.third, color)
    // Bottom (-Y)
    val nd = xfn(0f, -1f, 0f)
    addQuad(p000.first, p000.second, p000.third, 0f, vd, p100.first, p100.second, p100.third, uw, vd, p101.first, p101.second, p101.third, uw, 0f, p001.first, p001.second, p001.third, 0f, 0f, nd.first, nd.second, nd.third, color)
  }

  fun addCylinder(
    cx: Float,
    baseY: Float,
    cz: Float,
    bottomR: Float,
    topR: Float,
    h: Float,
    segments: Int,
    color: Color,
    capTop: Boolean = true,
    coneTopH: Float = 0f,
    uvRepX: Float = 1f,
  ) {
    for (i in 0 until segments) {
      val a0 = (i.toFloat() / segments) * (2f * PI.toFloat())
      val a1 = ((i + 1).toFloat() / segments) * (2f * PI.toFloat())
      val c0 = cos(a0)
      val s0 = sin(a0)
      val c1 = cos(a1)
      val s1 = sin(a1)
      val u0 = (i.toFloat() / segments) * uvRepX
      val u1 = ((i + 1).toFloat() / segments) * uvRepX

      val x0b = cx + c0 * bottomR
      val z0b = cz + s0 * bottomR
      val x1b = cx + c1 * bottomR
      val z1b = cz + s1 * bottomR
      val x0t = cx + c0 * topR
      val z0t = cz + s0 * topR
      val x1t = cx + c1 * topR
      val z1t = cz + s1 * topR

      val nx = (c0 + c1) * 0.5f
      val nz = (s0 + s1) * 0.5f
      addQuad(
        x0b, baseY, z0b, u0, 1f,
        x1b, baseY, z1b, u1, 1f,
        x1t, baseY + h, z1t, u1, 0f,
        x0t, baseY + h, z0t, u0, 0f,
        nx, 0.08f, nz,
        color,
      )
      if (capTop) {
        addTri(
          cx, baseY + h + coneTopH, cz, 0.5f, 0.5f,
          x1t, baseY + h, z1t, 0.5f + c1 * 0.5f, 0.5f + s1 * 0.5f,
          x0t, baseY + h, z0t, 0.5f + c0 * 0.5f, 0.5f + s0 * 0.5f,
          0f, 1f, 0f,
          color,
        )
      }
    }
  }

  fun addHemisphereDome(cx: Float, baseY: Float, cz: Float, radius: Float, height: Float, color: Color, rings: Int = 7, segs: Int = 18) {
    for (r in 0 until rings) {
      val phi0 = (r.toFloat() / rings) * (PI.toFloat() * 0.5f)
      val phi1 = ((r + 1).toFloat() / rings) * (PI.toFloat() * 0.5f)
      val y0 = baseY + sin(phi0) * height
      val y1 = baseY + sin(phi1) * height
      val rad0 = cos(phi0) * radius
      val rad1 = cos(phi1) * radius
      for (s in 0 until segs) {
        val th0 = (s.toFloat() / segs) * (2f * PI.toFloat())
        val th1 = ((s + 1).toFloat() / segs) * (2f * PI.toFloat())
        val c0 = cos(th0); val s0 = sin(th0)
        val c1 = cos(th1); val s1 = sin(th1)
        val nLen = 0.001f + hypot((c0 + c1) * 0.5f * cos(phi0), sin(phi0))
        addQuad(
          cx + c0 * rad0, y0, cz + s0 * rad0, s.toFloat() / segs, r.toFloat() / rings,
          cx + c1 * rad0, y0, cz + s1 * rad0, (s + 1).toFloat() / segs, r.toFloat() / rings,
          cx + c1 * rad1, y1, cz + s1 * rad1, (s + 1).toFloat() / segs, (r + 1).toFloat() / rings,
          cx + c0 * rad1, y1, cz + s0 * rad1, s.toFloat() / segs, (r + 1).toFloat() / rings,
          ((c0 + c1) * 0.5f * cos(phi0)) / nLen, sin(phi0) / nLen, ((s0 + s1) * 0.5f * cos(phi0)) / nLen,
          color,
        )
      }
    }
  }

  fun uploadToGpu(): GpuMesh? {
    if (floatCount == 0) return null
    val fb: FloatBuffer =
      ByteBuffer.allocateDirect(floatCount * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
        put(data, 0, floatCount)
        position(0)
      }
    val ids = IntArray(1)
    GLES20.glGenBuffers(1, ids, 0)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, ids[0])
    GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, floatCount * 4, fb, GLES20.GL_STATIC_DRAW)
    GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    return GpuMesh(ids[0], floatCount / STRIDE_FLOATS, texture, shininess, specStrength, emissive, metallic, roughness)
  }
}

internal object Gl3dWorldBuilder {

  /**
   * Stage 1 (immediate frame-1 load): geo-referenced terrain + raised asphalt roads & industrial pads.
   */
  fun buildTerrainAndRoadsStage(world: WalkthroughWorldSpec, terrainGridSize: Int = 46): List<GpuMesh> {
    val desert = MeshAccumulator(GlMatTex.DESERT, shininess = 4f, specStrength = 0.04f, metallic = 0.0f, roughness = 0.94f)
    val asphalt = MeshAccumulator(GlMatTex.ASPHALT, shininess = 18f, specStrength = 0.14f, metallic = 0.02f, roughness = 0.80f)
    val concrete = MeshAccumulator(GlMatTex.CONCRETE, shininess = 10f, specStrength = 0.10f, metallic = 0.02f, roughness = 0.86f)
    val solid = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 32f, specStrength = 0.35f, emissive = 0.30f, metallic = 0.05f, roughness = 0.45f)

    // 1. REAL 3D TERRAIN synced with Gl3dTerrainGeoProvider.sampleTerrainLocalY() & active preset grid resolution
    buildDesertMountainsTerrain(desert, world.worldHalfWidth, world.worldHalfDepth, terrainGridSize.coerceIn(18, 68))

    // 2. Concrete aprons & fenced industrial pads
    for (ap in world.apronRects) {
      val yaw = Math.toRadians(ap.angleDeg.toDouble()).toFloat()
      concrete.addTransformedBox(ap.x, 0.35f, ap.y, ap.width, 0.7f, ap.depth, yaw, ap.color, uvScale = 0.03f)
      if (ap.hasFenceBorder) {
        val hw = ap.width * 0.5f
        val hd = ap.depth * 0.5f
        val wallH = 3.2f
        val fc = Color(0xFFB6C2CF)
        concrete.addTransformedBox(ap.x, wallH * 0.5f, ap.y - hd, ap.width, wallH, 1.4f, yaw, fc)
        concrete.addTransformedBox(ap.x, wallH * 0.5f, ap.y + hd, ap.width, wallH, 1.4f, yaw, fc)
        concrete.addTransformedBox(ap.x - hw, wallH * 0.5f, ap.y, 1.4f, wallH, ap.depth, yaw, fc)
        concrete.addTransformedBox(ap.x + hw, wallH * 0.5f, ap.y, 1.4f, wallH, ap.depth, yaw, fc)
      }
    }

    // 3. Raised asphalt boulevards with curbs, median islands & crisp white/yellow lane dashes!
    for (road in world.roads) {
      for (i in 0 until road.points.lastIndex) {
        val (x1, z1) = road.points[i]
        val (x2, z2) = road.points[i + 1]
        val dx = x2 - x1
        val dz = z2 - z1
        val len = hypot(dx, dz).coerceAtLeast(1f)
        val cx = (x1 + x2) * 0.5f
        val cz = (z1 + z2) * 0.5f
        val yaw = -kotlin.math.atan2(dz, dx)
        val target = if (road.isConcrete) concrete else if (road.isDirt) desert else asphalt
        val roadColor =
          when {
            road.isDirt -> Color(0xFFBC9E72)
            road.isConcrete -> Color(0xFF8E9AA6)
            else -> Color(0xFFE0E5EC)
          }
        // Curb shoulder
        if (!road.isDirt) {
          concrete.addTransformedBox(cx, 0.55f, cz, len + road.width * 0.35f, 0.6f, road.width + 6f, yaw, Color(0xFFCFD8E3), uvScale = 0.04f)
        }
        target.addTransformedBox(cx, 0.72f, cz, len + road.width * 0.2f, 0.55f, road.width, yaw, roadColor, uvScale = 0.03f)

        // Boulevard center divider & lane stripes
        if (road.isBoulevard) {
          concrete.addTransformedBox(cx, 1.2f, cz, len, 0.9f, 3.2f, yaw, Color(0xFFE2E8F0))
        }
        if (road.hasCenterLine && !road.isDirt) {
          val dashes = (len / 20f).toInt().coerceAtLeast(1)
          val lineCol = if (road.isBoulevard) Color(0xFFF8FAFC) else Color(0xFFFACC15)
          for (d in 0 until dashes step 2) {
            val t = (d + 0.5f) / dashes
            val lx = x1 + dx * t
            val lz = z1 + dz * t
            solid.addTransformedBox(lx, 1.06f, lz, 9f, 0.14f, 1.2f, yaw, lineCol)
          }
        }
      }
    }

    return listOfNotNull(
      desert.uploadToGpu(),
      asphalt.uploadToGpu(),
      concrete.uploadToGpu(),
      solid.uploadToGpu(),
    )
  }

  /**
   * Stage 2 (streamed right after Stage 1): LOD-aware buildings, towers, solar arrays, tanks & cypress trees.
   */
  fun buildStructuresAndPropsStage(
    world: WalkthroughWorldSpec,
    lod: Gl3dLodTier,
    modelDetailTier: Int = 2,
    propDensity: Float = 0.9f,
  ): List<GpuMesh> {
    val concrete = MeshAccumulator(GlMatTex.CONCRETE, shininess = 10f, specStrength = 0.10f, metallic = 0.02f, roughness = 0.86f)
    val roof = MeshAccumulator(GlMatTex.METAL_ROOF, shininess = 46f, specStrength = 0.52f, metallic = 0.62f, roughness = 0.42f)
    val wall = MeshAccumulator(GlMatTex.BUILDING_WALL, shininess = 16f, specStrength = 0.22f, metallic = 0.06f, roughness = 0.78f)
    val glass = MeshAccumulator(GlMatTex.GLASS_OFFICE, shininess = 96f, specStrength = 0.85f, emissive = 0.14f, metallic = 0.22f, roughness = 0.16f)
    val solar = MeshAccumulator(GlMatTex.SOLAR_PV, shininess = 104f, specStrength = 0.88f, metallic = 0.35f, roughness = 0.14f)
    val stack = MeshAccumulator(GlMatTex.STACK_STRIPED, shininess = 26f, specStrength = 0.28f, metallic = 0.32f, roughness = 0.55f)
    val tank = MeshAccumulator(GlMatTex.TANK_WHITE, shininess = 52f, specStrength = 0.48f, metallic = 0.42f, roughness = 0.36f)
    val water = MeshAccumulator(GlMatTex.WATER_POND, shininess = 112f, specStrength = 0.90f, metallic = 0.08f, roughness = 0.14f)
    val canopy = MeshAccumulator(GlMatTex.CANOPY_BLUE, shininess = 54f, specStrength = 0.50f, metallic = 0.45f, roughness = 0.34f)
    val foliage = MeshAccumulator(GlMatTex.FOLIAGE, shininess = 6f, specStrength = 0.06f, metallic = 0.0f, roughness = 0.90f)
    val steel = MeshAccumulator(GlMatTex.STEEL_DARK, shininess = 78f, specStrength = 0.68f, metallic = 0.78f, roughness = 0.32f)
    val solid = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 32f, specStrength = 0.35f, emissive = 0.32f, metallic = 0.05f, roughness = 0.42f)

    // 4. LOD & propDensity-aware 3D Cypress pine trees lining the entrance boulevard & gardens
    val treeSegs = lod.cylinderSegments.coerceIn(6, 12)
    val spacingScale = (1f / propDensity.coerceIn(0.35f, 1.0f))
    for (tr in world.treeRows) {
      for (i in 0 until tr.points.lastIndex) {
        val (x1, z1) = tr.points[i]
        val (x2, z2) = tr.points[i + 1]
        val dist = hypot(x2 - x1, z2 - z1)
        val count = (dist / (tr.spacing * spacingScale)).toInt().coerceAtLeast(1)
        for (k in 0..count) {
          val t = k.toFloat() / count
          val tx = x1 + (x2 - x1) * t
          val tz = z1 + (z2 - z1) * t
          val baseY = Gl3dTerrainGeoProvider.sampleTerrainLocalY(tx, tz, world.worldHalfWidth, world.worldHalfDepth)
          steel.addCylinder(tx, baseY, tz, tr.radius * 0.18f, tr.radius * 0.12f, 10f, 6, Color(0xFF6B4F35))
          foliage.addCylinder(tx, baseY + 6f, tz, tr.radius * 0.85f, tr.radius * 0.32f, 16f, treeSegs, Color(0xFFDDEFD8), coneTopH = 6f)
          if (lod.treeCrownTiers >= 2) {
            foliage.addCylinder(tx, baseY + 16f, tz, tr.radius * 0.65f, tr.radius * 0.18f, 15f, treeSegs, Color(0xFFEAF7E4), coneTopH = 7f)
          }
          if (lod.treeCrownTiers >= 3) {
            foliage.addCylinder(tx, baseY + 25f, tz, tr.radius * 0.42f, 0.4f, 11f, (treeSegs - 1).coerceAtLeast(6), Color(0xFFF3FCEE), coneTopH = 5f)
          }
        }
      }
    }

    // 5. All Industrial 3D Structures built with preset-driven architectural detail
    for ((idx, s) in world.structures.withIndex()) {
      val isSmallProp = s.kind == WalkthroughStructureKind.LAMP || s.kind == WalkthroughStructureKind.WEATHER_MAST
      if (isSmallProp && (!lod.includeSmallProps || (propDensity < 0.7f && idx % 2 == 1))) {
        continue
      }
      buildStructure3d(s, wall, roof, glass, solar, stack, tank, water, canopy, concrete, steel, solid, modelDetailTier)
    }

    return listOfNotNull(
      concrete.uploadToGpu(),
      roof.uploadToGpu(),
      wall.uploadToGpu(),
      glass.uploadToGpu(),
      solar.uploadToGpu(),
      stack.uploadToGpu(),
      tank.uploadToGpu(),
      water.uploadToGpu(),
      canopy.uploadToGpu(),
      foliage.uploadToGpu(),
      steel.uploadToGpu(),
      solid.uploadToGpu(),
    )
  }

  /**
   * Builds a flat geo-referenced quad directly over the real industrial pad with exact Web Mercator
   * UV cropping so satellite tiles match site boundaries without stretching.
   */
  fun buildGeoSatellitePadOverlay(
    world: WalkthroughWorldSpec,
    uvRect: Gl3dTerrainGeoProvider.UvRect = Gl3dTerrainGeoProvider.UvRect(0f, 0f, 1f, 1f),
  ): GpuMesh? {
    val sat = MeshAccumulator(GlMatTex.DESERT, shininess = 8f, specStrength = 0.06f, metallic = 0.0f, roughness = 0.90f)
    val hw = world.worldHalfWidth
    val hd = world.worldHalfDepth
    sat.addQuad(
      -hw, 0.14f, hd, uvRect.u0, uvRect.v1,
      hw, 0.14f, hd, uvRect.u1, uvRect.v1,
      hw, 0.14f, -hd, uvRect.u1, uvRect.v0,
      -hw, 0.14f, -hd, uvRect.u0, uvRect.v0,
      0f, 1f, 0f,
      Color.White,
      a = 0.96f,
    )
    return sat.uploadToGpu()
  }

  private fun buildDesertMountainsTerrain(acc: MeshAccumulator, hw: Float, hd: Float, grid: Int = 46) {
    val span = (hw.coerceAtLeast(hd) + 1250f)
    val step = (span * 2f) / grid
    fun hAt(x: Float, z: Float): Float =
      Gl3dTerrainGeoProvider.sampleTerrainLocalY(x, z, hw, hd)

    for (gz in 0 until grid) {
      for (gx in 0 until grid) {
        val x0 = -span + gx * step
        val z0 = -span + gz * step
        val x1 = x0 + step
        val z1 = z0 + step
        val y00 = hAt(x0, z0)
        val y10 = hAt(x1, z0)
        val y11 = hAt(x1, z1)
        val y01 = hAt(x0, z1)

        // Compute outward terrain normal for gorgeous desert mountain shading!
        val dx = ((y10 - y00) + (y11 - y01)) * 0.5f
        val dz = ((y01 - y00) + (y11 - y10)) * 0.5f
        val len = kotlin.math.sqrt(dx * dx + step * step + dz * dz).coerceAtLeast(0.001f)
        val nx = -dx / len
        val ny = step / len
        val nz = -dz / len

        val avgY = (y00 + y10 + y11 + y01) * 0.25f
        val col =
          when {
            avgY > 110f -> Color(0xFFD5B084) // Sunlit mountain limestone peaks
            avgY > 40f -> Color(0xFFE5C496) // Rocky foothills
            else -> Color(0xFFF6E3C6) // Warm sandy Yazd flat
          }

        val uScale = 0.0065f
        acc.addQuad(
          x0, y01, z1, x0 * uScale, z1 * uScale,
          x1, y11, z1, x1 * uScale, z1 * uScale,
          x1, y10, z0, x1 * uScale, z0 * uScale,
          x0, y00, z0, x0 * uScale, z0 * uScale,
          nx, ny, nz,
          col,
        )
      }
    }
  }

  private fun buildStructure3d(
    s: WalkthroughStructure,
    wall: MeshAccumulator,
    roof: MeshAccumulator,
    glass: MeshAccumulator,
    solar: MeshAccumulator,
    stack: MeshAccumulator,
    tank: MeshAccumulator,
    water: MeshAccumulator,
    canopy: MeshAccumulator,
    concrete: MeshAccumulator,
    steel: MeshAccumulator,
    solid: MeshAccumulator,
    modelDetailTier: Int = 2,
  ) {
    val yaw = Math.toRadians(s.angleDeg.toDouble()).toFloat()
    val cy = cos(yaw)
    val sy = sin(yaw)
    val w = s.width
    val d = s.depth
    val h = s.height.coerceAtLeast(4f)

    when (s.kind) {
      WalkthroughStructureKind.TURBINE_HALL,
      WalkthroughStructureKind.BUILDING,
      WalkthroughStructureKind.BLUE_SHED,
      WalkthroughStructureKind.GATE_HOUSE,
      -> {
        val isBlue = s.kind == WalkthroughStructureKind.BLUE_SHED
        val wallCol = if (isBlue) Color(0xFF3E8BE0) else s.wallColor
        // Concrete foundation plinth
        concrete.addTransformedBox(s.x, 1.1f, s.zSafe(), w + 4f, 2.2f, d + 4f, yaw, Color(0xFFCBD5E1))
        // Main textured hall
        wall.addTransformedBox(s.x, 2f + h * 0.5f, s.zSafe(), w, h, d, yaw, wallCol, uvScale = 0.032f)
        // Pitched industrial corrugated roof with overhangs & parapet fascia
        roof.addTransformedBox(s.x, 2f + h + 1.4f, s.zSafe(), w + 3.8f, 2.8f, d + 3.8f, yaw, if (isBlue) Color(0xFF2563EB) else s.roofColor, uvScale = 0.04f)
        if (modelDetailTier >= 1) {
          steel.addTransformedBox(s.x, 2f + h + 2.95f, s.zSafe(), w + 4.0f, 0.7f, d + 4.0f, yaw, Color(0xFF475569))
        }
        // Vertical steel corner pilasters for architectural depth
        if (modelDetailTier >= 2 && w >= 24f && d >= 18f) {
          val corners = listOf(-w * 0.5f to -d * 0.5f, w * 0.5f to -d * 0.5f, w * 0.5f to d * 0.5f, -w * 0.5f to d * 0.5f)
          for ((lx, lz) in corners) {
            val px = s.x + lx * cy - lz * sy
            val pz = s.zSafe() + lx * sy + lz * cy
            steel.addTransformedBox(px, 2f + h * 0.5f, pz, 1.8f, h + 0.6f, 1.8f, yaw, Color(0xFF64748B))
          }
        }
        // Office glass curtain band on front wall for main halls
        if (s.kind == WalkthroughStructureKind.TURBINE_HALL || s.kind == WalkthroughStructureKind.BUILDING) {
          glass.addTransformedBox(s.x, 2f + h * 0.62f, s.zSafe(), w + 0.8f, h * 0.24f, d * 0.84f, yaw, Color(0xFFCCE7FF), uvScale = 0.06f)
        }
        // Rooftop HVAC chiller units & safety fascia
        steel.addTransformedBox(s.x - w * 0.22f, 2f + h + 4.4f, s.zSafe(), (w * 0.2f).coerceAtLeast(6f), 3.4f, (d * 0.24f).coerceAtLeast(6f), yaw, Color(0xFFCBD5E1))
        if (s.kind == WalkthroughStructureKind.TURBINE_HALL) {
          steel.addTransformedBox(s.x + w * 0.22f, 2f + h + 4.4f, s.zSafe(), (w * 0.2f).coerceAtLeast(6f), 3.4f, (d * 0.24f).coerceAtLeast(6f), yaw, Color(0xFF94A3B8))
        }
      }

      WalkthroughStructureKind.HRSG_BLOCK,
      WalkthroughStructureKind.FURNACE_TOWER,
      -> {
        // Multi-tier industrial steel boiler casing
        concrete.addTransformedBox(s.x, 1.2f, s.zSafe(), w + 6f, 2.4f, d + 6f, yaw, Color(0xFFCBD5E1))
        steel.addTransformedBox(s.x, 2f + h * 0.5f, s.zSafe(), w, h, d, yaw, Color(0xFF9CA8B6), uvScale = 0.045f)
        // Horizontal steel structural catwalks around boiler
        for (tier in listOf(0.32f, 0.62f, 0.90f)) {
          steel.addTransformedBox(s.x, 2f + h * tier, s.zSafe(), w + 4f, 1.3f, d + 4f, yaw, Color(0xFF475569))
        }
        // TWIN / TALL Red-and-White Aviation-Striped Exhaust Stacks!
        val stackR = (w.coerceAtMost(d) * 0.16f).coerceIn(3.5f, 7.5f)
        val stackH = (h * 1.55f).coerceIn(48f, 92f)
        stack.addCylinder(s.x, 2f + h * 0.4f, s.zSafe() - d * 0.12f, stackR * 1.15f, stackR * 0.88f, stackH, 20, Color.White, capTop = false)
        // Dark steel rim on top of chimney + blinking aviation light ring
        steel.addCylinder(s.x, 2f + h * 0.4f + stackH, s.zSafe() - d * 0.12f, stackR * 0.96f, stackR * 0.96f, 2.2f, 18, Color(0xFF1E293B), capTop = true)
        solid.addCylinder(s.x, 2f + h * 0.4f + stackH + 2.2f, s.zSafe() - d * 0.12f, stackR * 0.3f, stackR * 0.25f, 1.8f, 10, Color(0xFFEF4444))
      }

      WalkthroughStructureKind.ACC_BANK -> {
        concrete.addTransformedBox(s.x, 1f, s.zSafe(), w, 2f, d, yaw, Color(0xFFCBD5E1))
        // Steel support legs underneath A-frame condenser
        val legCols = 3
        for (i in 0..legCols) {
          val ox = -w * 0.42f + (w * 0.84f * i / legCols)
          steel.addTransformedBox(s.x + ox, h * 0.28f, s.zSafe() - d * 0.35f, 2.2f, h * 0.56f, 2.2f, yaw, Color(0xFF64748B))
          steel.addTransformedBox(s.x + ox, h * 0.28f, s.zSafe() + d * 0.35f, 2.2f, h * 0.56f, 2.2f, yaw, Color(0xFF64748B))
        }
        // Finned A-frame condenser deck
        roof.addTransformedBox(s.x, h * 0.72f, s.zSafe(), w, h * 0.45f, d, yaw, Color(0xFFDDE5EE), uvScale = 0.05f)
      }

      WalkthroughStructureKind.CYLINDRICAL_TANK -> {
        val r = (w * 0.5f).coerceAtLeast(6f)
        // Concrete circular bund pad
        concrete.addCylinder(s.x, 0f, s.zSafe(), r + 3.2f, r + 3.2f, 1.5f, 24, Color(0xFFD0D8E0))
        // Smooth welded white storage tank shell + shallow conical roof!
        tank.addCylinder(s.x, 1.4f, s.zSafe(), r, r, h, 24, s.wallColor.takeIf { it.red > 0.7f } ?: Color.White, coneTopH = r * 0.16f, uvRepX = 2f)
        // Top safety handrail rim
        steel.addCylinder(s.x, 1.4f + h, s.zSafe(), r * 0.98f, r * 0.98f, 1.8f, 24, Color(0xFF475569), capTop = false)
      }

      WalkthroughStructureKind.THICKENER -> {
        val r = (w * 0.5f).coerceAtLeast(10f)
        // Concrete outer basin ring
        concrete.addCylinder(s.x, 0f, s.zSafe(), r + 2f, r + 2f, h * 0.65f, 26, Color(0xFFCBD5E1), capTop = false)
        // Turquoise shimmering water surface inside basin
        water.addCylinder(s.x, 0f, s.zSafe(), r - 0.6f, r - 0.6f, h * 0.62f, 26, Color.White, capTop = true)
        // Rotating steel raking bridge spanning across thickener
        steel.addTransformedBox(s.x, h * 0.68f, s.zSafe(), r * 2.05f, 2.2f, 3.2f, yaw, Color(0xFFE2E8F0))
        concrete.addCylinder(s.x, 0f, s.zSafe(), 3.2f, 3.2f, h * 0.78f, 12, Color(0xFFE2E8F0))
      }

      WalkthroughStructureKind.DOME -> {
        val r = (w * 0.5f).coerceAtLeast(12f)
        concrete.addCylinder(s.x, 0f, s.zSafe(), r + 2f, r + 2f, 6f, 24, Color(0xFFCBD5E1))
        tank.addHemisphereDome(s.x, 5.5f, s.zSafe(), r, h, Color(0xFFEAF0F6), rings = 8, segs = 22)
      }

      WalkthroughStructureKind.SOLAR_BLOCK -> {
        val postOffset = w * 0.34f
        val p1x = s.x - postOffset * cy
        val p1z = s.zSafe() - postOffset * sy
        val p2x = s.x + postOffset * cy
        val p2z = s.zSafe() + postOffset * sy
        // Concrete footings & galvanized steel mounting pedestals
        if (modelDetailTier >= 1) {
          concrete.addTransformedBox(p1x, 0.55f, p1z, 2.8f, 1.1f, 2.8f, yaw, Color(0xFFCBD5E1))
          concrete.addTransformedBox(p2x, 0.55f, p2z, 2.8f, 1.1f, 2.8f, yaw, Color(0xFFCBD5E1))
        }
        steel.addTransformedBox(p1x, 3.6f, p1z, 1.45f, 6.4f, 1.45f, yaw, Color(0xFF94A3B8))
        steel.addTransformedBox(p2x, 3.6f, p2z, 1.45f, 6.4f, 1.45f, yaw, Color(0xFF94A3B8))
        // Twin horizontal torque rails under panels
        steel.addTransformedBox(s.x, 6.3f, s.zSafe(), w * 0.94f, 0.65f, 1.2f, yaw, Color(0xFF64748B))
        if (modelDetailTier >= 2 && w >= 28f) {
          // Segmented twin framed PV module rows catching desert sunlight with crisp aluminum gap
          val rowGap = d * 0.08f
          val halfD = (d - rowGap) * 0.5f
          val offZ = (halfD + rowGap) * 0.5f
          val r1x = s.x + offZ * sy
          val r1z = s.zSafe() - offZ * cy
          val r2x = s.x - offZ * sy
          val r2z = s.zSafe() + offZ * cy
          solar.addTransformedBox(r1x, 7.65f, r1z, w, 0.55f, halfD, yaw, Color.White, uvScale = 0.095f, pitchXRad = 0.34f)
          solar.addTransformedBox(r2x, 6.1f, r2z, w, 0.55f, halfD, yaw, Color.White, uvScale = 0.095f, pitchXRad = 0.34f)
          // String combiner / inverter box on end pedestal
          steel.addTransformedBox(p2x, 2.9f, p2z, 2.2f, 2.4f, 1.6f, yaw, Color(0xFFE2E8F0))
        } else {
          solar.addTransformedBox(s.x, 6.85f, s.zSafe(), w, 0.72f, d, yaw, Color.White, uvScale = 0.09f, pitchXRad = 0.34f)
        }
      }

      WalkthroughStructureKind.PARKING_CANOPY -> {
        val pillars = 3
        for (i in 0 until pillars) {
          val ox = -w * 0.42f + (w * 0.84f * i / (pillars - 1))
          steel.addTransformedBox(s.x + ox, h * 0.42f, s.zSafe(), 1.6f, h * 0.84f, 1.6f, yaw, Color(0xFFE2E8F0))
        }
        canopy.addTransformedBox(s.x, h * 0.86f, s.zSafe(), w + 2f, 1.2f, d + 2f, yaw, Color.White, uvScale = 0.08f, pitchXRad = 0.12f)
      }

      WalkthroughStructureKind.CONVEYOR -> {
        val pierCount = 4
        for (i in 0 until pierCount) {
          val ox = -w * 0.44f + (w * 0.88f * i / (pierCount - 1))
          concrete.addTransformedBox(s.x + ox, h * 0.4f, s.zSafe(), 2.8f, h * 0.8f, 2.8f, yaw, Color(0xFFCBD5E1))
        }
        // Enclosed corrugated conveyor gallery truss
        roof.addTransformedBox(s.x, h * 0.86f, s.zSafe(), w, 5.2f, d.coerceAtLeast(6f), yaw, Color(0xFFCBD5E1), uvScale = 0.05f)
      }

      WalkthroughStructureKind.WATER_POND -> {
        concrete.addTransformedBox(s.x, 0.5f, s.zSafe(), w + 5f, 1.0f, d + 5f, yaw, Color(0xFFD6DEE6))
        water.addTransformedBox(s.x, 0.65f, s.zSafe(), w, 0.85f, d, yaw, Color.White, uvScale = 0.028f)
      }

      WalkthroughStructureKind.SUBSTATION_BAY,
      WalkthroughStructureKind.SUBSTATION_SKID,
      -> {
        concrete.addTransformedBox(s.x, 0.9f, s.zSafe(), w, 1.8f, d, yaw, Color(0xFFD0D8E0))
        if (s.kind == WalkthroughStructureKind.SUBSTATION_BAY) {
          // H-frame steel gantry portal columns & overhead crossbeam
          steel.addTransformedBox(s.x - w * 0.44f, h * 0.5f, s.zSafe(), 1.8f, h, 1.8f, yaw, Color(0xFF94A3B8))
          steel.addTransformedBox(s.x + w * 0.44f, h * 0.5f, s.zSafe(), 1.8f, h, 1.8f, yaw, Color(0xFF94A3B8))
          steel.addTransformedBox(s.x, h, s.zSafe(), w + 1.8f, 1.8f, 1.8f, yaw, Color(0xFFCBD5E1))
        } else {
          // Heavy HV Power Transformer tank + bushings
          wall.addTransformedBox(s.x, 1.6f + h * 0.42f, s.zSafe(), w * 0.72f, h * 0.84f, d * 0.72f, yaw, Color(0xFFCBD5E1))
          solid.addCylinder(s.x - w * 0.2f, 1.6f + h * 0.84f, s.zSafe(), 0.9f, 0.5f, 6.5f, 8, Color(0xFFE2E8F0))
          solid.addCylinder(s.x, 1.6f + h * 0.84f, s.zSafe(), 0.9f, 0.5f, 6.5f, 8, Color(0xFFE2E8F0))
          solid.addCylinder(s.x + w * 0.2f, 1.6f + h * 0.84f, s.zSafe(), 0.9f, 0.5f, 6.5f, 8, Color(0xFFE2E8F0))
        }
      }

      WalkthroughStructureKind.TRANSMISSION_TOWER -> {
        val twrH = h.coerceAtLeast(48f)
        // Tapered steel pylon legs + 3 crossarms
        steel.addCylinder(s.x, 0f, s.zSafe(), 5.5f, 1.6f, twrH, 4, Color(0xFF94A3B8), capTop = false)
        steel.addTransformedBox(s.x, twrH * 0.58f, s.zSafe(), 26f, 1.6f, 1.8f, yaw, Color(0xFFCBD5E1))
        steel.addTransformedBox(s.x, twrH * 0.78f, s.zSafe(), 22f, 1.5f, 1.6f, yaw, Color(0xFFCBD5E1))
        steel.addTransformedBox(s.x, twrH * 0.94f, s.zSafe(), 16f, 1.4f, 1.4f, yaw, Color(0xFFCBD5E1))
      }

      WalkthroughStructureKind.LAMP,
      WalkthroughStructureKind.WEATHER_MAST,
      -> {
        val poleH = h.coerceAtLeast(18f)
        steel.addCylinder(s.x, 0f, s.zSafe(), 0.65f, 0.4f, poleH, 8, Color(0xFFCBD5E1))
        solid.addTransformedBox(s.x, poleH + 0.5f, s.zSafe(), 3.2f, 1.1f, 1.8f, yaw, Color(0xFFFEF08A))
      }
    }
  }

  private fun WalkthroughStructure.zSafe(): Float = this.y
}
