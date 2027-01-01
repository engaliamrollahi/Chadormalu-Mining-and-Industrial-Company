using System;
using UnityEngine;

namespace Chadormalu.Graphics
{
    public enum UnityAntiAliasingMode
    {
        None = 0,
        Fxaa = 1,
        SmaaMedium = 2,
        SmaaHigh = 3
    }

    public enum UnityReflectionMode
    {
        SkyAmbientOnly = 0,
        BakedProbe128Ldr = 1,
        BakedProbe128Hdr = 2,
        BakedProbe256Hdr = 3
    }

    public enum UnityShadowMode
    {
        None = 0,
        Hard = 1,
        Soft = 2
    }

    /// <summary>
    /// Immutable specification for one of Chadormalu's exactly 10 monotonically ordered
    /// Unity URP graphics quality presets (Tier 1 = Very Low .. Tier 10 = Maximum).
    /// Mirrors Android's GraphicsQualityLevel & GraphicsPresetCatalog 1:1.
    /// </summary>
    [Serializable]
    public sealed class UnityGraphicsPreset
    {
        public readonly int TierIndex;              // 1..10
        public readonly string Key;                 // Matches Android enum name (e.g. "VERY_LOW")
        public readonly string TitleEn;
        public readonly string TitleFa;
        public readonly float RenderScale;          // 0.55 .. 1.00
        public readonly int TextureMipmapLimit;     // 2 (quarter), 1 (half), 0 (full)
        public readonly int TextureMaxSize;         // Logical max size hint 128..512
        public readonly int AnisotropyLevel;        // 1..16
        public readonly bool ShadowsEnabled;
        public readonly UnityShadowMode ShadowMode;
        public readonly int ShadowResolution;       // 0, 512, 1024, 2048, 4096
        public readonly float ShadowDistance;       // 0..125 m (bounded for mobile shadow texel density)
        public readonly int ShadowCascades;         // 1, 2, 4
        public readonly UnityAntiAliasingMode AntiAliasing;
        public readonly bool AmbientOcclusionRequested; // Optional SSAO flag (only enabled when URP feature present & budget safe)
        public readonly UnityReflectionMode ReflectionMode;
        public readonly float LodBias;              // 0.55 .. 1.70
        public readonly float DrawDistance;         // Camera far clip plane 130..420 m
        public readonly bool FogEnabled;
        public readonly float FogStart;
        public readonly float FogEnd;
        public readonly bool PostProcessEnabled;
        public readonly bool HdrEnabled;
        public readonly bool AcesTonemappingEnabled;
        public readonly bool DustParticlesEnabled;
        public readonly int MaxDustParticles;       // 0..90
        public readonly int TargetFps;              // 30, 45, 60, 90, 120
        public readonly int MinRecommendedRamMb;    // Hardware capability advisory cap

        public UnityGraphicsPreset(
            int tierIndex,
            string key,
            string titleEn,
            string titleFa,
            float renderScale,
            int textureMipmapLimit,
            int textureMaxSize,
            int anisotropyLevel,
            bool shadowsEnabled,
            UnityShadowMode shadowMode,
            int shadowResolution,
            float shadowDistance,
            int shadowCascades,
            UnityAntiAliasingMode antiAliasing,
            bool ambientOcclusionRequested,
            UnityReflectionMode reflectionMode,
            float lodBias,
            float drawDistance,
            bool fogEnabled,
            float fogStart,
            float fogEnd,
            bool postProcessEnabled,
            bool hdrEnabled,
            bool acesTonemappingEnabled,
            bool dustParticlesEnabled,
            int maxDustParticles,
            int targetFps,
            int minRecommendedRamMb)
        {
            TierIndex = tierIndex;
            Key = key;
            TitleEn = titleEn;
            TitleFa = titleFa;
            RenderScale = renderScale;
            TextureMipmapLimit = textureMipmapLimit;
            TextureMaxSize = textureMaxSize;
            AnisotropyLevel = anisotropyLevel;
            ShadowsEnabled = shadowsEnabled;
            ShadowMode = shadowMode;
            ShadowResolution = shadowResolution;
            ShadowDistance = shadowDistance;
            ShadowCascades = shadowCascades;
            AntiAliasing = antiAliasing;
            AmbientOcclusionRequested = ambientOcclusionRequested;
            ReflectionMode = reflectionMode;
            LodBias = lodBias;
            DrawDistance = drawDistance;
            FogEnabled = fogEnabled;
            FogStart = fogStart;
            FogEnd = fogEnd;
            PostProcessEnabled = postProcessEnabled;
            HdrEnabled = hdrEnabled;
            AcesTonemappingEnabled = acesTonemappingEnabled;
            DustParticlesEnabled = dustParticlesEnabled;
            MaxDustParticles = maxDustParticles;
            TargetFps = targetFps;
            MinRecommendedRamMb = minRecommendedRamMb;
        }
    }

