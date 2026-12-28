using System.Collections.Generic;
using Chadormalu.Gameplay;
using Chadormalu.Interaction;
using Chadormalu.Vehicle;
using UnityEngine;
using UnityEngine.Rendering;

namespace Chadormalu.Environment
{
    /// <summary>
    /// Assembles the coherent modular industrial solar-power-plant hierarchy from imported GLB/prefab
    /// assets (or textured URP starter fallbacks if glTFast has not yet imported the .glb models).
    /// Applies LODGroup transitions, static GI/occluder flags, GPU instancing on shared materials,
    /// and balanced mobile desert lighting.
    /// </summary>
    public class SolarPlantAssembler : MonoBehaviour
    {
        public SolarPlantLayoutConfig config;

        [Header("Optional Prefab Overrides (assigned by SolarPlantEnvironmentBuilder after glTFast import)")]
        public GameObject pvTableLod0Prefab;
        public GameObject pvTableLod1Prefab;
        public GameObject inverterStationPrefab;
        public GameObject padTransformerPrefab;
        public GameObject electricalCabinetPrefab;
        public GameObject controlBuildingPrefab;
        public GameObject fenceSegmentPrefab;
        public GameObject roadCableTrenchPrefab;
        public GameObject serviceVehicleProxyPrefab;
        public GameObject hseEngineerProxyPrefab;

        [Header("Optional PBR Textures (from Assets/_Chadormalu/Art/Textures)")]
        public Texture2D solarPvAlbedo;
        public Texture2D solarPvNormal;
        public Texture2D desertGravelAlbedo;
        public Texture2D desertGravelNormal;
        public Texture2D asphaltRoadAlbedo;
        public Texture2D asphaltRoadNormal;
        public Texture2D concretePadAlbedo;
        public Texture2D concretePadNormal;
        public Texture2D steelCladdingAlbedo;
        public Texture2D steelCladdingNormal;
        public Texture2D galvanizedSteelAlbedo;
        public Texture2D galvanizedSteelNormal;

        [Header("Asset Policy (Strict Production Mode by Default)")]
        [Tooltip("When false, missing GLB/prefab assets throw an error instead of silently substituting primitive cubes.")]
        public bool allowFallbackGeometry = false;

        [Header("Optional Persistent TerrainData Asset (saved to disk by SolarPlantEnvironmentBuilder)")]
        public TerrainData terrainDataAsset;

        public Light SunLight { get; private set; }
        public ReflectionProbe YardReflectionProbe { get; private set; }
        public Volume PostProcessVolume { get; private set; }
        public ParticleSystem DesertDustParticles { get; private set; }
        public TerrainData GeneratedTerrainData { get; private set; }
        public GameObject ServiceVehicleGo { get; private set; }
        public GameObject HseEngineerGo { get; private set; }

        public readonly List<string> Diagnostics = new List<string>();

        private Material _matDesert;
        private Material _matRoad;
        private Material _matConcrete;
        private Material _matCladding;
        private Material _matSteel;
        private Material _matPv;
        private Material _matInverterBody;
        private Material _matSafetyYellow;
        private Material _matVehicleWhite;
        private Material _matHiVisOrange;
        private Material _matRubber;

        public List<string> GetMissingRequiredPrefabs()
        {
            var missing = new List<string>();
            if (pvTableLod0Prefab == null) missing.Add("pv_tracker_table_lod0.glb (pvTableLod0Prefab)");
            if (pvTableLod1Prefab == null) missing.Add("pv_tracker_table_lod1.glb (pvTableLod1Prefab)");
            if (inverterStationPrefab == null) missing.Add("inverter_station_lod0.glb (inverterStationPrefab)");
            if (padTransformerPrefab == null) missing.Add("pad_transformer_lod0.glb (padTransformerPrefab)");
            if (electricalCabinetPrefab == null) missing.Add("electrical_cabinet_lod0.glb (electricalCabinetPrefab)");
            if (controlBuildingPrefab == null) missing.Add("control_building_lod0.glb (controlBuildingPrefab)");
            if (fenceSegmentPrefab == null) missing.Add("perimeter_fence_segment_lod0.glb (fenceSegmentPrefab)");
            if (roadCableTrenchPrefab == null) missing.Add("service_road_cable_trench_lod0.glb (roadCableTrenchPrefab)");
            if (serviceVehicleProxyPrefab == null) missing.Add("service_vehicle_proxy_lod0.glb (serviceVehicleProxyPrefab)");
            if (hseEngineerProxyPrefab == null) missing.Add("hse_engineer_proxy_lod0.glb (hseEngineerProxyPrefab)");
            return missing;
        }

