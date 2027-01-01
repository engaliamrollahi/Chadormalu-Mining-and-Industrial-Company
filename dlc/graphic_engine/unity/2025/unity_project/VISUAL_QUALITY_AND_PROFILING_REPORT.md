# Visual Quality, Rendering Features & Profiling Report (v74.0)

**Verification Status:** **UNVERIFIED on Unity / Android Hardware.** This cloud build container has **no Unity Editor, no Blender, no Android NDK/CMake, and no emulator/GPU**. No fake or unrelated images were substituted as Unity screenshots, and no GPU timings were fabricated.

## 1. Material Texture Improvement Actually Executed Here
- Upgraded `unity_project/Tools/generate_solar_plant_assets.py` and regenerated all 18 PBR PNG textures + 10 `.glb` models:
  - **`tex_desert_gravel_albedo.png` / `_normal.png` / `_mr.png`:** Replaced hard binary pebble thresholding (`> 0.78`) with smoothstep multi-octave pebbles, subtle wind ripples, mineral warmth variation, and matte dry-soil roughness (`0.87–0.97`). Visually inspected via image view.
  - **`tex_asphalt_road_albedo.png` / `_normal.png` / `_mr.png`:** Added soft desert-sand shoulder dusting blending road borders naturally into compacted desert soil. Visually inspected via image view.
  - Updated `service_road_cable_trench_lod0.glb` payload (`612,824` bytes; total across 10 GLBs: `2,153,988` bytes ≈ **2.05 MiB**, outside Android APK).

## 2. Calibrated URP PBR Material Response (`SolarPlantMaterialLibrary.cs`)
| Surface | Metallic | Smoothness | Normal Scale | Notes |
| --- | :---: | :---: | :---: | --- |
| Desert Gravel (`DesertGravel`) | `0.00` | `0.09` | `0.85` | Matte arid soil; 22×22 macro tiling |
| Compacted Soil (`CompactedSoil`) | `0.00` | `0.13` | `0.65` | Secondary 13×13 variation |
| Asphalt Road (`AsphaltRoad`) | `0.00` | `0.21` | `0.72` | Desert-dusted shoulders |
| Concrete Pad (`ConcretePad`) | `0.00` | `0.20` | `0.70` | Expansion joints, zero metallic |
| PV Glass & Cells (`SolarPvGlass`) | `0.22` | `0.79` | `0.62` | Anti-reflective coating (not chrome mirror) |
| Galvanized Steel (`GalvanizedSteel`) | `0.80` | `0.46` | `0.45` | Industrial mounting piers/rails |
| Painted Cladding (`PaintedMetalCladding`) | `0.18` | `0.42` | `0.55` | O&M building walls |
| Electrical Cabinets (`ElectricalCabinetPaint`) | `0.12` | `0.44` | `—` | Satin powder-coat |
| Safety Yellow (`SafetyYellowPaint`) | `0.06` | `0.48` | `—` | Hazard striping |
| Vehicle Fleet Paint (`VehicleFleetPaint`) | `0.14` | `0.68` | `—` | Clean satin white |
| Vulcanized Tire Rubber (`VulcanizedRubber`) | `0.00` | `0.17` | `—` | Dark matte rubber |
| High-Vis Vest Fabric (`HighVisFabric`) | `0.00` | `0.12` | `—` | Matte cloth |
| Safety Helmet (`SafetyHelmetPolymer`) | `0.02` | `0.58` | `—` | Molded polymer |
| Architectural Glazing (`ArchitecturalGlazing`) | `0.10` | `0.88` | `—` | Transparent **only** for glazing windows |

## 3. Selective URP 17.0.3 Rendering Feature Matrix (`SolarPlantVisualQualityController.cs`)
Expensive features are gated rather than enabled indiscriminately:

