#if UNITY_EDITOR
using System;
using System.Collections.Generic;
using System.IO;
using Chadormalu.Bridge;
using Chadormalu.Environment;
using Chadormalu.Gameplay;
using Chadormalu.Graphics;
using Chadormalu.InputSystem;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;

namespace Chadormalu.Editor
{
    /// <summary>
    /// Reproducible, idempotent Editor utility that converts imported GLB models (via glTFast 6.14.1+)
    /// into reusable prefabs, verifies all 18 PBR texture maps, persists TerrainData to disk,
    /// wires all gameplay/bridge/quality/benchmark components into ChadormaluSolarPlant.unity,
    /// registers it in EditorBuildSettings, and validates zero missing scripts.
    /// </summary>
    public static class SolarPlantEnvironmentBuilder
    {
        public const string ModelsDir = "Assets/_Chadormalu/Art/Models";
        public const string TexturesDir = "Assets/_Chadormalu/Art/Textures";
        public const string PrefabsDir = "Assets/_Chadormalu/Prefabs";
        public const string GeneratedDir = "Assets/_Chadormalu/Art/Generated";
        public const string TerrainDataPath = "Assets/_Chadormalu/Art/Generated/DesertGravelTerrain.asset";
        public const string ConfigPath = "Assets/_Chadormalu/Art/SolarPlantLayoutConfig.asset";
        public const string ProductionScenePath = "Assets/_Chadormalu/Scenes/ChadormaluSolarPlant.unity";

        private static readonly string[] RequiredTextureFiles =
        {
            "tex_asphalt_road_albedo.png", "tex_asphalt_road_normal.png", "tex_asphalt_road_mr.png",
            "tex_concrete_pad_albedo.png", "tex_concrete_pad_normal.png", "tex_concrete_pad_mr.png",
            "tex_desert_gravel_albedo.png", "tex_desert_gravel_normal.png", "tex_desert_gravel_mr.png",
            "tex_galvanized_steel_albedo.png", "tex_galvanized_steel_normal.png", "tex_galvanized_steel_mr.png",
            "tex_solar_pv_albedo.png", "tex_solar_pv_normal.png", "tex_solar_pv_mr.png",
            "tex_steel_cladding_albedo.png", "tex_steel_cladding_normal.png", "tex_steel_cladding_mr.png"
        };

        [MenuItem("Chadormalu/1. Assemble Production Solar Plant Scene (Strict)")]
        public static void AssembleProductionScene()
        {
            AssembleSceneInternal(allowFallbackGeometry: false, forceRebuildPrefabs: true);
        }

        [MenuItem("Chadormalu/2. Assemble Dev Fallback Scene (Allow Primitives)")]
        public static void AssembleDevFallbackScene()
        {
            AssembleSceneInternal(allowFallbackGeometry: true, forceRebuildPrefabs: false);
        }

        // Preserved alias for batchmode scripts referencing the previous method name.
        public static void AssembleTestScene() => AssembleProductionScene();

