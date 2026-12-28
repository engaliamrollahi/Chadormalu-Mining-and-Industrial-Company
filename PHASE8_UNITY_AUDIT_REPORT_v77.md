# Phase 8 — Critical Unity Integration Audit Report (v77.0)

**Repository:** `https://github.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company`  
**Previous Reviewed Version:** v76.0 (user-cited commit `2e0ce88fbcba315d413f322149eda16bedc9b187`)  
**Current Version:** `versionCode = 77`, `versionName = "77.0"` (`applicationId = "com.aistudio.chadormalu.kmpqxz"`, unchanged)  
**Audit Date:** 2026-12-28  
**Final Release Verdict:** **`NOT PRODUCTION-READY`**

*(Android host compiles cleanly, passes 47/47 JVM/Robolectric tests, and produces a verified v77.0 debug APK; however, Unity Editor `6000.0.45f1`, Android NDK, CMake, `:unityLibrary` export, release signing keystore, and physical Android devices are unavailable in this container. No Unity imports, `.meta` GUIDs, exports, screenshots, FPS metrics, or Git commits were fabricated.)*

---

## Deliverable 1 — Actual Defects Fixed (with File Paths & Explanations)

1. **Missing glTFast importer (`unity_project/Packages/manifest.json`)**
   - **Defect:** `com.unity.cloud.gltfast` was completely absent, preventing Unity from importing the 10 `.glb` solar-plant models.
   - **Fix:** Added `"com.unity.cloud.gltfast": "6.14.1"` (verified via official Unity documentation to support Unity `2021.3.46f1+`, including Unity `6000.0.45f1`, with fixes for NUnit build leakage and obsolete URP compatibility mode).
2. **Silent fallback to primitive placeholder geometry (`SolarPlantAssembler.cs`, `SolarPlantEnvironmentBuilder.cs`)**
   - **Defect:** `EnsurePrefab(...)` silently returned `null` when `.glb` models were not imported, and `SolarPlantAssembler.Assemble(...)` silently replaced 9 of 10 missing assets with primitive cubes without even recording diagnostics.
   - **Fix:** Added `allowFallbackGeometry` (default `false`) and `GetMissingRequiredPrefabs()`. Strict mode (`Chadormalu → 1. Assemble Production Solar Plant Scene (Strict)`) throws `InvalidOperationException` listing every missing `.glb` or PBR texture map. Explicit dev-only fallback remains available under a separate menu item (`Chadormalu → 2. Assemble Dev Fallback Scene (Allow Primitives)`).
3. **Unsaved in-memory `TerrainData` asset (`SolarPlantAssembler.cs`, `SolarPlantEnvironmentBuilder.cs`)**
   - **Defect:** `new TerrainData()` was never persisted to disk, causing terrain heightmaps to vanish when reloading a saved Unity scene.
   - **Fix:** Added `terrainDataAsset` and `GeneratedTerrainData` on `SolarPlantAssembler`; `SolarPlantEnvironmentBuilder` creates/reuses and marks dirty `Assets/_Chadormalu/Art/Generated/DesertGravelTerrain.asset`.
4. **Fragile `GameObject.Find` & stale prefab caching (`SolarPlantAssembler.cs`, `SolarPlantEnvironmentBuilder.cs`)**
   - **Defect:** Builder looked up `"ServiceVehicle_STATIC_PROXY"` / `"HseEngineer_STATIC_PROXY"` by global name and skipped regenerating prefabs when source `.glb` files were newer.
   - **Fix:** Exposed direct `ServiceVehicleGo` and `HseEngineerGo` properties on `SolarPlantAssembler`, added PBR verification for all 18 texture files (`_albedo`, `_normal`, `_mr`), and added timestamp/force-rebuild prefab refresh logic plus post-save missing-script checks.
5. **Production bridge commands completely unwired in solar plant scene (`SolarPlantGameplayBootstrap.cs`)**
   - **Defect:** `SolarPlantGameplayBootstrap` only listened to `OnCameraSensitivityChanged`. `OPEN_SESSION`, `SET_QUALITY_LEVEL`, `SET_DAY_PHASE`, `START_UNITY_BENCHMARK`, `CANCEL_UNITY_BENCHMARK`, `SET_ADAPTIVE_QUALITY`, `REQUEST_EXIT`, `SendReady`, and periodic `ON_PERF_METRICS` were never wired in `ChadormaluSolarPlant.unity`.
   - **Fix:** Wired all `AndroidBridgeReceiver` commands, day/sunset/night lighting & fog transitions, `SunLight` / `QualityTierApplier` / `SolarPlantVisualQualityController` / `AdaptiveQualityGovernor` / `UnitySceneBenchmarkRunner` references, benchmark-aware back-button priority (`cancel benchmark → close panel → exit vehicle → return to host`), and periodic telemetry.