        public GameObject Assemble(bool forceRebuild = false)
        {
            Diagnostics.Clear();
            ServiceVehicleGo = null;
            HseEngineerGo = null;

            List<string> missingPrefabs = GetMissingRequiredPrefabs();
            if (missingPrefabs.Count > 0)
            {
                string summary = "Missing imported GLB prefabs: " + string.Join(", ", missingPrefabs);
                Diagnostics.Add(summary);
                if (!allowFallbackGeometry)
                {
                    throw new System.InvalidOperationException(
                        "[Chadormalu SolarPlant] Strict asset validation failed — refusing to silently substitute placeholder geometry. " +
                        summary + ". Install com.unity.cloud.gltfast 6.14.1 and re-import Assets/_Chadormalu/Art/Models/.");
                }
                Diagnostics.Add("WARNING: allowFallbackGeometry=true — generating explicit dev-only fallback primitives.");
            }

            if (config == null)
            {
                config = ScriptableObject.CreateInstance<SolarPlantLayoutConfig>();
                Diagnostics.Add("Using default SolarPlantLayoutConfig (" + SolarPlantLayoutConfig.LayoutProvenance + ").");
            }

            var existing = GameObject.Find("ChadormaluSolarPlantRoot");
            if (existing != null)
            {
                if (!forceRebuild) return existing;
                DestroyImmediate(existing);
            }

            InitSharedMaterials();

            var root = new GameObject("ChadormaluSolarPlantRoot");
            var terrainRoot = CreateGroup(root.transform, "Terrain_And_Ground");
            var roadsRoot = CreateGroup(root.transform, "Roads_And_CableRoutes");
            var pvRoot = CreateGroup(root.transform, "PV_Blocks");
            var bopRoot = CreateGroup(root.transform, "Electrical_BalanceOfPlant");
            var buildingsRoot = CreateGroup(root.transform, "Buildings");
            var perimeterRoot = CreateGroup(root.transform, "Perimeter_Security");
            var vehiclesRoot = CreateGroup(root.transform, "Vehicles");
            var charsRoot = CreateGroup(root.transform, "Characters");
            var lightingRoot = CreateGroup(root.transform, "Lighting_And_Atmosphere");

            BuildDesertTerrainAndPad(terrainRoot);
            BuildRoadsAndCableRoutes(roadsRoot);
            BuildPvBlocksAndBop(pvRoot, bopRoot);
            BuildControlBuilding(buildingsRoot);
            BuildPerimeterFence(perimeterRoot);
            BuildStaticProxies(vehiclesRoot, charsRoot);
            ConfigureLightingAndAtmosphere(lightingRoot);

            Diagnostics.Add($"Assembled solar plant hierarchy ({config.blockColumns * config.blockRows} PV blocks, {config.blockColumns * config.blockRows * config.rowsPerBlock * config.tablesPerRow} tables).");
            return root;
        }

        private void InitSharedMaterials()
        {
            var lib = new SolarPlantMaterialLibrary();
            lib.Initialize(
                solarPvAlbedo, solarPvNormal,
                desertGravelAlbedo, desertGravelNormal,
                asphaltRoadAlbedo, asphaltRoadNormal,
                concretePadAlbedo, concretePadNormal,
                steelCladdingAlbedo, steelCladdingNormal,
                galvanizedSteelAlbedo, galvanizedSteelNormal);

            _matDesert = lib.DesertGravel;
            _matRoad = lib.AsphaltRoad;
            _matConcrete = lib.ConcretePad;
            _matCladding = lib.PaintedMetalCladding;
            _matSteel = lib.GalvanizedSteel;
            _matPv = lib.SolarPvGlass;
            _matInverterBody = lib.ElectricalCabinetPaint;
            _matSafetyYellow = lib.SafetyYellowPaint;
            _matVehicleWhite = lib.VehicleFleetPaint;
            _matHiVisOrange = lib.HighVisFabric;
            _matRubber = lib.VulcanizedRubber;
        }

