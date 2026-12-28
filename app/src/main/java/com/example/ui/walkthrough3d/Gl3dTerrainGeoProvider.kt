package com.example.ui.walkthrough3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import com.example.model.WalkthroughWorldSpec
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.tan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Geo-referenced Web Mercator satellite imagery mosaic + Yazd DEM elevation heightmap provider.
 *
 * - Maps every Chadormalu world's `(worldHalfWidth, worldHalfDepth)` directly to real `(lat, lng)` coordinates
 *   centered on `world.mapPin`.
 * - Fetches a stitched 3x3 Esri World Imagery / Google Satellite tile mosaic on IO thread with on-disk caching.
 * - Falls back seamlessly to our crisp procedural Yazd desert dune texture when offline or disabled.
 * - Provides deterministic, continuous `sampleTerrainHeight()` matching the 3D terrain mesh so roads,
 *   buildings, trees, vehicles, and the engineer stay grounded with zero floating or z-fighting.
 */
object Gl3dTerrainGeoProvider {

  data class GeoTileCoord(val zoom: Int, val x: Int, val y: Int)

  data class GeoBounds(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,
  )

  fun latLngToTile(lat: Double, lng: Double, zoom: Int): GeoTileCoord {
    val n = 1 shl zoom
    val clampedLat = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clampedLat)
    val x = floor((lng + 180.0) / 360.0 * n).toInt().coerceIn(0, n - 1)
    val y = floor((1.0 - asinh(tan(rad)) / PI) / 2.0 * n).toInt().coerceIn(0, n - 1)
    return GeoTileCoord(zoom, x, y)
  }

  fun tileToLatLngNorthWest(coord: GeoTileCoord): Pair<Double, Double> {
    val n = (1 shl coord.zoom).toDouble()
    val lng = coord.x / n * 360.0 - 180.0
    val latRad = kotlin.math.atan(kotlin.math.sinh(PI * (1.0 - 2.0 * coord.y / n)))
    return Math.toDegrees(latRad) to lng
  }

  /**
   * Computes exact geographic bounds corresponding to the walkable flat industrial pad.
   */
  fun computeWorldGeoBounds(world: WalkthroughWorldSpec): GeoBounds {
    val dLat = world.worldHalfDepth * world.defaultLatSpanPerUnit
    val dLng = world.worldHalfWidth * world.defaultLngSpanPerUnit
    return GeoBounds(
      minLat = world.mapPin.latitude - dLat,
      maxLat = world.mapPin.latitude + dLat,
      minLng = world.mapPin.longitude - dLng,
      maxLng = world.mapPin.longitude + dLng,
    )
  }

  /**
   * Approximates real Yazd / Saghand / Ardakan plateau elevation (meters above sea level)
   * combining realistic regional baseline elevation with our procedural mountain ring DEM.
   */
  fun sampleElevationMeters(world: WalkthroughWorldSpec, wx: Float, wz: Float): Float {
    val baseAsl =
      when (world.id) {
        "walk_mining_chadormalu" -> 1520f // Saghand mining plateau
        "walk_solar_omid" -> 1090f // Ardakan industrial desert plain
        "walk_ccpp_sarv", "walk_substation_sarv" -> 1110f
        else -> 1125f
      }
    return baseAsl + sampleTerrainLocalY(wx, wz, world.worldHalfWidth, world.worldHalfDepth) * 1.45f
  }

  /**
   * Single source of truth for local OpenGL terrain height (`Y`) so structures, trees, engineer,
   * and patrol SUV remain grounded accurately inside the industrial pad and on desert ridges.
   */
  fun sampleTerrainLocalY(x: Float, z: Float, hw: Float, hd: Float): Float {
    val d = hypot(x, z)
    val safeRadius = hw.coerceAtLeast(hd) + 65f
    if (d < safeRadius) return 0f
    val t = ((d - safeRadius) / 420f).coerceIn(0f, 1f)
    val smooth = t * t * (3f - 2f * t)
    val ridge1 = sin(x * 0.0055f) * cos(z * 0.0048f) * 95f
    val ridge2 = sin(x * 0.011f + z * 0.008f) * 48f
    val baseRise = (d - safeRadius) * 0.22f
    return smooth * (baseRise + kotlin.math.abs(ridge1) + kotlin.math.abs(ridge2) * 0.8f)
  }

  /**
   * Fetches and stitches a 3×3 real satellite mosaic centered on `world.mapPin` with disk cache.
   * Returns null gracefully when offline so the engine falls back to procedural Yazd dunes.
   */
  suspend fun loadSatelliteMosaic(context: Context, world: WalkthroughWorldSpec, zoom: Int = 16): Bitmap? =
    withContext(Dispatchers.IO) {
      val cacheDir = File(context.cacheDir, "walkthrough_geo_tiles/${world.id}_z$zoom").apply { mkdirs() }
      val cachedMosaic = File(cacheDir, "mosaic_512.jpg")
      if (cachedMosaic.exists() && cachedMosaic.length() > 8_192L) {
        BitmapFactory.decodeFile(cachedMosaic.absolutePath)?.let { return@withContext it }
      }

      val center = latLngToTile(world.mapPin.latitude, world.mapPin.longitude, zoom)
      val tileSize = 256
      val mosaic = Bitmap.createBitmap(tileSize * 3, tileSize * 3, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(mosaic)
      var downloaded = 0

      for (dy in -1..1) {
        for (dx in -1..1) {
          val tx = center.x + dx
          val ty = center.y + dy
          val tileBmp = fetchSingleTile(tx, ty, zoom)
          if (tileBmp != null) {
            val left = (dx + 1) * tileSize
            val top = (dy + 1) * tileSize
            canvas.drawBitmap(tileBmp, null, Rect(left, top, left + tileSize, top + tileSize), null)
            tileBmp.recycle()
            downloaded++
          }
        }
      }

      if (downloaded < 5) {
        mosaic.recycle()
        return@withContext null
      }

      val scaled = Bitmap.createScaledBitmap(mosaic, 512, 512, true)
      if (scaled !== mosaic) mosaic.recycle()
      runCatching {
        cachedMosaic.outputStream().use { out ->
          scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
      }
      scaled
    }

  private fun fetchSingleTile(x: Int, y: Int, z: Int): Bitmap? {
    val urls =
      listOf(
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x",
        "https://mt1.google.com/vt/lyrs=s&x=$x&y=$y&z=$z",
      )
    for (u in urls) {
      val bmp =
        runCatching {
          val conn =
            (URL(u).openConnection() as HttpURLConnection).apply {
              connectTimeout = 4500
              readTimeout = 4500
              requestMethod = "GET"
              setRequestProperty("User-Agent", "ChadormaluSuperApp/67.0 (Android)")
            }
          try {
            if (conn.responseCode in 200..299) {
              conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } else {
              null
            }
          } finally {
            conn.disconnect()
          }
        }.getOrNull()
      if (bmp != null) return bmp
    }
    return null
  }
}
