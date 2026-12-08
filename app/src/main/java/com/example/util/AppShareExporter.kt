package com.example.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.FileProvider
import com.example.BuildConfig
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "AppShareExporter"

enum class ExportPackageFormat(val ext: String, val labelFa: String, val labelEn: String) {
  AUTO_UNIVERSAL("auto", "بسته هوشمند (APK / XAPK خودکار)", "Smart APK/XAPK"),
  APK_SINGLE("apk", "فایل نصبی استاندارد (APK)", "Universal APK"),
  XAPK_BUNDLE("xapk", "بسته چندبخشی (XAPK)", "Split XAPK"),
  AAB_ARCHIVE("aab", "بسته توزیع فروشگاه (AAB Archive)", "Store Archive (.aab)"),
}

data class PackageDiagnostics(
  val isSplitInstalled: Boolean,
  val baseApkSizeMb: Double,
  val splitCount: Int,
  val zipHealthValid: Boolean,
  val summaryFa: String,
)

data class ExportResult(
  val success: Boolean,
  val fileName: String,
  val savedUri: Uri? = null,
  val message: String,
)

/**
 * Play-Policy compliant direct package exporter and share helper.
 * Uses FileProvider + ClipData + MediaStore/SAF without requesting dangerous storage or package-install permissions.
 */
object AppShareExporter {

  fun inspectInstalledPackage(context: Context): PackageDiagnostics {
    val appInfo = context.applicationInfo
    val baseFile = File(appInfo.sourceDir)
    val splits = appInfo.splitSourceDirs?.map { File(it) }?.filter { it.exists() }.orEmpty()
    val sizeMb = (baseFile.length() + splits.sumOf { it.length() }) / (1024.0 * 1024.0)
    val valid = verifyApkIntegrity(baseFile)
    val msg =
      if (splits.isNotEmpty()) {
        "نصب چندبخشی (${splits.size + 1} فایل • ${String.format("%.1f", sizeMb)} MB) — اشتراک‌گذاری با XAPK خودکار"
      } else {
        "بسته واحد سالم (${String.format("%.1f", sizeMb)} MB) — آماده اشتراک‌گذاری APK"
      }
    return PackageDiagnostics(
      isSplitInstalled = splits.isNotEmpty(),
      baseApkSizeMb = sizeMb,
      splitCount = splits.size,
      zipHealthValid = valid,
      summaryFa = msg,
    )
  }

  fun verifyApkIntegrity(apkFile: File): Boolean {
    if (!apkFile.exists() || apkFile.length() < 1024) return false
    return runCatching {
      ZipFile(apkFile).use { zip ->
        val hasManifest = zip.getEntry("AndroidManifest.xml") != null
        val hasResources = zip.getEntry("resources.arsc") != null
        val entries = zip.entries()
        var hasDex = false
        while (entries.hasMoreElements()) {
          val name = entries.nextElement().name
          if (name.startsWith("classes") && name.endsWith(".dex")) {
            hasDex = true
            break
          }
        }
        hasManifest && hasResources && hasDex
      }
    }.getOrDefault(false)
  }

  private fun buildPackageFileInCache(
    context: Context,
    format: ExportPackageFormat,
  ): File {
    val exportDir = File(context.cacheDir, "shared_exports").apply { mkdirs() }
    val versionTag = BuildConfig.VERSION_NAME.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val appInfo = context.applicationInfo
    val baseApk = File(appInfo.sourceDir)
    val splitApks = appInfo.splitSourceDirs?.map { File(it) }?.filter { it.exists() }.orEmpty()

    val effectiveFormat =
      when (format) {
        ExportPackageFormat.AUTO_UNIVERSAL ->
          if (splitApks.isNotEmpty()) ExportPackageFormat.XAPK_BUNDLE else ExportPackageFormat.APK_SINGLE
        else -> format
      }

    val fileName =
      when (effectiveFormat) {
        ExportPackageFormat.APK_SINGLE -> "Chadormalu_v$versionTag.apk"
        ExportPackageFormat.XAPK_BUNDLE -> "Chadormalu_v$versionTag.xapk"
        ExportPackageFormat.AAB_ARCHIVE -> "Chadormalu_v$versionTag.aab"
        ExportPackageFormat.AUTO_UNIVERSAL -> "Chadormalu_v$versionTag.apk"
      }

    val outFile = File(exportDir, fileName)
    if (outFile.exists()) outFile.delete()

    when (effectiveFormat) {
      ExportPackageFormat.APK_SINGLE -> {
        baseApk.copyTo(outFile, overwrite = true)
      }
      ExportPackageFormat.XAPK_BUNDLE, ExportPackageFormat.AAB_ARCHIVE -> {
        java.util.zip.ZipOutputStream(FileOutputStream(outFile)).use { zos ->
          zos.putNextEntry(ZipEntry("base.apk"))
          FileInputStream(baseApk).use { it.copyTo(zos) }
          zos.closeEntry()
          splitApks.forEachIndexed { idx, split ->
            zos.putNextEntry(ZipEntry("split_${idx}_${split.name}"))
            FileInputStream(split).use { it.copyTo(zos) }
            zos.closeEntry()
          }
          val manifestJson =
            """
            {
              "package_name": "${BuildConfig.APPLICATION_ID}",
              "version_code": ${BuildConfig.VERSION_CODE},
              "version_name": "${BuildConfig.VERSION_NAME}",
              "format": "${effectiveFormat.ext}",
              "split_count": ${splitApks.size}
            }
            """.trimIndent().toByteArray(Charsets.UTF_8)
          zos.putNextEntry(ZipEntry("manifest.json"))
          zos.write(manifestJson)
          zos.closeEntry()
        }
      }
      else -> baseApk.copyTo(outFile, overwrite = true)
    }

    return outFile
  }

