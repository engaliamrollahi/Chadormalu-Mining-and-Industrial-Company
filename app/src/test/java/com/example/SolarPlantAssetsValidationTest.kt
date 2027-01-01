package com.example

import com.example.ui.walkthrough3d.GlbGltfLoader
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Validates the generated glTF 2.0 binary (.glb) solar-plant assets directly through
 * the app's existing CPU-safe [GlbGltfLoader.parseGlbBytes] parser.
 */
class SolarPlantAssetsValidationTest {

  private fun resolveModelsDir(): File {
    val candidates =
      listOf(
        File("../dlc/graphic_engine/unity/2026/unity_project/Assets/_Chadormalu/Art/Models"),
        File("dlc/graphic_engine/unity/2026/unity_project/Assets/_Chadormalu/Art/Models"),
        File("../dlc/graphic_engine/unity/2022/unity_project/Assets/_Chadormalu/Art/Models"),
        File("dlc/graphic_engine/unity/2022/unity_project/Assets/_Chadormalu/Art/Models"),
      )
    return candidates.firstOrNull { it.isDirectory }
      ?: error("Could not locate dlc/graphic_engine/unity/2026/unity_project/Assets/_Chadormalu/Art/Models from ${File(".").absolutePath}")
  }

  @Test
  fun allGeneratedSolarPlantGlbAssets_parseCleanlyWithValidGeometryAndLodReduction() {
    val modelsDir = resolveModelsDir()
    val expectedFiles =
      listOf(
        "pv_tracker_table_lod0.glb",
        "pv_tracker_table_lod1.glb",
        "inverter_station_lod0.glb",
        "pad_transformer_lod0.glb",
        "electrical_cabinet_lod0.glb",
        "control_building_lod0.glb",
        "perimeter_fence_segment_lod0.glb",
        "service_road_cable_trench_lod0.glb",
        "service_vehicle_proxy_lod0.glb",
        "hse_engineer_proxy_lod0.glb",
      )

    val parsedByName = mutableMapOf<String, Int>()
    val texturedAssets =
      setOf(
        "pv_tracker_table_lod0.glb",
        "control_building_lod0.glb",
        "inverter_station_lod0.glb",
        "service_road_cable_trench_lod0.glb",
      )

    expectedFiles.forEach { fileName ->
      val file = File(modelsDir, fileName)
      assertTrue("Missing expected GLB asset: ${file.absolutePath}", file.isFile && file.length() > 0L)

      val parsed = GlbGltfLoader.parseGlbBytes(file.readBytes(), fallbackName = fileName).getOrThrow()
      assertTrue("$fileName must contain vertices", parsed.totalVertices > 0)
      assertTrue("$fileName must contain primitives", parsed.primitives.isNotEmpty())
      assertTrue(
        "$fileName reported unexpected unsupported features: ${parsed.warnings}",
        parsed.warnings.none { w ->
          w.contains("Draco", ignoreCase = true) || w.contains("skins", ignoreCase = true)
        },
      )
      if (fileName in texturedAssets) {
        assertTrue("$fileName must contain embedded baseColor texture bytes", parsed.hasEmbeddedTextures)
      }
      parsedByName[fileName] = parsed.totalVertices
    }

    assertEquals(10, parsedByName.size)
    val lod0Verts = parsedByName.getValue("pv_tracker_table_lod0.glb")
    val lod1Verts = parsedByName.getValue("pv_tracker_table_lod1.glb")
    assertTrue(
      "Expected PV LOD1 ($lod1Verts verts) < LOD0 ($lod0Verts verts)",
      lod1Verts < lod0Verts,
    )
  }

  @Test
  fun standalonePbrTextures_existForAllSixMaterialSets() {
    val modelsDir = resolveModelsDir()
    val texturesDir = File(modelsDir.parentFile, "Textures")
    assertTrue("Missing Textures directory: ${texturesDir.absolutePath}", texturesDir.isDirectory)

    val sets =
      listOf(
        "tex_solar_pv",
        "tex_desert_gravel",
        "tex_asphalt_road",
        "tex_concrete_pad",
        "tex_steel_cladding",
        "tex_galvanized_steel",
      )
    val suffixes = listOf("_albedo.png", "_normal.png", "_mr.png")

    sets.forEach { base ->
      suffixes.forEach { suffix ->
        val f = File(texturesDir, "$base$suffix")
        assertTrue("Missing PBR map: ${f.name}", f.isFile && f.length() > 100L)
      }
    }
  }
}
