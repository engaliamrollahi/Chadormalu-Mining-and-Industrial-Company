package com.example.util

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class GitHubReleaseStatus(
  val checked: Boolean = false,
  val isUpdateAvailable: Boolean = false,
  val latestTag: String = "",
  val releaseUrl: String = "https://github.com/EngAliAmrollahi/ChadormaluApp/releases",
  val messageFa: String = "",
)

object GitHubReleaseChecker {
  private val client =
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .build()

  suspend fun checkLatestRelease(currentVersionName: String): GitHubReleaseStatus =
    withContext(Dispatchers.IO) {
      runCatching {
        val request =
          Request.Builder()
            .url("https://api.github.com/repos/EngAliAmrollahi/ChadormaluApp/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "ChadormaluApp/$currentVersionName")
            .build()
        client.newCall(request).execute().use { resp ->
          if (resp.code == 404) {
            return@withContext GitHubReleaseStatus(
              checked = true,
              isUpdateAvailable = false,
              latestTag = "v$currentVersionName",
              messageFa = "شما در حال استفاده از جدیدترین نسخه ($currentVersionName) هستید.",
            )
          }
          if (!resp.isSuccessful) {
            error("HTTP ${resp.code}")
          }
          val json = JSONObject(resp.body?.string().orEmpty())
          val tag = json.optString("tag_name", "v$currentVersionName")
          val url = json.optString("html_url", "https://github.com/EngAliAmrollahi")
          val remoteNum = tag.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 32.0
          val localNum = currentVersionName.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 32.0
          val hasUpdate = remoteNum > localNum
          GitHubReleaseStatus(
            checked = true,
            isUpdateAvailable = hasUpdate,
            latestTag = tag,
            releaseUrl = url,
            messageFa =
              if (hasUpdate) "نسخه جدید $tag در گیتهاب منتشر شده است!"
              else "تبریک! نسخه فعلی شما ($currentVersionName) کاملاً به‌روز است.",
          )
        }
      }.getOrElse { e ->
        GitHubReleaseStatus(
          checked = true,
          isUpdateAvailable = false,
          messageFa = "بررسی آنلاین گیتهاب انجام نشد (${e.localizedMessage ?: "خطای شبکه"}). در صورت نیاز VPN را روشن کنید.",
        )
      }
    }
}
