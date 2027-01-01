# Chadormalu Unity 6 LTS — Graphics Benchmark & 10 Adaptive Quality Presets Report (v75.0)

**Status:** Code & logic unit-tested on JVM (Kotlin/Robolectric) with C# EditMode tests authored.  
**Hardware verification status:** **UNVERIFIED** — no Unity Editor, Android NDK/CMake, or physical `arm64-v8a` device is available in this cloud build container.

---

## 1. Evaluation of Existing Android OpenGL ES Benchmark

The existing Android benchmark (`GraphicsBenchmarkRunner.kt`) renders a standalone OpenGL ES 2.0/3.0 mini-scene (terrain mesh, rotating solar-panel stand-in, vehicle cube, engineer proxy, alpha dust quads).

**Decision: Retain as general baseline diagnostic, supplement with real Unity scene benchmark.**
- **Retained role:** Labeled explicitly as **`ANDROID_GLES_DIAGNOSTIC`** (`Android GPU Baseline Diagnostic`) — useful for app-wide UI/host OpenGL ES visual quality and as a baseline fallback while `:unityLibrary` is not bundled in the APK.
- **Supplemented by:** **`UnitySceneBenchmarkRunner.cs`**, tagged **`UNITY_SCENE`**, which runs inside the actual Unity 6 LTS URP solar-plant scene with real GLB models, PBR materials, directional shadows, post-processing, camera sweep across all 4 validation viewpoints, and dust particles.
- **No false equivalence:** Running the Android GLES diagnostic does **not** set `unityBenchmarkCompleted = true`, and the UI displays the exact source of the saved result.

---

## 2. Exactly 10 Monotonically Ordered Quality Presets

Defined once in `UnityGraphicsPresets.cs` and mirrored 1:1 in Android's `GraphicsPresetCatalog` (`GraphicsPresetSystem.kt`):

| Tier | Key | Name | Render Scale | Texture Mip / Max | Aniso | Shadows (Mode / Res / Dist / Cascades) | Anti-Aliasing | Optional SSAO* | Reflection Mode | LOD Bias / Draw Dist | Dust Cap | HDR / ACES | Target FPS | Min RAM |
|---:|---|---|---:|---|---:|---|---|---|---|---|---:|---|---:|---:|
| 1 | `VERY_LOW` | Very Low | 0.55x | mip 2 / 128px | 1x | Off / 0 / 0m / 1 | None | Off | Sky Ambient | 0.55 / 130m | 0 | Off | 30 | 1.0 GB |
| 2 | `LOW` | Low | 0.62x | mip 2 / 160px | 1x | Hard / 512 / 22m / 1 | None | Off | Sky Ambient | 0.68 / 155m | 0 | Off | 30 | 1.5 GB |
| 3 | `LOW_PLUS` | Low+ | 0.70x | mip 1 / 192px | 2x | Hard / 512 / 32m / 1 | FXAA | Off | Sky Ambient | 0.78 / 180m | 0 | Off | 45 | 2.0 GB |
| 4 | `MEDIUM_LOW` | Medium-Low | 0.78x | mip 1 / 256px | 2x | Hard / 1024 / 42m / 1 | FXAA | Off | Sky Ambient | 0.88 / 210m | 18 | Off | 45 | 2.5 GB |
| 5 | `MEDIUM` | Medium | 0.85x | mip 0 / 256px | 4x | Soft / 1024 / 54m / 2 | FXAA | Off | Probe 128 LDR | 1.00 / 245m | 24 | On | 60 | 3.0 GB |
| 6 | `MEDIUM_HIGH` | Medium-High | 0.90x | mip 0 / 320px | 4x | Soft / 1024 / 66m / 2 | FXAA | Off | Probe 128 HDR | 1.12 / 280m | 34 | On | 60 | 3.5 GB |
| 7 | `HIGH` | High | 0.95x | mip 0 / 384px | 8x | Soft / 2048 / 78m / 2 | SMAA Med | Requested* | Probe 128 HDR | 1.24 / 320m | 46 | On | 60 | 4.0 GB |
| 8 | `VERY_HIGH` | Very High | 1.00x | mip 0 / 512px | 8x | Soft / 2048 / 92m / 4 | SMAA Med | Requested* | Probe 256 HDR | 1.38 / 355m | 58 | On | 60 | 5.0 GB |
| 9 | `ULTRA` | Ultra | 1.00x | mip 0 / 512px | 16x | Soft / 2048 / 108m / 4 | SMAA High | Requested* | Probe 256 HDR | 1.54 / 390m | 72 | On | 90 | 6.0 GB |
| 10 | `MAXIMUM` | Maximum | 1.00x | mip 0 / 512px | 16x | Soft / 4096 / 125m / 4 | SMAA High | Requested* | Probe 256 HDR | 1.70 / 420m | 90 | On | 120 | 8.0 GB |

\* **SSAO Guard:** `AmbientOcclusionRequested` is `true` on tiers 7–10, but remains **disabled by default** until a compatible URP SSAO renderer feature is added and verified within mobile GPU budgets.

---

