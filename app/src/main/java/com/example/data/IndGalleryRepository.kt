package com.example.data

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class IndGalleryPhoto(
  val imageUrl: String,
  val title: String,
  val sectionTag: String,
  val sourcePageUrl: String,
)

data class IndGallerySyncState(
  val photos: List<IndGalleryPhoto> = emptyList(),
  val isLoading: Boolean = false,
  val lastSyncedMillis: Long = 0L,
  val errorMessage: String? = null,
)

object IndGalleryRepository {
  private const val PREFS_NAME = "chadormalu_ind_gallery_cache"
  private const val KEY_PHOTOS_JSON = "photos_json"
  private const val KEY_LAST_SYNCED = "last_synced_ms"
  private const val PRIMARY_GALLERY_URL = "https://ind.chadormalu.ir/gallery"
  private val FALLBACK_GALLERY_URLS =
    listOf(
      "https://ind.chadormalu.ir/gallery",
      "http://ind.chadormalu.ir/gallery",
      "https://www.ind.chadormalu.ir/gallery",
      "https://ind.chadormalu.ir",
    )

  private val _state = MutableStateFlow(IndGallerySyncState())
  val state: StateFlow<IndGallerySyncState> = _state.asStateFlow()

  @Volatile private var loadedCache = false

  fun ensureLoadedFromCache(context: Context) {
    if (loadedCache) return
    synchronized(this) {
      if (loadedCache) return
      loadedCache = true
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val raw = prefs.getString(KEY_PHOTOS_JSON, null)
      val lastMs = prefs.getLong(KEY_LAST_SYNCED, 0L)
      if (!raw.isNullOrBlank()) {
        val parsed = deserializePhotos(raw)
        if (parsed.isNotEmpty()) {
          _state.value = IndGallerySyncState(photos = parsed, lastSyncedMillis = lastMs)
        }
      }
    }
  }

  suspend fun syncGallery(
    context: Context,
    forceRefresh: Boolean = false,
  ): Result<List<IndGalleryPhoto>> {
    ensureLoadedFromCache(context)
    val current = _state.value
    if (!forceRefresh && current.photos.isNotEmpty() && System.currentTimeMillis() - current.lastSyncedMillis < 6 * 3600_000L) {
      return Result.success(current.photos)
    }

    _state.value = current.copy(isLoading = true, errorMessage = null)
    return withContext(Dispatchers.IO) {
      val collected = linkedMapOf<String, IndGalleryPhoto>()
      var lastError: String? = null
      var succeededPage: String? = null

      for (candidate in FALLBACK_GALLERY_URLS) {
        val fetchRes = fetchHtml(candidate)
        val html = fetchRes.getOrNull()
        if (html.isNullOrBlank()) {
          lastError = fetchRes.exceptionOrNull()?.localizedMessage ?: lastError
          continue
        }
        succeededPage = candidate
        extractPhotosFromHtml(html, candidate).forEach { photo ->
          collected.putIfAbsent(photo.imageUrl, photo)
        }
        // Also inspect up to 6 sub-album gallery links found on /gallery
        val subLinks = extractSubGalleryLinks(html, candidate).take(6)
        for (subUrl in subLinks) {
          val subHtml = fetchHtml(subUrl).getOrNull() ?: continue
          extractPhotosFromHtml(subHtml, subUrl).forEach { photo ->
            collected.putIfAbsent(photo.imageUrl, photo)
          }
        }
        if (collected.isNotEmpty()) break
      }

      val resultList = collected.values.toList()
      if (resultList.isNotEmpty()) {
        val now = System.currentTimeMillis()
        saveCache(context, resultList, now)
        _state.value =
          IndGallerySyncState(
            photos = resultList,
            isLoading = false,
            lastSyncedMillis = now,
            errorMessage = null,
          )
        Result.success(resultList)
      } else {
        val errMsg =
          when {
            succeededPage != null ->
              "صفحه $succeededPage باز شد اما تصویر مستقیمی در HTML استاتیک یافت نشد؛ می‌توانید با دکمه مرورگر وارد گالری شوید."
            !lastError.isNullOrBlank() ->
              "عدم دسترسی مستقیم به ind.chadormalu.ir/gallery ($lastError). در صورت استفاده از VPN آن را موقتاً خاموش کنید یا با مرورگر باز کنید."
            else ->
              "امکان دریافت تصاویر از ind.chadormalu.ir/gallery وجود ندارد. اتصال اینترنت داخلی را بررسی کنید."
          }
        _state.value =
          _state.value.copy(
            isLoading = false,
            errorMessage = errMsg,
          )
        Result.failure(IllegalStateException(errMsg))
      }
    }
  }

