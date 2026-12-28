package com.example.ui.walkthrough3d

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.opengl.GLES20
import android.opengl.GLUtils
import android.util.Base64
import androidx.compose.ui.graphics.Color
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Lightweight, zero-native-bloat glTF 2.0 binary (.glb) parser & OpenGL mesh uploader.
 *
 * Supported:
 * - Standard GLB container header (`magic = 0x46546C67`, `version = 2`)
 * - Chunk 0 (`JSON`) & Chunk 1 (`BIN\0`)
 * - Full `nodes` scene-graph hierarchy traversal (`matrix` and `translation`/`rotation`/`scale` TRS)
 * - `POSITION` (VEC3/FLOAT), `NORMAL` (VEC3/FLOAT), `TEXCOORD_0` (VEC2/FLOAT)
 * - Indexed (`UNSIGNED_BYTE`, `UNSIGNED_SHORT`, `UNSIGNED_INT`) & non-indexed triangle primitives
 * - PBR Metallic-Roughness factors (`baseColorFactor`, `metallicFactor`, `roughnessFactor`)
 * - Embedded PNG/JPEG `baseColorTexture` (via `bufferView` or `data:` URI)
 * - Explicit `warnings` list reporting skipped/unsupported features (`skins`, `animations`, `DRACO`, external URIs)
 *
 * Known limitation (explicitly reported, not hidden):
 * - GPU vertex skinning and glTF keyframe animation playback are NOT yet implemented.
 */
data class GlbMaterialPbr(
  val baseColor: Color = Color.White,
  val metallic: Float = 0.05f,
  val roughness: Float = 0.65f,
  val baseColorTextureBytes: ByteArray? = null,
)

data class ParsedGlbPrimitive(
  val vertices: FloatArray, // interleaved STRIDE_FLOATS (12 floats/vertex)
  val vertexCount: Int,
  val material: GlbMaterialPbr,
)

data class ParsedGlbModel(
  val name: String,
  val primitives: List<ParsedGlbPrimitive>,
  val totalVertices: Int,
  val approxBytes: Long,
  val warnings: List<String> = emptyList(),
  val hasEmbeddedTextures: Boolean = false,
)

internal data class GlbGpuAsset(
  val mesh: GpuMesh,
  val textureId: Int, // 0 if untextured (uses SOLID_WHITE / vertex color)
)

object GlbGltfLoader {
  const val GLB_MAGIC = 0x46546C67 // "glTF" little-endian
  const val GLB_VERSION = 2
  const val CHUNK_JSON = 0x4E4F534A // "JSON"
  const val CHUNK_BIN = 0x004E4942 // "BIN\0"

  private const val COMPONENT_UNSIGNED_BYTE = 5121
  private const val COMPONENT_UNSIGNED_SHORT = 5123
  const val COMPONENT_UNSIGNED_INT = 5125
  private const val COMPONENT_FLOAT = 5126

  private val jsonParser = Json { ignoreUnknownKeys = true }

