package com.example.ai

import android.content.Context
import android.util.Log
import com.example.data.FirebaseSyncRepository
import kotlinx.coroutines.tasks.await

private const val SUB_TAG = "GoogleAiSubscription"

enum class GoogleAiSubscriptionTier(
  val level: Int,
  val labelFa: String,
  val shortPaidBadgeFa: String,
  val priceHintFa: String,
  val requiresPaidPlan: Boolean,
) {
  FREE(
    level = 0,
    labelFa = "رایگان",
    shortPaidBadgeFa = "رایگان",
    priceHintFa = "بدون نیاز به اشتراک • فعال با Firebase AI Logic",
    requiresPaidPlan = false,
  ),
  PLUS(
    level = 1,
    labelFa = "Google AI Plus",
    shortPaidBadgeFa = "پولی • پلاس",
    priceHintFa = "اشتراک Google AI Plus ($4.99/ماه)",
    requiresPaidPlan = true,
  ),
  PRO(
    level = 2,
    labelFa = "Google AI Pro",
    shortPaidBadgeFa = "پولی • پرو",
    priceHintFa = "اشتراک Google AI Pro ($19.99/ماه)",
    requiresPaidPlan = true,
  ),
  ULTRA(
    level = 3,
    labelFa = "Google AI Ultra",
    shortPaidBadgeFa = "پولی • اولترا",
    priceHintFa = "اشتراک Google AI Ultra ($99.99+/ماه)",
    requiresPaidPlan = true,
  ),
}

enum class GoogleAiCapability(val labelFa: String) {
  CHAT("چت و تحلیل"),
  REASONING("استدلال عمیق"),
  IMAGE_GEN("تولید تصویر"),
  TTS("گویندگی / صدا"),
}

data class GoogleAiModelSpec(
  val id: String,
  val titleFa: String,
  val descFa: String,
  val tier: GoogleAiSubscriptionTier,
  val capability: GoogleAiCapability,
  val supportsChat: Boolean,
  val supportsMinimalThinking: Boolean = false,
)

data class GoogleAiAccountEntitlement(
  val isSignedIn: Boolean,
  val email: String,
  val displayName: String,
  val verifiedTier: GoogleAiSubscriptionTier,
  val sourceNoteFa: String,
  val checkedAtMillis: Long,
)

