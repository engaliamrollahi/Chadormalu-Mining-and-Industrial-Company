package com.example.ui.walkthrough3d

import android.content.Context
import android.net.Uri
import android.opengl.GLES20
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
 * Supports:
 * - Standard GLB container header (`magic = 0x46546C67`, `version = 2`)
 * - Chunk 0 (`JSON`) & Chunk 1 (`BIN\0`)
 * - `POSITION` (VEC3/FLOAT), `NORMAL` (VEC3/FLOAT), `TEXCOORD_0` (VEC2/FLOAT)
 * - Indexed (`UNSIGNED_BYTE`, `UNSIGNED_SHORT`, `UNSIGNED_INT`) & non-indexed triangle primitives
 * - PBR Metallic-Roughness material factors (`baseColorFactor`, `metallicFactor`, `roughnessFactor`)
 *
 * Also supports automatic fallback to procedural meshes when bundled .glb files in assets/models3d/ are absent,
 * keeping APK size small while making GLB/Filament asset drop-in immediately functional.
 */
data class GlbMaterialPbr(
  val baseColor: Color = Color.White,
  val metallic: Float = 0.05f,
  val roughness: Float = 0.65f,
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
   * Parses raw GLB bytes into CPU-side interleaved triangle arrays ready for GPU VBO upload.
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

      val bufferViews = root["bufferViews"]?.jsonArray ?: JsonArray(emptyList())
      val accessors = root["accessors"]?.jsonArray ?: JsonArray(emptyList())
      val materials = root["materials"]?.jsonArray ?: JsonArray(emptyList())
      val meshes = root["meshes"]?.jsonArray ?: JsonArray(emptyList())

      val parsedPrimitives = mutableListOf<ParsedGlbPrimitive>()
      var totalVerts = 0

      for (meshEl in meshes) {
        val prims = meshEl.jsonObject["primitives"]?.jsonArray ?: continue
        for (primEl in prims) {
          val prim = primEl.jsonObject
          val mode = prim["mode"]?.jsonPrimitive?.intOrNull ?: 4 // TRIANGLES default
          if (mode != 4) continue
          val attrs = prim["attributes"]?.jsonObject ?: continue
          val posAccIdx = attrs["POSITION"]?.jsonPrimitive?.intOrNull ?: continue
          val normAccIdx = attrs["NORMAL"]?.jsonPrimitive?.intOrNull
          val uvAccIdx = attrs["TEXCOORD_0"]?.jsonPrimitive?.intOrNull
          val indicesAccIdx = prim["indices"]?.jsonPrimitive?.intOrNull
          val matIdx = prim["material"]?.jsonPrimitive?.intOrNull

          val pbrMat = parsePbrMaterial(matIdx?.let { materials.getOrNull(it)?.jsonObject })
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

            // Fallback flat normal when NORMAL accessor is omitted
            val ax = positions[i1 * 3] - positions[i0 * 3]
            val ay = positions[i1 * 3 + 1] - positions[i0 * 3 + 1]
            val az = positions[i1 * 3 + 2] - positions[i0 * 3 + 2]
            val bx = positions[i2 * 3] - positions[i0 * 3]
            val by = positions[i2 * 3 + 1] - positions[i0 * 3 + 1]
            val bz = positions[i2 * 3 + 2] - positions[i0 * 3 + 2]
            var fnx = ay * bz - az * by
            var fny = az * bx - ax * bz
            var fnz = ax * by - ay * bx
            val flen = sqrt(fnx * fnx + fny * fny + fnz * fnz).coerceAtLeast(0.0001f)
            fnx /= flen; fny /= flen; fnz /= flen

            for (idx in intArrayOf(i0, i1, i2)) {
              out[write++] = positions[idx * 3]
              out[write++] = positions[idx * 3 + 1]
              out[write++] = positions[idx * 3 + 2]
              if (normals != null && idx * 3 + 2 < normals.size) {
                out[write++] = normals[idx * 3]
                out[write++] = normals[idx * 3 + 1]
                out[write++] = normals[idx * 3 + 2]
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

      require(parsedPrimitives.isNotEmpty()) { "GLB contains no valid triangle primitives." }
      val firstName = meshes.firstOrNull()?.jsonObject?.get("name")?.jsonPrimitive?.content ?: fallbackName
      ParsedGlbModel(
        name = firstName,
        primitives = parsedPrimitives,
        totalVertices = totalVerts,
        approxBytes = totalVerts.toLong() * STRIDE_BYTES,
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

  /**
   * Lists bundled .glb files under `assets/models3d/` (zero APK bloat if directory is empty).
   */
  fun listBundledModels(context: Context): List<String> =
    runCatching {
      context.assets.list("models3d")?.filter { it.endsWith(".glb", ignoreCase = true) }?.sorted().orEmpty()
    }.getOrDefault(emptyList())

  /**
   * Uploads parsed GLB primitives directly into OpenGL VBOs (MUST be called on GL thread).
   */
  internal fun uploadToGpuMeshes(model: ParsedGlbModel): List<GpuMesh> {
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
      val roughness = prim.material.roughness.coerceIn(0.08f, 1f)
      val metallic = prim.material.metallic.coerceIn(0f, 1f)
      GpuMesh(
        vboId = ids[0],
        vertexCount = prim.vertexCount,
        texture = GlMatTex.SOLID_WHITE,
        shininess = (128f * (1f - roughness * 0.85f)).coerceIn(4f, 128f),
        specStrength = (0.18f + metallic * 0.72f + (1f - roughness) * 0.25f).coerceIn(0.08f, 1f),
        emissive = 0f,
        metallic = metallic,
        roughness = roughness,
      )
    }
  }

  private fun parseStream(stream: InputStream, name: String): ParsedGlbModel {
    val maxBytes = 24 * 1024 * 1024 // 24 MB safety guard for low-RAM phones
    val bytes = stream.readBytes()
    require(bytes.size <= maxBytes) { "GLB exceeds 24 MB mobile memory budget." }
    return parseGlbBytes(bytes, name).getOrThrow()
  }

  private fun parsePbrMaterial(matObj: JsonObject?): GlbMaterialPbr {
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
    val roughness = (pbr["roughnessFactor"]?.jsonPrimitive?.floatOrNull ?: 0.65f).coerceIn(0.06f, 1f)
    return GlbMaterialPbr(color, metallic, roughness)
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
