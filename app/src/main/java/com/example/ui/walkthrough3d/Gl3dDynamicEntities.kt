package com.example.ui.walkthrough3d

import androidx.compose.ui.graphics.Color
import com.example.model.WalkthroughWorldSpec
import kotlin.math.abs
import kotlin.math.sin

internal class Gl3dDynamicMeshes(
  val unitBoxSolid: GpuMesh,
  val unitCylSolid: GpuMesh,
  val shadowQuad: GpuMesh,
  val beaconDiamond: GpuMesh,
  val skyDome: GpuMesh,
) {
  companion object {
    fun create(): Gl3dDynamicMeshes {
      val box = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 42f, specStrength = 0.48f)
      box.addTransformedBox(0f, 0f, 0f, 1f, 1f, 1f, 0f, Color.White, uvScale = 1f)

      val cyl = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 38f, specStrength = 0.4f)
      cyl.addCylinder(0f, -0.5f, 0f, 0.5f, 0.5f, 1f, 14, Color.White, capTop = true)

      val shadow = MeshAccumulator(GlMatTex.SHADOW_SOFT, shininess = 1f, specStrength = 0f)
      shadow.addQuad(
        -0.5f, 0.08f, 0.5f, 0f, 1f,
        0.5f, 0.08f, 0.5f, 1f, 1f,
        0.5f, 0.08f, -0.5f, 1f, 0f,
        -0.5f, 0.08f, -0.5f, 0f, 0f,
        0f, 1f, 0f,
        Color.White,
        a = 0.72f,
      )

      val diamond = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 90f, specStrength = 0.9f, emissive = 0.7f)
      val r = 0.55f
      val h = 1.0f
      val pts = listOf(r to 0f, 0f to r, -r to 0f, 0f to -r)
      for (i in 0 until 4) {
        val (x0, z0) = pts[i]
        val (x1, z1) = pts[(i + 1) % 4]
        diamond.addTri(0f, h, 0f, 0.5f, 0f, x1, 0f, z1, 1f, 1f, x0, 0f, z0, 0f, 1f, (x0 + x1) * 0.7f, 0.5f, (z0 + z1) * 0.7f, Color.White)
        diamond.addTri(0f, -h, 0f, 0.5f, 1f, x0, 0f, z0, 0f, 0f, x1, 0f, z1, 1f, 0f, (x0 + x1) * 0.7f, -0.5f, (z0 + z1) * 0.7f, Color.White)
      }

      val sky = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 0f, specStrength = 0f, emissive = 1.0f)
      sky.addHemisphereDome(0f, -20f, 0f, 2200f, 1200f, Color.White, rings = 8, segs = 24)

      return Gl3dDynamicMeshes(
        unitBoxSolid = box.uploadToGpu()!!,
        unitCylSolid = cyl.uploadToGpu()!!,
        shadowQuad = shadow.uploadToGpu()!!,
        beaconDiamond = diamond.uploadToGpu()!!,
        skyDome = sky.uploadToGpu()!!,
      )
    }
  }
}

internal object Gl3dDynamicDrawer {

