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
        ۴) نیروگاه خورشیدی امید چادرملو (۱۰ مگاواتی در ۳۰ هکتار اردکان + طرح‌های خضرآباد و بهاباد) و اصول مهندسی و نگهداری خورشیدی:
           - تجهیزات نیروگاه ۱۰ مگاواتی: ۲۰۲ ردیف (۲۸٬۶۸۴ پنل Half-Cell برندهای Trina 345/505/535W و Jention 550W)، ۲۰۲ اینورتر KACO 60.0TL3 (شروع تزریق در ۶۷۰ ولت DC)، ۲۳۴٬۰۰۰ متر کابل DC برند HIS Solar، ۵۰ کمباینرباکس ACCB در بلوک‌های BL1 تا BL5 و مسیرهای ۱ تا ۳ (باکسی ۳۴: BL4-ACCB 137 و ۵۰: BL1-ACCB 202 فاقد کلید زاپاس)، ۵ ترانس ۲۵۰۰ kVA (۴۰۰V/۲۰kV ایران‌ترانسفو) با پست کامپکت ۷ سلولی زنگان‌پارس، ۱۰ دیتالاگر Meteo Control و ۱ ایستگاه هواشناسی Lufft.
           - سیستم ردیاب خورشیدی (DEGER): ۴۰۳ موتور/گیربکس EKS1، ۲۰۴ کنترلر EK-S1 (ریست با اتصال پین‌های ۷ و ۸)، ۲۰۴ سنسور نور MLD، ۴۰۳ سنسور زاویه Inclination و ۳ سنسور باد/برف D100 (موقعیت امن ۵۵° در باد >۱۲ m/s و بازگشت خودکار با پایداری باد <۸ m/s).
           - ۱۲ رویه عیب‌یابی میدانی و پست: اختلاف زاویه ردیاب >۲۰° (خطای سنسور شیب یا MLD بین ساعت ۱۱ تا ۱۳ و هوای ابری)، ریست پراکنده Safe Position 55° در مسیر ۲ و ۳ (بررسی D100 در BL3-R21 و BL5-R31)، قطعی پایش ردیاب‌ها در IPC (بررسی ماژول USB آبی در پست ۴ و ۵ و RTU)، قطعی اینورتر در IPC (سوکت شبکه داخل KACO و فیبر)، عیب‌یابی DC Arc (ایمنی کامل، قطع ACCB و روتاری اینورتر، باز کردن درب با آچار T، تست فیوز فقط در رشته مثبت، نجات ۹۹٪ با بازرسی MC4 و بستن کابل به یاتاقان)، زمان‌بندی دستی بارش (۶–۱۲: ۳۰°، ۱۲–۲۱: ۹۰°، >۲۱: ۰° با قفل دو ضامن T)، هشدار برف (۰°)، بازبینی کلمپ‌ها در ساعت ۱۴ (تفاوت زاویه ۰° و ۱۰۵°)، و ایزوله/برقدار کردن ترانس ۲۵۰۰ kVA (قطع رنج‌وایرهای ورودی، اتصال ارت، بازدید روغن/بوخهلتز، و فرمان‌های CB Open/Close و Close Command LV).
           - دستگاه شستشوی سولارواش (سی‌پی‌جی پارس روی تراکتور تبریز ۴۷۵): دارای ۶ جک هیدرولیک (جک ۱ بالابر بوم تا ۱۹۰ سانت، جک ۲ زاویه با میکروسوییچ، جک ۳ و ۴ برس ۱ و ۲، جک ۵ شیفتر، جک ۶ باز و بسته کردن ۳۵°–۷۵°)، PLC زیمنس + HMI سیماتیک، ۲ سنسور آلتراسونیک جلو و عقب، ریموت کنترل رادیویی ۸ کلیده، شستشو فقط با آب مقطر/پرمیت، ΔT≤10°C، منع کار در باد >۱۰ m/s و مسیرهای گل‌آلود پس از بارش، الزام گریس‌کاری روزانه جک‌ها و پین‌های زنجیر هر ۱۲ ساعت و اخذ مجوز کار در سامانه پارسه.
           - اصول مهندسی پایه: تولید مستقیم (PV سیلیکون با دیود، Rsh و Rs، Voc≈0.7V، کاهش بازده با افزایش دما و سایه‌افتادگی) و غیرمستقیم (حرارتی-خورشیدی)، پیکربندی‌های On-Grid، Off-Grid و پمپاژ DC.
        ۵) کتابخانه، بارکد، واژه‌نامه نیروگاه (۷۵ اصطلاح شامل ACC, ACCB, ACS, Buchholz Relay, CCB, CCR, CCW, COD, DC Arc, ECA, EPC, Half-Cell, Hydraulic Motor, LCC, Lockout, Microswitch, MLD, MSDS, P&ID, Permit, Permeate Water, Rack In/Out, Safe Position 55°, SCADA, Single-Axis Tracker, SLD, Solar Wash, Standstill, Synchronization, Trip, Turning Gear, Ultrasonic Sensor, Unloading) و کدگذاری تجهیزات (CH-MIN, CH-PEL, CH-DRI, CH-STL, CH-CCPP, CH-SOL).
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