        private void BuildDesertTerrainAndPad(Transform parent)
        {
            const int res = 65;
            float size = config.terrainSize;
            TerrainData td = terrainDataAsset != null ? terrainDataAsset : new TerrainData();
            td.heightmapResolution = res;
            td.size = new Vector3(size, config.terrainHeight, size);
            GeneratedTerrainData = td;

            float[,] h = new float[res, res];
            for (int z = 0; z < res; z++)
            {
                for (int x = 0; x < res; x++)
                {
                    float wx = (x / (float)(res - 1) - 0.5f) * size;
                    float wz = (z / (float)(res - 1) - 0.5f) * size;
                    float edgeX = Mathf.Max(0f, Mathf.Abs(wx) - config.siteHalfWidth - 6f);
                    float edgeZ = Mathf.Max(0f, Mathf.Abs(wz) - config.siteHalfDepth - 6f);
                    float dist = Mathf.Sqrt(edgeX * edgeX + edgeZ * edgeZ);
                    if (dist <= 0.01f)
                    {
                        h[z, x] = 0f;
                    }
                    else
                    {
                        float t = Mathf.Clamp01(dist / 64f);
                        float ridge = Mathf.Abs(Mathf.Sin(wx * 0.038f) * Mathf.Cos(wz * 0.033f)) * 0.55f + 0.16f;
                        h[z, x] = t * t * ridge;
                    }
                }
            }
            td.SetHeights(0, 0, h);

            GameObject terrainGo = Terrain.CreateTerrainGameObject(td);
            terrainGo.name = "DesertGravelTerrain";
            terrainGo.transform.SetParent(parent, false);
            terrainGo.transform.position = new Vector3(-size * 0.5f, -0.05f, -size * 0.5f);
            terrainGo.GetComponent<Terrain>().materialTemplate = _matDesert;
            MarkStatic(terrainGo, occluder: false, contributeGi: true);

            GameObject compactedPad = CreateBox(
                parent,
                "CompactedGravelSitePad",
                new Vector3(0f, -0.02f, 0f),
                new Vector3(config.siteHalfWidth * 2f, 0.04f, config.siteHalfDepth * 2f),
                _matDesert);
            MarkStatic(compactedPad, occluder: false, contributeGi: true);
        }

        private void BuildRoadsAndCableRoutes(Transform parent)
        {
            float totalLen = config.siteHalfWidth * 2f - 4f;
            const float segLen = 12f;
            int count = Mathf.CeilToInt(totalLen / segLen);
            for (int i = 0; i < count; i++)
            {
                float x = -totalLen * 0.5f + segLen * 0.5f + i * segLen;
                if (roadCableTrenchPrefab != null)
                {
                    var seg = Instantiate(roadCableTrenchPrefab, new Vector3(x, 0f, 0f), Quaternion.Euler(0f, 90f, 0f), parent);
                    seg.name = $"MainServiceRoad_Seg_{i:00}";
                    MarkStatic(seg, occluder: false, contributeGi: true);
                }
                else
                {
                    var road = CreateBox(parent, $"MainServiceRoad_Seg_{i:00}", new Vector3(x, 0.02f, 0f), new Vector3(segLen, 0.04f, 6.0f), _matRoad);
                    var cableCover = CreateBox(parent, $"CableTrench_Seg_{i:00}", new Vector3(x, 0.03f, 3.6f), new Vector3(segLen, 0.06f, 0.9f), _matConcrete);
                    MarkStatic(road, occluder: false, contributeGi: true);
                    MarkStatic(cableCover, occluder: false, contributeGi: true);
                }
            }
            if (roadCableTrenchPrefab == null)
            {
                Diagnostics.Add("roadCableTrenchPrefab not assigned; using textured URP fallback road/trench geometry.");
            }
        }

        private void BuildPvBlocksAndBop(Transform pvRoot, Transform bopRoot)
        {
            float blockWidth = (config.tablesPerRow - 1) * config.tableSpacingX + 6.4f;
            float blockDepth = (config.rowsPerBlock - 1) * config.rowPitchZ + 3.6f;

            string[] labels = { "Block_A", "Block_B", "Block_C", "Block_D" };
            int idx = 0;

            for (int br = 0; br < config.blockRows; br++)
            {
                for (int bc = 0; bc < config.blockColumns; bc++)
                {
                    string label = idx < labels.Length ? labels[idx] : $"Block_{idx + 1}";
                    idx++;

                    float bx = (bc - (config.blockColumns - 1) * 0.5f) * (blockWidth + config.blockGapX) - 6f;
                    float bz = (br - (config.blockRows - 1) * 0.5f) * (blockDepth + config.blockGapZ);
                    Transform blockGo = CreateGroup(pvRoot, label);
                    blockGo.position = new Vector3(bx, 0f, bz);

                    for (int r = 0; r < config.rowsPerBlock; r++)
                    {
                        for (int c = 0; c < config.tablesPerRow; c++)
                        {
                            Vector3 lp = new Vector3(
                                (c - (config.tablesPerRow - 1) * 0.5f) * config.tableSpacingX,
                                0f,
                                (r - (config.rowsPerBlock - 1) * 0.5f) * config.rowPitchZ);
                            BuildPvTableWithLod(blockGo, $"{label}_R{r + 1}C{c + 1}", lp);
                        }
                    }

                    // Place Inverter Station + Electrical Cabinet on the road-facing edge of each block
                    float roadSign = bz >= 0f ? -1f : 1f;
                    Vector3 padPos = new Vector3(bx + blockWidth * 0.5f + 2.8f, 0f, bz + roadSign * (blockDepth * 0.5f - 2.6f));
                    BuildInverterStation(bopRoot, $"InverterStation_{label}", padPos);
                    BuildElectricalCabinet(bopRoot, $"CombinerCabinet_{label}", padPos + new Vector3(0f, 0f, roadSign * 3.1f));

                    // One pad-mounted MV transformer per block column (north-east corner)
                    if (br == 0)
                    {
                        BuildPadTransformer(bopRoot, $"PadTransformer_{bc + 1}", new Vector3(bx + blockWidth * 0.5f + 2.8f, 0f, 6.4f));
                    }
                }
            }
        }

