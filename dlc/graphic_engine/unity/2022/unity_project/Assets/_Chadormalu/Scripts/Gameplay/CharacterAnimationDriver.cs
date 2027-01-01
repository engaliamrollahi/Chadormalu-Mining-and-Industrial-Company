using UnityEngine;

namespace Chadormalu.Gameplay
{
    public enum CharacterAnimState
    {
        Idle,
        Walk,
        Run,
        Sprint,
        Airborne,
        Inspecting,
        Maintenance,
        InVehicle
    }

    /// <summary>
    /// Drives character animation purely from actual PlayerMotor & interaction state.
    /// - When a properly rigged humanoid Animator is assigned, updates cached Animator hashes (zero allocations).
    /// - When only the static unrigged proxy mesh (hse_engineer_proxy_lod0.glb) is present, it honestly
    ///   reports IsUsingUnriggedProxy = true instead of pretending capsule/sphere primitives are a rigged human.
    /// </summary>
    public class CharacterAnimationDriver : MonoBehaviour
    {
        public Animator humanoidAnimator;

        private static readonly int HashSpeed = Animator.StringToHash("Speed");
        private static readonly int HashNormalizedSpeed = Animator.StringToHash("NormalizedSpeed");
        private static readonly int HashIsGrounded = Animator.StringToHash("IsGrounded");
        private static readonly int HashIsSprinting = Animator.StringToHash("IsSprinting");
        private static readonly int HashJumpTrigger = Animator.StringToHash("Jump");
        private static readonly int HashIsInspecting = Animator.StringToHash("IsInspecting");
        private static readonly int HashIsMaintenance = Animator.StringToHash("IsMaintenance");
        private static readonly int HashIsInVehicle = Animator.StringToHash("IsInVehicle");

        private float _actionTimer;
        private CharacterAnimState _timedActionState;

        public CharacterAnimState CurrentState { get; private set; } = CharacterAnimState.Idle;
        public bool IsUsingUnriggedProxy => humanoidAnimator == null || !humanoidAnimator.isHuman;

        public void TriggerAction(CharacterAnimState state, float durationSeconds)
        {
            if (state != CharacterAnimState.Inspecting && state != CharacterAnimState.Maintenance) return;
            _timedActionState = state;
            _actionTimer = Mathf.Max(0.2f, durationSeconds);
            CurrentState = state;

            if (humanoidAnimator != null && humanoidAnimator.runtimeAnimatorController != null)
            {
                humanoidAnimator.SetBool(HashIsInspecting, state == CharacterAnimState.Inspecting);
                humanoidAnimator.SetBool(HashIsMaintenance, state == CharacterAnimState.Maintenance);
            }
        }

        public void ClearTimedActions()
        {
            _actionTimer = 0f;
            if (humanoidAnimator != null && humanoidAnimator.runtimeAnimatorController != null)
            {
                humanoidAnimator.SetBool(HashIsInspecting, false);
                humanoidAnimator.SetBool(HashIsMaintenance, false);
            }
        }

        public void UpdateFromMotor(PlayerMotor motor, bool inVehicle, float dt)
        {
            if (_actionTimer > 0f)
            {
                _actionTimer = Mathf.Max(0f, _actionTimer - Mathf.Max(0f, dt));
                if (_actionTimer <= 0f) ClearTimedActions();
            }

            CharacterAnimState next = EvaluateState(
                inVehicle: inVehicle,
                isGrounded: motor != null && motor.IsGrounded,
                horizontalSpeed: motor != null ? motor.HorizontalSpeed : 0f,
                isSprinting: motor != null && motor.IsSprinting,
                actionActive: _actionTimer > 0f,
                timedAction: _timedActionState
            );
            CurrentState = next;

            if (humanoidAnimator == null || humanoidAnimator.runtimeAnimatorController == null)
            {
                return; // Honest no-op for static unrigged proxy
            }

            humanoidAnimator.SetBool(HashIsInVehicle, inVehicle);
            humanoidAnimator.SetBool(HashIsGrounded, motor == null || motor.IsGrounded);
            humanoidAnimator.SetBool(HashIsSprinting, motor != null && motor.IsSprinting);
            humanoidAnimator.SetFloat(HashSpeed, motor != null ? motor.HorizontalSpeed : 0f);
            humanoidAnimator.SetFloat(HashNormalizedSpeed, motor != null ? motor.NormalizedSpeed : 0f);
            if (motor != null && motor.JustJumped)
            {
                humanoidAnimator.SetTrigger(HashJumpTrigger);
            }
        }

        public static CharacterAnimState EvaluateState(
            bool inVehicle,
            bool isGrounded,
            float horizontalSpeed,
            bool isSprinting,
            bool actionActive,
            CharacterAnimState timedAction)
        {
            if (inVehicle) return CharacterAnimState.InVehicle;
            if (actionActive) return timedAction;
            if (!isGrounded) return CharacterAnimState.Airborne;
            if (horizontalSpeed < 0.15f) return CharacterAnimState.Idle;
            if (isSprinting) return CharacterAnimState.Sprint;
            if (horizontalSpeed < 3.1f) return CharacterAnimState.Walk;
            return CharacterAnimState.Run;
        }
    }
}
