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
        public event Action<string> OnExitRequested;

        public string ActiveSessionId { get; private set; } = "";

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
            Time.timeScale = pauseStatus ? 0f : 1f;
        }

        private void OnLowMemory()
        {
            Resources.UnloadUnusedAssets();
            GC.Collect();
            AndroidBridgeSender.SendError(ActiveSessionId, "LOW_MEMORY_TRIM", "Released unused Unity assets on Android low-memory signal.");
        }
    }
}