        private void BuildPvTableWithLod(Transform parent, string name, Vector3 localPos)
        {
            var table = new GameObject(name);
            table.transform.SetParent(parent, false);
            table.transform.localPosition = localPos;

            GameObject lod0;
            GameObject lod1;

            if (pvTableLod0Prefab != null)
            {
                lod0 = Instantiate(pvTableLod0Prefab, table.transform, false);
                lod0.name = "LOD0";
            }
            else
            {
                lod0 = CreateFallbackPvTable(table.transform, "LOD0", detailed: true);
            }

            if (pvTableLod1Prefab != null)
            {
                lod1 = Instantiate(pvTableLod1Prefab, table.transform, false);
                lod1.name = "LOD1";
            }
            else
            {
                lod1 = CreateFallbackPvTable(table.transform, "LOD1", detailed: false);
            }

            MarkStatic(lod0, occluder: false, contributeGi: true);
            MarkStatic(lod1, occluder: false, contributeGi: true);

            EnsureBoxCollider(table, new Vector3(0f, 1.55f, 0f), new Vector3(6.2f, 2.9f, 3.2f));
            var pvInteract = table.AddComponent<EquipmentInteractable>();
            pvInteract.ConfigureAsDemoEquipment(
                id: $"PV_{name}",
                title: $"PV Tracker {name}",
                cat: EquipmentCategory.SolarPanel,
                desc: "Representative tilted photovoltaic module row (2x3 half-cut starter table, non-surveyed dimensions).",
                fictionalTelemetry: "Demo Output: ~2.8 kW DC  •  Tilt: 26°  •  Soiling: Low (Fictional)",
                range: 4.8f
            );

            var lodGroup = table.AddComponent<LODGroup>();
            lodGroup.SetLODs(new[]
            {
                new LOD(config.pvLod0ScreenHeight, lod0.GetComponentsInChildren<Renderer>()),
                new LOD(config.pvLod1ScreenHeight, lod1.GetComponentsInChildren<Renderer>())
            });
            lodGroup.RecalculateBounds();
        }

        private GameObject CreateFallbackPvTable(Transform parent, string name, bool detailed)
        {
            var g = new GameObject(name);
            g.transform.SetParent(parent, false);
            if (detailed)
            {
                CreateBox(g.transform, "PierL", new Vector3(-2.0f, 0.72f, 0f), new Vector3(0.16f, 1.44f, 0.16f), _matSteel);
                CreateBox(g.transform, "PierR", new Vector3(2.0f, 0.72f, 0f), new Vector3(0.16f, 1.44f, 0.16f), _matSteel);
                CreateBox(g.transform, "TorqueTube", new Vector3(0f, 1.46f, 0f), new Vector3(5.6f, 0.12f, 0.14f), _matSteel);
            }
            else
            {
                CreateBox(g.transform, "PierSimple", new Vector3(0f, 0.72f, 0f), new Vector3(0.24f, 1.44f, 0.24f), _matSteel);
            }

            var deck = new GameObject("PanelDeck");
            deck.transform.SetParent(g.transform, false);
            deck.transform.localPosition = new Vector3(0f, 1.56f, 0f);
            deck.transform.localRotation = Quaternion.Euler(26f, 0f, 0f);
            CreateBox(deck.transform, "Frame", Vector3.zero, new Vector3(6.2f, 0.08f, 3.2f), _matSteel);
            CreateBox(deck.transform, "PvCells", new Vector3(0f, 0.045f, 0f), new Vector3(6.0f, 0.03f, 3.0f), _matPv);
            return g;
        }

