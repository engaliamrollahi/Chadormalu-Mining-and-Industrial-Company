package com.example.ai

import android.util.Log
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

private const val TAG = "DualAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

val GEMINI_AVAILABLE_MODELS: List<Pair<String, String>> =
  GOOGLE_AI_ALL_MODELS.map { it.id to "${it.titleFa} (${it.tier.shortPaidBadgeFa})" }

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403|404)\\b")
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
  data class Complete(
    val fullText: String,
    val providerLabel: String,
    val totalTokens: Int? = null,
  ) : AiStreamChunk
  data class Failure(val message: String) : AiStreamChunk
}

/**
 * Unified Google Gemini AI repository powered exclusively by Firebase AI Logic + App Check.
 * ChatGPT / OpenAI provider has been removed in v52.0.
 */
object DualAiRepository {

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
       - بلوک ۱: واحدهای گازی G11 (کد 11) و G12 (کد 12) و واحد بخار S1 (کد 10)؛ بلوک ۲: G21 (21)، G22 (22) و S2 (20) و مشترکات (00).
       - ۲ توربین گاز V94.2، بویلرهای HRSG، سیستم خنک‌کاری بسته MPR، اگزوز/دایورتر MBR، کندانسور هوایی ACC، کلیدخانه‌های ۶.۶kV و ۴۰۰V (BBE/BFE/BFA/BFB) و بریکرهای ژنراتور (11BAC01/12BAC01/10BAC01).
    ۴) نیروگاه خورشیدی امید چادرملو (۱۰ مگاواتی در ۳۰ هکتار اردکان + پرتو، بهاباد و خضرآباد):
       - ۲۰۲ ردیف (۲۸٬۶۸۴ پنل Half-Cell)، ۲۰۲ اینورتر KACO 60.0TL3، ۵۰ کمباینرباکس ACCB، ترکر DEGER، ۱۲ رویه عیب‌یابی میدانی و ربات شستشوی سولارواش ۶ جکه.
    ۵) پورتال درختواره تجهیزات، اسکن بارکد و کدگذاری دوگانه CH/KKS (CH-MIN, CH-PEL, CH-DRI, CH-STL, CH-CCPP, CH-SOL).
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
    val spec = GoogleAiSubscriptionHelper.findModel(modelName)
    val isLite = spec.supportsMinimalThinking || modelName.contains("lite", ignoreCase = true)
    return when (depth) {
      AiThinkingDepth.FAST -> if (isLite) ThinkingLevel.MINIMAL else ThinkingLevel.LOW
      AiThinkingDepth.BALANCED -> ThinkingLevel.MEDIUM
      AiThinkingDepth.DEEP -> ThinkingLevel.HIGH
    }
  }

  private fun resolveChatModelId(requestedId: String): String {
    val spec = GoogleAiSubscriptionHelper.findModel(requestedId.ifBlank { "gemini-4-hydrogen" })
    return if (spec.supportsChat) spec.id else "gemini-4-hydrogen"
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

  private fun formatFriendlyGeminiError(e: Exception, modelName: String): String {
    val spec = GoogleAiSubscriptionHelper.findModel(modelName)
    val msg = e.localizedMessage.orEmpty()
    val lower = msg.lowercase()
    return when {
      "404" in lower || "not found" in lower || "not supported" in lower ->
        "مدل ${spec.titleFa} ($modelName) در حال حاضر روی این پروژه فعال نیست. لطفاً مدل «جمنای ۴ هیدروژن» یا «۳.۵ فلش لایت» را انتخاب کنید."
      "403" in lower || "app check" in lower || "attestation" in lower || "recaptcha" in lower ->
        "خطای تأیید هویت App Check در مدل $modelName. لطفاً: ۱) اتصال اینترنت/VPN را بررسی کنید، ۲) مطمئن شوید آخرین نسخه رسمی از گوگل‌پلی نصب شده و ۳) چند لحظه بعد دوباره تلاش کنید."
      "billing" in lower || "blaze" in lower ->
        "مدل ${spec.titleFa} نیازمند فعال بودن اشتراک/طرح پولی Google AI (${spec.tier.shortPaidBadgeFa}) یا Firebase Blaze است."
      msg.isNotBlank() -> msg
      else -> "خطا در ارتباط با Google Gemini ($modelName)"
    }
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
      val primaryName = resolveChatModelId(prefs.geminiModel)
      val fallbackName = if (primaryName == "gemini-3.5-flash-lite") "gemini-4-hydrogen" else "gemini-3.5-flash-lite"

      val firebaseHistory: List<Content> =
        history.map { (isUser, msgText) ->
          content(if (isUser) "user" else "model") { text(msgText) }
        }

      var usedModelLabel = primaryName
      var reportedTokens: Int? = null
      val finalText =
        try {
          val primaryModel = createGeminiModel(primaryName, prefs, systemText)
          withTimeout(PRIMARY_TIMEOUT_MS) {
            val chat = primaryModel.startChat(history = firebaseHistory)
            val sb = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
              val count = chunk.usageMetadata?.totalTokenCount
              if (count != null && count > 0) reportedTokens = count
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
          val (fbText, fbTokens) =
            runGeminiFallback(fallbackName, prefs, systemText, firebaseHistory, prompt) { partial ->
              emit(AiStreamChunk.Delta(partial))
            }
          reportedTokens = fbTokens
          fbText
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          if (!isTransientAiFailure(e)) {
            Log.e(TAG, "Non-transient Gemini error on $primaryName", e)
            emit(AiStreamChunk.Failure(formatFriendlyGeminiError(e, primaryName)))
            return@flow
          }
          Log.w(TAG, "Primary Gemini transient error; failing over to $fallbackName", e)
          usedModelLabel = "$fallbackName (Failover)"
          val (fbText, fbTokens) =
            runGeminiFallback(fallbackName, prefs, systemText, firebaseHistory, prompt) { partial ->
              emit(AiStreamChunk.Delta(partial))
            }
          reportedTokens = fbTokens
          fbText
        }

      if (finalText.isNotBlank()) {
        emit(AiStreamChunk.Complete(finalText.trim(), "Gemini ($usedModelLabel)", reportedTokens))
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
  ): Pair<String, Int?> {
    val fallbackModel = createGeminiModel(modelName, prefs, systemText)
    var totalTokens: Int? = null
    val text =
      withTimeout(FALLBACK_TIMEOUT_MS) {
        val chat = fallbackModel.startChat(history = history)
        val sb = StringBuilder()
        chat.sendMessageStream(prompt).collect { chunk ->
          val count = chunk.usageMetadata?.totalTokenCount
          if (count != null && count > 0) totalTokens = count
          val delta = chunk.text
          if (!delta.isNullOrEmpty()) {
            sb.append(delta)
            onPartial(sb.toString())
          }
        }
        sb.toString()
      }
    return text to totalTokens
  }

  /**
   * Single-turn helper powered exclusively by Google Gemini (Firebase AI Logic + App Check).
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
      val modelName = resolveChatModelId(prefs.geminiModel)
      val fallbackName = "gemini-3.5-flash-lite"
      try {
        val systemText = buildSystemInstructionText(prefs, extraSystemContext)
        val (output, usedTokens) =
          try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
              val res = createGeminiModel(modelName, prefs, systemText).generateContent(prompt)
              res.text.orEmpty().trim() to res.usageMetadata?.totalTokenCount
            }
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
              return@withContext Result.failure(IllegalStateException(formatFriendlyGeminiError(e, modelName), e))
            }
            withTimeout(FALLBACK_TIMEOUT_MS) {
              val res = createGeminiModel(fallbackName, prefs, systemText).generateContent(prompt)
              res.text.orEmpty().trim() to res.usageMetadata?.totalTokenCount
            }
          }
        if (output.isBlank()) {
          Result.failure(IllegalStateException("پاسخی دریافت نشد"))
        } else {
          AiTokenQuotaManager.recordUsage(
            reportedTotalTokens = usedTokens,
            promptText = prompt,
            responseText = output,
          )
          Result.success(output)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(IllegalStateException(formatFriendlyGeminiError(e, modelName), e))
      }
    }
}
