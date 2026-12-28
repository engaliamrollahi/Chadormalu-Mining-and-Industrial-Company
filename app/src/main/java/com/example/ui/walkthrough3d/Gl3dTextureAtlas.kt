package com.example.ui.walkthrough3d

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.opengl.GLES20
import android.opengl.GLUtils
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal enum class GlMatTex {
  DESERT,
  ASPHALT,
  CONCRETE,
  METAL_ROOF,
  BUILDING_WALL,
  GLASS_OFFICE,
  SOLAR_PV,
  STACK_STRIPED,
  TANK_WHITE,
  WATER_POND,
  CANOPY_BLUE,
  FOLIAGE,
  STEEL_DARK,
  SHADOW_SOFT,
  SOLID_WHITE,
}

internal class Gl3dTextureAtlas {
  private val texIds = IntArray(GlMatTex.entries.size)

  fun loadAll() {
    GlMatTex.entries.forEachIndexed { idx, mat ->
      val bmp = generateTexture(mat)
      texIds[idx] = uploadMipmappedTexture(bmp, clampEdge = (mat == GlMatTex.SHADOW_SOFT))
      bmp.recycle()
    }
  }

  fun idOf(mat: GlMatTex): Int = texIds[mat.ordinal]

  fun dispose() {
    GLES20.glDeleteTextures(texIds.size, texIds, 0)
  }

  private fun uploadMipmappedTexture(bmp: Bitmap, clampEdge: Boolean): Int {
    val ids = IntArray(1)
    GLES20.glGenTextures(1, ids, 0)
    val id = ids[0]
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
    val wrap = if (clampEdge) GLES20.GL_CLAMP_TO_EDGE else GLES20.GL_REPEAT
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
    GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
    return id
  }

  private fun generateTexture(mat: GlMatTex): Bitmap {
    return when (mat) {
      GlMatTex.DESERT -> makeDesertTexture(512)
      GlMatTex.ASPHALT -> makeAsphaltTexture(512)
      GlMatTex.CONCRETE -> makeConcreteTexture(512)
      GlMatTex.METAL_ROOF -> makeCorrugatedMetalTexture(512)
      GlMatTex.BUILDING_WALL -> makeBuildingWallTexture(512)
      GlMatTex.GLASS_OFFICE -> makeGlassOfficeTexture(512)
      GlMatTex.SOLAR_PV -> makeSolarPvTexture(512)
      GlMatTex.STACK_STRIPED -> makeStackStripedTexture(512)
      GlMatTex.TANK_WHITE -> makeTankWhiteTexture(512)
      GlMatTex.WATER_POND -> makeWaterTexture(512)
      GlMatTex.CANOPY_BLUE -> makeCanopyBlueTexture(256)
      GlMatTex.FOLIAGE -> makeFoliageTexture(256)
      GlMatTex.STEEL_DARK -> makeSteelDarkTexture(256)
      GlMatTex.SHADOW_SOFT -> makeSoftShadowTexture(128)
      GlMatTex.SOLID_WHITE -> Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
    }
  }