        private void BuildInverterStation(Transform parent, string name, Vector3 pos)
        {
            GameObject go = inverterStationPrefab != null
                ? Instantiate(inverterStationPrefab, pos, Quaternion.identity, parent)
                : CreateFallbackInverter(parent, pos);
            go.name = name;
            EnsureBoxCollider(go, new Vector3(0f, 1.4f, 0f), new Vector3(4.6f, 2.8f, 2.8f));
            var eq = go.AddComponent<EquipmentInteractable>();
            eq.ConfigureAsDemoEquipment(
                id: $"INV_{name}",
                title: name.Replace("_", " "),
                cat: EquipmentCategory.Inverter,
                desc: "Representative central inverter skid converting DC PV string output to AC.",
                fictionalTelemetry: "Demo AC Output: 480 kW  •  Temp: 41°C  •  PF: 0.99 (Fictional)",
                range: 4.5f
            );
            MarkStatic(go, occluder: true, contributeGi: true);
        }

        private GameObject CreateFallbackInverter(Transform parent, Vector3 pos)
        {
            var g = new GameObject("InverterFallback");
            g.transform.SetParent(parent, false);
            g.transform.position = pos;
            CreateBox(g.transform, "ConcretePad", new Vector3(0f, 0.15f, 0f), new Vector3(4.6f, 0.30f, 2.8f), _matConcrete);
            CreateBox(g.transform, "Enclosure", new Vector3(0f, 1.45f, 0f), new Vector3(3.8f, 2.3f, 2.2f), _matInverterBody);
            CreateBox(g.transform, "SafetyStripe", new Vector3(0f, 0.55f, 1.11f), new Vector3(3.82f, 0.16f, 0.04f), _matSafetyYellow);
            return g;
        }

        private void BuildPadTransformer(Transform parent, string name, Vector3 pos)
        {
            GameObject go = padTransformerPrefab != null
                ? Instantiate(padTransformerPrefab, pos, Quaternion.identity, parent)
                : CreateFallbackTransformer(parent, pos);
            go.name = name;
            EnsureBoxCollider(go, new Vector3(0f, 1.25f, 0f), new Vector3(3.2f, 2.5f, 2.6f));
            var eq = go.AddComponent<EquipmentInteractable>();
            eq.ConfigureAsDemoEquipment(
                id: $"TR_{name}",
                title: name.Replace("_", " "),
                cat: EquipmentCategory.Transformer,
                desc: "Representative pad-mounted step-up MV transformer (demo data only).",
                fictionalTelemetry: "Demo Load: 68%  •  Oil Temp: 54°C  •  Tap: Nominal (Fictional)",
                range: 4.4f
            );
            MarkStatic(go, occluder: true, contributeGi: true);
        }

        private GameObject CreateFallbackTransformer(Transform parent, Vector3 pos)
        {
            var g = new GameObject("TransformerFallback");
            g.transform.SetParent(parent, false);
            g.transform.position = pos;
            CreateBox(g.transform, "Pad", new Vector3(0f, 0.12f, 0f), new Vector3(3.2f, 0.24f, 2.6f), _matConcrete);
            CreateBox(g.transform, "OilTank", new Vector3(0f, 1.05f, 0f), new Vector3(2.2f, 1.65f, 1.45f), _matSteel);
            CreateBox(g.transform, "BushingA", new Vector3(-0.6f, 2.15f, 0f), new Vector3(0.22f, 0.55f, 0.22f), _matInverterBody);
            CreateBox(g.transform, "BushingB", new Vector3(0f, 2.15f, 0f), new Vector3(0.22f, 0.55f, 0.22f), _matInverterBody);
            CreateBox(g.transform, "BushingC", new Vector3(0.6f, 2.15f, 0f), new Vector3(0.22f, 0.55f, 0.22f), _matInverterBody);
            return g;
        }

        private void BuildElectricalCabinet(Transform parent, string name, Vector3 pos)
        {
            GameObject go = electricalCabinetPrefab != null
                ? Instantiate(electricalCabinetPrefab, pos, Quaternion.identity, parent)
                : CreateFallbackCabinet(parent, pos);
            go.name = name;
            EnsureBoxCollider(go, new Vector3(0f, 1.0f, 0f), new Vector3(1.4f, 2.0f, 0.9f));
            var eq = go.AddComponent<EquipmentInteractable>();
            eq.ConfigureAsDemoEquipment(
                id: $"CAB_{name}",
                title: name.Replace("_", " "),
                cat: EquipmentCategory.ElectricalCabinet,
                desc: "Representative LV combiner and protection cabinet (fictional values).",
                fictionalTelemetry: "Demo Bus: 400 V AC  •  Breakers: Closed  •  Alarm: None (Fictional)",
                range: 3.8f
            );
            MarkStatic(go, occluder: false, contributeGi: true);
        }

