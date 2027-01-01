package com.example.ui.walkthrough3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import com.example.model.WalkthroughStructureKind
import com.example.model.WalkthroughWorldSpec
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.tan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Geo-referenced Web Mercator satellite imagery mosaic + terrain elevation helper.
 *
 * Honesty & Technical Accuracy Note:
 * - Satellite tiles are real Web Mercator z16 imagery fetched from Esri World Imagery (primary)
 *   or Google Satellite (fallback), cached on disk for offline reliability.
 * - UVs are cropped/aligned strictly to `computeWorldGeoBounds(world)` inside the stitched 3x3
 *   tile bounds so the map pad matches real coordinates without stretching.
 * - Elevation (`sampleElevationMeters`) is currently a **regional approximate baseline**
 *   (Yazd/Saghand/Ardakan plateau altitude) combined with a smooth procedural desert mountain ring,
 *   NOT an authoritative fetched SRTM/ASTER raster DEM.
 */
object Gl3dTerrainGeoProvider {

  data class GeoTileCoord(val zoom: Int, val x: Int, val y: Int)

  data class GeoBounds(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double,
  )

  data class UvRect(
    val u0: Float,
    val v0: Float,
    val u1: Float,
    val v1: Float,
  )

  enum class SatelliteLoadStatus(val labelFa: String) {
    IDLE("آماده دانلود"),
    LOADING("در حال دریافت کاشی‌ها..."),
    READY_ONLINE("دریافت آنلاین (Esri/Google)"),
    READY_CACHE("بارگذاری از کش محلی"),
    OFFLINE_FALLBACK("آفلاین — بافت شنی رویه‌ای"),
  }

  data class GeoSatelliteResult(
    val bitmap: Bitmap?,
    val uvRect: UvRect,
    val status: SatelliteLoadStatus,
    val attribution: String = "Esri World Imagery / Google Satellite (Web Mercator z16)",
    val downloadedTiles: Int = 0,
  )

