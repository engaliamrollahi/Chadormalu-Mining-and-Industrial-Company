package com.example.model

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class NewsCategory(val key: String, val labelFa: String) {
  ALL("all", "همه"),
  MINING("mining", "معدن و فراوری"),
  STEEL("steel", "فولاد و صنعت"),
  POWER("power", "انرژی و نیروگاه"),
  ANNOUNCEMENT("announcement", "اطلاعیه‌ها"),
}

enum class NewsSourceMode(val labelFa: String) {
  LIVE_ONLINE("آنلاین • به‌روزرسانی زنده"),
  LOCAL_CACHE("کش محلی • آفلاین"),
  DEFAULT_PUBLIC_INFO("فهرست پایه اطلاعات عمومی"),
}

@Serializable
data class NewsArticleItem(
  val id: String,
  val titleFa: String,
  val summaryFa: String,
  val category: String = "announcement",
  val publishedDateFa: String,
  val sourceNameFa: String,
  val sourceUrl: String = "",
  val isPinned: Boolean = false,
) {
  fun resolvedCategory(): NewsCategory =
    NewsCategory.entries.firstOrNull { it.key.equals(category, ignoreCase = true) } ?: NewsCategory.ANNOUNCEMENT
}

@Serializable
data class NewsFeedPayload(
  val schemaVersion: Int = 1,
  val updatedAtFa: String = "",
  val updatedAtIso: String = "",
  val noticeFa: String = "",
  val items: List<NewsArticleItem> = emptyList(),
)

data class CompanyNewsResult(
  val articles: List<NewsArticleItem>,
  val mode: NewsSourceMode,
  val updatedAtLabel: String,
  val statusMessageFa: String,
  val errorDetailFa: String? = null,
)

/**
 * مخزن اخبار و اطلاعیه‌های شرکت معدنی و صنعتی چادرملو (کچاد).
 * منبع آنلاین قابل ویرایش توسط مدیر مخزن در مسیر `dlc/news/news_feed.json` در گیت‌هاب.
 * در صورت نبود اینترنت، از آخرین کش ذخیره‌شده و سپس فهرست پایه عمومی با برچسب شفاف استفاده می‌شود.
 */
object CompanyNewsRepository {

  const val NEWS_FEED_URL =
    "https://raw.githubusercontent.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company/main/dlc/news/news_feed.json"

  private const val CACHE_FILE_NAME = "company_news_cache.json"

