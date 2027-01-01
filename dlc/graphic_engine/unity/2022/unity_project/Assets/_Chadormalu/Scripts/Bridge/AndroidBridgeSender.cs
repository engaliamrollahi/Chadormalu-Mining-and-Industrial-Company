using System;
using UnityEngine;

namespace Chadormalu.Bridge
{
    /// <summary>
    /// Sends structured JSON v1 events from Unity back to the Kotlin Android host.
    /// Safely logs instead of throwing when run in Unity Editor or without the Android host class.
    /// </summary>
    public static class AndroidBridgeSender
    {
        public static void Send(BridgeEventEnvelope evt)
        {
            if (evt == null) return;
            if (evt.schemaVersion <= 0) evt.schemaVersion = BridgeProtocol.SchemaVersion;
            if (string.IsNullOrEmpty(evt.unityVersion)) evt.unityVersion = Application.unityVersion;

            string json = JsonUtility.ToJson(evt);
#if UNITY_ANDROID && !UNITY_EDITOR
            try
            {
                using (var callbackClass = new AndroidJavaClass(BridgeProtocol.AndroidCallbackClassName))
                {
                    callbackClass.CallStatic(BridgeProtocol.AndroidCallbackMethodName, json);
                }
            }
            catch (Exception ex)
            {
                Debug.LogWarning($"[ChadormaluBridge] Failed to invoke Android callback: {ex.Message} | payload={json}");
            }
#else
            Debug.Log($"[ChadormaluBridge:EditorSend] {json}");
#endif
        }

        public static void SendReady(string sessionId, int activeQualityLevel)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_READY",
                sessionId = sessionId,
                graphicsApi = SystemInfo.graphicsDeviceType.ToString(),
                gpuName = SystemInfo.graphicsDeviceName,
                activeQualityLevel = activeQualityLevel,
                usedMemoryMb = (float)(UnityEngine.Profiling.Profiler.GetTotalAllocatedMemoryLong() / (1024.0 * 1024.0))
            });
        }

        public static void SendBackRequested(string sessionId, string reason = "user_back")
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_BACK_REQUESTED",
                sessionId = sessionId,
                reason = reason
            });
        }

        public static void SendExitComplete(string sessionId, string reason = "host_exit")
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_EXIT_COMPLETE",
                sessionId = sessionId,
                reason = reason
            });
        }

        public static void SendPerfMetrics(string sessionId, int qualityLevel, float avgFps, float frameTimeMs, float usedMemoryMb)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_PERF_METRICS",
                sessionId = sessionId,
                activeQualityLevel = qualityLevel,
                avgFps = avgFps,
                frameTimeMs = frameTimeMs,
                usedMemoryMb = usedMemoryMb,
                graphicsApi = SystemInfo.graphicsDeviceType.ToString(),
                gpuName = SystemInfo.graphicsDeviceName
            });
        }

        public static void SendError(string sessionId, string code, string message)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_ERROR",
                sessionId = sessionId,
                errorCode = code,
                message = message
            });
        }

        public static void SendEquipmentInteraction(
            string sessionId,
            string equipmentId,
            string equipmentType,
            string equipmentName,
            string actionId,
            bool isFictionalDemoData,
            string telemetrySummary)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_EQUIPMENT_INTERACTION",
                sessionId = sessionId,
                equipmentId = equipmentId ?? "",
                equipmentType = equipmentType ?? "",
                equipmentName = equipmentName ?? "",
                actionId = actionId ?? "",
                isFictionalDemoData = isFictionalDemoData,
                telemetrySummary = telemetrySummary ?? ""
            });
        }

        public static void SendVehicleState(string sessionId, bool inVehicle, float speedMps, bool hasRiggedWheels)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_VEHICLE_STATE",
                sessionId = sessionId,
                inVehicle = inVehicle,
                vehicleSpeedMps = speedMps,
                hasRiggedWheels = hasRiggedWheels
            });
        }

        public static void SendBenchmarkProgress(string sessionId, float progress, string phase, float liveFps)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_BENCHMARK_PROGRESS",
                sessionId = sessionId,
                benchmarkProgress = Mathf.Clamp01(progress),
                benchmarkPhase = phase ?? "",
                liveFps = liveFps,
                benchmarkSource = "UNITY_SCENE"
            });
        }

        public static void SendAdaptiveTierChanged(string sessionId, int activeTier, int recommendedTier, string reason)
        {
            Send(new BridgeEventEnvelope
            {
                type = "ON_ADAPTIVE_TIER_CHANGED",
                sessionId = sessionId,
                activeQualityLevel = Mathf.Clamp(activeTier, 1, 10),
                recommendedQualityLevel = Mathf.Clamp(recommendedTier, 1, 10),
                reason = reason ?? ""
            });
        }
    }
}