6. **Legacy `PocBootstrap` auto-injection collision (`PocBootstrap.cs`)**
   - **Defect:** `[RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]` spawned `PocSceneBuilder` (minimal primitive cubes + duplicate quality/benchmark components) whenever `PocBootstrap` was absent—meaning it would inject directly on top of `ChadormaluSolarPlant.unity`!
   - **Fix:** Guarded `EnsureBootstrapExists()` to return immediately when `SolarPlantGameplayBootstrap` exists or the active scene name contains `"SolarPlant"`.
7. **Exporting wrong legacy scene & missing pre-flight validation (`BuildAndroidExport.cs`, `EditorBuildSettings.asset`, `ChadormaluPoc.unity`)**
   - **Defect:** `BuildAndroidExport.ExportUnityLibrary()` exported `ChadormaluPoc.unity` (legacy skeleton with zeroed `0000...` script GUIDs and missing `m_GameObject` on component `&1003`). `EditorBuildSettings.asset` also pointed to `ChadormaluPoc.unity` with a fabricated GUID (`8f1d4e72a9b34c018d2e5f6a7b8c9d01`).
   - **Fix:** Switched `BuildAndroidExport.cs` and `EditorBuildSettings.asset` (with empty `guid:` so Unity Editor generates the real GUID—never fabricated) to `Assets/_Chadormalu/Scenes/ChadormaluSolarPlant.unity`. Added strict pre-flight checks for `glTFast` in `manifest.json`, zero missing scripts, required components, persisted `TerrainData`, zero `"Fallback"` GameObjects, and assigned bootstrap references. Repaired the missing `m_GameObject: {fileID: 1000}` YAML line on `&1003` in `ChadormaluPoc.unity` without fabricating script GUIDs.
8. **Unity 6 `UnityPlayer` API incompatibility (`UnityRuntimeBridge.kt`, `WalkthroughBridgeContractTest.kt`, `UnityWalkthroughActivity.kt`)**
   - **Defect:** Unity 6 (`6000.0`) split `com.unity3d.player.UnityPlayer` into `com.unity3d.player.UnityPlayerForActivityOrService`, which no longer extends `FrameLayout` directly. `UnityRuntimeBridge` previously checked only `UnityPlayer` and cast directly with `as? View`.
   - **Fix:** Updated `UnityRuntimeBridge.kt` to prefer `UnityPlayerForActivityOrService` with legacy `UnityPlayer` fallback and extract the Android `View` via `is View` or reflection (`getFrameLayout()` / `getView()`). Updated `UnityWalkthroughActivity.kt` instructions to reference `glTFast 6.14.1` and strict `ChadormaluSolarPlant.unity` assembly. Added `unity6PlayerResolution_prefersUnity6ClassAndFallsBackToLegacy` unit test.
9. **Version bump & documentation sync (v77.0)**
   - Updated `app/build.gradle.kts` (`versionCode = 77`, `versionName = "77.0"`), `Gl3dTerrainGeoProvider.kt`, `ChangelogData.kt`, `AboutHeroAndFeaturesSection.kt`, `SettingsAiStudioSection.kt`, `GuideScreen.kt`, `ASSETS_INVENTORY.md`, `Readme.MD`, and `ExampleUnitTest.kt`.

---

## Deliverable 2 — Remaining Blockers & Severity