  /**
   * Parses raw GLB bytes into CPU-side interleaved triangle arrays ready for GPU upload.
   * Safe for JVM unit tests (no Android/OpenGL calls).
   */
  fun parseGlbBytes(bytes: ByteArray, fallbackName: String = "model.glb"): Result<ParsedGlbModel> =
    runCatching {
      require(bytes.size >= 20) { "GLB file is too short (${bytes.size} bytes)." }
      val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
      val magic = buf.int
      val version = buf.int
      val declaredLength = buf.int
      require(magic == GLB_MAGIC) { "Invalid GLB magic header: 0x${magic.toString(16)}" }
      require(version == GLB_VERSION) { "Unsupported glTF version: $version (expected 2)" }
      require(declaredLength in 20..bytes.size) { "GLB length mismatch ($declaredLength vs ${bytes.size})." }

      var jsonString: String? = null
      var binChunkOffset = -1
      var binChunkLength = 0

      while (buf.position() + 8 <= declaredLength) {
        val chunkLen = buf.int
        val chunkType = buf.int
        require(chunkLen >= 0 && buf.position() + chunkLen <= bytes.size) { "Corrupted GLB chunk length." }
        val dataStart = buf.position()
        when (chunkType) {
          CHUNK_JSON -> jsonString = String(bytes, dataStart, chunkLen, Charsets.UTF_8).trimEnd('\u0000', ' ')
          CHUNK_BIN -> {
            binChunkOffset = dataStart
            binChunkLength = chunkLen
          }
        }
        buf.position(dataStart + chunkLen)
      }

      val root = jsonParser.parseToJsonElement(requireNotNull(jsonString) { "GLB missing JSON chunk." }).jsonObject
      val binData =
        if (binChunkOffset >= 0 && binChunkLength > 0) {
          ByteBuffer.wrap(bytes, binChunkOffset, binChunkLength).slice().order(ByteOrder.LITTLE_ENDIAN)
        } else {
          ByteBuffer.allocate(0).order(ByteOrder.LITTLE_ENDIAN)
        }

      val warnings = mutableListOf<String>()
      if (root["skins"]?.jsonArray?.isNotEmpty() == true) {
        warnings += "مدل شامل اسکلت (skins) است؛ در نسخه فعلی بدون Skinning رسم می‌شود."
      }
      if (root["animations"]?.jsonArray?.isNotEmpty() == true) {
        warnings += "انیمیشن‌های keyframe درون فایل GLB هنوز پشتیبانی نمی‌شوند."
      }
      val extUsed = root["extensionsUsed"]?.jsonArray?.mapNotNull { it.jsonPrimitive.content }.orEmpty()
      if (extUsed.any { it.contains("draco", ignoreCase = true) }) {
        warnings += "فشرده‌سازی Draco پشتیبانی نمی‌شود؛ مدل را بدون Draco خروجی بگیرید."
      }

      val bufferViews = root["bufferViews"]?.jsonArray ?: JsonArray(emptyList())
      val accessors = root["accessors"]?.jsonArray ?: JsonArray(emptyList())
      val materials = root["materials"]?.jsonArray ?: JsonArray(emptyList())
      val textures = root["textures"]?.jsonArray ?: JsonArray(emptyList())
      val images = root["images"]?.jsonArray ?: JsonArray(emptyList())
      val meshes = root["meshes"]?.jsonArray ?: JsonArray(emptyList())
      val nodes = root["nodes"]?.jsonArray ?: JsonArray(emptyList())
      val scenes = root["scenes"]?.jsonArray ?: JsonArray(emptyList())

      val parsedPrimitives = mutableListOf<ParsedGlbPrimitive>()
      var totalVerts = 0
      var embeddedTexCount = 0

      fun appendMeshWithMatrix(meshIdx: Int, worldMat: FloatArray) {
        val meshEl = meshes.getOrNull(meshIdx)?.jsonObject ?: return
        val prims = meshEl["primitives"]?.jsonArray ?: return
        for (primEl in prims) {
          val prim = primEl.jsonObject
          val mode = prim["mode"]?.jsonPrimitive?.intOrNull ?: 4
          if (mode != 4) {
            warnings += "یک primitive با mode=$mode نادیده گرفته شد (فقط TRIANGLES)."
            continue
          }
          val attrs = prim["attributes"]?.jsonObject ?: continue
          val posAccIdx = attrs["POSITION"]?.jsonPrimitive?.intOrNull ?: continue
          val normAccIdx = attrs["NORMAL"]?.jsonPrimitive?.intOrNull
          val uvAccIdx = attrs["TEXCOORD_0"]?.jsonPrimitive?.intOrNull
          val indicesAccIdx = prim["indices"]?.jsonPrimitive?.intOrNull
          val matIdx = prim["material"]?.jsonPrimitive?.intOrNull

          val pbrMat = parsePbrMaterial(matIdx?.let { materials.getOrNull(it)?.jsonObject }, textures, images, bufferViews, binData, warnings)
          if (pbrMat.baseColorTextureBytes != null) embeddedTexCount++

          val positions = readVecFloatArray(binData, bufferViews, accessors, posAccIdx, 3) ?: continue
          val normals = normAccIdx?.let { readVecFloatArray(binData, bufferViews, accessors, it, 3) }
          val uvs = uvAccIdx?.let { readVecFloatArray(binData, bufferViews, accessors, it, 2) }
          val vertexSrcCount = positions.size / 3
          if (vertexSrcCount < 3) continue

          val indexList =
            if (indicesAccIdx != null) {
              readIndices(binData, bufferViews, accessors, indicesAccIdx)
            } else {
              IntArray(vertexSrcCount) { it }
            }
          val triVertCount = (indexList.size / 3) * 3
          if (triVertCount < 3) continue

          val out = FloatArray(triVertCount * STRIDE_FLOATS)
          var write = 0
          for (t in 0 until triVertCount step 3) {
            val i0 = indexList[t].coerceIn(0, vertexSrcCount - 1)
            val i1 = indexList[t + 1].coerceIn(0, vertexSrcCount - 1)
            val i2 = indexList[t + 2].coerceIn(0, vertexSrcCount - 1)

            val p0 = transformPoint(worldMat, positions[i0 * 3], positions[i0 * 3 + 1], positions[i0 * 3 + 2])
            val p1 = transformPoint(worldMat, positions[i1 * 3], positions[i1 * 3 + 1], positions[i1 * 3 + 2])
            val p2 = transformPoint(worldMat, positions[i2 * 3], positions[i2 * 3 + 1], positions[i2 * 3 + 2])

            val ax = p1[0] - p0[0]; val ay = p1[1] - p0[1]; val az = p1[2] - p0[2]
            val bx = p2[0] - p0[0]; val by = p2[1] - p0[1]; val bz = p2[2] - p0[2]
            var fnx = ay * bz - az * by
            var fny = az * bx - ax * bz
            var fnz = ax * by - ay * bx
            val flen = sqrt(fnx * fnx + fny * fny + fnz * fnz).coerceAtLeast(0.0001f)
            fnx /= flen; fny /= flen; fnz /= flen

            val pts = arrayOf(p0, p1, p2)
            val idxs = intArrayOf(i0, i1, i2)
            for (k in 0..2) {
              val idx = idxs[k]
              val p = pts[k]
              out[write++] = p[0]
              out[write++] = p[1]
              out[write++] = p[2]
              if (normals != null && idx * 3 + 2 < normals.size) {
                val n = transformNormal(worldMat, normals[idx * 3], normals[idx * 3 + 1], normals[idx * 3 + 2])
                out[write++] = n[0]
                out[write++] = n[1]
                out[write++] = n[2]
              } else {
                out[write++] = fnx
                out[write++] = fny
                out[write++] = fnz
              }
              if (uvs != null && idx * 2 + 1 < uvs.size) {
                out[write++] = uvs[idx * 2]
                out[write++] = uvs[idx * 2 + 1]
              } else {
                out[write++] = 0f
                out[write++] = 0f
              }
              out[write++] = pbrMat.baseColor.red
              out[write++] = pbrMat.baseColor.green
              out[write++] = pbrMat.baseColor.blue
              out[write++] = pbrMat.baseColor.alpha
            }
          }
          parsedPrimitives += ParsedGlbPrimitive(out, triVertCount, pbrMat)
          totalVerts += triVertCount
        }
      }

      val visitedNodes = mutableSetOf<Int>()
      fun traverseNode(nodeIdx: Int, parentMat: FloatArray) {
        if (!visitedNodes.add(nodeIdx)) return
        val node = nodes.getOrNull(nodeIdx)?.jsonObject ?: return
        val localMat = computeNodeLocalMatrix(node)
        val worldMat = multiplyMat4(parentMat, localMat)
        node["mesh"]?.jsonPrimitive?.intOrNull?.let { appendMeshWithMatrix(it, worldMat) }
        node["children"]?.jsonArray?.forEach { childEl ->
          childEl.jsonPrimitive.intOrNull?.let { traverseNode(it, worldMat) }
        }
      }

      val identity = identityMat4()
      if (nodes.isNotEmpty()) {
        val defaultSceneIdx = root["scene"]?.jsonPrimitive?.intOrNull ?: 0
        val sceneRoots = scenes.getOrNull(defaultSceneIdx)?.jsonObject?.get("nodes")?.jsonArray
        if (sceneRoots != null && sceneRoots.isNotEmpty()) {
          sceneRoots.forEach { el -> el.jsonPrimitive.intOrNull?.let { traverseNode(it, identity) } }
        } else {
          val referencedChildren = mutableSetOf<Int>()
          nodes.forEach { n -> n.jsonObject["children"]?.jsonArray?.mapNotNull { it.jsonPrimitive.intOrNull }?.let(referencedChildren::addAll) }
          for (i in 0 until nodes.size) {
            if (i !in referencedChildren) traverseNode(i, identity)
          }
        }
      } else {
        for (i in 0 until meshes.size) appendMeshWithMatrix(i, identity)
      }

      require(parsedPrimitives.isNotEmpty()) { "GLB contains no valid triangle primitives." }
      val firstName = meshes.firstOrNull()?.jsonObject?.get("name")?.jsonPrimitive?.content ?: fallbackName
      ParsedGlbModel(
        name = firstName,
        primitives = parsedPrimitives,
        totalVertices = totalVerts,
        approxBytes = totalVerts.toLong() * STRIDE_BYTES,
        warnings = warnings.distinct(),
        hasEmbeddedTextures = embeddedTexCount > 0,
      )
    }

