#if UNITY_EDITOR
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
    /// Editor utility that creates reusable prefabs from imported GLB models (if available via glTFast),
    /// loads the generated PBR textures, assembles the modular solar plant test scene, and reports
    /// missing imports or proxy placeholders honestly to the Console.
    /// </summary>
    public static class SolarPlantEnvironmentBuilder
    {
        private const string ModelsDir = "Assets/_Chadormalu/Art/Models";
        private const string TexturesDir = "Assets/_Chadormalu/Art/Textures";
        private const string PrefabsDir = "Assets/_Chadormalu/Prefabs";
        private const string ConfigPath = "Assets/_Chadormalu/Art/SolarPlantLayoutConfig.asset";
        private const string ScenePath = "Assets/_Chadormalu/Scenes/ChadormaluSolarPlant.unity";

        [MenuItem("Chadormalu/Assemble Solar Plant Test Scene")]
        public static void AssembleTestScene()
        {
            Directory.CreateDirectory(PrefabsDir);
            AssetDatabase.Refresh();

            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

            var config = AssetDatabase.LoadAssetAtPath<SolarPlantLayoutConfig>(ConfigPath);
            if (config == null)
            {
                config = ScriptableObject.CreateInstance<SolarPlantLayoutConfig>();
                AssetDatabase.CreateAsset(config, ConfigPath);
            }

            var assemblerGo = new GameObject("SolarPlantAssembler");
            var assembler = assemblerGo.AddComponent<SolarPlantAssembler>();
            assembler.config = config;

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

            assembler.pvTableLod0Prefab = EnsurePrefab("pv_tracker_table_lod0.glb", "PV_TrackerTable_LOD0");
            assembler.pvTableLod1Prefab = EnsurePrefab("pv_tracker_table_lod1.glb", "PV_TrackerTable_LOD1");
            assembler.inverterStationPrefab = EnsurePrefab("inverter_station_lod0.glb", "InverterStation_LOD0");
            assembler.padTransformerPrefab = EnsurePrefab("pad_transformer_lod0.glb", "PadTransformer_LOD0");
            assembler.electricalCabinetPrefab = EnsurePrefab("electrical_cabinet_lod0.glb", "ElectricalCabinet_LOD0");
            assembler.controlBuildingPrefab = EnsurePrefab("control_building_lod0.glb", "ControlBuilding_LOD0");
            assembler.fenceSegmentPrefab = EnsurePrefab("perimeter_fence_segment_lod0.glb", "PerimeterFence_LOD0");
            assembler.roadCableTrenchPrefab = EnsurePrefab("service_road_cable_trench_lod0.glb", "ServiceRoadCableTrench_LOD0");
            assembler.serviceVehicleProxyPrefab = EnsurePrefab("service_vehicle_proxy_lod0.glb", "ServiceVehicle_STATIC_PROXY");
            assembler.hseEngineerProxyPrefab = EnsurePrefab("hse_engineer_proxy_lod0.glb", "HseEngineer_STATIC_PROXY");

            assembler.Assemble(forceRebuild: true);

            // Add third-person follow camera & gameplay coordinator rig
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

            var playerGo = GameObject.Find("HseEngineer_STATIC_PROXY");
            var vehicleGo = GameObject.Find("ServiceVehicle_STATIC_PROXY");
            bootstrap.touchInput = touchInput;
            bootstrap.cameraController = camCtrl;
            bootstrap.scanner = scanner;
            bootstrap.panelUi = panelUi;
            bootstrap.bridgeReceiver = bridgeReceiver;
            if (playerGo != null)
            {
                bootstrap.playerMotor = playerGo.GetComponent<PlayerMotor>();
                bootstrap.animDriver = playerGo.GetComponent<CharacterAnimationDriver>();
            }
            if (vehicleGo != null)
            {
                bootstrap.serviceVehicle = vehicleGo.GetComponent<ServiceVehicleController>();
            }
            panelUi.touchInput = touchInput;
            panelUi.scanner = scanner;

            var qualityApplier = systemsGo.AddComponent<QualityTierApplier>();
            var visualCtrl = systemsGo.AddComponent<SolarPlantVisualQualityController>();
            visualCtrl.sunLight = assembler.SunLight;
            visualCtrl.yardReflectionProbe = assembler.YardReflectionProbe;
            visualCtrl.postProcessVolume = assembler.PostProcessVolume;
            visualCtrl.desertDustParticles = assembler.DesertDustParticles;
            visualCtrl.mainCamera = cam;
            qualityApplier.ApplyTier(6, assembler.SunLight);
            visualCtrl.ApplyVisualTier(6); // Balanced mobile default (Medium-High)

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

            EditorSceneManager.SaveScene(scene, ScenePath);
            AssetDatabase.SaveAssets();

            foreach (string note in assembler.Diagnostics)
            {
                Debug.LogWarning("[Chadormalu SolarPlant] " + note);
            }
            Debug.Log("[Chadormalu SolarPlant] Saved scene to " + ScenePath + ". Note: Install com.unity.cloud.gltfast to import .glb models as prefabs.");
        }

        private static Texture2D LoadTex(string filename)
        {
            return AssetDatabase.LoadAssetAtPath<Texture2D>($"{TexturesDir}/{filename}");
        }

        private static GameObject EnsurePrefab(string glbFile, string prefabName)
        {
            string prefabPath = $"{PrefabsDir}/{prefabName}.prefab";
            var existing = AssetDatabase.LoadAssetAtPath<GameObject>(prefabPath);
            if (existing != null) return existing;

            string glbPath = $"{ModelsDir}/{glbFile}";
            var imported = AssetDatabase.LoadAssetAtPath<GameObject>(glbPath);
            if (imported == null)
            {
                Debug.LogWarning($"[Chadormalu SolarPlant] '{glbPath}' is not imported as a Unity GameObject yet (install com.unity.cloud.gltfast). Using URP fallback for {prefabName}.");
                return null;
            }

            var instance = (GameObject)PrefabUtility.InstantiatePrefab(imported);
            var saved = PrefabUtility.SaveAsPrefabAsset(instance, prefabPath);
            Object.DestroyImmediate(instance);
            return saved;
        }
    }
}
#endif
