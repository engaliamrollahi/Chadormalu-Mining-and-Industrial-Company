package com.example.walkthrough.bridge

import android.content.Context
import android.os.Build
import android.util.Log
import android.view.View

enum class UnityAvailabilityStatus(
  val isLaunchable: Boolean,
  val labelFa: String,
  val labelEn: String,
) {
  AVAILABLE(true, "ماژول Unity متصل و آماده اجرا", "Unity runtime linked and ready"),
  RUNTIME_NOT_BUNDLED(
    false,
    "ماژول unityLibrary هنوز در این APK باندل نشده است",
    "unityLibrary module is not bundled in this APK",
  ),
  UNSUPPORTED_ABI(
    false,
    "معماری پردازنده دستگاه با خروجی ARM Unity سازگار نیست",
    "Device ABI is not supported by Unity ARM IL2CPP export",
  ),
}

data class UnityAvailabilityReport(
  val status: UnityAvailabilityStatus,
  val supportedAbis: List<String>,
  val runtimeClassPresent: Boolean,
  val detailMessageFa: String,
  val detailMessageEn: String,
  val detectedPlayerClass: String = "",
)

/**
 * Reflection-safe runtime bridge supporting BOTH Unity 6 (`UnityPlayerForActivityOrService`)
 * and legacy Unity (`UnityPlayer`) so the Kotlin host compiles cleanly before `:unityLibrary`
 * is exported and mounts the real player view immediately once linked.
 *
 * Strictly honest: never fakes Unity availability or substitutes an OpenGL/web view.
 */
object UnityRuntimeBridge {
  private const val TAG = "UnityRuntimeBridge"
  const val UNITY_6_PLAYER_CLASS = "com.unity3d.player.UnityPlayerForActivityOrService"
  const val LEGACY_UNITY_PLAYER_CLASS = "com.unity3d.player.UnityPlayer"
  private val CANDIDATE_PLAYER_CLASSES = listOf(UNITY_6_PLAYER_CLASS, LEGACY_UNITY_PLAYER_CLASS)
  private val UNITY_ARM_ABIS = setOf("arm64-v8a", "armeabi-v7a")

  fun resolvePlayerClassName(
    classPresenceCheck: (String) -> Boolean = ::isClassPresent,
  ): String? = CANDIDATE_PLAYER_CLASSES.firstOrNull(classPresenceCheck)

  fun checkAvailability(
    supportedAbis: List<String> = Build.SUPPORTED_ABIS?.toList().orEmpty(),
    classPresenceCheck: (String) -> Boolean = ::isClassPresent,
  ): UnityAvailabilityReport {
    val detectedClass = resolvePlayerClassName(classPresenceCheck)
    if (detectedClass == null) {
      return UnityAvailabilityReport(
        status = UnityAvailabilityStatus.RUNTIME_NOT_BUNDLED,
        supportedAbis = supportedAbis,
        runtimeClassPresent = false,
        detailMessageFa =
          "کلاس‌های $UNITY_6_PLAYER_CLASS یا $LEGACY_UNITY_PLAYER_CLASS در این نسخه یافت نشدند. پروژه Unity در پوشه dlc/graphic_engine/unity/2026/unity_project/ (و نسخه‌های 2022 تا 2025) نیازمند نصب com.unity.cloud.gltfast (6.14.1) و Export صحنه ChadormaluSolarPlant.unity در Unity Editor + Android NDK/CMake است.",
        detailMessageEn =
          "Neither $UNITY_6_PLAYER_CLASS nor $LEGACY_UNITY_PLAYER_CLASS is linked in this build. dlc/graphic_engine/unity/2026/unity_project/ must be exported via Unity Editor + NDK/CMake.",
      )
    }

    val abiCompatible = supportedAbis.any { it in UNITY_ARM_ABIS }
    if (!abiCompatible) {
      return UnityAvailabilityReport(
        status = UnityAvailabilityStatus.UNSUPPORTED_ABI,
        supportedAbis = supportedAbis,
        runtimeClassPresent = true,
        detectedPlayerClass = detectedClass,
        detailMessageFa =
          "پردازنده این دستگاه (${supportedAbis.joinToString(", ")}) با باینری‌های ARM/ARM64 یونیتی سازگار نیست.",
        detailMessageEn =
          "Device ABIs (${supportedAbis.joinToString(", ")}) do not match Unity ARM/ARM64 libraries.",
      )
    }

    return UnityAvailabilityReport(
      status = UnityAvailabilityStatus.AVAILABLE,
      supportedAbis = supportedAbis,
      runtimeClassPresent = true,
      detectedPlayerClass = detectedClass,
      detailMessageFa = "محیط اجرای واقعی Unity 6 LTS در این نسخه متصل است ($detectedClass).",
      detailMessageEn = "Unity 6 LTS runtime is linked and ready ($detectedClass).",
    )
  }

