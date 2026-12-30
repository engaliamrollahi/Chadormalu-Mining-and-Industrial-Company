package com.example.walkthrough

import android.content.Context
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
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * Google Play-compliant, DATA-ONLY in-app 3D asset updater backed by the GitHub repository's
 * `3D View Source` directory.
 *
 * Security & Policy guarantees:
 * - Strictly allows ONLY passive 3D data files (glb, gltf, json, png, jpg, jpeg, webp, md, txt).
 * - Never downloads, loads, or executes DEX/APK/JAR/SO or any executable payload.
 * - Guards against path traversal and enforces SHA-256 integrity checks when provided by manifest.
 * - Stores files exclusively inside app-private storage (`filesDir/3d_view_source`).
 */
object Walkthrough3dContentUpdater {

  const val REPO_OWNER = "engaliamrollahi"
  const val REPO_NAME = "Chadormalu-Mining-and-Industrial-Company"
  const val DEFAULT_BRANCH = "main"
  const val SOURCE_FOLDER_NAME = "dlc/walkthrough_3d/source"
  private const val SOURCE_FOLDER_ENCODED = "dlc/walkthrough_3d/source"
  private const val LOCAL_DIR_NAME = "3d_view_source"
  private const val LOCAL_MANIFEST_FILE = "local_manifest.json"
  private const val MAX_SINGLE_FILE_BYTES = 25L * 1024L * 1024L
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val READ_TIMEOUT_MS = 20_000

  val ALLOWED_EXTENSIONS: Set<String> =
    setOf("glb", "gltf", "json", "png", "jpg", "jpeg", "webp", "md", "txt")

  val RAW_BASE_URL: String =
    "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$DEFAULT_BRANCH/$SOURCE_FOLDER_ENCODED"
  val MANIFEST_URL: String = "$RAW_BASE_URL/manifest.json"
  val GITHUB_API_CONTENTS_URL: String =
    "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/contents/$SOURCE_FOLDER_ENCODED?ref=$DEFAULT_BRANCH"

  data class Remote3dAssetEntry(
    val path: String,
    val category: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val downloadUrl: String = "$RAW_BASE_URL/${encodeRelativePath(path)}",
  )

  data class Remote3dManifest(
    val contentVersion: Int,
    val versionLabel: String,
    val updatedAt: String,
    val descriptionFa: String,
    val files: List<Remote3dAssetEntry>,
    val sourceMode: String, // "manifest" or "github_api_scan"
  )

  data class UpdateCheckResult(
    val ok: Boolean,
    val localVersion: Int,
    val localVersionLabel: String,
    val remoteManifest: Remote3dManifest? = null,
    val changedFiles: List<Remote3dAssetEntry> = emptyList(),
    val messageFa: String,
  ) {
    val hasUpdates: Boolean get() = ok && changedFiles.isNotEmpty()
    val totalDownloadBytes: Long get() = changedFiles.sumOf { it.sizeBytes.coerceAtLeast(0L) }
  }

  data class DownloadResult(
    val ok: Boolean,
    val downloadedCount: Int,
    val failedCount: Int,
    val newVersionLabel: String,
    val messageFa: String,
  )

