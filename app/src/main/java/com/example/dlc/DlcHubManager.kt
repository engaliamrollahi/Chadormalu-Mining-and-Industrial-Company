package com.example.dlc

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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

/**
 * Unified, Google Play-compliant, DATA-ONLY DLC Hub connected to the GitHub repository's
 * `dlc/` folder.
 *
 * Security & Policy guarantees:
 * - Never downloads, installs, or executes .apk, .dex, .jar, or .so files from GitHub.
 * - Strictly allows passive data/media assets only (.json, .glb, .gltf, .png, .jpg, .jpeg,
 *   .webp, .wav, .ogg, .mp3, .m4a, .flac, .md, .txt).
 * - Performs SHA-256 delta checks so users who downloaded a module once only re-download
 *   changed or newly added files.
 */
object DlcHubManager {

  const val REPO_OWNER = "engaliamrollahi"
  const val REPO_NAME = "Chadormalu-Mining-and-Industrial-Company"
  const val DEFAULT_BRANCH = "main"
  const val DLC_FOLDER_NAME = "dlc"
  private const val LOCAL_DIR_NAME = "dlc_cache"
  private const val LOCAL_VERSIONS_FILE = "dlc_versions.json"
  private const val MAX_SINGLE_FILE_BYTES = 25L * 1024L * 1024L
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val READ_TIMEOUT_MS = 20_000

  val ALLOWED_EXTENSIONS: Set<String> =
    setOf(
      "json", "glb", "gltf",
      "png", "jpg", "jpeg", "webp",
      "wav", "ogg", "mp3", "m4a", "flac",
      "md", "txt",
    )

  val RAW_BASE_URL: String =
    "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$DEFAULT_BRANCH/$DLC_FOLDER_NAME"
  val MANIFEST_URL: String = "$RAW_BASE_URL/manifest.json"

  private val jsonCodec = Json { ignoreUnknownKeys = true; prettyPrint = true }

  data class DlcFileEntry(
    val path: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val downloadUrl: String = "$RAW_BASE_URL/${encodeRelativePath(path)}",
  )

  data class DlcModuleDescriptor(
    val moduleId: String,
    val titleFa: String,
    val titleEn: String,
    val version: Int,
    val versionLabel: String,
    val descriptionFa: String,
    val playDeliveryNoteFa: String,
    val fileCount: Int,
    val totalBytes: Long,
    val files: List<DlcFileEntry>,
  )

  data class DlcMasterManifest(
    val schemaVersion: Int,
    val updatedAt: String,
    val policyCompliance: String,
    val descriptionFa: String,
    val modules: List<DlcModuleDescriptor>,
  )

  data class LocalModuleStatus(
    val moduleId: String,
    val installed: Boolean,
    val version: Int,
    val versionLabel: String,
    val fileCount: Int,
    val totalBytes: Long,
  )

  data class CheckResult(
    val ok: Boolean,
    val manifest: DlcMasterManifest? = null,
    val pendingFilesByModule: Map<String, List<DlcFileEntry>> = emptyMap(),
    val messageFa: String,
  )

  data class SyncModuleResult(
    val ok: Boolean,
    val moduleId: String,
    val downloadedCount: Int,
    val skippedUpToDateCount: Int,
    val failedCount: Int,
    val messageFa: String,
  )