        public static void AssembleSceneInternal(bool allowFallbackGeometry, bool forceRebuildPrefabs)
        {
            Directory.CreateDirectory(PrefabsDir);
            Directory.CreateDirectory(GeneratedDir);
            Directory.CreateDirectory(Path.GetDirectoryName(ProductionScenePath) ?? "Assets/_Chadormalu/Scenes");
            AssetDatabase.Refresh();

            var missingTextures = ValidateAllPbrTextures();
            if (missingTextures.Count > 0 && !allowFallbackGeometry)
            {
                throw new InvalidOperationException(
                    "[Chadormalu SolarPlant] Missing imported PBR textures: " + string.Join(", ", missingTextures));
            }
            if (missingTextures.Count > 0)
            {
                Debug.LogWarning("[Chadormalu SolarPlant] Missing PBR textures (dev fallback mode): " + string.Join(", ", missingTextures));
            }

            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

            var config = AssetDatabase.LoadAssetAtPath<SolarPlantLayoutConfig>(ConfigPath);
            if (config == null)
            {
                config = ScriptableObject.CreateInstance<SolarPlantLayoutConfig>();
                AssetDatabase.CreateAsset(config, ConfigPath);
            }

            var terrainData = AssetDatabase.LoadAssetAtPath<TerrainData>(TerrainDataPath);
            if (terrainData == null)
            {
                terrainData = new TerrainData();
                AssetDatabase.CreateAsset(terrainData, TerrainDataPath);
            }

            var assemblerGo = new GameObject("SolarPlantAssembler");
            var assembler = assemblerGo.AddComponent<SolarPlantAssembler>();
            assembler.config = config;
            assembler.allowFallbackGeometry = allowFallbackGeometry;
            assembler.terrainDataAsset = terrainData;

            assembler.solarPvAlbedo = LoadTex("tex_solar_pv_albedo.png");
            assembler.solarPvNormal = LoadTex("tex_solar_pv_normal.png");
            assembler.desertGravelAlbedo = LoadTex("tex_desert_gravel_albedo.png");
            assembler.desertGravelNormal = LoadTex("tex_desert_gravel_normal.png");
            assembler.asphaltRoadAlbedo = LoadTex("tex_asphalt_road_albedo.png");
            assembler.asphaltRoadNormal = LoadTex("tex_asphalt_road_normal.png");
            assembler.concretePadAlbedo = LoadTex("tex_concrete_pad_albedo.png");
            assembler.concretePadNormal = LoadTex("tex_concrete_pad_normal.png");
            assembler.steelCladdingAlbedo = LoadTex("tex_steel_cladding_albedo.png");
            assembler.steelCladdingNormal = LoadTex("tex_steel_cladding_normal.png");
            assembler.galvanizedSteelAlbedo = LoadTex("tex_galvanized_steel_albedo.png");
            assembler.galvanizedSteelNormal = LoadTex("tex_galvanized_steel_normal.png");

            var missingGlbs = new List<string>();
            assembler.pvTableLod0Prefab = EnsurePrefab("pv_tracker_table_lod0.glb", "PV_TrackerTable_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.pvTableLod1Prefab = EnsurePrefab("pv_tracker_table_lod1.glb", "PV_TrackerTable_LOD1", forceRebuildPrefabs, missingGlbs);
            assembler.inverterStationPrefab = EnsurePrefab("inverter_station_lod0.glb", "InverterStation_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.padTransformerPrefab = EnsurePrefab("pad_transformer_lod0.glb", "PadTransformer_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.electricalCabinetPrefab = EnsurePrefab("electrical_cabinet_lod0.glb", "ElectricalCabinet_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.controlBuildingPrefab = EnsurePrefab("control_building_lod0.glb", "ControlBuilding_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.fenceSegmentPrefab = EnsurePrefab("perimeter_fence_segment_lod0.glb", "PerimeterFence_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.roadCableTrenchPrefab = EnsurePrefab("service_road_cable_trench_lod0.glb", "ServiceRoadCableTrench_LOD0", forceRebuildPrefabs, missingGlbs);
            assembler.serviceVehicleProxyPrefab = EnsurePrefab("service_vehicle_proxy_lod0.glb", "ServiceVehicle_STATIC_PROXY", forceRebuildPrefabs, missingGlbs);
            assembler.hseEngineerProxyPrefab = EnsurePrefab("hse_engineer_proxy_lod0.glb", "HseEngineer_STATIC_PROXY", forceRebuildPrefabs, missingGlbs);

            if (missingGlbs.Count > 0 && !allowFallbackGeometry)
            {
                throw new InvalidOperationException(
                    "[Chadormalu SolarPlant] GLB asset import failed — refusing silent fallback. Missing Unity-imported GameObjects: " +
                    string.Join(", ", missingGlbs) +
                    ". Verify com.unity.cloud.gltfast (6.14.1) is restored in Unity Package Manager and re-import Art/Models/.");
            }

            assembler.Assemble(forceRebuild: true);
            EditorUtility.SetDirty(terrainData);

            // Third-person follow camera (tuned near/far ratio to protect mobile depth buffer)
            var camGo = new GameObject("Main Camera");
            camGo.tag = "MainCamera";
            var cam = camGo.AddComponent<Camera>();
            cam.nearClipPlane = 0.18f;
            cam.farClipPlane = 420f;
            cam.fieldOfView = 54f;
            var camCtrl = camGo.AddComponent<ThirdPersonCameraController>();
            camGo.transform.position = new Vector3(36f, 18f, 34f);
            camGo.transform.LookAt(new Vector3(0f, 1.5f, 0f));

            var bridgeGo = new GameObject(BridgeProtocol.BridgeGameObjectName);
            var bridgeReceiver = bridgeGo.AddComponent<AndroidBridgeReceiver>();

            var systemsGo = new GameObject("GameplaySystems");
            var touchInput = systemsGo.AddComponent<MobileTouchInput>();
            var scanner = systemsGo.AddComponent<InteractionScanner>();
            var panelUi = systemsGo.AddComponent<InteractionPanelUI>();
            var bootstrap = systemsGo.AddComponent<SolarPlantGameplayBootstrap>();

            var qualityApplier = systemsGo.AddComponent<QualityTierApplier>();
            var visualCtrl = systemsGo.AddComponent<SolarPlantVisualQualityController>();
            visualCtrl.sunLight = assembler.SunLight;
            visualCtrl.yardReflectionProbe = assembler.YardReflectionProbe;
            visualCtrl.postProcessVolume = assembler.PostProcessVolume;
            visualCtrl.desertDustParticles = assembler.DesertDustParticles;
            visualCtrl.mainCamera = cam;
            qualityApplier.ApplyTier(6, assembler.SunLight);
            visualCtrl.ApplyVisualTier(6);

            var adaptiveGov = systemsGo.AddComponent<AdaptiveQualityGovernor>();
            adaptiveGov.qualityApplier = qualityApplier;
            adaptiveGov.visualQualityController = visualCtrl;
            adaptiveGov.sunLight = assembler.SunLight;
            adaptiveGov.bridgeReceiver = bridgeReceiver;

            var benchRunner = systemsGo.AddComponent<UnitySceneBenchmarkRunner>();
            benchRunner.benchmarkCamera = cam;
            benchRunner.adaptiveGovernor = adaptiveGov;
            benchRunner.qualityApplier = qualityApplier;
            benchRunner.visualQualityController = visualCtrl;
            benchRunner.bridgeReceiver = bridgeReceiver;

            bootstrap.touchInput = touchInput;
            bootstrap.cameraController = camCtrl;
            bootstrap.scanner = scanner;
            bootstrap.panelUi = panelUi;
            bootstrap.bridgeReceiver = bridgeReceiver;
            bootstrap.sunLight = assembler.SunLight;
            bootstrap.qualityApplier = qualityApplier;
            bootstrap.visualQualityController = visualCtrl;
            bootstrap.adaptiveGovernor = adaptiveGov;
            bootstrap.benchmarkRunner = benchRunner;

            if (assembler.HseEngineerGo != null)
            {
                bootstrap.playerMotor = assembler.HseEngineerGo.GetComponent<PlayerMotor>();
                bootstrap.animDriver = assembler.HseEngineerGo.GetComponent<CharacterAnimationDriver>();
            }
            if (assembler.ServiceVehicleGo != null)
            {
                bootstrap.serviceVehicle = assembler.ServiceVehicleGo.GetComponent<ServiceVehicleController>();
            }

            panelUi.touchInput = touchInput;
            panelUi.scanner = scanner;

            EditorSceneManager.SaveScene(scene, ProductionScenePath);
            RegisterProductionSceneInBuildSettings();
            AssetDatabase.SaveAssets();

            int missingScripts = CountMissingScriptsInActiveScene();
            if (missingScripts > 0)
            {
                throw new InvalidOperationException($"[Chadormalu SolarPlant] Saved scene contains {missingScripts} missing MonoBehaviour script reference(s).");
            }

            foreach (string note in assembler.Diagnostics)
            {
                Debug.LogWarning("[Chadormalu SolarPlant] " + note);
            }
            Debug.Log($"[Chadormalu SolarPlant] Saved & validated '{ProductionScenePath}' (allowFallbackGeometry={allowFallbackGeometry}, missingScripts=0).");
        }

        private static List<string> ValidateAllPbrTextures()
        {
            var missing = new List<string>();
            foreach (string file in RequiredTextureFiles)
            {
                string path = $"{TexturesDir}/{file}";
                if (AssetDatabase.LoadAssetAtPath<Texture2D>(path) == null)
                {
                    missing.Add(path);
                }
            }
            return missing;
        }

        private static Texture2D LoadTex(string filename)
        {
            return AssetDatabase.LoadAssetAtPath<Texture2D>($"{TexturesDir}/{filename}");
        }

        private static GameObject EnsurePrefab(string glbFile, string prefabName, bool forceRebuild, List<string> missingGlbs)
        {
            string glbPath = $"{ModelsDir}/{glbFile}";
            string prefabPath = $"{PrefabsDir}/{prefabName}.prefab";

            var imported = AssetDatabase.LoadAssetAtPath<GameObject>(glbPath);
            if (imported == null)
            {
                missingGlbs.Add(glbPath);
                return null;
            }

            var existing = AssetDatabase.LoadAssetAtPath<GameObject>(prefabPath);
            bool sourceNewer = false;
            if (existing != null && !forceRebuild && File.Exists(glbPath) && File.Exists(prefabPath))
            {
                sourceNewer = File.GetLastWriteTimeUtc(glbPath) > File.GetLastWriteTimeUtc(prefabPath);
            }

            if (existing != null && !forceRebuild && !sourceNewer)
            {
                return existing;
            }

            var instance = (GameObject)PrefabUtility.InstantiatePrefab(imported);
            var saved = PrefabUtility.SaveAsPrefabAsset(instance, prefabPath);
            UnityEngine.Object.DestroyImmediate(instance);
            return saved;
        }

        public static void RegisterProductionSceneInBuildSettings()
        {
            EditorBuildSettings.scenes = new[]
            {
                new EditorBuildSettingsScene(ProductionScenePath, true)
            };
        }

        public static int CountMissingScriptsInActiveScene()
        {
            int count = 0;
#if UNITY_2022_2_OR_NEWER
            var objects = UnityEngine.Object.FindObjectsByType<GameObject>(FindObjectsInactive.Include, FindObjectsSortMode.None);
#else
            var objects = UnityEngine.Object.FindObjectsOfType<GameObject>(true);
#endif
            foreach (var go in objects)
            {
                count += GameObjectUtility.GetMonoBehavioursWithMissingScriptCount(go);
            }
            return count;
        }
    }
}
#endif
