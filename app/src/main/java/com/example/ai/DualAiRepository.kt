package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.AiPersona
import com.example.data.AiProviderType
import com.example.data.AiResponseStyle
import com.example.data.AiThinkingDepth
import com.example.data.AppLanguage
import com.example.data.UserGender
import com.example.data.UserPreferencesState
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
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "DualAiRepository"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 38_000L

val GEMINI_AVAILABLE_MODELS =
  listOf(
    "gemini-4-hydrogen" to "Gemini 4 Hydrogen (پیش‌فرض با Failover)",
    "gemini-3.5-flash-lite" to "Gemini 3.5 Flash Lite (سریع و سبک)",
    "gemini-3.8-flash" to "Gemini 3.8 Flash (متعادل و سریع)",
    "gemini-4-argon" to "Gemini 4 Argon (تحلیل عمیق)",
  )

val OPENAI_AVAILABLE_MODELS =
  listOf(
    "gpt-4o-mini" to "GPT-4o Mini (سریع)",
    "gpt-4o" to "GPT-4o (پیشرفته)",
    "gpt-4.1-mini" to "GPT-4.1 Mini (مهندسی)",
    "o4-mini" to "o4-mini (استدلال عمیق)",
  )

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

sealed interface AiStreamChunk {
  data class Delta(val accumulated: String) : AiStreamChunk
  data class Complete(val fullText: String, val providerLabel: String) : AiStreamChunk
  data class Failure(val message: String) : AiStreamChunk
}

object DualAiRepository {

  private fun hasValidOpenAiKey(): Boolean {
    val key = BuildConfig.OPENAI_API_KEY
    return key.isNotBlank() && key != "OPENAI_API_KEY_DEFAULT_VALUE"
  }

