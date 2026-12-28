#if UNITY_EDITOR
using System;
using System.Collections.Generic;
using System.IO;
using Chadormalu.Bridge;
using Chadormalu.Gameplay;
using Chadormalu.Graphics;
using Chadormalu.InputSystem;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.Rendering;

namespace Chadormalu.Editor
{
    /// <summary>
    /// Exports the validated production solar plant scene (ChadormaluSolarPlant.unity) as an Android
    /// unityLibrary project. Enforces strict pre-flight verification before calling BuildPipeline:
    /// - glTFast package present in Packages/manifest.json
    /// - Zero missing MonoBehaviour script references
    /// - All required gameplay, bridge, lighting, quality, and benchmark components wired
    /// - No dev-only fallback primitive objects present
    /// - Terrain has a persisted TerrainData asset
    /// </summary>
    public static class BuildAndroidExport
    {
        private const string ExportPath = "../unity_export";
        private const string ProductionScenePath = SolarPlantEnvironmentBuilder.ProductionScenePath;

        [MenuItem("Chadormalu/Export Android unityLibrary (Production Solar Plant)")]
        public static void ExportUnityLibrary()
        {
            VerifyGlTFastDeclared();

            // Rebuild deterministically in strict mode so stale prefabs or missing GLBs fail loudly.
            SolarPlantEnvironmentBuilder.AssembleProductionScene();
            ValidateProductionSceneForExport();

            PlayerSettings.colorSpace = ColorSpace.Linear;
            PlayerSettings.SetGraphicsAPIs(BuildTarget.Android, new[] { GraphicsDeviceType.Vulkan, GraphicsDeviceType.OpenGLES3 });
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel24;
            PlayerSettings.Android.targetSdkVersion = (AndroidSdkVersions)36;
            PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            EditorUserBuildSettings.exportAsGoogleAndroidProject = true;
            EditorUserBuildSettings.buildAppBundle = false;

            string fullExport = Path.GetFullPath(Path.Combine(Application.dataPath, "..", ExportPath));
            Directory.CreateDirectory(fullExport);

            var options = new BuildPlayerOptions
            {
                scenes = new[] { ProductionScenePath },
                locationPathName = fullExport,
                target = BuildTarget.Android,
                options = BuildOptions.AcceptExternalModificationsToPlayer
            };

            BuildReport report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != BuildResult.Succeeded)
            {
                throw new Exception($"Unity Android export failed: {report.summary.result} ({report.summary.totalErrors} errors)");
            }
            Debug.Log($"[Chadormalu] Exported production unityLibrary ('{ProductionScenePath}') to {fullExport} in {report.summary.totalTime.TotalSeconds:F1}s");
        }