val GOOGLE_AI_ALL_MODELS: List<GoogleAiModelSpec> =
  listOf(
    // --- Free Tier (رایگان) ---
    GoogleAiModelSpec(
      id = "gemini-4-hydrogen",
      titleFa = "جمنای ۴ هیدروژن",
      descFa = "پیش‌فرض هوشمند با Failover خودکار • تحلیل دقیق فنی نیروگاه، معدن و فولاد",
      tier = GoogleAiSubscriptionTier.FREE,
      capability = GoogleAiCapability.CHAT,
      supportsChat = true,
      supportsMinimalThinking = false,
    ),
    GoogleAiModelSpec(
      id = "gemini-4-helium",
      titleFa = "جمنای ۴ هلیوم",
      descFa = "نسل جدید فوق سریع و سبک گوگل • ایده‌آل برای پاسخ‌های فوری، مکالمه روزمره و جستجوی مهندسی",
      tier = GoogleAiSubscriptionTier.FREE,
      capability = GoogleAiCapability.CHAT,
      supportsChat = true,
      supportsMinimalThinking = true,
    ),
    GoogleAiModelSpec(
      id = "gemini-3.5-flash-lite",
      titleFa = "جمنای ۳.۵ فلش لایت",
      descFa = "فوق سریع و کم‌مصرف • بهترین گزینه برای پاسخ فوری و پشتیبان (Fallback)",
      tier = GoogleAiSubscriptionTier.FREE,
      capability = GoogleAiCapability.CHAT,
      supportsChat = true,
      supportsMinimalThinking = true,
    ),
    GoogleAiModelSpec(
      id = "gemini-3.8-flash",
      titleFa = "جمنای ۳.۸ فلش",
      descFa = "متعادل و پایدار • مناسب چت مهندسی، خلاصه‌سازی و راهنما",
      tier = GoogleAiSubscriptionTier.FREE,
      capability = GoogleAiCapability.CHAT,
      supportsChat = true,
      supportsMinimalThinking = false,
    ),
    GoogleAiModelSpec(
      id = "gemini-3.1-flash-tts-preview",
      titleFa = "جمنای ۳.۱ فلش TTS (صدا و گویندگی)",
      descFa = "تبدیل متن به گفتار فارسی و انگلیسی • فعال به‌صورت داخلی در گوینده برنامه",
      tier = GoogleAiSubscriptionTier.FREE,
      capability = GoogleAiCapability.TTS,
      supportsChat = false,
      supportsMinimalThinking = false,
    ),

    // --- Paid • Google AI Plus (پولی • پلاس) ---
    GoogleAiModelSpec(
      id = "gemini-3.1-flash-lite-image",
      titleFa = "جمنای ۳.۱ فلش لایت ایمیج (Nano Banana 2 Lite)",
      descFa = "تولید و ویرایش سریع تصویر با تأخیر پایین (نیازمند طرح پولی Blaze / Plus)",
      tier = GoogleAiSubscriptionTier.PLUS,
      capability = GoogleAiCapability.IMAGE_GEN,
      supportsChat = false,
      supportsMinimalThinking = false,
    ),

    // --- Paid • Google AI Pro (پولی • پرو) ---
    GoogleAiModelSpec(
      id = "gemini-4-argon",
      titleFa = "جمنای ۴ آرگون",
      descFa = "قدرت استدلال چندمرحله‌ای بالا • تحلیل عمیق داده‌ها و اسناد مهندسی",
      tier = GoogleAiSubscriptionTier.PRO,
      capability = GoogleAiCapability.REASONING,
      supportsChat = true,
      supportsMinimalThinking = false,
    ),
    GoogleAiModelSpec(
      id = "gemini-4-neon",
      titleFa = "جمنای ۴ نئون",
      descFa = "مدل پیشرفته مرزی گوگل • استدلال قوی، کدنویسی و تحلیل تخصصی اسناد",
      tier = GoogleAiSubscriptionTier.PRO,
      capability = GoogleAiCapability.REASONING,
      supportsChat = true,
      supportsMinimalThinking = false,
    ),
    GoogleAiModelSpec(
      id = "gemini-nano-banana-2.1",
      titleFa = "جمنای نانو بنانا ۲.۱ (ساخت تصویر پیش‌فرض)",
      descFa = "تولید و ویرایش تصویر چندوجهی از متن، تصویر و PDF (نیازمند طرح Blaze / Pro)",
      tier = GoogleAiSubscriptionTier.PRO,
      capability = GoogleAiCapability.IMAGE_GEN,
      supportsChat = false,
      supportsMinimalThinking = false,
    ),
    GoogleAiModelSpec(
      id = "gemini-3-pro-image",
      titleFa = "جمنای ۳ پرو ایمیج (Nano Banana Pro)",
      descFa = "تولید تصویر با کیفیت استودیویی و متن خوانا (نیازمند طرح Blaze / Pro)",
      tier = GoogleAiSubscriptionTier.PRO,
      capability = GoogleAiCapability.IMAGE_GEN,
      supportsChat = false,
      supportsMinimalThinking = false,
    ),

    // --- Paid • Google AI Ultra (پولی • اولترا) ---
    GoogleAiModelSpec(
      id = "gemini-4-carbon",
      titleFa = "جمنای ۴ کربن",
      descFa = "قدرتمندترین مدل استدلالی و کدنویسی سنگین گوگل با پنجره زمینه عظیم",
      tier = GoogleAiSubscriptionTier.ULTRA,
      capability = GoogleAiCapability.REASONING,
      supportsChat = true,
      supportsMinimalThinking = false,
    ),
  )

object GoogleAiSubscriptionHelper {

  const val GOOGLE_AI_PLANS_URL = "https://one.google.com/about/plans"

