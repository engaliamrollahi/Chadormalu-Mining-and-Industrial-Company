package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.SiteView3dEntry
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Generates a lightweight HTML5 Leaflet satellite map with deep building-level zoom (up to z=21),
 * Google Satellite / Hybrid / Esri World Imagery layer switching, optional CSS 3D oblique tilt,
 * and interactive building markers.
 */
object SiteView3dHtmlBuilder {
  fun buildLiveSatelliteHtml(
    site: SiteView3dEntry,
    tilt3d: Boolean,
    tileMode: String, // "google_hybrid", "google_sat", "esri"
  ): String {
    val lat = String.format(Locale.US, "%.6f", site.mapPin.latitude)
    val lng = String.format(Locale.US, "%.6f", site.mapPin.longitude)
    val markersJs =
      site.hotspots.joinToString("\n") { h ->
        val mLat = String.format(Locale.US, "%.6f", site.mapPin.latitude + h.latOffset)
        val mLng = String.format(Locale.US, "%.6f", site.mapPin.longitude + h.lngOffset)
        val safeTitle = escapeJs(h.labelFa)
        val safeDetail = escapeJs(h.detail)
        """
        L.marker([$mLat, $mLng], {
          icon: L.divIcon({
            className: 'ch-pin',
            html: '<span>${h.number}</span>',
            iconSize: [26, 26],
            iconAnchor: [13, 13]
          })
        }).addTo(map).bindPopup('<div dir="rtl" style="font-family:sans-serif;min-width:150px"><b>${h.number}. $safeTitle</b><br/><span style="font-size:11px;color:#334155">$safeDetail</span></div>');
        """.trimIndent()
      }

    val tileUrl =
      when (tileMode) {
        "google_sat" -> "https://mt{s}.google.com/vt/lyrs=s&x={x}&y={y}&z={z}"
        "esri" -> "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
        else -> "https://mt{s}.google.com/vt/lyrs=y&x={x}&y={y}&z={z}"
      }
    val subdomainsJs = if (tileMode == "esri") "" else "subdomains: ['0','1','2','3'],"
    val maxNativeZoom = if (tileMode == "esri") 19 else 20
    val tiltTransform =
      if (tilt3d) "perspective(900px) rotateX(42deg) scale(1.28)"
      else "none"

    return """
      <!doctype html>
      <html lang="fa" dir="rtl">
      <head>
        <meta charset="utf-8" />
        <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no" />
        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
        <style>
          html, body { margin:0; padding:0; width:100%; height:100%; overflow:hidden; background:#0b1320; }
          #tilt-wrap {
            width:100%; height:100%;
            transform-origin: 50% 62%;
            transform: $tiltTransform;
            transition: transform 0.35s ease;
          }
          #map { width:100%; height:100%; background:#142033; }
          .ch-pin {
            background:#0284c7; color:#fff; border:2px solid #fff;
            border-radius:50%; width:26px; height:26px;
            display:flex; align-items:center; justify-content:center;
            font-weight:700; font-size:12px; box-shadow:0 2px 8px rgba(0,0,0,0.45);
          }
          .zoom-hud {
            position:fixed; bottom:10px; left:10px; z-index:9999;
            background:rgba(15,23,42,0.86); color:#7dd3fc;
            border:1px solid rgba(125,211,252,0.4); border-radius:10px;
            padding:4px 9px; font-family:monospace; font-size:11px; font-weight:bold;
          }
        </style>
      </head>
      <body>
        <div id="tilt-wrap"><div id="map"></div></div>
        <div id="zoomHud" class="zoom-hud">Z: ${site.defaultZoom}</div>
        <script>
          var map = L.map('map', {
            center: [$lat, $lng],
            zoom: ${site.defaultZoom},
            minZoom: 5,
            maxZoom: 21,
            zoomControl: false
          });
          L.tileLayer('$tileUrl', {
            maxNativeZoom: $maxNativeZoom,
            maxZoom: 21,
            $subdomainsJs
            crossOrigin: true
          }).addTo(map);
          L.circleMarker([$lat, $lng], {
            radius: 7, color:'#fff', weight:2, fillColor:'#f59e0b', fillOpacity:0.95
          }).addTo(map).bindPopup('<div dir="rtl"><b>${escapeJs(site.titleFa)}</b><br/><span style="font-size:11px">$lat, $lng</span></div>');
          $markersJs
          var hud = document.getElementById('zoomHud');
          function updateHud() {
            var z = map.getZoom();
            var label = z >= 20 ? ' (نمای نزدیک ساختمان)' : (z >= 18 ? ' (نمای سایت)' : '');
            hud.textContent = 'Z: ' + z + label;
          }
          map.on('zoomend', updateHud);
          updateHud();
          window.chZoomIn = function() { map.zoomIn(); };
          window.chZoomOut = function() { map.zoomOut(); };
          window.chZoomBuilding = function() { map.flyTo([$lat, $lng], 20, {duration: 0.7}); };
          window.chResetSite = function() { map.flyTo([$lat, $lng], ${site.defaultZoom}, {duration: 0.6}); };
          window.chFlyTo = function(tLat, tLng, z) { map.flyTo([tLat, tLng], z, {duration: 0.6}); };
        </script>
      </body>
      </html>
    """.trimIndent()
  }

