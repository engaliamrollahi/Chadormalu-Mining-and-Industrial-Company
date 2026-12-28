using System.Collections.Generic;
using Chadormalu.InputSystem;
using Chadormalu.Interaction;
using UnityEngine;

namespace Chadormalu.Vehicle
{
    /// <summary>
    /// Simple, predictable industrial service vehicle controller supporting:
    /// - Basic driving & steering with frame-rate-independent acceleration/braking
    /// - Ground contact alignment via raycast & obstacle sweep collision
    /// - Wheel rotation & steering angle updates ONLY when separate wheel Transforms are assigned
    ///   (honestly reports HasRiggedWheels = false for the static service_vehicle_proxy_lod0.glb asset)
    /// - Safe Enter/Exit flow with Physics.CheckCapsule clearance checks
    /// </summary>
    [RequireComponent(typeof(BoxCollider))]
    public class ServiceVehicleController : MonoBehaviour, IInteractable
    {
        [Header("Metadata")]
        public string vehicleId = "VEH_SERVICE_01";
        public string displayName = "Service Pickup (Static Proxy)";
        public bool isFictionalDemoData = true;
        public float interactionRange = 4.6f;

        [Header("Optional Rigged Wheel Transforms (leave empty for static proxy GLB)")]
        public Transform frontLeftWheel;
        public Transform frontRightWheel;
        public Transform rearLeftWheel;
        public Transform rearRightWheel;
        public float wheelRadiusMeters = 0.36f;
        public float maxSteerAngleDeg = 28f;

        [Header("Driving Characteristics (m/s)")]
        public float maxForwardSpeed = 12.0f;
        public float maxReverseSpeed = 4.5f;
        public float acceleration = 6.5f;
        public float braking = 11.0f;
        public float coastDrag = 3.2f;
        public float turnRateDegPerSec = 78f;

        [Header("Collision & Grounding")]
        public LayerMask groundAndObstacleMask = ~0;
        public Vector3 exitLocalOffset = new Vector3(-2.1f, 0.05f, 0.2f);
        public bool clampToSiteBounds = true;
        public float siteHalfWidth = 58f;
        public float siteHalfDepth = 52f;

        private BoxCollider _boxCollider;
        private float _currentSpeed;
        private float _steerAngleDeg;
        private float _wheelSpinDeg;
        private bool _isOccupied;
        private readonly List<EquipmentActionSpec> _actions = new List<EquipmentActionSpec>(2);

        public bool IsOccupied => _isOccupied;
        public float CurrentSpeedMps => _currentSpeed;
        public float SteerAngleDeg => _steerAngleDeg;
        public float WheelSpinDeg => _wheelSpinDeg;
        public bool HasRiggedWheels =>
            frontLeftWheel != null && frontRightWheel != null && rearLeftWheel != null && rearRightWheel != null;

        public string InteractableId => vehicleId;
        public string DisplayName => displayName;
        public EquipmentCategory Category => EquipmentCategory.ServiceVehicle;
        public string Description => HasRiggedWheels
            ? "Rigged industrial service pickup for solar-plant inspection."
            : "PROVISIONAL STATIC PROXY: Unrigged service vehicle mesh. Basic drive/steer/collision active; wheel meshes are static.";
        public float InteractionRange => interactionRange;
        public Vector3 InteractionPoint => transform.position + Vector3.up * 1.1f;
        public IReadOnlyList<EquipmentActionSpec> AvailableActions => _actions;

        private void Awake()
        {
            _boxCollider = GetComponent<BoxCollider>();
            _actions.Clear();
            _actions.Add(new EquipmentActionSpec("enter_vehicle", "Drive", InteractionActionType.EnterVehicle, 0f));
            _actions.Add(new EquipmentActionSpec("details", "Info", InteractionActionType.OpenDetails, 0f));
        }

        public void SetOccupied(bool occupied)
        {
            _isOccupied = occupied;
            if (!occupied)
            {
                _currentSpeed = 0f;
                _steerAngleDeg = 0f;
            }
        }

