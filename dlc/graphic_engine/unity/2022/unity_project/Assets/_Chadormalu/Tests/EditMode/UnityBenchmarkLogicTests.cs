using System.Collections.Generic;
using Chadormalu.Graphics;
using NUnit.Framework;

namespace Chadormalu.Tests.EditMode
{
    public class UnityBenchmarkLogicTests
    {
        [Test]
        public void Presets_ContainExactlyTenMonotonicallyOrderedLevels()
        {
            UnityGraphicsPreset[] all = UnityGraphicsPresets.All;
            Assert.AreEqual(10, all.Length);

            for (int i = 0; i < all.Length; i++)
            {
                Assert.AreEqual(i + 1, all[i].TierIndex);
                if (i > 0)
                {
                    Assert.GreaterOrEqual(all[i].RenderScale, all[i - 1].RenderScale);
                    Assert.GreaterOrEqual(all[i].ShadowDistance, all[i - 1].ShadowDistance);
                    Assert.GreaterOrEqual(all[i].LodBias, all[i - 1].LodBias);
                    Assert.GreaterOrEqual(all[i].DrawDistance, all[i - 1].DrawDistance);
                    Assert.GreaterOrEqual(all[i].MaxDustParticles, all[i - 1].MaxDustParticles);
                    Assert.GreaterOrEqual(all[i].TargetFps, all[i - 1].TargetFps);
                    Assert.GreaterOrEqual(all[i].AnisotropyLevel, all[i - 1].AnisotropyLevel);
                    Assert.GreaterOrEqual(all[i].MinRecommendedRamMb, all[i - 1].MinRecommendedRamMb);
                    Assert.LessOrEqual(all[i].TextureMipmapLimit, all[i - 1].TextureMipmapLimit);
                }
            }
        }

        [Test]
        public void HardwareCapabilityClamp_RespectsLowRamThermalAndApiLimits()
        {
            Assert.LessOrEqual(UnityGraphicsPresets.ClampToHardwareCapabilities(10, 4096, true, true, true, 0), 4);
            Assert.LessOrEqual(UnityGraphicsPresets.ClampToHardwareCapabilities(10, 8192, true, true, false, 4), 3);
            Assert.LessOrEqual(UnityGraphicsPresets.ClampToHardwareCapabilities(9, 8192, false, true, false, 0), 6);
            Assert.LessOrEqual(UnityGraphicsPresets.ClampToHardwareCapabilities(9, 2048, true, true, false, 0), 3);
        }

        [Test]
        public void Classifier_UsesMedianP95P99AndRejectsInsufficientSamples()
        {
            var steady60 = new List<float>();
            for (int i = 0; i < 60; i++) steady60.Add(16.2f);
            BenchmarkClassificationOutput high = BenchmarkMetricsCalculator.Classify(
                steady60, 8192, true, true, false, 0, false);
            Assert.AreEqual(7, high.RecommendedTier);
            Assert.Greater(high.Summary.SustainedPacingScore, 85f);

            var tooShort = new List<float> { 16f, 16f, 16f };
            BenchmarkClassificationOutput fallback = BenchmarkMetricsCalculator.Classify(
                tooShort, 4096, true, true, false, 0, false);
            Assert.AreEqual(5, fallback.RecommendedTier);
            Assert.IsTrue(fallback.WasHardwareCapped);
        }

        [Test]
        public void AdaptivePolicy_IgnoresSingleTransientSpikeAndRespectsHysteresisCooldown()
        {
            var policy = new AdaptiveQualityPolicy();
            policy.Reset(0f);

            var slowWindow = new List<float>();
            for (int i = 0; i < 60; i++) slowWindow.Add(28.0f);

            // First two bad windows must NOT downgrade
            Assert.IsFalse(policy.EvaluateWindow(true, 7, 7, slowWindow, 0, false, false, 2f).ShouldChange);
            Assert.IsFalse(policy.EvaluateWindow(true, 7, 7, slowWindow, 0, false, false, 4f).ShouldChange);

            // Third consecutive bad window downgrades once cooldown passed
            AdaptiveDecision drop = policy.EvaluateWindow(true, 7, 7, slowWindow, 0, false, false, 10f);
            Assert.IsTrue(drop.ShouldChange);
            Assert.AreEqual(6, drop.NewTier);

            // Critical thermal status caps immediately to tier 3
            AdaptiveDecision thermalCap = policy.EvaluateWindow(true, 6, 7, slowWindow, 4, false, false, 11f);
            Assert.IsTrue(thermalCap.ShouldChange);
            Assert.AreEqual(3, thermalCap.NewTier);
        }
    }
}