| Severity | Blocker | Impact |
| :---: | :--- | :--- |
| **CRITICAL** | **Unity Editor (`6000.0.45f1`) not installed** | Cannot resolve `com.unity.cloud.gltfast: 6.14.1`, cannot import 10 GLBs / 18 PBR PNGs, cannot generate legitimate `.meta` files/GUIDs, cannot compile C# with Unity/URP, cannot save/validate `ChadormaluSolarPlant.unity`, cannot export `:unityLibrary`. |
| **CRITICAL** | **Android NDK & CMake absent** (`/opt/android/sdk/ndk` missing) | Cannot compile Unity IL2CPP native libraries (`libunity.so`, `libil2cpp.so`). |
| **CRITICAL** | **`:unityLibrary` module absent** (`settings.gradle.kts` includes only `:app`) | App APK contains no Unity runtime or native libraries (`libunity.so`/`libil2cpp.so`); launching 3D Unity mode displays the honest diagnostic screen. |
| **HIGH** | **Zero `.meta` files in `unity_project/`** (`META_FILES_COUNT=0`) | Unity Editor must open the project to generate legitimate script/asset GUIDs and regenerate `ChadormaluSolarPlant.unity` + `EditorBuildSettings.asset`. |
| **HIGH** | **No physical Android device or emulator connected** (`adb devices` empty) | Cannot test app startup, touch controls, camera collision, animations, vehicle physics, bridge delivery, lifecycle pause/resume, back navigation, thermal throttling, or real benchmark metrics. |
| **HIGH** | **No release signing keystore** (`NO_RELEASE_KEYSTORE`) | Cannot sign a fresh v77.0 `app-release.aab`; existing `app-release.aab` (`09:58:18 UTC`) is **STALE** and must not be shipped. |
| **MEDIUM** | **Static unrigged proxies** (`hse_engineer_proxy_lod0.glb`, `service_vehicle_proxy_lod0.glb`) | Engineer and pickup vehicle have no skeletal rig, animations, or rotating wheels yet (`HasRiggedWheels = false`). |
| **MEDIUM** | **Representative layout & starter textures** (`REPRESENTATIVE_LAYOUT_NOT_SURVEYED`, `CC0-1.0` procedural) | Equipment telemetry is `DEMO DATA` and terrain/layout are representative starter parameters, not surveyed GIS/CAD drawings. |
| **LOW** | **Git repository metadata absent** (`NO_GIT`) | `.git` is not present inside this cloud container, so separate commits per logical fix could not be created here. |

---

## Deliverable 3 — Exact Build & Test Commands Executed (Real Outputs)

### 1. Toolchain & Environment Probe
```bash
which unity unity-editor Unity blender cmake ninja git adb
ls -la /opt/android/sdk/ndk
git status
adb devices
```
- **Result:** `git=/usr/bin/git`, `adb=/opt/android/sdk/platform-tools/adb` (`List of devices attached` — empty). `unity`, `blender`, `cmake`, `ninja` absent. `NO_NDK`. `fatal: not a git repository (or any of the parent directories): .git`.

### 2. Static Manifest & C# Audit
- **Result:** `GLTFAST_PIN=6.14.1`, `URP_PIN=17.0.3`, `CHECKED_CS_FILES=34`, `CS_ISSUES=[]`, `META_FILES_COUNT=0`.

### 3. Android Compilation (`compile_applet`)
- **Result:** `Build succeeded - the applet is compiled`

### 4. Unit & Robolectric Tests
```bash
timeout 120 ./gradlew :app:testDebugUnitTest && head -n 2 app/build/test-results/testDebugUnitTest/TEST-*.xml
```
- **Result:** `BUILD SUCCESSFUL in 29s` (`33 actionable tasks: 8 executed, 25 up-to-date`)
  - `ExampleRobolectricTest`: `tests="4" skipped="0" failures="0" errors="0"` (`13.317s`)
  - `ExampleUnitTest`: `tests="27" skipped="0" failures="0" errors="0"` (`0.855s`)
  - `SolarPlantAssetsValidationTest`: `tests="2" skipped="0" failures="0" errors="0"` (`0.037s`)
  - `UnityGraphicsPresetsAndBenchmarkTest`: `tests="5" skipped="0" failures="0" errors="0"` (`0.045s`)
  - `WalkthroughBridgeContractTest`: `tests="9" skipped="0" failures="0" errors="0"` (`0.128s`)
  - **Total:** **47 / 47 passed** (`0` failures, `0` errors, `0` skipped)