  fun findPhotosForUnit(
    unitId: String,
    photos: List<IndGalleryPhoto> = _state.value.photos,
  ): List<IndGalleryPhoto> {
    if (photos.isEmpty()) return emptyList()
    val keywords =
      when (unitId) {
        "combined_cycle" -> listOf("نیروگاه", "سیکل", "سرو", "توربین", "power", "ccpp", "turbine", "hrsg")
        "solar", "solar_omid", "solar_parto", "solar_bahabad", "solar_khezrabad" ->
          listOf("خورشیدی", "سولار", "solar", "امید", "پرتو", "بهاباد", "خضرآباد", "pv")
        "mining" -> listOf("معدن", "ساغند", "کنسانتره", "mining", "mine", "آپاتیت")
        "pelletizing" -> listOf("گندله", "احیا", "احیاء", "اسفنجی", "pellet", "dri", "midrex")
        "steelmaking", "company_arfa", "company_ghadir", "company_sarmad" ->
          listOf("فولاد", "شمش", "نورد", "steel", "arfa", "ghadir", "ارفع", "غدیر", "کوره")
        "company_arfa_substation" -> listOf("پست", "برق", "ترانس", "substation", "230", "400")
        else -> listOf("مجتمع", "صنعتی", "چادرملو", "chadormalu", "ind")
      }
    val matched =
      photos.filter { photo ->
        val haystack = "${photo.title} ${photo.sectionTag} ${photo.imageUrl}".lowercase()
        keywords.any { kw -> haystack.contains(kw.lowercase()) }
      }
    return if (matched.isNotEmpty()) matched else photos.take(6)
  }

  fun primaryPhotoUrlForUnit(unitId: String): String? =
    findPhotosForUnit(unitId).firstOrNull()?.imageUrl

  fun registerWebViewCapturedPhotos(
    context: Context,
    entries: List<Pair<String, String>>,
    sourcePageUrl: String,
  ) {
    if (entries.isEmpty()) return
    ensureLoadedFromCache(context)
    val merged = linkedMapOf<String, IndGalleryPhoto>()
    _state.value.photos.forEach { merged.putIfAbsent(it.imageUrl, it) }
    var addedCount = 0
    entries.forEach { (url, alt) ->
      val cleanUrl = url.trim()
      if (cleanUrl.startsWith("http", ignoreCase = true) && !isUiNoiseImage(cleanUrl)) {
        val cleanTitle = alt.trim().ifBlank { deriveTitleFromUrl(cleanUrl) }
        val photo =
          IndGalleryPhoto(
            imageUrl = cleanUrl,
            title = cleanTitle,
            sectionTag = inferSectionTag("$cleanTitle $cleanUrl"),
            sourcePageUrl = sourcePageUrl,
          )
        if (merged.putIfAbsent(cleanUrl, photo) == null) {
          addedCount++
        }
      }
    }
    if (addedCount > 0) {
      val list = merged.values.toList()
      val now = System.currentTimeMillis()
      saveCache(context, list, now)
      _state.value =
        IndGallerySyncState(
          photos = list,
          isLoading = false,
          lastSyncedMillis = now,
          errorMessage = null,
        )
    }
  }