  fun tryLoadBundledAsset(context: Context, assetRelativePath: String): Result<ParsedGlbModel> =
    runCatching {
      context.assets.open(assetRelativePath).use { stream ->
        parseStream(stream, assetRelativePath.substringAfterLast('/'))
      }
    }

  fun loadFromDocumentUri(context: Context, uri: Uri): Result<ParsedGlbModel> =
    runCatching {
      val stream = context.contentResolver.openInputStream(uri) ?: error("Unable to open selected GLB file.")
      stream.use { parseStream(it, uri.lastPathSegment ?: "imported.glb") }
    }

  fun listBundledModels(context: Context): List<String> =
    runCatching {
      context.assets.list("models3d")?.filter { it.endsWith(".glb", ignoreCase = true) }?.sorted().orEmpty()
    }.getOrDefault(emptyList())

  /**
   * Uploads parsed GLB primitives and embedded baseColor textures to OpenGL (MUST run on GL thread).
   */
  internal fun uploadToGpuAssets(model: ParsedGlbModel): List<GlbGpuAsset> {
    return model.primitives.mapNotNull { prim ->
      if (prim.vertexCount <= 0) return@mapNotNull null
      val fb =
        ByteBuffer.allocateDirect(prim.vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
          put(prim.vertices)
          position(0)
        }
      val ids = IntArray(1)
      GLES20.glGenBuffers(1, ids, 0)
      GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, ids[0])
      GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, prim.vertices.size * 4, fb, GLES20.GL_STATIC_DRAW)
      GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

