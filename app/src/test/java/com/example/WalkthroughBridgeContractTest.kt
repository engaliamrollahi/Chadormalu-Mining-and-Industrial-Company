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
}
