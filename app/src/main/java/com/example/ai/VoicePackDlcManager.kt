package com.example.ai

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * Google Play-compliant, DATA-ONLY downloadable voice pack (DLC) manager backed by the
 * GitHub repository's `Voice Packs/` folder.
 *
 * Strictly disallows executable payloads (.apk, .dex, .jar, .so, .bin).
 * Only passive audio and metadata files (.json, .wav, .ogg, .mp3, .m4a, .flac, .txt, .md)
 * are allowed, verified by SHA-256, and stored in app-private storage (`filesDir/voice_packs`).
 */
object VoicePackDlcManager {

  const val REPO_OWNER = "engaliamrollahi"
  const val REPO_NAME = "Chadormalu-Mining-and-Industrial-Company"
  const val DEFAULT_BRANCH = "main"
  const val SOURCE_FOLDER_NAME = "dlc/voice_packs"
  private const val SOURCE_FOLDER_ENCODED = "dlc/voice_packs"
  private const val LOCAL_DIR_NAME = "voice_packs"
  private const val LOCAL_MANIFEST_FILE = "local_voice_manifest.json"
  private const val MAX_SINGLE_FILE_BYTES = 25L * 1024L * 1024L
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val READ_TIMEOUT_MS = 20_000

  val ALLOWED_EXTENSIONS: Set<String> =
    setOf("json", "wav", "ogg", "mp3", "m4a", "flac", "txt", "md")

  val RAW_BASE_URL: String =
    "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$DEFAULT_BRANCH/$SOURCE_FOLDER_ENCODED"
  val MANIFEST_URL: String = "$RAW_BASE_URL/manifest.json"

  private val jsonCodec = Json { ignoreUnknownKeys = true; prettyPrint = true }

  data class VoicePackFileEntry(
    val path: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val downloadUrl: String = "$RAW_BASE_URL/${encodeRelativePath(path)}",
  )

  data class VoicePackDescriptor(
    val packId: String,
    val locale: String,
    val titleFa: String,
    val titleEn: String,
    val accentLabelFa: String,
    val version: Int,
    val versionLabel: String,
    val packStatus: String,
    val descriptionFa: String,
    val totalBytes: Long,
    val files: List<VoicePackFileEntry>,
  )

  data class RemoteVoiceManifest(
    val schemaVersion: Int,
    val updatedAt: String,
    val descriptionFa: String,
    val packs: List<VoicePackDescriptor>,
  )

  data class LocalPackStatus(
    val locale: String,
    val installed: Boolean,
    val installedVersion: Int,
    val installedVersionLabel: String,
    val fileCount: Int,
    val totalBytes: Long,
    val hasCustomPhraseAudio: Boolean,
    val cueFile: File?,
  )

  data class CheckResult(
    val ok: Boolean,
    val manifest: RemoteVoiceManifest? = null,
    val messageFa: String,
  )

  data class DownloadPackResult(
    val ok: Boolean,
    val locale: String,
    val downloadedFiles: Int,
    val failedFiles: Int,
    val versionLabel: String,
    val messageFa: String,
  )