  private val jsonParser =
    Json {
      ignoreUnknownKeys = true
      isLenient = true
      coerceInputValues = true
    }

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  /**
   * فقط نشانی‌های ایمن HTTPS برای باز کردن در مرورگر مجاز هستند.
   */
  fun isSafeExternalUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    return trimmed.startsWith("https://", ignoreCase = true) && !trimmed.contains(" ")
  }

  /**
   * پارس خالص JSON قابل تست در JVM بدون وابستگی به `org.json` اندروید.
   */
  fun parseNewsFeedJson(rawJson: String): NewsFeedPayload {
    val trimmed = rawJson.trim()
    require(trimmed.startsWith("{")) { "ساختار JSON معتبر نیست" }
    val payload = jsonParser.decodeFromString(NewsFeedPayload.serializer(), trimmed)
    val safeItems =
      payload.items
        .filter { it.id.isNotBlank() && it.titleFa.isNotBlank() }
        .map { item ->
          if (item.sourceUrl.isBlank() || isSafeExternalUrl(item.sourceUrl)) item
          else item.copy(sourceUrl = "")
        }
        .sortedByDescending { it.isPinned }
    return payload.copy(items = safeItems)
  }

  val defaultPublicArticles: List<NewsArticleItem> =
    listOf(
      NewsArticleItem(
        id = "ch_pub_01",
        titleFa = "اطلاعیه‌های رسمی مجامع، تولید ماهانه و گزارش‌های مالی کچاد در کدال",
        summaryFa =
          "برای مشاهده گزارش‌های رسمی فعالیت ماهانه، صورت‌های مالی حسابرسی‌شده و افشاهای بااهمیت شرکت معدنی و صنعتی چادرملو می‌توانید به‌صورت مستقیم به صفحه ناشر در سامانه کدال مراجعه کنید.",
        category = "announcement",
        publishedDateFa = "به‌روزرسانی رسمی",
        sourceNameFa = "سامانه کدال (Codal)",
        sourceUrl = "https://codal.ir",
        isPinned = true,
      ),
      NewsArticleItem(
        id = "ch_pub_02",
        titleFa = "دسترسی به وبگاه رسمی شرکت معدنی و صنعتی چادرملو",
        summaryFa =
          "اخبار سازمانی، اطلاعیه‌های روابط عمومی، پروژه‌های توسعه‌ای معدن و صنعت و معرفی شرکت‌های تابعه گروه چادرملو در وبگاه رسمی شرکت منتشر می‌شود.",
        category = "announcement",
        publishedDateFa = "پورتال رسمی",
        sourceNameFa = "وبگاه چادرملو",
        sourceUrl = "https://www.chadormalu.com",
        isPinned = true,
      ),
      NewsArticleItem(
        id = "ch_pub_03",
        titleFa = "توسعه ظرفیت انرژی‌های تجدیدپذیر و نیروگاه‌های خورشیدی چادرملو",
        summaryFa =
          "مجموعه چادرملو در راستای کاهش ناترازی برق و پایداری انرژی واحدهای معدنی و فولادی، سبد نیروگاه‌های خورشیدی خود را در استان یزد (امید، پرتو، بهاباد و خضرآباد) در کنار سیکل ترکیبی سرو توسعه داده است.",
        category = "power",
        publishedDateFa = "اطلاعات عمومی",
        sourceNameFa = "پورتال شرکت چادرملو",
        sourceUrl = "https://www.chadormalu.com",
      ),
      NewsArticleItem(
        id = "ch_pub_04",
        titleFa = "زنجیره کامل معدن تا فولاد در مجتمع‌های ساغند و اردکان",
        summaryFa =
          "مجتمع معدنی و صنعتی چادرملو با ۵ خط کنسانتره‌سازی، واحد سنگ‌آهن دانه‌بندی، گندله‌سازی اردکان، احیا مستقیم (DRI) و فولادسازی شمش یکی از ارکان اصلی زنجیره فولاد کشور به شمار می‌رود.",
        category = "steel",
        publishedDateFa = "اطلاعات عمومی",
        sourceNameFa = "معرفی عمومی کچاد",
        sourceUrl = "https://www.chadormalu.com",
      ),
      NewsArticleItem(
        id = "ch_pub_05",
        titleFa = "تأمین خوراک واحدهای گندله‌سازی و پایداری عملیات معدن روباز",
        summaryFa =
          "برنامه‌ریزی استخراج معدن روباز سنگ‌آهن در ۱۸۰ کیلومتری شمال شرقی یزد و حمل ریلی کنسانتره به مجتمع صنعتی اردکان، محور اصلی استمرار تولید زنجیره آهن و فولاد است.",
        category = "mining",
        publishedDateFa = "اطلاعات عمومی",
        sourceNameFa = "معرفی عمومی کچاد",
        sourceUrl = "https://www.chadormalu.com",
      ),
      NewsArticleItem(
        id = "ch_pub_06",
        titleFa = "اطلاعات معاملات و شاخص سهم «کچاد» در بورس اوراق بهادار تهران",
        summaryFa =
          "جزئیات قیمت، حجم معاملات و پیام‌های ناظر بازار درباره نماد «کچاد» از طریق سامانه مدیریت فناوری بورس تهران در دسترس سهامداران و همکاران قرار دارد.",
        category = "announcement",
        publishedDateFa = "مرجع بازار سرمایه",
        sourceNameFa = "TSETMC",
        sourceUrl = "https://www.tsetmc.com",
      ),
    )

  /**
   * بارگذاری فوری از کش محلی (یا فهرست پایه عمومی) قبل از تلاش آنلاین.
   */
  fun loadInitialCachedOrDefault(context: Context): CompanyNewsResult {
    val cacheFile = File(context.filesDir, CACHE_FILE_NAME)
    if (cacheFile.exists() && cacheFile.length() > 8L) {
      val parsed = runCatching { parseNewsFeedJson(cacheFile.readText(Charsets.UTF_8)) }.getOrNull()
      if (parsed != null && parsed.items.isNotEmpty()) {
        val label = parsed.updatedAtFa.ifBlank { formatTimestamp(cacheFile.lastModified()) }
        return CompanyNewsResult(
          articles = parsed.items,
          mode = NewsSourceMode.LOCAL_CACHE,
          updatedAtLabel = label,
          statusMessageFa = "نمایش آخرین اخبار ذخیره‌شده روی گوشی ($label)؛ برای دریافت نسخه زنده دکمه به‌روزرسانی را بزنید.",
        )
      }
    }
    return CompanyNewsResult(
      articles = defaultPublicArticles,
      mode = NewsSourceMode.DEFAULT_PUBLIC_INFO,
      updatedAtLabel = "اطلاعات پایه عمومی",
      statusMessageFa = "نمایش اطلاعیه‌ها و مراجع رسمی پایه؛ برای دریافت فید آنلاین روی «به‌روزرسانی آنلاین» بزنید.",
    )
  }

  /**
   * دریافت آنلاین فید اخبار از گیت‌هاب (`dlc/news/news_feed.json`) با ذخیره کش محلی.
   */
  suspend fun refreshOnline(context: Context): CompanyNewsResult =
    withContext(Dispatchers.IO) {
      try {
        val request =
          Request.Builder()
            .url("$NEWS_FEED_URL?t=${System.currentTimeMillis() / 60000L}")
            .header("Accept", "application/json")
            .header("Cache-Control", "no-cache")
            .build()

        httpClient.newCall(request).execute().use { response ->
          if (!response.isSuccessful) {
            throw IllegalStateException("کد پاسخ سرور: HTTP ${response.code}")
          }
          val body = response.body?.string().orEmpty()
          val payload = parseNewsFeedJson(body)
          if (payload.items.isEmpty()) {
            throw IllegalStateException("فایل اخبار خالی است.")
          }
          runCatching {
            File(context.filesDir, CACHE_FILE_NAME).writeText(body, Charsets.UTF_8)
          }
          val label = payload.updatedAtFa.ifBlank { formatTimestamp(System.currentTimeMillis()) }
          CompanyNewsResult(
            articles = payload.items,
            mode = NewsSourceMode.LIVE_ONLINE,
            updatedAtLabel = label,
            statusMessageFa = "به‌روزرسانی آنلاین با موفقیت انجام شد • ${payload.items.size} خبر و اطلاعیه فعال",
          )
        }
      } catch (e: Exception) {
        val fallback = loadInitialCachedOrDefault(context)
        val reason = e.message?.take(120) ?: "عدم دسترسی به شبکه"
        fallback.copy(
          statusMessageFa =
            when (fallback.mode) {
              NewsSourceMode.LOCAL_CACHE -> "به‌روزرسانی آنلاین ناموفق بود؛ نمایش آخرین کش محلی."
              else -> "دریافت آنلاین انجام نشد؛ نمایش فهرست پایه و مراجع رسمی."
            },
          errorDetailFa = reason,
        )
      }
    }

  private fun formatTimestamp(epochMs: Long): String {
    if (epochMs <= 0L) return "نامشخص"
    return runCatching {
      SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(epochMs))
    }.getOrDefault("نامشخص")
  }
}