  fun latLngToTile(lat: Double, lng: Double, zoom: Int): GeoTileCoord {
    val n = 1 shl zoom
    val clampedLat = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clampedLat)
    val x = floor((lng + 180.0) / 360.0 * n).toInt().coerceIn(0, n - 1)
    val y = floor((1.0 - asinh(tan(rad)) / PI) / 2.0 * n).toInt().coerceIn(0, n - 1)
    return GeoTileCoord(zoom, x, y)
  }

  fun latLngToWorldMercatorFraction(lat: Double, lng: Double): Pair<Double, Double> {
    val clampedLat = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clampedLat)
    val fx = (lng + 180.0) / 360.0
    val fy = (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0
    return fx to fy
  }

  fun tileToLatLngNorthWest(coord: GeoTileCoord): Pair<Double, Double> {
    val n = (1 shl coord.zoom).toDouble()
    val lng = coord.x / n * 360.0 - 180.0
    val latRad = atan(sinh(PI * (1.0 - 2.0 * coord.y / n)))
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
   * Computes exact Web Mercator UV sub-rectangle mapping [worldBounds] inside the stitched
   * 3x3 tile mosaic centered on [centerTile], eliminating satellite image stretching.
   */
  fun computeMosaicUvRect(
    worldBounds: GeoBounds,
    centerTile: GeoTileCoord,
    gridRadiusTiles: Int = 1,
  ): UvRect {
    val n = (1 shl centerTile.zoom).toDouble()
    val minTileX = (centerTile.x - gridRadiusTiles).toDouble()
    val minTileY = (centerTile.y - gridRadiusTiles).toDouble()
    val spanTiles = (gridRadiusTiles * 2 + 1).toDouble()

    val (wMinX, wMaxY) = latLngToWorldMercatorFraction(worldBounds.minLat, worldBounds.minLng)
    val (wMaxX, wMinY) = latLngToWorldMercatorFraction(worldBounds.maxLat, worldBounds.maxLng)

    val u0 = ((wMinX * n - minTileX) / spanTiles).toFloat().coerceIn(0f, 1f)
    val u1 = ((wMaxX * n - minTileX) / spanTiles).toFloat().coerceIn(0f, 1f)
    val v0 = ((wMinY * n - minTileY) / spanTiles).toFloat().coerceIn(0f, 1f)
    val v1 = ((wMaxY * n - minTileY) / spanTiles).toFloat().coerceIn(0f, 1f)

    // Guard against degenerate UV spans if zoom is too tight for world bounds
    return if (u1 - u0 > 0.02f && v1 - v0 > 0.02f) {
      UvRect(u0, v0, u1, v1)
    } else {
      UvRect(0f, 0f, 1f, 1f)
    }
  }

  /**
   * Approximate regional plateau elevation (meters ASL) for Yazd/Saghand/Ardakan combined with
   * procedural terrain ring geometry. Clearly labeled as approximate (not raw SRTM DEM).
   */
  fun sampleElevationMeters(world: WalkthroughWorldSpec, wx: Float, wz: Float): Float {
    val baseAsl =
      when (world.id) {
        "walk_mining_chadormalu" -> 1520f // Saghand mining plateau (approx)
        "walk_solar_omid" -> 1090f // Ardakan desert plain (approx)
        "walk_ccpp_sarv", "walk_substation_sarv" -> 1110f
        else -> 1125f
      }
    return baseAsl + sampleTerrainLocalY(wx, wz, world.worldHalfWidth, world.worldHalfDepth) * 1.45f
  }

  /**
   * Selects the optimal Web Mercator zoom so a 3x3 satellite mosaic covers the world's real
   * Google Maps footprint cleanly without stretching or clipping.
   */
  fun recommendedSatelliteZoom(world: WalkthroughWorldSpec): Int {
    val maxSpanMeters = maxOf(world.realWidthMeters, world.realDepthMeters)
    return when {
      maxSpanMeters >= 3_600 -> 14
      maxSpanMeters >= 1_450 -> 15
      else -> 16
    }
  }

  /**
   * Single source of truth for local OpenGL terrain height (`Y`) so structures, trees, engineer,
   * and patrol SUV stay grounded accurately inside the industrial pad and outer ridges.
   */
  fun sampleTerrainLocalY(x: Float, z: Float, hw: Float, hd: Float): Float {
    val d = hypot(x, z)
    val safeRadius = hw.coerceAtLeast(hd) + 95f
    if (d < safeRadius) return 0f
    val fadeSpan = (420f + hw.coerceAtLeast(hd) * 0.25f)
    val t = ((d - safeRadius) / fadeSpan).coerceIn(0f, 1f)
    val smooth = t * t * (3f - 2f * t)
    val ridge1 = sin(x * 0.0038f) * cos(z * 0.0034f) * 120f
    val ridge2 = sin(x * 0.0075f + z * 0.0058f) * 58f
    val baseRise = (d - safeRadius) * 0.19f
    return smooth * (baseRise + abs(ridge1) + abs(ridge2) * 0.8f)
  }

  /**
   * Returns the top surface Y elevation of roads/aprons/terrain at `(wx, wz)` so dynamic entity
   * shadows, boots, and SUV tires NEVER clip below asphalt roads (`0.995f`) or concrete aprons (`0.70f`).
   */
  fun sampleWalkableSurfaceY(world: WalkthroughWorldSpec, wx: Float, wz: Float): Float {
    var topY = sampleTerrainLocalY(wx, wz, world.worldHalfWidth, world.worldHalfDepth)
    // Check raised aprons (top = 0.35 + 0.35 = 0.70f)
    for (ap in world.apronRects) {
      val rad = Math.toRadians((-ap.angleDeg).toDouble())
      val cs = cos(rad).toFloat()
      val sn = sin(rad).toFloat()
      val dx = wx - ap.x
      val dz = wz - ap.y
      val lx = dx * cs - dz * sn
      val lz = dx * sn + dz * cs
      if (abs(lx) <= ap.width * 0.5f && abs(lz) <= ap.depth * 0.5f) {
        topY = maxOf(topY, 0.70f)
      }
    }
    // Check raised asphalt/concrete roads (top = 0.72 + 0.275 = 0.995f)
    for (road in world.roads) {
      val halfW = road.width * 0.5f + 2f
      for (i in 0 until road.points.lastIndex) {
        val (x1, z1) = road.points[i]
        val (x2, z2) = road.points[i + 1]
        if (pointToSegmentDistance(wx, wz, x1, z1, x2, z2) <= halfW) {
          topY = maxOf(topY, 1.01f)
          break
        }
      }
    }
    // Ensure flat industrial pad satellite overlay (0.14f) doesn't cover ground shadows
    if (topY < 0.16f && abs(wx) <= world.worldHalfWidth && abs(wz) <= world.worldHalfDepth) {
      topY = 0.16f
    }
    return topY
  }

  private fun pointToSegmentDistance(px: Float, pz: Float, x1: Float, z1: Float, x2: Float, z2: Float): Float {
    val dx = x2 - x1
    val dz = z2 - z1
    val lenSq = dx * dx + dz * dz
    if (lenSq < 0.0001f) return hypot(px - x1, pz - z1)
    val t = (((px - x1) * dx + (pz - z1) * dz) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (x1 + t * dx), pz - (z1 + t * dz))
  }

  /**
   * Computes whether a structure should receive a low-cost ground contact shadow quad.
   */
  internal fun shouldCastContactShadow(kind: WalkthroughStructureKind): Boolean =
    kind != WalkthroughStructureKind.WATER_POND &&
      kind != WalkthroughStructureKind.LAMP &&
      kind != WalkthroughStructureKind.WEATHER_MAST

  /**
   * Fetches and stitches a 3x3 real satellite mosaic centered on `world.mapPin` with disk cache
   * and returns exact aligned Web Mercator UV crop coordinates.
   */
  suspend fun loadSatelliteMosaic(
    context: Context,
    world: WalkthroughWorldSpec,
    zoom: Int = recommendedSatelliteZoom(world),
  ): GeoSatelliteResult =
    withContext(Dispatchers.IO) {
      val effectiveZoom = zoom.coerceIn(13, 17)
      val center = latLngToTile(world.mapPin.latitude, world.mapPin.longitude, effectiveZoom)
      val bounds = computeWorldGeoBounds(world)
      val uvRect = computeMosaicUvRect(bounds, center, gridRadiusTiles = 1)
      val attr = "Esri World Imagery / Google Satellite (Web Mercator z$effectiveZoom)"

      val cacheDir = File(context.cacheDir, "walkthrough_geo_tiles/${world.id}_z$effectiveZoom").apply { mkdirs() }
      val cachedMosaic = File(cacheDir, "mosaic_512.jpg")
      if (cachedMosaic.exists() && cachedMosaic.length() > 8_192L) {
        BitmapFactory.decodeFile(cachedMosaic.absolutePath)?.let {
          return@withContext GeoSatelliteResult(
            bitmap = it,
            uvRect = uvRect,
            status = SatelliteLoadStatus.READY_CACHE,
            attribution = attr,
            downloadedTiles = 9,
          )
        }
      }

      val tileSize = 256
      val mosaic = Bitmap.createBitmap(tileSize * 3, tileSize * 3, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(mosaic)
      var downloaded = 0

      for (dy in -1..1) {
        for (dx in -1..1) {
          val tx = center.x + dx
          val ty = center.y + dy
          val tileBmp = fetchSingleTile(tx, ty, effectiveZoom)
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
        return@withContext GeoSatelliteResult(
          bitmap = null,
          uvRect = uvRect,
          status = SatelliteLoadStatus.OFFLINE_FALLBACK,
          downloadedTiles = downloaded,
        )
      }

      val scaled = Bitmap.createScaledBitmap(mosaic, 512, 512, true)
      if (scaled !== mosaic) mosaic.recycle()
      runCatching {
        cachedMosaic.outputStream().use { out ->
          scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
      }
      GeoSatelliteResult(
        bitmap = scaled,
        uvRect = uvRect,
        status = SatelliteLoadStatus.READY_ONLINE,
        attribution = attr,
        downloadedTiles = downloaded,
      )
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
              setRequestProperty("User-Agent", "ChadormaluSuperApp/98.0 (Android)")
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
