package com.example.walkthrough.bridge

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Isolated host Activity for the Unity 6 LTS URP 3D PoC module (`android:process=":unity"`).
 *
 * - When `:unityLibrary` is linked, mounts the genuine `UnityPlayer` view, forwards
 *   all Android lifecycle events (`onResume`/`onPause`/`onStop`/`onDestroy`/`onLowMemory`/
 *   `onConfigurationChanged`/`onWindowFocusChanged`), sends the versioned v1 `OPEN_SESSION`
 *   command, and returns cleanly on back navigation or `ON_EXIT_COMPLETE`.
 * - When `:unityLibrary` is NOT yet bundled (e.g., builds made without Unity Editor/NDK/CMake),
 *   displays an honest diagnostic screen rather than faking a Unity scene.
 */
class UnityWalkthroughActivity : ComponentActivity() {

  private var unityPlayer: Any? = null
  private var initCommand: BridgeCommandEnvelope? = null
  private var sessionFinished = false
  private var isUnityPaused = false
  private var lastInteractedEquipmentId: String = ""
  private var lastBenchmarkEventJson: String? = null
  private var lastAdaptiveActiveTier: Int = -1

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    initCommand =
      intent?.getStringExtra(WalkthroughBridgeProtocol.EXTRA_INIT_COMMAND_JSON)
        ?.let { WalkthroughBridgeCodec.decodeCommand(it).getOrNull() }

    onBackPressedDispatcher.addCallback(
      this,
      object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
          requestGracefulExit("android_back_press")
        }
      },
    )

    val report = UnityRuntimeBridge.checkAvailability()
    if (report.status.isLaunchable) {
      val created = UnityRuntimeBridge.createUnityPlayer(this)
      val playerView = UnityRuntimeBridge.asAndroidView(created)
      if (created != null && playerView != null) {
        unityPlayer = created
        val root = FrameLayout(this)
        root.addView(
          playerView,
          FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT,
          ),
        )
        setContentView(root)
        observeUnityEvents()
        initCommand?.let { UnityRuntimeBridge.sendCommand(it) }
        return
      }
    }

    // Honest diagnostic status screen when :unityLibrary is absent or ABI is unsupported.
    setContent {
      MaterialTheme {
        UnityUnavailableDiagnosticScreen(
          report = report,
          initCommand = initCommand,
          onReturnToApp = { finishWithResult("runtime_unavailable", report.detailMessageEn) },
        )
      }
    }
  }

  private fun observeUnityEvents() {
    UnityBridgeCallback.events
      .onEach { event ->
        when (event.type) {
          BridgeEventType.ON_BACK_REQUESTED.wireName,
          BridgeEventType.ON_EXIT_COMPLETE.wireName,
          -> finishWithResult(event.reason.ifBlank { event.type }, null)
          BridgeEventType.ON_ERROR.wireName -> {
            if (event.errorCode == "POC_SCENE_INIT_FAILED") {
              finishWithResult("startup_error", event.message)
            }
          }
          BridgeEventType.ON_EQUIPMENT_INTERACTION.wireName -> {
            lastInteractedEquipmentId = event.equipmentId
            runCatching {
              android.util.Log.i(
                "UnityWalkthrough",
                "Equipment interaction: ${event.equipmentId} (${event.equipmentType}) action=${event.actionId} demo=${event.isFictionalDemoData}",
              )
            }
          }
          BridgeEventType.ON_VEHICLE_STATE.wireName -> {
            runCatching {
              android.util.Log.i(
                "UnityWalkthrough",
                "Vehicle state: inVehicle=${event.inVehicle} speed=${event.vehicleSpeedMps}m/s riggedWheels=${event.hasRiggedWheels}",
              )
            }
          }
          BridgeEventType.ON_BENCHMARK_COMPLETE.wireName -> {
            // Return payload via Activity result extras to avoid multi-process DataStore access from :unity.
            lastBenchmarkEventJson = WalkthroughBridgeCodec.encodeEvent(event)
          }
          BridgeEventType.ON_ADAPTIVE_TIER_CHANGED.wireName -> {
            if (event.activeQualityLevel in 1..10) {
              lastAdaptiveActiveTier = event.activeQualityLevel
            }
          }
          else -> Unit
        }
      }
      .launchIn(lifecycleScope)
  }

  private fun requestGracefulExit(reason: String) {
    if (unityPlayer != null) {
      val sent =
        UnityRuntimeBridge.sendCommand(
          BridgeCommandEnvelope(
            type = BridgeCommandType.REQUEST_EXIT.wireName,
            sessionId = initCommand?.sessionId.orEmpty(),
            reason = reason,
          ),
        )
      if (!sent) {
        finishWithResult(reason, null)
      } else {
        // Ensure back navigation always returns promptly even if Unity fails to ack
        window.decorView.postDelayed({ finishWithResult(reason, null) }, 250L)
      }
    } else {
      finishWithResult(reason, null)
    }
  }

  private fun finishWithResult(reason: String, errorMsg: String?) {
    if (sessionFinished) return
    sessionFinished = true
    val data =
      Intent().apply {
        putExtra(WalkthroughBridgeProtocol.EXTRA_RESULT_REASON, reason)
        putExtra(WalkthroughBridgeProtocol.EXTRA_RESULT_LAST_WORLD_ID, initCommand?.worldId.orEmpty())
        if (!errorMsg.isNullOrBlank()) {
          putExtra(WalkthroughBridgeProtocol.EXTRA_RESULT_ERROR_MESSAGE, errorMsg)
        }
        if (!lastBenchmarkEventJson.isNullOrBlank()) {
          putExtra(WalkthroughBridgeProtocol.EXTRA_RESULT_BENCHMARK_EVENT_JSON, lastBenchmarkEventJson)
        }
        if (lastAdaptiveActiveTier in 1..10) {
          putExtra(WalkthroughBridgeProtocol.EXTRA_RESULT_RUNTIME_ACTIVE_TIER, lastAdaptiveActiveTier)
        }
      }
    setResult(Activity.RESULT_OK, data)
    finish()
  }

  override fun onResume() {
    super.onResume()
    isUnityPaused = false
    UnityRuntimeBridge.invokeLifecycle(unityPlayer, "resume")
  }

  override fun onPause() {
    if (!isUnityPaused) {
      isUnityPaused = true
      UnityRuntimeBridge.invokeLifecycle(unityPlayer, "pause")
    }
    super.onPause()
  }

  override fun onStop() {
    if (!isUnityPaused) {
      isUnityPaused = true
      UnityRuntimeBridge.invokeLifecycle(unityPlayer, "pause")
    }
    super.onStop()
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    UnityRuntimeBridge.invokeLifecycle(unityPlayer, "windowFocusChanged", hasFocus)
  }

  override fun onConfigurationChanged(newConfig: Configuration) {
    super.onConfigurationChanged(newConfig)
    UnityRuntimeBridge.invokeLifecycle(unityPlayer, "configurationChanged", newConfig)
  }

  override fun onLowMemory() {
    super.onLowMemory()
    UnityRuntimeBridge.invokeLifecycle(unityPlayer, "lowMemory")
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_RUNNING_LOW) {
      UnityRuntimeBridge.invokeLifecycle(unityPlayer, "lowMemory")
    }
  }

  override fun onDestroy() {
    UnityRuntimeBridge.invokeLifecycle(unityPlayer, "destroy")
    unityPlayer = null
    super.onDestroy()
  }
}

