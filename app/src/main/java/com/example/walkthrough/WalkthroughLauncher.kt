package com.example.walkthrough

import android.content.Context
import android.content.Intent
import com.example.walkthrough.bridge.BridgeCommandEnvelope
import com.example.walkthrough.bridge.BridgeCommandType
import com.example.walkthrough.bridge.UnityAvailabilityReport
import com.example.walkthrough.bridge.UnityRuntimeBridge
import com.example.walkthrough.bridge.UnityWalkthroughActivity
import com.example.walkthrough.bridge.WalkthroughBridgeCodec
import com.example.walkthrough.bridge.WalkthroughBridgeProtocol
import java.util.UUID

sealed interface WalkthroughLaunchResult {
  data class Launched(val sessionId: String, val availability: UnityAvailabilityReport) : WalkthroughLaunchResult
  data class Failed(val reason: String) : WalkthroughLaunchResult
}

interface WalkthroughLauncher {
  fun checkUnityAvailability(): UnityAvailabilityReport
  fun buildUnityPocIntent(
    context: Context,
    worldId: String = "poc_solar_industrial",
    qualityLevel: Int = 7,
    dayPhase: String = "DAY",
    language: String = "fa",
    isDarkTheme: Boolean = true,
    isLowRamDevice: Boolean = false,
    thermalStatus: Int = -1,
    adaptiveQualityEnabled: Boolean = true,
    isPowerSaveMode: Boolean = false,
    startBenchmarkOnOpen: Boolean = false,
  ): Intent
}

/**
 * Isolated entry point used by existing Kotlin screens to launch the Unity PoC activity
 * without coupling app business logic or navigation directly to Unity internals.
 */
object DefaultWalkthroughLauncher : WalkthroughLauncher {
  override fun checkUnityAvailability(): UnityAvailabilityReport = UnityRuntimeBridge.checkAvailability()

  override fun buildUnityPocIntent(
    context: Context,
    worldId: String,
    qualityLevel: Int,
    dayPhase: String,
    language: String,
    isDarkTheme: Boolean,
    isLowRamDevice: Boolean,
    thermalStatus: Int,
    adaptiveQualityEnabled: Boolean,
    isPowerSaveMode: Boolean,
    startBenchmarkOnOpen: Boolean,
  ): Intent {
    val sessionId = UUID.randomUUID().toString()
    val initCmd =
      BridgeCommandEnvelope(
        type = BridgeCommandType.OPEN_SESSION.wireName,
        sessionId = sessionId,
        worldId = worldId,
        qualityLevel = qualityLevel.coerceIn(1, 10),
        dayPhase = dayPhase,
        language = language,
        isDarkTheme = isDarkTheme,
        isLowRamDevice = isLowRamDevice,
        thermalStatus = thermalStatus,
        adaptiveQualityEnabled = adaptiveQualityEnabled,
        isPowerSaveMode = isPowerSaveMode,
        startBenchmarkOnOpen = startBenchmarkOnOpen,
      )
    return Intent(context, UnityWalkthroughActivity::class.java).apply {
      putExtra(
        WalkthroughBridgeProtocol.EXTRA_INIT_COMMAND_JSON,
        WalkthroughBridgeCodec.encodeCommand(initCmd),
      )
    }
  }
}