### 5. Debug APK Build & Artifact Inspection
```bash
timeout 120 ./gradlew :app:assembleDebug
stat -c "%n %s bytes %y" app/build/outputs/apk/debug/app-debug.apk
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep -E "assets/|\.glb$|libunity|libil2cpp"
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep "lib/" | awk '{print $4}' | cut -d/ -f2 | sort -u
/opt/android/sdk/build-tools/36.0.0/apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk
```
- **Result:** `BUILD SUCCESSFUL in 5s` (`39 actionable tasks: 39 up-to-date`)
- **Debug APK:** `app/build/outputs/apk/debug/app-debug.apk` — `79,033,783` bytes, timestamp `2026-12-28 10:12:19.429329829 +0000`
- **Signing:** `CN=Android Debug, O=Android, C=US` (`SHA-256: 2195949a88a9baa2ea1edd63739232c22e7795ae6872c3327761d1204571807f`)
- **ABIs present:** `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` (AndroidX/ML Kit/DataStore `.so` only; **NO `libunity.so`, NO `libil2cpp.so`**)
- **Assets present:** `assets/mlkit_barcode_models/` (3 `.tflite`), `assets/pdf_library/` (20 `.json`), **0 `.glb` files**
- **Release AAB:** `app/build/outputs/bundle/release/app-release.aab` (`44M`, `2026-12-28 09:58:18.850075095 +0000`) — **STALE / NOT REBUILT** (`NO_RELEASE_KEYSTORE`)

---

## Deliverable 4 — Unity Editor & Physical Device Test Results

| Test Category | Status | Measured Output |
| :--- | :---: | :--- |
| Unity 6 Package Manager restore (`com.unity.cloud.gltfast: 6.14.1`) | **NOT RUN** | Unity Editor unavailable |
| Unity GLB / PBR import & `.meta` generation | **NOT RUN** | Unity Editor unavailable |
| Unity C# compilation (`mcs`/Roslyn/IL2CPP) | **NOT RUN** | Unity Editor unavailable |
| Unity EditMode tests (`GameplayLogicTests.cs`, `UnityBenchmarkLogicTests.cs`) | **NOT RUN** | Unity Editor unavailable |
| Unity PlayMode tests (controls, collision, camera, vehicle, interactions) | **NOT RUN** | Unity Editor unavailable |
| Unity `:unityLibrary` export (`BuildAndroidExport.ExportUnityLibrary`) | **NOT RUN** | Unity Editor + NDK + CMake unavailable |
| Actual Unity-rendered screenshots (tiers 1, 5, 7, 10) | **NOT RUN** | Unity Editor unavailable |
| Physical Android device startup, lifecycle, back navigation & bridge round-trip | **NOT RUN** | `adb devices` empty |
| Physical-device benchmark (FPS, p50/p95/p99, RAM, thermal, GPU timer) | **NOT RUN** | No device connected |
| 16KB ELF alignment check on `libunity.so` / `libil2cpp.so` | **NOT RUN** | `:unityLibrary` not exported |

### Exact Reproducible Commands (Run on a Workstation with Unity 6 LTS `6000.0.45f1` + Android Build Support + NDK + CMake)
```bash
# 1. Resolve packages (glTFast 6.14.1), import GLBs/PNGs, generate legitimate .meta files,
#    assemble & validate ChadormaluSolarPlant.unity (strict mode), and export ../unity_export
unity -batchmode -quit -projectPath unity_project -buildTarget Android \
  -executeMethod Chadormalu.Editor.BuildAndroidExport.ExportUnityLibrary \
  -logFile unity_export.log

# 2. Run Unity EditMode tests
unity -batchmode -projectPath unity_project -runTests -testPlatform EditMode \
  -testResults unity_editmode_results.xml -logFile unity_editmode.log

# 3. After linking :unityLibrary in settings.gradle.kts & app/build.gradle.kts:
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease
```

---

## Deliverable 5 — Final Release Verdict

**`NOT PRODUCTION-READY`**

Android host compilation, v1 bridge serialization/Unity 6 class-resolution unit tests (47/47), and debug APK packaging succeed, and all Phase 8 code-level blockers inside the repository have been repaired. Production or device-testing readiness for the **integrated Unity app** requires completing steps 1–3 above on a workstation with Unity `6000.0.45f1`, Android NDK/CMake, a release upload keystore, and physical Android test devices.

---

## Deliverable 6 — Git Commit Status

Git write access / `.git` history is **NOT AVAILABLE** in this container (`fatal: not a git repository (or any of the parent directories): .git`). No commits were fabricated. Recommended logical commits when committing externally:
1. `chore(unity): pin glTFast 6.14.1 and enforce strict GLB/texture import`
2. `fix(unity): persist TerrainData, wire solar plant bridge, and block PocBootstrap auto-inject`
3. `fix(unity): export validated ChadormaluSolarPlant scene and fix ChadormaluPoc YAML`
4. `fix(android): support Unity 6 UnityPlayerForActivityOrService in UnityRuntimeBridge`
5. `chore(release): bump v77.0, update docs/UI, and add Phase 8 audit report`