@Composable
private fun UnityUnavailableDiagnosticScreen(
  report: UnityAvailabilityReport,
  initCommand: BridgeCommandEnvelope?,
  onReturnToApp: () -> Unit,
) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Surface(
      color = Color(0xFF071422),
      modifier = Modifier.fillMaxSize().testTag("unity_diagnostic_screen"),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF59E0B).copy(alpha = 0.2f),
            modifier = Modifier.size(46.dp),
          ) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "هشدار نبود ماژول Unity",
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(26.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "پروتوتایپ Unity 6 LTS (URP)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text = report.status.labelFa,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFFCD34D),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF0E2238),
          border = BorderStroke(1.dp, Color(0xFF1F4068)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
              Text("گزارش صادقانه وضعیت اجرا", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(report.detailMessageFa, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
            Text(
              text = "ABI دستگاه: ${report.supportedAbis.joinToString(", ").ifBlank { "نامشخص" }}  •  کیفیت ارسالی: ${initCommand?.qualityLevel ?: 7}/10  •  فاز نور: ${initCommand?.dayPhase ?: "DAY"}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF7DD3FC),
            )
            Text(
              text = "این صفحه عمداً هیچ صحنه OpenGL، تصویر ثابت یا وب‌سایت جعلی را به‌جای موتور Unity نمایش نمی‌دهد.",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF0B1C30),
          border = BorderStroke(1.dp, Color(0xFF0D9488).copy(alpha = 0.55f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.Build, contentDescription = null, tint = Color(0xFF2DD4BF), modifier = Modifier.size(18.dp))
              Text("مراحل ساخت واقعی در سیستم دارای Unity", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(
              text =
                "1) نصب Unity 6 LTS / 2022–2026 با Android Build Support، NDK و CMake\n" +
                  "2) باز کردن dlc/graphic_engine/unity/2026/unity_project/ تا com.unity.cloud.gltfast (6.14.1) بازیابی و 10 مدل GLB وارد شوند\n" +
                  "3) اجرای Chadormalu → 1. Assemble Production Solar Plant Scene (Strict) برای ساخت ChadormaluSolarPlant.unity\n" +
                  "4) اجرای Export Android unityLibrary و قرار دادن رندرها در renders/ همان سال",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFCBD5E1),
              lineHeight = 20.sp,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "unity -batchmode -quit -projectPath dlc/graphic_engine/unity/2026/unity_project -buildTarget Android -executeMethod Chadormalu.Editor.BuildAndroidExport.ExportUnityLibrary",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF5EEAD4),
                fontSize = 10.sp,
              )
            }
          }
        }

        Spacer(Modifier.height(6.dp))
        Button(
          onClick = onReturnToApp,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488), contentColor = Color.White),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("unity_diagnostic_return_button"),
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("بازگشت به برنامه اصلی", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
