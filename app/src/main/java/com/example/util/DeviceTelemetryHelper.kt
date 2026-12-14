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
import java.net.URLEncoder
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

  fun resolveManufacturerPhoneImageUrls(
    fullName: String,
    model: String,
  ): List<String> {
    val key = "${fullName.lowercase(Locale.US)} ${model.lowercase(Locale.US)}"
    val urls = mutableListOf<String>()
    when {
      "s26 ultra" in key || "sm-s948" in key -> {
        urls += "https://images.samsung.com/is/image/samsung/assets/us/smartphones/galaxy-s26-ultra/images/galaxy-s26-ultra-features-kv-1.jpg?imbypass=true"
        urls += "https://images.samsung.com/in/smartphones/galaxy-s26-ultra/images/galaxy-s26-ultra-features-kv.jpg?imbypass=true"
        urls += "https://images.samsung.com/is/image/samsung/assets/us/smartphones/galaxy-s25-ultra/S25U-MLP-FT02-KV-EOL-MO.jpg?\$720_N_JPG\$"
      }
      "s25 ultra" in key || "sm-s938" in key -> {
        urls += "https://images.samsung.com/is/image/samsung/assets/us/smartphones/galaxy-s25-ultra/S25U-MLP-FT02-KV-EOL-MO.jpg?\$720_N_JPG\$"
        urls += "https://design.samsung.com/global/contents/galaxy-s25/img/samsung-galaxy-s25-kv.png"
      }
      "galaxy s25" in key || "sm-s93" in key || "s26" in key || "sm-s94" in key -> {
        urls += "https://design.samsung.com/global/contents/galaxy-s25/img/samsung-galaxy-s25-kv.png"
        urls += "https://images.samsung.com/is/image/samsung/assets/us/smartphones/galaxy-s25-ultra/S25U-MLP-FT02-KV-EOL-MO.jpg?\$720_N_JPG\$"
      }
      "samsung" in key || "galaxy" in key || "sm-" in key -> {
        urls += "https://design.samsung.com/global/contents/galaxy-s25/img/samsung-galaxy-s25-kv.png"
      }
      "pixel" in key -> {
        urls += "https://lh3.googleusercontent.com/EZ1J-gFzMWfAXKe51qtr-5jWH-TcHdTqZpSFcXdopWDTi-GkDbAqhGwJclQSMPKDeIrHBa4GB_xa_O_4_sqUrGRbeUXwTYumme8=w1132-h738-rw-nu"
      }
    }
    return urls.distinct()
  }

  fun resolveFallbackPhoneImageUrl(
    fullName: String,
    model: String,
  ): String {
    val cleanQuery = fullName.replace(Regex("\\(.*?\\)"), "").trim().ifBlank { model.trim() }.ifBlank { "Android smartphone" }
    val encoded = runCatching { URLEncoder.encode("$cleanQuery phone", "UTF-8") }.getOrDefault("Android+smartphone")
    return resolveManufacturerPhoneImageUrls(fullName, model).firstOrNull()
      ?: "https://tse1.mm.bing.net/th?q=$encoded&w=480&h=480&c=7&rs=1&p=0"
  }

  fun resolveGsmArenaFallbackUrl(
    fullName: String,
    model: String,
  ): String {
    val key = "${fullName.lowercase(Locale.US)} ${model.lowercase(Locale.US)}"
    return when {
      "s26 ultra" in key || "sm-s948" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-ultra-sm-s938.jpg"
      "s25 ultra" in key || "sm-s938" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-ultra-sm-s938.jpg"
      "s24 ultra" in key || "sm-s928" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-ultra-5g-sm-s928.jpg"
      "s23 ultra" in key || "sm-s918" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s23-ultra-5g.jpg"
      "galaxy s2" in key || "sm-s9" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s24-5g-sm-s921.jpg"
      "galaxy a55" in key || "sm-a55" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a55.jpg"
      "galaxy a54" in key || "sm-a54" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a54-5g.jpg"
      "galaxy a35" in key || "sm-a35" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a35.jpg"
      "galaxy a" in key || "sm-a" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-a55.jpg"
      "redmi note 13" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-redmi-note-13-pro-5g.jpg"
      "poco" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-poco-x6-pro.jpg"
      "xiaomi" in key || "redmi" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/xiaomi-14.jpg"
      "pixel" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/google-pixel-9-pro.jpg"
      "honor" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/honor-magic6-pro.jpg"
      "huawei" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/huawei-pura-70-ultra.jpg"
      "oneplus" in key ->
        "https://fdn2.gsmarena.com/vv/bigpic/oneplus-12.jpg"
      else ->
        "https://fdn2.gsmarena.com/vv/bigpic/samsung-galaxy-s25-ultra-sm-s938.jpg"
    }
  }

  fun buildImageCandidateUrls(device: ConnectedDeviceRecord): List<String> {
    val cleanQuery =
      device.deviceFullName.replace(Regex("\\(.*?\\)"), "").trim()
        .ifBlank { device.modelName.trim() }
        .ifBlank { "Samsung Galaxy smartphone" }
    val encodedFull = runCatching { URLEncoder.encode("$cleanQuery smartphone", "UTF-8") }.getOrDefault("smartphone")
    val encodedModel = runCatching { URLEncoder.encode("${device.brandName} ${device.modelName}", "UTF-8") }.getOrDefault(encodedFull)
    return buildList {
      if (device.deviceImageUrl.startsWith("https://")) add(device.deviceImageUrl)
      // 1) Official manufacturer CDN (Samsung, Google Store, etc.)
      addAll(resolveManufacturerPhoneImageUrls(device.deviceFullName, device.modelName))
      // 2) Direct unfiltered image CDN mirrors (Bing / Google-compatible HTTPS)
      add("https://tse1.mm.bing.net/th?q=$encodedFull&w=480&h=480&c=7&rs=1&p=0")
      add("https://tse2.mm.bing.net/th?q=$encodedModel&w=480&h=480&c=7&rs=1&p=0")
      // 3) GSMArena fallback (with Referer in Coil)
      add(resolveGsmArenaFallbackUrl(device.deviceFullName, device.modelName))
    }.distinct()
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
    cachedImageUrl: String = "",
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

    val imageUrl =
      cachedImageUrl.ifBlank { resolveFallbackPhoneImageUrl(fullName, model) }

    return ConnectedDeviceRecord(
      deviceId = safeDocId,
      accountKey = accountKey.ifBlank { "guest" },
      accountLabel = accountLabel.ifBlank { "کاربر مهمان" },
      deviceFullName = fullName,
      brandName = brand,
      deviceImageUrl = imageUrl,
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

  private val imageProbeClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(3, TimeUnit.SECONDS)
      .readTimeout(3, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }

  private const val BROWSER_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

  suspend fun enrichOnlineTelemetry(
    context: Context,
    baseline: ConnectedDeviceRecord,
  ): ConnectedDeviceRecord =
    withContext(Dispatchers.IO) {
      val localIp = resolveLocalIpv4Address()
      val geo = fetchPublicIpAndLocation()

      val manufacturerUrls = resolveManufacturerPhoneImageUrls(baseline.deviceFullName, baseline.modelName)
      val googleUrls = fetchGooglePhoneImageUrls(baseline.deviceFullName, baseline.modelName)
      val wikiUrl = fetchWikipediaPhoneImageUrl(baseline.deviceFullName, baseline.modelName)

      val cleanQuery =
        baseline.deviceFullName.replace(Regex("\\(.*?\\)"), "").trim()
          .ifBlank { baseline.modelName.trim() }
          .ifBlank { "Samsung Galaxy smartphone" }
      val encodedFull = runCatching { URLEncoder.encode("$cleanQuery smartphone", "UTF-8") }.getOrDefault("smartphone")
      val bingUrl = "https://tse1.mm.bing.net/th?q=$encodedFull&w=480&h=480&c=7&rs=1&p=0"
      val gsmUrl = resolveGsmArenaFallbackUrl(baseline.deviceFullName, baseline.modelName)

      // Priority:
      // 1) Official manufacturer site (Samsung / Google Store)
      // 2) Google Images CDN (loads reliably without VPN if manufacturer site is filtered)
      // 3) Bing direct CDN & Wikipedia & GSMArena
      val orderedCandidates =
        buildList {
          addAll(manufacturerUrls)
          addAll(googleUrls)
          add(bingUrl)
          if (wikiUrl.isNotBlank()) add(wikiUrl)
          add(gsmUrl)
        }.distinct()

      val reachableUrl = probeReachableImageUrl(orderedCandidates)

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

      val finalImage =
        reachableUrl.ifBlank {
          googleUrls.firstOrNull()
            ?: manufacturerUrls.firstOrNull()
            ?: bingUrl
        }

      baseline.copy(
        deviceImageUrl = finalImage,
        deviceLocation = resolvedLoc,
        deviceIp = resolvedIp,
        simNetwork = resolvedCarrier,
        lastSeenMillis = System.currentTimeMillis(),
      )
    }

  private fun probeReachableImageUrl(candidates: List<String>): String {
    for (url in candidates) {
      if (!url.startsWith("https://")) continue
      val ok =
        runCatching {
          val builder =
            Request.Builder()
              .url(url)
              .header("User-Agent", BROWSER_USER_AGENT)
              .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
          if ("gsmarena.com" in url) {
            builder.header("Referer", "https://www.gsmarena.com/")
          }
          imageProbeClient.newCall(builder.build()).execute().use { resp ->
            val contentType = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
            val isImage = contentType.startsWith("image/") || contentType.contains("octet-stream")
            val firstByte = runCatching { resp.body?.source()?.peek()?.readByte() }.isSuccess
            resp.isSuccessful && isImage && firstByte
          }
        }.getOrDefault(false)
      if (ok) return url
    }
    return ""
  }

  private fun fetchGooglePhoneImageUrls(
    fullName: String,
    model: String,
  ): List<String> {
    val cleanName =
      fullName.replace(Regex("\\(.*?\\)"), "").trim().ifBlank { model.trim() }
    if (cleanName.contains("Android Device", ignoreCase = true) || cleanName.contains("SDK_GPHONE", ignoreCase = true)) {
      return emptyList()
    }
    return runCatching {
      val query = URLEncoder.encode("$cleanName phone official image", "UTF-8")
      val url = "https://www.google.com/search?tbm=isch&udm=2&hl=en&safe=active&q=$query"
      val req =
        Request.Builder()
          .url(url)
          .header("User-Agent", BROWSER_USER_AGENT)
          .header("Accept-Language", "en-US,en;q=0.9")
          .build()
      imageProbeClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return@runCatching emptyList()
        val html =
          resp.body?.string().orEmpty()
            .replace("\\u003d", "=")
            .replace("\\u0026", "&")
            .replace("\\x3d", "=")
            .replace("\\x26", "&")
            .replace("&amp;", "&")
            .replace("\\/", "/")
        val tbnRegex =
          Regex("""https://encrypted-tbn0\.gstatic\.com/images\?q=tbn:[A-Za-z0-9_\-]+(?:&usqp=[A-Za-z0-9]+)?""")
        val gstaticUrls = tbnRegex.findAll(html).map { it.value }.distinct().take(4).toList()
        val gUserRegex =
          Regex("""https://lh3\.googleusercontent\.com/[A-Za-z0-9_\-=/]+""")
        val lh3Urls =
          gUserRegex.findAll(html)
            .map { it.value }
            .filter { it.length > 36 && !it.contains("favicon", ignoreCase = true) }
            .distinct()
            .take(2)
            .toList()
        (gstaticUrls + lh3Urls).distinct()
      }
    }.getOrDefault(emptyList())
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

  private fun fetchWikipediaPhoneImageUrl(
    fullName: String,
    model: String,
  ): String {
    val cleanName =
      fullName.replace(Regex("\\(.*?\\)"), "").trim().ifBlank { model.trim() }
    if (cleanName.contains("Android Device", ignoreCase = true) || cleanName.contains("SDK_GPHONE", ignoreCase = true)) {
      return ""
    }
    return runCatching {
      val query = URLEncoder.encode(cleanName, "UTF-8")
      val url =
        "https://en.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$query&gsrlimit=2&prop=pageimages&piprop=thumbnail&pithumbsize=420&format=json"
      val req =
        Request.Builder()
          .url(url)
          .header("User-Agent", "ChadormaluApp/${BuildConfig.VERSION_NAME} (https://engaliamrollahi.github.io)")
          .build()
      httpClient.newCall(req).execute().use { resp ->
        if (!resp.isSuccessful) return@runCatching ""
        val root = JSONObject(resp.body?.string().orEmpty())
        val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching ""
        val keys = pages.keys()
        while (keys.hasNext()) {
          val page = pages.optJSONObject(keys.next()) ?: continue
          val thumb = page.optJSONObject("thumbnail")?.optString("source", "").orEmpty()
          if (thumb.startsWith("https://")) {
            return@runCatching thumb
          }
        }
        ""
      }
    }.getOrDefault("")
  }
}
