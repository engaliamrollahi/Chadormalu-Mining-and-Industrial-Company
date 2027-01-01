using UnityEngine;
using UnityEngine.Rendering;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Constructs the genuine real-time 3D proof-of-concept scene using Unity Terrain,
    /// directional sunlight with soft shadows, URP Lit materials, 6 solar-panel structures,
    /// 1 industrial turbine/control building, and a controllable engineer character.
    /// </summary>
    public class PocSceneBuilder : MonoBehaviour
    {
        public Light SunLight { get; private set; }
        public PocPlayerController Player { get; private set; }
        public PocThirdPersonCamera ThirdPersonCamera { get; private set; }

        public void BuildIfNeeded()
        {
            if (GameObject.Find("ChadormaluPocRoot") != null) return;

            var root = new GameObject("ChadormaluPocRoot");
            Shader litShader = Shader.Find("Universal Render Pipeline/Lit") ?? Shader.Find("Standard");

            Material desertMat = CreateMat(litShader, new Color(0.76f, 0.64f, 0.48f), 0.0f, 0.12f);
            Material padMat = CreateMat(litShader, new Color(0.46f, 0.48f, 0.50f), 0.05f, 0.28f);
            Material steelMat = CreateMat(litShader, new Color(0.28f, 0.33f, 0.38f), 0.82f, 0.55f);
            Material wallMat = CreateMat(litShader, new Color(0.84f, 0.86f, 0.88f), 0.12f, 0.35f);
            Material accentBlueMat = CreateMat(litShader, new Color(0.05f, 0.36f, 0.62f), 0.45f, 0.68f);
            Material pvGlassMat = CreateMat(litShader, new Color(0.04f, 0.12f, 0.26f), 0.35f, 0.88f);
            Material vestMat = CreateMat(litShader, new Color(0.96f, 0.48f, 0.06f), 0.0f, 0.30f);
            Material helmetMat = CreateMat(litShader, new Color(0.98f, 0.80f, 0.10f), 0.15f, 0.65f);
            Material trouserMat = CreateMat(litShader, new Color(0.14f, 0.21f, 0.32f), 0.0f, 0.20f);
            Material skinMat = CreateMat(litShader, new Color(0.86f, 0.68f, 0.54f), 0.0f, 0.25f);

            // 1. Real Unity Terrain heightfield + surrounding desert ridges
            BuildTerrain(root.transform, desertMat);

            // 2. Industrial concrete ground plane pad
            GameObject pad = GameObject.CreatePrimitive(PrimitiveType.Cube);
            pad.name = "IndustrialGroundPad";
            pad.transform.SetParent(root.transform, false);
            pad.transform.position = new Vector3(0f, -0.05f, 0f);
            pad.transform.localScale = new Vector3(58f, 0.1f, 48f);
            pad.GetComponent<Renderer>().sharedMaterial = padMat;

            // 3. Six correctly scaled tilted solar-panel structures (2 rows x 3 columns)
            for (int row = 0; row < 2; row++)
            {
                for (int col = 0; col < 3; col++)
                {
                    Vector3 pos = new Vector3(-16f + col * 8.5f, 0f, -9f + row * 7.0f);
                    BuildSolarPanelStructure(root.transform, $"SolarStructure_R{row + 1}C{col + 1}", pos, steelMat, pvGlassMat);
                }
            }

            // 4. One industrial building (turbine/control hall + roofline + roll-up bay + stack)
            BuildIndustrialBuilding(root.transform, new Vector3(14f, 0f, -6f), wallMat, steelMat, accentBlueMat);

            // 5. Directional sunlight + real-time soft shadows
            GameObject sunGo = GameObject.Find("Directional Light") ?? new GameObject("Directional Light");
            sunGo.transform.SetParent(root.transform, false);
            sunGo.transform.rotation = Quaternion.Euler(46f, -38f, 0f);
            SunLight = sunGo.GetComponent<Light>() ?? sunGo.AddComponent<Light>();
            SunLight.type = LightType.Directional;
            SunLight.intensity = 1.45f;
            SunLight.color = new Color(1.0f, 0.96f, 0.88f);
            SunLight.shadows = LightShadows.Soft;
            SunLight.shadowStrength = 0.85f;
            SunLight.shadowResolution = LightShadowResolution.High;

            RenderSettings.ambientMode = AmbientMode.Trilight;
            RenderSettings.ambientSkyColor = new Color(0.54f, 0.68f, 0.86f);
            RenderSettings.ambientEquatorColor = new Color(0.66f, 0.60f, 0.52f);
            RenderSettings.ambientGroundColor = new Color(0.32f, 0.27f, 0.21f);
            RenderSettings.fog = true;
            RenderSettings.fogMode = FogMode.Linear;
            RenderSettings.fogColor = new Color(0.76f, 0.82f, 0.88f);
            RenderSettings.fogStartDistance = 42f;
            RenderSettings.fogEndDistance = 165f;

            // 6. Controllable engineer character
            Player = BuildPlayerCharacter(root.transform, new Vector3(-2f, 0.05f, 10f), vestMat, helmetMat, trouserMat, skinMat);

            // 7. Third-person follow camera
            GameObject camGo = Camera.main != null ? Camera.main.gameObject : new GameObject("Main Camera");
            camGo.tag = "MainCamera";
            if (camGo.GetComponent<Camera>() == null) camGo.AddComponent<Camera>();
            if (camGo.GetComponent<AudioListener>() == null) camGo.AddComponent<AudioListener>();
            ThirdPersonCamera = camGo.GetComponent<PocThirdPersonCamera>() ?? camGo.AddComponent<PocThirdPersonCamera>();
            ThirdPersonCamera.target = Player.transform;
            Player.Initialize(camGo.transform);
        }

        private void BuildTerrain(Transform parent, Material mat)
        {
            const int res = 65;
            TerrainData data = new TerrainData
            {
                heightmapResolution = res,
                size = new Vector3(240f, 22f, 240f)
            };

            float[,] heights = new float[res, res];
            for (int z = 0; z < res; z++)
            {
                for (int x = 0; x < res; x++)
                {
                    float wx = (x / (float)(res - 1) - 0.5f) * 240f;
                    float wz = (z / (float)(res - 1) - 0.5f) * 240f;
                    float d = Mathf.Sqrt(wx * wx + wz * wz);
                    if (d < 46f)
                    {
                        heights[z, x] = 0f;
                    }
                    else
                    {
                        float t = Mathf.Clamp01((d - 46f) / 70f);
                        float ridge = Mathf.Abs(Mathf.Sin(wx * 0.045f) * Mathf.Cos(wz * 0.038f)) * 0.55f + 0.18f;
                        heights[z, x] = t * t * ridge;
                    }
                }
            }
            data.SetHeights(0, 0, heights);

            GameObject terrainGo = Terrain.CreateTerrainGameObject(data);
            terrainGo.name = "DesertTerrain";
            terrainGo.transform.SetParent(parent, false);
            terrainGo.transform.position = new Vector3(-120f, -0.12f, -120f);
            Terrain tComp = terrainGo.GetComponent<Terrain>();
            tComp.materialTemplate = mat;
        }

        private void BuildSolarPanelStructure(Transform parent, string name, Vector3 pos, Material steel, Material glass)
        {
            GameObject group = new GameObject(name);
            group.transform.SetParent(parent, false);
            group.transform.position = pos;

            // Concrete piers & steel legs
            CreatePart(group.transform, PrimitiveType.Cylinder, "PierLeft", new Vector3(-2.1f, 0.9f, 0f), new Vector3(0.18f, 0.9f, 0.18f), Quaternion.identity, steel);
            CreatePart(group.transform, PrimitiveType.Cylinder, "PierRight", new Vector3(2.1f, 0.9f, 0f), new Vector3(0.18f, 0.9f, 0.18f), Quaternion.identity, steel);
            CreatePart(group.transform, PrimitiveType.Cube, "TorqueTube", new Vector3(0f, 1.85f, 0f), new Vector3(5.6f, 0.14f, 0.16f), Quaternion.identity, steel);

            // Tilted anodized frame + photovoltaic glass array (26 deg facing south/+Z)
            Quaternion tilt = Quaternion.Euler(26f, 0f, 0f);
            GameObject panelRig = new GameObject("PanelArray");
            panelRig.transform.SetParent(group.transform, false);
            panelRig.transform.localPosition = new Vector3(0f, 2.02f, 0f);
            panelRig.transform.localRotation = tilt;

            CreatePart(panelRig.transform, PrimitiveType.Cube, "Frame", Vector3.zero, new Vector3(6.2f, 0.08f, 3.3f), Quaternion.identity, steel);
            CreatePart(panelRig.transform, PrimitiveType.Cube, "PvCells", new Vector3(0f, 0.05f, 0f), new Vector3(6.0f, 0.04f, 3.1f), Quaternion.identity, glass);
        }

        private void BuildIndustrialBuilding(Transform parent, Vector3 pos, Material wall, Material steel, Material accent)
        {
            GameObject b = new GameObject("IndustrialControlHall");
            b.transform.SetParent(parent, false);
            b.transform.position = pos;

            CreatePart(b.transform, PrimitiveType.Cube, "MainHall", new Vector3(0f, 4.5f, 0f), new Vector3(16f, 9f, 12f), Quaternion.identity, wall);
            CreatePart(b.transform, PrimitiveType.Cube, "RoofFascia", new Vector3(0f, 9.25f, 0f), new Vector3(16.8f, 0.55f, 12.8f), Quaternion.identity, accent);
            CreatePart(b.transform, PrimitiveType.Cube, "RollUpDoor", new Vector3(-3.8f, 2.1f, 6.08f), new Vector3(4.2f, 4.2f, 0.16f), Quaternion.identity, steel);
            CreatePart(b.transform, PrimitiveType.Cube, "ControlBayWindow", new Vector3(3.6f, 5.4f, 6.08f), new Vector3(5.8f, 2.0f, 0.14f), Quaternion.identity, accent);
            CreatePart(b.transform, PrimitiveType.Cylinder, "ExhaustStack", new Vector3(5.8f, 11.5f, -3.5f), new Vector3(1.1f, 6.2f, 1.1f), Quaternion.identity, steel);

            for (int i = -1; i <= 1; i++)
            {
                CreatePart(b.transform, PrimitiveType.Cube, $"Column_{i}", new Vector3(i * 6.8f, 4.5f, 6.1f), new Vector3(0.42f, 9f, 0.42f), Quaternion.identity, steel);
            }
        }

        private PocPlayerController BuildPlayerCharacter(
            Transform parent,
            Vector3 pos,
            Material vest,
            Material helmet,
            Material trouser,
            Material skin)
        {
            GameObject p = new GameObject("EngineerPlayer");
            p.transform.SetParent(parent, false);
            p.transform.position = pos;

            var cc = p.AddComponent<CharacterController>();
            cc.height = 1.82f;
            cc.radius = 0.34f;
            cc.center = new Vector3(0f, 0.91f, 0f);

            CreatePart(p.transform, PrimitiveType.Capsule, "TorsoVest", new Vector3(0f, 1.12f, 0f), new Vector3(0.50f, 0.42f, 0.32f), Quaternion.identity, vest, false);
            CreatePart(p.transform, PrimitiveType.Capsule, "LeftLeg", new Vector3(-0.14f, 0.44f, 0f), new Vector3(0.18f, 0.40f, 0.18f), Quaternion.identity, trouser, false);
            CreatePart(p.transform, PrimitiveType.Capsule, "RightLeg", new Vector3(0.14f, 0.44f, 0f), new Vector3(0.18f, 0.40f, 0.18f), Quaternion.identity, trouser, false);
            CreatePart(p.transform, PrimitiveType.Sphere, "Head", new Vector3(0f, 1.62f, 0f), new Vector3(0.26f, 0.28f, 0.26f), Quaternion.identity, skin, false);
            CreatePart(p.transform, PrimitiveType.Sphere, "SafetyHelmet", new Vector3(0f, 1.72f, 0f), new Vector3(0.32f, 0.18f, 0.34f), Quaternion.identity, helmet, false);

            return p.AddComponent<PocPlayerController>();
        }

        private GameObject CreatePart(
            Transform parent,
            PrimitiveType type,
            string name,
            Vector3 localPos,
            Vector3 localScale,
            Quaternion localRot,
            Material mat,
            bool keepCollider = true)
        {
            GameObject go = GameObject.CreatePrimitive(type);
            go.name = name;
            go.transform.SetParent(parent, false);
            go.transform.localPosition = localPos;
            go.transform.localScale = localScale;
            go.transform.localRotation = localRot;
            go.GetComponent<Renderer>().sharedMaterial = mat;
            if (!keepCollider)
            {
                var col = go.GetComponent<Collider>();
                if (col != null) Destroy(col);
            }
            return go;
        }

        private Material CreateMat(Shader shader, Color albedo, float metallic, float smoothness)
        {
            var m = new Material(shader);
            if (m.HasProperty("_BaseColor")) m.SetColor("_BaseColor", albedo);
            else m.color = albedo;
            if (m.HasProperty("_Metallic")) m.SetFloat("_Metallic", metallic);
            if (m.HasProperty("_Smoothness")) m.SetFloat("_Smoothness", smoothness);
            return m;
        }
    }
}
