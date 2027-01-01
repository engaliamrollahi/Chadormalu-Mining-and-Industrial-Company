using UnityEngine;
using UnityEngine.Rendering;

namespace Chadormalu.Environment
{
    /// <summary>
    /// Physically calibrated URP Lit material library for the Chadormalu solar-power-plant environment.
    /// Avoids uniform roughness, exaggerated mirror finishes, and blown-out dielectric albedos:
    /// - PV anti-reflective glass: low dielectric reflectance with crisp normal cell relief.
    /// - Desert gravel & soil: matte high-roughness (smoothness 0.08..0.14), macro/micro tiling break-up.
    /// - Concrete, asphalt, rubber: physically muted non-metal response.
    /// - Galvanized steel, anodized aluminum, painted electrical cabinets: distinct metallic/smoothness contrast.
    /// - Architectural glazing: transparent ONLY where genuinely needed (windows), never on solid shells.
    /// </summary>
    public sealed class SolarPlantMaterialLibrary
    {
        public Material DesertGravel { get; private set; }
        public Material CompactedSoil { get; private set; }
        public Material AsphaltRoad { get; private set; }
        public Material ConcretePad { get; private set; }
        public Material SolarPvGlass { get; private set; }
        public Material GalvanizedSteel { get; private set; }
        public Material PaintedMetalCladding { get; private set; }
        public Material ElectricalCabinetPaint { get; private set; }
        public Material SafetyYellowPaint { get; private set; }
        public Material VehicleFleetPaint { get; private set; }
        public Material VulcanizedRubber { get; private set; }
        public Material HighVisFabric { get; private set; }
        public Material SafetyHelmetPolymer { get; private set; }
        public Material ArchitecturalGlazing { get; private set; }

        public void Initialize(
            Texture2D solarPvAlbedo, Texture2D solarPvNormal,
            Texture2D desertAlbedo, Texture2D desertNormal,
            Texture2D asphaltAlbedo, Texture2D asphaltNormal,
            Texture2D concreteAlbedo, Texture2D concreteNormal,
            Texture2D claddingAlbedo, Texture2D claddingNormal,
            Texture2D steelAlbedo, Texture2D steelNormal)
        {
            Shader lit = Shader.Find("Universal Render Pipeline/Lit") ?? Shader.Find("Standard");

            DesertGravel = BuildLit(lit, "Mat_DesertGravel_PBR", new Color(0.84f, 0.78f, 0.68f), 0.0f, 0.09f, desertAlbedo, desertNormal, 0.85f, new Vector2(22f, 22f), false);
            CompactedSoil = BuildLit(lit, "Mat_CompactedSoil_PBR", new Color(0.76f, 0.68f, 0.56f), 0.0f, 0.13f, desertAlbedo, desertNormal, 0.65f, new Vector2(13f, 13f), false);
            AsphaltRoad = BuildLit(lit, "Mat_AsphaltRoad_PBR", new Color(0.92f, 0.91f, 0.89f), 0.0f, 0.21f, asphaltAlbedo, asphaltNormal, 0.72f, new Vector2(1f, 2f), false);
            ConcretePad = BuildLit(lit, "Mat_ConcretePad_PBR", new Color(0.86f, 0.85f, 0.82f), 0.0f, 0.20f, concreteAlbedo, concreteNormal, 0.70f, new Vector2(4f, 4f), false);

            // Monocrystalline PV module with anti-reflective glass coating (not a chrome mirror)
            SolarPvGlass = BuildLit(lit, "Mat_SolarPvGlass_PBR", new Color(0.95f, 0.97f, 1.0f), 0.22f, 0.79f, solarPvAlbedo, solarPvNormal, 0.62f, new Vector2(3f, 2f), false);

            // Distinct metal vs powder-coat industrial finishes
            GalvanizedSteel = BuildLit(lit, "Mat_GalvanizedSteel_PBR", new Color(0.72f, 0.75f, 0.78f), 0.80f, 0.46f, steelAlbedo, steelNormal, 0.45f, new Vector2(1f, 1f), false);
            PaintedMetalCladding = BuildLit(lit, "Mat_PaintedCladding_PBR", new Color(0.82f, 0.84f, 0.86f), 0.18f, 0.42f, claddingAlbedo, claddingNormal, 0.55f, new Vector2(3f, 2f), false);
            ElectricalCabinetPaint = BuildLit(lit, "Mat_CabinetPowderCoat_PBR", new Color(0.68f, 0.72f, 0.74f), 0.12f, 0.44f, null, null, 0f, Vector2.one, false);
            SafetyYellowPaint = BuildLit(lit, "Mat_SafetyYellow_PBR", new Color(0.88f, 0.67f, 0.10f), 0.06f, 0.48f, null, null, 0f, Vector2.one, false);

            // Vehicle fleet paint, vulcanized tire rubber, matte HSE clothing & polymer helmet
            VehicleFleetPaint = BuildLit(lit, "Mat_VehicleFleetWhite_PBR", new Color(0.87f, 0.88f, 0.89f), 0.14f, 0.68f, null, null, 0f, Vector2.one, false);
            VulcanizedRubber = BuildLit(lit, "Mat_Rubber_PBR", new Color(0.10f, 0.10f, 0.11f), 0.0f, 0.17f, null, null, 0f, Vector2.one, false);
            HighVisFabric = BuildLit(lit, "Mat_HighVisFabric_PBR", new Color(0.86f, 0.39f, 0.05f), 0.0f, 0.12f, null, null, 0f, Vector2.one, false);
            SafetyHelmetPolymer = BuildLit(lit, "Mat_HelmetPolymer_PBR", new Color(0.90f, 0.72f, 0.09f), 0.02f, 0.58f, null, null, 0f, Vector2.one, false);

            // Transparent surface strictly reserved for building/control glazing
            ArchitecturalGlazing = BuildLit(lit, "Mat_ArchitecturalGlazing_PBR", new Color(0.18f, 0.28f, 0.36f, 0.46f), 0.10f, 0.88f, null, null, 0f, Vector2.one, true);
        }

