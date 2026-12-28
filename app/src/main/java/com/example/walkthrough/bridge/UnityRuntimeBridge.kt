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
)

/**
 * Reflection-safe runtime bridge to UnityPlayer so the Kotlin app compiles cleanly
 * before `:unityLibrary` is exported externally, while immediately wiring real
 * `UnityPlayer` calls once `:unityLibrary` is linked.
 *
 * Strictly honest: never fakes Unity availability or substitutes an OpenGL/web view.
 */
object UnityRuntimeBridge {
  private const val TAG = "UnityRuntimeBridge"
  private const val UNITY_PLAYER_CLASS = "com.unity3d.player.UnityPlayer"
  private val UNITY_ARM_ABIS = setOf("arm64-v8a", "armeabi-v7a")

  fun checkAvailability(
    supportedAbis: List<String> = Build.SUPPORTED_ABIS?.toList().orEmpty(),
    classPresenceCheck: (String) -> Boolean = ::isClassPresent,
  ): UnityAvailabilityReport {
    val runtimePresent = classPresenceCheck(UNITY_PLAYER_CLASS)
    if (!runtimePresent) {
      return UnityAvailabilityReport(
        status = UnityAvailabilityStatus.RUNTIME_NOT_BUNDLED,
        supportedAbis = supportedAbis,
        runtimeClassPresent = false,
        detailMessageFa =
          "کلاس $UNITY_PLAYER_CLASS در این نسخه یافت نشد. پروژه واقعی Unity در پوشه unity_project/ آماده است و برای اتصال نیازمند Export در Unity 6 LTS + Android NDK/CMake است.",
        detailMessageEn =
          "$UNITY_PLAYER_CLASS is not linked in this build. The Unity 6 LTS PoC project lives in unity_project/ and must be exported with Unity + NDK/CMake.",
      )
    }

    val abiCompatible = supportedAbis.any { it in UNITY_ARM_ABIS }
    if (!abiCompatible) {
      return UnityAvailabilityReport(
        status = UnityAvailabilityStatus.UNSUPPORTED_ABI,
        supportedAbis = supportedAbis,
        runtimeClassPresent = true,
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
      detailMessageFa = "محیط اجرای واقعی Unity 6 LTS در این نسخه متصل است.",
      detailMessageEn = "Unity 6 LTS runtime is linked and ready.",
    )
  }

  fun isClassPresent(className: String): Boolean =
    runCatching {
      Class.forName(className)
      true
    }.getOrDefault(false)

  fun sendCommand(command: BridgeCommandEnvelope): Boolean {
    val payload = WalkthroughBridgeCodec.encodeCommand(command)
    return runCatching {
      val cls = Class.forName(UNITY_PLAYER_CLASS)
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
    }.onFailure { err ->
      runCatching { Log.w(TAG, "UnitySendMessage skipped (runtime unavailable): ${err.localizedMessage}") }
    }.getOrDefault(false)
  }

  /**
   * Attempts to instantiate a real `com.unity3d.player.UnityPlayer` view via reflection.
   * Returns null when `:unityLibrary` is not linked in this build.
   */
  fun createUnityPlayer(context: Context): Any? =
    runCatching {
      val cls = Class.forName(UNITY_PLAYER_CLASS)
      val ctor = cls.getConstructor(Context::class.java)
      ctor.newInstance(context)
    }.onFailure { err ->
      Log.w(TAG, "Unable to instantiate UnityPlayer: ${err.localizedMessage}")
    }.getOrNull()

  fun asAndroidView(unityPlayer: Any?): View? = unityPlayer as? View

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
