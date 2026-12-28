package com.example.ui.walkthrough3d

import androidx.compose.ui.graphics.Color
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal class Gl3dDynamicMeshes(
  val unitBoxSolid: GpuMesh,
  val unitCylSolid: GpuMesh,
  val unitSphereSolid: GpuMesh,
  val shadowQuad: GpuMesh,
  val beaconDiamond: GpuMesh,
  val skyDome: GpuMesh,
) {
  companion object {
    fun create(): Gl3dDynamicMeshes {
      val box = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 46f, specStrength = 0.50f, metallic = 0.22f, roughness = 0.42f)
      box.addTransformedBox(0f, 0f, 0f, 1f, 1f, 1f, 0f, Color.White, uvScale = 1f)

      val cyl = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 42f, specStrength = 0.45f, metallic = 0.25f, roughness = 0.45f)
      cyl.addCylinder(0f, -0.5f, 0f, 0.5f, 0.5f, 1f, 18, Color.White, capTop = true)

      val sph = MeshAccumulator(GlMatTex.SOLID_WHITE, shininess = 36f, specStrength = 0.35f, metallic = 0.12f, roughness = 0.52f)
      sph.addHemisphereDome(0f, 0f, 0f, 0.5f, 0.5f, Color.White, rings = 6, segs = 16)
      sph.addHemisphereDome(0f, 0f, 0f, 0.5f, -0.5f, Color.White, rings = 6, segs = 16)

      val shadow = MeshAccumulator(GlMatTex.SHADOW_SOFT, shininess = 1f, specStrength = 0f, metallic = 0f, roughness = 1f)
      shadow.addQuad(
        -0.5f, 0.04f, 0.5f, 0f, 1f,
        0.5f, 0.04f, 0.5f, 1f, 1f,
        0.5f, 0.04f, -0.5f, 1f, 0f,
        -0.5f, 0.04f, -0.5f, 0f, 0f,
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
        unitSphereSolid = sph.uploadToGpu()!!,
        shadowQuad = shadow.uploadToGpu()!!,
        beaconDiamond = diamond.uploadToGpu()!!,
        skyDome = sky.uploadToGpu()!!,
      )
    }
  }
}

/**
 * Hierarchical forward-kinematic procedural rig pose for the HSE Engineer.
 * NOTE: Articulated procedural capsule/sphere/cylinder FK hierarchy (NOT a skinned glTF mesh).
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
  fun samplePose(
    walkCycle: Float,
    isMoving: Boolean,
    isSprinting: Boolean,
    isAirborne: Boolean = false,
    verticalVel: Float = 0f,
    landingSquash: Float = 0f,
  ): EngineerSkeletalPose {
    if (isAirborne) {
      val rising = verticalVel >= 0f
      return EngineerSkeletalPose(
        pelvisBob = 0f,
        spineLeanDeg = if (rising) 10f else -4f,
        torsoTwistDeg = 0f,
        headScanDeg = 0f,
        leftHipPitch = if (rising) 30f else 14f,
        leftKneeBend = if (rising) 46f else 22f,
        rightHipPitch = if (rising) -14f else 6f,
        rightKneeBend = if (rising) 28f else 16f,
        leftShoulderPitch = if (rising) -44f else -68f,
        leftElbowBend = 34f,
        rightShoulderPitch = if (rising) 38f else -62f,
        rightElbowBend = 34f,
      )
    }

    val squashDip = landingSquash.coerceIn(0f, 1f) * -1.4f
    val squashKnee = landingSquash.coerceIn(0f, 1f) * 24f

    if (!isMoving) {
      val breath = sin(walkCycle * 1.9f)
      return EngineerSkeletalPose(
        pelvisBob = breath * 0.16f + squashDip,
        spineLeanDeg = breath * 1.2f + landingSquash * 6f,
        torsoTwistDeg = sin(walkCycle * 0.9f) * 2.5f,
        headScanDeg = sin(walkCycle * 0.75f) * 12f,
        leftHipPitch = 0f,
        leftKneeBend = 2f + squashKnee,
        rightHipPitch = 0f,
        rightKneeBend = 2f + squashKnee,
        leftShoulderPitch = breath * 2.5f,
        leftElbowBend = 12f,
        rightShoulderPitch = -breath * 2.5f,
        rightElbowBend = 12f,
      )
    }
    val freq = if (isSprinting) 11.5f else 8.8f
    val phase = walkCycle * freq
    val s = sin(phase)
    val c = cos(phase)
    val amp = if (isSprinting) 36f else 22f
    val kneeBase = if (isSprinting) 16f else 6f
    return EngineerSkeletalPose(
      pelvisBob = abs(s) * (if (isSprinting) 1.05f else 0.55f) + squashDip,
      spineLeanDeg = (if (isSprinting) 13f else 4f) + landingSquash * 6f,
      torsoTwistDeg = -s * (if (isSprinting) 8.5f else 4.5f),
      headScanDeg = s * 2.0f,
      leftHipPitch = s * amp,
      leftKneeBend = kneeBase + (-c).coerceAtLeast(0f) * (if (isSprinting) 40f else 22f) + squashKnee,
      rightHipPitch = -s * amp,
      rightKneeBend = kneeBase + c.coerceAtLeast(0f) * (if (isSprinting) 40f else 22f) + squashKnee,
      leftShoulderPitch = -s * (amp * 0.90f),
      leftElbowBend = if (isSprinting) 68f else 22f + (-s).coerceAtLeast(0f) * 14f,
      rightShoulderPitch = s * (amp * 0.90f),
      rightElbowBend = if (isSprinting) 68f else 22f + s.coerceAtLeast(0f) * 14f,
    )
  }

  /**
   * Computes rolling wheel rotation increment (degrees) strictly from linear speed and wheel radius.
   */
  fun computeWheelSpinDeltaDeg(linearSpeedUnitsPerSec: Float, wheelRadiusUnits: Float, dtSec: Float): Float {
    if (wheelRadiusUnits <= 0.01f || dtSec <= 0f) return 0f
    val radians = (linearSpeedUnitsPerSec * dtSec) / wheelRadiusUnits
    return Math.toDegrees(radians.toDouble()).toFloat()
  }
}

