using Chadormalu.Bridge;
using Chadormalu.Graphics;
using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Root scene bootstrap wiring the Android bridge, 10-tier URP quality applier,
    /// adaptive quality governor, real Unity scene benchmark runner, PoC 3D scene builder,
    /// back-navigation handling, and periodic perf telemetry.
    /// </summary>
    public class PocBootstrap : MonoBehaviour
    {
        public AndroidBridgeReceiver bridgeReceiver;
        public QualityTierApplier qualityApplier;
        public SolarPlantVisualQualityController visualQualityController;
        public AdaptiveQualityGovernor adaptiveGovernor;
        public UnitySceneBenchmarkRunner benchmarkRunner;
        public PocSceneBuilder sceneBuilder;

        private float _perfTimer;
        private int _perfFrames;
        private float _perfAccumMs;

        private static T FindOne<T>() where T : Object
        {
#if UNITY_2022_2_OR_NEWER
            return FindFirstObjectByType<T>();
#else
            return FindObjectOfType<T>();
#endif
        }

        [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
        private static void EnsureBootstrapExists()
        {
            // Never auto-inject the legacy minimal PoC scene when the production solar plant scene is loaded.
            if (FindOne<SolarPlantGameplayBootstrap>() != null) return;
            var activeScene = UnityEngine.SceneManagement.SceneManager.GetActiveScene();
            if (activeScene.name.Contains("SolarPlant")) return;
            if (FindOne<PocBootstrap>() != null) return;
            var go = GameObject.Find(BridgeProtocol.BridgeGameObjectName) ?? new GameObject(BridgeProtocol.BridgeGameObjectName);
            if (go.GetComponent<AndroidBridgeReceiver>() == null) go.AddComponent<AndroidBridgeReceiver>();
            if (go.GetComponent<QualityTierApplier>() == null) go.AddComponent<QualityTierApplier>();
            if (go.GetComponent<AdaptiveQualityGovernor>() == null) go.AddComponent<AdaptiveQualityGovernor>();
            if (go.GetComponent<UnitySceneBenchmarkRunner>() == null) go.AddComponent<UnitySceneBenchmarkRunner>();
            if (go.GetComponent<PocSceneBuilder>() == null) go.AddComponent<PocSceneBuilder>();
            go.AddComponent<PocBootstrap>();
        }

        private void Awake()
        {
            if (bridgeReceiver == null) bridgeReceiver = GetComponent<AndroidBridgeReceiver>() ?? gameObject.AddComponent<AndroidBridgeReceiver>();
            if (qualityApplier == null) qualityApplier = GetComponent<QualityTierApplier>() ?? gameObject.AddComponent<QualityTierApplier>();
            if (visualQualityController == null) visualQualityController = FindOne<SolarPlantVisualQualityController>();
            if (adaptiveGovernor == null) adaptiveGovernor = GetComponent<AdaptiveQualityGovernor>() ?? gameObject.AddComponent<AdaptiveQualityGovernor>();
            if (benchmarkRunner == null) benchmarkRunner = GetComponent<UnitySceneBenchmarkRunner>() ?? gameObject.AddComponent<UnitySceneBenchmarkRunner>();
            if (sceneBuilder == null) sceneBuilder = GetComponent<PocSceneBuilder>() ?? gameObject.AddComponent<PocSceneBuilder>();

            adaptiveGovernor.qualityApplier = qualityApplier;
            adaptiveGovernor.visualQualityController = visualQualityController;
            adaptiveGovernor.bridgeReceiver = bridgeReceiver;

            benchmarkRunner.adaptiveGovernor = adaptiveGovernor;
            benchmarkRunner.qualityApplier = qualityApplier;
            benchmarkRunner.visualQualityController = visualQualityController;
            benchmarkRunner.bridgeReceiver = bridgeReceiver;

            bridgeReceiver.OnOpenSession += HandleOpenSession;
            bridgeReceiver.OnQualityLevelChanged += HandleQualityChanged;
            bridgeReceiver.OnDayPhaseChanged += HandleDayPhaseChanged;
            bridgeReceiver.OnStartBenchmarkRequested += HandleStartBenchmark;
            bridgeReceiver.OnCancelBenchmarkRequested += HandleCancelBenchmark;
            bridgeReceiver.OnAdaptiveQualityChanged += HandleAdaptiveQualityChanged;
            bridgeReceiver.OnExitRequested += HandleExitRequested;
        }

        private void Start()
        {
            try
            {
                sceneBuilder.BuildIfNeeded();
                adaptiveGovernor.sunLight = sceneBuilder.SunLight;
                if (visualQualityController != null)
                {
                    visualQualityController.sunLight = sceneBuilder.SunLight;
                    if (visualQualityController.mainCamera == null) visualQualityController.mainCamera = Camera.main;
                }
                if (benchmarkRunner.benchmarkCamera == null) benchmarkRunner.benchmarkCamera = Camera.main;

                qualityApplier.ApplyTier(7, sceneBuilder.SunLight);
                if (visualQualityController != null) visualQualityController.ApplyVisualTier(7);
                AndroidBridgeSender.SendReady(bridgeReceiver.ActiveSessionId, qualityApplier.CurrentTier);
            }
            catch (System.Exception ex)
            {
                AndroidBridgeSender.SendError(bridgeReceiver.ActiveSessionId, "POC_SCENE_INIT_FAILED", ex.Message);
            }
        }

        private void Update()
        {
            if (Input.GetKeyDown(KeyCode.Escape))
            {
                if (benchmarkRunner.IsRunning)
                {
                    benchmarkRunner.CancelBenchmark("android_back_key");
                }
                else
                {
                    bridgeReceiver.RequestHostBack("android_back_key");
                }
            }

            if (benchmarkRunner.IsRunning) return;

            float dtMs = Time.unscaledDeltaTime * 1000f;
            if (dtMs > 0.1f && dtMs < 500f)
            {
                _perfTimer += Time.unscaledDeltaTime;
                _perfAccumMs += dtMs;
                _perfFrames++;
                if (_perfTimer >= 1.5f && _perfFrames > 0)
                {
                    float avgMs = _perfAccumMs / _perfFrames;
                    float fps = avgMs > 0.01f ? 1000f / avgMs : 0f;
                    float usedMb = (float)(UnityEngine.Profiling.Profiler.GetTotalAllocatedMemoryLong() / (1024.0 * 1024.0));
                    AndroidBridgeSender.SendPerfMetrics(
                        bridgeReceiver.ActiveSessionId,
                        qualityApplier.CurrentTier,
                        fps,
                        avgMs,
                        usedMb
                    );
                    _perfTimer = 0f;
                    _perfAccumMs = 0f;
                    _perfFrames = 0;
                }
            }
        }

        private void HandleOpenSession(BridgeCommandEnvelope cmd)
        {
            adaptiveGovernor.Configure(
                enabled: cmd.adaptiveQualityEnabled,
                recommendedTier: cmd.qualityLevel,
                targetCeilingTier: cmd.qualityLevel,
                isLowRam: cmd.isLowRamDevice,
                thermalStatus: cmd.thermalStatus,
                isPowerSave: cmd.isPowerSaveMode);
            HandleDayPhaseChanged(cmd.dayPhase);
            AndroidBridgeSender.SendReady(cmd.sessionId, adaptiveGovernor.CurrentActiveTier);

            if (cmd.startBenchmarkOnOpen)
            {
                benchmarkRunner.StartBenchmark(cmd.sessionId, cmd.qualityLevel, cmd.isLowRamDevice, cmd.thermalStatus, cmd.isPowerSaveMode);
            }
        }

        private void HandleQualityChanged(int tier)
        {
            adaptiveGovernor.ApplyManualTarget(tier);
        }

        private void HandleStartBenchmark(BridgeCommandEnvelope cmd)
        {
            benchmarkRunner.StartBenchmark(
                cmd.sessionId,
                cmd.qualityLevel,
                cmd.isLowRamDevice,
                cmd.thermalStatus,
                cmd.isPowerSaveMode);
        }

        private void HandleCancelBenchmark(string reason)
        {
            benchmarkRunner.CancelBenchmark(reason);
        }

        private void HandleAdaptiveQualityChanged(BridgeCommandEnvelope cmd)
        {
            adaptiveGovernor.Configure(
                enabled: cmd.adaptiveQualityEnabled,
                recommendedTier: adaptiveGovernor.RecommendedTier,
                targetCeilingTier: cmd.qualityLevel,
                isLowRam: cmd.isLowRamDevice,
                thermalStatus: cmd.thermalStatus,
                isPowerSave: cmd.isPowerSaveMode);
        }

        private void HandleDayPhaseChanged(string phase)
        {
            if (sceneBuilder.SunLight == null) return;
            switch (phase)
            {
                case "SUNSET":
                    sceneBuilder.SunLight.transform.rotation = Quaternion.Euler(14f, -72f, 0f);
                    sceneBuilder.SunLight.color = new Color(1.0f, 0.66f, 0.36f);
                    sceneBuilder.SunLight.intensity = 1.05f;
                    break;
                case "NIGHT":
                    sceneBuilder.SunLight.transform.rotation = Quaternion.Euler(52f, 40f, 0f);
                    sceneBuilder.SunLight.color = new Color(0.45f, 0.58f, 0.85f);
                    sceneBuilder.SunLight.intensity = 0.32f;
                    break;
                default:
                    sceneBuilder.SunLight.transform.rotation = Quaternion.Euler(46f, -38f, 0f);
                    sceneBuilder.SunLight.color = new Color(1.0f, 0.96f, 0.88f);
                    sceneBuilder.SunLight.intensity = 1.45f;
                    break;
            }
        }

        private void HandleExitRequested(string reason)
        {
            if (benchmarkRunner.IsRunning) benchmarkRunner.CancelBenchmark("host_exit");
            Resources.UnloadUnusedAssets();
        }

        private void OnGUI()
        {
            GUI.color = new Color(0.04f, 0.11f, 0.18f, 0.78f);
            if (GUI.Button(new Rect(20f, 20f, 118f, 48f), benchmarkRunner.IsRunning ? "Cancel Bench" : "Back to App"))
            {
                if (benchmarkRunner.IsRunning) benchmarkRunner.CancelBenchmark("hud_cancel_button");
                else bridgeReceiver.RequestHostBack("hud_back_button");
            }
            GUI.color = Color.white;
        }

        private void OnDestroy()
        {
            if (bridgeReceiver != null)
            {
                bridgeReceiver.OnOpenSession -= HandleOpenSession;
                bridgeReceiver.OnQualityLevelChanged -= HandleQualityChanged;
                bridgeReceiver.OnDayPhaseChanged -= HandleDayPhaseChanged;
                bridgeReceiver.OnStartBenchmarkRequested -= HandleStartBenchmark;
                bridgeReceiver.OnCancelBenchmarkRequested -= HandleCancelBenchmark;
                bridgeReceiver.OnAdaptiveQualityChanged -= HandleAdaptiveQualityChanged;
                bridgeReceiver.OnExitRequested -= HandleExitRequested;
            }
        }
    }
}
