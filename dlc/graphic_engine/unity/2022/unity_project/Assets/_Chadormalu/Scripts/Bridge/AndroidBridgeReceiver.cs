using System;
using UnityEngine;

namespace Chadormalu.Bridge
{
    /// <summary>
    /// Attached to GameObject named "AndroidBridge" so Android can call:
    /// UnityPlayer.UnitySendMessage("AndroidBridge", "ReceiveCommand", json)
    /// </summary>
    public class AndroidBridgeReceiver : MonoBehaviour
    {
        public event Action<BridgeCommandEnvelope> OnOpenSession;
        public event Action<int> OnQualityLevelChanged;
        public event Action<string> OnDayPhaseChanged;
        public event Action<float> OnCameraSensitivityChanged;
        public event Action<BridgeCommandEnvelope> OnStartBenchmarkRequested;
        public event Action<string> OnCancelBenchmarkRequested;
        public event Action<BridgeCommandEnvelope> OnAdaptiveQualityChanged;
        public event Action<string> OnExitRequested;

        public string ActiveSessionId { get; private set; } = "";
        private bool _isPaused;
        private bool _hasFocus = true;

        private void Awake()
        {
            if (gameObject.name != BridgeProtocol.BridgeGameObjectName)
            {
                gameObject.name = BridgeProtocol.BridgeGameObjectName;
            }
            DontDestroyOnLoad(gameObject);
        }

        /// <summary>
        /// Entrypoint called from Kotlin via UnitySendMessage.
        /// </summary>
        public void ReceiveCommand(string json)
        {
            if (string.IsNullOrWhiteSpace(json))
            {
                AndroidBridgeSender.SendError(ActiveSessionId, "EMPTY_COMMAND", "Received empty bridge command payload.");
                return;
            }

            BridgeCommandEnvelope cmd;
            try
            {
                cmd = JsonUtility.FromJson<BridgeCommandEnvelope>(json);
            }
            catch (Exception ex)
            {
                AndroidBridgeSender.SendError(ActiveSessionId, "INVALID_JSON", ex.Message);
                return;
            }

            if (cmd == null || cmd.schemaVersion != BridgeProtocol.SchemaVersion)
            {
                int receivedVer = cmd != null ? cmd.schemaVersion : -1;
                AndroidBridgeSender.SendError(
                    ActiveSessionId,
                    "SCHEMA_MISMATCH",
                    $"Expected schemaVersion {BridgeProtocol.SchemaVersion}, received {receivedVer}."
                );
                return;
            }

            switch (cmd.type)
            {
                case "OPEN_SESSION":
                    ActiveSessionId = cmd.sessionId ?? "";
                    OnOpenSession?.Invoke(cmd);
                    break;

                case "SET_QUALITY_LEVEL":
                    OnQualityLevelChanged?.Invoke(Mathf.Clamp(cmd.qualityLevel, 1, 10));
                    break;

                case "SET_DAY_PHASE":
                    OnDayPhaseChanged?.Invoke(string.IsNullOrEmpty(cmd.dayPhase) ? "DAY" : cmd.dayPhase);
                    break;

                case "SET_CAMERA_SENSITIVITY":
                    OnCameraSensitivityChanged?.Invoke(Mathf.Clamp(cmd.cameraSensitivity, 0.2f, 3.0f));
                    break;

                case "START_UNITY_BENCHMARK":
                    OnStartBenchmarkRequested?.Invoke(cmd);
                    break;

                case "CANCEL_UNITY_BENCHMARK":
                    OnCancelBenchmarkRequested?.Invoke(string.IsNullOrEmpty(cmd.reason) ? "cancelled_by_host" : cmd.reason);
                    break;

                case "SET_ADAPTIVE_QUALITY":
                    OnAdaptiveQualityChanged?.Invoke(cmd);
                    break;

                case "REQUEST_EXIT":
                    string reason = string.IsNullOrEmpty(cmd.reason) ? "host_request" : cmd.reason;
                    OnExitRequested?.Invoke(reason);
                    AndroidBridgeSender.SendExitComplete(ActiveSessionId, reason);
                    break;

                default:
                    AndroidBridgeSender.SendError(ActiveSessionId, "UNKNOWN_COMMAND", $"Unsupported command type: {cmd.type}");
                    break;
            }
        }

        public void RequestHostBack(string reason = "unity_back_button")
        {
            AndroidBridgeSender.SendBackRequested(ActiveSessionId, reason);
        }

        private void OnApplicationPause(bool pauseStatus)
        {
            _isPaused = pauseStatus;
            UpdateTimeScale();
        }

        private void OnApplicationFocus(bool hasFocus)
        {
            _hasFocus = hasFocus;
            UpdateTimeScale();
        }

        private void UpdateTimeScale()
        {
            Time.timeScale = (!_isPaused && _hasFocus) ? 1f : 0f;
        }

        private void OnLowMemory()
        {
            Resources.UnloadUnusedAssets();
            GC.Collect();
            AndroidBridgeSender.SendError(ActiveSessionId, "LOW_MEMORY_TRIM", "Released unused Unity assets on Android low-memory signal.");
        }
    }
}