        private static Material BuildLit(
            Shader shader,
            string name,
            Color baseColor,
            float metallic,
            float smoothness,
            Texture2D albedo,
            Texture2D normal,
            float normalScale,
            Vector2 tiling,
            bool transparent)
        {
            var m = new Material(shader) { name = name, enableInstancing = !transparent };
            if (m.HasProperty("_BaseColor")) m.SetColor("_BaseColor", baseColor);
            else m.color = baseColor;
            if (m.HasProperty("_Metallic")) m.SetFloat("_Metallic", metallic);
            if (m.HasProperty("_Smoothness")) m.SetFloat("_Smoothness", smoothness);
            if (m.HasProperty("_EnvironmentReflections")) m.SetFloat("_EnvironmentReflections", 1f);

            if (albedo != null)
            {
                if (m.HasProperty("_BaseMap"))
                {
                    m.SetTexture("_BaseMap", albedo);
                    m.SetTextureScale("_BaseMap", tiling);
                }
                else
                {
                    m.mainTexture = albedo;
                    m.mainTextureScale = tiling;
                }
            }

            if (normal != null && m.HasProperty("_BumpMap"))
            {
                m.SetTexture("_BumpMap", normal);
                m.SetTextureScale("_BumpMap", tiling);
                if (m.HasProperty("_BumpScale")) m.SetFloat("_BumpScale", normalScale);
                m.EnableKeyword("_NORMALMAP");
            }

            if (transparent)
            {
                if (m.HasProperty("_Surface")) m.SetFloat("_Surface", 1f); // Transparent
                if (m.HasProperty("_ZWrite")) m.SetFloat("_ZWrite", 0f);
                m.SetInt("_SrcBlend", (int)BlendMode.SrcAlpha);
                m.SetInt("_DstBlend", (int)BlendMode.OneMinusSrcAlpha);
                m.renderQueue = (int)RenderQueue.Transparent;
                m.EnableKeyword("_SURFACE_TYPE_TRANSPARENT");
            }

            return m;
        }
    }
}
