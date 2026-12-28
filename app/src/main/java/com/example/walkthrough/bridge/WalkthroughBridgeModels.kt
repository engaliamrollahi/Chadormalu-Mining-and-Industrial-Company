package com.example.walkthrough.bridge

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Versioned JSON v1 communication contract mirroring Unity's WalkthroughBridgeModels.cs.
 *
 * Transport:
 * - Android -> Unity: UnityPlayer.UnitySendMessage("AndroidBridge", "ReceiveCommand", json)
 * - Unity -> Android: UnityBridgeCallback.onUnityEvent(json)
 */
object WalkthroughBridgeProtocol {
  const val SCHEMA_VERSION: Int = 1
  const val UNITY_BRIDGE_OBJECT: String = "AndroidBridge"
  const val UNITY_RECEIVE_METHOD: String = "ReceiveCommand"

  const val EXTRA_INIT_COMMAND_JSON: String = "extra_unity_init_command_json"
  const val EXTRA_RESULT_REASON: String = "extra_unity_result_reason"
  const val EXTRA_RESULT_LAST_WORLD_ID: String = "extra_unity_last_world_id"
  const val EXTRA_RESULT_ERROR_MESSAGE: String = "extra_unity_error_message"
  const val EXTRA_RESULT_BENCHMARK_EVENT_JSON: String = "extra_unity_result_benchmark_event_json"
  const val EXTRA_RESULT_RUNTIME_ACTIVE_TIER: String = "extra_unity_result_runtime_active_tier"

  val json: Json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
    explicitNulls = false
  }
}

enum class BridgeCommandType(val wireName: String) {
  OPEN_SESSION("OPEN_SESSION"),
  SET_QUALITY_LEVEL("SET_QUALITY_LEVEL"),
  SET_DAY_PHASE("SET_DAY_PHASE"),
  SET_CAMERA_SENSITIVITY("SET_CAMERA_SENSITIVITY"),
  START_UNITY_BENCHMARK("START_UNITY_BENCHMARK"),
  CANCEL_UNITY_BENCHMARK("CANCEL_UNITY_BENCHMARK"),
  SET_ADAPTIVE_QUALITY("SET_ADAPTIVE_QUALITY"),
  REQUEST_EXIT("REQUEST_EXIT"),
}

enum class BridgeEventType(val wireName: String) {
  ON_READY("ON_READY"),
  ON_BACK_REQUESTED("ON_BACK_REQUESTED"),
  ON_ERROR("ON_ERROR"),
  ON_PERF_METRICS("ON_PERF_METRICS"),
  ON_EXIT_COMPLETE("ON_EXIT_COMPLETE"),
  ON_EQUIPMENT_INTERACTION("ON_EQUIPMENT_INTERACTION"),
  ON_VEHICLE_STATE("ON_VEHICLE_STATE"),
  ON_BENCHMARK_PROGRESS("ON_BENCHMARK_PROGRESS"),
  ON_BENCHMARK_COMPLETE("ON_BENCHMARK_COMPLETE"),
  ON_ADAPTIVE_TIER_CHANGED("ON_ADAPTIVE_TIER_CHANGED"),
}

@Serializable
data class BridgeCommandEnvelope(
  val schemaVersion: Int = WalkthroughBridgeProtocol.SCHEMA_VERSION,
  val type: String,
  val sessionId: String = "",
  val worldId: String = "poc_solar_industrial",
  val qualityLevel: Int = 7,
  val dayPhase: String = "DAY",
  val language: String = "fa",
  val isDarkTheme: Boolean = true,
  val isLowRamDevice: Boolean = false,
  val thermalStatus: Int = -1,
  val reason: String = "",
  val cameraSensitivity: Float = 1.0f,
  val adaptiveQualityEnabled: Boolean = true,
  val isPowerSaveMode: Boolean = false,
  val startBenchmarkOnOpen: Boolean = false,
)