internal object Gl3dDynamicDrawer {

  fun drawEngineer(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    px: Float,
    pz: Float,
    groundY: Float,
    jumpHeight: Float,
    verticalVel: Float,
    landingSquash: Float,
    headingRad: Float,
    walkCycle: Float,
    isMoving: Boolean,
    isSprinting: Boolean,
    shadowsEnabled: Boolean,
    sunDirX: Float,
    sunDirZ: Float,
    sunElev: Float,
  ) {
    val safeHeading = if (headingRad.isFinite()) headingRad else 0f
    val yawDeg = -Math.toDegrees(safeHeading.toDouble()).toFloat() + 90f
    val isAirborne = jumpHeight > 0.35f
    val pose = EngineerSkeletonRig.samplePose(walkCycle, isMoving, isSprinting, isAirborne, verticalVel, landingSquash)
    val yBase = groundY + jumpHeight.coerceAtLeast(0f) + pose.pelvisBob

    if (shadowsEnabled) {
      val airFade = (1f - jumpHeight / 55f).coerceIn(0.28f, 1f)
      val airShrink = (1f - jumpHeight / 95f).coerceIn(0.55f, 1f)
      val shLen = (15f + (1f - sunElev.coerceIn(0.15f, 1f)) * 18f).coerceAtMost(32f) * airShrink
      val shOx = -sunDirX * (shLen * 0.24f)
      val shOz = -sunDirZ * (shLen * 0.24f)
      val shYaw = Math.toDegrees(atan2(-sunDirX, -sunDirZ).toDouble()).toFloat()
      renderer.drawMeshAt(
        meshes.shadowQuad,
        px + shOx,
        groundY + 0.14f,
        pz + shOz,
        shYaw,
        11.5f * airShrink,
        1f,
        shLen,
        1f, 1f, 1f,
        0.64f * airFade,
        useTex = true,
      )
    }

    val rad = Math.toRadians(yawDeg.toDouble())
    val cs = cos(rad).toFloat()
    val sn = sin(rad).toFloat()

    fun drawShape(
      mesh: GpuMesh,
      lx: Float, ly: Float, lz: Float,
      sx: Float, sy: Float, sz: Float,
      r: Float, g: Float, b: Float,
      pitchDeg: Float = 0f,
      extraYaw: Float = 0f,
      rollDeg: Float = 0f,
      metallic: Float = 0.04f,
      roughness: Float = 0.80f,
      emissive: Float = 0f,
    ) {
      val wx = px + lx * cs + lz * sn
      val wz = pz - lx * sn + lz * cs
      renderer.drawMeshAt(
        mesh, wx, yBase + ly, wz,
        yawDeg + extraYaw, sx, sy, sz,
        r, g, b, 1f,
        pitchDeg = pitchDeg,
        rollDeg = rollDeg,
        useTex = false,
        emissiveBoost = emissive,
        metallicOverride = metallic,
        roughnessOverride = roughness,
      )
    }

    // Two-segment articulated cylindrical legs with knee pads & sculpted steel-toe boots
    fun drawLeg(sideX: Float, hipPitch: Float, kneeBend: Float, darkShade: Float) {
      val hpRad = Math.toRadians(hipPitch.toDouble())
      val kneeY = 6.2f - cos(hpRad).toFloat() * 2.8f
      val kneeZ = sin(hpRad).toFloat() * 2.8f
      // Thigh (tapered cylinder) + hip joint sphere
      drawShape(meshes.unitSphereSolid, sideX, 6.7f, 0f, 2.3f, 2.1f, 2.3f, 0.12f * darkShade, 0.22f * darkShade, 0.36f * darkShade, roughness = 0.86f)
      drawShape(meshes.unitCylSolid, sideX, 5.1f, kneeZ * 0.45f, 2.1f, 3.3f, 2.1f, 0.12f * darkShade, 0.22f * darkShade, 0.36f * darkShade, pitchDeg = hipPitch, roughness = 0.86f)
      // Knee joint cap
      drawShape(meshes.unitSphereSolid, sideX, kneeY, kneeZ, 1.85f, 1.65f, 1.95f, 0.08f, 0.12f, 0.18f, roughness = 0.72f)

      val shinPitch = hipPitch - kneeBend * 0.72f
      val spRad = Math.toRadians(shinPitch.toDouble())
      val footY = (kneeY - cos(spRad).toFloat() * 2.6f).coerceAtLeast(0.75f)
      val footZ = kneeZ + sin(spRad).toFloat() * 2.4f
      drawShape(meshes.unitCylSolid, sideX, (kneeY + footY) * 0.5f, (kneeZ + footZ) * 0.5f, 1.75f, 3.1f, 1.75f, 0.09f * darkShade, 0.17f * darkShade, 0.30f * darkShade, pitchDeg = shinPitch, roughness = 0.86f)
      // Sculpted work boot (ankle cuff + rounded toe + rubber sole)
      drawShape(meshes.unitCylSolid, sideX, footY + 0.35f, footZ + 0.1f, 1.95f, 1.1f, 2.1f, 0.28f, 0.14f, 0.06f, pitchDeg = shinPitch * 0.2f, roughness = 0.78f)
      drawShape(meshes.unitSphereSolid, sideX, footY - 0.15f, footZ + 0.85f, 2.1f, 1.25f, 2.8f, 0.32f, 0.16f, 0.07f, pitchDeg = shinPitch * 0.15f, roughness = 0.72f)
      drawShape(meshes.unitBoxSolid, sideX, footY - 0.58f, footZ + 0.55f, 2.15f, 0.35f, 3.05f, 0.10f, 0.10f, 0.12f, roughness = 0.90f)
    }

    drawLeg(-1.6f, pose.leftHipPitch, pose.leftKneeBend, 1.0f)
    drawLeg(1.6f, pose.rightHipPitch, pose.rightKneeBend, 0.92f)

    // Pelvis + Utility Tool Belt + Tapered Torso + High-Vis HSE Vest + Reflective Strips + Radio
    val leanRad = Math.toRadians(pose.spineLeanDeg.toDouble())
    val chestZ = sin(leanRad).toFloat() * 2.5f
    drawShape(meshes.unitCylSolid, 0f, 7.1f, 0f, 5.1f, 1.9f, 3.2f, 0.10f, 0.19f, 0.33f, extraYaw = pose.torsoTwistDeg * 0.5f, roughness = 0.86f)
    // Leather tool belt + buckle + radio pouch
    drawShape(meshes.unitCylSolid, 0f, 7.5f, 0f, 5.3f, 0.55f, 3.4f, 0.22f, 0.14f, 0.08f, extraYaw = pose.torsoTwistDeg * 0.5f, roughness = 0.65f)
    drawShape(meshes.unitBoxSolid, 0f, 7.5f, 1.68f, 1.05f, 0.65f, 0.32f, 0.82f, 0.84f, 0.88f, extraYaw = pose.torsoTwistDeg * 0.5f, metallic = 0.85f, roughness = 0.28f)
    drawShape(meshes.unitBoxSolid, 2.65f, 7.45f, -0.1f, 0.75f, 1.15f, 1.15f, 0.14f, 0.16f, 0.20f, extraYaw = pose.torsoTwistDeg * 0.5f, roughness = 0.70f)

    // Navy work shirt torso + broad shoulders
    drawShape(meshes.unitCylSolid, 0f, 9.8f, chestZ * 0.5f, 5.8f, 5.8f, 3.5f, 0.05f, 0.34f, 0.64f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, roughness = 0.84f)
    drawShape(meshes.unitSphereSolid, -3.25f, 12.1f, chestZ * 0.7f, 2.4f, 2.1f, 2.4f, 0.05f, 0.36f, 0.66f, extraYaw = pose.torsoTwistDeg, roughness = 0.84f)
    drawShape(meshes.unitSphereSolid, 3.25f, 12.1f, chestZ * 0.7f, 2.4f, 2.1f, 2.4f, 0.05f, 0.36f, 0.66f, extraYaw = pose.torsoTwistDeg, roughness = 0.84f)

    // High-vis fluorescent orange safety vest + dual horizontal silver reflective bands + shoulder stripes
    drawShape(meshes.unitCylSolid, 0f, 9.85f, chestZ * 0.52f, 6.08f, 4.9f, 3.76f, 0.98f, 0.42f, 0.06f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, roughness = 0.76f)
    drawShape(meshes.unitCylSolid, 0f, 8.95f, chestZ * 0.52f, 6.22f, 0.55f, 3.88f, 0.92f, 0.96f, 1.0f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, metallic = 0.88f, roughness = 0.22f)
    drawShape(meshes.unitCylSolid, 0f, 10.65f, chestZ * 0.52f, 6.22f, 0.55f, 3.88f, 0.92f, 0.96f, 1.0f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, metallic = 0.88f, roughness = 0.22f)
    // Chest ID badge + walkie-talkie antenna
    drawShape(meshes.unitBoxSolid, 1.35f, 11.1f, chestZ * 0.55f + 1.92f, 1.1f, 0.75f, 0.2f, 0.95f, 0.97f, 1.0f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, roughness = 0.38f)
    drawShape(meshes.unitBoxSolid, -1.65f, 11.3f, chestZ * 0.55f + 1.88f, 0.7f, 1.3f, 0.55f, 0.12f, 0.14f, 0.18f, pitchDeg = pose.spineLeanDeg, extraYaw = pose.torsoTwistDeg, roughness = 0.55f)
    drawShape(meshes.unitCylSolid, -1.85f, 12.6f, chestZ * 0.55f + 1.85f, 0.14f, 1.8f, 0.14f, 0.12f, 0.12f, 0.14f, extraYaw = pose.torsoTwistDeg)

    // Smooth cylindrical articulated arms with elbow spheres & protective work gloves
    fun drawArm(sideX: Float, shoulderPitch: Float, elbowBend: Float) {
      val spRad = Math.toRadians((shoulderPitch + pose.spineLeanDeg * 0.4f).toDouble())
      val elbowY = 11.4f - cos(spRad).toFloat() * 2.5f
      val elbowZ = chestZ + sin(spRad).toFloat() * 2.5f
      drawShape(meshes.unitCylSolid, sideX, (11.5f + elbowY) * 0.5f, (chestZ + elbowZ) * 0.5f, 1.65f, 2.8f, 1.65f, 0.05f, 0.38f, 0.68f, pitchDeg = shoulderPitch, roughness = 0.84f)
      drawShape(meshes.unitSphereSolid, sideX, elbowY, elbowZ, 1.55f, 1.55f, 1.55f, 0.05f, 0.35f, 0.62f, roughness = 0.84f)

      val forePitch = shoulderPitch + elbowBend * 0.75f
      val fpRad = Math.toRadians(forePitch.toDouble())
      val handY = elbowY - cos(fpRad).toFloat() * 2.4f
      val handZ = elbowZ + sin(fpRad).toFloat() * 2.4f
      drawShape(meshes.unitCylSolid, sideX, (elbowY + handY) * 0.5f, (elbowZ + handZ) * 0.5f, 1.42f, 2.7f, 1.42f, 0.04f, 0.33f, 0.60f, pitchDeg = forePitch, roughness = 0.84f)
      drawShape(meshes.unitSphereSolid, sideX, handY, handZ, 1.45f, 1.65f, 1.35f, 0.25f, 0.28f, 0.34f, pitchDeg = forePitch, roughness = 0.76f)
    }

    drawArm(-3.75f, pose.leftShoulderPitch, pose.leftElbowBend)
    drawArm(3.75f, pose.rightShoulderPitch, pose.rightElbowBend)

    // Smooth Neck + Rounded Head Sphere + Safety Sunglasses + Domed Safety Hard Hat w/ Brim & LED Headlamp
    val headZ = chestZ * 1.1f
    val headYaw = pose.torsoTwistDeg + pose.headScanDeg
    drawShape(meshes.unitCylSolid, 0f, 13.0f, headZ, 1.65f, 1.3f, 1.65f, 0.88f, 0.70f, 0.55f, extraYaw = headYaw, roughness = 0.68f)
    drawShape(meshes.unitSphereSolid, 0f, 14.7f, headZ, 3.35f, 3.75f, 3.55f, 0.92f, 0.74f, 0.58f, extraYaw = headYaw, roughness = 0.68f)
    // Ear contours
    drawShape(meshes.unitSphereSolid, -1.68f, 14.65f, headZ, 0.55f, 0.95f, 0.7f, 0.88f, 0.68f, 0.52f, extraYaw = headYaw, roughness = 0.68f)
    drawShape(meshes.unitSphereSolid, 1.68f, 14.65f, headZ, 0.55f, 0.95f, 0.7f, 0.88f, 0.68f, 0.52f, extraYaw = headYaw, roughness = 0.68f)
    // Wraparound tinted industrial safety glasses
    drawShape(meshes.unitBoxSolid, 0f, 14.95f, headZ + 1.62f, 2.75f, 0.72f, 0.55f, 0.06f, 0.09f, 0.14f, extraYaw = headYaw, metallic = 0.78f, roughness = 0.14f)
    // Hard hat wide curved brim + rounded protective dome + top reinforcement ridge + LED headlamp
    drawShape(meshes.unitCylSolid, 0f, 16.0f, headZ + 0.25f, 4.35f, 0.42f, 4.95f, 0.98f, 0.78f, 0.08f, extraYaw = headYaw, metallic = 0.12f, roughness = 0.28f)
    drawShape(meshes.unitSphereSolid, 0f, 16.55f, headZ, 3.85f, 3.0f, 4.05f, 0.99f, 0.83f, 0.10f, extraYaw = headYaw, metallic = 0.14f, roughness = 0.26f)
    drawShape(meshes.unitBoxSolid, 0f, 17.65f, headZ + 0.05f, 0.72f, 0.65f, 3.35f, 0.95f, 0.74f, 0.06f, extraYaw = headYaw, metallic = 0.14f, roughness = 0.26f)
    drawShape(meshes.unitBoxSolid, 0f, 16.95f, headZ + 2.02f, 1.05f, 0.75f, 0.55f, 0.16f, 0.18f, 0.22f, extraYaw = headYaw, roughness = 0.42f)
    drawShape(meshes.unitBoxSolid, 0f, 16.95f, headZ + 2.28f, 0.72f, 0.48f, 0.16f, 1.0f, 0.98f, 0.84f, extraYaw = headYaw, emissive = 0.65f)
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
    shadowsEnabled: Boolean,
    sunDirX: Float,
    sunDirZ: Float,
    sunElev: Float,
    steerDeg: Float = 0f,
    wheelSpinDeg: Float = 0f,
    suspensionBounce: Float = 0f,
  ) {
    val safeHeading = if (headingRad.isFinite()) headingRad else 0f
    val yawDeg = -Math.toDegrees(safeHeading.toDouble()).toFloat() + 90f

    if (shadowsEnabled) {
      val stretch = 1f + (1f - sunElev.coerceIn(0.2f, 1f)) * 0.45f
      renderer.drawMeshAt(
        meshes.shadowQuad,
        vx - sunDirX * 3.8f,
        groundY + 0.14f,
        vz - sunDirZ * 3.8f,
        yawDeg,
        21f * stretch,
        1f,
        36f * stretch,
        1f, 1f, 1f, 0.76f,
        useTex = true,
      )
    }

    val rad = Math.toRadians(yawDeg.toDouble())
    val cs = cos(rad).toFloat()
    val sn = sin(rad).toFloat()

    fun part(
      mesh: GpuMesh,
      lx: Float,
      ly: Float,
      lz: Float,
      sx: Float,
      sy: Float,
      sz: Float,
      r: Float,
      g: Float,
      b: Float,
      pitchDeg: Float = 0f,
      rotZ: Float = 0f,
      extraYaw: Float = 0f,
      emissiveOverride: Float = 0f,
      metallic: Float = 0.35f,
      roughness: Float = 0.30f,
    ) {
      val wx = vx + lx * cs + lz * sn
      val wz = vz - lx * sn + lz * cs
      renderer.drawMeshAt(
        mesh,
        wx, groundY + ly + suspensionBounce, wz,
        yawDeg + extraYaw,
        sx, sy, sz,
        r, g, b, 1f,
        pitchDeg = pitchDeg,
        rollDeg = rotZ,
        useTex = false,
        emissiveBoost = emissiveOverride,
        metallicOverride = metallic,
        roughnessOverride = roughness,
      )
    }

    // 4 rubber all-terrain tires + multi-spoke alloy rims + real steering knuckles + spinning spokes
    for ((tx, tz) in listOf(-6.85f to 8.6f, 6.85f to 8.6f, -6.85f to -8.6f, 6.85f to -8.6f)) {
      val wheelSteer = if (tz > 0f) steerDeg.coerceIn(-28f, 28f) else 0f
      val sideOut = if (tx > 0f) 0.16f else -0.16f
      // Tires stay firmly planted on groundY (no bounce)
      val wx = vx + tx * cs + tz * sn
      val wz = vz - tx * sn + tz * cs
      renderer.drawMeshAt(meshes.unitCylSolid, wx, groundY + 2.75f, wz, yawDeg + wheelSteer, 5.5f, 2.85f, 5.5f, 0.09f, 0.10f, 0.12f, 1f, rollDeg = 90f, useTex = false, metallicOverride = 0.04f, roughnessOverride = 0.88f)
      renderer.drawMeshAt(meshes.unitCylSolid, wx + sideOut * cs, groundY + 2.75f, wz - sideOut * sn, yawDeg + wheelSteer, 3.3f, 2.95f, 3.3f, 0.80f, 0.84f, 0.90f, 1f, rollDeg = 90f, useTex = false, metallicOverride = 0.92f, roughnessOverride = 0.22f)
      // Dual crossed spinning alloy spokes
      renderer.drawMeshAt(meshes.unitBoxSolid, wx + sideOut * 1.48f * cs, groundY + 2.75f, wz - sideOut * 1.48f * sn, yawDeg + wheelSteer, 0.30f, 3.05f, 0.52f, 0.22f, 0.25f, 0.32f, 1f, pitchDeg = wheelSpinDeg, useTex = false, metallicOverride = 0.88f, roughnessOverride = 0.28f)
      renderer.drawMeshAt(meshes.unitBoxSolid, wx + sideOut * 1.48f * cs, groundY + 2.75f, wz - sideOut * 1.48f * sn, yawDeg + wheelSteer, 0.30f, 0.52f, 3.05f, 0.22f, 0.25f, 0.32f, 1f, pitchDeg = wheelSpinDeg, useTex = false, metallicOverride = 0.88f, roughnessOverride = 0.28f)
      // Matte black fender arch flares
      part(meshes.unitBoxSolid, tx * 0.96f, 5.65f, tz, 1.85f, 1.05f, 6.8f, 0.14f, 0.16f, 0.19f, metallic = 0.12f, roughness = 0.72f)
    }

    // Lower armored chassis frame + side running boards
    part(meshes.unitBoxSolid, 0f, 3.85f, 0f, 11.8f, 1.45f, 24.4f, 0.14f, 0.16f, 0.20f, metallic = 0.55f, roughness = 0.62f)
    part(meshes.unitBoxSolid, -7.1f, 3.2f, 1.4f, 1.1f, 0.45f, 10.6f, 0.20f, 0.22f, 0.26f, metallic = 0.70f, roughness = 0.42f)
    part(meshes.unitBoxSolid, 7.1f, 3.2f, 1.4f, 1.1f, 0.45f, 10.6f, 0.20f, 0.22f, 0.26f, metallic = 0.70f, roughness = 0.42f)

    // Sculpted white 4x4 pickup body + sloped aerodynamic hood + Chadormalu high-vis safety stripe
    part(meshes.unitBoxSolid, 0f, 5.8f, -0.3f, 13.6f, 3.8f, 26.2f, 0.96f, 0.97f, 0.99f, metallic = 0.38f, roughness = 0.22f)
    part(meshes.unitBoxSolid, 0f, 7.75f, 8.9f, 12.6f, 1.25f, 8.4f, 0.97f, 0.98f, 1.0f, pitchDeg = 6f, metallic = 0.38f, roughness = 0.22f)
    part(meshes.unitBoxSolid, 0f, 5.65f, 0f, 13.92f, 1.15f, 25.8f, accent.red, accent.green, accent.blue, metallic = 0.25f, roughness = 0.30f)

    // Rear cargo bed liner + steel toolbox + matte black roll bar
    part(meshes.unitBoxSolid, 0f, 7.3f, -8.2f, 11.4f, 1.25f, 9.6f, 0.14f, 0.16f, 0.20f, metallic = 0.12f, roughness = 0.78f)
    part(meshes.unitBoxSolid, 0f, 8.15f, -4.6f, 10.6f, 1.65f, 2.2f, 0.65f, 0.68f, 0.72f, metallic = 0.78f, roughness = 0.34f)
    part(meshes.unitCylSolid, -5.1f, 9.8f, -3.5f, 0.55f, 4.4f, 0.55f, 0.14f, 0.16f, 0.20f, metallic = 0.85f, roughness = 0.32f)
    part(meshes.unitCylSolid, 5.1f, 9.8f, -3.5f, 0.55f, 4.4f, 0.55f, 0.14f, 0.16f, 0.20f, metallic = 0.85f, roughness = 0.32f)
    part(meshes.unitBoxSolid, 0f, 11.9f, -3.5f, 10.6f, 0.55f, 0.65f, 0.14f, 0.16f, 0.20f, metallic = 0.85f, roughness = 0.32f)

    // Cabin greenhouse with angled reflective windshield, side glass, pillars & roof rack
    part(meshes.unitBoxSolid, 0f, 9.8f, 1.6f, 11.9f, 4.3f, 10.8f, 0.96f, 0.97f, 0.99f, metallic = 0.36f, roughness = 0.24f)
    part(meshes.unitBoxSolid, 0f, 9.7f, 1.6f, 12.18f, 2.55f, 9.2f, 0.08f, 0.22f, 0.38f, metallic = 0.88f, roughness = 0.14f)
    // Angled laminated windshield
    part(meshes.unitBoxSolid, 0f, 9.75f, 6.95f, 11.0f, 3.05f, 0.85f, 0.10f, 0.26f, 0.44f, pitchDeg = -22f, metallic = 0.90f, roughness = 0.14f)
    // Side wing mirrors & chrome door handles
    part(meshes.unitBoxSolid, -6.9f, 8.95f, 4.9f, 1.85f, 1.1f, 0.95f, 0.14f, 0.16f, 0.20f, metallic = 0.55f, roughness = 0.40f)
    part(meshes.unitBoxSolid, 6.9f, 8.95f, 4.9f, 1.85f, 1.1f, 0.95f, 0.14f, 0.16f, 0.20f, metallic = 0.55f, roughness = 0.40f)
    part(meshes.unitBoxSolid, -6.98f, 6.95f, 2.1f, 0.28f, 0.32f, 1.35f, 0.85f, 0.88f, 0.92f, metallic = 0.90f, roughness = 0.20f)
    part(meshes.unitBoxSolid, 6.98f, 6.95f, 2.1f, 0.28f, 0.32f, 1.35f, 0.85f, 0.88f, 0.92f, metallic = 0.90f, roughness = 0.20f)

    // Front heavy steel bumper + radiator grille slats + aluminum skid plate + rear bumper
    part(meshes.unitBoxSolid, 0f, 4.15f, 13.4f, 13.8f, 1.65f, 1.35f, 0.14f, 0.16f, 0.20f, metallic = 0.82f, roughness = 0.36f)
    part(meshes.unitBoxSolid, 0f, 3.05f, 12.6f, 7.2f, 0.85f, 2.6f, 0.72f, 0.76f, 0.82f, pitchDeg = -28f, metallic = 0.88f, roughness = 0.30f)
    part(meshes.unitBoxSolid, 0f, 6.0f, 13.15f, 8.2f, 1.95f, 0.55f, 0.10f, 0.12f, 0.15f, metallic = 0.45f, roughness = 0.55f)
    for (gy in listOf(5.45f, 6.0f, 6.55f)) {
      part(meshes.unitBoxSolid, 0f, gy, 13.45f, 7.6f, 0.22f, 0.25f, 0.82f, 0.85f, 0.90f, metallic = 0.92f, roughness = 0.22f)
    }
    part(meshes.unitBoxSolid, 0f, 4.15f, -13.6f, 13.6f, 1.45f, 1.15f, 0.14f, 0.16f, 0.20f, metallic = 0.82f, roughness = 0.36f)

    // Headlights, taillights & blinking amber/cyan patrol lightbar
    val hlEm = if (nightMode) 1.0f else 0.40f
    part(meshes.unitBoxSolid, -4.95f, 6.05f, 13.3f, 2.4f, 1.3f, 0.55f, 1.0f, 0.97f, 0.80f, emissiveOverride = hlEm)
    part(meshes.unitBoxSolid, 4.95f, 6.05f, 13.3f, 2.4f, 1.3f, 0.55f, 1.0f, 0.97f, 0.80f, emissiveOverride = hlEm)
    part(meshes.unitBoxSolid, -5.2f, 5.95f, -13.45f, 2.4f, 1.35f, 0.55f, 0.96f, 0.14f, 0.14f, emissiveOverride = 0.72f)
    part(meshes.unitBoxSolid, 5.2f, 5.95f, -13.45f, 2.4f, 1.35f, 0.55f, 0.96f, 0.14f, 0.14f, emissiveOverride = 0.72f)

    val flash = ((pulseTime * 6f).toInt() % 2 == 0)
    part(meshes.unitBoxSolid, 0f, 12.15f, 2.6f, 7.6f, 0.35f, 2.2f, 0.16f, 0.18f, 0.22f, metallic = 0.75f, roughness = 0.35f)
    part(meshes.unitBoxSolid, -2.0f, 12.65f, 2.6f, 3.1f, 0.95f, 1.85f, if (flash) 1f else 0.16f, if (flash) 0.62f else 0.78f, if (flash) 0.08f else 1f, emissiveOverride = 0.95f)
    part(meshes.unitBoxSolid, 2.0f, 12.65f, 2.6f, 3.1f, 0.95f, 1.85f, if (!flash) 1f else 0.16f, if (!flash) 0.62f else 0.78f, if (!flash) 0.08f else 1f, emissiveOverride = 0.95f)
  }

