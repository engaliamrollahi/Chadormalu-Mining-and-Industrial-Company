using System.Collections.Generic;
using UnityEngine;

namespace Chadormalu.Interaction
{
    /// <summary>
    /// Reusable interactable component for solar panels, inverters, transformers, and electrical cabinets.
    /// Explicitly flags demonstration values as fictional (isFictionalDemoData = true) unless replaced
    /// with authorized live telemetry.
    /// </summary>
    public class EquipmentInteractable : MonoBehaviour, IInteractable
    {
        public string interactableId = "EQ_DEMO_01";
        public string displayName = "Industrial Equipment";
        public EquipmentCategory category = EquipmentCategory.SolarPanel;
        [TextArea(2, 4)] public string description = "Representative modular power-plant equipment.";
        public float interactionRange = 4.2f;
        public bool isFictionalDemoData = true;
        public string demoTelemetrySummary = "Status: Nominal (Fictional Demo)";
        public string statusLabel = "Operational (Demo)";

        private readonly List<EquipmentActionSpec> _actions = new List<EquipmentActionSpec>(3);
        private EquipmentDemoSnapshot _cachedSnapshot;

        public string InteractableId => interactableId;
        public string DisplayName => displayName;
        public EquipmentCategory Category => category;
        public string Description => description;
        public float InteractionRange => interactionRange;
        public Vector3 InteractionPoint => transform.position + Vector3.up * 1.1f;
        public IReadOnlyList<EquipmentActionSpec> AvailableActions => _actions;

        private void Awake()
        {
            ConfigureDefaultActions();
        }

        public void ConfigureAsDemoEquipment(
            string id,
            string title,
            EquipmentCategory cat,
            string desc,
            string fictionalTelemetry,
            float range = 4.2f)
        {
            interactableId = id;
            displayName = title;
            category = cat;
            description = desc;
            demoTelemetrySummary = fictionalTelemetry;
            statusLabel = "Operational (Demo)";
            isFictionalDemoData = true;
            interactionRange = range;
            _cachedSnapshot = null;
            ConfigureDefaultActions();
        }

        private void ConfigureDefaultActions()
        {
            _actions.Clear();
            _actions.Add(new EquipmentActionSpec("inspect", "Inspect", InteractionActionType.Inspect, 1.8f));
            _actions.Add(new EquipmentActionSpec("details", "Open Info", InteractionActionType.OpenDetails, 0f));
            if (category == EquipmentCategory.Inverter || category == EquipmentCategory.Transformer || category == EquipmentCategory.ElectricalCabinet)
            {
                _actions.Add(new EquipmentActionSpec("maintenance_check", "Check Cabinet", InteractionActionType.MaintenanceCheck, 2.4f));
            }
            else if (category == EquipmentCategory.SolarPanel)
            {
                _actions.Add(new EquipmentActionSpec("maintenance_check", "Dust/Tilt Check", InteractionActionType.MaintenanceCheck, 2.2f));
            }
        }

        public bool CanInteract(in InteractionContext context)
        {
            return isActiveAndEnabled && Vector3.Distance(context.ActorPosition, InteractionPoint) <= interactionRange + 0.75f;
        }

        public string GetPromptText(in InteractionContext context)
        {
            return $"[E] Inspect {displayName}";
        }

        public EquipmentDemoSnapshot GetSnapshot()
        {
            if (_cachedSnapshot == null)
            {
                _cachedSnapshot = new EquipmentDemoSnapshot();
            }
            _cachedSnapshot.equipmentId = interactableId;
            _cachedSnapshot.displayName = displayName;
            _cachedSnapshot.category = category;
            _cachedSnapshot.description = description;
            _cachedSnapshot.isFictionalDemoData = isFictionalDemoData;
            _cachedSnapshot.telemetrySummary = demoTelemetrySummary;
            _cachedSnapshot.statusLabel = statusLabel;
            return _cachedSnapshot;
        }

        public bool ExecuteAction(string actionId, in InteractionContext context, out InteractionActionType triggeredType, out float animDuration)
        {
            for (int i = 0; i < _actions.Count; i++)
            {
                if (_actions[i].actionId == actionId)
                {
                    triggeredType = _actions[i].actionType;
                    animDuration = _actions[i].animationDurationSeconds;
                    return true;
                }
            }
            triggeredType = InteractionActionType.Inspect;
            animDuration = 0f;
            return false;
        }
    }
}
