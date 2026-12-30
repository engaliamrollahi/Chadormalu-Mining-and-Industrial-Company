# Release Engineering & Independent QA Report — v76.0

**Application:** Chadormalu Mining and Industrial Company Super App (`com.aistudio.chadormalu.kmpqxz`)  
**Version Audited:** `versionCode = 76`, `versionName = "76.0"`  
**Repository:** `https://github.com/engaliamrollahi/Chadormalu-Mining-and-Industrial-Company`  
**Report Date:** 2026-12-28  
**Release Verdict:** **NOT PRODUCTION-READY** *(Android host compiles, passes 46/46 JVM/Robolectric tests, and produces a verified debug APK; Unity export, native NDK/CMake compilation, real Unity EditMode/PlayMode tests, and physical Android device QA are blocked/unverified in this container.)*

---

## 1. Executive Summary

This release-validation pass audited the integrated Android host application (Kotlin / Jetpack Compose) and the companion Unity 6 LTS URP module (`unity_project/`), fixed **5 reproducible defects** without adding major new features, bumped the version to **76.0**, verified the Android build and JVM/Robolectric test suite, and inspected the generated APK artifact directly.

No screenshots, FPS figures, GPU frame timings, thermal curves, release signatures, or hardware-compatibility claims have been fabricated. All results below separate **static / JVM / Robolectric container evidence** from **unverified Unity Editor and physical Android device work**.

---

## 2. Exact Toolchain & Environment Audit

| Component | Exact Observed Value | Status |
| :--- | :--- | :--- |
| **JDK** | OpenJDK Temurin `21.0.13.1` (`21.0.13.1+2-LTS`) | Verified |
| **Gradle Wrapper** | `gradle-9.3.1-bin.zip` (Gradle `9.3.1`, build `2026-01-29`, Groovy `4.0.29`, Ant `1.10.15`, Kotlin DSL `2.2.21`) | Verified |
| **Android Gradle Plugin (AGP)** | `9.1.1` (`gradle/libs.versions.toml`) | Verified |
| **Kotlin / KSP** | Kotlin `2.4.21` / KSP `2.3.14` | Verified |
| **Key Android Libraries** | Compose BOM `2024.09.00`, Robolectric `4.16.1`, Firebase BoM `35.1.0`, `kotlinx-serialization-json` `1.8.0` | Verified |
| **Android SDK Root** | `/opt/android/sdk` | Verified |
| **Installed SDK Platforms** | `android-36`, `android-36.1`, `android-37.0` | Verified |
| **Installed Build Tools** | `36.0.0`, `37.0.0` | Verified |
| **App SDK Targets** | `compileSdk = 36` (minorApiLevel `1`), `minSdk = 24`, `targetSdk = 36` | Verified |
| **Android NDK / CMake** | **Not installed** (`NO_NDK`, `NO_CMake`) | **Missing / Blocker** |
| **Unity Editor** | **Not installed** (`unity_project/ProjectSettings/ProjectVersion.txt` pins `6000.0.45f1 (unverified-pin)`) | **Missing / Blocker** |
| **Blender** | **Not installed** | **Missing** |
| **Unity Export (`:unityLibrary`)** | Directory absent (`NO_UNITY_LIBRARY_EXPORT`); `settings.gradle.kts` includes only `:app` | **Missing / Blocker** |
| **Unity URP Package** | `com.unity.render-pipelines.universal: 17.0.3` (`unity_project/Packages/manifest.json`) | Declared (unrestored) |
| **Unity glTF Importer** | `com.unity.cloud.gltfast` is **NOT** declared in `unity_project/Packages/manifest.json` | **Gap / Blocker** |
| **Physical Device / Emulator / ADB** | Not available in this build container | **Missing / Blocker** |
| **Git Metadata** | `.git` absent in container (`NO_GIT`) | Info |

---

## 3. Reproducible Defects Found & Fixed in v76.0

