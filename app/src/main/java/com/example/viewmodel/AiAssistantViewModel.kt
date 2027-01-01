package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStreamChunk
import com.example.ai.CloudTtsEngine
import com.example.ai.DualAiRepository
import com.example.data.UserPreferencesState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val providerLabel: String = "",
)

sealed interface AiResponseState {
  data object Idle : AiResponseState
  data object Loading : AiResponseState
  data class Streaming(val text: String) : AiResponseState
  data object Success : AiResponseState
  data class Error(val message: String) : AiResponseState
}

class AiAssistantViewModel(application: Application) : AndroidViewModel(application) {

  private val conversationHistory = mutableListOf<Pair<Boolean, String>>()

  private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
  val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

  private val _responseState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
  val responseState: StateFlow<AiResponseState> = _responseState.asStateFlow()

  val tokenQuotaState: StateFlow<com.example.ai.AiTokenQuotaState> =
    com.example.ai.AiTokenQuotaManager.state

  private var activeJob: Job? = null

  init {
    com.example.ai.AiTokenQuotaManager.ensureInitialized(application)
  }

  fun sendMessage(
    userPrompt: String,
    prefs: UserPreferencesState = UserPreferencesState(),
    onQueryConsumed: () -> Unit = {},
  ) {
    val cleanPrompt = userPrompt.trim()
    if (
      cleanPrompt.isEmpty() ||
      _responseState.value is AiResponseState.Loading ||
      _responseState.value is AiResponseState.Streaming
    ) {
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

    activeJob?.cancel()
    activeJob =
      viewModelScope.launch {
        try {
          val historySnapshot = conversationHistory.toList()
          var completed = false
          DualAiRepository.streamChat(cleanPrompt, historySnapshot, prefs).collect { chunk ->
            when (chunk) {
              is AiStreamChunk.Delta -> {
                _responseState.value = AiResponseState.Streaming(chunk.accumulated)
              }
              is AiStreamChunk.Complete -> {
                completed = true
                com.example.ai.AiTokenQuotaManager.recordUsage(
                  reportedTotalTokens = chunk.totalTokens,
                  promptText = cleanPrompt,
                  responseText = chunk.fullText,
                )
                conversationHistory.add(true to cleanPrompt)
                conversationHistory.add(false to chunk.fullText)
                _messages.value =
                  _messages.value +
                  ChatMessage(
                    id = "m_${System.currentTimeMillis()}",
                    isUser = false,
                    text = chunk.fullText,
                    providerLabel = chunk.providerLabel,
                  )
                _responseState.value = AiResponseState.Success
                onQueryConsumed()
                if (prefs.ttsAutoReadReplies) {
                  CloudTtsEngine.speak(getApplication(), chunk.fullText, prefs)
                }
              }
              is AiStreamChunk.Failure -> {
                _responseState.value = AiResponseState.Error(chunk.message)
              }
            }
          }
          if (!completed && _responseState.value is AiResponseState.Loading) {
            _responseState.value =
              AiResponseState.Error("پاسخی از مدل دریافت نشد. لطفاً دوباره تلاش کنید.")
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          _responseState.value =
            AiResponseState.Error(e.localizedMessage ?: "خطا در ارتباط با دستیار هوش مصنوعی.")
        }
      }
  }

  fun readAloud(text: String, prefs: UserPreferencesState) {
    CloudTtsEngine.speak(getApplication(), text, prefs)
  }

  fun stopSpeaking() {
    CloudTtsEngine.stop()
  }

  fun clearChat() {
    activeJob?.cancel()
    CloudTtsEngine.stop()
    conversationHistory.clear()
    _messages.value = emptyList()
    _responseState.value = AiResponseState.Idle
  }
}
