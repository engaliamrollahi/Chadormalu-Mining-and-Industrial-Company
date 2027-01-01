using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Pure, stateless math helpers for player movement, slope projection, and jump buffering.
    /// Shared directly between PlayerMotor and EditMode unit tests (zero scene dependencies).
    /// </summary>
    public static class PlayerMovementMath
    {
        public static Vector3 ComputeCameraRelativeWishDirection(Vector2 moveInput, Vector3 cameraForward, Vector3 cameraRight)
        {
            Vector3 fwd = new Vector3(cameraForward.x, 0f, cameraForward.z);
            Vector3 right = new Vector3(cameraRight.x, 0f, cameraRight.z);
            if (fwd.sqrMagnitude < 1e-6f) fwd = Vector3.forward;
            else fwd.Normalize();
            if (right.sqrMagnitude < 1e-6f) right = Vector3.right;
            else right.Normalize();

            Vector3 wish = fwd * moveInput.y + right * moveInput.x;
            float sqr = wish.sqrMagnitude;
            if (sqr > 1f) wish /= Mathf.Sqrt(sqr);
            return wish;
        }

        public static Vector3 ProjectOntoSlope(Vector3 horizontalVelocity, Vector3 groundNormal, float maxWalkableSlopeDeg)
        {
            float slopeAngle = Vector3.Angle(Vector3.up, groundNormal);
            if (slopeAngle <= 0.1f || slopeAngle > maxWalkableSlopeDeg)
            {
                return horizontalVelocity;
            }
            float speed = horizontalVelocity.magnitude;
            if (speed < 1e-5f) return Vector3.zero;
            Vector3 projected = Vector3.ProjectOnPlane(horizontalVelocity, groundNormal);
            return projected.sqrMagnitude > 1e-6f ? projected.normalized * speed : horizontalVelocity;
        }

        public static Vector3 StepVelocity(Vector3 current, Vector3 target, float accel, float decel, float dt)
        {
            float clampedDt = Mathf.Clamp(dt, 0f, 0.1f);
            float rate = target.sqrMagnitude > 0.0001f ? accel : decel;
            return Vector3.MoveTowards(current, target, rate * clampedDt);
        }

        public static float ComputeJumpVelocity(float jumpHeightMeters, float gravityMagnitude)
        {
            float g = Mathf.Max(0.1f, Mathf.Abs(gravityMagnitude));
            return Mathf.Sqrt(2f * Mathf.Max(0.05f, jumpHeightMeters) * g);
        }

        public static bool CanJump(float coyoteTimer, float jumpBufferTimer, bool isSlopeTooSteep)
        {
            return coyoteTimer > 0f && jumpBufferTimer > 0f && !isSlopeTooSteep;
        }
    }
}
