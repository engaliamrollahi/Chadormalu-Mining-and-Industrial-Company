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
  REQUEST_EXIT("REQUEST_EXIT"),
}

enum class BridgeEventType(val wireName: String) {
  ON_READY("ON_READY"),
  ON_BACK_REQUESTED("ON_BACK_REQUESTED"),
  ON_ERROR("ON_ERROR"),
  ON_PERF_METRICS("ON_PERF_METRICS"),
  ON_EXIT_COMPLETE("ON_EXIT_COMPLETE"),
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
)

object WalkthroughBridgeCodec {
  fun encodeCommand(command: BridgeCommandEnvelope): String =
    WalkthroughBridgeProtocol.json.encodeToString(
      command.copy(
        schemaVersion = WalkthroughBridgeProtocol.SCHEMA_VERSION,
        qualityLevel = command.qualityLevel.coerceIn(1, 10),
      ),
    )

  fun decodeCommand(rawJson: String): Result<BridgeCommandEnvelope> =
    runCatching {
      require(rawJson.isNotBlank()) { "Bridge command JSON is empty." }
      val parsed = WalkthroughBridgeProtocol.json.decodeFromString<BridgeCommandEnvelope>(rawJson)
      require(parsed.schemaVersion == WalkthroughBridgeProtocol.SCHEMA_VERSION) {
        "Unsupported command schemaVersion=${parsed.schemaVersion} (expected ${WalkthroughBridgeProtocol.SCHEMA_VERSION})."
      }
      parsed.copy(qualityLevel = parsed.qualityLevel.coerceIn(1, 10))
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