  private fun makeDesertTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val pixels = IntArray(sz * sz)
    val rng = Random(42)
    for (y in 0 until sz) {
      val ny = y.toFloat() / sz
      for (x in 0 until sz) {
        val nx = x.toFloat() / sz
        // Seamless periodic wind-rippled Yazd sand dunes
        val ripple = sin((nx * 14f + sin(ny * 6.283185f * 2f) * 0.45f) * 6.283185f) * 0.5f + 0.5f
        val macro = sin(nx * 6.283185f * 2f) * cos(ny * 6.283185f * 2f) * 0.5f + 0.5f
        val grain = (rng.nextFloat() - 0.5f) * 0.14f
        val tone = (0.45f + ripple * 0.18f + macro * 0.22f + grain).coerceIn(0f, 1f)
        val r = (182 + tone * 46).toInt().coerceIn(0, 255)
        val g = (146 + tone * 44).toInt().coerceIn(0, 255)
        val b = (102 + tone * 38).toInt().coerceIn(0, 255)
        pixels[y * sz + x] = Color.rgb(r, g, b)
      }
    }
    bmp.setPixels(pixels, 0, sz, 0, 0, sz, sz)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    // Scatter pebbles, dry gravel patches, and faint wind streaks
    for (i in 0 until 650) {
      val px = rng.nextFloat() * sz
      val py = rng.nextFloat() * sz
      val rad = 0.9f + rng.nextFloat() * 3.8f
      val dark = rng.nextBoolean()
      p.color = if (dark) Color.argb(55 + rng.nextInt(55), 112, 82, 52) else Color.argb(45 + rng.nextInt(40), 238, 214, 178)
      c.drawCircle(px, py, rad, p)
    }
    return bmp
  }

  private fun makeAsphaltTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sz * sz)
    val rng = Random(107)
    for (y in 0 until sz) {
      for (x in 0 until sz) {
        val nx = x.toFloat() / sz
        // Subtle twin tire polish tracks
        val trackL = abs(nx - 0.30f)
        val trackR = abs(nx - 0.70f)
        val polish = ((0.14f - trackL).coerceAtLeast(0f) + (0.14f - trackR).coerceAtLeast(0f)) * 45f
        val aggregate = (rng.nextFloat() - 0.5f) * 28f
        val base = (54f + aggregate + polish).toInt().coerceIn(24, 118)
        pixels[y * sz + x] = Color.rgb(base, base + 3, base + 9)
      }
    }
    bmp.setPixels(pixels, 0, sz, 0, 0, sz, sz)
    return bmp
  }

  private fun makeConcreteTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val pixels = IntArray(sz * sz)
    val rng = Random(303)
    for (y in 0 until sz) {
      for (x in 0 until sz) {
        val speck = (rng.nextFloat() - 0.5f) * 24f
        val base = (164f + speck).toInt().coerceIn(110, 212)
        pixels[y * sz + x] = Color.rgb(base + 3, base, base - 7)
      }
    }
    bmp.setPixels(pixels, 0, sz, 0, 0, sz, sz)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.argb(95, 76, 80, 88)
      strokeWidth = 3f
    }
    // Expansion joints grid
    for (step in 0..sz step (sz / 4)) {
      c.drawLine(step.toFloat(), 0f, step.toFloat(), sz.toFloat(), p)
      c.drawLine(0f, step.toFloat(), sz.toFloat(), step.toFloat(), p)
    }
    // Subtle dust mottling
    for (i in 0 until 120) {
      p.style = Paint.Style.FILL
      p.color = Color.argb(18, 138, 116, 86)
      c.drawCircle(rng.nextFloat() * sz, rng.nextFloat() * sz, 14f + rng.nextFloat() * 32f, p)
    }
    return bmp
  }

  private fun makeCorrugatedMetalTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint()
    val rng = Random(505)
    for (x in 0 until sz) {
      val rib = sin(x * 0.38f) * 0.5f + 0.5f
      val v = (158 + rib * 44).toInt().coerceIn(100, 235)
      p.color = Color.rgb(v - 4, v, v + 8)
      c.drawLine(x.toFloat(), 0f, x.toFloat(), sz.toFloat(), p)
    }
    p.color = Color.argb(70, 42, 52, 68)
    p.strokeWidth = 2f
    for (y in 0 until sz step 128) c.drawLine(0f, y.toFloat(), sz.toFloat(), y.toFloat(), p)
    for (i in 0 until 200) {
      p.color = Color.argb(14, 150, 120, 90)
      c.drawCircle(rng.nextFloat() * sz, rng.nextFloat() * sz, 10f, p)
    }
    return bmp
  }

  private fun makeBuildingWallTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(0f, 0f, 0f, sz.toFloat(), Color.rgb(214, 222, 232), Color.rgb(168, 178, 192), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, sz.toFloat(), sz.toFloat(), p)
    p.shader = null
    // Horizontal cladding panel seams
    p.color = Color.argb(55, 71, 85, 105)
    p.strokeWidth = 2f
    for (y in 0 until sz step 32) c.drawLine(0f, y.toFloat(), sz.toFloat(), y.toFloat(), p)
    // Industrial steel column pilasters
    p.color = Color.argb(95, 100, 116, 139)
    for (x in 0 until sz step 128) c.drawRect(x.toFloat(), 0f, (x + 12).toFloat(), sz.toFloat(), p)
    // Sunlit dark-blue clerestory windows along upper band
    for (x in 22 until sz step 64) {
      p.color = Color.rgb(28, 62, 102)
      c.drawRect(x.toFloat(), 76f, (x + 42).toFloat(), 132f, p)
      p.color = Color.argb(120, 147, 197, 253)
      c.drawRect((x + 3).toFloat(), 80f, (x + 20).toFloat(), 126f, p)
      p.color = Color.rgb(226, 232, 240)
      p.style = Paint.Style.STROKE
      p.strokeWidth = 2.5f
      c.drawRect(x.toFloat(), 76f, (x + 42).toFloat(), 132f, p)
      p.style = Paint.Style.FILL
    }
    // Lower louver vent grilles
    for (x in 26 until sz step 128) {
      p.color = Color.rgb(72, 86, 104)
      c.drawRect(x.toFloat(), 320f, (x + 76).toFloat(), 412f, p)
      p.color = Color.rgb(42, 52, 66)
      for (ly in 328 until 408 step 12) {
        c.drawLine((x + 4).toFloat(), ly.toFloat(), (x + 72).toFloat(), ly.toFloat(), p)
      }
    }
    return bmp
  }

  private fun makeGlassOfficeTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val rng = Random(808)
    p.shader = LinearGradient(0f, 0f, sz.toFloat(), sz.toFloat(), Color.rgb(34, 82, 134), Color.rgb(16, 42, 74), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, sz.toFloat(), sz.toFloat(), p)
    p.shader = null
    val cols = 8
    val rows = 8
    val cw = sz.toFloat() / cols
    val ch = sz.toFloat() / rows
    for (r in 0 until rows) {
      for (col in 0 until cols) {
        val lit = rng.nextFloat() < 0.35f
        p.color = if (lit) Color.argb(120, 210, 232, 255) else Color.argb(75, 56, 122, 178)
        c.drawRect(col * cw + 4f, r * ch + 4f, (col + 1) * cw - 4f, (r + 1) * ch - 4f, p)
      }
    }
    // Crisp aluminum mullions
    p.color = Color.rgb(198, 212, 228)
    p.strokeWidth = 5f
    for (i in 0..cols) c.drawLine(i * cw, 0f, i * cw, sz.toFloat(), p)
    for (i in 0..rows) c.drawLine(0f, i * ch, sz.toFloat(), i * ch, p)
    return bmp
  }

  private fun makeSolarPvTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(0f, 0f, sz.toFloat(), sz.toFloat(), Color.rgb(18, 52, 112), Color.rgb(10, 30, 72), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, sz.toFloat(), sz.toFloat(), p)
    p.shader = null
    // Solar cell silicon bevels & silver busbars
    val cellsX = 12
    val cellsY = 6
    val cw = sz.toFloat() / cellsX
    val ch = sz.toFloat() / cellsY
    for (y in 0 until cellsY) {
      for (x in 0 until cellsX) {
        val shade = ((x * 7 + y * 13) % 15) - 7
        p.color = Color.rgb((19 + shade).coerceIn(8, 48), (60 + shade * 2).coerceIn(24, 108), (132 + shade * 3).coerceIn(72, 190))
        c.drawRect(x * cw + 2.5f, y * ch + 2.5f, (x + 1) * cw - 2.5f, (y + 1) * ch - 2.5f, p)
      }
    }
    // Crisp silver gridlines
    p.color = Color.rgb(198, 222, 248)
    p.strokeWidth = 2.6f
    for (i in 0..cellsX) c.drawLine(i * cw, 0f, i * cw, sz.toFloat(), p)
    for (i in 0..cellsY) c.drawLine(0f, i * ch, sz.toFloat(), i * ch, p)
    // Bright outer aluminum module frame
    p.style = Paint.Style.STROKE
    p.strokeWidth = 10f
    p.color = Color.rgb(220, 232, 245)
    c.drawRect(5f, 5f, sz - 5f, sz - 5f, p)
    return bmp
  }

  private fun makeStackStripedTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint()
    // Base weathered white steel chimney with bold red aviation warning bands at top!
    p.color = Color.rgb(232, 235, 240)
    c.drawRect(0f, 0f, sz.toFloat(), sz.toFloat(), p)
    p.color = Color.rgb(208, 44, 36)
    c.drawRect(0f, sz * 0.04f, sz.toFloat(), sz * 0.16f, p)
    c.drawRect(0f, sz * 0.28f, sz.toFloat(), sz * 0.40f, p)
    c.drawRect(0f, sz * 0.52f, sz.toFloat(), sz * 0.62f, p)
    // Subtle dark soot rim at very top
    p.shader = LinearGradient(0f, 0f, 0f, sz * 0.08f, Color.argb(140, 28, 32, 38), Color.TRANSPARENT, Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, sz.toFloat(), sz * 0.08f, p)
    p.shader = null
    // Circumferential plate seam lines
    p.color = Color.argb(65, 72, 82, 96)
    p.strokeWidth = 2f
    for (y in 0 until sz step 48) c.drawLine(0f, y.toFloat(), sz.toFloat(), y.toFloat(), p)
    return bmp
  }

  private fun makeTankWhiteTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.shader = LinearGradient(0f, 0f, 0f, sz.toFloat(), Color.rgb(245, 247, 250), Color.rgb(212, 206, 196), Shader.TileMode.CLAMP)
    c.drawRect(0f, 0f, sz.toFloat(), sz.toFloat(), p)
    p.shader = null
    // Welded steel ring seams
    p.color = Color.argb(75, 110, 118, 128)
    p.strokeWidth = 2.5f
    for (y in 0 until sz step 64) c.drawLine(0f, y.toFloat(), sz.toFloat(), y.toFloat(), p)
    // Vertical plate joints
    for (x in 0 until sz step 128) c.drawLine(x.toFloat(), 0f, x.toFloat(), sz.toFloat(), p)
    // Safety stripe band near base
    p.color = Color.rgb(220, 140, 28)
    c.drawRect(0f, sz * 0.84f, sz.toFloat(), sz * 0.88f, p)
    return bmp
  }

  private fun makeWaterTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sz * sz)
    for (y in 0 until sz) {
      val ny = y.toFloat() / sz
      for (x in 0 until sz) {
        val nx = x.toFloat() / sz
        val w1 = sin((nx * 6f + ny * 4f) * 6.283185f) * 0.5f + 0.5f
        val w2 = cos((nx * 9f - ny * 7f) * 6.283185f) * 0.5f + 0.5f
        val caustic = (w1 * 0.55f + w2 * 0.45f)
        val r = (18 + caustic * 62).toInt().coerceIn(0, 255)
        val g = (146 + caustic * 66).toInt().coerceIn(0, 255)
        val b = (176 + caustic * 62).toInt().coerceIn(0, 255)
        pixels[y * sz + x] = Color.rgb(r, g, b)
      }
    }
    bmp.setPixels(pixels, 0, sz, 0, 0, sz, sz)
    return bmp
  }

  private fun makeCanopyBlueTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint()
    for (x in 0 until sz) {
      val rib = sin(x * 0.42f) * 0.5f + 0.5f
      p.color = Color.rgb((18 + rib * 24).toInt(), (108 + rib * 44).toInt(), (192 + rib * 48).toInt())
      c.drawLine(x.toFloat(), 0f, x.toFloat(), sz.toFloat(), p)
    }
    return bmp
  }

  private fun makeFoliageTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    c.drawColor(Color.rgb(34, 72, 32))
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val rng = Random(991)
    for (i in 0 until 850) {
      val px = rng.nextFloat() * sz
      val py = rng.nextFloat() * sz
      val r = 4f + rng.nextFloat() * 10f
      val leaf = Path().apply {
        moveTo(px, py - r)
        lineTo(px + r * 0.65f, py + r * 0.6f)
        lineTo(px - r * 0.65f, py + r * 0.6f)
        close()
      }
      val g = 74 + rng.nextInt(72)
      p.color = Color.rgb(22 + rng.nextInt(32), g, 18 + rng.nextInt(26))
      c.drawPath(leaf, p)
    }
    return bmp
  }

  private fun makeSteelDarkTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    c.drawColor(Color.rgb(66, 76, 90))
    val p = Paint().apply { strokeWidth = 3f }
    for (i in -sz..sz step 28) {
      p.color = Color.argb(80, 32, 38, 48)
      c.drawLine(i.toFloat(), 0f, (i + sz).toFloat(), sz.toFloat(), p)
      c.drawLine((i + sz).toFloat(), 0f, i.toFloat(), sz.toFloat(), p)
    }
    return bmp
  }

  private fun makeSoftShadowTexture(sz: Int): Bitmap {
    val bmp = Bitmap.createBitmap(sz, sz, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        sz * 0.5f,
        sz * 0.5f,
        sz * 0.48f,
        intArrayOf(Color.argb(175, 0, 0, 0), Color.argb(85, 0, 0, 0), Color.TRANSPARENT),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
    }
    c.drawCircle(sz * 0.5f, sz * 0.5f, sz * 0.48f, p)
    return bmp
  }
}
