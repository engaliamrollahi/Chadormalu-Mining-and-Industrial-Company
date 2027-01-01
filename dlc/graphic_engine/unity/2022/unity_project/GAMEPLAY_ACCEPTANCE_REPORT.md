# Chadormalu Unity Exploration, Interaction & Vehicle — Acceptance Test Report (v73.0)

## Scope Implemented
- **Input (`Scripts/Input/MobileTouchInput.cs`):** Floating left-side virtual thumbstick, right-side camera drag zone with adjustable sensitivity (`0.2x..3.0x`), sprint/jump/interact triggers, optional Unity Editor keyboard/mouse fallback, guaranteed reset on `OnApplicationPause`, `OnApplicationFocus`, and `OnDisable`.
- **Player Movement (`Scripts/Gameplay/PlayerMovementMath.cs`, `PlayerMotor.cs`):** Frame-rate-independent `CharacterController` motor with camera-relative walk/run/sprint, `SphereCast` grounded/normal detection, slope projection & steep-slope slide, coyote time + jump buffer, site bounds clamp, zero per-frame allocations or scene searches.
- **Character Animation (`Scripts/Gameplay/CharacterAnimationDriver.cs`):** Cached Animator parameter hashes driven by real motor/interaction state (`Idle`, `Walk`, `Run`, `Sprint`, `Airborne`, `Inspecting`, `Maintenance`, `InVehicle`). Honestly reports `IsUsingUnriggedProxy = true` when no rigged humanoid `Animator` is assigned — does **not** disguise capsule/sphere primitives as a realistic human.
- **Third-Person Camera (`Scripts/Gameplay/ThirdPersonCameraController.cs`):** Smooth damped orbit, pitch clamping, adjustable sensitivity, `SphereCast` obstacle avoidance (ignoring player/active vehicle), smooth framing transition for vehicle mode.
- **Interaction Framework (`Scripts/Interaction/`):** `IInteractable`, `EquipmentInteractable` (attached to PV tables, inverters, transformers, electrical cabinets with explicit **fictional demonstration data** `isFictionalDemoData = true`), throttled zero-alloc `InteractionScanner` (`Physics.OverlapSphereNonAlloc`), and `InteractionPanelUI` (proximity prompt, DEMO DATA badge, action buttons, sensitivity slider).
- **Service Vehicle (`Scripts/Vehicle/ServiceVehicleController.cs`):** Basic drive/steer/coast/brake, obstacle box-cast sweep, raycast ground alignment, safe `Physics.CheckCapsule` exit clearance, enter/exit `IInteractable`, and honest `HasRiggedWheels = false` reporting for the static `service_vehicle_proxy_lod0.glb` mesh (wheel transforms rotate *only* when a rigged vehicle asset supplies them).
- **Android Host Bridge (v1 Extended, Backward-Compatible):** Added `SET_CAMERA_SENSITIVITY` command and `ON_EQUIPMENT_INTERACTION` / `ON_VEHICLE_STATE` events in both C# (`Scripts/Bridge/`) and Kotlin (`walkthrough/bridge/`). `SolarPlantGameplayBootstrap` enforces back priority: close panel → exit vehicle → return to Android host. `AndroidBridgeReceiver` tracks both `_isPaused` and `_hasFocus` so `Time.timeScale` only resumes when active.

## Test Verification Matrix

| Acceptance Area | Automated Status | What Was Executed Here | What Remains **Unverified** (Requires Unity 6 LTS + Device) |
| --- | --- | --- | --- |
| Bridge JSON v1 contracts (`ON_EQUIPMENT_INTERACTION`, `ON_VEHICLE_STATE`, `SET_CAMERA_SENSITIVITY`, legacy v71 decode) | **PASSED (JVM)** | `WalkthroughBridgeContractTest` (Gradle `./gradlew :app:testDebugUnitTest`) | Live JNI round-trip against compiled `UnityPlayer` |
| GLB/PBR asset integrity & LOD reduction | **PASSED (JVM)** | `SolarPlantAssetsValidationTest` (all 10 `.glb` + 18 PBR PNGs) | `com.unity.cloud.gltfast` material import & ASTC VRAM footprint |
| Movement at 30/60/120 FPS, slope projection, jump gate, camera pitch clamp, animation state enum, interaction targeting score, vehicle speed/wheel-spin math | **WRITTEN (Not Executed)** | Unity EditMode suite written at `Assets/_Chadormalu/Tests/EditMode/GameplayLogicTests.cs` | Executing tests in Unity Test Runner (Unity Editor not installed in this container) |
| Touch stick ergonomics, drag look responsiveness, camera collision feel | **UNVERIFIED** | Code review + clamped delta math | Physical Android touchscreen QA (`arm64-v8a`) |
| Building/fence/equipment/vehicle collision & safe exit clearance | **UNVERIFIED** | `BoxCollider` + `CharacterController` + `CheckCapsule` wired | PlayMode walkthrough verifying zero tunneling or stuck spawns |
| Rigged humanoid animations & rigged vehicle wheels | **BLOCKED (Missing Assets)** | Honest proxy flags wired (`IsUsingUnriggedProxy`, `HasRiggedWheels = false`) | Importing rigged humanoid HSE engineer & rigged vehicle with wheel bones |
| Android pause/resume, focus loss & back navigation | **PARTIAL** | Pause/focus state clears input + combines `_isPaused && _hasFocus`; back priority coded | Real device task-switcher, lock screen, incoming call, and system back gesture tests |

## Next Gate Before Final Optimization
Do **not** proceed to final graphics optimization passes until the scene is opened in **Unity 6 LTS (`6000.0.45f1`)**, `GameplayLogicTests` passes green in EditMode Test Runner, and manual PlayMode + `arm64-v8a` device QA confirms movement, camera collision, equipment interactions, vehicle entry/exit, pause/resume, and back navigation work reliably.