  val defaultCatalogSpecs: List<VoicePackDescriptor> =
    listOf(
      VoicePackDescriptor(
        packId = "fa_ir",
        locale = "fa-IR",
        titleFa = "بسته صوتی فارسی (ایران)",
        titleEn = "Persian Voice Pack (fa-IR)",
        accentLabelFa = "فارسی معیار",
        version = 1,
        versionLabel = "1.0.0",
        packStatus = "starter_data_pack_ready_for_audio_upload",
        descriptionFa = "ساختار بسته صوتی فارسی آفلاین برای گوشی‌های فاقد صدای فارسی. پس از آپلود فایل‌های صوتی در گیت‌هاب قابل بروزرسانی آنی است.",
        totalBytes = 0L,
        files = emptyList(),
      ),
      VoicePackDescriptor(
        packId = "en_us",
        locale = "en-US",
        titleFa = "بسته صوتی انگلیسی آمریکایی",
        titleEn = "English (US) Voice Pack (en-US)",
        accentLabelFa = "لهجه آمریکا",
        version = 1,
        versionLabel = "1.0.0",
        packStatus = "starter_data_pack_ready_for_audio_upload",
        descriptionFa = "بسته صوتی آفلاین لهجه انگلیسی آمریکایی (en-US).",
        totalBytes = 0L,
        files = emptyList(),
      ),
      VoicePackDescriptor(
        packId = "en_gb",
        locale = "en-GB",
        titleFa = "بسته صوتی انگلیسی بریتانیایی",
        titleEn = "English (UK) Voice Pack (en-GB)",
        accentLabelFa = "لهجه بریتانیا",
        version = 1,
        versionLabel = "1.0.0",
        packStatus = "starter_data_pack_ready_for_audio_upload",
        descriptionFa = "بسته صوتی آفلاین لهجه انگلیسی بریتانیایی (en-GB).",
        totalBytes = 0L,
        files = emptyList(),
      ),
      VoicePackDescriptor(
        packId = "en_in",
        locale = "en-IN",
        titleFa = "بسته صوتی انگلیسی هندی",
        titleEn = "English (India) Voice Pack (en-IN)",
        accentLabelFa = "لهجه هند",
        version = 1,
        versionLabel = "1.0.0",
        packStatus = "starter_data_pack_ready_for_audio_upload",
        descriptionFa = "بسته صوتی آفلاین لهجه انگلیسی هندی (en-IN).",
        totalBytes = 0L,
        files = emptyList(),
      ),
    )

  fun isSafeRelativeAssetPath(rawPath: String): Boolean {
    val trimmed = rawPath.trim().replace('\\', '/')
    if (trimmed.isEmpty()) return false
    if (trimmed.startsWith("/") || trimmed.contains("..") || trimmed.contains('\u0000')) return false
    val segments = trimmed.split('/')
    if (segments.any { it.isBlank() || it == "." || it == ".." }) return false
    val fileName = segments.last()
    val dotIdx = fileName.lastIndexOf('.')
    if (dotIdx <= 0 || dotIdx == fileName.lastIndex) return false
    val ext = fileName.substring(dotIdx + 1).lowercase(Locale.US)
    return ext in ALLOWED_EXTENSIONS
  }

  fun encodeRelativePath(relPath: String): String =
    relPath.trim().replace('\\', '/').split('/').joinToString("/") { seg ->
      seg.replace(" ", "%20")
    }