  private fun escapeJs(raw: String): String =
    raw.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ")
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SiteView3dLiveSatelliteView(
  site: SiteView3dEntry,
  tileMode: String,
  tilt3d: Boolean,
  onToggleTilt3d: () -> Unit,
  focusRequest: Pair<Int, Int>? = null, // (hotspotNumber, requestCounter)
  modifier: Modifier = Modifier,
) {
  var isLoading by remember { mutableStateOf(true) }
  var hasError by remember { mutableStateOf(false) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  val html =
    remember(site.id, tileMode, tilt3d) {
      SiteView3dHtmlBuilder.buildLiveSatelliteHtml(site = site, tilt3d = tilt3d, tileMode = tileMode)
    }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.stopLoading()
      webViewRef?.destroy()
      webViewRef = null
    }
  }

  androidx.compose.runtime.LaunchedEffect(focusRequest, site.id) {
    val req = focusRequest ?: return@LaunchedEffect
    val hotspot = site.hotspots.firstOrNull { it.number == req.first } ?: return@LaunchedEffect
    val tLat = String.format(Locale.US, "%.6f", site.mapPin.latitude + hotspot.latOffset)
    val tLng = String.format(Locale.US, "%.6f", site.mapPin.longitude + hotspot.lngOffset)
    webViewRef?.evaluateJavascript("window.chFlyTo && window.chFlyTo($tLat, $tLng, 20)", null)
  }