  private fun fetchHtml(urlString: String): Result<String> =
    runCatching {
      val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        connectTimeout = 9000
        readTimeout = 10000
        instanceFollowRedirects = true
        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) ChadormaluApp/35.0")
        setRequestProperty("Accept", "text/html,application/xhtml+xml")
      }
      try {
        val code = conn.responseCode
        if (code !in 200..299) error("HTTP $code")
        BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
      } finally {
        conn.disconnect()
      }
    }

  private fun extractPhotosFromHtml(
    html: String,
    baseUrl: String,
  ): List<IndGalleryPhoto> {
    val results = linkedMapOf<String, IndGalleryPhoto>()
    val imgRegex = Regex("<img\\b[^>]*>", RegexOption.IGNORE_CASE)
    val anchorImgRegex = Regex("<a\\b[^>]*href\\s*=\\s*[\"']([^\"']+\\.(?:jpe?g|png|webp)(?:\\?[^\"']*)?)[\"'][^>]*>", RegexOption.IGNORE_CASE)

    for (match in imgRegex.findAll(html)) {
      val tag = match.value
      val rawSrc =
        extractAttr(tag, "data-src")
          ?: extractAttr(tag, "data-original")
          ?: extractAttr(tag, "data-lazy-src")
          ?: extractAttr(tag, "src")
          ?: continue
      val absUrl = resolveUrl(baseUrl, rawSrc) ?: continue
      if (isUiNoiseImage(absUrl)) continue
      val alt =
        extractAttr(tag, "alt")?.trim().orEmpty()
          .ifBlank { extractAttr(tag, "title")?.trim().orEmpty() }
          .ifBlank { deriveTitleFromUrl(absUrl) }
      val section = inferSectionTag("$alt $absUrl")
      results.putIfAbsent(
        absUrl,
        IndGalleryPhoto(
          imageUrl = absUrl,
          title = alt,
          sectionTag = section,
          sourcePageUrl = baseUrl,
        ),
      )
    }

    for (match in anchorImgRegex.findAll(html)) {
      val href = match.groupValues.getOrNull(1) ?: continue
      val absUrl = resolveUrl(baseUrl, href) ?: continue
      if (isUiNoiseImage(absUrl)) continue
      val title = extractAttr(match.value, "title")?.trim().orEmpty().ifBlank { deriveTitleFromUrl(absUrl) }
      results.putIfAbsent(
        absUrl,
        IndGalleryPhoto(
          imageUrl = absUrl,
          title = title,
          sectionTag = inferSectionTag("$title $absUrl"),
          sourcePageUrl = baseUrl,
        ),
      )
    }

    return results.values.toList()
  }

  private fun extractSubGalleryLinks(
    html: String,
    baseUrl: String,
  ): List<String> {
    val linkRegex = Regex("<a\\b[^>]*href\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>", RegexOption.IGNORE_CASE)
    val links = linkedSetOf<String>()
    for (match in linkRegex.findAll(html)) {
      val raw = match.groupValues.getOrNull(1) ?: continue
      val lower = raw.lowercase()
      if (!lower.contains("gallery") && !lower.contains("album") && !lower.contains("photo") && !lower.contains("گالری")) {
        continue
      }
      val resolved = resolveUrl(baseUrl, raw) ?: continue
      if (resolved.contains("ind.chadormalu.ir", ignoreCase = true) && resolved != PRIMARY_GALLERY_URL) {
        links.add(resolved)
      }
    }
    return links.toList()
  }

  private fun extractAttr(
    tag: String,
    attrName: String,
  ): String? {
    val pattern = Regex("\\b$attrName\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)')", RegexOption.IGNORE_CASE)
    val m = pattern.find(tag) ?: return null
    return (m.groupValues[1].ifEmpty { m.groupValues[2] }).trim().takeIf { it.isNotEmpty() }
  }

  private fun resolveUrl(
    baseUrl: String,
    raw: String,
  ): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.startsWith("data:", ignoreCase = true) || trimmed.startsWith("javascript:", ignoreCase = true)) {
      return null
    }
    return runCatching { URI(baseUrl).resolve(trimmed).toString() }.getOrNull()
  }

  private fun isUiNoiseImage(url: String): Boolean {
    val lower = url.lowercase()
    return lower.endsWith(".svg") ||
      lower.endsWith(".ico") ||
      lower.contains("favicon") ||
      lower.contains("sprite") ||
      lower.contains("spinner") ||
      lower.contains("placeholder") ||
      lower.contains("avatar-default")
  }

  private fun deriveTitleFromUrl(url: String): String {
    val rawName =
      url.substringAfterLast('/').substringBefore('?').substringBeforeLast('.')
        .replace('-', ' ')
        .replace('_', ' ')
        .trim()
    return if (rawName.length >= 3) "تصویر مجتمع صنعتی: $rawName" else "تصویر گالری مجتمع صنعتی چادرملو"
  }

  private fun inferSectionTag(text: String): String {
    val lower = text.lowercase()
    return when {
      lower.contains("خورشیدی") || lower.contains("solar") -> "نیروگاه خورشیدی"
      lower.contains("نیروگاه") || lower.contains("سیکل") || lower.contains("turbine") -> "نیروگاه سیکل ترکیبی"
      lower.contains("گندله") || lower.contains("pellet") -> "گندله‌سازی"
      lower.contains("احیا") || lower.contains("dri") || lower.contains("اسفنجی") -> "احیای مستقیم"
      lower.contains("فولاد") || lower.contains("steel") || lower.contains("نورد") -> "فولادسازی"
      lower.contains("معدن") || lower.contains("mine") -> "مجتمع معدنی"
      else -> "مجتمع صنعتی چادرملو"
    }
  }

  private fun saveCache(
    context: Context,
    photos: List<IndGalleryPhoto>,
    timestampMs: Long,
  ) {
    val arr = JSONArray()
    photos.forEach { p ->
      arr.put(
        JSONObject().apply {
          put("imageUrl", p.imageUrl)
          put("title", p.title)
          put("sectionTag", p.sectionTag)
          put("sourcePageUrl", p.sourcePageUrl)
        },
      )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_PHOTOS_JSON, arr.toString())
      .putLong(KEY_LAST_SYNCED, timestampMs)
      .apply()
  }

  private fun deserializePhotos(rawJson: String): List<IndGalleryPhoto> =
    runCatching {
      val arr = JSONArray(rawJson)
      buildList(arr.length()) {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val url = obj.optString("imageUrl")
          if (url.isNotBlank()) {
            add(
              IndGalleryPhoto(
                imageUrl = url,
                title = obj.optString("title", "تصویر مجتمع صنعتی چادرملو"),
                sectionTag = obj.optString("sectionTag", "مجتمع صنعتی"),
                sourcePageUrl = obj.optString("sourcePageUrl", PRIMARY_GALLERY_URL),
              ),
            )
          }
        }
      }
    }.getOrDefault(emptyList())
}