  data class Local3dCacheSummary(
    val version: Int,
    val versionLabel: String,
    val fileCount: Int,
    val totalBytes: Long,
    val glbFiles: List<File>,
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

  private val jsonCodec = Json { ignoreUnknownKeys = true; prettyPrint = true }

  fun parseManifestJson(jsonString: String): Remote3dManifest? =
    runCatching {
      val root = jsonCodec.parseToJsonElement(jsonString).jsonObject
      val arr = (root["files"] as? JsonArray) ?: JsonArray(emptyList())
      val entries = mutableListOf<Remote3dAssetEntry>()
      for (el in arr) {
        val obj = el as? JsonObject ?: continue
        val path = (obj["path"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        if (!isSafeRelativeAssetPath(path)) continue
        val size = (obj["sizeBytes"] as? JsonPrimitive)?.longOrNull ?: 0L
        if (size < 0L || size > MAX_SINGLE_FILE_BYTES) continue
        val category =
          (obj["category"] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: path.substringBefore('/', "other")
        val sha = (obj["sha256"] as? JsonPrimitive)?.contentOrNull?.trim()?.lowercase(Locale.US).orEmpty()
        entries.add(
          Remote3dAssetEntry(
            path = path,
            category = category,
            sizeBytes = size,
            sha256 = sha,
            downloadUrl = "$RAW_BASE_URL/${encodeRelativePath(path)}",
          ),
        )
      }
      Remote3dManifest(
        contentVersion = (root["contentVersion"] as? JsonPrimitive)?.intOrNull ?: 1,
        versionLabel = (root["versionLabel"] as? JsonPrimitive)?.contentOrNull ?: "1.0.0",
        updatedAt = (root["updatedAt"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        descriptionFa = (root["descriptionFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        files = entries,
        sourceMode = "manifest",
      )
    }.getOrNull()

  fun storageRoot(context: Context): File =
    File(context.filesDir, LOCAL_DIR_NAME).apply { mkdirs() }

  fun readLocalCacheSummary(context: Context): Local3dCacheSummary {
    val root = storageRoot(context)
    val manifestFile = File(root, LOCAL_MANIFEST_FILE)
    val parsed =
      if (manifestFile.exists()) runCatching { parseManifestJson(manifestFile.readText()) }.getOrNull()
      else null
    val allFiles =
      root.walkTopDown()
        .filter { it.isFile && it.name != LOCAL_MANIFEST_FILE && isSafeRelativeAssetPath(it.relativeTo(root).path) }
        .toList()
    val glbFiles =
      allFiles
        .filter { it.extension.equals("glb", ignoreCase = true) || it.extension.equals("gltf", ignoreCase = true) }
        .sortedBy { it.name.lowercase(Locale.US) }
    return Local3dCacheSummary(
      version = parsed?.contentVersion ?: 0,
      versionLabel = parsed?.versionLabel ?: "نصب‌نشده",
      fileCount = allFiles.size,
      totalBytes = allFiles.sumOf { it.length() },
      glbFiles = glbFiles,
    )
  }

  fun clearLocalCache(context: Context): Boolean =
    runCatching {
      val root = storageRoot(context)
      root.deleteRecursively()
      root.mkdirs()
      true
    }.getOrDefault(false)

  suspend fun checkForUpdates(context: Context): UpdateCheckResult =
    withContext(Dispatchers.IO) {
      val localSummary = readLocalCacheSummary(context)
      val root = storageRoot(context)

      // 1) Try versioned manifest.json first (fastest, includes SHA-256)
      val manifestText = fetchText(MANIFEST_URL)
      val remoteManifest =
        manifestText?.let { parseManifestJson(it) }
          ?: scanGithubFolderRecursively(GITHUB_API_CONTENTS_URL, "")?.let { scanned ->
            if (scanned.isEmpty()) null
            else
              Remote3dManifest(
                contentVersion = (localSummary.version + 1).coerceAtLeast(1),
                versionLabel = "GitHub Scan",
                updatedAt = "",
                descriptionFa = "شناسایی مستقیم فایل‌های پوشه 3D View Source از گیت‌هاب",
                files = scanned,
                sourceMode = "github_api_scan",
              )
          }

      if (remoteManifest == null) {
        return@withContext UpdateCheckResult(
          ok = false,
          localVersion = localSummary.version,
          localVersionLabel = localSummary.versionLabel,
          messageFa = "دسترسی به پوشه «$SOURCE_FOLDER_NAME» در مخزن گیت‌هاب برقرار نشد. اینترنت را بررسی کنید یا مطمئن شوید این پوشه به شاخه main گیت‌هاب پوش (Push) شده است.",
        )
      }

      val changed =
        remoteManifest.files.filter { entry ->
          val localFile = resolveSafeTargetFile(root, entry.path) ?: return@filter false
          if (!localFile.exists()) return@filter true
          if (entry.sizeBytes > 0L && localFile.length() != entry.sizeBytes) return@filter true
          if (entry.sha256.isNotEmpty() && sha256Hex(localFile) != entry.sha256) return@filter true
          false
        }

      val msg =
        if (changed.isEmpty()) {
          "محتوای سه‌بعدی شما کاملاً به‌روز است (نسخه ${remoteManifest.versionLabel} • ${remoteManifest.files.size} فایل)."
        } else {
          "${changed.size} فایل جدید یا تغییرکرده در مخزن گیت‌هاب پیدا شد (نسخه ${remoteManifest.versionLabel})."
        }

      UpdateCheckResult(
        ok = true,
        localVersion = localSummary.version,
        localVersionLabel = localSummary.versionLabel,
        remoteManifest = remoteManifest,
        changedFiles = changed,
        messageFa = msg,
      )
    }

  suspend fun downloadUpdates(
    context: Context,
    checkResult: UpdateCheckResult,
    onProgress: (done: Int, total: Int, currentName: String) -> Unit,
  ): DownloadResult =
    withContext(Dispatchers.IO) {
      val manifest = checkResult.remoteManifest
      val toDownload = checkResult.changedFiles
      if (manifest == null || toDownload.isEmpty()) {
        return@withContext DownloadResult(
          ok = true,
          downloadedCount = 0,
          failedCount = 0,
          newVersionLabel = checkResult.localVersionLabel,
          messageFa = "فایل جدیدی برای دانلود وجود ندارد.",
        )
      }

      val root = storageRoot(context)
      var okCount = 0
      var failCount = 0

      toDownload.forEachIndexed { idx, entry ->
        val fileName = entry.path.substringAfterLast('/')
        onProgress(idx, toDownload.size, fileName)
        val target = resolveSafeTargetFile(root, entry.path)
        if (target == null) {
          failCount++
          return@forEachIndexed
        }
        val success = downloadAndVerify(entry, target)
        if (success) okCount++ else failCount++
      }

      onProgress(toDownload.size, toDownload.size, "تکمیل شد")

      if (okCount > 0 && failCount == 0) {
        saveLocalManifest(root, manifest)
      }

      val message =
        when {
          failCount == 0 -> "$okCount فایل سه‌بعدی با موفقیت دریافت و تایید شد (نسخه ${manifest.versionLabel})."
          okCount > 0 -> "$okCount فایل دریافت شد، اما $failCount فایل با خطا مواجه شد."
          else -> "دانلود فایل‌ها ناموفق بود. اتصال اینترنت را بررسی کنید."
        }

      DownloadResult(
        ok = failCount == 0,
        downloadedCount = okCount,
        failedCount = failCount,
        newVersionLabel = if (failCount == 0) manifest.versionLabel else checkResult.localVersionLabel,
        messageFa = message,
      )
    }

  private fun saveLocalManifest(root: File, manifest: Remote3dManifest) {
    val jsonObj =
      buildJsonObject {
        put("schemaVersion", 1)
        put("contentVersion", manifest.contentVersion)
        put("versionLabel", manifest.versionLabel)
        put("updatedAt", manifest.updatedAt)
        put("descriptionFa", manifest.descriptionFa)
        put(
          "files",
          buildJsonArray {
            manifest.files.forEach { entry ->
              add(
                buildJsonObject {
                  put("path", entry.path)
                  put("category", entry.category)
                  put("sizeBytes", entry.sizeBytes)
                  put("sha256", entry.sha256)
                },
              )
            }
          },
        )
      }
    File(root, LOCAL_MANIFEST_FILE).writeText(jsonCodec.encodeToString(JsonObject.serializer(), jsonObj))
  }

  private fun resolveSafeTargetFile(root: File, relativePath: String): File? {
    if (!isSafeRelativeAssetPath(relativePath)) return null
    val normalizedRoot = root.canonicalFile
    val candidate = File(normalizedRoot, relativePath.replace('\\', '/')).canonicalFile
    if (!candidate.path.startsWith(normalizedRoot.path + File.separator)) return null
    return candidate
  }

  private fun downloadAndVerify(entry: Remote3dAssetEntry, targetFile: File): Boolean {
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
          setRequestProperty("User-Agent", "ChadormaluSuperApp/3DUpdater")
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
          setRequestProperty("User-Agent", "ChadormaluSuperApp/3DUpdater")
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

  private fun scanGithubFolderRecursively(
    apiUrl: String,
    prefix: String,
    depth: Int = 0,
  ): List<Remote3dAssetEntry>? {
    if (depth > 3) return emptyList()
    val raw = fetchText(apiUrl) ?: return null
    return runCatching {
      val arr = jsonCodec.parseToJsonElement(raw).jsonArray
      val out = mutableListOf<Remote3dAssetEntry>()
      for (el in arr) {
        val obj = el as? JsonObject ?: continue
        val type = (obj["type"] as? JsonPrimitive)?.contentOrNull.orEmpty()
        val name = (obj["name"] as? JsonPrimitive)?.contentOrNull.orEmpty()
        if (name == "manifest.json" || name == "README.md") continue
        val rel = if (prefix.isEmpty()) name else "$prefix/$name"
        if (type == "dir") {
          val subUrl = (obj["url"] as? JsonPrimitive)?.contentOrNull.orEmpty()
          if (subUrl.startsWith("https://api.github.com/")) {
            scanGithubFolderRecursively(subUrl, rel, depth + 1)?.let { out.addAll(it) }
          }
        } else if (type == "file" && isSafeRelativeAssetPath(rel)) {
          val size = (obj["size"] as? JsonPrimitive)?.longOrNull ?: 0L
          val dl = (obj["download_url"] as? JsonPrimitive)?.contentOrNull.orEmpty()
          if (size <= MAX_SINGLE_FILE_BYTES && dl.startsWith("https://")) {
            out.add(
              Remote3dAssetEntry(
                path = rel,
                category = rel.substringBefore('/', "other"),
                sizeBytes = size,
                sha256 = "",
                downloadUrl = dl,
              ),
            )
          }
        }
      }
      out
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