  Box(
    modifier =
      modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0B1320))
        .border(1.2.dp, site.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
          settings.cacheMode = WebSettings.LOAD_DEFAULT
          settings.setSupportZoom(true)
          settings.builtInZoomControls = false
          webChromeClient = WebChromeClient()
          webViewClient =
            object : WebViewClient() {
              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                isLoading = true
                hasError = false
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                isLoading = false
              }

              override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?,
              ) {
                if (request?.isForMainFrame == true) {
                  isLoading = false
                  hasError = true
                }
              }
            }
          webViewRef = this
          loadDataWithBaseURL("https://leaflet.local/", html, "text/html", "UTF-8", null)
        }
      },
      update = { view ->
        val tagKey = "${site.id}|$tileMode|$tilt3d"
        if (view.tag != tagKey) {
          view.tag = tagKey
          isLoading = true
          hasError = false
          view.loadDataWithBaseURL("https://leaflet.local/", html, "text/html", "UTF-8", null)
        }
      },
    )

    if (isLoading) {
      CircularProgressIndicator(
        color = site.accentColor,
        modifier = Modifier.align(Alignment.Center).size(32.dp),
      )
    }

    if (hasError) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0F172A).copy(alpha = 0.9f),
        modifier = Modifier.align(Alignment.Center).padding(16.dp),
      ) {
        Text(
          text = "بارگذاری نقشه ماهواره‌ای زنده ناموفق بود. از «رندر سه‌بعدی هوایی» یا فیلترشکن استفاده کنید.",
          style = MaterialTheme.typography.bodySmall,
          color = Color.White,
          modifier = Modifier.padding(12.dp),
        )
      }
    }

    // Floating Map Controls (Zoom In/Out, Close-up Building Zoom, 3D Tilt, Reset)
    Column(
      modifier =
        Modifier.align(Alignment.TopEnd)
          .padding(8.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0F172A).copy(alpha = 0.85f)),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      IconButton(
        onClick = { webViewRef?.evaluateJavascript("window.chZoomIn && window.chZoomIn()", null) },
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "بزرگ‌نمایی", tint = Color.White, modifier = Modifier.size(18.dp))
      }
      IconButton(
        onClick = { webViewRef?.evaluateJavascript("window.chZoomOut && window.chZoomOut()", null) },
      ) {
        Icon(Icons.Rounded.Remove, contentDescription = "کوچک‌نمایی", tint = Color.White, modifier = Modifier.size(18.dp))
      }
      IconButton(
        onClick = { webViewRef?.evaluateJavascript("window.chZoomBuilding && window.chZoomBuilding()", null) },
      ) {
        Icon(
          Icons.Rounded.MyLocation,
          contentDescription = "زوم نزدیک به ساختمان",
          tint = Color(0xFF38BDF8),
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(onClick = onToggleTilt3d) {
        Icon(
          Icons.Rounded.ViewInAr,
          contentDescription = "تغییر زاویه مایل سه‌بعدی",
          tint = if (tilt3d) Color(0xFFF59E0B) else Color.White,
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(
        onClick = { webViewRef?.evaluateJavascript("window.chResetSite && window.chResetSite()", null) },
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = "بازنشانی نما", tint = Color.White, modifier = Modifier.size(18.dp))
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SiteView3dGoogleEarthWebView(
  site: SiteView3dEntry,
  modifier: Modifier = Modifier,
) {
  var isLoading by remember { mutableStateOf(true) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }

  DisposableEffect(Unit) {
    onDispose {
      webViewRef?.stopLoading()
      webViewRef?.destroy()
      webViewRef = null
    }
  }

  Box(
    modifier =
      modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0B1320))
        .border(1.2.dp, site.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { ctx ->
        WebView(ctx).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.loadWithOverviewMode = true
          settings.useWideViewPort = true
          settings.setSupportZoom(true)
          settings.builtInZoomControls = true
          settings.displayZoomControls = false
          webChromeClient = WebChromeClient()
          webViewClient =
            object : WebViewClient() {
              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                isLoading = true
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                isLoading = false
              }
            }
          webViewRef = this
          loadUrl(site.googleEarth3dUrl)
        }
      },
      update = { view ->
        if (view.tag != site.id) {
          view.tag = site.id
          isLoading = true
          view.loadUrl(site.googleEarth3dUrl)
        }
      },
    )

    if (isLoading) {
      Column(
        modifier = Modifier.align(Alignment.Center).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CircularProgressIndicator(color = site.accentColor, modifier = Modifier.size(30.dp))
        Text(
          text = "در حال بارگذاری Google Earth 3D...",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color(0xFF0F172A).copy(alpha = 0.85f),
      modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(14.dp))
        Text(
          text = "Google Earth 3D • زاویه ۶۰°",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
        )
      }
    }
  }
}

/**
 * Photorealistic oblique 3D aerial render viewer supporting deep pinch-to-zoom up to 8x
 * (close-up building detail!), pan, quick zoom buttons, clickable hotspot pins, and fullscreen modal.
 */
