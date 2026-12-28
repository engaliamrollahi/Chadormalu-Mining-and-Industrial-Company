package com.example

import com.example.walkthrough.bridge.BridgeCommandEnvelope
import com.example.walkthrough.bridge.BridgeCommandType
import com.example.walkthrough.bridge.BridgeEventEnvelope
import com.example.walkthrough.bridge.BridgeEventType
import com.example.walkthrough.bridge.UnityAvailabilityStatus
import com.example.walkthrough.bridge.UnityBridgeCallback
import com.example.walkthrough.bridge.UnityRuntimeBridge
import com.example.walkthrough.bridge.WalkthroughBridgeCodec
import com.example.walkthrough.bridge.WalkthroughBridgeProtocol
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkthroughBridgeContractTest {

  @Test
  fun commandRoundTrip_preservesFieldsAndClampsQualityTier() {
    val cmd =
      BridgeCommandEnvelope(
        type = BridgeCommandType.OPEN_SESSION.wireName,
        sessionId = "sess-123",
        worldId = "poc_solar_industrial",
        qualityLevel = 99,
        dayPhase = "SUNSET",
        language = "fa",
        isDarkTheme = true,
        isLowRamDevice = false,
        thermalStatus = 1,
      )
    val encoded = WalkthroughBridgeCodec.encodeCommand(cmd)
    val decoded = WalkthroughBridgeCodec.decodeCommand(encoded).getOrThrow()

    assertEquals(WalkthroughBridgeProtocol.SCHEMA_VERSION, decoded.schemaVersion)
    assertEquals("OPEN_SESSION", decoded.type)
    assertEquals("sess-123", decoded.sessionId)
    assertEquals(10, decoded.qualityLevel)
    assertEquals("SUNSET", decoded.dayPhase)
    assertEquals(1, decoded.thermalStatus)
  }

  @Test
  fun commandDecode_rejectsSchemaMismatchAndEmptyInput() {
    assertTrue(WalkthroughBridgeCodec.decodeCommand("").isFailure)
    assertTrue(WalkthroughBridgeCodec.decodeCommand("""{"schemaVersion":2,"type":"OPEN_SESSION"}""").isFailure)
    assertTrue(WalkthroughBridgeCodec.decodeCommand("not-json").isFailure)
  }

  @Test
  fun eventRoundTrip_supportsReadyBackErrorAndPerfMetrics() {
    val perf =
      BridgeEventEnvelope(
        type = BridgeEventType.ON_PERF_METRICS.wireName,
        sessionId = "sess-42",
        unityVersion = "6000.0.45f1",
        graphicsApi = "Vulkan",
        gpuName = "Adreno 750",
        activeQualityLevel = 7,
        avgFps = 58.5f,
        frameTimeMs = 17.1f,
        usedMemoryMb = 142.3f,
      )
    val json = WalkthroughBridgeCodec.encodeEvent(perf)
    val decoded = WalkthroughBridgeCodec.decodeEvent(json).getOrThrow()

    assertEquals("ON_PERF_METRICS", decoded.type)
    assertEquals("Vulkan", decoded.graphicsApi)
    assertEquals(58.5f, decoded.avgFps, 0.01f)
    assertEquals(7, decoded.activeQualityLevel)
  }

  @Test
  fun availabilityCheck_reportsHonestStatusWithoutFakingUnity() {
    val notBundled =
      UnityRuntimeBridge.checkAvailability(
        supportedAbis = listOf("arm64-v8a"),
        classPresenceCheck = { false },
      )
    assertEquals(UnityAvailabilityStatus.RUNTIME_NOT_BUNDLED, notBundled.status)
    assertFalse(notBundled.status.isLaunchable)

    val wrongAbi =
      UnityRuntimeBridge.checkAvailability(
        supportedAbis = listOf("x86_64"),
        classPresenceCheck = { true },
      )
    assertEquals(UnityAvailabilityStatus.UNSUPPORTED_ABI, wrongAbi.status)
    assertFalse(wrongAbi.status.isLaunchable)

    val ready =
      UnityRuntimeBridge.checkAvailability(
        supportedAbis = listOf("arm64-v8a", "armeabi-v7a"),
        classPresenceCheck = { true },
      )
    assertEquals(UnityAvailabilityStatus.AVAILABLE, ready.status)
    assertTrue(ready.status.isLaunchable)
  }

  @Test
  fun unityBridgeCallback_emitsValidEventAndDropsMalformedJson() = runBlocking {
    withTimeout(3_000L) {
      val nextEvent = async(start = CoroutineStart.UNDISPATCHED) { UnityBridgeCallback.events.first() }
      val json =
        WalkthroughBridgeCodec.encodeEvent(
          BridgeEventEnvelope(
            type = BridgeEventType.ON_BACK_REQUESTED.wireName,
            sessionId = "sess-back",
            reason = "android_back_key",
          ),
        )
      UnityBridgeCallback.onUnityEvent(json)
      val received = nextEvent.await()
      assertEquals("ON_BACK_REQUESTED", received.type)
      assertEquals("android_back_key", received.reason)

      val nextErr = async(start = CoroutineStart.UNDISPATCHED) { UnityBridgeCallback.decodeErrors.first() }
      UnityBridgeCallback.onUnityEvent("{bad_json")
      assertTrue(nextErr.await().isNotBlank())
    }
  }

  @Test
  fun equipmentInteractionAndVehicleEvents_roundTripWithDemoFlag() {
    val eqEvent =
      BridgeEventEnvelope(
        type = BridgeEventType.ON_EQUIPMENT_INTERACTION.wireName,
        sessionId = "sess-eq",
        equipmentId = "INV_Block_A",
        equipmentType = "Inverter",
        equipmentName = "InverterStation Block A",
        actionId = "inspect",
        isFictionalDemoData = true,
        telemetrySummary = "Demo AC Output: 480 kW (Fictional)",
      )
    val eqDecoded = WalkthroughBridgeCodec.decodeEvent(WalkthroughBridgeCodec.encodeEvent(eqEvent)).getOrThrow()
    assertEquals("ON_EQUIPMENT_INTERACTION", eqDecoded.type)
    assertEquals("INV_Block_A", eqDecoded.equipmentId)
    assertEquals("Inverter", eqDecoded.equipmentType)
    assertEquals("inspect", eqDecoded.actionId)
    assertTrue(eqDecoded.isFictionalDemoData)

    val vehEvent =
      BridgeEventEnvelope(
        type = BridgeEventType.ON_VEHICLE_STATE.wireName,
        sessionId = "sess-veh",
        inVehicle = true,
        vehicleSpeedMps = 6.2f,
        hasRiggedWheels = false,
      )
    val vehDecoded = WalkthroughBridgeCodec.decodeEvent(WalkthroughBridgeCodec.encodeEvent(vehEvent)).getOrThrow()
    assertEquals("ON_VEHICLE_STATE", vehDecoded.type)
    assertTrue(vehDecoded.inVehicle)
    assertEquals(6.2f, vehDecoded.vehicleSpeedMps, 0.01f)
    assertFalse(vehDecoded.hasRiggedWheels)
  }

  @Test
  fun cameraSensitivityCommand_clampsBoundsAndPreservesBackwardCompatibility() {
    val high =
      WalkthroughBridgeCodec.decodeCommand(
        WalkthroughBridgeCodec.encodeCommand(
          BridgeCommandEnvelope(
            type = BridgeCommandType.SET_CAMERA_SENSITIVITY.wireName,
            cameraSensitivity = 9.5f,
          ),
        ),
      ).getOrThrow()
    assertEquals(3.0f, high.cameraSensitivity, 0.001f)

    val low =
      WalkthroughBridgeCodec.decodeCommand(
        """{"schemaVersion":1,"type":"SET_CAMERA_SENSITIVITY","cameraSensitivity":0.01}""",
      ).getOrThrow()
    assertEquals(0.2f, low.cameraSensitivity, 0.001f)

    // v71 legacy event payload omitting v73 fields must still decode cleanly
    val legacy =
      WalkthroughBridgeCodec.decodeEvent(
        """{"schemaVersion":1,"type":"ON_READY","sessionId":"legacy-71"}""",
      ).getOrThrow()
    assertEquals("ON_READY", legacy.type)
    assertEquals("legacy-71", legacy.sessionId)
    assertTrue(legacy.isFictionalDemoData)
  }

  @Test
  fun benchmarkAndAdaptiveEvents_roundTripWithProvenanceAndDefaults() {
    val cmd = WalkthroughBridgeCodec.decodeCommand(
      WalkthroughBridgeCodec.encodeCommand(
        BridgeCommandEnvelope(
          type = BridgeCommandType.START_UNITY_BENCHMARK.wireName,
          sessionId = "bench-75",
          qualityLevel = 5,
          adaptiveQualityEnabled = true,
          isPowerSaveMode = false,
          startBenchmarkOnOpen = true,
        ),
      ),
    ).getOrThrow()
    assertEquals("START_UNITY_BENCHMARK", cmd.type)
    assertTrue(cmd.adaptiveQualityEnabled)
    assertTrue(cmd.startBenchmarkOnOpen)

    val evt = WalkthroughBridgeCodec.decodeEvent(
      WalkthroughBridgeCodec.encodeEvent(
        BridgeEventEnvelope(
          type = BridgeEventType.ON_BENCHMARK_COMPLETE.wireName,
          sessionId = "bench-75",
          benchmarkSource = "UNITY_SCENE",
          recommendedQualityLevel = 6,
          avgFps = 54.2f,
          medianFrameMs = 18.1f,
          p95FrameMs = 22.4f,
          p99FrameMs = 25.0f,
          sustainedPacingScore = 84.5f,
          cpuFrameMs = 17.5f,
          cpuTimingSource = "DIRECTLY_MEASURED",
          gpuFrameMs = -1f,
          gpuTimingSource = "UNAVAILABLE",
          refreshRateHz = 120f,
        ),
      ),
    ).getOrThrow()
    assertEquals("ON_BENCHMARK_COMPLETE", evt.type)
    assertEquals("UNITY_SCENE", evt.benchmarkSource)
    assertEquals(6, evt.recommendedQualityLevel)
    assertEquals("UNAVAILABLE", evt.gpuTimingSource)
    assertEquals(-1f, evt.gpuFrameMs, 0.01f)
  }

  @Test
  fun unity6PlayerResolution_prefersUnity6ClassAndFallsBackToLegacy() {
    val bothPresent =
      UnityRuntimeBridge.checkAvailability(
        supportedAbis = listOf("arm64-v8a"),
        classPresenceCheck = { cls ->
          cls == UnityRuntimeBridge.UNITY_6_PLAYER_CLASS || cls == UnityRuntimeBridge.LEGACY_UNITY_PLAYER_CLASS
        },
      )
    assertEquals(UnityAvailabilityStatus.AVAILABLE, bothPresent.status)
    assertEquals(UnityRuntimeBridge.UNITY_6_PLAYER_CLASS, bothPresent.detectedPlayerClass)

    val legacyOnly =
      UnityRuntimeBridge.checkAvailability(
        supportedAbis = listOf("arm64-v8a"),
        classPresenceCheck = { cls -> cls == UnityRuntimeBridge.LEGACY_UNITY_PLAYER_CLASS },
      )
    assertEquals(UnityAvailabilityStatus.AVAILABLE, legacyOnly.status)
    assertEquals(UnityRuntimeBridge.LEGACY_UNITY_PLAYER_CLASS, legacyOnly.detectedPlayerClass)
  }
}
