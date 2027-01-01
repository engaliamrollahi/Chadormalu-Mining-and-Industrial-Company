using Chadormalu.InputSystem;
using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Robust frame-rate-independent third-person CharacterController motor with:
    /// - Camera-relative walk/run/sprint speeds
    /// - Reliable grounded + ground-normal detection via SphereCast
    /// - Stable slope projection & downhill ground snap (no bouncing)
    /// - Coyote time & jump buffering
    /// - Collision against terrain, buildings, fences, vehicles, and equipment
    /// - Zero heap allocations or scene searches in Update
    /// </summary>
    [RequireComponent(typeof(CharacterController))]
    public class PlayerMotor : MonoBehaviour
    {
        [Header("Speeds (m/s)")]
        public float walkSpeed = 2.6f;
        public float runSpeed = 4.6f;
        public float sprintSpeed = 6.8f;
        public float acceleration = 22f;
        public float deceleration = 26f;
        public float airControlMultiplier = 0.45f;
        public float turnSpeedDegPerSec = 540f;

        [Header("Jump & Gravity")]
        public float jumpHeight = 1.15f;
        public float gravity = -19.62f;
        public float groundedStickVelocity = -3.5f;
        public float coyoteTime = 0.12f;
        public float jumpBufferTime = 0.12f;

        [Header("Ground & Slope Detection")]
        public LayerMask groundLayers = ~0;
        [Range(15f, 60f)] public float maxWalkableSlopeDeg = 42f;
        public float groundProbeRadiusScale = 0.85f;
        public float groundProbeDistance = 0.28f;

        [Header("Site Safety Bounds (optional)")]
        public bool clampToBounds = true;
        public float boundHalfWidth = 60f;
        public float boundHalfDepth = 54f;

        private CharacterController _controller;
        private Transform _cameraTransform;
        private Vector3 _horizontalVel;
        private float _verticalVel;
        private float _coyoteTimer;
        private float _jumpBufferTimer;
        private bool _isGrounded;
        private bool _isSlopeTooSteep;
        private bool _isFrozen;
        private Vector3 _groundNormal = Vector3.up;
        private bool _isSprinting;
        private bool _isJumpingThisFrame;

        public bool IsGrounded => _isGrounded;
        public bool IsSlopeTooSteep => _isSlopeTooSteep;
        public bool IsSprinting => _isSprinting;
        public bool JustJumped => _isJumpingThisFrame;
        public float HorizontalSpeed => _horizontalVel.magnitude;
        public float NormalizedSpeed => Mathf.Clamp01(_horizontalVel.magnitude / Mathf.Max(0.1f, sprintSpeed));
        public Vector3 GroundNormal => _groundNormal;

        private void Awake()
        {
            _controller = GetComponent<CharacterController>();
            _controller.slopeLimit = maxWalkableSlopeDeg;
            _controller.stepOffset = 0.35f;
            _controller.skinWidth = 0.06f;
        }

        public void Initialize(Transform cameraTransform)
        {
            _cameraTransform = cameraTransform;
        }

        public void SetFrozen(bool frozen)
        {
            _isFrozen = frozen;
            if (frozen)
            {
                _horizontalVel = Vector3.zero;
                _verticalVel = 0f;
                _isSprinting = false;
                _jumpBufferTimer = 0f;
            }
        }

        public void SetControllerEnabled(bool enabledState)
        {
            if (_controller == null) _controller = GetComponent<CharacterController>();
            _controller.enabled = enabledState;
        }

        public void Step(in PlayerInputState input, float dt)
        {
            _isJumpingThisFrame = false;
            if (_isFrozen || !_controller.enabled || dt <= 0f) return;

            float clampedDt = Mathf.Clamp(dt, 0f, 0.05f);

            UpdateGroundedState();

            if (input.JumpPressed) _jumpBufferTimer = jumpBufferTime;
            else _jumpBufferTimer = Mathf.Max(0f, _jumpBufferTimer - clampedDt);

            if (_isGrounded && !_isSlopeTooSteep) _coyoteTimer = coyoteTime;
            else _coyoteTimer = Mathf.Max(0f, _coyoteTimer - clampedDt);

            Vector3 camFwd = _cameraTransform != null ? _cameraTransform.forward : Vector3.forward;
            Vector3 camRight = _cameraTransform != null ? _cameraTransform.right : Vector3.right;
            Vector3 wishDir = PlayerMovementMath.ComputeCameraRelativeWishDirection(input.Move, camFwd, camRight);

            float stickMag = Mathf.Clamp01(input.Move.magnitude);
            bool wantsSprint = input.SprintHeld && stickMag > 0.65f && _isGrounded && !_isSlopeTooSteep;
            _isSprinting = wantsSprint;

            float targetSpeed;
            if (stickMag < 0.05f) targetSpeed = 0f;
            else if (wantsSprint) targetSpeed = sprintSpeed;
            else targetSpeed = Mathf.Lerp(walkSpeed, runSpeed, Mathf.InverseLerp(0.15f, 0.85f, stickMag));

            Vector3 targetHoriz = wishDir * targetSpeed;
            float accelRate = _isGrounded ? acceleration : acceleration * airControlMultiplier;
            float decelRate = _isGrounded ? deceleration : deceleration * airControlMultiplier;
            _horizontalVel = PlayerMovementMath.StepVelocity(_horizontalVel, targetHoriz, accelRate, decelRate, clampedDt);

            if (wishDir.sqrMagnitude > 0.002f)
            {
                Quaternion desiredRot = Quaternion.LookRotation(wishDir, Vector3.up);
                transform.rotation = Quaternion.RotateTowards(transform.rotation, desiredRot, turnSpeedDegPerSec * clampedDt);
            }

            if (PlayerMovementMath.CanJump(_coyoteTimer, _jumpBufferTimer, _isSlopeTooSteep))
            {
                _verticalVel = PlayerMovementMath.ComputeJumpVelocity(jumpHeight, gravity);
                _coyoteTimer = 0f;
                _jumpBufferTimer = 0f;
                _isGrounded = false;
                _isJumpingThisFrame = true;
            }
            else if (_isGrounded && _verticalVel < 0f)
            {
                _verticalVel = groundedStickVelocity;
            }
            else
            {
                _verticalVel += gravity * clampedDt;
                if (_verticalVel < -38f) _verticalVel = -38f;
            }

            Vector3 moveHoriz = _isGrounded
                ? PlayerMovementMath.ProjectOntoSlope(_horizontalVel, _groundNormal, maxWalkableSlopeDeg)
                : _horizontalVel;

            // Gentle slide down overly steep slopes so the player cannot climb vertical walls
            if (_isGrounded && _isSlopeTooSteep)
            {
                Vector3 downSlope = Vector3.ProjectOnPlane(Vector3.down, _groundNormal).normalized;
                moveHoriz += downSlope * (4.5f * clampedDt * 12f);
            }

            Vector3 displacement = new Vector3(moveHoriz.x, _verticalVel, moveHoriz.z) * clampedDt;
            CollisionFlags flags = _controller.Move(displacement);
            if ((flags & CollisionFlags.Below) != 0) _isGrounded = true;
            if ((flags & CollisionFlags.Above) != 0 && _verticalVel > 0f) _verticalVel = 0f;

            if (clampToBounds)
            {
                Vector3 p = transform.position;
                float cx = Mathf.Clamp(p.x, -boundHalfWidth, boundHalfWidth);
                float cz = Mathf.Clamp(p.z, -boundHalfDepth, boundHalfDepth);
                if (!Mathf.Approximately(cx, p.x) || !Mathf.Approximately(cz, p.z))
                {
                    _controller.enabled = false;
                    transform.position = new Vector3(cx, p.y, cz);
                    _controller.enabled = true;
                }
            }
        }

        private void UpdateGroundedState()
        {
            float radius = Mathf.Max(0.12f, _controller.radius * groundProbeRadiusScale);
            Vector3 origin = transform.position + _controller.center + Vector3.down * Mathf.Max(0f, (_controller.height * 0.5f) - _controller.radius);

            if (Physics.SphereCast(
                origin + Vector3.up * 0.08f,
                radius,
                Vector3.down,
                out RaycastHit hit,
                groundProbeDistance + 0.12f,
                groundLayers,
                QueryTriggerInteraction.Ignore))
            {
                if (hit.collider.transform != transform && !hit.collider.transform.IsChildOf(transform))
                {
                    _groundNormal = hit.normal;
                    float slope = Vector3.Angle(Vector3.up, _groundNormal);
                    _isSlopeTooSteep = slope > maxWalkableSlopeDeg;
                    _isGrounded = true;
                    return;
                }
            }

            _groundNormal = Vector3.up;
            _isSlopeTooSteep = false;
            _isGrounded = _controller.isGrounded;
        }
    }
}
