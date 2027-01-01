#if UNITY_EDITOR
using Chadormalu.Gameplay;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using NUnit.Framework;
using UnityEngine;

namespace Chadormalu.Tests.EditMode
{
    /// <summary>
    /// Unity EditMode acceptance tests covering pure deterministic gameplay math.
    /// STATUS: NOT EXECUTED in this cloud build container (Unity Editor is not installed).
    /// Run via Unity Test Runner -> EditMode after opening unity_project/ in Unity 6 LTS.
    /// </summary>
    public class GameplayLogicTests
    {
        [Test]
        public void MovementAcceleration_IsConsistentAcross30_60_And120Fps()
        {
            Vector3 v30 = SimulateAccel(30, 0.5f);
            Vector3 v60 = SimulateAccel(60, 0.5f);
            Vector3 v120 = SimulateAccel(120, 0.5f);

            Assert.AreEqual(v60.magnitude, v30.magnitude, 0.05f);
            Assert.AreEqual(v60.magnitude, v120.magnitude, 0.05f);
        }

        [Test]
        public void SlopeProjection_PreservesSpeedAndFollowsWalkableIncline()
        {
            Vector3 normal20Deg = Quaternion.Euler(20f, 0f, 0f) * Vector3.up;
            Vector3 projected = PlayerMovementMath.ProjectOntoSlope(Vector3.forward * 4.5f, normal20Deg, 42f);
            Assert.AreEqual(4.5f, projected.magnitude, 0.001f);
            Assert.Greater(projected.y, 0.1f);
        }

        [Test]
        public void JumpGate_RespectsCoyoteBufferAndSteepSlope()
        {
            Assert.IsTrue(PlayerMovementMath.CanJump(0.08f, 0.05f, false));
            Assert.IsFalse(PlayerMovementMath.CanJump(0.0f, 0.05f, false));
            Assert.IsFalse(PlayerMovementMath.CanJump(0.08f, 0.05f, true));
            Assert.Greater(PlayerMovementMath.ComputeJumpVelocity(1.15f, -19.62f), 6.0f);
        }

        [Test]
        public void CameraPitch_ClampsWithinSafeOrbitBounds()
        {
            Assert.AreEqual(-18f, ThirdPersonCameraController.ClampPitch(-90f, -18f, 64f));
            Assert.AreEqual(64f, ThirdPersonCameraController.ClampPitch(95f, -18f, 64f));
            Assert.AreEqual(22f, ThirdPersonCameraController.ClampPitch(22f, -18f, 64f));
        }

        [Test]
        public void CharacterAnimationStates_ReflectActualMovementAndInteractions()
        {
            Assert.AreEqual(CharacterAnimState.Idle, CharacterAnimationDriver.EvaluateState(false, true, 0f, false, false, CharacterAnimState.Idle));
            Assert.AreEqual(CharacterAnimState.Walk, CharacterAnimationDriver.EvaluateState(false, true, 2.2f, false, false, CharacterAnimState.Idle));
            Assert.AreEqual(CharacterAnimState.Run, CharacterAnimationDriver.EvaluateState(false, true, 4.5f, false, false, CharacterAnimState.Idle));
            Assert.AreEqual(CharacterAnimState.Sprint, CharacterAnimationDriver.EvaluateState(false, true, 6.4f, true, false, CharacterAnimState.Idle));
            Assert.AreEqual(CharacterAnimState.Airborne, CharacterAnimationDriver.EvaluateState(false, false, 3.0f, false, false, CharacterAnimState.Idle));
            Assert.AreEqual(CharacterAnimState.Inspecting, CharacterAnimationDriver.EvaluateState(false, true, 0f, false, true, CharacterAnimState.Inspecting));
            Assert.AreEqual(CharacterAnimState.InVehicle, CharacterAnimationDriver.EvaluateState(true, true, 0f, false, true, CharacterAnimState.Inspecting));
        }

        [Test]
        public void InteractionTargeting_RejectsOutOfRangeAndFavorsClosestFacingTarget()
        {
            float outOfRange = InteractionTargetingMath.ComputeScore(Vector3.zero, Vector3.forward, new Vector3(0f, 0f, 8f), 4.2f);
            Assert.AreEqual(float.NegativeInfinity, outOfRange);

            float closeFront = InteractionTargetingMath.ComputeScore(Vector3.zero, Vector3.forward, new Vector3(0f, 0f, 1.8f), 4.2f);
            float farFront = InteractionTargetingMath.ComputeScore(Vector3.zero, Vector3.forward, new Vector3(0f, 0f, 3.8f), 4.2f);
            Assert.Greater(closeFront, farFront);
        }

        [Test]
        public void VehicleSpeedAndWheelSpin_ScaleDeterministically()
        {
            float s1 = ServiceVehicleController.ComputeNextSpeed(0f, 1f, 12f, 4.5f, 6.5f, 11f, 3.2f, 0.5f);
            Assert.AreEqual(3.25f, s1, 0.01f);

            float spinSlow = ServiceVehicleController.ComputeWheelSpinDeltaDeg(5f, 0.36f, 0.1f);
            float spinFast = ServiceVehicleController.ComputeWheelSpinDeltaDeg(10f, 0.36f, 0.1f);
            Assert.AreEqual(spinSlow * 2f, spinFast, 0.05f);
        }

        private static Vector3 SimulateAccel(int fps, float totalSeconds)
        {
            float dt = 1f / fps;
            int steps = Mathf.RoundToInt(totalSeconds * fps);
            Vector3 v = Vector3.zero;
            Vector3 target = Vector3.forward * 4.6f;
            for (int i = 0; i < steps; i++)
            {
                v = PlayerMovementMath.StepVelocity(v, target, 22f, 26f, dt);
            }
            return v;
        }
    }
}
#endif