        [MenuItem("Chadormalu/Validate Production Solar Plant Scene")]
        public static void ValidateProductionSceneForExport()
        {
            if (!File.Exists(ProductionScenePath))
            {
                throw new FileNotFoundException($"Production scene not found: {ProductionScenePath}. Run Chadormalu/1. Assemble Production Solar Plant Scene (Strict) first.");
            }

            EditorSceneManager.OpenScene(ProductionScenePath, OpenSceneMode.Single);

            int missingScripts = SolarPlantEnvironmentBuilder.CountMissingScriptsInActiveScene();
            if (missingScripts > 0)
            {
                throw new InvalidOperationException($"Export blocked: {missingScripts} missing MonoBehaviour script reference(s) in {ProductionScenePath}.");
            }

            var missingComponents = new List<string>();
            if (UnityEngine.Object.FindFirstObjectByType<AndroidBridgeReceiver>() == null) missingComponents.Add(nameof(AndroidBridgeReceiver));
            if (UnityEngine.Object.FindFirstObjectByType<SolarPlantGameplayBootstrap>() == null) missingComponents.Add(nameof(SolarPlantGameplayBootstrap));
            if (UnityEngine.Object.FindFirstObjectByType<MobileTouchInput>() == null) missingComponents.Add(nameof(MobileTouchInput));
            if (UnityEngine.Object.FindFirstObjectByType<PlayerMotor>() == null) missingComponents.Add(nameof(PlayerMotor));
            if (UnityEngine.Object.FindFirstObjectByType<CharacterAnimationDriver>() == null) missingComponents.Add(nameof(CharacterAnimationDriver));
            if (UnityEngine.Object.FindFirstObjectByType<ThirdPersonCameraController>() == null) missingComponents.Add(nameof(ThirdPersonCameraController));
            if (UnityEngine.Object.FindFirstObjectByType<ServiceVehicleController>() == null) missingComponents.Add(nameof(ServiceVehicleController));
            if (UnityEngine.Object.FindFirstObjectByType<InteractionScanner>() == null) missingComponents.Add(nameof(InteractionScanner));
            if (UnityEngine.Object.FindFirstObjectByType<InteractionPanelUI>() == null) missingComponents.Add(nameof(InteractionPanelUI));
            if (UnityEngine.Object.FindFirstObjectByType<QualityTierApplier>() == null) missingComponents.Add(nameof(QualityTierApplier));
            if (UnityEngine.Object.FindFirstObjectByType<SolarPlantVisualQualityController>() == null) missingComponents.Add(nameof(SolarPlantVisualQualityController));
            if (UnityEngine.Object.FindFirstObjectByType<AdaptiveQualityGovernor>() == null) missingComponents.Add(nameof(AdaptiveQualityGovernor));
            if (UnityEngine.Object.FindFirstObjectByType<UnitySceneBenchmarkRunner>() == null) missingComponents.Add(nameof(UnitySceneBenchmarkRunner));
            if (Camera.main == null) missingComponents.Add("MainCamera");

            if (missingComponents.Count > 0)
            {
                throw new InvalidOperationException("Export blocked: missing required components in scene: " + string.Join(", ", missingComponents));
            }

            var terrain = UnityEngine.Object.FindFirstObjectByType<Terrain>();
            if (terrain == null || terrain.terrainData == null || string.IsNullOrEmpty(AssetDatabase.GetAssetPath(terrain.terrainData)))
            {
                throw new InvalidOperationException("Export blocked: Terrain is missing or its TerrainData asset is not persisted on disk.");
            }

            foreach (var go in UnityEngine.Object.FindObjectsByType<GameObject>(FindObjectsInactive.Include, FindObjectsSortMode.None))
            {
                if (go.name.Contains("Fallback"))
                {
                    throw new InvalidOperationException($"Export blocked: placeholder fallback GameObject '{go.name}' found in production scene.");
                }
            }

            var bridgeGo = GameObject.Find(BridgeProtocol.BridgeGameObjectName);
            if (bridgeGo == null)
            {
                throw new InvalidOperationException($"Export blocked: GameObject '{BridgeProtocol.BridgeGameObjectName}' not found.");
            }

            var bootstrap = UnityEngine.Object.FindFirstObjectByType<SolarPlantGameplayBootstrap>();
            if (bootstrap.playerMotor == null || bootstrap.serviceVehicle == null || bootstrap.bridgeReceiver == null ||
                bootstrap.qualityApplier == null || bootstrap.adaptiveGovernor == null || bootstrap.benchmarkRunner == null)
            {
                throw new InvalidOperationException("Export blocked: SolarPlantGameplayBootstrap has unassigned core component references.");
            }

            SolarPlantEnvironmentBuilder.RegisterProductionSceneInBuildSettings();
            Debug.Log($"[Chadormalu] Pre-flight validation passed for '{ProductionScenePath}'.");
        }

        private static void VerifyGlTFastDeclared()
        {
            string manifestPath = Path.GetFullPath(Path.Combine(Application.dataPath, "..", "Packages", "manifest.json"));
            if (!File.Exists(manifestPath) || !File.ReadAllText(manifestPath).Contains("com.unity.cloud.gltfast"))
            {
                throw new InvalidOperationException("Export blocked: com.unity.cloud.gltfast is missing from Packages/manifest.json.");
            }
        }
    }
}
#endif
