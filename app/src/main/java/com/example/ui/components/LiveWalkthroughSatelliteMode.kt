package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.WalkthroughWorldSpec
import com.example.ui.theme.ChadormaluAmber
import com.example.ui.theme.EmeraldEco
import com.example.ui.theme.IndustrialCyan
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Live Google Maps Satellite Walkthrough: drives an animated engineer avatar directly across
 * the real high-zoom Google Hybrid satellite imagery using the virtual joystick, with zero
 * intent:// ERR_UNKNOWN_URL_SCHEME crashes.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveWalkthroughSatelliteMode(
  world: WalkthroughWorldSpec,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var lat by remember(world.id) { mutableDoubleStateOf(world.mapPin.latitude) }
  var lng by remember(world.id) { mutableDoubleStateOf(world.mapPin.longitude) }
  var zoom by remember(world.id) { mutableIntStateOf(19) }
  var headingRad by remember(world.id) { mutableFloatStateOf(0f) }
  var walkCycle by remember(world.id) { mutableFloatStateOf(0f) }
  var joyVec by remember(world.id) { mutableStateOf(Offset.Zero) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var lastPushNanos by remember { mutableStateOf(0L) }

  val initialHtml =
    remember(world.id) {
      buildSatelliteWalkHtml(world.mapPin.latitude, world.mapPin.longitude, 19)
    }

  LaunchedEffect(world.id) {
    var prev = 0L
    while (true) {
      withFrameNanos { now ->
        if (prev == 0L) prev = now
        val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.05f)
        prev = now
        val mag = hypot(joyVec.x, joyVec.y)
        if (mag > 0.12f) {
          val speedScale = if (zoom >= 20) 0.00018 else if (zoom >= 19) 0.00032 else 0.00058
          lat -= joyVec.y * dt * speedScale
          lng += joyVec.x * dt * speedScale * 1.18
          headingRad = atan2(joyVec.y, joyVec.x)
          walkCycle += dt * (1.2f + mag)
          if (now - lastPushNanos > 90_000_000L) {
            lastPushNanos = now
            webViewRef?.evaluateJavascript(
              String.format(Locale.US, "if(window.setWalkPos){window.setWalkPos(%.6f, %.6f, %d);}", lat, lng, zoom),
              null,
            )
          }
        }
      }
    }
  }

  Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      AndroidView(
        modifier = Modifier.fillMaxSize().testTag("walkthrough_satellite_webview"),
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webViewClient =
              object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                  val url = request?.url?.toString().orEmpty()
                  return !url.startsWith("http://") && !url.startsWith("https://")
                }
              }
            webViewRef = this
            loadDataWithBaseURL("https://leafletjs.com/", initialHtml, "text/html", "UTF-8", null)
          }
        },
        update = { view -> webViewRef = view },
      )

      // Center animated walking avatar on top of the live satellite imagery!
      val isMoving = hypot(joyVec.x, joyVec.y) > 0.12f
      Canvas(modifier = Modifier.size(64.dp).align(Alignment.Center)) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val stride = if (isMoving) sin(walkCycle * 11f) * 8f else 0f
        val bob = if (isMoving) abs(sin(walkCycle * 11f)) * 3.5f else 0f
        val fx = cos(headingRad)
        val fy = sin(headingRad)
        val sx = -fy
        val sy = fx

        drawCircle(Color(0x5522D3EE), radius = 24f, center = Offset(cx, cy))
        drawCircle(Color(0xFF22D3EE), radius = 24f, center = Offset(cx, cy), style = Stroke(2.4f))
        // Feet
        drawLine(Color(0xFF0F172A), Offset(cx + sx * 6f + fx * stride, cy + sy * 6f + fy * stride), Offset(cx, cy - bob), 5f, cap = StrokeCap.Round)
        drawLine(Color(0xFF1E293B), Offset(cx - sx * 6f - fx * stride, cy - sy * 6f - fy * stride), Offset(cx, cy - bob), 5f, cap = StrokeCap.Round)
        // Hard hat
        drawCircle(Color(0xFFFACC15), radius = 9.5f, center = Offset(cx, cy - 6f - bob))
        drawCircle(Color(0xFFEAB308), radius = 4.5f, center = Offset(cx + fx * 6f, cy - 6f - bob + fy * 6f))
      }

      // Live coordinates chip
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xCC061322),
        border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.55f)),
        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
      ) {
        Text(
          text = String.format(Locale.US, "%.5f°N  %.5f°E  •  Z%d", lat, lng, zoom),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }

      // HUD Controls in LTR so joystick is always bottom-left
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
          VirtualWalkJoystick(
            onVectorChanged = { joyVec = it },
            modifier = Modifier.align(Alignment.BottomStart),
          )
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xC8061322),
            border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.45f)),
            modifier = Modifier.align(Alignment.BottomEnd),
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              IconButton(
                onClick = {
                  zoom = (zoom + 1).coerceAtMost(21)
                  webViewRef?.evaluateJavascript(
                    String.format(Locale.US, "if(window.setWalkPos){window.setWalkPos(%.6f, %.6f, %d);}", lat, lng, zoom),
                    null,
                  )
                },
              ) {
                Icon(Icons.Rounded.Add, contentDescription = "بزرگ‌نمایی", tint = IndustrialCyan)
              }
              IconButton(
                onClick = {
                  zoom = (zoom - 1).coerceAtLeast(16)
                  webViewRef?.evaluateJavascript(
                    String.format(Locale.US, "if(window.setWalkPos){window.setWalkPos(%.6f, %.6f, %d);}", lat, lng, zoom),
                    null,
                  )
                },
              ) {
                Icon(Icons.Rounded.Remove, contentDescription = "کوچک‌نمایی", tint = IndustrialCyan)
              }
              IconButton(
                onClick = {
                  lat = world.mapPin.latitude
                  lng = world.mapPin.longitude
                  zoom = 19
                  webViewRef?.evaluateJavascript(
                    String.format(Locale.US, "if(window.setWalkPos){window.setWalkPos(%.6f, %.6f, %d);}", lat, lng, zoom),
                    null,
                  )
                },
              ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = "بازگشت به مرکز سایت", tint = ChadormaluAmber)
              }
            }
          }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = {
          val url =
            String.format(Locale.US, "https://earth.google.com/web/@%.6f,%.6f,1200a,400d,35y,0h,60t,0r", lat, lng)
          runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        },
        colors = ButtonDefaults.buttonColors(containerColor = EmeraldEco),
        modifier = Modifier.weight(1f).testTag("walkthrough_open_earth_button"),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
        Text("  Google Earth", maxLines = 1, fontWeight = FontWeight.Bold)
      }
      OutlinedButton(
        onClick = {
          val url = String.format(Locale.US, "https://www.google.com/maps/@%.6f,%.6f,19z/data=!3m1!1e3", lat, lng)
          runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        },
        border = BorderStroke(1.dp, IndustrialCyan.copy(alpha = 0.7f)),
        modifier = Modifier.weight(1f).testTag("walkthrough_open_maps_button"),
      ) {
        Text("Google Maps", maxLines = 1, fontWeight = FontWeight.Bold, color = IndustrialCyan)
      }
    }
  }
}

private fun buildSatelliteWalkHtml(lat: Double, lng: Double, zoom: Int): String =
  """
  <!DOCTYPE html>
  <html>
  <head>
    <meta charset="utf-8"/>
    <meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"/>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
    <style>
      html, body, #map { margin:0; padding:0; width:100%; height:100%; background:#071321; }
      .leaflet-control-attribution { display:none; }
    </style>
  </head>
  <body>
    <div id="map"></div>
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <script>
      var map = L.map('map', { zoomControl: false, maxZoom: 21, minZoom: 14 }).setView([$lat, $lng], $zoom);
      L.tileLayer('https://mt1.google.com/vt/lyrs=y&x={x}&y={y}&z={z}', { maxZoom: 21, maxNativeZoom: 20 }).addTo(map);
      window.setWalkPos = function(newLat, newLng, newZ) {
        map.setView([newLat, newLng], newZ, { animate: false });
      };
    </script>
  </body>
  </html>
  """.trimIndent()
