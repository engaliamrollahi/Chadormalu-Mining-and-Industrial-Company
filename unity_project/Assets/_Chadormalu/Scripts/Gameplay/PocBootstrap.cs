using Chadormalu.Bridge;
using Chadormalu.Graphics;
using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Root scene bootstrap wiring the Android bridge, 10-tier URP quality applier,
    /// PoC 3D scene builder, back-navigation handling, and periodic perf telemetry.
    /// </summary>
    public class PocBootstrap : MonoBehaviour
    {
        public AndroidBridgeReceiver bridgeReceiver;
        public QualityTierApplier qualityApplier;
        public PocSceneBuilder sceneBuilder;

        private float _perfTimer;
        private int _perfFrames;
        private float _perfAccumMs;

        [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
        private static void EnsureBootstrapExists()
        {
            if (FindFirstObjectByType<PocBootstrap>() != null) return;
            var go = GameObject.Find(BridgeProtocol.BridgeGameObjectName) ?? new GameObject(BridgeProtocol.BridgeGameObjectName);
            if (go.GetComponent<AndroidBridgeReceiver>() == null) go.AddComponent<AndroidBridgeReceiver>();
            if (go.GetComponent<QualityTierApplier>() == null) go.AddComponent<QualityTierApplier>();
            if (go.GetComponent<PocSceneBuilder>() == null) go.AddComponent<PocSceneBuilder>();
            go.AddComponent<PocBootstrap>();
        }

        private void Awake()
        {
            if (bridgeReceiver == null) bridgeReceiver = GetComponent<AndroidBridgeReceiver>() ?? gameObject.AddComponent<AndroidBridgeReceiver>();
            if (qualityApplier == null) qualityApplier = GetComponent<QualityTierApplier>() ?? gameObject.AddComponent<QualityTierApplier>();
            if (sceneBuilder == null) sceneBuilder = GetComponent<PocSceneBuilder>() ?? gameObject.AddComponent<PocSceneBuilder>();

            bridgeReceiver.OnOpenSession += HandleOpenSession;
            bridgeReceiver.OnQualityLevelChanged += HandleQualityChanged;
            bridgeReceiver.OnDayPhaseChanged += HandleDayPhaseChanged;
            bridgeReceiver.OnExitRequested += HandleExitRequested;
        }

        private void Start()
        {
            try
            {
                sceneBuilder.BuildIfNeeded();
                qualityApplier.ApplyTier(7, sceneBuilder.SunLight);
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
                bridgeReceiver.RequestHostBack("android_back_key");
            }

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
            qualityApplier.ApplyTier(cmd.qualityLevel, sceneBuilder.SunLight);
            HandleDayPhaseChanged(cmd.dayPhase);
            AndroidBridgeSender.SendReady(cmd.sessionId, qualityApplier.CurrentTier);
        }

        private void HandleQualityChanged(int tier)
        {
            qualityApplier.ApplyTier(tier, sceneBuilder.SunLight);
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
            Resources.UnloadUnusedAssets();
        }

        private void OnGUI()
        {
            GUI.color = new Color(0.04f, 0.11f, 0.18f, 0.78f);
            if (GUI.Button(new Rect(20f, 20f, 118f, 48f), "Back to App"))
            {
                bridgeReceiver.RequestHostBack("hud_back_button");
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
                bridgeReceiver.OnExitRequested -= HandleExitRequested;
            }
        }
    }
}
