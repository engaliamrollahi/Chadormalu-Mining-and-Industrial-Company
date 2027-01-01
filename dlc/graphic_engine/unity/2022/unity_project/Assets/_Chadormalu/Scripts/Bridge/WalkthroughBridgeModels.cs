using System;

namespace Chadormalu.Bridge
{
    /// <summary>
    /// Versioned JSON v1 contract mirroring Android's WalkthroughBridgeModels.kt.
    /// Transport:
    /// - Android -> Unity: UnityPlayer.UnitySendMessage("AndroidBridge", "ReceiveCommand", json)
    /// - Unity -> Android: com.example.walkthrough.bridge.UnityBridgeCallback.onUnityEvent(json)
    /// </summary>
    public static class BridgeProtocol
    {
        public const int SchemaVersion = 1;
        public const string BridgeGameObjectName = "AndroidBridge";
        public const string AndroidCallbackClassName = "com.example.walkthrough.bridge.UnityBridgeCallback";
        public const string AndroidCallbackMethodName = "onUnityEvent";
    }

    [Serializable]
    public class BridgeCommandEnvelope
    {
        public int schemaVersion = BridgeProtocol.SchemaVersion;
        public string type = "";
        public string sessionId = "";
        public string worldId = "poc_solar_industrial";
        public int qualityLevel = 7;
        public string dayPhase = "DAY";
        public string language = "fa";
        public bool isDarkTheme = true;
        public bool isLowRamDevice = false;
        public int thermalStatus = -1;
        public string reason = "";
        public float cameraSensitivity = 1.0f;
        // v75.0 adaptive quality & benchmark fields (optional, schemaVersion remains 1)
        public bool adaptiveQualityEnabled = true;
        public bool isPowerSaveMode = false;
        public bool startBenchmarkOnOpen = false;
    }

    [Serializable]
    public class BridgeEventEnvelope
    {
        public int schemaVersion = BridgeProtocol.SchemaVersion;
        public string type = "";
        public string sessionId = "";
        public string unityVersion = "";
        public string graphicsApi = "";
        public string gpuName = "";
        public int activeQualityLevel = 7;
        public float avgFps = 0f;
        public float frameTimeMs = 0f;
        public float usedMemoryMb = 0f;
        public string errorCode = "";
        public string message = "";
        public string reason = "";

        // v73.0 equipment interaction & vehicle state fields (optional, schemaVersion remains 1)
        public string equipmentId = "";
        public string equipmentType = "";
        public string equipmentName = "";
        public string actionId = "";
        public bool isFictionalDemoData = true;
        public string telemetrySummary = "";
        public bool inVehicle = false;
        public float vehicleSpeedMps = 0f;
        public bool hasRiggedWheels = false;

        // v75.0 Unity scene benchmark & adaptive quality telemetry (optional, schemaVersion remains 1)
        public float benchmarkProgress = 0f;
        public string benchmarkPhase = "";
        public float liveFps = 0f;
        public string benchmarkSource = "";
        public int recommendedQualityLevel = 0;
        public long benchmarkDurationMs = 0L;
        public int benchmarkSampleFrames = 0;
        public float medianFrameMs = 0f;
        public float p95FrameMs = 0f;
        public float p99FrameMs = 0f;
        public float frameVarianceMs = 0f;
        public float sustainedPacingScore = 0f;
        public float cpuFrameMs = -1f;
        public string cpuTimingSource = "UNAVAILABLE";
        public float gpuFrameMs = -1f;
        public string gpuTimingSource = "UNAVAILABLE";
        public float reservedMemoryMb = 0f;
        public int systemRamMb = 0;
        public string deviceModel = "";
        public string androidVersion = "";
        public int screenWidth = 0;
        public int screenHeight = 0;
        public float refreshRateHz = 0f;
        public int thermalStatus = -1;
        public bool isPowerSaveMode = false;
        public bool cancelled = false;
        public bool failed = false;
    }
}
