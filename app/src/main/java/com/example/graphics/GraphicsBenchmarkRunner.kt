package com.example.graphics

import android.app.ActivityManager
import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.sin

/**
 * Lightweight, representative OpenGL ES 2.0/3.0 GPU benchmark renderer.
 * Renders a shaded Chadormalu-style mini-scene (terrain mesh, rotating framed solar array,
 * vehicle silhouette, articulated engineer proxy, and alpha dust quads), performs a warmup
 * phase to eliminate shader compile spikes, then samples steady-state frame times.
 */
class GraphicsBenchmarkRenderer(
  private val context: Context,
  private val onProgress: (progress: Float, liveFps: Float) -> Unit,
  private val onFinished: (GraphicsBenchmarkResult) -> Unit,
) : GLSurfaceView.Renderer {

  private val finished = AtomicBoolean(false)
  private val cancelled = AtomicBoolean(false)

  private val warmupFramesTarget = 12
  private val sampleFramesTarget = 54
  private val maxDurationMs = 2_400L

  private var program = 0
  private var aPos = 0
  private var aNorm = 0
  private var uMvp = 0
  private var uModel = 0
  private var uColor = 0
  private var uSunDir = 0
  private var uTime = 0

  private lateinit var cubeBuf: FloatBuffer
  private lateinit var terrainBuf: FloatBuffer
  private var terrainVertCount = 0

  private val proj = FloatArray(16)
  private val view = FloatArray(16)
  private val vp = FloatArray(16)
  private val model = FloatArray(16)
  private val mvp = FloatArray(16)

  private var glRendererName = ""
  private var glVersionName = ""
  private var isGl3 = false
  private var startClockMs = 0L
  private var lastFrameNs = 0L
  private var frameCount = 0
  private val samplesMs = ArrayList<Float>(sampleFramesTarget + 8)

  fun requestCancel() {
    cancelled.set(true)
  }

  override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
    if (cancelled.get()) return
    runCatching {
      glRendererName = GLES20.glGetString(GLES20.GL_RENDERER).orEmpty()
      glVersionName = GLES20.glGetString(GLES20.GL_VERSION).orEmpty()
      isGl3 = glVersionName.contains("ES 3", ignoreCase = true)

      GLES20.glEnable(GLES20.GL_DEPTH_TEST)
      GLES20.glEnable(GLES20.GL_CULL_FACE)
      GLES20.glEnable(GLES20.GL_BLEND)
      GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
      GLES20.glClearColor(0.55f, 0.72f, 0.88f, 1.0f)

      val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
      val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
      program = GLES20.glCreateProgram().also {
        GLES20.glAttachShader(it, vs)
        GLES20.glAttachShader(it, fs)
        GLES20.glLinkProgram(it)
      }
      val linked = IntArray(1)
      GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linked, 0)
      if (linked[0] == 0) {
        val log = GLES20.glGetProgramInfoLog(program)
        GLES20.glDeleteProgram(program)
        program = 0
        emitFailure("خطا در کامپایل شیدر بنچمارک: $log", "Benchmark shader link error")
        return
      }
      aPos = GLES20.glGetAttribLocation(program, "aPos")
      aNorm = GLES20.glGetAttribLocation(program, "aNorm")
      uMvp = GLES20.glGetUniformLocation(program, "uMvp")
      uModel = GLES20.glGetUniformLocation(program, "uModel")
      uColor = GLES20.glGetUniformLocation(program, "uColor")
      uSunDir = GLES20.glGetUniformLocation(program, "uSunDir")
      uTime = GLES20.glGetUniformLocation(program, "uTime")

      cubeBuf = buildCubeBuffer()
      val terrainData = buildTerrainBuffer(grid = 22)
      terrainBuf = terrainData.first
      terrainVertCount = terrainData.second

      startClockMs = SystemClock.elapsedRealtime()
      lastFrameNs = 0L
      frameCount = 0
      samplesMs.clear()
    }.onFailure { err ->
      emitFailure(
        "خطا در راه‌اندازی تست گرافیک: ${err.localizedMessage ?: "نامشخص"}",
        "GPU benchmark init failed: ${err.localizedMessage ?: "unknown"}",
      )
    }
  }

  override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
    val safeW = width.coerceAtLeast(1)
    val safeH = height.coerceAtLeast(1)
    GLES20.glViewport(0, 0, safeW, safeH)
    Matrix.perspectiveM(proj, 0, 50f, safeW.toFloat() / safeH.toFloat(), 0.5f, 220f)
  }

  override fun onDrawFrame(gl: GL10?) {
    if (finished.get()) return
    if (cancelled.get()) {
      emitCancelled()
      return
    }
    if (program == 0) return

    val nowNs = System.nanoTime()
    val nowMs = SystemClock.elapsedRealtime()
    if (lastFrameNs > 0L) {
      val dtMs = (nowNs - lastFrameNs) / 1_000_000f
      if (frameCount >= warmupFramesTarget && dtMs > 0.25f && dtMs < 500f) {
        samplesMs.add(dtMs)
      }
    }
    lastFrameNs = nowNs
    frameCount++

    val elapsed = (nowMs - startClockMs).coerceAtLeast(1L)
    val t = elapsed / 1000f

    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
    GLES20.glUseProgram(program)

    val camAngle = t * 0.55f
    Matrix.setLookAtM(
      view, 0,
      sin(camAngle) * 24f, 11.5f, cos(camAngle) * 24f,
      0f, 1.8f, 0f,
      0f, 1f, 0f,
    )
    Matrix.multiplyMM(vp, 0, proj, 0, view, 0)
    GLES20.glUniform3f(uSunDir, 0.58f, 0.72f, 0.38f)
    GLES20.glUniform1f(uTime, t)

    // 1. Terrain mesh draw
    Matrix.setIdentityM(model, 0)
    drawBuffer(terrainBuf, terrainVertCount, 0.76f, 0.67f, 0.54f, 1.0f)

    // 2. Solar farm rack rows (64 tilted PV tables)
    for (r in 0 until 8) {
      for (c in 0 until 8) {
        val x = -11.5f + c * 3.1f
        val z = -10.5f + r * 2.6f
        Matrix.setIdentityM(model, 0)
        Matrix.translateM(model, 0, x, 1.0f, z)
        Matrix.rotateM(model, 0, 26f, 1f, 0f, 0f)
        Matrix.scaleM(model, 0, 2.1f, 0.08f, 1.4f)
        drawBuffer(cubeBuf, 36, 0.09f, 0.21f, 0.42f, 1.0f)
      }
    }

    // 3. Industrial turbine hall + HRSG stacks
    for (i in 0 until 3) {
      val bx = -6f + i * 6f
      Matrix.setIdentityM(model, 0)
      Matrix.translateM(model, 0, bx, 2.4f, -15.5f)
      Matrix.scaleM(model, 0, 4.4f, 4.8f, 3.8f)
      drawBuffer(cubeBuf, 36, 0.78f, 0.80f, 0.82f, 1.0f)

      Matrix.setIdentityM(model, 0)
      Matrix.translateM(model, 0, bx, 6.6f, -16.8f)
      Matrix.scaleM(model, 0, 0.85f, 5.2f, 0.85f)
      drawBuffer(cubeBuf, 36, 0.56f, 0.60f, 0.64f, 1.0f)
    }

    // 4. Moving patrol SUV proxy
    val suvX = sin(t * 0.9f) * 8.5f
    val suvZ = 6.5f + cos(t * 0.9f) * 2.2f
    Matrix.setIdentityM(model, 0)
    Matrix.translateM(model, 0, suvX, 0.95f, suvZ)
    Matrix.scaleM(model, 0, 3.2f, 1.15f, 1.65f)
    drawBuffer(cubeBuf, 36, 0.92f, 0.93f, 0.94f, 1.0f)

    // 5. Engineer figure proxy (torso + high-vis vest + helmet)
    Matrix.setIdentityM(model, 0)
    Matrix.translateM(model, 0, 0f, 1.25f, 9.2f)
    Matrix.scaleM(model, 0, 0.55f, 1.1f, 0.35f)
    drawBuffer(cubeBuf, 36, 0.96f, 0.49f, 0.08f, 1.0f)

    Matrix.setIdentityM(model, 0)
    Matrix.translateM(model, 0, 0f, 2.05f, 9.2f)
    Matrix.scaleM(model, 0, 0.38f, 0.34f, 0.38f)
    drawBuffer(cubeBuf, 36, 0.97f, 0.80f, 0.14f, 1.0f)

    // 6. Overdraw alpha dust / haze quads
    GLES20.glDepthMask(false)
    for (p in 0 until 8) {
      val angle = t * 0.4f + p * 0.785f
      Matrix.setIdentityM(model, 0)
      Matrix.translateM(model, 0, sin(angle) * 6f, 1.2f + (p % 3) * 0.8f, cos(angle) * 6f)
      Matrix.rotateM(model, 0, t * 25f + p * 30f, 0f, 1f, 0f)
      Matrix.scaleM(model, 0, 4.5f, 2.2f, 0.04f)
      drawBuffer(cubeBuf, 36, 0.86f, 0.78f, 0.65f, 0.09f)
    }
    GLES20.glDepthMask(true)

    val liveFps =
      if (samplesMs.isNotEmpty()) {
        (1000f / samplesMs.takeLast(8).average().toFloat().coerceAtLeast(1f)).coerceIn(1f, 240f)
      } else {
        0f
      }
    val progress = (samplesMs.size.toFloat() / sampleFramesTarget.toFloat())
      .coerceAtLeast(elapsed.toFloat() / maxDurationMs.toFloat() * 0.9f)
      .coerceIn(0f, 1f)
    onProgress(progress, liveFps)

    if (samplesMs.size >= sampleFramesTarget || (elapsed >= maxDurationMs && samplesMs.size >= 16)) {
      if (finished.compareAndSet(false, true)) {
        val result = GraphicsBenchmarkClassifier.classify(
          samplesMs = samplesMs.toList(),
          thermalStatus = queryThermalStatus(context),
          isLowRam = queryIsLowRam(context),
          isGl3Supported = isGl3,
          durationMs = elapsed,
          glRenderer = glRendererName,
          glVersion = glVersionName,
          timestampMs = System.currentTimeMillis(),
        )
        onFinished(result)
      }
    }
  }

  private fun drawBuffer(buf: FloatBuffer, vertCount: Int, r: Float, g: Float, b: Float, a: Float) {
    Matrix.multiplyMM(mvp, 0, vp, 0, model, 0)
    GLES20.glUniformMatrix4fv(uMvp, 1, false, mvp, 0)
    GLES20.glUniformMatrix4fv(uModel, 1, false, model, 0)
    GLES20.glUniform4f(uColor, r, g, b, a)

    buf.position(0)
    GLES20.glEnableVertexAttribArray(aPos)
    GLES20.glVertexAttribPointer(aPos, 3, GLES20.GL_FLOAT, false, 24, buf)

    buf.position(3)
    GLES20.glEnableVertexAttribArray(aNorm)
    GLES20.glVertexAttribPointer(aNorm, 3, GLES20.GL_FLOAT, false, 24, buf)

    GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertCount)
  }

  private fun emitCancelled() {
    if (finished.compareAndSet(false, true)) {
      onFinished(
        GraphicsBenchmarkClassifier.fallbackOnFailure(
          isLowRam = queryIsLowRam(context),
          thermalStatus = queryThermalStatus(context),
          cancelled = true,
          reasonFa = "تست گرافیک توسط کاربر لغو شد؛ تنظیم متعادل اعمال می‌شود.",
          reasonEn = "Benchmark cancelled; safe default applied.",
          timestampMs = System.currentTimeMillis(),
        ),
      )
    }
  }

  private fun emitFailure(reasonFa: String, reasonEn: String) {
    if (finished.compareAndSet(false, true)) {
      onFinished(
        GraphicsBenchmarkClassifier.fallbackOnFailure(
          isLowRam = queryIsLowRam(context),
          thermalStatus = queryThermalStatus(context),
          cancelled = false,
          reasonFa = reasonFa,
          reasonEn = reasonEn,
          timestampMs = System.currentTimeMillis(),
        ),
      )
    }
  }

  private fun compileShader(type: Int, src: String): Int {
    val shader = GLES20.glCreateShader(type)
    GLES20.glShaderSource(shader, src)
    GLES20.glCompileShader(shader)
    val compiled = IntArray(1)
    GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
    if (compiled[0] == 0) {
      val log = GLES20.glGetShaderInfoLog(shader)
      GLES20.glDeleteShader(shader)
      throw IllegalStateException("Shader compile failed: $log")
    }
    return shader
  }

  private fun buildTerrainBuffer(grid: Int): Pair<FloatBuffer, Int> {
    val size = 56f
    val half = size * 0.5f
    val step = size / grid
    val floats = FloatArray(grid * grid * 6 * 6)
    var idx = 0
    fun height(x: Float, z: Float): Float =
      sin(x * 0.14f) * cos(z * 0.14f) * 0.45f
    fun push(x: Float, z: Float) {
      floats[idx++] = x
      floats[idx++] = height(x, z)
      floats[idx++] = z
      floats[idx++] = -cos(x * 0.14f) * 0.08f
      floats[idx++] = 0.99f
      floats[idx++] = sin(z * 0.14f) * 0.08f
    }
    for (r in 0 until grid) {
      for (c in 0 until grid) {
        val x0 = -half + c * step
        val z0 = -half + r * step
        val x1 = x0 + step
        val z1 = z0 + step
        push(x0, z0); push(x0, z1); push(x1, z1)
        push(x0, z0); push(x1, z1); push(x1, z0)
      }
    }
    val buf = ByteBuffer.allocateDirect(floats.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()
    buf.put(floats).position(0)
    return buf to (grid * grid * 6)
  }

  private fun buildCubeBuffer(): FloatBuffer {
    val s = 0.5f
    val data = floatArrayOf(
      // Front
      -s, -s, s, 0f, 0f, 1f,  s, -s, s, 0f, 0f, 1f,  s, s, s, 0f, 0f, 1f,
      -s, -s, s, 0f, 0f, 1f,  s, s, s, 0f, 0f, 1f, -s, s, s, 0f, 0f, 1f,
      // Back
      s, -s, -s, 0f, 0f, -1f, -s, -s, -s, 0f, 0f, -1f, -s, s, -s, 0f, 0f, -1f,
      s, -s, -s, 0f, 0f, -1f, -s, s, -s, 0f, 0f, -1f,  s, s, -s, 0f, 0f, -1f,
      // Right
      s, -s, s, 1f, 0f, 0f,  s, -s, -s, 1f, 0f, 0f,  s, s, -s, 1f, 0f, 0f,
      s, -s, s, 1f, 0f, 0f,  s, s, -s, 1f, 0f, 0f,  s, s, s, 1f, 0f, 0f,
      // Left
      -s, -s, -s, -1f, 0f, 0f, -s, -s, s, -1f, 0f, 0f, -s, s, s, -1f, 0f, 0f,
      -s, -s, -s, -1f, 0f, 0f, -s, s, s, -1f, 0f, 0f, -s, s, -s, -1f, 0f, 0f,
      // Top
      -s, s, s, 0f, 1f, 0f,  s, s, s, 0f, 1f, 0f,  s, s, -s, 0f, 1f, 0f,
      -s, s, s, 0f, 1f, 0f,  s, s, -s, 0f, 1f, 0f, -s, s, -s, 0f, 1f, 0f,
      // Bottom
      -s, -s, -s, 0f, -1f, 0f,  s, -s, -s, 0f, -1f, 0f,  s, -s, s, 0f, -1f, 0f,
      -s, -s, -s, 0f, -1f, 0f,  s, -s, s, 0f, -1f, 0f, -s, -s, s, 0f, -1f, 0f,
    )
    return ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
      put(data).position(0)
    }
  }

  companion object {
    fun queryThermalStatus(context: Context): Int =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        runCatching {
          context.getSystemService(PowerManager::class.java)?.currentThermalStatus ?: -1
        }.getOrDefault(-1)
      } else {
        -1
      }

    fun queryIsLowRam(context: Context): Boolean =
      runCatching {
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice ?: false
      }.getOrDefault(false)

    fun queryTotalRamMb(context: Context): Int =
      runCatching {
        val info = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java)?.getMemoryInfo(info)
        (info.totalMem / (1024L * 1024L)).toInt()
      }.getOrDefault(0)

    fun queryUsedMemoryMb(): Float =
      runCatching {
        val rt = Runtime.getRuntime()
        ((rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0)).toFloat()
      }.getOrDefault(0f)

    fun queryPowerSaveMode(context: Context): Boolean =
      runCatching {
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode ?: false
      }.getOrDefault(false)

    fun queryRefreshRateHz(context: Context): Float =
      runCatching {
        val dm = context.getSystemService(android.hardware.display.DisplayManager::class.java)
        dm?.getDisplay(android.view.Display.DEFAULT_DISPLAY)?.refreshRate ?: 60f
      }.getOrDefault(0f)

    private const val VERTEX_SHADER = """
      uniform mat4 uMvp;
      uniform mat4 uModel;
      attribute vec3 aPos;
      attribute vec3 aNorm;
      varying vec3 vNorm;
      varying vec3 vPos;
      void main() {
        vec4 wp = uModel * vec4(aPos, 1.0);
        vPos = wp.xyz;
        vNorm = normalize(mat3(uModel) * aNorm);
        gl_Position = uMvp * vec4(aPos, 1.0);
      }
    """

    private const val FRAGMENT_SHADER = """
      precision mediump float;
      uniform vec4 uColor;
      uniform vec3 uSunDir;
      uniform float uTime;
      varying vec3 vNorm;
      varying vec3 vPos;
      void main() {
        vec3 n = normalize(vNorm);
        vec3 l = normalize(uSunDir);
        float ndl = max(dot(n, l), 0.0);
        vec3 v = normalize(vec3(0.0, 12.0, 24.0) - vPos);
        vec3 h = normalize(l + v);
        float spec = pow(max(dot(n, h), 0.0), 28.0) * 0.25;
        vec3 hemi = mix(vec3(0.28, 0.24, 0.20), vec3(0.55, 0.72, 0.92), n.y * 0.5 + 0.5);
        vec3 col = uColor.rgb * (hemi * 0.48 + vec3(1.0, 0.95, 0.86) * ndl * 0.82) + vec3(spec);
        float dist = length(vPos.xz);
        float fog = clamp((dist - 18.0) / 36.0, 0.0, 1.0);
        col = mix(col, vec3(0.76, 0.82, 0.88), fog * 0.65);
        col = col / (col + vec3(1.0));
        gl_FragColor = vec4(col, uColor.a);
      }
    """
  }
}
