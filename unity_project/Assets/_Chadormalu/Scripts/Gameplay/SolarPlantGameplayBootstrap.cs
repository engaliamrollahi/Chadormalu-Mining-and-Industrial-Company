using Chadormalu.Bridge;
using Chadormalu.Graphics;
using Chadormalu.InputSystem;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using UnityEngine;
using UnityEngine.Profiling;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Coordinates all gameplay, bridge, lighting, quality, and benchmark subsystems inside
    /// the production ChadormaluSolarPlant.unity scene:
    /// - MobileTouchInput -> PlayerMotor / ServiceVehicleController / ThirdPersonCameraController
    /// - CharacterAnimationDriver driven by actual motor & interaction state
    /// - InteractionScanner + InteractionPanelUI + AndroidBridgeSender structured events
    /// - Full AndroidBridgeReceiver command wiring (OPEN_SESSION, SET_QUALITY_LEVEL, SET_DAY_PHASE,
    ///   SET_CAMERA_SENSITIVITY, START/CANCEL_UNITY_BENCHMARK, SET_ADAPTIVE_QUALITY, REQUEST_EXIT)
    /// - Back-navigation priority: (1) cancel benchmark -> (2) close panel -> (3) exit vehicle -> (4) return to host.
    /// </summary>
    public class SolarPlantGameplayBootstrap : MonoBehaviour
    {
        [Header("Core Gameplay References")]
        public MobileTouchInput touchInput;
        public PlayerMotor playerMotor;
        public CharacterAnimationDriver animDriver;
        public ThirdPersonCameraController cameraController;
        public InteractionScanner scanner;
        public InteractionPanelUI panelUi;
        public ServiceVehicleController serviceVehicle;

        [Header("Android Bridge & Graphics References")]
        public AndroidBridgeReceiver bridgeReceiver;
        public Light sunLight;
        public QualityTierApplier qualityApplier;
        public SolarPlantVisualQualityController visualQualityController;
        public AdaptiveQualityGovernor adaptiveGovernor;
        public UnitySceneBenchmarkRunner benchmarkRunner;

        private bool _inVehicle;
        private float _lastSentSpeed;
        private float _vehicleTelemetryTimer;
        private float _perfTimer;
        private float _perfAccumMs;
        private int _perfFrames;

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

            if (adaptiveGovernor != null)
            {
                adaptiveGovernor.qualityApplier = qualityApplier;
                adaptiveGovernor.visualQualityController = visualQualityController;
                adaptiveGovernor.sunLight = sunLight;
                adaptiveGovernor.bridgeReceiver = bridgeReceiver;
            }

            if (benchmarkRunner != null)
            {
                benchmarkRunner.adaptiveGovernor = adaptiveGovernor;
                benchmarkRunner.qualityApplier = qualityApplier;
                benchmarkRunner.visualQualityController = visualQualityController;
                benchmarkRunner.bridgeReceiver = bridgeReceiver;
                if (benchmarkRunner.benchmarkCamera == null && cameraController != null)
                {
                    benchmarkRunner.benchmarkCamera = cameraController.GetComponent<Camera>();
                }
            }

            if (bridgeReceiver != null)
            {
                bridgeReceiver.OnOpenSession += HandleOpenSession;
                bridgeReceiver.OnQualityLevelChanged += HandleQualityChanged;
                bridgeReceiver.OnDayPhaseChanged += HandleDayPhaseChanged;
                bridgeReceiver.OnCameraSensitivityChanged += HandleSensitivityCommand;
                bridgeReceiver.OnStartBenchmarkRequested += HandleStartBenchmark;
                bridgeReceiver.OnCancelBenchmarkRequested += HandleCancelBenchmark;
                bridgeReceiver.OnAdaptiveQualityChanged += HandleAdaptiveQualityChanged;
                bridgeReceiver.OnExitRequested += HandleExitRequested;
            }
        }

        private void Start()
        {
            int activeTier = qualityApplier != null ? qualityApplier.CurrentTier : 6;
            string sessionId = bridgeReceiver != null ? bridgeReceiver.ActiveSessionId : "";
            AndroidBridgeSender.SendReady(sessionId, activeTier);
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
                bridgeReceiver.OnOpenSession -= HandleOpenSession;
                bridgeReceiver.OnQualityLevelChanged -= HandleQualityChanged;
                bridgeReceiver.OnDayPhaseChanged -= HandleDayPhaseChanged;
                bridgeReceiver.OnCameraSensitivityChanged -= HandleSensitivityCommand;
                bridgeReceiver.OnStartBenchmarkRequested -= HandleStartBenchmark;
                bridgeReceiver.OnCancelBenchmarkRequested -= HandleCancelBenchmark;
                bridgeReceiver.OnAdaptiveQualityChanged -= HandleAdaptiveQualityChanged;
                bridgeReceiver.OnExitRequested -= HandleExitRequested;
            }
        }

        private void HandleOpenSession(BridgeCommandEnvelope cmd)
        {
            if (adaptiveGovernor != null)
            {
                adaptiveGovernor.Configure(
                    enabled: cmd.adaptiveQualityEnabled,
                    recommendedTier: cmd.qualityLevel,
                    targetCeilingTier: cmd.qualityLevel,
                    isLowRam: cmd.isLowRamDevice,
                    thermalStatus: cmd.thermalStatus,
                    isPowerSave: cmd.isPowerSaveMode);
            }
            else
            {
                if (qualityApplier != null) qualityApplier.ApplyTier(cmd.qualityLevel, sunLight);
                if (visualQualityController != null) visualQualityController.ApplyVisualTier(cmd.qualityLevel);
            }

            HandleDayPhaseChanged(cmd.dayPhase);
            if (touchInput != null) touchInput.SetCameraSensitivity(cmd.cameraSensitivity);

            int activeTier = adaptiveGovernor != null
                ? adaptiveGovernor.CurrentActiveTier
                : (qualityApplier != null ? qualityApplier.CurrentTier : cmd.qualityLevel);
            AndroidBridgeSender.SendReady(cmd.sessionId, activeTier);

            if (cmd.startBenchmarkOnOpen && benchmarkRunner != null)
            {
                benchmarkRunner.StartBenchmark(cmd.sessionId, cmd.qualityLevel, cmd.isLowRamDevice, cmd.thermalStatus, cmd.isPowerSaveMode);
            }
        }

        private void HandleQualityChanged(int tier)
        {
            if (adaptiveGovernor != null)
            {
                adaptiveGovernor.ApplyManualTarget(tier);
            }
            else
            {
                if (qualityApplier != null) qualityApplier.ApplyTier(tier, sunLight);
                if (visualQualityController != null) visualQualityController.ApplyVisualTier(tier);
            }
        }

        private void HandleDayPhaseChanged(string phase)
        {
            if (sunLight == null) return;
            switch (phase)
            {
                case "SUNSET":
                    sunLight.transform.rotation = Quaternion.Euler(14f, -72f, 0f);
                    sunLight.color = new Color(1.0f, 0.66f, 0.36f);
                    sunLight.intensity = 1.15f;
                    RenderSettings.fogColor = new Color(0.86f, 0.66f, 0.50f);
                    RenderSettings.ambientSkyColor = new Color(0.68f, 0.45f, 0.34f);
                    break;
                case "NIGHT":
                    sunLight.transform.rotation = Quaternion.Euler(52f, 40f, 0f);
                    sunLight.color = new Color(0.45f, 0.58f, 0.85f);
                    sunLight.intensity = 0.32f;
                    RenderSettings.fogColor = new Color(0.08f, 0.13f, 0.22f);
                    RenderSettings.ambientSkyColor = new Color(0.12f, 0.18f, 0.30f);
                    break;
                default:
                    sunLight.transform.rotation = Quaternion.Euler(46f, -40f, 0f);
                    sunLight.color = new Color(1.0f, 0.955f, 0.875f);
                    sunLight.intensity = 1.60f;
                    RenderSettings.fogColor = new Color(0.79f, 0.83f, 0.87f);
                    RenderSettings.ambientSkyColor = new Color(0.50f, 0.67f, 0.88f);
                    break;
            }
        }

        private void HandleSensitivityCommand(float value)
        {
            if (touchInput != null) touchInput.SetCameraSensitivity(value);
        }

        private void HandleStartBenchmark(BridgeCommandEnvelope cmd)
        {
            if (benchmarkRunner == null)
            {
                AndroidBridgeSender.SendError(cmd.sessionId, "BENCHMARK_UNAVAILABLE", "UnitySceneBenchmarkRunner is not wired in scene.");
                return;
            }
            benchmarkRunner.StartBenchmark(cmd.sessionId, cmd.qualityLevel, cmd.isLowRamDevice, cmd.thermalStatus, cmd.isPowerSaveMode);
        }

        private void HandleCancelBenchmark(string reason)
        {
            if (benchmarkRunner != null && benchmarkRunner.IsRunning)
            {
                benchmarkRunner.CancelBenchmark(reason);
            }
        }

        private void HandleAdaptiveQualityChanged(BridgeCommandEnvelope cmd)
        {
            if (adaptiveGovernor == null) return;
            adaptiveGovernor.Configure(
                enabled: cmd.adaptiveQualityEnabled,
                recommendedTier: adaptiveGovernor.RecommendedTier,
                targetCeilingTier: cmd.qualityLevel,
                isLowRam: cmd.isLowRamDevice,
                thermalStatus: cmd.thermalStatus,
                isPowerSave: cmd.isPowerSaveMode);
        }

        private void HandleExitRequested(string reason)
        {
            if (benchmarkRunner != null && benchmarkRunner.IsRunning)
            {
                benchmarkRunner.CancelBenchmark("host_exit");
            }
            Resources.UnloadUnusedAssets();
        }

        private void Update()
        {
            if (Input.GetKeyDown(KeyCode.Escape))
            {
                HandleBackAction();
                return;
            }

            if (benchmarkRunner != null && benchmarkRunner.IsRunning) return;

            EmitPeriodicPerfMetrics();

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

        private void EmitPeriodicPerfMetrics()
        {
            float dtMs = Time.unscaledDeltaTime * 1000f;
            if (dtMs <= 0.1f || dtMs >= 500f) return;

            _perfTimer += Time.unscaledDeltaTime;
            _perfAccumMs += dtMs;
            _perfFrames++;
            if (_perfTimer < 1.5f || _perfFrames <= 0) return;

            float avgMs = _perfAccumMs / _perfFrames;
            float fps = avgMs > 0.01f ? 1000f / avgMs : 0f;
            float usedMb = (float)(Profiler.GetTotalAllocatedMemoryLong() / (1024.0 * 1024.0));
            int activeTier = adaptiveGovernor != null
                ? adaptiveGovernor.CurrentActiveTier
                : (qualityApplier != null ? qualityApplier.CurrentTier : 6);
            string sessionId = bridgeReceiver != null ? bridgeReceiver.ActiveSessionId : "";
            AndroidBridgeSender.SendPerfMetrics(sessionId, activeTier, fps, avgMs, usedMb);
            _perfTimer = 0f;
            _perfAccumMs = 0f;
            _perfFrames = 0;
        }

        private void LateUpdate()
        {
            if (cameraController != null && (benchmarkRunner == null || !benchmarkRunner.IsRunning))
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
        /// Back-navigation priority: (1) cancel benchmark -> (2) close open panel -> (3) exit vehicle -> (4) return to host.
        /// </summary>
        public void HandleBackAction()
        {
            if (benchmarkRunner != null && benchmarkRunner.IsRunning)
            {
                benchmarkRunner.CancelBenchmark("android_back_press");
                return;
            }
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