@Composable
fun SiteView3dAerialRenderViewer(
  site: SiteView3dEntry,
  selectedHotspotNumber: Int,
  onSelectHotspot: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var fullscreen by remember(site.id) { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    AerialZoomCanvas(
      site = site,
      selectedHotspotNumber = selectedHotspotNumber,
      onSelectHotspot = onSelectHotspot,
      onOpenFullscreen = { fullscreen = true },
      modifier = Modifier.fillMaxWidth().height(290.dp),
    )
  }

  if (fullscreen) {
    Dialog(
      onDismissRequest = { fullscreen = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(color = Color(0xFF0B1320), modifier = Modifier.fillMaxSize()) {
        Column(
          modifier = Modifier.fillMaxSize().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${site.titleFa} (زوم تا ۸×)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { fullscreen = false }) {
              Icon(Icons.Rounded.Close, contentDescription = "بستن تمام‌صفحه", tint = Color.White)
            }
          }
          AerialZoomCanvas(
            site = site,
            selectedHotspotNumber = selectedHotspotNumber,
            onSelectHotspot = onSelectHotspot,
            onOpenFullscreen = null,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          site.hotspots.firstOrNull { it.number == selectedHotspotNumber }?.let { h ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = site.accentColor.copy(alpha = 0.22f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${h.number}. ${h.labelFa}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(h.detail, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AerialZoomCanvas(
  site: SiteView3dEntry,
  selectedHotspotNumber: Int,
  onSelectHotspot: (Int) -> Unit,
  onOpenFullscreen: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  var scale by remember(site.id) { mutableFloatStateOf(1f) }
  var offsetX by remember(site.id) { mutableFloatStateOf(0f) }
  var offsetY by remember(site.id) { mutableFloatStateOf(0f) }
  val density = LocalDensity.current

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0B1320))
        .border(1.2.dp, site.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        .pointerInput(site.id) {
          detectTransformGestures { _, pan, zoom, _ ->
            val newScale = (scale * zoom).coerceIn(1f, 8f)
            scale = newScale
            if (newScale > 1f) {
              val maxX = (size.width * (newScale - 1f)) / 2f
              val maxY = (size.height * (newScale - 1f)) / 2f
              offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
              offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
            } else {
              offsetX = 0f
              offsetY = 0f
            }
          }
        },
  ) {
    BoxWithConstraints(
      modifier =
        Modifier.fillMaxSize()
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationX = offsetX
            translationY = offsetY
          },
    ) {
      val widthPx = with(density) { maxWidth.toPx() }
      val heightPx = with(density) { maxHeight.toPx() }
      val pinHalf = with(density) { 12.dp.toPx() }

      Image(
        painter = painterResource(id = site.aerialRenderRes),
        contentDescription = "نمای سه‌بعدی هوایی ${site.titleFa}",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )

      site.hotspots.forEach { h ->
        val selected = h.number == selectedHotspotNumber
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.offset {
                IntOffset(
                  (h.xNorm * widthPx - pinHalf).roundToInt(),
                  (h.yNorm * heightPx - pinHalf).roundToInt(),
                )
              }
              .minimumInteractiveComponentSize()
              .size(if (selected) 26.dp else 22.dp)
              .clip(CircleShape)
              .background(if (selected) site.accentColor else Color(0xFF0F172A).copy(alpha = 0.85f))
              .border(1.5.dp, Color.White, CircleShape)
              .clickable { onSelectHotspot(h.number) },
        ) {
          Text(
            text = h.number.toString(),
            color = Color.White,
            fontSize = if (selected) 11.sp else 10.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    // Zoom preset bar (1x, 2x, 4x, 8x close-up building view!)
    Row(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFF0F172A).copy(alpha = 0.82f))
          .padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      listOf(1f, 2f, 4f, 8f).forEach { z ->
        val active = (scale - z).let { kotlin.math.abs(it) < 0.4f }
        Surface(
          onClick = {
            scale = z
            if (z == 1f) {
              offsetX = 0f
              offsetY = 0f
            }
          },
          shape = RoundedCornerShape(6.dp),
          color = if (active) site.accentColor else Color.Transparent,
        ) {
          Text(
            text = "${z.toInt()}×",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
          )
        }
      }
    }

    if (onOpenFullscreen != null) {
      Surface(
        onClick = onOpenFullscreen,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F172A).copy(alpha = 0.82f),
        modifier = Modifier.align(Alignment.TopStart).padding(8.dp).minimumInteractiveComponentSize().testTag("view3d_fullscreen_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(Icons.Rounded.Fullscreen, contentDescription = "نمایش تمام‌صفحه", tint = Color.White, modifier = Modifier.size(16.dp))
          Text("تمام‌صفحه", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color(0xFF0F172A).copy(alpha = 0.78f),
      modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
    ) {
      Text(
        text = if (scale >= 3.5f) "نمای نزدیک ساختمان (${String.format(Locale.US, "%.1f", scale)}×)" else "زوم: ${String.format(Locale.US, "%.1f", scale)}×",
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF7DD3FC),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }
  }
}