        private GameObject CreateFallbackCabinet(Transform parent, Vector3 pos)
        {
            var g = new GameObject("CabinetFallback");
            g.transform.SetParent(parent, false);
            g.transform.position = pos;
            CreateBox(g.transform, "Plinth", new Vector3(0f, 0.08f, 0f), new Vector3(1.4f, 0.16f, 0.9f), _matConcrete);
            CreateBox(g.transform, "Body", new Vector3(0f, 1.08f, 0f), new Vector3(1.1f, 1.85f, 0.65f), _matInverterBody);
            return g;
        }

        private void BuildControlBuilding(Transform parent)
        {
            GameObject go;
            if (controlBuildingPrefab != null)
            {
                go = Instantiate(controlBuildingPrefab, config.controlBuildingPosition, Quaternion.Euler(0f, -90f, 0f), parent);
            }
            else
            {
                go = new GameObject("OMControlBuildingFallback");
                go.transform.SetParent(parent, false);
                go.transform.position = config.controlBuildingPosition;
                go.transform.rotation = Quaternion.Euler(0f, -90f, 0f);
                CreateBox(go.transform, "Foundation", new Vector3(0f, 0.18f, 0f), new Vector3(16f, 0.36f, 10.4f), _matConcrete);
                CreateBox(go.transform, "MainShell", new Vector3(0f, 3.0f, 0f), new Vector3(15f, 5.4f, 9.5f), _matCladding);
                CreateBox(go.transform, "Parapet", new Vector3(0f, 5.8f, 0f), new Vector3(15.6f, 0.45f, 10.1f), _matSteel);
                CreateBox(go.transform, "RollUpBay", new Vector3(-3.6f, 2.0f, 4.8f), new Vector3(3.6f, 3.6f, 0.14f), _matSteel);
            }
            go.name = "OM_ControlBuilding";
            MarkStatic(go, occluder: true, contributeGi: true);
        }

        private void BuildPerimeterFence(Transform parent)
        {
            float hx = config.siteHalfWidth;
            float hz = config.siteHalfDepth;
            float seg = config.fenceSegmentLength;

            BuildFenceRun(parent, new Vector3(-hx, 0f, -hz), new Vector3(hx, 0f, -hz), seg, "South");
            BuildFenceRun(parent, new Vector3(-hx, 0f, hz), new Vector3(hx, 0f, hz), seg, "North");
            BuildFenceRun(parent, new Vector3(-hx, 0f, -hz), new Vector3(-hx, 0f, hz), seg, "West");
            BuildFenceRun(parent, new Vector3(hx, 0f, -hz), new Vector3(hx, 0f, hz), seg, "East");
        }

        private void BuildFenceRun(Transform parent, Vector3 start, Vector3 end, float segLen, string label)
        {
            Vector3 delta = end - start;
            float len = delta.magnitude;
            int count = Mathf.Max(1, Mathf.RoundToInt(len / segLen));
            Quaternion rot = Quaternion.LookRotation(Vector3.Cross(Vector3.up, delta.normalized));

            for (int i = 0; i < count; i++)
            {
                float t = (i + 0.5f) / count;
                Vector3 pos = Vector3.Lerp(start, end, t);
                GameObject go;
                if (fenceSegmentPrefab != null)
                {
                    go = Instantiate(fenceSegmentPrefab, pos, rot, parent);
                }
                else
                {
                    go = new GameObject("FenceFallback");
                    go.transform.SetParent(parent, false);
                    go.transform.SetPositionAndRotation(pos, rot);
                    CreateBox(go.transform, "Post", new Vector3(-segLen * 0.48f, 1.15f, 0f), new Vector3(0.08f, 2.3f, 0.08f), _matSteel);
                    CreateBox(go.transform, "TopRail", new Vector3(0f, 2.15f, 0f), new Vector3(segLen, 0.06f, 0.06f), _matSteel);
                }
                go.name = $"Fence_{label}_{i:00}";
                MarkStatic(go, occluder: false, contributeGi: false);
            }
        }

