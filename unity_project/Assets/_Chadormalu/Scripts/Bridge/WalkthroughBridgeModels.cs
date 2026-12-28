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
    }
}