  fun drawEngineer(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    px: Float,
    pz: Float,
    headingRad: Float,
    walkCycle: Float,
    isMoving: Boolean,
    isSprinting: Boolean,
  ) {
    val yawDeg = -Math.toDegrees(headingRad.toDouble()).toFloat() + 90f
    val swing = if (isMoving) sin(walkCycle * 10.5f) * (if (isSprinting) 32f else 22f) else 0f
    val bob = if (isMoving) abs(sin(walkCycle * 10.5f)) * (if (isSprinting) 1.4f else 0.8f) else sin(walkCycle * 2.2f) * 0.25f

    // Grounded soft shadow
    renderer.drawMeshAt(meshes.shadowQuad, px, 0.2f, pz, 0f, 14f, 1f, 14f, 1f, 1f, 1f, 0.65f, useTex = true)

    fun part(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float, pitchDeg: Float = 0f) {
      val rad = Math.toRadians(yawDeg.toDouble())
      val cs = kotlin.math.cos(rad).toFloat()
      val sn = kotlin.math.sin(rad).toFloat()
      val wx = px + lx * cs + lz * sn
      val wz = pz - lx * sn + lz * cs
      renderer.drawMeshAt(meshes.unitBoxSolid, wx, ly + bob, wz, yawDeg, sx, sy, sz, r, g, b, 1f, pitchDeg = pitchDeg, useTex = false)
    }

    // Articulated Navy Work Trousers + Boots
    part(-1.6f, 3.6f, 0f, 2.2f, 6.2f, 2.2f, 0.11f, 0.22f, 0.37f, pitchDeg = swing)
    part(1.6f, 3.6f, 0f, 2.2f, 6.2f, 2.2f, 0.09f, 0.18f, 0.32f, pitchDeg = -swing)
    part(-1.6f, 0.9f, 0.5f, 2.3f, 1.8f, 3.2f, 0.27f, 0.13f, 0.06f, pitchDeg = swing * 0.4f)
    part(1.6f, 0.9f, 0.5f, 2.3f, 1.8f, 3.2f, 0.27f, 0.13f, 0.06f, pitchDeg = -swing * 0.4f)

    // Torso: Blue work shirt + bright high-vis orange HSE vest + silver reflective band
    part(0f, 9.6f, 0f, 5.6f, 6.6f, 3.4f, 0.04f, 0.42f, 0.72f)
    part(0f, 9.7f, 0f, 5.9f, 5.4f, 3.65f, 0.98f, 0.45f, 0.08f)
    part(0f, 8.8f, 0f, 6.05f, 0.75f, 3.8f, 0.90f, 0.94f, 0.98f)
    part(0f, 10.6f, 0f, 6.05f, 0.7f, 3.8f, 0.90f, 0.94f, 0.98f)

    // Swinging arms + dark work gloves
    part(-3.8f, 9.4f, 0f, 1.75f, 5.8f, 1.75f, 0.06f, 0.45f, 0.75f, pitchDeg = -swing * 0.85f)
    part(3.8f, 9.4f, 0f, 1.75f, 5.8f, 1.75f, 0.06f, 0.45f, 0.75f, pitchDeg = swing * 0.85f)
    part(-3.8f, 6.4f, 0f, 1.55f, 1.6f, 1.55f, 0.22f, 0.26f, 0.34f, pitchDeg = -swing * 0.85f)
    part(3.8f, 6.4f, 0f, 1.55f, 1.6f, 1.55f, 0.22f, 0.26f, 0.34f, pitchDeg = swing * 0.85f)

    // Head + dark safety sunglasses
    part(0f, 14.5f, 0f, 3.5f, 3.5f, 3.5f, 0.95f, 0.78f, 0.61f)
    part(0f, 14.8f, 1.78f, 2.8f, 0.9f, 0.4f, 0.08f, 0.11f, 0.16f)

    // Yellow rounded hard hat + front brim + glowing headlamp
    part(0f, 16.4f, 0.35f, 4.4f, 0.7f, 5.0f, 0.97f, 0.78f, 0.08f)
    part(0f, 17.5f, 0f, 3.85f, 2.0f, 4.0f, 0.99f, 0.84f, 0.10f)
    part(0f, 17.2f, 2.15f, 1.1f, 0.9f, 0.55f, 1.0f, 0.98f, 0.75f)
  }

