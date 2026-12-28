# Unity Integration Architecture & Repository Audit (v70.0)

**Project:** Chadormalu Mining and Industrial Company Super App (`com.aistudio.chadormalu.kmpqxz`, namespace `com.example`)  
**Status:** Architecture & Audit Phase — **No Unity engine, NDK, or C++/CMake code added in this release.** Existing Kotlin/Compose/OpenGL ES 2.0 walkthrough remains active and unmodified as the production baseline.

---

## 1. Environment & Toolchain Audit (Verified)

| Tool / Setting | Verified Value | Source |
| :--- | :--- | :--- |
| Host JDK | OpenJDK `21.0.13.1 LTS` (Temurin) | `java -version` |
| Gradle Wrapper | `9.3.1` (`gradle-9.3.1-bin.zip`) | `gradle/wrapper/gradle-wrapper.properties` |
| Android Gradle Plugin (AGP) | `9.1.1` | `gradle/libs.versions.toml` |
| Kotlin | `2.4.21` (Compose plugin, KSP `2.3.14`, Serialization `1.8.0`) | `gradle/libs.versions.toml` |
| Java Bytecode Target | `JavaVersion.VERSION_11` | `app/build.gradle.kts` |
| SDK Levels | `compileSdk = 36` (`minorApiLevel = 1`), `minSdk = 24`, `targetSdk = 36` | `app/build.gradle.kts` |
| ABI Filters | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` | `app/build.gradle.kts` |
| AAB Splits | `abi.enableSplit = true`, `density.enableSplit = true`, `language.enableSplit = false` | `app/build.gradle.kts` |
| Native Packaging | `jniLibs.useLegacyPackaging = false` | `app/build.gradle.kts` |
| Repository Policy | `RepositoriesMode.FAIL_ON_PROJECT_REPOS` | `settings.gradle.kts` |
| Release Shrinking | `isMinifyEnabled = true`, `isShrinkResources = true`, `isCrunchPngs = false` | `app/build.gradle.kts`, `app/proguard-rules.pro` |
| Android SDK Root | `/opt/android/sdk` (`build-tools`, `cmdline-tools`, `licenses`, `platforms`, `platform-tools`) | Shell inspection |

### Missing Tools in Build Container (Hard Blockers for Unity Build/Validation)
- **Unity Editor:** Not installed (`unity` / `unity-editor` absent).
- **Android NDK:** Not installed (`/opt/android/sdk/ndk` absent).
- **CMake / ninja / clang / gcc:** Not installed (`/opt/android/sdk/cmake` absent).
- **Emulator / ADB Device:** Unavailable in this build environment (no live device FPS or visual screenshots can be captured here).
- **Git Metadata:** Workspace is not a `.git` repository in this container.

---

## 2. Current-State Repository Findings

### 2.1 Existing 3D Walkthrough Engine (OpenGL ES 2.0)
- **Rendering Stack:** `app/src/main/java/com/example/ui/walkthrough3d/Gl3dWalkthroughRenderer.kt` + `Gl3dWalkthroughView.kt`. Uses `GLSurfaceView` with **EGL ES 2.0** (`setEGLContextClientVersion(2)`), Cook-Torrance inspired BRDF shader, hemisphere ambient + Fresnel sky reflection, fog, and ACES-like tone mapping. No shadow maps (only contact shadow quads), no IBL cubemaps, no deferred/HDR post-processing, no GPU instancing.
- **Procedural Geometry & Textures:**
  - `Gl3dMeshBuilder.kt` builds static VBOs with 12-float interleaved vertex layout (`x, y, z, nx, ny, nz, u, v, r, g, b, a`).
  - `Gl3dDynamicEntities.kt` builds primitive `unitBoxSolid`, `unitCylSolid`, `unitSphereSolid`, `shadowQuad`, `beaconDiamond`, and `skyDome`. The HSE engineer uses a **procedural forward-kinematic (FK) hierarchy** (`EngineerSkeletonRig`) of boxes/cylinders/spheres—not a skinned skeletal mesh.
  - `Gl3dTextureAtlas.kt` generates 15 procedural bitmaps on CPU (`128..512 px`) with optional `GL_EXT_texture_filter_anisotropic`.
- **LOD & Memory:** `Gl3dLodAndMemoryManager.kt` selects `HIGH`/`MEDIUM`/`LOW` tiers based on camera distance, `GraphicsPresetConfig.lodDistanceMultiplier`, and `ActivityManager.isLowRamDevice || memoryClass < 192`.
- **Controls, Camera & Physics:** `app/src/main/java/com/example/ui/screens/LiveWalkthroughScreen.kt` runs a Compose `withFrameNanos` loop (`dt` clamped to `0.05s`) with virtual joystick input, jump/gravity/landing squash, critically-damped spring follow camera, pinch zoom/pan yaw+pitch gestures, and 2D axis-separated wall-sliding collision (`LiveWalkthroughRepository.resolveCollisionWithSlide` in `app/src/main/java/com/example/model/LiveWalkthroughData.kt`) against cylindrical and rotated-OBB footprints. There is no 3D rigid-body physics engine.
- **Geospatial Terrain:** `Gl3dTerrainGeoProvider.kt` fetches/caches 3×3 Web Mercator z16 satellite tile mosaics (Esri primary, Google fallback) with exact UV sub-rect cropping. `sampleElevationMeters` is explicitly an **approximate regional baseline** (Yazd/Saghand/Ardakan plateau altitude + procedural mountain ring), **not** an authoritative fetched SRTM/ASTER DEM.
- **Bundled 3D Assets:** `app/src/main/assets/` currently contains **only** `pdf_library/`. There is **no `models3d/` folder** and zero bundled `.glb`/`.gltf` files.

### 2.2 `GlbGltfLoader.kt` Actual Capabilities vs. Gaps
Inspected: `app/src/main/java/com/example/ui/walkthrough3d/GlbGltfLoader.kt` (561 lines).
- **Supported:** GLB magic/version/chunk header, `JSON` + `BIN\0`, node hierarchy TRS/matrix traversal, `POSITION`/`NORMAL`/`TEXCOORD_0`, indexed (`UNSIGNED_BYTE`/`SHORT`/`INT`) & non-indexed `TRIANGLES`, `baseColorFactor`/`metallicFactor`/`roughnessFactor`, embedded PNG/JPEG `baseColorTexture` (downsampled to ≤512 px), 24 MB hard file limit, explicit `warnings` list.
- **Unsupported (Real Blockers for AAA Assets):**
  - No `skins` / bone weights / GPU vertex skinning.
  - No `animations` / keyframe sampling / morph targets.
  - No `KHR_draco_mesh_compression` or KTX2/BasisU texture compression.
  - No external URI texture/buffer loading.
  - No normal maps, metallic-roughness maps, emissive maps, or occlusion maps.
  - No `tangent` vectors or non-triangle primitive modes.

### 2.3 Graphics Presets & Benchmark System
- `app/src/main/java/com/example/graphics/GraphicsPresetSystem.kt`: Centralized 10-tier `GraphicsQualityLevel` (`VERY_LOW`..`MAXIMUM`) driving `GraphicsPresetConfig` (EGL scale `0.55..1.0`, shadow tier `0..3`, texture size `128..512`, anisotropy `1..16x`, terrain grid `20..64`, LOD multiplier `0.55..1.70`, view distance, fog, AO, reflections, post-process tier, target FPS, memory budget, weather particles). `BENCHMARK_SCHEMA_VERSION = 1`.
- `GraphicsBenchmarkRunner.kt` & `GraphicsBenchmarkOverlay.kt`: Runs an isolated `GLSurfaceView` mini-scene (12 warmup frames, up to 54 sample frames or 2.4s cap) using `System.nanoTime()`, reads `PowerManager.currentThermalStatus` (API 29+) and `ActivityManager.isLowRamDevice`, classifies safely via `GraphicsBenchmarkClassifier`, supports cancellation, and persists results in DataStore (`UserPreferencesRepository.kt`).

### 2.4 App Lifecycle, Navigation, Auth & Dependencies
- **Application:** `app/src/main/java/com/example/ChadormaluApp.kt` (implements Coil `ImageLoaderFactory` with 20% memory / 32 MB disk cache).
- **Single Activity:** `app/src/main/java/com/example/MainActivity.kt` hosts `NavHost` with `@Serializable` routes (`app/src/main/java/com/example/navigation/AppRoutes.kt`). `AppRoute.LiveWalkthrough` renders full-screen without the top bar.
- **Manifest:** `app/src/main/AndroidManifest.xml` declares only `INTERNET`, `ACCESS_NETWORK_STATE`, `VIBRATE`, `CAMERA` (Play Creator compliant; no broad storage permissions), `supportsRtl="true"`, `usesCleartextTraffic="true"`, and `FileProvider`.
- **Firebase & Auth:** `app/src/main/java/com/example/data/FirebaseSyncRepository.kt` uses Firebase BOM `35.1.0` (`firebase-auth`, `firebase-firestore`, `firebase-ai`, `firebase-appcheck-*`) with Jetpack `CredentialManager` (`GetGoogleIdOption` / `GetSignInWithGoogleOption`). No anonymous sign-in.
- **Persistence:** `UserPreferencesRepository.kt` uses Jetpack DataStore (`chadormalu_prefs`). No Room database is active (commented out in `app/build.gradle.kts`).
- **R8 Rules:** `app/proguard-rules.pro` currently covers `kotlinx.serialization`, navigation serializers, and Play Core only—no Unity JNI keep rules exist yet.

---

## 3. Architecture Options Comparison (A vs. B vs. C)

| Dimension | Option A: Unity as a Library (UaaL) in Dedicated Activity | Option B: Separate Unity App / Standalone Companion APK | Option C: Keep & Upgrade Existing OpenGL ES Renderer |
| :--- | :--- | :--- | :--- |
| **Build Compatibility (`AGP 9.1.1` / `Gradle 9.3.1` / `Kotlin 2.4.21`)** | **High risk / unverified.** Unity 6 LTS exports Gradle `8.x` / AGP `8.x` templates. `FAIL_ON_PROJECT_REPOS` forbids module-level `flatDir`. Requires isolating `:unityLibrary` and testing Gradle 9 / AGP 9 compatibility on an external machine. | **Low coupling.** Unity project builds with its own pinned Unity Gradle/AGP/NDK toolchain independently of the Kotlin app. | **Full compatibility.** Builds cleanly inside this container today. |
| **ABI Matrix (`x86`/`x86_64`)** | Global `abiFilters` in `:app` currently include `x86` & `x86_64`. Unity IL2CPP Android release builds typically support `arm64-v8a` (+ optional `armeabi-v7a`) only—must align ABIs or split flavors/delivery. | Clean separation; Unity APK targets `arm64-v8a` (+ optional `armeabi-v7a`). | Supports all 4 ABIs already configured. |
| **Android Lifecycle & Process Isolation** | `UnityPlayer` is effectively single-instance and sensitive to `onPause`/`onResume`/`onDestroy` + `Application` state. Running `UnityWalkthroughActivity` in a dedicated process (`android:process=":unity"`) isolates crashes/VRAM leaks from Compose/Firebase, at the cost of IPC and cold-start delay. | Full OS-level isolation; zero `UnityPlayer` lifecycle conflict with Compose. Poorer UX (requires switching apps/installing companion APK). | Native Compose/GL lifecycle already working; zero cross-engine overhead. |
| **APK/AAB Size & ~500 MB Asset Goal** | Base AAB grows by ~35–75 MB (IL2CPP + URP runtime per ABI) before assets. **Play Asset Delivery (PAD)** install-time/fast-follow/on-demand packs are required for large 3D scenes; direct APK packaging hurts Play Store conversion and fails Play limits (>200 MB base AAB). | Separate download avoids bloating the core enterprise app; still needs PAD/CDN for >200 MB assets. | Smallest install (~base Kotlin app + small procedural code); unsuitable for photorealistic 500 MB textured/rigged scenes without major engine rebuild. |
| **Memory & Firebase Interaction** | Running in `:unity` process prevents Unity GC/texture spikes from crashing Firebase/Compose; Firebase Auth/Firestore stay strictly in the main Kotlin process. Must guard `AppCheck` / `Application.onCreate` for secondary process execution. | Complete isolation; auth/state passing requires deep-link/App Links or re-authentication. | Shared heap with Compose/Coil, already stable and low-RAM guarded. |
| **Rendering / Physics Ceiling** | **Highest.** Full URP PBR, cascaded shadows, lightmaps, GPU skinning, Animator state machines, PhysX, LOD Groups, terrain, Addressables. | Same Unity rendering ceiling as Option A. | **Limited.** ES 2.0 lacks modern PBR/shadow/skinning/asset tooling; rebuilding all of those in raw Kotlin/GLES is high effort and lower ROI than Unity. |
| **Maintenance & Complexity** | Moderate-high (dual toolchain + versioned bridge contract + external CI). | Highest UX/distribution overhead (two Play Store listings or sideloading, two release pipelines). | Low toolchain overhead, high ongoing engine engineering cost. |

---

## 4. Recommendation & Validation Gate

**Recommended Long-Term Target:** **Option A — Unity as a Library (`:unityLibrary`) launched in an isolated `UnityWalkthroughActivity` (`android:process=":unity"`), with Option C retained behind a fallback interface until Unity builds are externally verified.**

**Why NOT Option B:** Splitting Chadormalu into two separate apps fragments Play Store distribution, complicates personnel auth/SSO, and hurts discovery inside the main Super App.  
**Why NOT stay permanently on Option C:** The user's stated target (photorealistic buildings, rigged character animation, realistic vehicles, lighting/shadows, physics, large textured asset packs) exceeds what a hand-rolled ES 2.0 procedural renderer without asset tooling can deliver cost-effectively.  
**Why NOT add C++/NDK now:** No measured bottleneck justifies native C++ code. Unity's C# + IL2CPP pipeline already compiles gameplay/rendering to native ARM64 without hand-maintained CMake/NDK code. Revisit native C++ only if profiling proves a specific hotspot (e.g., custom DEM decompression or streaming parser).

**Mandatory Validation Gate (Do Not Skip):**  
Do **not** merge `:unityLibrary` into the main Gradle build until a workstation/CI with **Unity 6 LTS + Android Build Support (NDK + CMake + OpenJDK)** successfully validates:
1. Exporting `:unityLibrary` compatible with `AGP 9.1.1` / `Gradle 9.3.1` (or an approved toolchain alignment).
2. `arm64-v8a` (+ optional `armeabi-v7a`) packaging and **16 KB page-size alignment** for API 36.
3. Cold launch, pause/resume, back navigation, and clean process teardown inside `UnityWalkthroughActivity`.
4. Release build with `isMinifyEnabled = true` + R8 keep rules.

---

## 5. Proposed Module Boundaries

```
ChadormaluSuperApp/
├── app/                          # Existing Kotlin/Compose/Firebase/Settings/DataStore app
│   └── walkthrough/
│       ├── WalkthroughLauncher.kt        # Interface selecting Unity vs. legacy ES2 fallback
│       ├── WalkthroughBridgeModels.kt    # @Serializable v1 IPC payload schemas
│       └── LegacyEs2WalkthroughAdapter.kt# Wraps existing LiveWalkthroughScreen
├── unity_project/                # Separate Unity 6 LTS project (NOT compiled by root Gradle until exported)
│   └── Assets/_Chadormalu/
│       ├── Art/                  # glTF/FBX models, textures, materials, LODGroups
│       ├── Scenes/               # Bootstrap, Benchmark, ChadormaluMaster, Sarv, SolarOmid, Substation, Mining
│       ├── Scripts/Bridge/       # AndroidBridgeReceiver.cs, AndroidBridgeSender.cs
│       ├── Scripts/Graphics/     # QualityTierApplier.cs (maps 1..10 -> URP Asset/RenderScale)
│       ├── Scripts/Gameplay/     # PlayerController, VehicleController, CameraRig
│       └── StreamingAssets/      # Small manifests only; large packs via Addressables / PAD
└── unityLibrary/                 # Generated by Unity "Export Project" (future phase, feature-flagged)
```

- **Main process (`com.aistudio.chadormalu.kmpqxz`):** Owns Compose UI, Navigation, Firebase Auth (`CredentialManager`), Firestore sync, Gemini AI (`Firebase.ai`), DataStore preferences, and the 10-tier `GraphicsQualityLevel` source of truth.
- **Walkthrough process (`:unity`, future phase):** Owns `UnityPlayer`, URP renderer, 3D assets, animation, physics, and Unity micro-benchmark. Never holds Firebase credentials or raw Firestore SDK access.
- **Feature Flag / Fallback:** Keep `unityWalkthroughEnabled: Boolean = false` (BuildConfig/remote toggle) until QA signs off on physical devices. If Unity fails to init or lacks supported ABI, automatically launch the existing `Gl3dWalkthroughViewport`.

---

## 6. Android-to-Unity Communication Contract (Versioned JSON v1)

All messages use a versioned envelope (`"schemaVersion": 1`) serialized via `kotlinx.serialization` (Android) and `JsonUtility` / `Newtonsoft.Json` (Unity). Transport: `Intent` extras + `UnityPlayer.UnitySendMessage("AndroidBridge", "ReceiveCommand", json)` (Android → Unity) and static Java bridge callback / `Binder` or `ActivityResult` (Unity → Android).

### Android → Unity Commands
- `INIT_SESSION`:
  ```json
  {
    "schemaVersion": 1,
    "type": "INIT_SESSION",
    "worldId": "walk_chadormalu_master",
    "qualityLevel": 7,
    "dayPhase": "DAY",
    "language": "fa",
    "isDarkTheme": true,
    "isLowRamDevice": false,
    "thermalStatus": 0,
    "mode": "WALKTHROUGH"
  }
  ```
  (`mode`: `"WALKTHROUGH"` or `"BENCHMARK"`)
- `SET_QUALITY_LEVEL`: `{ "schemaVersion": 1, "type": "SET_QUALITY_LEVEL", "qualityLevel": 5 }`
- `SET_DAY_PHASE`: `{ "schemaVersion": 1, "type": "SET_DAY_PHASE", "dayPhase": "SUNSET" }`
- `RUN_BENCHMARK`: `{ "schemaVersion": 1, "type": "RUN_BENCHMARK" }`
- `REQUEST_EXIT`: `{ "schemaVersion": 1, "type": "REQUEST_EXIT" }`

### Unity → Android Events
- `ON_READY`: `{ "schemaVersion": 1, "type": "ON_READY", "unityVersion": "6000.0.x", "gpu": "...", "graphicsApi": "Vulkan" }`
- `ON_BENCHMARK_COMPLETE`: `{ "schemaVersion": 1, "type": "ON_BENCHMARK_COMPLETE", "avgFps": 54.2, "p95FrameMs": 22.8, "stdDevMs": 3.1, "recommendedLevel": 7, "cancelled": false, "thermalStatus": 1 }`
- `ON_POI_SELECTED`: `{ "schemaVersion": 1, "type": "ON_POI_SELECTED", "poiId": "poi_sarv_ccpp" }`
- `ON_MEMORY_WARNING`: `{ "schemaVersion": 1, "type": "ON_MEMORY_WARNING", "usedMb": 640 }`
- `ON_ERROR`: `{ "schemaVersion": 1, "type": "ON_ERROR", "code": "ASSET_PACK_MISSING", "message": "..." }`
- `ON_REQUEST_EXIT`: `{ "schemaVersion": 1, "type": "ON_REQUEST_EXIT", "lastWorldId": "walk_ccpp_sarv" }`

---

## 7. Unity Version, Rendering Pipeline & Asset Strategy

- **Recommended Unity Version:** **Unity 6 LTS (`6000.0.x` LTS)** with **Android Build Support**, **OpenJDK**, **IL2CPP**, **Android SDK & NDK Tools**, and **Play Asset Delivery** package. Confirm the exact patch release supports Android API 36 and 16 KB ELF page alignment before starting Phase 1.
- **Rendering Pipeline:** **Universal Render Pipeline (URP)** in **Linear color space** with **SRP Batcher**, Mobile Forward+ / Forward renderer, **Vulkan primary + OpenGL ES 3.0 fallback**. Do **not** use HDRP on mobile Android.
- **Texture & Mesh Standards:**
  - Textures: **ASTC** (`4×4` hero, `6×6` standard, `8×8` background/terrain) with mipmaps.
  - Geometry: Standard PBR metallic-roughness workflows (`glTF 2.0` / `FBX`), mandatory `LOD0` / `LOD1` / `LOD2` (`LODGroup`), baked lightmaps for static industrial halls, instanced foliage/solar PV rows.
  - Folder convention: `Assets/_Chadormalu/Art/{Environment,Buildings,Vehicles,Characters,Props,Terrain}/{AssetName}/{Mesh,Materials,Textures,Prefabs}`.
  - Track source, author, and commercial/reuse license in `unity_project/ASSETS_MANIFEST.md` (zero unlicensed assets).
- **Large Asset Delivery (~500 MB target):** Use **Unity Addressables + Google Play Asset Delivery (PAD)**:
  - `install-time` pack: Core bootstrap, character, patrol SUV, shared industrial PBR library (~80–120 MB).
  - `fast-follow` or `on-demand` packs: Individual site scenes (Chadormalu Master, Sarv CCPP, Solar Omid, Substation, Mining) so initial Play Store download stays fast and respects AAB size limits.

---

## 8. Graphics Benchmark Strategy (Preserving the 10-Tier Contract)

- Retain `GraphicsQualityLevel` (`1..10`: `VERY_LOW`..`MAXIMUM`) and `GraphicsBenchmarkClassifier` safeguards (`isLowRamDevice`, thermal status, p95, SD, manual override flag) as the **single app-wide quality contract**.
- **Phase 1–2 (Legacy ES 2.0):** Keep `GraphicsBenchmarkRunner` and `BENCHMARK_SCHEMA_VERSION = 1` unchanged.
- **Phase 3 (Unity URP Micro-Scene):** Replace the benchmark scene with a lightweight Unity URP benchmark (solar array + turbine hall + rigged engineer + moving SUV + shadows + particles), send results via `ON_BENCHMARK_COMPLETE`, and bump `GraphicsPresetCatalog.BENCHMARK_SCHEMA_VERSION` from `1` to **`2`** so existing devices cleanly re-calibrate once without losing manual overrides.

---

## 9. Risks, Dependencies & Rollback Plan

| Risk | Severity | Mitigation |
| :--- | :--- | :--- |
| **AGP 9.1.1 / Gradle 9.3.1 vs. Unity exported Gradle 8.x** | High | Validate export in a separate branch first; patch `settings.gradle.kts` (`FAIL_ON_PROJECT_REPOS`) with local Maven repo or keep Unity as prebuilt AARs if needed. |
| **ABI mismatch (`x86`/`x86_64` vs. `arm64-v8a`)** | High | Gate Unity launch by runtime ABI check (`Build.SUPPORTED_ABIS`); keep ES 2.0 fallback for x86 emulators/ChromeOS. |
| **16 KB page-size requirement (API 36 / Play Store)** | High | Use a Unity 6 LTS patch that ships 16 KB-aligned `libunity.so`/`libil2cpp.so`; verify with `readelf`/`bundletool`. |
| **R8 / ProGuard stripping Unity JNI classes** | Medium | Add explicit `-keep class com.unity3d.player.** { *; }` and bridge keep rules in `app/proguard-rules.pro`. |
| **Secondary process `ChadormaluApp.onCreate()` side effects** | Medium | Guard Coil/Firebase/AppCheck initialization in `ChadormaluApp` using process name checks so `:unity` stays lean. |
| **APK/AAB bloat & thermal throttling** | Medium | Use PAD on-demand packs, ASTC compression, and 10-tier dynamic render scale/FPS caps. |

**Rollback Plan:** Because the Kotlin app retains `Gl3dWalkthroughViewport` behind a `WalkthroughLauncher` flag and `:unityLibrary` is isolated in its own process and module, rollback is a single flag flip (`unityWalkthroughEnabled = false`) or removing `include(":unityLibrary")` from `settings.gradle.kts` with zero impact on Firebase, Settings, AI Studio, Library, or Systems.

---

## 10. Phased Implementation & Acceptance-Test Checklist

### Phase 0 — Completed in v70.0
- [x] Full repository, build toolchain, GLB loader, renderer, benchmark, and lifecycle audit.
- [x] Architecture options comparison (A vs. B vs. C) and documented integration contract.
- [x] Zero changes to existing renderer behavior, Firebase auth, dependencies, `applicationId`, or `namespace`.

### Phase 1 — External Proof-of-Concept (Requires Unity Workstation/CI)
- [ ] Create `unity_project/` on Unity 6 LTS + URP + Android Build Support (NDK/CMake/OpenJDK).
- [ ] Export minimal `unityLibrary` (1 empty scene + `AndroidBridge` ping/pong) and validate integration with `AGP 9.1.1` / `Gradle 9.3.1` / `FAIL_ON_PROJECT_REPOS`.
- [ ] Verify `arm64-v8a` APK/AAB builds with `isMinifyEnabled = true` and 16 KB page alignment.
- [ ] Implement `UnityWalkthroughActivity` in `android:process=":unity"` with clean `onPause`/`onResume`/`onDestroy` + `BackHandler` return to Compose.

### Phase 2 — Core Gameplay & Visual Vertical Slice (1 Site: Sarv CCPP or Solar Omid)
- [ ] Import licensed rigged engineer GLB/FBX (idle/walk/run/jump Animator), 4×4 patrol SUV, and modular industrial hall/PV arrays with `LOD0–LOD2`.
- [ ] Wire `QualityTierApplier.cs` mapping `GraphicsQualityLevel` (`1..10`) to real URP render scale, shadow cascades, texture mipmap limit, anisotropy, LOD bias, and target frame rate.
- [ ] Validate collision, camera rig, touch controls, RTL/LTR UI handoff, and memory ceiling on low-RAM, mid-range, and flagship physical devices.

### Phase 3 — Benchmark v2, PAD Asset Packs & Full Rollout
- [ ] Implement Unity URP benchmark scene, emit `ON_BENCHMARK_COMPLETE`, bump `BENCHMARK_SCHEMA_VERSION = 2`.
- [ ] Package remaining 4 sites as Play Asset Delivery packs and verify Play Store internal-testing AAB upload.
- [ ] Capture verified device screenshots and real hardware FPS/thermal logs for `Readme.MD`.
- [ ] Acceptance check: 0 ANRs/crashes across 10 launch/exit cycles, <2% frame pacing regressions vs. preset target, clean offline fallback, clean `x86_64` fallback to ES 2.0.

---

## 11. Reproducible External Build Instructions

To execute Phase 1 outside this container (Linux/macOS/Windows):

1. Install **Unity Hub** and **Unity 6 LTS (`6000.0.x`)** with modules: **Android Build Support**, **OpenJDK**, **Android SDK & NDK Tools** (includes NDK & CMake).
2. Create or open `unity_project/` at the repository root using the **Universal 3D (URP)** template.
3. Configure **Player Settings → Android**:
   - Scripting Backend: `IL2CPP`
   - Target Architectures: `ARM64` (+ `ARMv7` only if 32-bit device support is required)
   - Color Space: `Linear`
   - Graphics APIs: `Vulkan` (primary), `OpenGLES3` (fallback)
   - Minimum API Level: `24`, Target API Level: `36`
   - Export Project: **Enabled** (export target: `../unity_export/`)
4. Inspect generated `unityLibrary/build.gradle` and align repository declarations with `settings.gradle.kts` (`RepositoriesMode.FAIL_ON_PROJECT_REPOS`). Do **not** modify `app`'s `applicationId` (`com.aistudio.chadormalu.kmpqxz`), `namespace` (`com.example`), or signing configs.
5. Verify release R8 build and unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:bundleRelease
   ```
6. Validate 16 KB page alignment and ABI contents of the built AAB with `bundletool` / `llvm-readelf` before uploading to Play Console.