        private void BuildStaticProxies(Transform vehiclesRoot, Transform charsRoot)
        {
            // Explicit static unrigged PROXIES pending production rigged assets.
            GameObject vehicle;
            if (serviceVehicleProxyPrefab != null)
            {
                vehicle = Instantiate(serviceVehicleProxyPrefab, config.serviceVehicleProxyPosition, Quaternion.Euler(0f, config.serviceVehicleYaw, 0f), vehiclesRoot);
            }
            else
            {
                vehicle = new GameObject("VehicleFallback");
                vehicle.transform.SetParent(vehiclesRoot, false);
                vehicle.transform.SetPositionAndRotation(config.serviceVehicleProxyPosition, Quaternion.Euler(0f, config.serviceVehicleYaw, 0f));
                CreateBox(vehicle.transform, "Body", new Vector3(0f, 0.85f, 0f), new Vector3(1.85f, 0.85f, 4.7f), _matVehicleWhite);
                CreateBox(vehicle.transform, "Cab", new Vector3(0f, 1.5f, 0.5f), new Vector3(1.75f, 0.7f, 1.9f), _matVehicleWhite);
                CreateBox(vehicle.transform, "WheelsFront", new Vector3(0f, 0.36f, 1.4f), new Vector3(1.92f, 0.72f, 0.72f), _matRubber);
                CreateBox(vehicle.transform, "WheelsRear", new Vector3(0f, 0.36f, -1.4f), new Vector3(1.92f, 0.72f, 0.72f), _matRubber);
            }
            vehicle.name = "ServiceVehicle_STATIC_PROXY";
            ServiceVehicleGo = vehicle;
            var vCol = EnsureBoxCollider(vehicle, new Vector3(0f, 0.95f, 0f), new Vector3(2.0f, 1.85f, 4.9f));
            vCol.isTrigger = false;
            var vehicleCtrl = vehicle.AddComponent<ServiceVehicleController>();
            vehicleCtrl.siteHalfWidth = config.siteHalfWidth - 3f;
            vehicleCtrl.siteHalfDepth = config.siteHalfDepth - 3f;

            GameObject engineer;
            if (hseEngineerProxyPrefab != null)
            {
                engineer = Instantiate(hseEngineerProxyPrefab, config.hseEngineerProxyPosition, Quaternion.Euler(0f, config.hseEngineerYaw, 0f), charsRoot);
            }
            else
            {
                engineer = new GameObject("HseEngineerFallback");
                engineer.transform.SetParent(charsRoot, false);
                engineer.transform.SetPositionAndRotation(config.hseEngineerProxyPosition, Quaternion.Euler(0f, config.hseEngineerYaw, 0f));
                CreateBox(engineer.transform, "TorsoVest", new Vector3(0f, 1.15f, 0f), new Vector3(0.46f, 0.62f, 0.28f), _matHiVisOrange);
                CreateBox(engineer.transform, "Helmet", new Vector3(0f, 1.68f, 0f), new Vector3(0.28f, 0.16f, 0.30f), _matSafetyYellow);
            }
            engineer.name = "HseEngineer_STATIC_PROXY";
            HseEngineerGo = engineer;
            var cc = engineer.GetComponent<CharacterController>() ?? engineer.AddComponent<CharacterController>();
            cc.height = 1.78f;
            cc.radius = 0.32f;
            cc.center = new Vector3(0f, 0.89f, 0f);
            var motor = engineer.AddComponent<PlayerMotor>();
            motor.boundHalfWidth = config.siteHalfWidth - 2f;
            motor.boundHalfDepth = config.siteHalfDepth - 2f;
            var animDriver = engineer.AddComponent<CharacterAnimationDriver>();
            animDriver.humanoidAnimator = engineer.GetComponentInChildren<Animator>();

            Diagnostics.Add("Service vehicle and HSE engineer are static unrigged PROXIES pending rigged production assets.");
            Diagnostics.Add("Equipment interaction values are fictional demonstration snapshots (isFictionalDemoData=true).");
        }

        private static BoxCollider EnsureBoxCollider(GameObject go, Vector3 center, Vector3 size)
        {
            var col = go.GetComponent<BoxCollider>();
            if (col == null)
            {
                col = go.AddComponent<BoxCollider>();
                col.center = center;
                col.size = size;
            }
            return col;
        }