  /**
   * Low-cost directional sun-projected contact shadows underneath major buildings, towers & tanks.
   */
  fun drawStructureContactShadows(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    world: WalkthroughWorldSpec,
    camX: Float,
    camZ: Float,
    sunDirX: Float,
    sunDirZ: Float,
    sunElev: Float,
    maxDrawDist: Float = 820f,
    shadowOpacity: Float = 0.38f,
  ): Int {
    if (maxDrawDist <= 10f || shadowOpacity <= 0.02f) return 0
    var count = 0
    val offsetMul = ((1f - sunElev.coerceIn(0.22f, 1f)) * 0.45f + 0.12f).coerceAtMost(0.45f)
    for (s in world.structures) {
      if (!Gl3dTerrainGeoProvider.shouldCastContactShadow(s.kind)) continue
      if (hypot(s.x - camX, s.y - camZ) > maxDrawDist) continue
      val ox = -sunDirX * s.height * offsetMul
      val oz = -sunDirZ * s.height * offsetMul
      val isRound = s.kind == WalkthroughStructureKind.CYLINDRICAL_TANK || s.kind == WalkthroughStructureKind.THICKENER || s.kind == WalkthroughStructureKind.DOME
      val sx = (s.width * (if (isRound) 1.32f else 1.28f)).coerceAtLeast(10f)
      val sz = (s.depth * (if (isRound) 1.32f else 1.28f)).coerceAtLeast(10f)
      val baseGroundY = Gl3dTerrainGeoProvider.sampleWalkableSurfaceY(world, s.x, s.y)
      renderer.drawMeshAt(
        meshes.shadowQuad,
        s.x + ox,
        baseGroundY + 0.08f,
        s.y + oz,
        s.angleDeg,
        sx,
        1f,
        sz,
        1f, 1f, 1f,
        shadowOpacity,
        useTex = true,
      )
      count++
    }
    return count
  }

  fun drawPoiBeacons(
    renderer: Gl3dWalkthroughRenderer,
    meshes: Gl3dDynamicMeshes,
    world: WalkthroughWorldSpec,
    activePoiId: String?,
    pulseTime: Float,
    camX: Float,
    camZ: Float,
    maxDist: Float = 980f,
  ): Int {
    var draws = 0
    for (poi in world.pois) {
      val isAct = poi.id == activePoiId
      if (!isAct && hypot(poi.x - camX, poi.y - camZ) > maxDist) continue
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
      draws += 2
    }
    return draws
  }
}