| ID | Severity | File(s) | Defect Found | Fix Applied |
| :--- | :---: | :--- | :--- | :--- |
| **QA-01** | **Critical** | `UnityWalkthroughActivity.kt`, `LiveWalkthroughScreen.kt`, `MainActivity.kt` | `UnityWalkthroughActivity` runs in isolated process `android:process=":unity"` and previously wrote benchmark & adaptive-tier results directly to Preferences DataStore, risking multi-process DataStore corruption/races. | Removed direct DataStore writes from `:unity`. Cached `lastBenchmarkEventJson` and `lastAdaptiveActiveTier` and returned them via `Intent` extras (`EXTRA_RESULT_BENCHMARK_EVENT_JSON`, `EXTRA_RESULT_RUNTIME_ACTIVE_TIER`). Wired `unityPocLauncher` (`ActivityResultContracts.StartActivityForResult`) in `LiveWalkthroughScreen.kt` to persist results strictly inside the main host process via `AppViewModel`. |
| **QA-02** | **Medium** | `WalkthroughBridgeModels.cs`, `WalkthroughBridgeModels.kt`, `UnitySceneBenchmarkRunner.cs` | `BridgeEventEnvelope` omitted `benchmarkDurationMs` and `benchmarkSampleFrames`, leaving persisted benchmark duration/sample counts as hardcoded zeros. | Added `benchmarkDurationMs: Long` and `benchmarkSampleFrames: Int` to both C# and Kotlin bridge models. Tracked `_sampleStartWallSec` in `UnitySceneBenchmarkRunner.cs` to emit actual duration and sampled frame counts. |
| **QA-03** | **Medium** | `SolarPlantEnvironmentBuilder.cs` | Editor scene builder did not attach or wire `QualityTierApplier`, `AdaptiveQualityGovernor`, and `UnitySceneBenchmarkRunner` into the built environment. | Attached and wired all three components in `SolarPlantEnvironmentBuilder.cs`. |
| **QA-04** | **Medium** | `UnityWalkthroughActivity.kt` | `onPause()` and `onStop()` could dispatch duplicate `"pause"` lifecycle invocations to `UnityPlayer`. | Added `isUnityPaused` guard reset in `onResume()` and checked in both `onPause()` and `onStop()`. |
| **QA-05** | **Low** | `AdaptiveQualityGovernor.cs`, `UnityGraphicsPresets.cs`, `UnitySceneBenchmarkRunner.cs` | Literal HTML-escaped `&amp;` entities existed in XML documentation comments across 3 C# files. | Unescaped `&amp;` back to `&`. Static check across all 34 `.cs` files now reports `ISSUES=[]`. |

### Additional Version & Documentation Updates (v76.0)
- `app/build.gradle.kts` — bumped `versionCode = 76`, `versionName = "76.0"` (`applicationId`, `namespace`, and `signingConfigs` untouched).
- `Gl3dTerrainGeoProvider.kt` — updated `User-Agent` to `ChadormaluSuperApp/76.0 (Android)`.
- `ChangelogData.kt` — added v76.0 release-audit entry.
- `AboutHeroAndFeaturesSection.kt` — updated item 16 to reflect v76.0 QA audit and unverified Unity/hardware status.
- `SettingsAiStudioSection.kt` — updated AI assistant system context string to v76.0.
- `GuideScreen.kt` — updated Profile / 3D Walkthrough guide step to v76.0.
- `Readme.MD` — updated version badge, intro summary, home caption, and changelog bullet while preserving screenshots and v69.0 10-tier table.
- `ExampleUnitTest.kt` — updated version assertion test (`changelogRepository_containsVersion76Through69`).

---

## 4. Build Validation & Artifact Inspection

### Commands Executed & Actual Outputs

1. **Compile Check (`compile_applet`)**
   - Result: `Build succeeded - the applet is compiled`
2. **Unit & Robolectric Tests (`timeout 120 ./gradlew :app:testDebugUnitTest`)**
   - Result: `BUILD SUCCESSFUL in 24s` (`33 actionable tasks: 8 executed, 25 up-to-date`)
3. **Debug APK Build (`timeout 120 ./gradlew :app:assembleDebug`)**
   - Result: `BUILD SUCCESSFUL in 4s` (`39 actionable tasks: 39 up-to-date`)
4. **C# Static Audit (`python3` scan of `unity_project/**/*.cs`)**
   - Result: `CHECKED_CS_FILES=34`, `ISSUES=[]` (zero HTML entity leaks, zero brace mismatches; **not** a substitute for `mcs`/`dotnet`/Unity compilation).

### Produced Artifacts & Staleness Check

| Artifact Path | Size | Timestamp (UTC) | Status |
| :--- | :---: | :---: | :--- |
| `app/build/outputs/apk/debug/app-debug.apk` | `79,033,783` bytes (`76M`) | `2026-12-28 09:45:54.219040404 +0000` | **Fresh v76.0 Debug APK** |
| `app/build/outputs/bundle/release/app-release.aab` | `44M` | `2026-12-28 07:57:30.061808155 +0000` | **STALE (NOT rebuilt for v76.0 — DO NOT SHIP)** |

