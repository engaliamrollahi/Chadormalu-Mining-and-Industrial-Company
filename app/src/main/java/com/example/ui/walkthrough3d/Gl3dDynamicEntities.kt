package com.example.ui.walkthrough3d

import androidx.compose.ui.graphics.Color
import com.example.model.WalkthroughWorldSpec
import kotlin.math.abs
import kotlin.math.cos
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
      val box = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 46f, specStrength = 0.50f, metallic = 0.22f, roughness = 0.42f)
      box.addTransformedBox(0f, 0f, 0f, 1f, 1f, 1f, 0f, Color.White, uvScale = 1f)

      val cyl = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 42f, specStrength = 0.45f, metallic = 0.25f, roughness = 0.45f)
      cyl.addCylinder(0f, -0.5f, 0f, 0.5f, 0.5f, 1f, 14, Color.White, capTop = true)

      val shadow = MeshAccumulator(GlMatTex.SHADOW_SOFT, shininess = 1f, specStrength = 0f, metallic = 0f, roughness = 1f)
      shadow.addQuad(
        -0.5f, 0.16f, 0.5f, 0f, 1f,
        0.5f, 0.16f, 0.5f, 1f, 1f,
        0.5f, 0.16f, -0.5f, 1f, 0f,
        -0.5f, 0.16f, -0.5f, 0f, 0f,
        0f, 1f, 0f,
        Color.White,
        a = 0.72f,
      )

      val diamond = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 110f, specStrength = 0.92f, emissive = 0.75f, metallic = 0.55f, roughness = 0.18f)
      val r = 0.55f
      val h = 1.0f
      val pts = listOf(r to 0f, 0f to r, -r to 0f, 0f to -r)
      for (i in 0 until 4) {
        val (x0, z0) = pts[i]
        val (x1, z1) = pts[(i + 1) % 4]
        diamond.addTri(0f, h, 0f, 0.5f, 0f, x1, 0f, z1, 1f, 1f, x0, 0f, z0, 0f, 1f, (x0 + x1) * 0.7f, 0.5f, (z0 + z1) * 0.7f, Color.White)
        diamond.addTri(0f, -h, 0f, 0.5f, 1f, x0, 0f, z0, 0f, 0f, x1, 0f, z1, 1f, 0f, (x0 + x1) * 0.7f, -0.5f, (z0 + z1) * 0.7f, Color.White)
      }

      val sky = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 0f, specStrength = 0f, emissive = 1.0f, metallic = 0f, roughness = 1f)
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

/**
 * Hierarchical forward-kinematic skeletal rig pose for the HSE Engineer.
 */
data class EngineerSkeletalPose(
  val pelvisBob: Float,
  val spineLeanDeg: Float,
  val torsoTwistDeg: Float,
  val headScanDeg: Float,
  val leftHipPitch: Float,
  val leftKneeBend: Float,
  val rightHipPitch: Float,
  val rightKneeBend: Float,
  val leftShoulderPitch: Float,
  val leftElbowBend: Float,
  val rightShoulderPitch: Float,
  val rightElbowBend: Float,
)

internal object EngineerSkeletonRig {
  fun samplePose(walkCycle: Float, isMoving: Boolean, isSprinting: Boolean): EngineerSkeletalPose {
    if (!isMoving) {
      val breath = sin(walkCycle * 1.9f)
      return EngineerSkeletalPose(
        pelvisBob = breath * 0.22f,
        spineLeanDeg = breath * 1.4f,
        torsoTwistDeg = sin(walkCycle * 0.9f) * 3f,
        headScanDeg = sin(walkCycle * 0.75f) * 14f,
        leftHipPitch = 0f,
        leftKneeBend = 2f,
        rightHipPitch = 0f,
        rightKneeBend = 2f,
        leftShoulderPitch = breath * 3f,
        leftElbowBend = 12f,
        rightShoulderPitch = -breath * 3f,
        rightElbowBend = 12f,
      )
    }
    val freq = if (isSprinting) 11.5f else 8.8f
    val phase = walkCycle * freq
    val s = sin(phase)
    val c = cos(phase)
    val amp = if (isSprinting) 38f else 24f
    val kneeBase = if (isSprinting) 18f else 8f
    return EngineerSkeletalPose(
      pelvisBob = abs(s) * (if (isSprinting) 1.55f else 0.85f),
      spineLeanDeg = if (isSprinting) 14f else 4.5f,
      torsoTwistDeg = -s * (if (isSprinting) 9f else 5f),
      headScanDeg = s * 2.5f,
      leftHipPitch = s * amp,
      leftKneeBend = kneeBase + (-c).coerceAtLeast(0f) * (if (isSprinting) 44f else 24f),
      rightHipPitch = -s * amp,
      rightKneeBend = kneeBase + c.coerceAtLeast(0f) * (if (isSprinting) 44f else 24f),
      leftShoulderPitch = -s * (amp * 0.92f),
      leftElbowBend = if (isSprinting) 72f else 24f + (-s).coerceAtLeast(0f) * 16f,
      rightShoulderPitch = s * (amp * 0.92f),
      rightElbowBend = if (isSprinting) 72f else 24f + s.coerceAtLeast(0f) * 16f,
    )
  }
}