  suspend fun shareApplicationPackage(
    context: Context,
    format: ExportPackageFormat = ExportPackageFormat.AUTO_UNIVERSAL,
  ): ExportResult =
    withContext(Dispatchers.IO) {
      runCatching {
        val file = buildPackageFileInCache(context, format)
        val mime =
          if (file.extension == "apk") "application/vnd.android.package-archive"
          else "application/octet-stream"
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val clipData = ClipData.newUri(context.contentResolver, file.name, uri)
        val sendIntent =
          Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Chadormalu App v${BuildConfig.VERSION_NAME}")
            putExtra(
              Intent.EXTRA_TEXT,
              "سوپر اپلیکیشن شرکت معدنی و صنعتی چادرملو (نسخه ${BuildConfig.VERSION_NAME})",
            )
            this.clipData = clipData
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          }
        val chooser =
          Intent.createChooser(sendIntent, "اشتراک‌گذاری مستقیم برنامه").apply {
            this.clipData = clipData
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }

        withContext(Dispatchers.Main) {
          context.startActivity(chooser)
        }
        ExportResult(
          success = true,
          fileName = file.name,
          savedUri = uri,
          message = "فایل ${file.name} برای اشتراک‌گذاری آماده شد.",
        )
      }.getOrElse { e ->
        Log.e(TAG, "Package sharing failed", e)
        ExportResult(
          success = false,
          fileName = "",
          message = e.localizedMessage ?: "خطا در آماده‌سازی بسته اشتراک‌گذاری",
        )
      }
    }

  suspend fun exportToDownloads(
    context: Context,
    format: ExportPackageFormat,
  ): ExportResult =
    withContext(Dispatchers.IO) {
      runCatching {
        val cachedFile = buildPackageFileInCache(context, format)
        val mime =
          if (cachedFile.extension == "apk") "application/vnd.android.package-archive"
          else "application/octet-stream"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Downloads.DISPLAY_NAME, cachedFile.name)
              put(MediaStore.Downloads.MIME_TYPE, mime)
              put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Chadormalu")
              put(MediaStore.Downloads.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val destUri =
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
              ?: error("امکان ایجاد فایل در پوشه Downloads وجود ندارد.")

          resolver.openOutputStream(destUri)?.use { out ->
            FileInputStream(cachedFile).use { input -> input.copyTo(out) }
          } ?: error("عدم دسترسی به جریان خروجی فایل")

          values.clear()
          values.put(MediaStore.Downloads.IS_PENDING, 0)
          resolver.update(destUri, values, null, null)

          ExportResult(
            success = true,
            fileName = cachedFile.name,
            savedUri = destUri,
            message = "بسته ${cachedFile.name} در پوشه Downloads/Chadormalu ذخیره شد.",
          )
        } else {
          // Pre-API 29 fallback uses SAF or FileProvider direct share prompt
          ExportResult(
            success = false,
            fileName = cachedFile.name,
            message = "NEEDS_SAF",
          )
        }
      }.getOrElse { e ->
        Log.e(TAG, "Export to Downloads failed", e)
        ExportResult(
          success = false,
          fileName = "",
          message = e.localizedMessage ?: "خطا در ذخیره فایل در دانلودها",
        )
      }
    }

  suspend fun writePackageToSafUri(
    context: Context,
    destUri: Uri,
    format: ExportPackageFormat,
  ): ExportResult =
    withContext(Dispatchers.IO) {
      runCatching {
        val cachedFile = buildPackageFileInCache(context, format)
        context.contentResolver.openOutputStream(destUri)?.use { out ->
          FileInputStream(cachedFile).use { input -> input.copyTo(out) }
        } ?: error("امکان نوشتن در مسیر انتخابی وجود ندارد.")
        ExportResult(
          success = true,
          fileName = cachedFile.name,
          savedUri = destUri,
          message = "فایل ${cachedFile.name} با موفقیت ذخیره شد.",
        )
      }.getOrElse { e ->
        ExportResult(success = false, fileName = "", message = e.localizedMessage ?: "خطا در ذخیره SAF")
      }
    }
}
