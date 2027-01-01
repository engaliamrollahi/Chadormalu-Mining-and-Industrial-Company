package com.example.ai

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AiTokenQuotaState(
  val dailyLimit: Int = AiTokenQuotaManager.DEFAULT_DAILY_TOKEN_LIMIT,
  val usedTokens: Int = 0,
  val requestCountToday: Int = 0,
  val lastCallTokens: Int = 0,
  val lastCallWasEstimated: Boolean = false,
  val nextResetAtMs: Long = AiTokenQuotaManager.computeNextMidnightMs(System.currentTimeMillis()),
) {
  val remainingTokens: Int
    get() = (dailyLimit - usedTokens).coerceAtLeast(0)

  val remainingFraction: Float
    get() = if (dailyLimit <= 0) 0f else (remainingTokens.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)

  val usedFraction: Float
    get() = (1f - remainingFraction).coerceIn(0f, 1f)
}

/**
 * Tracks daily AI token usage and reset countdown locally using SharedPreferences.
 * Uses server-reported usageMetadata.totalTokenCount when available, falling back to
 * a transparent character-based estimate.
 */
object AiTokenQuotaManager {
  const val DEFAULT_DAILY_TOKEN_LIMIT = 50_000

  private const val PREFS_NAME = "ai_token_quota_prefs"
  private const val KEY_USED = "used_tokens"
  private const val KEY_COUNT = "request_count"
  private const val KEY_LAST_TOKENS = "last_tokens"
  private const val KEY_LAST_ESTIMATED = "last_estimated"
  private const val KEY_NEXT_RESET = "next_reset_ms"

  private var prefs: SharedPreferences? = null
  private val _state = MutableStateFlow(AiTokenQuotaState())
  val state: StateFlow<AiTokenQuotaState> = _state.asStateFlow()

  fun ensureInitialized(context: Context) {
    if (prefs == null) {
      prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      loadAndResetIfDue(System.currentTimeMillis())
    } else {
      resetIfDue(System.currentTimeMillis())
    }
  }

  fun computeNextMidnightMs(nowMs: Long): Long {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMs
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.DAY_OF_MONTH, 1)
    }
    return cal.timeInMillis
  }

  fun estimateTokens(promptText: String, responseText: String): Int {
    val chars = promptText.length + responseText.length
    return (chars / 3.5).toInt().coerceAtLeast(16)
  }

  fun recordUsage(
    reportedTotalTokens: Int?,
    promptText: String,
    responseText: String,
    nowMs: Long = System.currentTimeMillis(),
  ) {
    resetIfDue(nowMs)
    val isEstimated = reportedTotalTokens == null || reportedTotalTokens <= 0
    val delta = if (!isEstimated) reportedTotalTokens!! else estimateTokens(promptText, responseText)
    val current = _state.value
    val updated =
      current.copy(
        usedTokens = (current.usedTokens + delta).coerceAtLeast(0),
        requestCountToday = current.requestCountToday + 1,
        lastCallTokens = delta,
        lastCallWasEstimated = isEstimated,
      )
    _state.value = updated
    persist(updated)
  }

  fun resetIfDue(nowMs: Long = System.currentTimeMillis()): Boolean {
    val current = _state.value
    if (nowMs >= current.nextResetAtMs) {
      val fresh =
        AiTokenQuotaState(
          dailyLimit = DEFAULT_DAILY_TOKEN_LIMIT,
          usedTokens = 0,
          requestCountToday = 0,
          lastCallTokens = 0,
          lastCallWasEstimated = false,
          nextResetAtMs = computeNextMidnightMs(nowMs),
        )
      _state.value = fresh
      persist(fresh)
      return true
    }
    return false
  }

  fun formatCountdown(nextResetAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
    val remainingSec = ((nextResetAtMs - nowMs).coerceAtLeast(0L) / 1000L)
    val h = remainingSec / 3600L
    val m = (remainingSec % 3600L) / 60L
    val s = remainingSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
  }

  fun formatNumber(value: Int): String = String.format(Locale.US, "%,d", value)

  private fun loadAndResetIfDue(nowMs: Long) {
    val sp = prefs ?: return
    val savedReset = sp.getLong(KEY_NEXT_RESET, 0L)
    if (savedReset <= 0L || nowMs >= savedReset) {
      val fresh =
        AiTokenQuotaState(
          dailyLimit = DEFAULT_DAILY_TOKEN_LIMIT,
          usedTokens = 0,
          requestCountToday = 0,
          lastCallTokens = 0,
          lastCallWasEstimated = false,
          nextResetAtMs = computeNextMidnightMs(nowMs),
        )
      _state.value = fresh
      persist(fresh)
    } else {
      _state.value =
        AiTokenQuotaState(
          dailyLimit = DEFAULT_DAILY_TOKEN_LIMIT,
          usedTokens = sp.getInt(KEY_USED, 0).coerceAtLeast(0),
          requestCountToday = sp.getInt(KEY_COUNT, 0).coerceAtLeast(0),
          lastCallTokens = sp.getInt(KEY_LAST_TOKENS, 0).coerceAtLeast(0),
          lastCallWasEstimated = sp.getBoolean(KEY_LAST_ESTIMATED, false),
          nextResetAtMs = savedReset,
        )
    }
  }

  private fun persist(state: AiTokenQuotaState) {
    prefs?.edit()
      ?.putInt(KEY_USED, state.usedTokens)
      ?.putInt(KEY_COUNT, state.requestCountToday)
      ?.putInt(KEY_LAST_TOKENS, state.lastCallTokens)
      ?.putBoolean(KEY_LAST_ESTIMATED, state.lastCallWasEstimated)
      ?.putLong(KEY_NEXT_RESET, state.nextResetAtMs)
      ?.apply()
  }
}
