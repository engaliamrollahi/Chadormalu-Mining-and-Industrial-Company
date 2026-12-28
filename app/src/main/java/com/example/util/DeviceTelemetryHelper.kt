package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import com.example.BuildConfig
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

@Serializable
data class ConnectedDeviceRecord(
  val deviceId: String,
  val accountKey: String = "guest",
  val accountLabel: String = "کاربر مهمان",
  val deviceFullName: String,
  val brandName: String,
  /**
   * Deprecated remote image field retained solely for backward-compatible JSON decoding
   * of historical DataStore / Firestore records. Always sanitized to empty so untrusted
   * external URLs can never render in the Connected Devices UI.
   */
  val deviceImageUrl: String = "",
  val appVersion: String,
  val serialNumber: String,
  val modelName: String,
  val androidVersion: String,
  val deviceLocation: String,
  val deviceIp: String,
  val simNetwork: String,
  val lastSeenMillis: Long = System.currentTimeMillis(),
)

object DeviceTelemetryHelper {

  private val httpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(4, TimeUnit.SECONDS)
      .readTimeout(4, TimeUnit.SECONDS)
      .build()
  }

  private val modelToMarketingName: List<Pair<String, String>> =
    listOf(
      "SM-S948" to "Samsung Galaxy S26 Ultra",
      "SM-S946" to "Samsung Galaxy S26+",
      "SM-S941" to "Samsung Galaxy S26",
      "SM-S938" to "Samsung Galaxy S25 Ultra",
      "SM-S936" to "Samsung Galaxy S25+",
      "SM-S931" to "Samsung Galaxy S25",
      "SM-S928" to "Samsung Galaxy S24 Ultra",
      "SM-S926" to "Samsung Galaxy S24+",
      "SM-S921" to "Samsung Galaxy S24",
      "SM-S918" to "Samsung Galaxy S23 Ultra",
      "SM-S916" to "Samsung Galaxy S23+",
      "SM-S911" to "Samsung Galaxy S23",
      "SM-S908" to "Samsung Galaxy S22 Ultra",
      "SM-A556" to "Samsung Galaxy A55 5G",
      "SM-A546" to "Samsung Galaxy A54 5G",
      "SM-A356" to "Samsung Galaxy A35 5G",
      "SM-A346" to "Samsung Galaxy A34 5G",
      "SM-A256" to "Samsung Galaxy A25 5G",
      "SM-A155" to "Samsung Galaxy A15",
      "SM-A156" to "Samsung Galaxy A15 5G",
      "SM-F956" to "Samsung Galaxy Z Fold6",
      "SM-F741" to "Samsung Galaxy Z Flip6",
      "24030PN60" to "Xiaomi 14 Ultra",
      "23127PN0C" to "Xiaomi 14",
      "2312DRA50" to "Xiaomi Redmi Note 13 Pro 5G",
      "23117RA68" to "Xiaomi Redmi Note 13 Pro",
      "23124RA7E" to "Xiaomi Redmi Note 13",
      "2311DRK48" to "Xiaomi Poco X6 Pro",
      "23122PCD1" to "Xiaomi Poco X6",
      "PIXEL 9 PRO" to "Google Pixel 9 Pro",
      "PIXEL 9" to "Google Pixel 9",
      "PIXEL 8 PRO" to "Google Pixel 8 Pro",
      "PIXEL 8" to "Google Pixel 8",
      "PIXEL 7" to "Google Pixel 7",
    )

  /**
   * Sanitizes a [ConnectedDeviceRecord] by stripping any previously cached remote image URL
   * from older app versions so Connected Devices always renders the deterministic local asset.
   */
  fun sanitizeRecord(record: ConnectedDeviceRecord): ConnectedDeviceRecord =
    if (record.deviceImageUrl.isNotEmpty()) record.copy(deviceImageUrl = "") else record

  fun resolveBrandName(manufacturer: String): String {
    val clean = manufacturer.trim()
    if (clean.isEmpty()) return "Android"
    return when (clean.lowercase(Locale.US)) {
      "samsung" -> "Samsung"
      "xiaomi" -> "Xiaomi"
      "redmi" -> "Redmi"
      "poco" -> "POCO"
      "google" -> "Google"
      "huawei" -> "Huawei"
      "honor" -> "Honor"
      "oneplus" -> "OnePlus"
      "motorola" -> "Motorola"
      "realme" -> "Realme"
      "oppo" -> "OPPO"
      "vivo" -> "vivo"
      "sony" -> "Sony"
      "nokia" -> "Nokia"
      "asus" -> "ASUS"
      "nothing" -> "Nothing"
      else -> clean.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
    }
  }

  fun resolveMarketingName(
    manufacturer: String,
    model: String,
    device: String = "",
  ): String {
    val brand = resolveBrandName(manufacturer)
    val upperModel = model.trim().uppercase(Locale.US)
    val matched = modelToMarketingName.firstOrNull { (prefix, _) -> upperModel.startsWith(prefix) }
    if (matched != null) return matched.second

    if (upperModel.startsWith("SDK_GPHONE") || upperModel.startsWith("EMULATOR")) {
      return "$brand Android Device (${model.trim()})"
    }
    if (model.trim().startsWith(brand, ignoreCase = true)) {
      return model.trim()
    }
    val devicePart = device.trim()
    return if (model.isNotBlank()) "$brand ${model.trim()}"
    else if (devicePart.isNotBlank()) "$brand $devicePart"
    else brand
  }

  fun resolveDeviceThumbnailKey(device: ConnectedDeviceRecord): String {
    val key = "${device.brandName} ${device.deviceFullName} ${device.modelName}".lowercase(Locale.US)
    return when {
      "fold" in key -> "foldable"
      "flip" in key -> "flip"
      "tablet" in key || "tab" in key -> "tablet"
      "emulator" in key || "sdk_gphone" in key -> "emulator"
      else -> "smartphone"
    }
  }

  fun normalizeSimOperatorName(
    rawOperatorName: String,
    mccMnc: String,
    activeTransportLabel: String,
  ): String {
    val cleanOp = rawOperatorName.trim()
    val code = mccMnc.trim()
    val upper = cleanOp.uppercase(Locale.US)
    return when {
      code == "43211" || "IR-MCI" in upper || "HAMRAH" in upper || upper == "MCI" ->
        "همراه اول (IR-MCI)"
      code == "43235" || "IRANCELL" in upper || "MTN" in upper ->
        "ایرانسل (MTN Irancell)"
      code == "43220" || "RIGHTEL" in upper ->
        "رایتل (RighTel)"
      code == "43232" || "TALIYA" in upper ->
        "تالیا (Taliya)"
      code == "43219" || "SHATEL" in upper ->
        "شاتل موبایل (Shatel Mobile)"
      cleanOp.isNotBlank() && !cleanOp.equals("Android", ignoreCase = true) ->
        cleanOp
      activeTransportLabel.isNotBlank() ->
        "$activeTransportLabel (بدون سیم‌کارت فعال)"
      else ->
        "نامشخص / بدون سیم‌کارت"
    }
  }

  @SuppressLint("HardwareIds")
  fun resolveSafeDeviceIdAndSerial(context: Context): Pair<String, String> {
    val androidId =
      runCatching {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
      }.getOrNull().orEmpty().trim()

    @Suppress("DEPRECATION")
    val legacySerial =
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
        runCatching { Build.SERIAL }.getOrNull().orEmpty().trim()
      } else {
        ""
      }

    val validLegacy = legacySerial.isNotBlank() && !legacySerial.equals("unknown", ignoreCase = true)
    val serialDisplay =
      when {
        validLegacy -> legacySerial.uppercase(Locale.US)
        androidId.isNotBlank() -> androidId.uppercase(Locale.US)
        else -> "DEV-${Build.MODEL.replace(Regex("[^A-Za-z0-9]"), "").take(10).ifBlank { "LOCAL" }}"
      }
    val safeDocId =
      serialDisplay.replace(Regex("[^A-Za-z0-9_\\-]"), "_").ifBlank { "current_device" }.take(64)
    return safeDocId to serialDisplay
  }

  fun resolveActiveTransportLabel(context: Context): String {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return ""
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return ""
    return when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "شبکه همراه"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN / Wi-Fi"
      else -> ""
    }
  }

  fun resolveLocalIpv4Address(): String {
    return runCatching {
      val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching ""
      while (interfaces.hasMoreElements()) {
        val ni = interfaces.nextElement()
        if (!ni.isUp || ni.isLoopback) continue
        val addrs = ni.inetAddresses
        while (addrs.hasMoreElements()) {
          val addr = addrs.nextElement()
          if (!addr.isLoopbackAddress && addr is Inet4Address) {
            val host = addr.hostAddress.orEmpty()
            if (host.isNotBlank()) return@runCatching host
          }
        }
      }
      ""
    }.getOrDefault("")
  }

  fun collectLocalSnapshot(
    context: Context,
    accountKey: String,
    accountLabel: String,
    cachedPublicIp: String = "",
    cachedLocation: String = "",
  ): ConnectedDeviceRecord {
    val manufacturer = Build.MANUFACTURER.orEmpty()
    val model = Build.MODEL.orEmpty().ifBlank { "Android Device" }
    val device = Build.DEVICE.orEmpty()
    val brand = resolveBrandName(manufacturer)
    val fullName = resolveMarketingName(manufacturer, model, device)
    val (safeDocId, serial) = resolveSafeDeviceIdAndSerial(context)

    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    val opName =
      runCatching {
        tm?.simOperatorName?.takeIf { it.isNotBlank() } ?: tm?.networkOperatorName.orEmpty()
      }.getOrDefault("")
    val mccMnc = runCatching { tm?.simOperator.orEmpty() }.getOrDefault("")
    val transport = resolveActiveTransportLabel(context)
    val simNetwork = normalizeSimOperatorName(opName, mccMnc, transport)

    val localIp = resolveLocalIpv4Address()
    val ipText =
      when {
        cachedPublicIp.isNotBlank() && localIp.isNotBlank() && cachedPublicIp != localIp ->
          "$cachedPublicIp ($localIp)"
        cachedPublicIp.isNotBlank() -> cachedPublicIp
        localIp.isNotBlank() -> localIp
        else -> "در حال دریافت..."
      }

    val tz = TimeZone.getDefault().id
    val locText =
      if (cachedLocation.isNotBlank()) cachedLocation
      else "منطقه زمانی: $tz"

    return ConnectedDeviceRecord(
      deviceId = safeDocId,
      accountKey = accountKey.ifBlank { "guest" },
      accountLabel = accountLabel.ifBlank { "کاربر مهمان" },
      deviceFullName = fullName,
      brandName = brand,
      deviceImageUrl = "",
      appVersion = "${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE})",
      serialNumber = serial,
      modelName = model,
      androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
      deviceLocation = locText,
      deviceIp = ipText,
      simNetwork = simNetwork,
      lastSeenMillis = System.currentTimeMillis(),
    )
  }

  suspend fun enrichOnlineTelemetry(
    context: Context,
    baseline: ConnectedDeviceRecord,
  ): ConnectedDeviceRecord =
    withContext(Dispatchers.IO) {
      val localIp = resolveLocalIpv4Address()
      val geo = fetchPublicIpAndLocation()

      val resolvedIp =
        when {
          geo.publicIp.isNotBlank() && localIp.isNotBlank() && geo.publicIp != localIp ->
            "${geo.publicIp} ($localIp)"
          geo.publicIp.isNotBlank() -> geo.publicIp
          localIp.isNotBlank() -> localIp
          else -> "آفلاین"
        }

      val resolvedLoc =
        geo.locationLabel.ifBlank {
          "آفلاین (${TimeZone.getDefault().id})"
        }

      val resolvedCarrier =
        if (baseline.simNetwork.contains("بدون سیم‌کارت") && geo.isp.isNotBlank()) {
          "${baseline.simNetwork} • ${geo.isp}"
        } else {
          baseline.simNetwork
        }

      baseline.copy(
        deviceImageUrl = "",
        deviceLocation = resolvedLoc,
        deviceIp = resolvedIp,
        simNetwork = resolvedCarrier,
        lastSeenMillis = System.currentTimeMillis(),
      )
    }

  private data class NetworkGeoResult(
    val publicIp: String = "",
    val locationLabel: String = "",
    val isp: String = "",
  )

  private fun fetchPublicIpAndLocation(): NetworkGeoResult {
    // Primary: ipwho.is (HTTPS, no API key)
    runCatching {
      val req =
        Request.Builder()
          .url("https://ipwho.is/")
          .header("User-Agent", "ChadormaluApp/${BuildConfig.VERSION_NAME} (Android)")
          .build()
      httpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return@runCatching
        val body = resp.body?.string().orEmpty()
        val json = JSONObject(body)
        if (json.optBoolean("success", false)) {
          val ip = json.optString("ip", "")
          val city = json.optString("city", "")
          val region = json.optString("region", "")
          val country = json.optString("country", "")
          val isp = json.optJSONObject("connection")?.optString("isp", "").orEmpty()
          val loc = listOf(city, region, country).filter { it.isNotBlank() }.distinct().joinToString("، ")
          if (ip.isNotBlank() || loc.isNotBlank()) {
            return NetworkGeoResult(publicIp = ip, locationLabel = loc, isp = isp)
          }
        }
      }
    }

    // Fallback: ipapi.co (HTTPS, no API key)
    runCatching {
      val req =
        Request.Builder()
          .url("https://ipapi.co/json/")
          .header("User-Agent", "ChadormaluApp/${BuildConfig.VERSION_NAME} (Android)")
          .build()
      httpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return@runCatching
        val json = JSONObject(resp.body?.string().orEmpty())
        val ip = json.optString("ip", "")
        val city = json.optString("city", "")
        val region = json.optString("region", "")
        val country = json.optString("country_name", "")
        val org = json.optString("org", "")
        val loc = listOf(city, region, country).filter { it.isNotBlank() }.distinct().joinToString("، ")
        if (ip.isNotBlank() || loc.isNotBlank()) {
          return NetworkGeoResult(publicIp = ip, locationLabel = loc, isp = org)
        }
      }
    }

    return NetworkGeoResult()
  }
}