        public void Step(in PlayerInputState input, float dt)
        {
            if (!_isOccupied || dt <= 0f) return;
            float clampedDt = Mathf.Clamp(dt, 0f, 0.05f);

            float throttle = Mathf.Clamp(input.Move.y, -1f, 1f);
            float steerInput = Mathf.Clamp(input.Move.x, -1f, 1f);

            _currentSpeed = ComputeNextSpeed(_currentSpeed, throttle, maxForwardSpeed, maxReverseSpeed, acceleration, braking, coastDrag, clampedDt);
            _steerAngleDeg = Mathf.MoveTowards(_steerAngleDeg, steerInput * maxSteerAngleDeg, 160f * clampedDt);

            if (Mathf.Abs(_currentSpeed) > 0.12f)
            {
                float dirSign = _currentSpeed >= 0f ? 1f : -1f;
                float speedFactor = Mathf.Clamp01(Mathf.Abs(_currentSpeed) / 3.5f);
                transform.Rotate(0f, steerInput * dirSign * turnRateDegPerSec * speedFactor * clampedDt, 0f, Space.Self);
            }

            Vector3 delta = transform.forward * (_currentSpeed * clampedDt);
            if (!WouldCollide(delta))
            {
                Vector3 nextPos = transform.position + delta;
                if (clampToSiteBounds)
                {
                    nextPos.x = Mathf.Clamp(nextPos.x, -siteHalfWidth, siteHalfWidth);
                    nextPos.z = Mathf.Clamp(nextPos.z, -siteHalfDepth, siteHalfDepth);
                }
                transform.position = AlignToGround(nextPos, clampedDt);
            }
            else
            {
                _currentSpeed = 0f;
            }

            _wheelSpinDeg = Mathf.Repeat(_wheelSpinDeg + ComputeWheelSpinDeltaDeg(_currentSpeed, wheelRadiusMeters, clampedDt), 360f);
            ApplyRiggedWheelTransformsIfAvailable();
        }

        public bool TryFindSafeExitPosition(out Vector3 exitWorldPos)
        {
            Vector3[] candidates =
            {
                transform.TransformPoint(exitLocalOffset),
                transform.TransformPoint(new Vector3(-exitLocalOffset.x, exitLocalOffset.y, exitLocalOffset.z)),
                transform.TransformPoint(new Vector3(0f, 0.05f, -3.4f)),
                transform.TransformPoint(new Vector3(0f, 0.05f, 3.4f))
            };

            for (int i = 0; i < candidates.Length; i++)
            {
                Vector3 c = candidates[i];
                if (clampToSiteBounds && (Mathf.Abs(c.x) > siteHalfWidth || Mathf.Abs(c.z) > siteHalfDepth)) continue;
                Vector3 p0 = c + Vector3.up * 0.45f;
                Vector3 p1 = c + Vector3.up * 1.45f;
                if (!Physics.CheckCapsule(p0, p1, 0.36f, groundAndObstacleMask, QueryTriggerInteraction.Ignore))
                {
                    exitWorldPos = c;
                    return true;
                }
            }
            exitWorldPos = transform.position + Vector3.up * 1.8f;
            return false;
        }

        public bool CanInteract(in InteractionContext context)
        {
            return !_isOccupied && Vector3.Distance(context.ActorPosition, InteractionPoint) <= interactionRange + 0.75f;
        }

        public string GetPromptText(in InteractionContext context)
        {
            return "[E] Drive Service Vehicle";
        }

        public EquipmentDemoSnapshot GetSnapshot()
        {
            return new EquipmentDemoSnapshot
            {
                equipmentId = vehicleId,
                displayName = displayName,
                category = EquipmentCategory.ServiceVehicle,
                description = Description,
                isFictionalDemoData = isFictionalDemoData,
                telemetrySummary = $"Speed: {Mathf.Abs(_currentSpeed) * 3.6f:F0} km/h  •  Rigged Wheels: {(HasRiggedWheels ? "Yes" : "No (Static Proxy)")}",
                statusLabel = _isOccupied ? "Occupied (Demo)" : "Parked (Demo)"
            };
        }

