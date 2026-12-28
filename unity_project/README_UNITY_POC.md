# Chadormalu Unity 6 LTS URP Proof of Concept

**Status:** Project scaffolding & C# scripts created. **UNVERIFIED** in this cloud build container because Unity Editor, Android NDK, CMake, and an emulator/device are not installed here.

## Required Toolchain (External Workstation / CI)
- **Unity Hub** + **Unity 6 LTS** (`6000.0.45f1` or latest `6000.0.x` LTS supporting Android API 36 & 16 KB page alignment)
- **Android Build Support** module (OpenJDK, Android SDK & NDK Tools, CMake, IL2CPP)
- **Rendering Pipeline:** Universal Render Pipeline (**URP** `17.0.3`, Linear color space, Vulkan primary + OpenGL ES 3.0 fallback)
- **Scripting Backend:** `IL2CPP`, Target Architecture: `ARM64` (optional `ARMv7`)

## Scene Contents (`Assets/_Chadormalu/Scenes/ChadormaluPoc.unity`)
When opened or run in Unity, `PocBootstrap` + `PocSceneBuilder` construct a genuine engine-rendered 3D scene using URP shaders:
- Real terrain heightfield (`Terrain` + `TerrainData`) with flat industrial pad and desert outer ridges, plus textured ground plane
- 6 correctly scaled tilted solar-panel structures (mounting piers, torque beam, anodized frames, photovoltaic glass panels)
- 1 industrial control/turbine building (foundation pad, steel cladding hall, roofline cornice, vertical bays, entry roll-up door, exhaust stack)
- Controllable engineer character (capsule/articulated rig with helmet, high-vis vest, limbs, collision clamp, movement/jump via keyboard WASD/arrows or mobile touch joystick)
- Smooth critically-damped third-person follow camera with drag yaw/pitch orbit and anti-clipping
- Directional sunlight (`LightType.Directional`) with real-time soft shadows (`LightShadows.Soft`) and sky/horizon ambient lighting

## Reproducible Export to `:unityLibrary`
1. Open `unity_project/` in **Unity 6 LTS** and let Unity import packages and regenerate `Library/` + `.meta` files.
2. Open **Project Settings → Player → Android**:
   - Color Space: `Linear`
   - Graphics APIs: `Vulkan`, `OpenGLES3`
   - Minimum API Level: `24`, Target API Level: `36`
   - Scripting Backend: `IL2CPP`, Architectures: `ARM64`
   - Package Name (Library): `com.unity3d.player` (do NOT overwrite `:app` `applicationId` `com.aistudio.chadormalu.kmpqxz`)
3. Optionally bake scene objects in-editor via menu **Chadormalu → Build PoC Scene Objects** and create/assign a URP Asset under `ProjectSettings → Graphics`.
4. Export `:unityLibrary` via menu **Chadormalu → Export Android unityLibrary** (or CLI):
   ```bash
   unity -batchmode -quit -projectPath unity_project -buildTarget Android -executeMethod Chadormalu.Editor.BuildAndroidExport.ExportUnityLibrary -logFile unity_export.log
   ```
5. Link the exported `unityLibrary` into the root Android project (`settings.gradle.kts` respecting `RepositoriesMode.FAIL_ON_PROJECT_REPOS`, and `app/build.gradle.kts` as `implementation(project(":unityLibrary"))`), then verify:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:bundleRelease
   ```
6. Validate 16 KB ELF alignment with `llvm-readelf` / `bundletool` and test cold launch, back navigation, pause/resume, rotation, quality tier switching (1..10), and error/perf callbacks on a real `arm64-v8a` device.