  fun drawPatrolPickup(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    vx: Float,
    vz: Float,
    headingRad: Float,
    accent: Color,
    pulseTime: Float,
    nightMode: Boolean,
  ) {
    val yawDeg = -Math.toDegrees(headingRad.toDouble()).toFloat() + 90f
    // Soft grounded shadow under SUV
    renderer.drawMeshAt(meshes.shadowQuad, vx, 0.2f, vz, yawDeg, 20f, 1f, 34f, 1f, 1f, 1f, 0.75f, useTex = true)

    fun part(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float, isCyl: Boolean = false, rotZ: Float = 0f, emissiveOverride: Float = 0f) {
      val rad = Math.toRadians(yawDeg.toDouble())
      val cs = kotlin.math.cos(rad).toFloat()
      val sn = kotlin.math.sin(rad).toFloat()
      val wx = vx + lx * cs + lz * sn
      val wz = vz - lx * sn + lz * cs
      renderer.drawMeshAt(
        if (isCyl) meshes.unitCylSolid else meshes.unitBoxSolid,
        wx, ly, wz,
        yawDeg,
        sx, sy, sz,
        r, g, b, 1f,
        rollDeg = rotZ,
        useTex = false,
        emissiveBoost = emissiveOverride,
      )
    }

    // 4 round rubber tires with metallic hubcaps (rollZ=90° turns local Y height into axle width)
    for ((tx, tz) in listOf(-6.8f to 8.4f, 6.8f to 8.4f, -6.8f to -8.4f, 6.8f to -8.4f)) {
      part(tx, 2.7f, tz, 5.4f, 2.8f, 5.4f, 0.10f, 0.12f, 0.15f, isCyl = true, rotZ = 90f)
      part(if (tx > 0) tx + 0.12f else tx - 0.12f, 2.7f, tz, 2.8f, 2.95f, 2.8f, 0.78f, 0.82f, 0.88f, isCyl = true, rotZ = 90f)
    }

    // Sculpted white patrol SUV chassis + orange/cyan Chadormalu safety stripe
    part(0f, 5.4f, 0f, 13.6f, 4.8f, 26.8f, 0.96f, 0.97f, 0.99f)
    part(0f, 5.3f, 0f, 13.9f, 1.35f, 27.0f, accent.red, accent.green, accent.blue)
    // Rear dark pickup cargo bed liner
    part(0f, 7.6f, -7.8f, 11.4f, 1.2f, 9.8f, 0.18f, 0.22f, 0.28f)
    // Double-cab greenhouse + reflective blue-tinted glass windows
    part(0f, 9.8f, 1.6f, 12.0f, 4.6f, 11.8f, 0.94f, 0.96f, 0.98f)
    part(0f, 9.9f, 1.7f, 12.25f, 2.8f, 10.6f, 0.10f, 0.24f, 0.42f)
    part(0f, 10.0f, 7.3f, 11.2f, 2.9f, 1.0f, 0.12f, 0.30f, 0.50f)
    // Black bull bar & front grill
    part(0f, 4.6f, 13.6f, 11.6f, 2.8f, 1.1f, 0.14f, 0.17f, 0.22f)
    // Headlights & Taillights
    val hlEm = if (nightMode) 1.0f else 0.3f
    part(-4.8f, 5.6f, 13.5f, 2.6f, 1.4f, 0.6f, 1.0f, 0.95f, 0.65f, emissiveOverride = hlEm)
    part(4.8f, 5.6f, 13.5f, 2.6f, 1.4f, 0.6f, 1.0f, 0.95f, 0.65f, emissiveOverride = hlEm)
    part(-4.8f, 5.6f, -13.5f, 2.6f, 1.2f, 0.6f, 0.95f, 0.18f, 0.18f, emissiveOverride = 0.65f)
    part(4.8f, 5.6f, -13.5f, 2.6f, 1.2f, 0.6f, 0.95f, 0.18f, 0.18f, emissiveOverride = 0.65f)
    // Flashing Amber/Cyan Roof Patrol Lightbar
    val flash = ((pulseTime * 6f).toInt() % 2 == 0)
    part(-2.2f, 12.6f, 2.6f, 3.2f, 1.2f, 2.0f, if (flash) 1f else 0.18f, if (flash) 0.65f else 0.78f, if (flash) 0.08f else 1f, emissiveOverride = 0.95f)
    part(2.2f, 12.6f, 2.6f, 3.2f, 1.2f, 2.0f, if (!flash) 1f else 0.18f, if (!flash) 0.65f else 0.78f, if (!flash) 0.08f else 1f, emissiveOverride = 0.95f)
  }

  fun drawPoiBeacons(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    world: WalkthroughWorldSpec,
    activePoiId: String?,
    pulseTime: Float,
  ) {
    for (poi in world.pois) {
      val isAct = poi.id == activePoiId
      val bob = sin(pulseTime * 3.4f + poi.x * 0.04f) * 4.5f
      val spin = (pulseTime * 65f + poi.y) % 360f
      val sz = if (isAct) 8.5f else 6.0f
      // Vertical soft beacon beam + spinning diamond crystal
      renderer.drawMeshAt(
        meshes.unitCylSolid,
        poi.x, if (isAct) 30f else 22f, poi.y,
        0f,
        if (isAct) 2.2f else 1.3f, if (isAct) 60f else 44f, if (isAct) 2.2f else 1.3f,
        poi.accentColor.red, poi.accentColor.green, poi.accentColor.blue,
        if (isAct) 0.34f else 0.22f,
        useTex = false,
        emissiveBoost = 0.95f,
      )
      renderer.drawMeshAt(
        meshes.beaconDiamond,
        poi.x, (if (isAct) 62f else 48f) + bob, poi.y,
        spin,
        sz, sz, sz,
        poi.accentColor.red, poi.accentColor.green, poi.accentColor.blue,
        0.96f,
        useTex = false,
        emissiveBoost = 0.85f,
      )
    }
  }
}