@Serializable
data class BridgeEventEnvelope(
  val schemaVersion: Int = WalkthroughBridgeProtocol.SCHEMA_VERSION,
  val type: String,
  val sessionId: String = "",
  val unityVersion: String = "",
  val graphicsApi: String = "",
  val gpuName: String = "",
  val activeQualityLevel: Int = 7,
  val avgFps: Float = 0f,
  val frameTimeMs: Float = 0f,
  val usedMemoryMb: Float = 0f,
  val errorCode: String = "",
  val message: String = "",
  val reason: String = "",
  val equipmentId: String = "",
  val equipmentType: String = "",
  val equipmentName: String = "",
  val actionId: String = "",
  val isFictionalDemoData: Boolean = true,
  val telemetrySummary: String = "",
  val inVehicle: Boolean = false,
  val vehicleSpeedMps: Float = 0f,
  val hasRiggedWheels: Boolean = false,
  val benchmarkProgress: Float = 0f,
  val benchmarkPhase: String = "",
  val liveFps: Float = 0f,
  val benchmarkSource: String = "",
  val recommendedQualityLevel: Int = 0,
  val benchmarkDurationMs: Long = 0L,
  val benchmarkSampleFrames: Int = 0,
  val medianFrameMs: Float = 0f,
  val p95FrameMs: Float = 0f,
  val p99FrameMs: Float = 0f,
  val frameVarianceMs: Float = 0f,
  val sustainedPacingScore: Float = 0f,
  val cpuFrameMs: Float = -1f,
  val cpuTimingSource: String = "UNAVAILABLE",
  val gpuFrameMs: Float = -1f,
  val gpuTimingSource: String = "UNAVAILABLE",
  val reservedMemoryMb: Float = 0f,
  val systemRamMb: Int = 0,
  val deviceModel: String = "",
  val androidVersion: String = "",
  val screenWidth: Int = 0,
  val screenHeight: Int = 0,
  val refreshRateHz: Float = 0f,
  val thermalStatus: Int = -1,
  val isPowerSaveMode: Boolean = false,
  val cancelled: Boolean = false,
  val failed: Boolean = false,
)

object WalkthroughBridgeCodec {
  fun encodeCommand(command: BridgeCommandEnvelope): String =
    WalkthroughBridgeProtocol.json.encodeToString(
      command.copy(
        schemaVersion = WalkthroughBridgeProtocol.SCHEMA_VERSION,
        qualityLevel = command.qualityLevel.coerceIn(1, 10),
        cameraSensitivity = command.cameraSensitivity.coerceIn(0.2f, 3.0f),
      ),
    )

  fun decodeCommand(rawJson: String): Result<BridgeCommandEnvelope> =
    runCatching {
      require(rawJson.isNotBlank()) { "Bridge command JSON is empty." }
      val parsed = WalkthroughBridgeProtocol.json.decodeFromString<BridgeCommandEnvelope>(rawJson)
      require(parsed.schemaVersion == WalkthroughBridgeProtocol.SCHEMA_VERSION) {
        "Unsupported command schemaVersion=${parsed.schemaVersion} (expected ${WalkthroughBridgeProtocol.SCHEMA_VERSION})."
      }
      parsed.copy(
        qualityLevel = parsed.qualityLevel.coerceIn(1, 10),
        cameraSensitivity = parsed.cameraSensitivity.coerceIn(0.2f, 3.0f),
      )
    }

  fun encodeEvent(event: BridgeEventEnvelope): String =
    WalkthroughBridgeProtocol.json.encodeToString(
      event.copy(
        schemaVersion = WalkthroughBridgeProtocol.SCHEMA_VERSION,
        activeQualityLevel = event.activeQualityLevel.coerceIn(1, 10),
      ),
    )

  fun decodeEvent(rawJson: String): Result<BridgeEventEnvelope> =
    runCatching {
      require(rawJson.isNotBlank()) { "Bridge event JSON is empty." }
      val parsed = WalkthroughBridgeProtocol.json.decodeFromString<BridgeEventEnvelope>(rawJson)
      require(parsed.schemaVersion == WalkthroughBridgeProtocol.SCHEMA_VERSION) {
        "Unsupported event schemaVersion=${parsed.schemaVersion} (expected ${WalkthroughBridgeProtocol.SCHEMA_VERSION})."
      }
      parsed
    }
}
