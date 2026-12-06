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
        ۱) مجتمع معدنی چادرملو (۱۸۰ کیلومتری شمال شرقی یزد، ذخیره ۳۲۰ میلیون تن، بیش از ۱۰ میلیون تن کنسانتره، ۱.۲ میلیون تن سنگ‌آهن دانه‌بندی و آپاتیت): استخراج روباز پله‌ای، سنگ‌شکن ژیراتوری تا ۱۶۰۰ تن/ساعت، نوارنقاله‌ها، آسیاب‌های SAG/Ball، جداکننده‌های مغناطیسی LIMS/WHIMS، تیکنرها و آبگیری با بازچرخانی آب.
        ۲) مجتمع صنعتی اردکان (کیلومتر ۲۵ جاده اردکان - نائین، ۷۸۰ هکتار):
           - گندله‌سازی (۳.۴ میلیون تن): مخلوط‌سازی کنسانتره و بنتونیت، دیسک گندله‌ساز (۹ تا ۱۶ میلی‌متر)، کوره پخت حرارتی.
           - احیا مستقیم مگامدول (۱.۵۵ میلیون تن آهن اسفنجی/سال): رآکتور شفت، ریفرمر کاتالیستی تولید H2 و CO، کمپرسورهای گاز، ایمنی نگهداری DRI با گاز خنثی.
           - فولادسازی (۱ میلیون تن شمش بیلت و بلوم/سال): کوره قوس الکتریکی EAF و ترانسفورماتور ویژه OLTC، کوره پاتیلی LF با دمش آرگون، ریخته‌گری مداوم CCM، غبارگیر Baghouse و مدار آب گردشی.
        ۳) نیروگاه سیکل ترکیبی سرو چادرملو (۴۹۲ مگاوات ISO در ۱۰۰ هکتار) و اصول بهره‌برداری توربین گاز:
           - ترکیب بلوک نیروگاهی: ۲ توربین گاز ۱۶۶ مگاواتی (حداکثر توان مکانیکی ۱۷۳ MW)، ۲ بویلر بازیاب حرارت HRSG با مشعل اضافی، ۱ توربین بخار ۱۶۰ مگاواتی (دور ۳۰۰۰ rpm)، کندانسور هوایی ACC، سیستم خنک‌کننده بسته CCW و پست ۲۳۰/۴۰۰ کیلوولت (طرح توسعه ۵۴۶ مگاواتی).
           - توربین گاز و احتراق: کمپرسور محوری با زاویه IGV از ۱۰۲° (باز) تا ۱۴۲° (بسته)؛ شروع بازشدن IGV از حدود ۵۰۶°C OTC؛ ۲ محفظه احتراق ۸ برنری با Top Dome و Flame Tube سرامیکی؛ مقایسه مد Diffusion (پایدارتر، شعله زرد، NOx بیشتر) و Premix (شعله آبی کوتاه‌تر، راندمان بیشتر، NOx کمتر؛ بازگشت به Diffusion در OTC<460°C، Humming>1.4% یا افت فشار گاز). ترموکوپل‌های MBA (حفاظتی) و MBR (کنترلی/محاسبه TET و TOT). شیرهای ضدسرج Blow-Off طبقات ۵ و ۱۰ کمپرسور (بسته‌شدن در ۲۲۸۰ و ۲۹۴۰ rpm).
           - سیستم‌های جانبی و حفاظت: سیستم روغن ۱۳٬۵۰۰ لیتری (حداقل ۱۰°C برای استارت، سطح تریپ >540 mm و <290 mm، کنترل خلاء با فن‌های Vent)، پمپ DC اضطراری ۱.۵ بار، جکینگ ۲۶۰/۱۵۰ بار، ترنینگ‌گیر با Cool-Down ۲۴ ساعته و قانون ۱ ساعت TG به ازای ۲ ساعت Standstill، سیستم هیدرولیک ۱۶۰ بار با آکومولاتور ۹۶ بار (ممنوعیت رفع ایزوله در مدار و دمای بالای ۷۰°C)، ایر اینتک با ۱۲۰۰ فیلتر و پالس جت ۰.۰۲ ثانیه در ΔP=80 mmH2O، سوخت گازوئیل پشتیبان با کنترل‌ولو برگشت (تریپ دما >55°C یا فشار <1.5 bar)، شستشوی کمپرسور Offline (دترجنت+آب دمین در دمای >4°C) در برابر Online (فقط آب دمین در ۳۰۰۰ rpm).
           - پایش TSI (کارت‌های VM600): لرزش مطلق ABS (CA202 پیزو، آلارم 14.7 mm/s)، لرزش نسبی Rel (TQ402/412، آلارم 90 µm/pp)، پراب KeyPhasor، سنسور Humming (CP104)، سنسور شعله UV/IR، و کنترل ۸ مد (Min Selector) و کنترل فرکانس Droop در ۵۰±۰.۲۵ هرتز، Run Back در افت فشار گاز زیر ۱۶.۵ بار و تریپ سرعت ۳۲۴۰ rpm.
        ۴) نیروگاه خورشیدی چادرملو (۱۰ مگاواتی اردکان و طرح‌های خضرآباد و بهاباد) و اصول مهندسی خورشیدی:
           - دو روش تولید برق: مستقیم (فتوولتائیک) و غیرمستقیم (حرارتی-خورشیدی شامل سهموی-خطی با آب یا روغن+مبدل، رفلکتور فرنل، برج دریافت‌کننده مرکزی، بشقابی سهموی با موتور استرلینگ و دودکش خورشیدی).
           - سلول فتوولتائیک: لایه نازک سیلیکون با ناخالصی بور (B) و فسفر (P)، مدل الکتریکی منبع جریان موازی با دیود و Rsh و سری با Rs؛ Voc حدود ۰.۷ ولت و جریان Isc وابسته به تابش؛ حداکثر بازده پنل تجاری کمتر از ۳۰ درصد.
           - آرایش ماژول‌ها: سری (افزایش ولتاژ با جریان ثابت)، موازی (افزایش جریان با ولتاژ ثابت)، و آرایش سری-موازی عملی (موازی‌سازی رشته‌های سری؛ سری‌کردن جفت‌های موازی به دلیل ضریب اطمینان پایین کاربرد ندارد).
           - تجهیزات نیروگاه خورشیدی: اینورتر (تبدیل DC به باس AC با MPPT)، سازه (ثابت با زاویه جغرافیایی، ردیاب تک‌محوره روزانه، ردیاب دومحوره روزانه و فصلی با بیشترین تولید ولی کمتر از دو برابر تک‌محوره)، ترانسفورماتور افزاینده MV (۲۰/۳۳ کیلوولت)، کمباینرباکس DC و دیود بای‌پس.
           - پیکربندی‌ها: متصل به شبکه (طراحی بر مبنای تابستان، باتری اختیاری)، مستقل از شبکه (طراحی بر مبنای زمستان، باتری الزامی با بیشترین هزینه اولیه و تعویض دوره‌ای + ژنراتور اضطراری) و پمپاژ آب با موتور DC.
           - نکات بهره‌برداری کلیدی: برخلاف تصور عموم افزایش دمای محیط و داغ‌شدن سلول بازده را کاهش می‌دهد؛ سایه حتی روی ۱ سلول راندمان را به شدت پایین می‌آورد (استفاده از دیود بای‌پس)؛ روزهای ابری و گردوغبار کویر بازده را کم می‌کنند و شستشوی دوره‌ای الزامی است.
        ۵) کتابخانه، بارکد، واژه‌نامه نیروگاه (۶۳ اصطلاح شامل ACC, ACS, Air Intake, CCB, CCR, CCW, COD, ECA, EPC, LCC, Lockout, MSDS, P&ID, Permit, Rack In/Out, SCADA, SLD, Standstill, Synchronization, Trip, Turning Gear, Unloading) و کدگذاری تجهیزات (CH-MIN, CH-PEL, CH-DRI, CH-STL, CH-CCPP, CH-SOL).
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
