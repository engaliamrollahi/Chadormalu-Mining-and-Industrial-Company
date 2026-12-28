using Chadormalu.Bridge;
using Chadormalu.InputSystem;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Coordinates all separated gameplay components cleanly inside the solar plant scene:
    /// - MobileTouchInput -> PlayerMotor / ServiceVehicleController / ThirdPersonCameraController
    /// - CharacterAnimationDriver driven by actual motor & interaction state
    /// - InteractionScanner + InteractionPanelUI + AndroidBridgeSender structured events
    /// - Safe pause/focus clearing and Android back-button priority:
    ///   (1) close info panel -> (2) exit vehicle -> (3) return to Android host.
    /// </summary>
    public class SolarPlantGameplayBootstrap : MonoBehaviour
    {
        public MobileTouchInput touchInput;
        public PlayerMotor playerMotor;
        public CharacterAnimationDriver animDriver;
        public ThirdPersonCameraController cameraController;
        public InteractionScanner scanner;
        public InteractionPanelUI panelUi;
        public ServiceVehicleController serviceVehicle;
        public AndroidBridgeReceiver bridgeReceiver;

        private bool _inVehicle;
        private float _lastSentSpeed;
        private float _vehicleTelemetryTimer;

        private void Awake()
        {
            if (cameraController != null && playerMotor != null)
            {
                playerMotor.Initialize(cameraController.transform);
                cameraController.SetTarget(playerMotor.transform, vehicleMode: false, ignoreRoot: null);
            }

            if (panelUi != null)
            {
                panelUi.touchInput = touchInput;
                panelUi.scanner = scanner;
                panelUi.OnActionSelected += HandlePanelAction;
                panelUi.OnVehicleExitClicked += ExitVehicle;
            }

            if (bridgeReceiver != null)
            {
                bridgeReceiver.OnCameraSensitivityChanged += HandleSensitivityCommand;
            }
        }

        private void OnDestroy()
        {
            if (panelUi != null)
            {
                panelUi.OnActionSelected -= HandlePanelAction;
                panelUi.OnVehicleExitClicked -= ExitVehicle;
            }
            if (bridgeReceiver != null)
            {
                bridgeReceiver.OnCameraSensitivityChanged -= HandleSensitivityCommand;
            }
        }

        private void HandleSensitivityCommand(float value)
        {
            if (touchInput != null) touchInput.SetCameraSensitivity(value);
        }

        private void Update()
        {
            if (touchInput == null || touchInput.IsPausedOrUnfocused) return;

            float dt = Time.deltaTime;
            PlayerInputState input = touchInput.Current;

            if (input.CancelPressed)
            {
                HandleBackAction();
                return;
            }

            if (cameraController != null)
            {
                cameraController.ApplyLookDelta(input.LookDelta);
            }

            bool panelBlocking = panelUi != null && panelUi.IsPanelOpen;

            if (_inVehicle && serviceVehicle != null)
            {
                if (!panelBlocking) serviceVehicle.Step(input, dt);
                if (panelUi != null)
                {
                    panelUi.SetVehicleHudState(true, serviceVehicle.CurrentSpeedMps, serviceVehicle.HasRiggedWheels);
                }

                _vehicleTelemetryTimer -= dt;
                if (_vehicleTelemetryTimer <= 0f && Mathf.Abs(serviceVehicle.CurrentSpeedMps - _lastSentSpeed) > 0.35f)
                {
                    _vehicleTelemetryTimer = 0.45f;
                    _lastSentSpeed = serviceVehicle.CurrentSpeedMps;
                    SendVehicleStateEvent(true, serviceVehicle.CurrentSpeedMps, serviceVehicle.HasRiggedWheels);
                }
            }
            else if (playerMotor != null)
            {
                playerMotor.SetFrozen(panelBlocking);
                if (!panelBlocking) playerMotor.Step(input, dt);

                if (scanner != null)
                {
                    scanner.TickScan(playerMotor.transform, cameraController != null ? cameraController.transform : playerMotor.transform, dt, panelBlocking);
                    if (!panelBlocking && input.InteractPressed && scanner.FocusedTarget != null)
                    {
                        HandleDefaultInteract(scanner.FocusedTarget);
                    }
                }
            }

            if (animDriver != null)
            {
                animDriver.UpdateFromMotor(playerMotor, _inVehicle, dt);
            }
        }

        private void LateUpdate()
        {
            if (cameraController != null)
            {
                cameraController.Step(Time.deltaTime);
            }
        }

        private void HandleDefaultInteract(IInteractable target)
        {
            if (target.Category == EquipmentCategory.ServiceVehicle && target is ServiceVehicleController vehicle)
            {
                EnterVehicle(vehicle);
                return;
            }

            if (panelUi != null) panelUi.OpenPanel(target);
            if (animDriver != null) animDriver.TriggerAction(CharacterAnimState.Inspecting, 1.5f);
            SendEquipmentEvent(target, "open_panel");
        }

        private void HandlePanelAction(IInteractable target, string actionId)
        {
            if (playerMotor == null) return;
            var ctx = new InteractionContext(playerMotor.gameObject, playerMotor.transform.position);
            if (!target.ExecuteAction(actionId, ctx, out InteractionActionType triggered, out float duration)) return;

            if (triggered == InteractionActionType.EnterVehicle && target is ServiceVehicleController vehicle)
            {
                if (panelUi != null) panelUi.ClosePanel();
                EnterVehicle(vehicle);
                return;
            }

            if (triggered == InteractionActionType.Inspect && animDriver != null)
            {
                animDriver.TriggerAction(CharacterAnimState.Inspecting, duration);
            }
            else if (triggered == InteractionActionType.MaintenanceCheck && animDriver != null)
            {
                animDriver.TriggerAction(CharacterAnimState.Maintenance, duration);
            }

            SendEquipmentEvent(target, actionId);
        }

        public void EnterVehicle(ServiceVehicleController vehicle)
        {
            if (_inVehicle || vehicle == null || playerMotor == null) return;
            _inVehicle = true;
            serviceVehicle = vehicle;
            serviceVehicle.SetOccupied(true);
            playerMotor.SetControllerEnabled(false);
            playerMotor.gameObject.SetActive(false);
            if (scanner != null) scanner.ClearFocus();
            if (touchInput != null) touchInput.ResetInputState();
            if (cameraController != null)
            {
                cameraController.SetTarget(serviceVehicle.transform, vehicleMode: true, ignoreRoot: playerMotor.transform);
            }
            if (panelUi != null)
            {
                panelUi.SetVehicleHudState(true, 0f, serviceVehicle.HasRiggedWheels);
            }
            SendVehicleStateEvent(true, 0f, serviceVehicle.HasRiggedWheels);
        }

        public void ExitVehicle()
        {
            if (!_inVehicle || serviceVehicle == null || playerMotor == null) return;
            serviceVehicle.TryFindSafeExitPosition(out Vector3 exitPos);
            serviceVehicle.SetOccupied(false);
            _inVehicle = false;

            playerMotor.transform.position = exitPos;
            playerMotor.gameObject.SetActive(true);
            playerMotor.SetControllerEnabled(true);
            playerMotor.SetFrozen(false);

            if (touchInput != null) touchInput.ResetInputState();
            if (cameraController != null)
            {
                cameraController.SetTarget(playerMotor.transform, vehicleMode: false, ignoreRoot: null);
            }
            if (panelUi != null)
            {
                panelUi.SetVehicleHudState(false, 0f, serviceVehicle.HasRiggedWheels);
            }
            SendVehicleStateEvent(false, 0f, serviceVehicle.HasRiggedWheels);
        }

        /// <summary>
        /// Back-navigation priority: (1) close open panel -> (2) exit vehicle -> (3) return to Android host.
        /// </summary>
        public void HandleBackAction()
        {
            if (panelUi != null && panelUi.IsPanelOpen)
            {
                panelUi.ClosePanel();
                return;
            }
            if (_inVehicle)
            {
                ExitVehicle();
                return;
            }
            if (bridgeReceiver != null)
            {
                bridgeReceiver.RequestHostBack("unity_back_button");
            }
        }

        private void SendEquipmentEvent(IInteractable target, string actionId)
        {
            EquipmentDemoSnapshot snap = target.GetSnapshot();
            string sessionId = bridgeReceiver != null ? bridgeReceiver.ActiveSessionId : "";
            AndroidBridgeSender.SendEquipmentInteraction(
                sessionId: sessionId,
                equipmentId: snap.equipmentId,
                equipmentType: snap.category.ToString(),
                equipmentName: snap.displayName,
                actionId: actionId,
                isFictionalDemoData: snap.isFictionalDemoData,
                telemetrySummary: snap.telemetrySummary
            );
        }

        private void SendVehicleStateEvent(bool inVehicle, float speedMps, bool hasRiggedWheels)
        {
            string sessionId = bridgeReceiver != null ? bridgeReceiver.ActiveSessionId : "";
            AndroidBridgeSender.SendVehicleState(sessionId, inVehicle, speedMps, hasRiggedWheels);
        }

        private void OnApplicationPause(bool pauseStatus)
        {
            if (pauseStatus)
            {
                if (touchInput != null) touchInput.ResetInputState();
                if (playerMotor != null) playerMotor.SetFrozen(true);
            }
            else if (panelUi == null || !panelUi.IsPanelOpen)
            {
                if (playerMotor != null) playerMotor.SetFrozen(false);
            }
        }
    }
}