    /// <summary>
    /// Single source of truth for Unity quality presets so QualityTierApplier,
    /// SolarPlantVisualQualityController, the benchmark runner, and the adaptive governor
    /// never diverge in render scale, shadow distance, AA, reflections, or draw distance.
    /// </summary>
    public static class UnityGraphicsPresets
    {
        public const int PresetCount = 10;
        public const int MinTier = 1;
        public const int MaxTier = 10;

        private static readonly UnityGraphicsPreset[] Presets = new UnityGraphicsPreset[]
        {
            new UnityGraphicsPreset(
                tierIndex: 1, key: "VERY_LOW", titleEn: "Very Low", titleFa: "بسیار پایین",
                renderScale: 0.55f, textureMipmapLimit: 2, textureMaxSize: 128, anisotropyLevel: 1,
                shadowsEnabled: false, shadowMode: UnityShadowMode.None, shadowResolution: 0, shadowDistance: 0f, shadowCascades: 1,
                antiAliasing: UnityAntiAliasingMode.None, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.SkyAmbientOnly,
                lodBias: 0.55f, drawDistance: 130f, fogEnabled: true, fogStart: 42f, fogEnd: 125f,
                postProcessEnabled: false, hdrEnabled: false, acesTonemappingEnabled: false,
                dustParticlesEnabled: false, maxDustParticles: 0, targetFps: 30, minRecommendedRamMb: 1024),

            new UnityGraphicsPreset(
                tierIndex: 2, key: "LOW", titleEn: "Low", titleFa: "پایین",
                renderScale: 0.62f, textureMipmapLimit: 2, textureMaxSize: 160, anisotropyLevel: 1,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Hard, shadowResolution: 512, shadowDistance: 22f, shadowCascades: 1,
                antiAliasing: UnityAntiAliasingMode.None, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.SkyAmbientOnly,
                lodBias: 0.68f, drawDistance: 155f, fogEnabled: true, fogStart: 48f, fogEnd: 148f,
                postProcessEnabled: false, hdrEnabled: false, acesTonemappingEnabled: false,
                dustParticlesEnabled: false, maxDustParticles: 0, targetFps: 30, minRecommendedRamMb: 1536),

            new UnityGraphicsPreset(
                tierIndex: 3, key: "LOW_PLUS", titleEn: "Low+", titleFa: "پایین+",
                renderScale: 0.70f, textureMipmapLimit: 1, textureMaxSize: 192, anisotropyLevel: 2,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Hard, shadowResolution: 512, shadowDistance: 32f, shadowCascades: 1,
                antiAliasing: UnityAntiAliasingMode.Fxaa, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.SkyAmbientOnly,
                lodBias: 0.78f, drawDistance: 180f, fogEnabled: true, fogStart: 54f, fogEnd: 170f,
                postProcessEnabled: false, hdrEnabled: false, acesTonemappingEnabled: false,
                dustParticlesEnabled: false, maxDustParticles: 0, targetFps: 45, minRecommendedRamMb: 2048),

            new UnityGraphicsPreset(
                tierIndex: 4, key: "MEDIUM_LOW", titleEn: "Medium-Low", titleFa: "متوسط رو به پایین",
                renderScale: 0.78f, textureMipmapLimit: 1, textureMaxSize: 256, anisotropyLevel: 2,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Hard, shadowResolution: 1024, shadowDistance: 42f, shadowCascades: 1,
                antiAliasing: UnityAntiAliasingMode.Fxaa, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.SkyAmbientOnly,
                lodBias: 0.88f, drawDistance: 210f, fogEnabled: true, fogStart: 60f, fogEnd: 198f,
                postProcessEnabled: true, hdrEnabled: false, acesTonemappingEnabled: false,
                dustParticlesEnabled: true, maxDustParticles: 18, targetFps: 45, minRecommendedRamMb: 2560),

            new UnityGraphicsPreset(
                tierIndex: 5, key: "MEDIUM", titleEn: "Medium", titleFa: "متوسط",
                renderScale: 0.85f, textureMipmapLimit: 0, textureMaxSize: 256, anisotropyLevel: 4,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 1024, shadowDistance: 54f, shadowCascades: 2,
                antiAliasing: UnityAntiAliasingMode.Fxaa, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.BakedProbe128Ldr,
                lodBias: 1.00f, drawDistance: 245f, fogEnabled: true, fogStart: 68f, fogEnd: 230f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 24, targetFps: 60, minRecommendedRamMb: 3072),

            new UnityGraphicsPreset(
                tierIndex: 6, key: "MEDIUM_HIGH", titleEn: "Medium-High", titleFa: "متوسط رو به بالا",
                renderScale: 0.90f, textureMipmapLimit: 0, textureMaxSize: 320, anisotropyLevel: 4,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 1024, shadowDistance: 66f, shadowCascades: 2,
                antiAliasing: UnityAntiAliasingMode.Fxaa, ambientOcclusionRequested: false,
                reflectionMode: UnityReflectionMode.BakedProbe128Hdr,
                lodBias: 1.12f, drawDistance: 280f, fogEnabled: true, fogStart: 74f, fogEnd: 262f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 34, targetFps: 60, minRecommendedRamMb: 3584),

            new UnityGraphicsPreset(
                tierIndex: 7, key: "HIGH", titleEn: "High", titleFa: "بالا",
                renderScale: 0.95f, textureMipmapLimit: 0, textureMaxSize: 384, anisotropyLevel: 8,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 2048, shadowDistance: 78f, shadowCascades: 2,
                antiAliasing: UnityAntiAliasingMode.SmaaMedium, ambientOcclusionRequested: true,
                reflectionMode: UnityReflectionMode.BakedProbe128Hdr,
                lodBias: 1.24f, drawDistance: 320f, fogEnabled: true, fogStart: 82f, fogEnd: 295f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 46, targetFps: 60, minRecommendedRamMb: 4096),

            new UnityGraphicsPreset(
                tierIndex: 8, key: "VERY_HIGH", titleEn: "Very High", titleFa: "بسیار بالا",
                renderScale: 1.00f, textureMipmapLimit: 0, textureMaxSize: 512, anisotropyLevel: 8,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 2048, shadowDistance: 92f, shadowCascades: 4,
                antiAliasing: UnityAntiAliasingMode.SmaaMedium, ambientOcclusionRequested: true,
                reflectionMode: UnityReflectionMode.BakedProbe256Hdr,
                lodBias: 1.38f, drawDistance: 355f, fogEnabled: true, fogStart: 88f, fogEnd: 330f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 58, targetFps: 60, minRecommendedRamMb: 5120),

            new UnityGraphicsPreset(
                tierIndex: 9, key: "ULTRA", titleEn: "Ultra", titleFa: "فوق‌العاده",
                renderScale: 1.00f, textureMipmapLimit: 0, textureMaxSize: 512, anisotropyLevel: 16,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 2048, shadowDistance: 108f, shadowCascades: 4,
                antiAliasing: UnityAntiAliasingMode.SmaaHigh, ambientOcclusionRequested: true,
                reflectionMode: UnityReflectionMode.BakedProbe256Hdr,
                lodBias: 1.54f, drawDistance: 390f, fogEnabled: true, fogStart: 94f, fogEnd: 365f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 72, targetFps: 90, minRecommendedRamMb: 6144),

            new UnityGraphicsPreset(
                tierIndex: 10, key: "MAXIMUM", titleEn: "Maximum", titleFa: "حداکثر",
                renderScale: 1.00f, textureMipmapLimit: 0, textureMaxSize: 512, anisotropyLevel: 16,
                shadowsEnabled: true, shadowMode: UnityShadowMode.Soft, shadowResolution: 4096, shadowDistance: 125f, shadowCascades: 4,
                antiAliasing: UnityAntiAliasingMode.SmaaHigh, ambientOcclusionRequested: true,
                reflectionMode: UnityReflectionMode.BakedProbe256Hdr,
                lodBias: 1.70f, drawDistance: 420f, fogEnabled: true, fogStart: 100f, fogEnd: 400f,
                postProcessEnabled: true, hdrEnabled: true, acesTonemappingEnabled: true,
                dustParticlesEnabled: true, maxDustParticles: 90, targetFps: 120, minRecommendedRamMb: 8192)
        };