      val texId = prim.material.baseColorTextureBytes?.let { decodeAndUploadTexture(it) } ?: 0
      val roughness = prim.material.roughness.coerceIn(0.14f, 1f)
      val metallic = prim.material.metallic.coerceIn(0f, 1f)
      GlbGpuAsset(
        mesh =
          GpuMesh(
            vboId = ids[0],
            vertexCount = prim.vertexCount,
            texture = GlMatTex.SOLID_WHITE,
            shininess = (128f * (1f - roughness * 0.85f)).coerceIn(4f, 128f),
            specStrength = (0.18f + metallic * 0.72f + (1f - roughness) * 0.25f).coerceIn(0.08f, 1f),
            emissive = 0f,
            metallic = metallic,
            roughness = roughness,
          ),
        textureId = texId,
      )
    }
  }

  private fun decodeAndUploadTexture(bytes: ByteArray): Int {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    var sample = 1
    while (opts.outWidth / sample > 512 || opts.outHeight / sample > 512) {
      sample *= 2
    }
    val bmp =
      BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
        ?: return 0
    val ids = IntArray(1)
    GLES20.glGenTextures(1, ids, 0)
    val id = ids[0]
    GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
    GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
    GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
    GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
    bmp.recycle()
    return id
  }

  private fun parseStream(stream: InputStream, name: String): ParsedGlbModel {
    val maxBytes = 24 * 1024 * 1024
    val bytes = stream.readBytes()
    require(bytes.size <= maxBytes) { "GLB exceeds 24 MB mobile memory budget." }
    return parseGlbBytes(bytes, name).getOrThrow()
  }

  private fun parsePbrMaterial(
    matObj: JsonObject?,
    textures: JsonArray,
    images: JsonArray,
    bufferViews: JsonArray,
    bin: ByteBuffer,
    warnings: MutableList<String>,
  ): GlbMaterialPbr {
    if (matObj == null) return GlbMaterialPbr()
    val pbr = matObj["pbrMetallicRoughness"]?.jsonObject ?: return GlbMaterialPbr()
    val factorArr = pbr["baseColorFactor"]?.jsonArray
    val color =
      if (factorArr != null && factorArr.size >= 4) {
        Color(
          red = (factorArr[0].jsonPrimitive.floatOrNull ?: 1f).coerceIn(0f, 1f),
          green = (factorArr[1].jsonPrimitive.floatOrNull ?: 1f).coerceIn(0f, 1f),
          blue = (factorArr[2].jsonPrimitive.floatOrNull ?: 1f).coerceIn(0f, 1f),
          alpha = (factorArr[3].jsonPrimitive.floatOrNull ?: 1f).coerceIn(0f, 1f),
        )
      } else {
        Color.White
      }
    val metallic = (pbr["metallicFactor"]?.jsonPrimitive?.floatOrNull ?: 0.05f).coerceIn(0f, 1f)
    val roughness = (pbr["roughnessFactor"]?.jsonPrimitive?.floatOrNull ?: 0.65f).coerceIn(0.14f, 1f)

    // Optional embedded baseColorTexture extraction (bufferView or data: URI)
    val texIdx = pbr["baseColorTexture"]?.jsonObject?.get("index")?.jsonPrimitive?.intOrNull
    val texBytes =
      if (texIdx != null) {
        val imgIdx = textures.getOrNull(texIdx)?.jsonObject?.get("source")?.jsonPrimitive?.intOrNull
        val imgObj = imgIdx?.let { images.getOrNull(it)?.jsonObject }
        when {
          imgObj?.get("bufferView") != null -> {
            val bvIdx = imgObj["bufferView"]!!.jsonPrimitive.intOrNull
            val bv = bvIdx?.let { bufferViews.getOrNull(it)?.jsonObject }
            val off = bv?.get("byteOffset")?.jsonPrimitive?.intOrNull ?: 0
            val len = bv?.get("byteLength")?.jsonPrimitive?.intOrNull ?: 0
            if (off >= 0 && len > 0 && off + len <= bin.capacity()) {
              ByteArray(len).also { out ->
                val dup = bin.duplicate()
                dup.position(off)
                dup.get(out, 0, len)
              }
            } else null
          }
          imgObj?.get("uri") != null -> {
            val uri = imgObj["uri"]!!.jsonPrimitive.content
            if (uri.startsWith("data:image/") && uri.contains(",")) {
              runCatching { Base64.decode(uri.substringAfter(','), Base64.DEFAULT) }.getOrNull()
            } else {
              warnings += "بافت خارجی ($uri) بدون فایل همراه بارگذاری نشد."
              null
            }
          }
          else -> null
        }
      } else {
        null
      }

    return GlbMaterialPbr(color, metallic, roughness, texBytes)
  }

  // Column-major 4x4 matrix math (JVM unit-test safe without android.opengl.Matrix dependency!)
  internal fun identityMat4(): FloatArray =
    floatArrayOf(
      1f, 0f, 0f, 0f,
      0f, 1f, 0f, 0f,
      0f, 0f, 1f, 0f,
      0f, 0f, 0f, 1f,
    )

  internal fun multiplyMat4(a: FloatArray, b: FloatArray): FloatArray {
    val out = FloatArray(16)
    for (col in 0..3) {
      for (row in 0..3) {
        out[col * 4 + row] =
          a[0 * 4 + row] * b[col * 4 + 0] +
            a[1 * 4 + row] * b[col * 4 + 1] +
            a[2 * 4 + row] * b[col * 4 + 2] +
            a[3 * 4 + row] * b[col * 4 + 3]
      }
    }
    return out
  }

  internal fun computeNodeLocalMatrix(node: JsonObject): FloatArray {
    val mArr = node["matrix"]?.jsonArray
    if (mArr != null && mArr.size == 16) {
      return FloatArray(16) { i -> mArr[i].jsonPrimitive.floatOrNull ?: if (i % 5 == 0) 1f else 0f }
    }
    val tArr = node["translation"]?.jsonArray
    val tx = tArr?.getOrNull(0)?.jsonPrimitive?.floatOrNull ?: 0f
    val ty = tArr?.getOrNull(1)?.jsonPrimitive?.floatOrNull ?: 0f
    val tz = tArr?.getOrNull(2)?.jsonPrimitive?.floatOrNull ?: 0f

    val rArr = node["rotation"]?.jsonArray
    val qx = rArr?.getOrNull(0)?.jsonPrimitive?.floatOrNull ?: 0f
    val qy = rArr?.getOrNull(1)?.jsonPrimitive?.floatOrNull ?: 0f
    val qz = rArr?.getOrNull(2)?.jsonPrimitive?.floatOrNull ?: 0f
    val qw = rArr?.getOrNull(3)?.jsonPrimitive?.floatOrNull ?: 1f

    val sArr = node["scale"]?.jsonArray
    val sx = sArr?.getOrNull(0)?.jsonPrimitive?.floatOrNull ?: 1f
    val sy = sArr?.getOrNull(1)?.jsonPrimitive?.floatOrNull ?: 1f
    val sz = sArr?.getOrNull(2)?.jsonPrimitive?.floatOrNull ?: 1f

    val xx = qx * qx; val yy = qy * qy; val zz = qz * qz
    val xy = qx * qy; val xz = qx * qz; val yz = qy * qz
    val wx = qw * qx; val wy = qw * qy; val wz = qw * qz

    return floatArrayOf(
      (1f - 2f * (yy + zz)) * sx, (2f * (xy + wz)) * sx, (2f * (xz - wy)) * sx, 0f,
      (2f * (xy - wz)) * sy, (1f - 2f * (xx + zz)) * sy, (2f * (yz + wx)) * sy, 0f,
      (2f * (xz + wy)) * sz, (2f * (yz - wx)) * sz, (1f - 2f * (xx + yy)) * sz, 0f,
      tx, ty, tz, 1f,
    )
  }

  private fun transformPoint(m: FloatArray, x: Float, y: Float, z: Float): FloatArray =
    floatArrayOf(
      m[0] * x + m[4] * y + m[8] * z + m[12],
      m[1] * x + m[5] * y + m[9] * z + m[13],
      m[2] * x + m[6] * y + m[10] * z + m[14],
    )

  private fun transformNormal(m: FloatArray, x: Float, y: Float, z: Float): FloatArray {
    val nx = m[0] * x + m[4] * y + m[8] * z
    val ny = m[1] * x + m[5] * y + m[9] * z
    val nz = m[2] * x + m[6] * y + m[10] * z
    val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
    return floatArrayOf(nx / len, ny / len, nz / len)
  }

  private fun readVecFloatArray(
    bin: ByteBuffer,
    bufferViews: JsonArray,
    accessors: JsonArray,
    accIdx: Int,
    components: Int,
  ): FloatArray? {
    val acc = accessors.getOrNull(accIdx)?.jsonObject ?: return null
    val componentType = acc["componentType"]?.jsonPrimitive?.intOrNull ?: return null
    if (componentType != COMPONENT_FLOAT) return null
    val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return null
    val viewIdx = acc["bufferView"]?.jsonPrimitive?.intOrNull ?: return null
    val view = bufferViews.getOrNull(viewIdx)?.jsonObject ?: return null
    val viewOffset = view["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
    val accOffset = acc["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0
    val stride = view["byteStride"]?.jsonPrimitive?.intOrNull ?: (components * 4)
    val base = viewOffset + accOffset
    if (base < 0 || base + (count - 1) * stride + components * 4 > bin.capacity()) return null

    val out = FloatArray(count * components)
    for (i in 0 until count) {
      val off = base + i * stride
      for (c in 0 until components) {
        out[i * components + c] = bin.getFloat(off + c * 4)
      }
    }
    return out
  }

  private fun readIndices(
    bin: ByteBuffer,
    bufferViews: JsonArray,
    accessors: JsonArray,
    accIdx: Int,
  ): IntArray {
    val acc = accessors.getOrNull(accIdx)?.jsonObject ?: return IntArray(0)
    val componentType = acc["componentType"]?.jsonPrimitive?.intOrNull ?: return IntArray(0)
    val count = acc["count"]?.jsonPrimitive?.intOrNull ?: return IntArray(0)
    val viewIdx = acc["bufferView"]?.jsonPrimitive?.intOrNull ?: return IntArray(0)
    val view = bufferViews.getOrNull(viewIdx)?.jsonObject ?: return IntArray(0)
    val base = (view["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0) + (acc["byteOffset"]?.jsonPrimitive?.intOrNull ?: 0)
    val out = IntArray(count)
    for (i in 0 until count) {
      out[i] =
        when (componentType) {
          COMPONENT_UNSIGNED_BYTE -> {
            if (base + i >= bin.capacity()) return IntArray(0)
            bin.get(base + i).toInt() and 0xFF
          }
          COMPONENT_UNSIGNED_SHORT -> {
            if (base + i * 2 + 2 > bin.capacity()) return IntArray(0)
            bin.getShort(base + i * 2).toInt() and 0xFFFF
          }
          COMPONENT_UNSIGNED_INT -> {
            if (base + i * 4 + 4 > bin.capacity()) return IntArray(0)
            bin.getInt(base + i * 4)
          }
          else -> return IntArray(0)
        }
    }
    return out
  }
}
