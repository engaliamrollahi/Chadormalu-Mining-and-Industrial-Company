using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace Chadormalu.Graphics
{
    /// <summary>
    /// Applies Chadormalu's centralized 10-tier UnityGraphicsPresets (1..10) onto real
    /// Unity URP render scale, shadow distance/resolution/cascades, texture mipmap limits,
    /// anisotropy, LOD bias, HDR, and target FPS cap.
    /// </summary>
    public class QualityTierApplier : MonoBehaviour
    {
        public int CurrentTier { get; private set; } = 7;

        public void ApplyTier(int tier, Light sunLight = null)
        {
            UnityGraphicsPreset preset = UnityGraphicsPresets.Get(tier);
            CurrentTier = preset.TierIndex;

            Application.targetFrameRate = preset.TargetFps;
            QualitySettings.vSyncCount = 0;
            QualitySettings.globalTextureMipmapLimit = preset.TextureMipmapLimit;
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
                    urp.mainLightShadowmapResolution = preset.ShadowResolution;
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
    }
}
