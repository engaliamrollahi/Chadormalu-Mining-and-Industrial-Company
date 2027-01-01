using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Smooth third-person orbit & follow camera with:
    /// - Adjustable sensitivity & pitch limits
    /// - SphereCast anti-clipping collision avoidance against terrain, buildings, fences, equipment
    /// - Smooth pivot & distance blending when switching between on-foot and vehicle driving modes
    /// - Zero per-frame heap allocations
    /// </summary>
    public class ThirdPersonCameraController : MonoBehaviour
    {
        [Header("Targets")]
        public Transform target;
        public Transform secondaryIgnoreRoot;

        [Header("On-Foot Framing")]
        public Vector3 onFootPivotOffset = new Vector3(0f, 1.55f, 0f);
        public float onFootDistance = 5.4f;
        public float onFootFov = 54f;

        [Header("Vehicle Framing")]
        public Vector3 vehiclePivotOffset = new Vector3(0f, 1.9f, 0f);
        public float vehicleDistance = 8.4f;
        public float vehicleFov = 60f;

        [Header("Clip Planes (safe ratio prevents Z-fighting)")]
        public float nearClipPlane = 0.18f;
        public float farClipPlane = 420f;

        [Header("Orbit & Smoothing")]
        public float minPitchDeg = -18f;
        public float maxPitchDeg = 64f;
        public float followSmoothTime = 0.08f;
        public float distanceRecoverSpeed = 8f;
        public float distancePullInSpeed = 28f;

        [Header("Collision")]
        public LayerMask collisionMask = ~0;
        public float collisionRadius = 0.28f;
        public float minDistance = 1.25f;

        private float _yawDeg;
        private float _pitchDeg = 18f;
        private float _currentDistance;
        private Vector3 _smoothedPivot;
        private Vector3 _pivotVelocity;
        private bool _inVehicleMode;
        private bool _initialized;
        private Camera _cam;

        public float YawDegrees => _yawDeg;
        public float PitchDegrees => _pitchDeg;
        public float CurrentDistance => _currentDistance;

        private void Awake()
        {
            _cam = GetComponent<Camera>();
            if (_cam != null)
            {
                _cam.nearClipPlane = nearClipPlane;
                _cam.farClipPlane = farClipPlane;
                _cam.fieldOfView = onFootFov;
            }
        }

        public void SetTarget(Transform newTarget, bool vehicleMode, Transform ignoreRoot = null)
        {
            target = newTarget;
            _inVehicleMode = vehicleMode;
            secondaryIgnoreRoot = ignoreRoot;
            if (target != null && !_initialized)
            {
                _yawDeg = target.eulerAngles.y;
                _smoothedPivot = target.position + (vehicleMode ? vehiclePivotOffset : onFootPivotOffset);
                _currentDistance = vehicleMode ? vehicleDistance : onFootDistance;
                _initialized = true;
            }
        }

        public void ApplyLookDelta(Vector2 lookDeltaDegrees)
        {
            _yawDeg = WrapAngle(_yawDeg + lookDeltaDegrees.x);
            _pitchDeg = Mathf.Clamp(_pitchDeg + lookDeltaDegrees.y, minPitchDeg, maxPitchDeg);
        }

        public void Step(float dt)
        {
            if (target == null || dt <= 0f) return;

            float clampedDt = Mathf.Clamp(dt, 0f, 0.05f);
            Vector3 desiredOffset = _inVehicleMode ? vehiclePivotOffset : onFootPivotOffset;
            float desiredDistance = _inVehicleMode ? vehicleDistance : onFootDistance;
            Vector3 targetPivot = target.position + desiredOffset;

            if (!_initialized)
            {
                _smoothedPivot = targetPivot;
                _currentDistance = desiredDistance;
                _yawDeg = target.eulerAngles.y;
                _initialized = true;
            }
            else
            {
                _smoothedPivot = Vector3.SmoothDamp(_smoothedPivot, targetPivot, ref _pivotVelocity, followSmoothTime, Mathf.Infinity, clampedDt);
            }

            Quaternion rot = Quaternion.Euler(_pitchDeg, _yawDeg, 0f);
            Vector3 backDir = rot * Vector3.back;

            float resolvedDistance = desiredDistance;
            if (Physics.SphereCast(
                _smoothedPivot,
                collisionRadius,
                backDir,
                out RaycastHit hit,
                desiredDistance,
                collisionMask,
                QueryTriggerInteraction.Ignore))
            {
                Transform ht = hit.collider.transform;
                bool ignoreHit = ht == target || ht.IsChildOf(target)
                    || (secondaryIgnoreRoot != null && (ht == secondaryIgnoreRoot || ht.IsChildOf(secondaryIgnoreRoot)));
                if (!ignoreHit)
                {
                    resolvedDistance = Mathf.Clamp(hit.distance - 0.12f, minDistance, desiredDistance);
                }
            }

            float lerpSpeed = resolvedDistance < _currentDistance ? distancePullInSpeed : distanceRecoverSpeed;
            _currentDistance = Mathf.MoveTowards(_currentDistance, resolvedDistance, lerpSpeed * clampedDt);

            transform.position = _smoothedPivot + backDir * _currentDistance;
            transform.rotation = rot;

            if (_cam != null)
            {
                float targetFov = _inVehicleMode ? vehicleFov : onFootFov;
                _cam.fieldOfView = Mathf.Lerp(_cam.fieldOfView, targetFov, Mathf.Clamp01(clampedDt * 6f));
            }
        }

        public static float ClampPitch(float pitch, float minPitch, float maxPitch)
        {
            return Mathf.Clamp(pitch, minPitch, maxPitch);
        }

        private static float WrapAngle(float angle)
        {
            while (angle > 180f) angle -= 360f;
            while (angle < -180f) angle += 360f;
            return angle;
        }
    }
}