  val otherActiveGoogleAiEngines: List<Pair<String, String>> =
    listOf(
      "Firebase AI Logic + App Check" to "اتصال مستقیم و امن به مدل‌های گوگل بدون نیاز به کلید API",
      "Gemini Cloud TTS (gemini-3.1-flash-tts-preview)" to "گوینده ابری فارسی و انگلیسی داخلی در تمام پاسخ‌ها و راهنما",
      "Google ML Kit Barcode Scanning" to "تشخیص زنده و هوشمند بارکدهای خطی و QR در پورتال تجهیزات",
    )

  fun findModel(modelId: String): GoogleAiModelSpec =
    GOOGLE_AI_ALL_MODELS.firstOrNull { it.id == modelId } ?: GOOGLE_AI_ALL_MODELS.first()

  fun isModelUnlocked(
    model: GoogleAiModelSpec,
    activeTier: GoogleAiSubscriptionTier,
  ): Boolean = model.tier.level <= activeTier.level

  fun parseTierFromServerValue(raw: String?): GoogleAiSubscriptionTier {
    val norm = raw?.trim()?.lowercase().orEmpty()
    return when {
      "ultra" in norm -> GoogleAiSubscriptionTier.ULTRA
      "pro" in norm -> GoogleAiSubscriptionTier.PRO
      "plus" in norm -> GoogleAiSubscriptionTier.PLUS
      else -> GoogleAiSubscriptionTier.FREE
    }
  }

  /**
   * Reads signed-in Google account state from FirebaseAuth and checks for any
   * server-verified `aiSubscriptionTier` field in Firestore `users/{uid}`.
   * Note: Google does not expose a client-side API for personal Google One
   * (AI Plus / Pro / Ultra) subscriptions via Google Sign-In alone, so absent
   * a server-assigned entitlement, accounts default honestly to FREE.
   */
  suspend fun checkSignedInEntitlement(context: Context): GoogleAiAccountEntitlement {
    val user = FirebaseSyncRepository.currentUser()
    val now = System.currentTimeMillis()
    if (user == null) {
      return GoogleAiAccountEntitlement(
        isSignedIn = false,
        email = "",
        displayName = "",
        verifiedTier = GoogleAiSubscriptionTier.FREE,
        sourceNoteFa =
          "وارد حساب گوگل نشده‌اید. مدل‌های رایگان جمنای بدون نیاز به ورود فعال هستند؛ برای بررسی اشتراک پولی، وارد حساب گوگل شوید.",
        checkedAtMillis = now,
      )
    }

    var detectedTier = GoogleAiSubscriptionTier.FREE
    var serverChecked = false
    runCatching {
      val doc = FirebaseSyncRepository.firestore(context).collection("users").document(user.uid).get().await()
      serverChecked = true
      val serverRaw = doc.getString("aiSubscriptionTier") ?: doc.getString("googleAiTier")
      detectedTier = parseTierFromServerValue(serverRaw)
    }.onFailure { e ->
      Log.w(SUB_TAG, "Could not verify Firestore AI entitlement for uid=${user.uid}: ${e.localizedMessage}")
    }

    val note =
      if (detectedTier != GoogleAiSubscriptionTier.FREE) {
        "اشتراک ${detectedTier.labelFa} (${detectedTier.shortPaidBadgeFa}) از سرور حساب شما تأیید شد."
      } else if (serverChecked) {
        "حساب گوگل تأیید شد؛ مجوز پولی (پلاس/پرو/اولترا) روی سرور ثبت نشده است. به‌دلیل محدودیت API گوگل، اپلیکیشن‌های جانبی نمی‌توانند اشتراک شخصی Google One را مستقیم بخوانند، بنابراین سطح فعال فعلی «رایگان» است."
      } else {
        "حساب گوگل فعال است، اما ارتباط با سرور برای بررسی اشتراک برقرار نشد؛ فعلاً سطح «رایگان» فعال است."
      }

    return GoogleAiAccountEntitlement(
      isSignedIn = true,
      email = user.email.orEmpty(),
      displayName = user.displayName.orEmpty(),
      verifiedTier = detectedTier,
      sourceNoteFa = note,
      checkedAtMillis = now,
    )
  }
}