internal object Gl3dDynamicDrawer {

  fun drawEngineer(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    px: Float,
    pz: Float,
    groundY: Float,
    headingRad: Float,
    walkCycle: Float,
    isMoving: Boolean,
    isSprinting: Boolean,
    sunDirX: Float,
    sunDirZ: Float,
    sunElev: Float,
  ) {
    val yawDeg = -Math.toDegrees(headingRad.toDouble()).toFloat() + 90f
    val pose = EngineerSkeletonRig.samplePose(walkCycle, isMoving, isSprinting)
    val yBase = groundY + pose.pelvisBob

    // Sun-projected directional shadow (stretches dynamically at sunset!)
    val shLen = (14f + (1f - sunElev.coerceIn(0.15f, 1f)) * 18f).coerceAtMost(32f)
    val shOx = -sunDirX * (shLen * 0.25f)
    val shOz = -sunDirZ * (shLen * 0.25f)
    val shYaw = Math.toDegrees(kotlin.math.atan2(-sunDirX, -sunDirZ).toDouble()).toFloat()
    renderer.drawMeshAt(meshes.shadowQuad, px + shOx, groundY + 0.08f, pz + shOz, shYaw, 11f, 1f, shLen, 1f, 1f, 1f, 0.65f, useTex = true)

    val rad = Math.toRadians(yawDeg.toDouble())
    val cs = cos(rad).toFloat()
    val sn = sin(rad).toFloat()

    fun drawLocal(lx: Float, ly: Float, lz: Float, sx: Float, sy: Float, sz: Float, r: Float, g: Float, b: Float, pitchDeg: Float = 0f, extraYaw: Float = 0f, metallic: Float = 0.06f, roughness: Float = 0.62f) {
      val wx = px + lx * cs + lz * sn
      val wz = pz - lx * sn + lz * cs
      renderer.drawMeshAt(
        meshes.unitBoxSolid, wx, yBase + ly, wz,
        yawDeg + extraYaw, sx, sy, sz,
        r, g, b, 1f,
        pitchDeg = pitchDeg,
        useTex = false,
        metallicOverride = metallic,
        roughnessOverride = roughness,
      )
    }

    // Two-segment articulated legs (Thigh -> Knee -> Shin/Boot)
    fun drawLeg(sideX: Float, hipPitch: Float, kneeBend: Float, darkShade: Float) {
      val hpRad = Math.toRadians(hipPitch.toDouble())
      val kneeY = 6.2f - cos(hpRad).toFloat() * 2.8f
      val kneeZ = sin(hpRad).toFloat() * 2.8f
      drawLocal(sideX, 5.0f, kneeZ * 0.45f, 2.0f, 3.2f, 2.0f, 0.11f * darkShade, 0.22f * darkShade, 0.37f * darkShade, pitchDeg = hipPitch)

      val shinPitch = hipPitch - kneeBend * 0.72f
      val spRad = Math.toRadians(shinPitch.toDouble())
      val footY = (kneeY - cos(spRad).toFloat() * 2.6f).coerceAtLeast(0.75f)
      val footZ = kneeZ + sin(spRad).toFloat() * 2.4f
      drawLocal(sideX, (kneeY + footY) * 0.5f, (kneeZ + footZ) * 0.5f, 1.85f, 3.1f, 1.9f, 0.09f * darkShade, 0.18f * darkShade, 0.32f * darkShade, pitchDeg = shinPitch)
      drawLocal(sideX, footY, footZ + 0.55f, 2.15f, 1.45f, 3.1f, 0.26f, 0.13f, 0.06f, pitchDeg = shinPitch * 0.25f)
    }

    drawLeg(-1.65f, pose.leftHipPitch, pose.leftKneeBend, 1.0f)
    drawLeg(1.65f, pose.rightHipPitch, pose.rightKneeBend, 0.90f)

    // Pelvis + Spine + High-Vis Orange HSE Vest + Silver Reflective Stripes
    val leanRad = Math.toRadians(pose.spineLeanDeg.toDouble())
    val chestZ = sin(leanRad).toFloat() * 2.6f
    drawLocal(0f, 7.0f, 0f, 5.0f, 1.8f, 3.1f, 0.10f, 0.20f, 0.34f, extraYaw = pose.torsoTwistDeg * 0.5f)
    drawLocal(0f, 9.7f, chestZ * 0.55f, 5.6f, 6.0f, 3.4f, 0.04f, 0.42f, 0.72f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg)
    drawLocal(0f, 9.8f, chestZ * 0.55f, 5.95f, 4.9f, 3.7f, 0.98f, 0.45f, 0.08f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg)
    drawLocal(0f, 8.9f, chestZ * 0.55f, 6.1f, 0.7f, 3.85f, 0.92f, 0.95f, 0.99f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, metallic = 0.85f, roughness = 0.22f)
    drawLocal(0f, 10.6f, chestZ * 0.55f, 6.1f, 0.65f, 3.85f, 0.92f, 0.95f, 0.99f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, metallic = 0.85f, roughness = 0.22f)

    // Two-segment articulated arms (Shoulder -> Upper Arm -> Elbow -> Forearm + Glove)
    fun drawArm(sideX: Float, shoulderPitch: Float, elbowBend: Float) {
      val spRad = Math.toRadians((shoulderPitch + pose.spineLeanDeg * 0.4f).toDouble())
      val elbowY = 11.4f - cos(spRad).toFloat() * 2.5f
      val elbowZ = chestZ + sin(spRad).toFloat() * 2.5f
      drawLocal(sideX, (11.4f + elbowY) * 0.5f, (chestZ + elbowZ) * 0.5f, 1.65f, 2.9f, 1.65f, 0.05f, 0.45f, 0.75f, pitchDeg = shoulderPitch)

      val forePitch = shoulderPitch + elbowBend * 0.75f
      val fpRad = Math.toRadians(forePitch.toDouble())
      val handY = elbowY - cos(fpRad).toFloat() * 2.4f
      val handZ = elbowZ + sin(fpRad).toFloat() * 2.4f
      drawLocal(sideX, (elbowY + handY) * 0.5f, (elbowZ + handZ) * 0.5f, 1.5f, 2.8f, 1.5f, 0.04f, 0.40f, 0.68f, pitchDeg = forePitch)
      drawLocal(sideX, handY, handZ, 1.45f, 1.45f, 1.45f, 0.22f, 0.26f, 0.34f, pitchDeg = forePitch)
    }

    drawArm(-3.8f, pose.leftShoulderPitch, pose.leftElbowBend)
    drawArm(3.8f, pose.rightShoulderPitch, pose.rightElbowBend)

    // Neck + Head + Sunglasses + Safety Hard Hat w/ Headlamp
    val headZ = chestZ * 1.15f
    drawLocal(0f, 14.5f, headZ, 3.45f, 3.45f, 3.45f, 0.95f, 0.78f, 0.61f, extraYaw = pose.torsoTwistDeg + pose.headScanDeg)
    drawLocal(0f, 14.8f, headZ + 1.72f, 2.75f, 0.85f, 0.4f, 0.07f, 0.10f, 0.15f, extraYaw = pose.torsoTwistDeg + pose.headScanDeg, metallic = 0.7f, roughness = 0.15f)
    drawLocal(0f, 16.4f, headZ + 0.32f, 4.4f, 0.68f, 5.0f, 0.98f, 0.80f, 0.08f, extraYaw = pose.torsoTwistDeg + pose.headScanDeg, metallic = 0.12f, roughness = 0.28f)
    drawLocal(0f, 17.45f, headZ, 3.85f, 1.95f, 4.0f, 0.99f, 0.84f, 0.10f, extraYaw = pose.torsoTwistDeg + pose.headScanDeg, metallic = 0.12f, roughness = 0.28f)
    drawLocal(0f, 17.2f, headZ + 2.15f, 1.05f, 0.85f, 0.52f, 1.0f, 0.98f, 0.78f, extraYaw = pose.torsoTwistDeg + pose.headScanDeg)
  }

