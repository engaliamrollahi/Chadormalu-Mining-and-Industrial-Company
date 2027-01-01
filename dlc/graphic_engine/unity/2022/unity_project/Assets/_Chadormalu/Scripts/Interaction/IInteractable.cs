using System;
using System.Collections.Generic;
using UnityEngine;

namespace Chadormalu.Interaction
{
    public enum EquipmentCategory
    {
        SolarPanel,
        Inverter,
        Transformer,
        ElectricalCabinet,
        ServiceVehicle,
        Building
    }

    public enum InteractionActionType
    {
        Inspect,
        OpenDetails,
        MaintenanceCheck,
        EnterVehicle,
        ExitVehicle
    }

    [Serializable]
    public struct EquipmentActionSpec
    {
        public string actionId;
        public string label;
        public InteractionActionType actionType;
        public float animationDurationSeconds;

        public EquipmentActionSpec(string actionId, string label, InteractionActionType actionType, float animDuration = 1.6f)
        {
            this.actionId = actionId;
            this.label = label;
            this.actionType = actionType;
            this.animationDurationSeconds = animDuration;
        }
    }

    /// <summary>
    /// Snapshot shown in the contextual inspection panel and returned to the Android host.
    /// Defaults to IsFictionalDemoData = true unless explicitly populated from verified live telemetry.
    /// </summary>
    [Serializable]
    public class EquipmentDemoSnapshot
    {
        public string equipmentId = "";
        public string displayName = "";
        public EquipmentCategory category = EquipmentCategory.SolarPanel;
        public string description = "";
        public bool isFictionalDemoData = true;
        public string telemetrySummary = "";
        public string statusLabel = "Operational (Demo)";
    }

    public readonly struct InteractionContext
    {
        public readonly GameObject Actor;
        public readonly Vector3 ActorPosition;

        public InteractionContext(GameObject actor, Vector3 actorPosition)
        {
            Actor = actor;
            ActorPosition = actorPosition;
        }
    }

    public interface IInteractable
    {
        string InteractableId { get; }
        string DisplayName { get; }
        EquipmentCategory Category { get; }
        string Description { get; }
        float InteractionRange { get; }
        Vector3 InteractionPoint { get; }
        IReadOnlyList<EquipmentActionSpec> AvailableActions { get; }
        bool CanInteract(in InteractionContext context);
        string GetPromptText(in InteractionContext context);
        EquipmentDemoSnapshot GetSnapshot();
        bool ExecuteAction(string actionId, in InteractionContext context, out InteractionActionType triggeredType, out float animDuration);
    }

    /// <summary>
    /// Pure distance/range/priority helper shared between InteractionScanner and EditMode tests.
    /// </summary>
    public static class InteractionTargetingMath
    {
        public static float ComputeScore(Vector3 origin, Vector3 forward, Vector3 targetPos, float maxRange)
        {
            Vector3 toTarget = targetPos - origin;
            float dist = toTarget.magnitude;
            if (dist > maxRange || dist < 0.001f) return float.NegativeInfinity;

            Vector3 flatFwd = new Vector3(forward.x, 0f, forward.z);
            Vector3 flatDir = new Vector3(toTarget.x, 0f, toTarget.z);
            float alignment = 1f;
            if (flatFwd.sqrMagnitude > 1e-4f && flatDir.sqrMagnitude > 1e-4f)
            {
                alignment = Vector3.Dot(flatFwd.normalized, flatDir.normalized);
            }
            if (alignment < -0.25f && dist > 1.8f) return float.NegativeInfinity;

            // Favor closer targets, lightly weighted by camera/player facing
            return (1f - dist / Mathf.Max(0.1f, maxRange)) * 2.0f + alignment * 0.5f;
        }
    }
}
