using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace Chadormalu.Graphics
{
    /// <summary>
    /// Configures URP 17.0.3 lighting, shadows, IBL/ReflectionProbe, HDR/ACES tone mapping,
    /// anti-aliasing, fog, and wind-driven desert dust directly from UnityGraphicsPresets (1..10).
    ///
    /// SSAO note: requested only for tiers 7..10, and left disabled unless a compatible URP
    /// SSAO renderer feature is explicitly configured and profiled on target Android hardware.
    /// </summary>
    public class SolarPlantVisualQualityController : MonoBehaviour
    {
        public Light sunLight;
        public ReflectionProbe yardReflectionProbe;
        public ParticleSystem desertDustParticles;
        public Volume postProcessVolume;
        public Camera mainCamera;

        [Header("Shadow Acne / Peter-Panning Tuning")]
        [Range(0f, 0.25f)] public float shadowDepthBias = 0.04f;
        [Range(0f, 1.5f)] public float shadowNormalBias = 0.35f;

        [Header("Dust Control")]
        public bool enableDustParticles = true;

        private Tonemapping _tonemapping;
        private ColorAdjustments _colorAdjustments;
        private WhiteBalance _whiteBalance;
        private bool _volumeReady;

        public bool IsSsaoRecommendedForTier(int tier) => UnityGraphicsPresets.Get(tier).AmbientOcclusionRequested;

        public void ApplyVisualTier(int tier)
        {
            UnityGraphicsPreset preset = UnityGraphicsPresets.Get(tier);

            ConfigureLightingAndShadows(preset);
            ConfigureAtmosphericFog(preset);
            ConfigureReflectionProbe(preset);
            ConfigureCameraAntiAliasingAndHdr(preset);
            ConfigurePostProcessing(preset);
            ConfigureDustParticles(preset);
        }

        private void ConfigureLightingAndShadows(UnityGraphicsPreset preset)
        {
            if (sunLight != null)
            {
                sunLight.type = LightType.Directional;
                sunLight.color = new Color(1.0f, 0.955f, 0.875f); // Clear arid sunlight ~5400-5600K
                sunLight.intensity = preset.TierIndex >= 5 ? 1.65f : 1.48f;
                sunLight.shadowBias = shadowDepthBias;
                sunLight.shadowNormalBias = shadowNormalBias;
                sunLight.shadowNearPlane = 0.2f;
                sunLight.shadowStrength = 0.84f;
                sunLight.shadows = preset.ShadowMode switch
                {
                    UnityShadowMode.None => LightShadows.None,
                    UnityShadowMode.Hard => LightShadows.Hard,
                    _ => LightShadows.Soft
                };
            }

            // Trilight ambient approximates sky dome / desert horizon / compacted ground bounce
            RenderSettings.ambientMode = AmbientMode.Trilight;
            RenderSettings.ambientSkyColor = new Color(0.50f, 0.67f, 0.88f);
            RenderSettings.ambientEquatorColor = new Color(0.69f, 0.61f, 0.50f);
            RenderSettings.ambientGroundColor = new Color(0.31f, 0.26f, 0.20f);
            RenderSettings.ambientIntensity = 1.0f;
            QualitySettings.shadowDistance = preset.ShadowDistance;
        }

        private void ConfigureAtmosphericFog(UnityGraphicsPreset preset)
        {
            RenderSettings.fog = preset.FogEnabled;
            RenderSettings.fogMode = FogMode.Linear;
            RenderSettings.fogColor = new Color(0.79f, 0.83f, 0.87f);
            RenderSettings.fogStartDistance = preset.FogStart;
            RenderSettings.fogEndDistance = preset.FogEnd;
        }

        private void ConfigureReflectionProbe(UnityGraphicsPreset preset)
        {
            if (yardReflectionProbe == null) return;
            bool probeOn = preset.ReflectionMode != UnityReflectionMode.SkyAmbientOnly;
            yardReflectionProbe.enabled = probeOn;
            yardReflectionProbe.mode = ReflectionProbeMode.Baked;
            yardReflectionProbe.boxProjection = true;
            yardReflectionProbe.intensity = 0.85f;
            if (!probeOn) return;

            yardReflectionProbe.resolution = preset.ReflectionMode == UnityReflectionMode.BakedProbe256Hdr ? 256 : 128;
            bool supportsHdr = SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR);
            yardReflectionProbe.hdr = supportsHdr && preset.ReflectionMode != UnityReflectionMode.BakedProbe128Ldr;
        }

        private void ConfigureCameraAntiAliasingAndHdr(UnityGraphicsPreset preset)
        {
            if (mainCamera == null) return;
            mainCamera.nearClipPlane = 0.18f;
            mainCamera.farClipPlane = preset.DrawDistance; // 130..420m (safe near:far ratio <= 2333:1)
            mainCamera.allowHDR = preset.HdrEnabled && SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR);

            var uac = mainCamera.GetComponent<UniversalAdditionalCameraData>();
            if (uac == null) return;

            uac.renderPostProcessing = preset.PostProcessEnabled;
            switch (preset.AntiAliasing)
            {
                case UnityAntiAliasingMode.None:
                    uac.antialiasing = AntialiasingMode.None;
                    break;
                case UnityAntiAliasingMode.Fxaa:
                    uac.antialiasing = AntialiasingMode.FastApproximateAntialiasing;
                    break;
                case UnityAntiAliasingMode.SmaaMedium:
                    uac.antialiasing = AntialiasingMode.SubpixelMorphologicalAntiAliasing;
                    uac.antialiasingQuality = AntialiasingQuality.Medium;
                    break;
                case UnityAntiAliasingMode.SmaaHigh:
                    uac.antialiasing = AntialiasingMode.SubpixelMorphologicalAntiAliasing;
                    uac.antialiasingQuality = AntialiasingQuality.High;
                    break;
            }
        }

        private void ConfigurePostProcessing(UnityGraphicsPreset preset)
        {
            if (postProcessVolume == null) return;
            postProcessVolume.enabled = preset.PostProcessEnabled;
            if (!preset.PostProcessEnabled) return;

            if (postProcessVolume.profile == null)
            {
                postProcessVolume.profile = ScriptableObject.CreateInstance<VolumeProfile>();
            }

            if (!_volumeReady)
            {
                if (!postProcessVolume.profile.TryGet(out _tonemapping))
                    _tonemapping = postProcessVolume.profile.Add<Tonemapping>(true);
                if (!postProcessVolume.profile.TryGet(out _colorAdjustments))
                    _colorAdjustments = postProcessVolume.profile.Add<ColorAdjustments>(true);
                if (!postProcessVolume.profile.TryGet(out _whiteBalance))
                    _whiteBalance = postProcessVolume.profile.Add<WhiteBalance>(true);
                _volumeReady = true;
            }

            bool supportsHdr = SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR);
            _tonemapping.active = preset.AcesTonemappingEnabled && supportsHdr;
            _tonemapping.mode.overrideState = true;
            _tonemapping.mode.value = TonemappingMode.ACES;

            _colorAdjustments.active = true;
            _colorAdjustments.postExposure.overrideState = true;
            _colorAdjustments.postExposure.value = preset.AcesTonemappingEnabled ? 0.12f : 0.0f;
            _colorAdjustments.contrast.overrideState = true;
            _colorAdjustments.contrast.value = 6f;
            _colorAdjustments.saturation.overrideState = true;
            _colorAdjustments.saturation.value = -4f;

            _whiteBalance.active = true;
            _whiteBalance.temperature.overrideState = true;
            _whiteBalance.temperature.value = 4f;
            _whiteBalance.tint.overrideState = true;
            _whiteBalance.tint.value = -1f;
        }

        private void ConfigureDustParticles(UnityGraphicsPreset preset)
        {
            if (desertDustParticles == null) return;
            bool shouldPlay = enableDustParticles && preset.DustParticlesEnabled && preset.MaxDustParticles > 0;
            var emission = desertDustParticles.emission;
            emission.enabled = shouldPlay;
            var main = desertDustParticles.main;
            main.maxParticles = preset.MaxDustParticles;
            if (shouldPlay && !desertDustParticles.isPlaying) desertDustParticles.Play();
            else if (!shouldPlay && desertDustParticles.isPlaying) desertDustParticles.Stop(true, ParticleSystemStopBehavior.StopEmittingAndClear);
        }
    }
}