  fun isClassPresent(className: String): Boolean =
    runCatching {
      Class.forName(className)
      true
    }.getOrDefault(false)

  fun sendCommand(command: BridgeCommandEnvelope): Boolean {
    val payload = WalkthroughBridgeCodec.encodeCommand(command)
    val classOrder = listOf(LEGACY_UNITY_PLAYER_CLASS, UNITY_6_PLAYER_CLASS)
    for (clsName in classOrder) {
      val sent = runCatching {
        val cls = Class.forName(clsName)
        val method = cls.getMethod(
          "UnitySendMessage",
          String::class.java,
          String::class.java,
          String::class.java,
        )
        method.invoke(
          null,
          WalkthroughBridgeProtocol.UNITY_BRIDGE_OBJECT,
          WalkthroughBridgeProtocol.UNITY_RECEIVE_METHOD,
          payload,
        )
        true
      }.getOrDefault(false)
      if (sent) return true
    }
    runCatching { Log.w(TAG, "UnitySendMessage skipped (runtime unavailable)") }
    return false
  }

  /**
   * Instantiates the real Unity 6 `UnityPlayerForActivityOrService` (or legacy `UnityPlayer`)
   * via reflection. Returns null when `:unityLibrary` is not linked.
   */
  fun createUnityPlayer(context: Context): Any? {
    val className = resolvePlayerClassName() ?: return null
    return runCatching {
      val cls = Class.forName(className)
      val ctor = cls.getConstructor(Context::class.java)
      ctor.newInstance(context)
    }.onFailure { err ->
      Log.w(TAG, "Unable to instantiate $className: ${err.localizedMessage}")
    }.getOrNull()
  }

  /**
   * Extracts the Android View container from either legacy `UnityPlayer` (extends `FrameLayout`)
   * or Unity 6 `UnityPlayerForActivityOrService` (exposes `getFrameLayout()` / `getView()`).
   */
  fun asAndroidView(unityPlayer: Any?): View? {
    if (unityPlayer == null) return null
    if (unityPlayer is View) return unityPlayer
    for (getter in listOf("getFrameLayout", "getView")) {
      val view = runCatching {
        unityPlayer.javaClass.getMethod(getter).invoke(unityPlayer) as? View
      }.getOrNull()
      if (view != null) return view
    }
    return null
  }

  fun invokeLifecycle(unityPlayer: Any?, methodName: String, vararg args: Any) {
    if (unityPlayer == null) return
    runCatching {
      val argTypes = args.map {
        when (it) {
          is Boolean -> Boolean::class.javaPrimitiveType
          is Int -> Int::class.javaPrimitiveType
          else -> it::class.java
        }
      }.toTypedArray()
      val method = unityPlayer.javaClass.getMethod(methodName, *argTypes)
      method.invoke(unityPlayer, *args)
    }.onFailure { err ->
      Log.w(TAG, "UnityPlayer.$methodName failed: ${err.localizedMessage}")
    }
  }
}