  val defaultModuleSummaries: List<DlcModuleDescriptor> =
    listOf(
      DlcModuleDescriptor(
        moduleId = "exam",
        titleFa = "بانک آزمون و سوالات (Exam DLC)",
        titleEn = "Exam Question Bank DLC",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "بسته داده ۵۰۰ سوال چهارگزینه‌ای و ۵۰۰ سوال تشریحی برای آپدیت مستقل سوالات.",
        playDeliveryNoteFa = "فقط داده JSON؛ بدون APK جداگانه.",
        fileCount = 0,
        totalBytes = 0L,
        files = emptyList(),
      ),
      DlcModuleDescriptor(
        moduleId = "library",
        titleFa = "کتابخانه فنی و آموزشی (Library DLC)",
        titleEn = "Technical Library DLC",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "۱۷ فایل JSON کامل دوره‌های آموزشی، جداول مشخصات و واژه‌نامه عمومی نیروگاهی.",
        playDeliveryNoteFa = "فقط فایل‌های داده JSON؛ قابل به‌روزرسانی مستقیم در گیت‌هاب.",
        fileCount = 0,
        totalBytes = 0L,
        files = emptyList(),
      ),
      DlcModuleDescriptor(
        moduleId = "walkthrough_3d",
        titleFa = "پیمایش سه‌بعدی — فولدر سورس (3D Source DLC)",
        titleEn = "3D Walkthrough Source Content DLC",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "مدل‌های GLB، بافت‌های PBR، نقشه worlds_index.json و مستندات پیمایش سه‌بعدی با همگام‌سازی تفاضلی.",
        playDeliveryNoteFa = "برای جداسازی کد موتور ۳D از Google Play Feature Delivery استفاده کنید.",
        fileCount = 0,
        totalBytes = 0L,
        files = emptyList(),
      ),
      DlcModuleDescriptor(
        moduleId = "voice_packs",
        titleFa = "بسته‌های صوتی ۴ لهجه (Voice Packs DLC)",
        titleEn = "Voice Packs DLC",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "بسته‌های صوتی فارسی و انگلیسی (آمریکا، بریتانیا، هند) با اعتبارسنجی SHA-256.",
        playDeliveryNoteFa = "فقط فایل صوتی و JSON؛ بدون فایل اجرایی APK.",
        fileCount = 0,
        totalBytes = 0L,
        files = emptyList(),
      ),
      DlcModuleDescriptor(
        moduleId = com.example.graphics.GraphicsEngineCatalog.MODULE_ID,
        titleFa = "گرافیک انجین (OpenGL • Unity 2022–2026 • Unreal 4/5/6)",
        titleEn = "Graphics Engine Profiles DLC (graphic_engine)",
        version = 1,
        versionLabel = "1.0.0",
        descriptionFa = "پوشه گرافیک انجین شامل پروفایل OpenGL پیش‌فرض، بسته‌های سالانه Unity 2022 تا 2026 و پروفایل‌های Unreal Engine 4، 5 و 6 با دانلود انتخابی هر نسخه.",
        playDeliveryNoteFa = "فقط پروفایل داده JSON/MD؛ بدون فایل اجرایی APK/SO/DEX.",
        fileCount = 0,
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

  fun parseMasterManifest(jsonString: String): DlcMasterManifest? =
    runCatching {
      val root = jsonCodec.parseToJsonElement(jsonString).jsonObject
      val arr = (root["modules"] as? JsonArray) ?: JsonArray(emptyList())
      val modules = mutableListOf<DlcModuleDescriptor>()
      for (el in arr) {
        val obj = el as? JsonObject ?: continue
        val moduleId = (obj["moduleId"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        if (moduleId.isEmpty() || moduleId.contains('/') || moduleId.contains("..")) continue
        val filesArr = (obj["files"] as? JsonArray) ?: JsonArray(emptyList())
        val safeFiles = mutableListOf<DlcFileEntry>()
        for (fe in filesArr) {
          val fo = fe as? JsonObject ?: continue
          val path = (fo["path"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
          if (!isSafeRelativeAssetPath(path)) continue
          val size = (fo["sizeBytes"] as? JsonPrimitive)?.longOrNull ?: 0L
          if (size < 0L || size > MAX_SINGLE_FILE_BYTES) continue
          val sha = (fo["sha256"] as? JsonPrimitive)?.contentOrNull?.trim()?.lowercase(Locale.US).orEmpty()
          safeFiles.add(DlcFileEntry(path = path, sizeBytes = size, sha256 = sha))
        }
        modules.add(
          DlcModuleDescriptor(
            moduleId = moduleId,
            titleFa = (obj["titleFa"] as? JsonPrimitive)?.contentOrNull ?: moduleId,
            titleEn = (obj["titleEn"] as? JsonPrimitive)?.contentOrNull ?: moduleId,
            version = (obj["version"] as? JsonPrimitive)?.intOrNull ?: 1,
            versionLabel = (obj["versionLabel"] as? JsonPrimitive)?.contentOrNull ?: "1.0.0",
            descriptionFa = (obj["descriptionFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
            playDeliveryNoteFa = (obj["playDeliveryNoteFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
            fileCount = safeFiles.size,
            totalBytes = safeFiles.sumOf { it.sizeBytes.coerceAtLeast(0L) },
            files = safeFiles,
          ),
        )
      }
      DlcMasterManifest(
        schemaVersion = (root["schemaVersion"] as? JsonPrimitive)?.intOrNull ?: 1,
        updatedAt = (root["updatedAt"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        policyCompliance = (root["policyCompliance"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        descriptionFa = (root["descriptionFa"] as? JsonPrimitive)?.contentOrNull.orEmpty(),
        modules = modules,
      )
    }.getOrNull()

  fun storageRoot(context: Context): File =
    File(context.filesDir, LOCAL_DIR_NAME).apply { mkdirs() }

  fun readAllLocalStatuses(context: Context): Map<String, LocalModuleStatus> {
    val root = storageRoot(context)
    val versions = readVersionsMap(root)
    return defaultModuleSummaries.associate { mod ->
      val modDir = File(root, mod.moduleId)
      val files =
        if (modDir.exists()) {
          modDir.walkTopDown().filter { it.isFile && isSafeRelativeAssetPath(it.relativeTo(root).path) }.toList()
        } else {
          emptyList()
        }
      val ver = versions[mod.moduleId]
      mod.moduleId to
        LocalModuleStatus(
          moduleId = mod.moduleId,
          installed = files.isNotEmpty(),
          version = ver?.first ?: if (files.isNotEmpty()) 1 else 0,
          versionLabel = ver?.second ?: if (files.isNotEmpty()) "1.0.0" else "نصب‌نشده",
          fileCount = files.size,
          totalBytes = files.sumOf { it.length() },
        )
    }
  }

  fun clearModuleCache(context: Context, moduleId: String): Boolean {
    if (moduleId.contains("..") || moduleId.contains('/')) return false
    return runCatching {
      val root = storageRoot(context)
      val dir = File(root, moduleId)
      if (dir.exists()) dir.deleteRecursively()
      val map = readVersionsMap(root).toMutableMap()
      map.remove(moduleId)
      saveVersionsMap(root, map)
      true
    }.getOrDefault(false)
  }

  fun filesForEngineVariant(
    module: DlcModuleDescriptor,
    variantId: String,
  ): List<DlcFileEntry> {
    val variant = com.example.graphics.GraphicsEngineCatalog.findVariant(variantId)
    val prefix = variant.dlcFolderRelative.trim('/').lowercase(Locale.US) + "/"
    return module.files.filter { it.path.replace('\\', '/').lowercase(Locale.US).startsWith(prefix) }
  }

  fun isEngineVariantInstalled(context: Context, variantId: String): Boolean {
    val variant = com.example.graphics.GraphicsEngineCatalog.findVariant(variantId)
    if (variant.isBuiltIn) return true
    val dir = resolveSafeFolder(storageRoot(context), variant.dlcFolderRelative) ?: return false
    return dir.exists() && dir.walkTopDown().any { it.isFile && isSafeRelativeAssetPath(it.relativeTo(storageRoot(context)).path) }
  }

  fun readEngineVariantStatus(context: Context, variantId: String): LocalModuleStatus {
    val variant = com.example.graphics.GraphicsEngineCatalog.findVariant(variantId)
    val root = storageRoot(context)
    val dir = resolveSafeFolder(root, variant.dlcFolderRelative)
    val files =
      if (dir != null && dir.exists()) {
        dir.walkTopDown().filter { it.isFile && isSafeRelativeAssetPath(it.relativeTo(root).path) }.toList()
      } else {
        emptyList()
      }
    val installed = variant.isBuiltIn || files.isNotEmpty()
    return LocalModuleStatus(
      moduleId = variant.variantId,
      installed = installed,
      version = if (installed) 1 else 0,
      versionLabel = if (variant.isBuiltIn && files.isEmpty()) "پیش‌فرض" else if (files.isNotEmpty()) variant.versionLabel else "دانلودنشده",
      fileCount = files.size,
      totalBytes = files.sumOf { it.length() },
    )
  }

  fun readAllEngineVariantStatuses(context: Context): Map<String, LocalModuleStatus> =
    com.example.graphics.GraphicsEngineCatalog.allVariants.associate { v ->
      v.variantId to readEngineVariantStatus(context, v.variantId)
    }

  fun clearEngineVariantCache(context: Context, variantId: String): Boolean {
    val variant = com.example.graphics.GraphicsEngineCatalog.findVariant(variantId)
    val dir = resolveSafeFolder(storageRoot(context), variant.dlcFolderRelative) ?: return false
    return runCatching {
      if (dir.exists()) dir.deleteRecursively() else true
    }.getOrDefault(false)
  }

  suspend fun syncEngineVariant(
    context: Context,
    module: DlcModuleDescriptor,
    variantId: String,
    deltaOnlyFiles: List<DlcFileEntry>? = null,
    onProgress: (done: Int, total: Int, currentName: String) -> Unit,
  ): SyncModuleResult {
    val variant = com.example.graphics.GraphicsEngineCatalog.findVariant(variantId)
    val variantFiles = filesForEngineVariant(module, variantId)
    val scopedDelta =
      if (deltaOnlyFiles != null) {
        val allowedPaths = variantFiles.map { it.path }.toSet()
        deltaOnlyFiles.filter { it.path in allowedPaths }
      } else {
        variantFiles
      }
    val scopedModule =
      module.copy(
        titleFa = variant.titleFa,
        fileCount = variantFiles.size,
        totalBytes = variantFiles.sumOf { it.sizeBytes.coerceAtLeast(0L) },
        files = variantFiles,
      )
    return syncModule(context, scopedModule, scopedDelta, onProgress).copy(moduleId = variant.variantId)
  }

  private fun resolveSafeFolder(root: File, relativeFolder: String): File? {
    val clean = relativeFolder.trim().replace('\\', '/').trim('/')
    if (clean.isEmpty() || clean.contains("..") || clean.contains('\u0000')) return null
    val normalizedRoot = root.canonicalFile
    val candidate = File(normalizedRoot, clean).canonicalFile
    if (!candidate.path.startsWith(normalizedRoot.path + File.separator)) return null
    return candidate
  }

  suspend fun checkForDeltaUpdates(context: Context): CheckResult =
    withContext(Dispatchers.IO) {
      val raw = fetchText(MANIFEST_URL)
      val manifest = raw?.let { parseMasterManifest(it) }
      if (manifest == null || manifest.modules.isEmpty()) {
        return@withContext CheckResult(
          ok = false,
          messageFa = "اتصال به پوشه «$DLC_FOLDER_NAME/» در مخزن گیت‌هاب برقرار نشد. اینترنت را بررسی کنید یا مطمئن شوید این پوشه روی شاخه main پوش شده است.",
        )
      }
      val root = storageRoot(context)
      val pending = mutableMapOf<String, List<DlcFileEntry>>()
      var totalChanged = 0
      manifest.modules.forEach { mod ->
        val changed =
          mod.files.filter { entry ->
            val target = resolveSafeTargetFile(root, entry.path) ?: return@filter false
            if (!target.exists()) return@filter true
            if (entry.sizeBytes > 0L && target.length() != entry.sizeBytes) return@filter true
            if (entry.sha256.isNotEmpty() && sha256Hex(target) != entry.sha256) return@filter true
            false
          }
        pending[mod.moduleId] = changed
        totalChanged += changed.size
      }
      val msg =
        if (totalChanged == 0) {
          "تمامی ماژول‌های DLC کاملاً به‌روز هستند (آخرین بررسی: ${manifest.updatedAt})."
        } else {
          "$totalChanged فایل جدید یا تغییرکرده در ${manifest.modules.size} ماژول شناسایی شد (فقط تغییرات دانلود می‌شوند)."
        }
      CheckResult(ok = true, manifest = manifest, pendingFilesByModule = pending, messageFa = msg)
    }

  suspend fun syncModule(
    context: Context,
    module: DlcModuleDescriptor,
    deltaOnlyFiles: List<DlcFileEntry>?,
    onProgress: (done: Int, total: Int, currentName: String) -> Unit,
  ): SyncModuleResult =
    withContext(Dispatchers.IO) {
      val root = storageRoot(context)
      val targetFiles = deltaOnlyFiles ?: module.files
      val skipped = (module.files.size - targetFiles.size).coerceAtLeast(0)
      if (targetFiles.isEmpty()) {
        return@withContext SyncModuleResult(
          ok = true,
          moduleId = module.moduleId,
          downloadedCount = 0,
          skippedUpToDateCount = skipped,
          failedCount = 0,
          messageFa = "${module.titleFa} کاملاً به‌روز است.",
        )
      }
      var okCount = 0
      var failCount = 0
      targetFiles.forEachIndexed { idx, entry ->
        val name = entry.path.substringAfterLast('/')
        onProgress(idx, targetFiles.size, name)
        val target = resolveSafeTargetFile(root, entry.path)
        if (target == null) {
          failCount++
          return@forEachIndexed
        }
        if (downloadAndVerify(entry, target)) okCount++ else failCount++
      }
      onProgress(targetFiles.size, targetFiles.size, "تکمیل شد")
      if (okCount > 0 && failCount == 0) {
        val map = readVersionsMap(root).toMutableMap()
        map[module.moduleId] = module.version to module.versionLabel
        saveVersionsMap(root, map)
      }
      val msg =
        when {
          failCount == 0 -> "${module.titleFa}: $okCount فایل دریافت شد ($skipped فایل قبلاً به‌روز بود)."
          okCount > 0 -> "$okCount فایل دریافت شد، $failCount فایل ناموفق بود."
          else -> "دانلود ماژول ${module.titleFa} ناموفق بود."
        }
      SyncModuleResult(
        ok = failCount == 0,
        moduleId = module.moduleId,
        downloadedCount = okCount,
        skippedUpToDateCount = skipped,
        failedCount = failCount,
        messageFa = msg,
      )
    }

  private fun readVersionsMap(root: File): Map<String, Pair<Int, String>> {
    val file = File(root, LOCAL_VERSIONS_FILE)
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

  private fun saveVersionsMap(root: File, map: Map<String, Pair<Int, String>>) {
    val obj =
      buildJsonObject {
        map.forEach { (id, pair) ->
          put(
            id,
            buildJsonObject {
              put("version", pair.first)
              put("versionLabel", pair.second)
            },
          )
        }
      }
    File(root, LOCAL_VERSIONS_FILE).writeText(jsonCodec.encodeToString(JsonObject.serializer(), obj), Charsets.UTF_8)
  }

  private fun resolveSafeTargetFile(root: File, relativePath: String): File? {
    if (!isSafeRelativeAssetPath(relativePath)) return null
    val normalizedRoot = root.canonicalFile
    val candidate = File(normalizedRoot, relativePath.replace('\\', '/')).canonicalFile
    if (!candidate.path.startsWith(normalizedRoot.path + File.separator)) return null
    return candidate
  }

  private fun downloadAndVerify(entry: DlcFileEntry, targetFile: File): Boolean {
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
          setRequestProperty("User-Agent", "ChadormaluSuperApp/DlcHub")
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
          setRequestProperty("User-Agent", "ChadormaluSuperApp/DlcHub")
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