        private void ConfigureLightingAndAtmosphere(Transform parent)
        {
            var sunGo = new GameObject("SunDirectionalLight");
            sunGo.transform.SetParent(parent, false);
            sunGo.transform.rotation = Quaternion.Euler(46f, -40f, 0f);
            SunLight = sunGo.AddComponent<Light>();
            SunLight.type = LightType.Directional;
            SunLight.intensity = 1.60f;
            SunLight.color = new Color(1.0f, 0.955f, 0.875f);
            SunLight.shadows = LightShadows.Soft;
            SunLight.shadowStrength = 0.84f;
            SunLight.shadowBias = 0.04f;
            SunLight.shadowNormalBias = 0.35f;
            SunLight.shadowResolution = LightShadowResolution.Medium;

            // Box-projected local ReflectionProbe for solar yard PV glass & painted steel (enabled tier >= 5)
            var probeGo = new GameObject("YardReflectionProbe");
            probeGo.transform.SetParent(parent, false);
            probeGo.transform.position = new Vector3(0f, 6.5f, 0f);
            YardReflectionProbe = probeGo.AddComponent<ReflectionProbe>();
            YardReflectionProbe.mode = ReflectionProbeMode.Baked;
            YardReflectionProbe.size = new Vector3(config.siteHalfWidth * 2f, 22f, config.siteHalfDepth * 2f);
            YardReflectionProbe.boxProjection = true;
            YardReflectionProbe.resolution = 128;
            YardReflectionProbe.intensity = 0.85f;

            // Global URP post-processing volume (ACES tone mapping, exposure, subtle desert white balance)
            var volGo = new GameObject("GlobalPostProcessVolume");
            volGo.transform.SetParent(parent, false);
            PostProcessVolume = volGo.AddComponent<Volume>();
            PostProcessVolume.isGlobal = true;
            PostProcessVolume.priority = 0f;

            // Restrained wind-driven desert dust motes (capped particle budget, disabled below tier 4)
            var dustGo = new GameObject("DesertDustParticles");
            dustGo.transform.SetParent(parent, false);
            dustGo.transform.position = new Vector3(0f, 2.2f, 0f);
            DesertDustParticles = dustGo.AddComponent<ParticleSystem>();
            var main = DesertDustParticles.main;
            main.loop = true;
            main.maxParticles = 40;
            main.startLifetime = new ParticleSystem.MinMaxCurve(6f, 11f);
            main.startSpeed = new ParticleSystem.MinMaxCurve(0.8f, 2.2f);
            main.startSize = new ParticleSystem.MinMaxCurve(0.14f, 0.34f);
            main.startColor = new Color(0.84f, 0.74f, 0.58f, 0.14f);
            var shape = DesertDustParticles.shape;
            shape.shapeType = ParticleSystemShapeType.Box;
            shape.scale = new Vector3(config.siteHalfWidth * 1.4f, 4.5f, config.siteHalfDepth * 1.4f);
            var vel = DesertDustParticles.velocityOverLifetime;
            vel.enabled = true;
            vel.x = new ParticleSystem.MinMaxCurve(1.4f);
            vel.z = new ParticleSystem.MinMaxCurve(0.6f);
            var emission = DesertDustParticles.emission;
            emission.rateOverTime = 4.5f;

            RenderSettings.ambientMode = AmbientMode.Trilight;
            RenderSettings.ambientSkyColor = new Color(0.50f, 0.67f, 0.88f);
            RenderSettings.ambientEquatorColor = new Color(0.69f, 0.61f, 0.50f);
            RenderSettings.ambientGroundColor = new Color(0.31f, 0.26f, 0.20f);
            RenderSettings.fog = true;
            RenderSettings.fogMode = FogMode.Linear;
            RenderSettings.fogColor = new Color(0.79f, 0.83f, 0.87f);
            RenderSettings.fogStartDistance = 68f;
            RenderSettings.fogEndDistance = 225f;

            QualitySettings.shadowDistance = config.mobileShadowDistance;
        }

        private static Transform CreateGroup(Transform parent, string name)
        {
            var g = new GameObject(name);
            g.transform.SetParent(parent, false);
            return g.transform;
        }

        private static GameObject CreateBox(Transform parent, string name, Vector3 localPos, Vector3 scale, Material mat)
        {
            var go = GameObject.CreatePrimitive(PrimitiveType.Cube);
            go.name = name;
            go.transform.SetParent(parent, false);
            go.transform.localPosition = localPos;
            go.transform.localScale = scale;
            go.GetComponent<Renderer>().sharedMaterial = mat;
            return go;
        }

        private static void MarkStatic(GameObject go, bool occluder, bool contributeGi)
        {
#if UNITY_EDITOR
            var flags = UnityEditor.StaticEditorFlags.BatchingStatic | UnityEditor.StaticEditorFlags.ReflectionProbeStatic;
            if (occluder) flags |= UnityEditor.StaticEditorFlags.OccluderStatic | UnityEditor.StaticEditorFlags.OccludeeStatic;
            else flags |= UnityEditor.StaticEditorFlags.OccludeeStatic;
            if (contributeGi) flags |= UnityEditor.StaticEditorFlags.ContributeGI;

            foreach (Transform t in go.GetComponentsInChildren<Transform>(true))
            {
                UnityEditor.GameObjectUtility.SetStaticEditorFlags(t.gameObject, flags);
            }
#endif
        }
    }
}
