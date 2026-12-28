package com.example.walkthrough.bridge

import android.util.Log
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Static JNI callback receiver called from Unity C# AndroidBridgeSender.cs:
 * com.example.walkthrough.bridge.UnityBridgeCallback.onUnityEvent(json)
 */
object UnityBridgeCallback {
  private const val TAG = "UnityBridgeCallback"

  private val _events = MutableSharedFlow<BridgeEventEnvelope>(extraBufferCapacity = 32)
  val events: SharedFlow<BridgeEventEnvelope> = _events.asSharedFlow()

  private val _decodeErrors = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val decodeErrors: SharedFlow<String> = _decodeErrors.asSharedFlow()

  @JvmStatic
  fun onUnityEvent(rawJson: String) {
    WalkthroughBridgeCodec.decodeEvent(rawJson)
      .onSuccess { event -> _events.tryEmit(event) }
      .onFailure { err ->
        val msg = err.localizedMessage ?: "Invalid Unity bridge event payload"
        runCatching { Log.w(TAG, "Dropped malformed Unity event: $msg") }
        _decodeErrors.tryEmit(msg)
      }
  }
}