### APK Asset & Native Library Inspection (`unzip -l app-debug.apk`)
- **Packaged assets (`assets/`):**
  - `assets/mlkit_barcode_models/` (3 `.tflite` models)
  - `assets/pdf_library/` (20 `.json` documents)
  - **`.glb` files inside APK:** `0` (verified no Unity 3D GLB/PBR texture leakage into the Android APK).
- **Packaged ABIs (`lib/`):** `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` containing only AndroidX / ML Kit / DataStore `.so` libraries (`libandroidx.graphics.path.so`, `libbarhopper_v3.so`, `libdatastore_shared_counter.so`, `libimage_processing_util_jni.so`, `libsurface_util_jni.so`). **No `libunity.so` or `libil2cpp.so` is present** because `:unityLibrary` has not been exported yet.

### Unity Asset Integrity Check (`unity_project/`)
- **`.glb` files:** `10` files, `2,153,988` bytes total (`0` zero-byte files; glTF 2.0 validation covered by `SolarPlantAssetsValidationTest`).
- **`.png` files:** `18` files, `754,876` bytes total (`0` zero-byte files).
- **Unity export freshness:** **FAIL / ABSENT** — `unityLibrary/` does not exist.

---

## 5. Tests Executed vs Unexecuted

### Executed in Container (JVM / Robolectric — SDK 36)

| Suite XML | Tests | Passed | Skipped | Failures | Errors | Time |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `TEST-com.example.ExampleRobolectricTest.xml` | 4 | 4 | 0 | 0 | 0 | `11.308s` |
| `TEST-com.example.ExampleUnitTest.xml` | 27 | 27 | 0 | 0 | 0 | `0.753s` |
| `TEST-com.example.SolarPlantAssetsValidationTest.xml` | 2 | 2 | 0 | 0 | 0 | `0.034s` |
| `TEST-com.example.UnityGraphicsPresetsAndBenchmarkTest.xml` | 5 | 5 | 0 | 0 | 0 | `0.004s` |
| `TEST-com.example.WalkthroughBridgeContractTest.xml` | 8 | 8 | 0 | 0 | 0 | `0.123s` |
| **Total** | **46** | **46** | **0** | **0** | **0** | **`12.222s`** |

### NOT Executed (Blocked by Missing Unity Editor / Device / Emulator)
- Unity EditMode C# tests: `GameplayLogicTests.cs`, `UnityBenchmarkLogicTests.cs` (**authored, uncompiled, unexecuted**).
- Unity PlayMode & shader compilation tests (**unexecuted**).
- Android instrumented / Espresso / UI Automator tests (**forbidden/unavailable without emulator**).
- Physical Android device QA across low-RAM, mid-range, and flagship SoCs (**unexecuted**).
- 16KB ELF page-size validation on compiled `libunity.so` / `libil2cpp.so` (**blocked until Unity export exists**).

---

## 6. Functional Validation Matrix

| Area | Verification Method | Status | Notes |
| :--- | :--- | :--- | :--- |
| App launch & Compose navigation | Robolectric smoke + static review | **Partial (JVM only)** | Cold start/frame drops on real hardware unverified. |
| Personnel login & guest gate | JVM unit tests (`ExampleUnitTest`) | **Verified (JVM)** | Full Credential Manager / Google Password Manager UX unverified on device. |
| Enter / exit Unity PoC Activity | Code review + bridge contract tests | **Partial (Static/JVM)** | Diagnostic fallback screen handles absent `:unityLibrary` honestly; real `UnityPlayer` launch/return unverified. |
| Android back navigation | Code review (`OnBackPressedCallback`) | **Verified (Static)** | 250ms graceful-exit timeout returns cleanly; hardware back gesture on Unity surface unverified. |
| Pause / resume / backgrounding | Code review (`isUnityPaused` guard) | **Verified (Static)** | Duplicate `pause` fixed in QA-04; OS process death & surface recreation unverified on device. |
| Touch input, camera, collision, animation | C# static check only | **Unverified (Needs Unity/Device)** | Requires Unity PlayMode + real touchscreen testing. |
| Equipment interaction & service vehicle | C# static check only | **Unverified (Needs Unity/Device)** | `hse_engineer_proxy_lod0.glb` and `service_vehicle_proxy_lod0.glb` are **unrigged static proxies**; telemetry is `DEMO DATA`. |
| 10 adaptive quality presets | JVM tests (`UnityGraphicsPresetsAndBenchmarkTest`) | **Verified (JVM)** | Android/Unity preset tables match; visual delta & shader cost unverified in URP runtime. |
| Benchmark, override & persistence | JVM tests + static wiring (`QA-01`, `QA-02`) | **Partial (JVM/Static)** | Multi-process DataStore race fixed; real `UnitySceneBenchmarkRunner` frame pacing and `FrameTimingManager` probe unverified. |
| Failure handling (missing Unity, low RAM, thermal) | Code review + JVM classifier tests | **Verified (JVM/Static)** | No fake Unity fallback rendered; `gpuTimingSource` reports `UNAVAILABLE` honestly when unsupported. |