        public bool ExecuteAction(string actionId, in InteractionContext context, out InteractionActionType triggeredType, out float animDuration)
        {
            if (actionId == "enter_vehicle")
            {
                triggeredType = InteractionActionType.EnterVehicle;
                animDuration = 0f;
                return true;
            }
            triggeredType = InteractionActionType.OpenDetails;
            animDuration = 0f;
            return actionId == "details";
        }

        private bool WouldCollide(Vector3 delta)
        {
            float dist = delta.magnitude;
            if (dist < 0.0005f) return false;
            Vector3 center = transform.TransformPoint(_boxCollider.center);
            Vector3 halfExtents = Vector3.Scale(_boxCollider.size * 0.46f, transform.lossyScale);
            RaycastHit[] hits = Physics.BoxCastAll(center, halfExtents, delta / dist, transform.rotation, dist + 0.15f, groundAndObstacleMask, QueryTriggerInteraction.Ignore);
            for (int i = 0; i < hits.Length; i++)
            {
                Transform ht = hits[i].collider.transform;
                if (ht != transform && !ht.IsChildOf(transform) && !hits[i].collider.name.Contains("Terrain") && !hits[i].collider.name.Contains("Pad") && !hits[i].collider.name.Contains("Road"))
                {
                    return true;
                }
            }
            return false;
        }

        private Vector3 AlignToGround(Vector3 position, float dt)
        {
            if (Physics.Raycast(position + Vector3.up * 1.5f, Vector3.down, out RaycastHit hit, 4.0f, groundAndObstacleMask, QueryTriggerInteraction.Ignore))
            {
                if (hit.collider.transform != transform && !hit.collider.transform.IsChildOf(transform))
                {
                    position.y = Mathf.Lerp(position.y, hit.point.y, Mathf.Clamp01(dt * 12f));
                    Vector3 upTarget = Vector3.Lerp(transform.up, hit.normal, Mathf.Clamp01(dt * 8f));
                    Quaternion targetRot = Quaternion.FromToRotation(transform.up, upTarget) * transform.rotation;
                    transform.rotation = Quaternion.Slerp(transform.rotation, targetRot, Mathf.Clamp01(dt * 8f));
                }
            }
            return position;
        }

        private void ApplyRiggedWheelTransformsIfAvailable()
        {
            if (!HasRiggedWheels) return;
            frontLeftWheel.localRotation = Quaternion.Euler(_wheelSpinDeg, _steerAngleDeg, 0f);
            frontRightWheel.localRotation = Quaternion.Euler(_wheelSpinDeg, _steerAngleDeg, 0f);
            rearLeftWheel.localRotation = Quaternion.Euler(_wheelSpinDeg, 0f, 0f);
            rearRightWheel.localRotation = Quaternion.Euler(_wheelSpinDeg, 0f, 0f);
        }

        public static float ComputeNextSpeed(
            float current,
            float throttle,
            float maxFwd,
            float maxRev,
            float accel,
            float brake,
            float drag,
            float dt)
        {
            float target = throttle > 0.01f ? throttle * maxFwd : (throttle < -0.01f ? throttle * maxRev : 0f);
            bool reversing = (target > 0f && current < 0f) || (target < 0f && current > 0f);
            float rate = Mathf.Abs(throttle) <= 0.01f ? drag : (reversing ? brake : accel);
            return Mathf.MoveTowards(current, target, rate * Mathf.Clamp(dt, 0f, 0.1f));
        }

        public static float ComputeWheelSpinDeltaDeg(float speedMps, float radiusMeters, float dt)
        {
            float circ = 2f * Mathf.PI * Mathf.Max(0.1f, radiusMeters);
            return (speedMps * Mathf.Clamp(dt, 0f, 0.1f) / circ) * 360f;
        }
    }
}
