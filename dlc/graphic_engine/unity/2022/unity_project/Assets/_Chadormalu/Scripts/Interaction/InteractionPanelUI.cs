using System;
using Chadormalu.InputSystem;
using UnityEngine;

namespace Chadormalu.Interaction
{
    /// <summary>
    /// Self-contained lightweight HUD & contextual equipment info panel (no external TMP font packages required).
    /// Renders:
    /// - Proximity interaction prompt & mobile action buttons (Interact, Sprint, Jump)
    /// - Contextual equipment inspection panel with explicit DEMO DATA badge when fictional
    /// - Compact camera sensitivity slider
    /// - Touch joystick indicator while dragging
    /// </summary>
    public class InteractionPanelUI : MonoBehaviour
    {
        public MobileTouchInput touchInput;
        public InteractionScanner scanner;
        public bool showMobileControls = true;

        public event Action<IInteractable, string> OnActionSelected;
        public event Action OnPanelClosed;
        public event Action OnVehicleExitClicked;

        private IInteractable _openTarget;
        private EquipmentDemoSnapshot _openSnapshot;
        private bool _inVehicle;
        private float _vehicleSpeedKmh;
        private bool _vehicleHasRiggedWheels;
        private bool _showSensitivityBar;

        public bool IsPanelOpen => _openTarget != null;
        public IInteractable OpenTarget => _openTarget;

        public void SetVehicleHudState(bool inVehicle, float speedMps, bool hasRiggedWheels)
        {
            _inVehicle = inVehicle;
            _vehicleSpeedKmh = Mathf.Abs(speedMps) * 3.6f;
            _vehicleHasRiggedWheels = hasRiggedWheels;
        }

        public void OpenPanel(IInteractable target)
        {
            if (target == null) return;
            _openTarget = target;
            _openSnapshot = target.GetSnapshot();
        }

        public void ClosePanel()
        {
            if (_openTarget == null) return;
            _openTarget = null;
            _openSnapshot = null;
            OnPanelClosed?.Invoke();
        }

        private void OnGUI()
        {
            float scale = Mathf.Clamp(Screen.height / 900f, 0.85f, 1.85f);
            Matrix4x4 prevMatrix = GUI.matrix;
            GUI.matrix = Matrix4x4.Scale(new Vector3(scale, scale, 1f));

            float vw = Screen.width / scale;
            float vh = Screen.height / scale;

            // Top-left utility button: Sensitivity toggle
            if (GUI.Button(new Rect(18f, 18f, 150f, 40f), _showSensitivityBar ? "Hide Controls" : "Camera Sens"))
            {
                _showSensitivityBar = !_showSensitivityBar;
            }

            if (_showSensitivityBar && touchInput != null)
            {
                GUI.Box(new Rect(18f, 64f, 250f, 62f), $"Look Sensitivity: {touchInput.cameraSensitivity:F2}x");
                float nextSens = GUI.HorizontalSlider(new Rect(30f, 94f, 226f, 22f), touchInput.cameraSensitivity, 0.2f, 3.0f);
                if (!Mathf.Approximately(nextSens, touchInput.cameraSensitivity))
                {
                    touchInput.SetCameraSensitivity(nextSens);
                }
            }

            // Vehicle status strip
            if (_inVehicle)
            {
                string rigLabel = _vehicleHasRiggedWheels ? "Rigged" : "Static Proxy";
                GUI.Box(new Rect(vw * 0.5f - 140f, 18f, 280f, 48f), $"Service Vehicle ({rigLabel}) • {_vehicleSpeedKmh:F0} km/h");
                if (GUI.Button(new Rect(vw - 168f, vh - 86f, 146f, 56f), "Exit Vehicle"))
                {
                    OnVehicleExitClicked?.Invoke();
                }
            }
            else if (showMobileControls && touchInput != null)
            {
                // Mobile action buttons (bottom-right)
                bool sprintPrev = touchInput.Current.SprintHeld;
                if (GUI.RepeatButton(new Rect(vw - 162f, vh - 148f, 140f, 50f), sprintPrev ? "Sprint ON" : "Sprint"))
                {
                    touchInput.SetSprintHeld(true);
                }
                else
                {
                    touchInput.SetSprintHeld(false);
                }

                if (GUI.Button(new Rect(vw - 162f, vh - 86f, 140f, 54f), "Jump"))
                {
                    touchInput.QueueJump();
                }

                if (scanner != null && scanner.FocusedTarget != null && !IsPanelOpen)
                {
                    Rect promptRect = new Rect(vw * 0.5f - 170f, vh - 142f, 340f, 54f);
                    if (GUI.Button(promptRect, scanner.FocusedPrompt))
                    {
                        touchInput.QueueInteract();
                    }
                }
            }

            // Virtual joystick ring indicator (drawn only while actively touching)
            if (touchInput != null && touchInput.ShowTouchStickVisual)
            {
                Vector2 o = new Vector2(touchInput.MoveStickOriginPx.x / scale, (Screen.height - touchInput.MoveStickOriginPx.y) / scale);
                Vector2 c = new Vector2(touchInput.MoveStickCurrentPx.x / scale, (Screen.height - touchInput.MoveStickCurrentPx.y) / scale);
                GUI.Box(new Rect(o.x - 42f, o.y - 42f, 84f, 84f), "");
                GUI.Box(new Rect(c.x - 18f, c.y - 18f, 36f, 36f), "●");
            }

            // Contextual Equipment Inspection Panel
            if (IsPanelOpen && _openSnapshot != null)
            {
                float pw = Mathf.Min(420f, vw - 36f);
                float ph = 270f;
                Rect panelRect = new Rect((vw - pw) * 0.5f, Mathf.Max(68f, (vh - ph) * 0.45f), pw, ph);
                string badge = _openSnapshot.isFictionalDemoData ? " [DEMO DATA - Fictional]" : "";
                GUI.Box(panelRect, $"{_openSnapshot.displayName}{badge}");

                GUILayout.BeginArea(new Rect(panelRect.x + 14f, panelRect.y + 30f, panelRect.width - 28f, panelRect.height - 40f));
                GUILayout.Label($"Category: {_openSnapshot.category}  •  {_openSnapshot.statusLabel}");
                GUILayout.Label(_openSnapshot.description);
                GUILayout.Space(6f);
                GUILayout.Label(_openSnapshot.telemetrySummary);
                GUILayout.FlexibleSpace();

                GUILayout.BeginHorizontal();
                var actions = _openTarget.AvailableActions;
                for (int i = 0; i < actions.Count; i++)
                {
                    if (GUILayout.Button(actions[i].label, GUILayout.Height(38f)))
                    {
                        OnActionSelected?.Invoke(_openTarget, actions[i].actionId);
                    }
                }
                if (GUILayout.Button("Close", GUILayout.Height(38f), GUILayout.Width(72f)))
                {
                    ClosePanel();
                }
                GUILayout.EndHorizontal();
                GUILayout.EndArea();
            }

            GUI.matrix = prevMatrix;
        }
    }
}