## 3. Metric Provenance & Limitations

Every metric carries an explicit source label (`DIRECTLY_MEASURED`, `ESTIMATED`, or `UNAVAILABLE`):

| Metric | Unity Scene (`UNITY_SCENE`) | Android GLES (`ANDROID_GLES_DIAGNOSTIC`) | Notes / Limitations |
|---|---|---|---|
| Average FPS | `DIRECTLY_MEASURED` | `DIRECTLY_MEASURED` | Derived from `1000 / mean(frameWallMs)` after warmup |
| Median (p50), p95, p99 frame time | `DIRECTLY_MEASURED` | `DIRECTLY_MEASURED` | Sorted valid frame deltas (`0.25..500 ms`) |
| Variance (SD) & Sustained Pacing (0–100) | `DIRECTLY_MEASURED` | `DIRECTLY_MEASURED` | Penalizes stddev and `p95/median` tail ratio |
| CPU frame time | `DIRECTLY_MEASURED` if `FrameTimingManager` reports > 0, else `UNAVAILABLE` | `DIRECTLY_MEASURED` (wall delta proxy) | Never conflated with GPU execution time |
| **GPU frame time** | `DIRECTLY_MEASURED` **only** if `FrameTimingManager.gpuFrameTime > 0`, else **`UNAVAILABLE`** | **`UNAVAILABLE`** | Never fabricated from CPU frame delta |
| Memory usage (`used` / `reserved` / `systemRam`) | `DIRECTLY_MEASURED` (`Profiler`, `SystemInfo`) | `DIRECTLY_MEASURED` (`Runtime`, `MemoryInfo`) | Exact GPU VRAM is not exposed reliably on unified mobile SoCs |
| Device model, OS, GPU renderer, API, resolution, Hz | `DIRECTLY_MEASURED` | `DIRECTLY_MEASURED` | Collected from `SystemInfo`/`Screen` or Android `Build`/`DisplayManager` |
| Thermal status & power-save mode | Passed from Android host (`PowerManager`) | `DIRECTLY_MEASURED` (API 29+ thermal) | `-1` (`UNAVAILABLE`) on Android API < 29 |

---

## 4. Recommendation Logic & Hardware Safeguards

1. **Warm-up before sampling:** Unity runs 24 warm-up frames (up to 1.2s) sweeping camera viewpoints to compile shaders and stream textures before collecting up to 120 sample frames (max 6.0s).
2. **Sustained tier thresholds:** Derived from BOTH average FPS and tail percentiles (`p95` and `p99`, plus directly measured GPU time × 1.08 if available). Brief peak FPS spikes cannot inflate the score.
3. **Jitter penalty:** `sustainedPacingScore < 55` or `stdDev > 12ms` → `-2 tiers`; `pacing < 72` or `stdDev > 6.5ms` → `-1 tier`.
4. **Hardware capability & thermal caps:**
   - Low-RAM device → max Tier 4
   - System RAM `< 2.2 GB` → max 3; `< 3.2 GB` → max 5; `< 4.2 GB` → max 7; `< 5.5 GB` → max 8
   - No HDR / ES2-only → max Tier 6
   - Android `isPowerSaveMode` → max Tier 4
   - Thermal `MODERATE (2)` → max 7; `SEVERE (3)` → max 5; `CRITICAL+ (4+)` → max 3
5. **Failure / cancel / pause / low-memory fallback:** Restores camera, un-suspends governor, emits `cancelled=true` or `failed=true`, and selects conservative safe tier (`LOW_PLUS` for low-RAM/critical thermal, `MEDIUM_LOW` for severe/power-save, `MEDIUM` otherwise).

---

## 5. Adaptive Runtime Quality (Hysteresis & Cooldowns)

Implemented identically in `AdaptiveQualityGovernor.cs` and `AdaptiveQualityPolicy.kt`:
- **Optional user toggle** (`adaptiveQualityEnabled` in DataStore — single source of truth).
- **Window size:** minimum 45 valid frames (~1.5s). **Single transient frame spikes cannot trigger downgrades.**
- **Downgrade rule:** 3 consecutive under-budget windows (`avg > 1.18× budget` OR `p95 > 1.45× budget`) AND **8.0s cooldown**.
- **Upgrade rule:** 6 consecutive comfortable windows (`avg < 0.78× budget` AND `p95 < 0.95× budget` AND `thermal <= 1` AND `!powerSave`) AND **15.0s cooldown**, never exceeding the user's selected/recommended ceiling.
- **Distinct persisted states:** `benchmarkRecommendedLevel`, `graphicsQualityLevel` (selected target), `runtimeActiveQualityLevel` (live adaptive tier), and `graphicsManualOverride`.

---

## 6. Unverified Items & Limitations

- No Unity Editor run, IL2CPP Android export, or physical device benchmark has been executed inside this container.
- Actual `FrameTimingManager.gpuFrameTime` availability varies by GPU driver, Android version, and Vulkan vs OpenGL ES 3.
- No claim of universal device compatibility is made; real device matrix testing (low/mid/high-end `arm64-v8a` phones) is required before locking production defaults.