| Feature | Tier Gate | Expected Mobile Cost | Configuration |
| --- | :---: | :---: | --- |
| Directional Sunlight + Shadows | Always (`1–10`) | Medium | Arid sun `~5500K`, `shadowBias=0.04`, `shadowNormalBias=0.35`, Hard (`1–2`) / Soft (`3–10`), distance `28m..104m` |
| Trilight Sky/Ground IBL Ambient | Always (`1–10`) | Very Low | Sky blue / desert horizon / compacted ground bounce |
| Distance Fog | Always (`1–10`) | Very Low | Linear haze (`58–92m` start, `175–285m` end) |
| Local Box-Projected `ReflectionProbe` | Tier `≥ 5` | Low (baked) | `128px` (`5–7`), `256px` (`8–10`), HDR `≥ 6` |
| Camera Clip Planes & Depth Precision | Always (`1–10`) | Zero | `near=0.18m`, `far=420m` (ratio `2333:1` avoids Z-fighting) |
| HDR Rendering & ACES Tone Mapping | Tier `≥ 5` | Low–Medium | Prevents harsh white clipping on sunlit concrete/cladding |
| White Balance & Exposure/Color Grading | Tier `≥ 4` | Low | Post-exposure `+0.12 EV`, contrast `+6`, saturation `-4`, warm balance `+4` |
| Anti-Aliasing | `1–2`: Off • `3–6`: FXAA • `7–10`: SMAA | Low / Medium | Avoids heavy MSAA bandwidth hits on entry GPUs |
| Wind-Driven Desert Dust Particles | Tier `≥ 4` | Low (capped) | `maxParticles`: `22` (`4–5`), `42` (`6–7`), `68` (`8–10`) |
| SSAO (Ambient Occlusion) | **Off by default** | High | Flagged `IsSsaoRecommendedForTier(tier >= 7)` only; must be profiled on target GPU before enabling |

## 4. Repeatable Visual Validation Viewpoints (`VisualValidationCaptureTool.cs`)
Open `unity_project/` in **Unity 6 LTS (`6000.0.45f1`)**, install `com.unity.cloud.gltfast`, run **Chadormalu → Assemble Solar Plant Test Scene**, then run:
1. **Chadormalu → Visual Validation → 1. Capture Baseline Viewpoints**
2. **Chadormalu → Visual Validation → 2. Capture Upgraded Viewpoints**
3. **Chadormalu → Visual Validation → Run Scene Visual Hygiene Audit**

Viewpoints (identical coordinates/FOV for before/after PNGs saved under `unity_project/Docs/Screenshots/<tag>/`):
1. `01_ground_player_view` — `(29.8, 2.3, -5.2)` → `(14.0, 1.5, 4.0)`, FOV `54°`
2. `02_solar_row_close_inspection` — `(-2.0, 2.2, 16.5)` → `(-12.0, 1.6, 20.5)`, FOV `48°`
3. `03_industrial_equipment_inspection` — `(15.5, 2.8, -2.5)` → `(9.5, 1.4, 6.2)`, FOV `50°`
4. `04_elevated_farm_overview` — `(58.0, 34.0, 52.0)` → `(-4.0, 0.5, 0.0)`, FOV `52°`

## 5. Missing Assets & Unverified Checks
- **No actual Unity screenshots captured yet** (Unity Editor not installed in container).
- **No target-hardware GPU/FPS/memory profile recorded** (target budget to measure on a real mid-range `arm64-v8a` device: 30 FPS tier 1–2, 45–60 FPS tier 3–7, frame-time spike `< 22ms` at balanced tier 6).
- **Shadow acne/peter-panning, texture aliasing, Z-fighting, LOD pop, and lighting consistency** cannot be visually signed off until inspected in real captured PNGs.
- **Character & vehicle realism:** `hse_engineer_proxy_lod0.glb` and `service_vehicle_proxy_lod0.glb` remain unrigged static proxies pending production rigged models.
- **Ground macro variation:** Higher-resolution scanned desert gravel/terrain splat maps (1024–2048 px) are recommended to eliminate subtle far-distance tiling repetition.
