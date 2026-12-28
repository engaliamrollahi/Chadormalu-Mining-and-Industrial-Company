using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace Chadormalu.Graphics
{
    /// <summary>
    /// Maps Chadormalu's centralized 10-tier GraphicsQualityLevel (1..10) onto real
    /// Unity URP render scale, shadow distance, texture mipmap limits, anisotropy, LOD bias, and FPS cap.
    /// </summary>
    public class QualityTierApplier : MonoBehaviour
    {
        public int CurrentTier { get; private set; } = 7;

        public void ApplyTier(int tier, Light sunLight = null)
        {
            int clamped = Mathf.Clamp(tier, 1, 10);
            CurrentTier = clamped;

            float renderScale = clamped switch
            {
                1 => 0.55f,
                2 => 0.62f,
                3 => 0.70f,
                4 => 0.78f,
                5 => 0.85f,
                6 => 0.90f,
                7 => 0.95f,
                _ => 1.00f
            };

            float shadowDist = clamped switch
            {
                1 => 0f,
                2 => 20f,
                3 => 35f,
                4 => 50f,
                5 => 70f,
                6 => 90f,
                7 => 115f,
                8 => 140f,
                9 => 170f,
                _ => 200f
            };

            int targetFps = clamped switch
            {
                <= 2 => 30,
                <= 4 => 45,
                <= 8 => 60,
                9 => 90,
                _ => 120
            };

            int mipLimit = clamped switch
            {
                <= 2 => 2,
                <= 4 => 1,
                _ => 0
            };

            float lodBias = Mathf.Lerp(0.55f, 1.70f, (clamped - 1) / 9f);

            Application.targetFrameRate = targetFps;
            QualitySettings.vSyncCount = 0;
            QualitySettings.globalTextureMipmapLimit = mipLimit;
            QualitySettings.lodBias = lodBias;
            QualitySettings.anisotropicFiltering = clamped <= 2
                ? AnisotropicFiltering.Disable
                : (clamped <= 5 ? AnisotropicFiltering.Enable : AnisotropicFiltering.ForceEnable);

            if (GraphicsSettings.currentRenderPipeline is UniversalRenderPipelineAsset urp)
            {
                urp.renderScale = renderScale;
                urp.shadowDistance = shadowDist;
                urp.shadowCascadeCount = clamped <= 4 ? 1 : (clamped <= 7 ? 2 : 4);
                urp.supportsHDR = clamped >= 6;
            }

            if (sunLight != null)
            {
                sunLight.shadows = clamped <= 1
                    ? LightShadows.None
                    : (clamped <= 4 ? LightShadows.Hard : LightShadows.Soft);
            }
        }
    }
}
