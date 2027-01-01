#if UNITY_EDITOR
using UnityEditor;
using UnityEngine;

namespace Chadormalu.Editor
{
    /// <summary>
    /// Enforces mobile-first texture import settings for the Chadormalu solar plant PBR assets:
    /// - sRGB albedo maps, linear metallic/roughness packed maps, linear normal maps.
    /// - ASTC 4x4 for hero PV/road textures, ASTC 6x6 for secondary industrial textures.
    /// - Mipmaps and capped max sizes to protect Android VRAM budgets.
    /// </summary>
    public sealed class SolarPlantAssetPostprocessor : AssetPostprocessor
    {
        private const string TexturesRoot = "Assets/_Chadormalu/Art/Textures/";

        private void OnPreprocessTexture()
        {
            if (!assetPath.StartsWith(TexturesRoot)) return;

            var importer = (TextureImporter)assetImporter;
            bool isAlbedo = assetPath.EndsWith("_albedo.png");
            bool isNormal = assetPath.EndsWith("_normal.png");
            bool isMr = assetPath.EndsWith("_mr.png");
            bool isHero = assetPath.Contains("tex_solar_pv_") || assetPath.Contains("tex_asphalt_road_");

            importer.textureType = isNormal ? TextureImporterType.NormalMap : TextureImporterType.Default;
            importer.sRGBTexture = isAlbedo;
            importer.mipmapEnabled = true;
            importer.mipMapsPreserveCoverage = false;
            importer.anisoLevel = isHero ? 4 : 2;
            importer.wrapMode = TextureWrapMode.Repeat;
            importer.filterMode = FilterMode.Trilinear;

            int maxSize = assetPath.Contains("tex_galvanized_steel_") ? 256 : (isHero ? 1024 : 512);
            importer.maxTextureSize = maxSize;

            if (isMr)
            {
                importer.alphaSource = TextureImporterAlphaSource.None;
            }

            var androidSettings = importer.GetPlatformTextureSettings("Android");
            androidSettings.overridden = true;
            androidSettings.maxTextureSize = maxSize;
            androidSettings.format = isHero
                ? TextureImporterFormat.ASTC_4x4
                : TextureImporterFormat.ASTC_6x6;
            androidSettings.compressionQuality = (int)TextureCompressionQuality.Normal;
            importer.SetPlatformTextureSettings(androidSettings);
        }
    }
}
#endif