---

## 7. Visual & Performance Review

- **Screenshots captured in v76.0:** **None.** Neither Unity desktop rendering nor an Android emulator/device is available in this container. Existing images in `docs/screenshots/` are historical documentation assets, not v76.0 Unity captures.
- **On-device FPS / frame-time / GPU time / memory / thermal measurements:** **None recorded.** Do not treat JVM test timing or OpenGL ES diagnostic code as real Unity scene performance data.
- **Static visual/asset checks passed:** All 10 GLBs (`2,153,988` bytes) and 18 PBR PNGs (`754,876` bytes) exist with non-zero size, pass `GlbGltfLoader` validation (`SolarPlantAssetsValidationTest`), and do not inflate `app-debug.apk`.
- **Known visual gaps:** `hse_engineer_proxy_lod0.glb` and `service_vehicle_proxy_lod0.glb` remain unrigged static placeholder proxies; solar-plant layout is representative (`REPRESENTATIVE_LAYOUT_NOT_SURVEYED`), not surveyed GIS/DEM terrain.

---

## 8. Blocking Issues & Release Gate Checklist

Before changing verdict from **NOT PRODUCTION-READY** to production candidate, complete all items below on a machine with **Unity 6 LTS (`6000.0.45f1`), Android Build Support, NDK, CMake, and physical Android test devices**:

1. [ ] Add and resolve `com.unity.cloud.gltfast` (or equivalent glTF importer) in `unity_project/Packages/manifest.json` and confirm clean Unity import of all 10 GLBs + 18 PBR PNGs.
2. [ ] Compile all 34 C# scripts inside Unity 6 LTS and run `GameplayLogicTests.cs` + `UnityBenchmarkLogicTests.cs` in EditMode.
3. [ ] Open and execute `SolarPlantEnvironmentBuilder` and capture 4-angle validation screenshots across quality tiers 1, 5, 7, and 10 via `VisualValidationCaptureTool`.
4. [ ] Export `:unityLibrary` via `BuildAndroidExport.ExportUnityLibrary`, include `:unityLibrary` in `settings.gradle.kts` / `app/build.gradle.kts`, and verify 16KB ELF alignment on `libunity.so` and `libil2cpp.so`.
5. [ ] Replace unrigged static proxies (`hse_engineer_proxy_lod0.glb`, `service_vehicle_proxy_lod0.glb`) with rigged/animated production assets if realism is required for release.
6. [ ] Execute real end-to-end Android device QA (launch, enter/exit `:unity`, background/resume, low-memory kill recovery, back press, real `UnitySceneBenchmarkRunner`, Intent-extra persistence into main-process DataStore, thermal throttling) on at least one low-RAM and one mid/high-tier device.
7. [ ] Build and sign a fresh **v76.0** release AAB (`app-release.aab`) — discard the stale `07:57:30 UTC` artifact.

---

## 9. Rollback Instructions

### Upstream Git Repository Rollback
Because `.git` is absent inside this build container, rollback on the upstream repository should be performed via standard Git operations:
1. Revert the v76.0 commit (or check out the pre-v76.0 release tag, e.g. `v75.0`):
   ```bash
   git revert <v76-commit-sha>
   # or deploy previous tagged build:
   git checkout <v75-tag>
   ```
2. **DataStore & Bridge Schema Compatibility:**
   - v76.0 does **not** remove or rename any existing Preferences DataStore keys, so rolling back the APK from v76.0 to v75.0 requires **no destructive migration**.
   - `WalkthroughBridgeProtocol.SCHEMA_VERSION` remains `1`. The two new fields (`benchmarkDurationMs`, `benchmarkSampleFrames`) are optional with default `0` and safely ignored by older consumers with `ignoreUnknownKeys = true`.
   - `applicationId` (`com.aistudio.chadormalu.kmpqxz`) and `namespace` (`com.example`) are unchanged. Note: `versionCode` decreased from `76` to `75` requires uninstalling v76.0 on test devices before sideloading v75.0; store rollbacks require bumping a hotfix `versionCode >= 77`.