        public static UnityGraphicsPreset[] All => Presets;

        public static UnityGraphicsPreset Get(int tierIndex)
        {
            int clamped = Math.Max(MinTier, Math.Min(MaxTier, tierIndex));
            return Presets[clamped - 1];
        }

        /// <summary>
        /// Caps a requested quality tier to what device RAM and graphics API capabilities safely allow.
        /// Never assumes unsupported features work without checking.
        /// </summary>
        public static int ClampToHardwareCapabilities(
            int requestedTier,
            int systemRamMb,
            bool supportsHdrRenderTexture,
            bool supportsComputeOrEs3,
            bool isLowRamDevice,
            int thermalStatus)
        {
            int tier = Math.Max(MinTier, Math.Min(MaxTier, requestedTier));

            if (isLowRamDevice && tier > 4) tier = 4;
            if (systemRamMb > 0)
            {
                if (systemRamMb < 2200 && tier > 3) tier = 3;
                else if (systemRamMb < 3200 && tier > 5) tier = 5;
                else if (systemRamMb < 4200 && tier > 7) tier = 7;
                else if (systemRamMb < 5500 && tier > 8) tier = 8;
            }

            if (!supportsComputeOrEs3 && tier > 6) tier = 6;
            if (!supportsHdrRenderTexture && tier > 6) tier = 6;

            if (thermalStatus >= 4 && tier > 3) tier = 3;
            else if (thermalStatus == 3 && tier > 5) tier = 5;
            else if (thermalStatus == 2 && tier > 7) tier = 7;

            return Math.Max(MinTier, Math.Min(MaxTier, tier));
        }
    }
}
