package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class ChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
)

sealed interface AiResponseState {
  data object Idle : AiResponseState
  data object Loading : AiResponseState
  data class Streaming(val text: String) : AiResponseState
  data object Success : AiResponseState
  data class Error(val message: String) : AiResponseState
}

class AiAssistantViewModel : ViewModel() {

  private val systemPrompt =
    content {
      text(
        """
        شما دستیار هوشمند تخصصی شرکت معدنی و صنعتی چادرملو هستید.
        پاسخ‌ها را به زبان فارسی روان، دقیق، مهندسی و کاربردی ارائه دهید.
        حوزه‌های تخصصی شما:
        - مجتمع معدنی چادرملو (۱۸۰ کیلومتری شمال شرقی یزد، ذخیره ۳۲۰ میلیون تن، بیش از ۱۰ میلیون تن کنسانتره، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و آپاتیت)
        - مجتمع صنعتی اردکان (کیلومتر ۲۵ جاده اردکان - نائین): گندله‌سازی (۳.۴ میلیون تن)، احیا مستقیم مگامدول (۱.۵۵ میلیون تن آهن اسفنجی)، فولادسازی (۱ میلیون تن شمش بیلت و بلوم)
        - بخش نیروگاهی: نیروگاه سیکل ترکیبی سرو چادرملو (۴۹۲ مگاوات شامل ۲ توربین گاز ۱۶۶ مگاواتی، ۲ بویلر HRSG، ۱ توربین بخار ۱۶۰ مگاواتی و سیستم خنک‌کننده هوایی ACC) و نیروگاه‌های خورشیدی (واحدهای ۱۰ مگاواتی اردکان و طرح‌های خضرآباد و بهاباد)
        - نگهداری، بازرسی فنی و کدگذاری تجهیزات صنعتی و معدنی.
        پاسخ‌ها را خلاصه، منظم و بدون علائم مارک‌داون اضافی بنویسید.
        """.trimIndent(),
      )
    }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = systemPrompt,
    )

  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private val conversationHistory = mutableListOf<Content>()

  private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

  private val _responseState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
  val responseState: StateFlow<AiResponseState> = _responseState.asStateFlow()

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun sendMessage(userPrompt: String) {
    val cleanPrompt = userPrompt.trim()
    if (cleanPrompt.isEmpty() || _responseState.value is AiResponseState.Loading || _responseState.value is AiResponseState.Streaming) {
      return
    }

    val userMsg =
      ChatMessage(
        id = "u_${System.currentTimeMillis()}",
        isUser = true,
        text = cleanPrompt,
      )
    _messages.value = _messages.value + userMsg
    _responseState.value = AiResponseState.Loading

    viewModelScope.launch {
      try {
        val historySnapshot = conversationHistory.toList()
        val replyText =
          runWithFallback { model ->
            _responseState.value = AiResponseState.Loading
            val chat = model.startChat(history = historySnapshot)
            val accumulatedText = StringBuilder()
            chat.sendMessageStream(cleanPrompt).collect { chunk ->
              val delta = chunk.text
              if (!delta.isNullOrEmpty()) {
                accumulatedText.append(delta)
                _responseState.value = AiResponseState.Streaming(accumulatedText.toString())
              }
            }
            accumulatedText.toString()
          }

        if (replyText.isNotBlank()) {
          conversationHistory.add(content("user") { text(cleanPrompt) })
          conversationHistory.add(content("model") { text(replyText) })
          _messages.value =
            _messages.value +
            ChatMessage(
              id = "m_${System.currentTimeMillis()}",
              isUser = false,
              text = replyText.trim(),
            )
          _responseState.value = AiResponseState.Success
        } else {
          _responseState.value =
            AiResponseState.Error("پاسخی از مدل دریافت نشد. لطفاً دوباره تلاش کنید.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI chat timed out after fallback attempt", e)
        _responseState.value =
          AiResponseState.Error("زمان پاسخگویی به پایان رسید. لطفاً دوباره تلاش کنید.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Firebase AI chat failed", e)
        _responseState.value =
          AiResponseState.Error(e.localizedMessage ?: "خطا در ارتباط با دستیار هوش مصنوعی.")
      }
    }
  }

  fun clearChat() {
    conversationHistory.clear()
    _messages.value = emptyList()
    _responseState.value = AiResponseState.Idle
  }
}
