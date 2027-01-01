using System;
using System.Reflection;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace Chadormalu.Graphics
{
    /// <summary>
    /// Applies Chadormalu's centralized 10-tier UnityGraphicsPresets (1..10) onto real
    /// Unity URP render scale, shadow distance/resolution/cascades, texture mipmap limits,
    /// anisotropy, LOD bias, HDR, and target FPS cap.
    /// Compatible with both Unity 2022.1 (URP 13.1.9) and Unity 6 LTS (URP 17+).
    /// </summary>
    public class QualityTierApplier : MonoBehaviour
    {
        private static FieldInfo _shadowResField;

        public int CurrentTier { get; private set; } = 7;

        public void ApplyTier(int tier, Light sunLight = null)
        {
            UnityGraphicsPreset preset = UnityGraphicsPresets.Get(tier);
            CurrentTier = preset.TierIndex;

            Application.targetFrameRate = preset.TargetFps;
            QualitySettings.vSyncCount = 0;
#if UNITY_2022_2_OR_NEWER
            QualitySettings.globalTextureMipmapLimit = preset.TextureMipmapLimit;
#else
            QualitySettings.masterTextureLimit = preset.TextureMipmapLimit;
#endif
            QualitySettings.lodBias = preset.LodBias;
            QualitySettings.shadowDistance = preset.ShadowDistance;
            QualitySettings.anisotropicFiltering = preset.AnisotropyLevel <= 1
                ? AnisotropicFiltering.Disable
                : (preset.AnisotropyLevel <= 4 ? AnisotropicFiltering.Enable : AnisotropicFiltering.ForceEnable);

            if (GraphicsSettings.currentRenderPipeline is UniversalRenderPipelineAsset urp)
            {
                urp.renderScale = preset.RenderScale;
                urp.shadowDistance = preset.ShadowDistance;
                urp.shadowCascadeCount = preset.ShadowCascades;
                urp.supportsHDR = preset.HdrEnabled && SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR);
                if (preset.ShadowResolution > 0)
                {
#if UNITY_6000_0_OR_NEWER
                    urp.mainLightShadowmapResolution = preset.ShadowResolution;
#else
                    ApplyMainLightShadowResolutionCompat(urp, preset.ShadowResolution);
#endif
                }
            }

            if (sunLight != null)
            {
                sunLight.shadows = preset.ShadowMode switch
                {
                    UnityShadowMode.None => LightShadows.None,
                    UnityShadowMode.Hard => LightShadows.Hard,
                    _ => LightShadows.Soft
                };
            }
        }

        private static void ApplyMainLightShadowResolutionCompat(UniversalRenderPipelineAsset urp, int resolution)
        {
            try
            {
                if (_shadowResField == null)
                {
                    _shadowResField = typeof(UniversalRenderPipelineAsset).GetField(
                        "m_MainLightShadowmapResolution",
                        BindingFlags.Instance | BindingFlags.NonPublic);
                }

                if (_shadowResField == null) return;
                object value = _shadowResField.FieldType.IsEnum
                    ? Enum.ToObject(_shadowResField.FieldType, resolution)
                    : (object)resolution;
                _shadowResField.SetValue(urp, value);
            }
            catch (Exception ex)
            {
                Debug.LogWarning($"[QualityTierApplier] Could not set URP shadow resolution ({resolution}) via compat path: {ex.Message}");
            }
        }
    }
}