  fun parseManifestJson(jsonString: String): RemoteVoiceManifest? =
    runCatching {
      val root = jsonCodec.parseToJsonElement(jsonString).jsonObject
      val arr = (root["packs"] as? JsonArray) ?: JsonArray(emptyList())
      val packs = mutableListOf<VoicePackDescriptor>()
      for (el in arr) {
        val obj = el as? JsonObject ?: continue
        val locale = (obj["locale"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        if (locale.isEmpty() || locale.contains("..") || locale.contains('/')) continue
        val filesArr = (obj["files"] as? JsonArray) ?: JsonArray(emptyList())
        val safeFiles = mutableListOf<VoicePackFileEntry>()
        for (fe in filesArr) {
          val fo = fe as? JsonObject ?: continue
          val path = (fo["path"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
          if (!isSafeRelativeAssetPath(path)) continue
          val size = (fo["sizeBytes"] as? JsonPrimitive)?.longOrNull ?: 0L
          if (size < 0L || size > MAX_SINGLE_FILE_BYTES) continue
          val sha = (fo["sha256"] as? JsonPrimitive)?.contentOrNull?.trim()?.lowercase(Locale.US).orEmpty()
          safeFiles.add(VoicePackFileEntry(path = path, sizeBytes = size, sha256 = sha))
        }
        packs.add(
          VoicePackDescriptor(
            packId = (obj["packId"] as? JsonPrimitive)?.contentOrNull ?: locale.replace('-', '_').lowercase(Locale.US),
            locale = locale,
            titleFa = (obj["titleFa"] as? JsonPrimitive)?.contentOrNull ?: locale,
            titleEn = (obj["titleEn"] as? JsonPrimitive)?.contentOrNull ?: locale,
            accentLabelFa = (obj["accentLabelFa"] as? JsonPrimitive)?.contentOrNull ?: locale,
            version = (obj["version"] as? JsonPrimitive)?.intOrNull ?: 1,
            versionLabel = (obj["versionLabel"] as? JsonPrimitive)?.contentOrNull ?: "1.0.0",
            packStatus = (obj["packStatus"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
            descriptionFa = (obj["descriptionFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
            totalBytes = safeFiles.sumOf { it.sizeBytes.coerceAtLeast(0L) },
            files = safeFiles,
          ),
        )
      }
      RemoteVoiceManifest(
        schemaVersion = (root["schemaVersion"] as? JsonPrimitive)?.intOrNull ?: 1,
        updatedAt = (root["updatedAt"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        descriptionFa = (root["descriptionFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        packs = packs,
      )
    }.getOrNull()

  fun storageRoot(context: Context): File =
    File(context.filesDir, LOCAL_DIR_NAME).apply { mkdirs() }

  fun readAllLocalStatuses(context: Context): Map<String, LocalPackStatus> {
    val root = storageRoot(context)
    val installedVersions = readInstalledVersionMap(root)
    return defaultCatalogSpecs.associate { spec ->
      val packDir = File(root, "packs/${spec.locale}")
      val files =
        if (packDir.exists()) {
          packDir.walkTopDown().filter { it.isFile && isSafeRelativeAssetPath(it.relativeTo(root).path) }.toList()
        } else {
          emptyList()
        }
      val customAudioCount =
        files.count {
          val ext = it.extension.lowercase(Locale.US)
          ext in setOf("mp3", "ogg", "wav", "m4a", "flac") && it.name != "cue_ready.wav"
        }
      val cueFile = File(packDir, "cue_ready.wav").takeIf { it.exists() && it.isFile }
      val verInfo = installedVersions[spec.locale]
      spec.locale to
        LocalPackStatus(
          locale = spec.locale,
          installed = files.isNotEmpty(),
          installedVersion = verInfo?.first ?: if (files.isNotEmpty()) 1 else 0,
          installedVersionLabel = verInfo?.second ?: if (files.isNotEmpty()) "1.0.0" else "نصب‌نشده",
          fileCount = files.size,
          totalBytes = files.sumOf { it.length() },
          hasCustomPhraseAudio = customAudioCount > 0,
          cueFile = cueFile,
        )
    }
  }

  /**
   * Resolves an offline phrase audio clip uploaded in `Voice Packs/packs/<locale>/phrases.json`
   * when the spoken text exactly matches a registered phrase key.
   */
  fun findLocalPhraseAudio(context: Context, locale: String, spokenText: String): File? {
    val root = storageRoot(context)
    val normalizedQuery = spokenText.trim()
    if (normalizedQuery.isEmpty()) return null
    val packDir = File(root, "packs/$locale")
    val phrasesFile = File(packDir, "phrases.json")
    if (!phrasesFile.exists()) return null
    return runCatching {
      val obj = jsonCodec.parseToJsonElement(phrasesFile.readText(Charsets.UTF_8)).jsonObject
      val arr = obj["phrases"]?.jsonArray ?: return null
      for (el in arr) {
        val item = el as? JsonObject ?: continue
        val text = (item["text"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        val audioFileName = (item["audioFile"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        if (text.isNotEmpty() &&
          audioFileName.isNotEmpty() &&
          !audioFileName.equals("cue_ready.wav", ignoreCase = true) &&
          text.equals(normalizedQuery, ignoreCase = true)
        ) {
          val rel = "packs/$locale/$audioFileName"
          val resolved = resolveSafeTargetFile(root, rel) ?: continue
          if (resolved.exists() && resolved.isFile) return resolved
        }
      }
      null
    }.getOrNull()
  }

  fun deletePack(context: Context, locale: String): Boolean {
    if (locale.contains("..") || locale.contains('/')) return false
    return runCatching {
      val root = storageRoot(context)
      val packDir = File(root, "packs/$locale")
      if (packDir.exists()) packDir.deleteRecursively()
      val map = readInstalledVersionMap(root).toMutableMap()
      map.remove(locale)
      saveInstalledVersionMap(root, map)
      true
    }.getOrDefault(false)
  }

  suspend fun checkRemoteManifest(): CheckResult =
    withContext(Dispatchers.IO) {
      val raw = fetchText(MANIFEST_URL)
      val manifest = raw?.let { parseManifestJson(it) }
      if (manifest == null || manifest.packs.isEmpty()) {
        return@withContext CheckResult(
          ok = false,
          messageFa = "اتصال به پوشه «$SOURCE_FOLDER_NAME» در مخزن گیت‌هاب برقرار نشد. اینترنت را بررسی کنید یا مطمئن شوید این پوشه روی شاخه main مخزن پوش شده است.",
        )
      }
      CheckResult(
        ok = true,
        manifest = manifest,
        messageFa = "${manifest.packs.size} بسته صوتی در مخزن گیت‌هاب شناسایی شد (به‌روزرسانی ${manifest.updatedAt}).",
      )
    }

  suspend fun downloadPack(
    context: Context,
    pack: VoicePackDescriptor,
    onProgress: (done: Int, total: Int, currentName: String) -> Unit,
  ): DownloadPackResult =
    withContext(Dispatchers.IO) {
      if (pack.files.isEmpty()) {
        return@withContext DownloadPackResult(
          ok = false,
          locale = pack.locale,
          downloadedFiles = 0,
          failedFiles = 0,
          versionLabel = pack.versionLabel,
          messageFa = "فایلی برای دانلود در این بسته ثبت نشده است.",
        )
      }
      val root = storageRoot(context)
      var okCount = 0
      var failCount = 0
      pack.files.forEachIndexed { idx, entry ->
        val name = entry.path.substringAfterLast('/')
        onProgress(idx, pack.files.size, name)
        val target = resolveSafeTargetFile(root, entry.path)
        if (target == null) {
          failCount++
          return@forEachIndexed
        }
        if (downloadAndVerify(entry, target)) okCount++ else failCount++
      }
      onProgress(pack.files.size, pack.files.size, "تکمیل شد")
      if (okCount > 0 && failCount == 0) {
        val map = readInstalledVersionMap(root).toMutableMap()
        map[pack.locale] = pack.version to pack.versionLabel
        saveInstalledVersionMap(root, map)
      }
      val msg =
        when {
          failCount == 0 -> "${pack.titleFa} با موفقیت نصب شد ($okCount فایل • نسخه ${pack.versionLabel})."
          okCount > 0 -> "$okCount فایل دریافت شد، $failCount فایل ناموفق بود."
          else -> "دانلود بسته صوتی ناموفق بود. اتصال اینترنت را بررسی کنید."
        }
      DownloadPackResult(
        ok = failCount == 0,
        locale = pack.locale,
        downloadedFiles = okCount,
        failedFiles = failCount,
        versionLabel = pack.versionLabel,
        messageFa = msg,
      )
    }

  /**
   * Opens Android's built-in TTS voice data installer so the user can also install
   * system-level Persian/English neural synthesis voices for arbitrary dynamic text.
   */
  fun openSystemTtsInstaller(context: Context): Boolean =
    runCatching {
      val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(intent)
      true
    }.getOrElse {
      runCatching {
        val fallback = Intent("com.android.settings.TTS_SETTINGS").apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
        true
      }.getOrDefault(false)
    }

  private fun readInstalledVersionMap(root: File): Map<String, Pair<Int, String>> {
    val file = File(root, LOCAL_MANIFEST_FILE)
    if (!file.exists()) return emptyMap()
    return runCatching {
      val obj = jsonCodec.parseToJsonElement(file.readText(Charsets.UTF_8)).jsonObject
      obj.mapValues { (_, v) ->
        val inner = v as? JsonObject
        val ver = (inner?.get("version") as? JsonPrimitive)?.intOrNull ?: 1
        val label = (inner?.get("versionLabel") as? JsonPrimitive)?.contentOrNull ?: "1.0.0"
        ver to label
      }
    }.getOrDefault(emptyMap())
  }

  private fun saveInstalledVersionMap(root: File, map: Map<String, Pair<Int, String>>) {
    val obj =
      buildJsonObject {
        map.forEach { (locale, pair) ->
          put(
            locale,
            buildJsonObject {
              put("version", pair.first)
              put("versionLabel", pair.second)
            },
          )
        }
      }
    File(root, LOCAL_MANIFEST_FILE).writeText(jsonCodec.encodeToString(JsonObject.serializer(), obj), Charsets.UTF_8)
  }

  private fun resolveSafeTargetFile(root: File, relativePath: String): File? {
    if (!isSafeRelativeAssetPath(relativePath)) return null
    val normalizedRoot = root.canonicalFile
    val candidate = File(normalizedRoot, relativePath.replace('\\', '/')).canonicalFile
    if (!candidate.path.startsWith(normalizedRoot.path + File.separator)) return null
    return candidate
  }

  private fun downloadAndVerify(entry: VoicePackFileEntry, targetFile: File): Boolean {
    if (!entry.downloadUrl.startsWith("https://")) return false
    val parent = targetFile.parentFile ?: return false
    parent.mkdirs()
    val tmp = File(parent, "${targetFile.name}.part")
    return runCatching {
      val conn =
        (URL(entry.downloadUrl).openConnection() as HttpURLConnection).apply {
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          requestMethod = "GET"
          setRequestProperty("User-Agent", "ChadormaluSuperApp/VoicePackDLC")
        }
      try {
        if (conn.responseCode !in 200..299) return false
        var total = 0L
        conn.inputStream.use { input ->
          FileOutputStream(tmp).use { output ->
            val buf = ByteArray(16 * 1024)
            while (true) {
              val read = input.read(buf)
              if (read <= 0) break
              total += read
              if (total > MAX_SINGLE_FILE_BYTES) {
                tmp.delete()
                return false
              }
              output.write(buf, 0, read)
            }
          }
        }
      } finally {
        conn.disconnect()
      }

      if (entry.sha256.isNotEmpty() && sha256Hex(tmp) != entry.sha256) {
        tmp.delete()
        return false
      }
      if (targetFile.exists()) targetFile.delete()
      if (!tmp.renameTo(targetFile)) {
        tmp.copyTo(targetFile, overwrite = true)
        tmp.delete()
      }
      true
    }.onFailure {
      runCatching { tmp.delete() }
    }.getOrDefault(false)
  }

  private fun fetchText(urlString: String): String? {
    if (!urlString.startsWith("https://")) return null
    return runCatching {
      val conn =
        (URL(urlString).openConnection() as HttpURLConnection).apply {
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          requestMethod = "GET"
          setRequestProperty("User-Agent", "ChadormaluSuperApp/VoicePackDLC")
          setRequestProperty("Accept", "application/json")
        }
      try {
        if (conn.responseCode !in 200..299) return null
        conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
      } finally {
        conn.disconnect()
      }
    }.getOrNull()
  }

  private fun sha256Hex(file: File): String {
    val md = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
      val buf = ByteArray(16 * 1024)
      while (true) {
        val n = input.read(buf)
        if (n <= 0) break
        md.update(buf, 0, n)
      }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
  }

  fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
      mb >= 1.0 -> String.format(Locale.US, "%.2f MB", mb)
      kb >= 1.0 -> String.format(Locale.US, "%.1f KB", kb)
      else -> "$bytes B"
    }
  }
}