  private val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(20, TimeUnit.SECONDS)
      .build()
  }

  private val baseChadormaluKnowledge =
    """
    شما دستیار هوشمند تخصصی شرکت معدنی و صنعتی چادرملو هستید.
    پاسخ‌ها را با اطلاعات مهندسی دقیق، شفاف و بدون علائم مارک‌داون اضافی (# یا ** یا ---) ارائه دهید.
    حوزه‌های تخصصی شما:
    ۱) مجتمع معدنی چادرملو (۱۸۰ کیلومتری شمال شرقی یزد، ذخیره ۳۲۰ میلیون تن، بیش از ۱۰ میلیون تن کنسانتره، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و آپاتیت): استخراج روباز پله‌ای، سنگ‌شکن ژیراتوری تا ۱۶۰۰ تن/ساعت، نوارنقاله‌ها، آسیاب‌های SAG/Ball، جداکننده‌های مغناطیسی LIMS/WHIMS، تیکنرها و آبگیری با بازچرخانی آب.
    ۲) مجتمع صنعتی اردکان (کیلومتر ۲۵ جاده اردکان - نائین، ۷۸۰ هکتار):
       - گندله‌سازی (۳.۴ میلیون تن): مخلوط‌سازی کنسانتره و بنتونیت، دیسک گندله‌ساز (۹ تا ۱۶ میلی‌متر)، کوره پخت حرارتی ۱۳۰۰ درجه.
       - احیا مستقیم مگامدول (۱.۵۵ میلیون تن آهن اسفنجی/سال): رآکتور شفت MIDREX، ریفرمر کاتالیستی تولید H2 و CO، کمپرسورهای گاز.
       - فولادسازی (۱ میلیون تن شمش بیلت و بلوم/سال): کوره قوس الکتریکی EAF و ترانسفورماتور ویژه OLTC، کوره پاتیلی LF با دمش آرگون، ریخته‌گری مداوم CCM، غبارگیر Baghouse.
    ۳) نیروگاه سیکل ترکیبی سرو چادرملو (۴۹۲ مگاوات ISO در ۱۰۰ هکتار) و توربین گاز:
       - ۲ توربین گاز ۱۶۶ مگاواتی (حداکثر ۱۷۳ MW)، ۲ بویلر HRSG، ۱ توربین بخار ۱۶۰ مگاواتی (۳۰۰۰ rpm)، کندانسور هوایی ACC، سیستم خنک‌کننده CCW و پست ۲۳۰/۴۰۰ کیلوولت.
       - زاویه IGV از ۱۰۲ تا ۱۴۲ درجه، مد احتراق Premix و Diffusion، سیستم روغن ۱۳۵۰۰ لیتری، جکینگ ۲۶۰/۱۵۰ بار، ترنینگ‌گیر با Cool-Down ۲۴ ساعته، هیدرولیک ۱۶۰ بار، ایر اینتک پالس‌جت، پایش TSI/VM600 و کنترل فرکانس Droop در ۵۰ هرتز.
    ۴) نیروگاه خورشیدی امید چادرملو (۱۰ مگاواتی در ۳۰ هکتار اردکان + طرح‌های خضرآباد و بهاباد):
       - ۲۰۲ ردیف (۲۸٬۶۸۴ پنل Half-Cell برندهای Trina و Jention)، ۲۰۲ اینورتر KACO 60.0TL3، ۵۰ کمباینرباکس ACCB (باکس ۳۴ و ۵۰ فاقد زاپاس)، ۵ ترانس ۲۵۰۰ kVA ایران‌ترانسفو با پست ۷ سلولی، سیستم ردیاب خورشیدی DEGER (۴۰۳ موتور EKS1، ۲۰۴ کنترلر، ۲۰۴ MLD، سنسور باد D100 با موقعیت امن ۵۵ درجه)، ۱۲ رویه عیب‌یابی میدانی و ربات شستشوی سولارواش ۶ جکه سی‌پی‌جی پارس روی تراکتور تبریز ۴۷۵ با PLC زیمنس.
    ۵) کتابخانه، اسکن بارکد، واژه‌نامه ۷۵ اصطلاحی و کدگذاری تجهیزات (CH-MIN, CH-PEL, CH-DRI, CH-STL, CH-CCPP, CH-SOL).
    """.trimIndent()

  fun buildSystemInstructionText(
    prefs: UserPreferencesState,
    extraContext: String = "",
  ): String {
    val languageInstruction =
      when (prefs.language) {
        AppLanguage.PERSIAN_FORMAL -> "زبان پاسخ: فارسی استاندارد و رسمی."
        AppLanguage.PERSIAN_CASUAL -> {
          val ageGenderNote =
            if (prefs.userGender != UserGender.UNSPECIFIED || prefs.computedAge > 0) {
              "کاربر: جنسیت=${prefs.userGender.titleFa}، سن=${if (prefs.computedAge > 0) prefs.computedAge else "نامشخص"} سال. لحن صمیمی فارسی را متناسب با سن و جنسیت کاربر تطبیق بده."
            } else {
              "لحن فارسی صمیمی و خودمونی معمولی استفاده کن."
            }
          "زبان پاسخ: فارسی خودمونی و صمیمی. $ageGenderNote"
        }
        AppLanguage.ENGLISH -> "Response language: Clear, accurate, fluent English."
      }

    val styleInstruction =
      when (prefs.aiResponseStyle) {
        AiResponseStyle.BALANCED -> "حجم پاسخ: متعادل و کاربردی."
        AiResponseStyle.CONCISE -> "حجم پاسخ: کوتاه، خلاصه و مستقیم بدون حاشیه."
        AiResponseStyle.DETAILED -> "حجم پاسخ: دقیق، جامع و با ذکر جزئیات عددی و عملیاتی."
      }

    val personaInstruction = "شخصیت و لحن: ${prefs.aiPersona.promptInstruction}"

    return buildString {
      appendLine(baseChadormaluKnowledge)
      appendLine(languageInstruction)
      appendLine(styleInstruction)
      appendLine(personaInstruction)
      if (extraContext.isNotBlank()) {
        appendLine(extraContext)
      }
    }
  }

  private fun thinkingLevelFor(modelName: String, depth: AiThinkingDepth): ThinkingLevel {
    val isLite = modelName.contains("lite", ignoreCase = true)
    return when (depth) {
      AiThinkingDepth.FAST -> if (isLite) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
      AiThinkingDepth.BALANCED -> ThinkingLevel.MEDIUM
      AiThinkingDepth.DEEP -> ThinkingLevel.HIGH
    }
  }

  private fun createGeminiModel(
    modelName: String,
    prefs: UserPreferencesState,
    systemInstructionText: String,
  ): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          temperature = prefs.aiTemperature.coerceIn(0f, 1.5f)
          thinkingConfig = thinkingConfig { thinkingLevel = thinkingLevelFor(modelName, prefs.aiThinkingDepth) }
        },
      systemInstruction = content { text(systemInstructionText) },
    )

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
    }
    return false
  }

  fun streamChat(
    prompt: String,
    history: List<Pair<Boolean, String>>,
    prefs: UserPreferencesState,
  ): Flow<AiStreamChunk> =
    flow {
      if (!prefs.aiEnabled) {
        emit(
          AiStreamChunk.Failure(
            if (prefs.language == AppLanguage.ENGLISH) "AI Engine is turned off in Settings."
            else "هوش مصنوعی در تنظیمات خاموش است. لطفاً آن را فعال کنید.",
          ),
        )
        return@flow
      }

      val systemText = buildSystemInstructionText(prefs)

      if (prefs.aiProvider == AiProviderType.OPENAI) {
        try {
          streamOpenAiFlow(prompt, history, prefs).collect { chunk ->
            emit(chunk)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          emit(AiStreamChunk.Failure(e.localizedMessage ?: "خطا در ارتباط با OpenAI ChatGPT"))
        }
        return@flow
      }

      // Google Gemini via Firebase AI Logic + App Check
      val primaryName = prefs.geminiModel.ifBlank { "gemini-4-hydrogen" }
      val fallbackName = if (primaryName == "gemini-3.5-flash-lite") "gemini-4-hydrogen" else "gemini-3.5-flash-lite"

      val firebaseHistory: List<Content> =
        history.map { (isUser, msgText) ->
          content(if (isUser) "user" else "model") { text(msgText) }
        }

      var usedModelLabel = primaryName
      val finalText =
        try {
          val primaryModel = createGeminiModel(primaryName, prefs, systemText)
          withTimeout(PRIMARY_TIMEOUT_MS) {
            val chat = primaryModel.startChat(history = firebaseHistory)
            val sb = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
              val delta = chunk.text
              if (!delta.isNullOrEmpty()) {
                sb.append(delta)
                emit(AiStreamChunk.Delta(sb.toString()))
              }
            }
            sb.toString()
          }
        } catch (e: TimeoutCancellationException) {
          currentCoroutineContext().ensureActive()
          Log.w(TAG, "Primary Gemini timed out; failing over to $fallbackName", e)
          usedModelLabel = "$fallbackName (Failover)"
          runGeminiFallback(fallbackName, prefs, systemText, firebaseHistory, prompt) { partial ->
            emit(AiStreamChunk.Delta(partial))
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (!isTransientAiFailure(e)) throw e
          Log.w(TAG, "Primary Gemini transient error; failing over to $fallbackName", e)
          usedModelLabel = "$fallbackName (Failover)"
          runGeminiFallback(fallbackName, prefs, systemText, firebaseHistory, prompt) { partial ->
            emit(AiStreamChunk.Delta(partial))
          }
        }

      if (finalText.isNotBlank()) {
        emit(AiStreamChunk.Complete(finalText.trim(), "Gemini ($usedModelLabel)"))
      } else {
        emit(AiStreamChunk.Failure("پاسخی از مدل دریافت نشد. لطفاً دوباره تلاش کنید."))
      }
    }.flowOn(Dispatchers.IO)

  private suspend fun runGeminiFallback(
    modelName: String,
    prefs: UserPreferencesState,
    systemText: String,
    history: List<Content>,
    prompt: String,
    onPartial: suspend (String) -> Unit,
  ): String {
    val fallbackModel = createGeminiModel(modelName, prefs, systemText)
    return withTimeout(FALLBACK_TIMEOUT_MS) {
      val chat = fallbackModel.startChat(history = history)
      val sb = StringBuilder()
      chat.sendMessageStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          sb.append(delta)
          onPartial(sb.toString())
        }
      }
      sb.toString()
    }
  }

  /**
   * Real-time OpenAI SSE streaming helper emitting live deltas via Flow channel-free loop.
   */
  fun streamOpenAiFlow(
    prompt: String,
    history: List<Pair<Boolean, String>>,
    prefs: UserPreferencesState,
  ): Flow<AiStreamChunk> =
    flow {
      if (!hasValidOpenAiKey()) {
        emit(
          AiStreamChunk.Failure(
            if (prefs.language == AppLanguage.ENGLISH) {
              "OpenAI API key is missing. Add OPENAI_API_KEY in Secrets panel or switch to Google Gemini."
            } else {
              "کلید OpenAI تنظیم نشده است. لطفاً در تنظیمات روی Google Gemini جابه‌جا شوید یا کلید را در Secrets وارد کنید."
            },
          ),
        )
        return@flow
      }
      val apiKey = BuildConfig.OPENAI_API_KEY

      val systemText = buildSystemInstructionText(prefs)
      val messagesArray =
        JSONArray().apply {
          put(JSONObject().put("role", "system").put("content", systemText))
          history.forEach { (isUser, msg) ->
            put(JSONObject().put("role", if (isUser) "user" else "assistant").put("content", msg))
          }
          put(JSONObject().put("role", "user").put("content", prompt))
        }

      val bodyJson =
        JSONObject()
          .put("model", prefs.openAiModel)
          .put("messages", messagesArray)
          .put("stream", true)
          .apply {
            if (!prefs.openAiModel.startsWith("o4")) {
              put("temperature", prefs.aiTemperature.toDouble())
            }
          }

      val request =
        Request.Builder()
          .url("https://api.openai.com/v1/chat/completions")
          .addHeader("Authorization", "Bearer $apiKey")
          .addHeader("Content-Type", "application/json")
          .post(bodyJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
          .build()

      okHttpClient.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          val errBody = response.body?.string().orEmpty()
          throw IllegalStateException("OpenAI HTTP ${response.code}: ${errBody.take(180)}")
        }
        val stream = response.body?.byteStream() ?: throw IllegalStateException("Empty OpenAI response")
        val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
        val sb = StringBuilder()
        while (true) {
          currentCoroutineContext().ensureActive()
          val line = reader.readLine() ?: break
          if (!line.startsWith("data:")) continue
          val payload = line.removePrefix("data:").trim()
          if (payload == "[DONE]") break
          runCatching {
            val json = JSONObject(payload)
            val choices = json.optJSONArray("choices")
            if (choices != null && choices.length() > 0) {
              val delta = choices.getJSONObject(0).optJSONObject("delta")
              val token = delta?.optString("content").orEmpty()
              if (token.isNotEmpty()) {
                sb.append(token)
                emit(AiStreamChunk.Delta(sb.toString()))
              }
            }
          }
        }
        val result = sb.toString().trim()
        if (result.isNotBlank()) {
          emit(AiStreamChunk.Complete(result, "OpenAI (${prefs.openAiModel})"))
        } else {
          emit(AiStreamChunk.Failure("پاسخی از OpenAI دریافت نشد."))
        }
      }
    }.flowOn(Dispatchers.IO)

  private fun streamOpenAiSse(
    apiKey: String,
    model: String,
    systemPrompt: String,
    history: List<Pair<Boolean, String>>,
    userPrompt: String,
    temperature: Float,
    onToken: (String) -> Unit,
  ) {
    val messagesArray =
      JSONArray().apply {
        put(JSONObject().put("role", "system").put("content", systemPrompt))
        history.forEach { (isUser, msg) ->
          put(JSONObject().put("role", if (isUser) "user" else "assistant").put("content", msg))
        }
        put(JSONObject().put("role", "user").put("content", userPrompt))
      }

    val bodyJson =
      JSONObject()
        .put("model", model)
        .put("messages", messagesArray)
        .put("stream", true)
        .apply {
          if (!model.startsWith("o4")) {
            put("temperature", temperature.toDouble())
          }
        }

    val request =
      Request.Builder()
        .url("https://api.openai.com/v1/chat/completions")
        .addHeader("Authorization", "Bearer $apiKey")
        .addHeader("Content-Type", "application/json")
        .post(bodyJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        .build()

    okHttpClient.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        val err = response.body?.string().orEmpty()
        throw IllegalStateException("OpenAI HTTP ${response.code}: ${err.take(180)}")
      }
      val stream = response.body?.byteStream() ?: return
      val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
      while (true) {
        val line = reader.readLine() ?: break
        if (!line.startsWith("data:")) continue
        val payload = line.removePrefix("data:").trim()
        if (payload == "[DONE]") break
        runCatching {
          val json = JSONObject(payload)
          val choices = json.optJSONArray("choices")
          if (choices != null && choices.length() > 0) {
            val delta = choices.getJSONObject(0).optJSONObject("delta")
            val token = delta?.optString("content").orEmpty()
            if (token.isNotEmpty()) onToken(token)
          }
        }
      }
    }
  }

  /**
   * Single-turn helper used across Settings Advisor, Guide AI Q&A, Changelog Summarizer,
   * Next-Release Predictor, and Pro Report Card Coach.
   */
  suspend fun generateOneShot(
    prompt: String,
    prefs: UserPreferencesState,
    extraSystemContext: String = "",
  ): Result<String> =
    withContext(Dispatchers.IO) {
      if (!prefs.aiEnabled) {
        return@withContext Result.failure(IllegalStateException("هوش مصنوعی در تنظیمات غیرفعال است."))
      }
      runCatching {
        val systemText = buildSystemInstructionText(prefs, extraSystemContext)
        if (prefs.aiProvider == AiProviderType.OPENAI && hasValidOpenAiKey()) {
          val sb = StringBuilder()
          streamOpenAiSse(
            apiKey = BuildConfig.OPENAI_API_KEY,
            model = prefs.openAiModel,
            systemPrompt = systemText,
            history = emptyList(),
            userPrompt = prompt,
            temperature = prefs.aiTemperature,
          ) { token -> sb.append(token) }
          val res = sb.toString().trim()
          if (res.isEmpty()) error("پاسخی دریافت نشد")
          res
        } else {
          val modelName = prefs.geminiModel.ifBlank { "gemini-4-hydrogen" }
          val fallbackName = "gemini-3.5-flash-lite"
          try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
              createGeminiModel(modelName, prefs, systemText).generateContent(prompt).text.orEmpty().trim()
            }
          } catch (e: Exception) {
            if (e is CancellationException) throw e
            withTimeout(FALLBACK_TIMEOUT_MS) {
              createGeminiModel(fallbackName, prefs, systemText).generateContent(prompt).text.orEmpty().trim()
            }
          }.ifBlank { error("پاسخی دریافت نشد") }
        }
      }
    }
}