  fun drawPatrolPickup(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    vx: Float,
    vz: Float,
    groundY: Float,
    headingRad: Float,
    accent: Color,
    pulseTime: Float,
    nightMode: Boolean,
    sunDirX: Float,
    sunDirZ: Float,
    sunElev: Float,
    steerDeg: Float = 0f,
  ) {
    val yawDeg = -Math.toDegrees(headingRad.toDouble()).toFloat() + 90f
    // Sun-projected directional shadow under SUV
    val stretch = 1f + (1f - sunElev.coerceIn(0.2f, 1f)) * 0.45f
    renderer.drawMeshAt(
      meshes.shadowQuad,
      vx - sunDirX * 3.8f,
      groundY + 0.08f,
      vz - sunDirZ * 3.8f,
      yawDeg,
      20f * stretch,
      1f,
      35f * stretch,
      1f, 1f, 1f, 0.76f,
      useTex = true,
    )

    fun part(
      lx: Float,
      ly: Float,
      lz: Float,
      sx: Float,
      sy: Float,
      sz: Float,
      r: Float,
      g: Float,
      b: Float,
      isCyl: Boolean = false,
      rotZ: Float = 0f,
      extraYaw: Float = 0f,
      emissiveOverride: Float = 0f,
      metallic: Float = 0.35f,
      roughness: Float = 0.30f,
    ) {
      val rad = Math.toRadians(yawDeg.toDouble())
      val cs = cos(rad).toFloat()
      val sn = sin(rad).toFloat()
      val wx = vx + lx * cs + lz * sn
      val wz = vz - lx * sn + lz * cs
      renderer.drawMeshAt(
        if (isCyl) meshes.unitCylSolid else meshes.unitBoxSolid,
        wx, groundY + ly, wz,
        yawDeg + extraYaw,
        sx, sy, sz,
        r, g, b, 1f,
        rollDeg = rotZ,
        useTex = false,
        emissiveBoost = emissiveOverride,
        metallicOverride = metallic,
        roughnessOverride = roughness,
      )
    }

    // 4 round rubber tires with steering angle on front axle + metallic alloy rims!
    for ((tx, tz) in listOf(-6.8f to 8.4f, 6.8f to 8.4f, -6.8f to -8.4f, 6.8f to -8.4f)) {
      val wheelSteer = if (tz > 0f) steerDeg.coerceIn(-28f, 28f) else 0f
      part(tx, 2.7f, tz, 5.4f, 2.8f, 5.4f, 0.10f, 0.12f, 0.15f, isCyl = true, rotZ = 90f, extraYaw = wheelSteer, metallic = 0.05f, roughness = 0.85f)
      part(if (tx > 0) tx + 0.12f else tx - 0.12f, 2.7f, tz, 2.8f, 2.95f, 2.8f, 0.80f, 0.84f, 0.90f, isCyl = true, rotZ = 90f, extraYaw = wheelSteer, metallic = 0.92f, roughness = 0.22f)
    }

    // Glossy white patrol SUV chassis + orange/cyan Chadormalu safety stripe
    part(0f, 5.4f, 0f, 13.6f, 4.8f, 26.8f, 0.96f, 0.97f, 0.99f, metallic = 0.42f, roughness = 0.24f)
    part(0f, 5.3f, 0f, 13.9f, 1.35f, 27.0f, accent.red, accent.green, accent.blue, metallic = 0.28f, roughness = 0.30f)
    // Dark bed liner + spare rack bar
    part(0f, 7.6f, -7.8f, 11.4f, 1.2f, 9.8f, 0.18f, 0.22f, 0.28f, metallic = 0.18f, roughness = 0.72f)
    // Double-cab greenhouse + reflective blue-tinted glass windows
    part(0f, 9.8f, 1.6f, 12.0f, 4.6f, 11.8f, 0.95f, 0.96f, 0.99f, metallic = 0.40f, roughness = 0.24f)
    part(0f, 9.9f, 1.7f, 12.25f, 2.8f, 10.6f, 0.10f, 0.24f, 0.42f, metallic = 0.85f, roughness = 0.08f)
    part(0f, 10.0f, 7.3f, 11.2f, 2.9f, 1.0f, 0.12f, 0.30f, 0.50f, metallic = 0.85f, roughness = 0.08f)
    // Steel front bull bar
    part(0f, 4.6f, 13.6f, 11.6f, 2.8f, 1.1f, 0.16f, 0.19f, 0.24f, metallic = 0.85f, roughness = 0.34f)
    // Headlights & Taillights
    val hlEm = if (nightMode) 1.0f else 0.35f
    part(-4.8f, 5.6f, 13.5f, 2.6f, 1.4f, 0.6f, 1.0f, 0.95f, 0.68f, emissiveOverride = hlEm)
    part(4.8f, 5.6f, 13.5f, 2.6f, 1.4f, 0.6f, 1.0f, 0.95f, 0.68f, emissiveOverride = hlEm)
    part(-4.8f, 5.6f, -13.5f, 2.6f, 1.2f, 0.6f, 0.95f, 0.18f, 0.18f, emissiveOverride = 0.68f)
    part(4.8f, 5.6f, -13.5f, 2.6f, 1.2f, 0.6f, 0.95f, 0.18f, 0.18f, emissiveOverride = 0.68f)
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
        metallicOverride = 0.5f,
        roughnessOverride = 0.16f,
      )
    }
  }
}
