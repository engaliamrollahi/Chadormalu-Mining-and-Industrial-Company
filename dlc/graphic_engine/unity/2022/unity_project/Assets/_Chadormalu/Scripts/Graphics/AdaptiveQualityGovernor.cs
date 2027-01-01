using System;
using System.Collections.Generic;
using Chadormalu.Bridge;
using UnityEngine;

namespace Chadormalu.Graphics
{
    public sealed class AdaptiveDecision
    {
        public bool ShouldChange;
        public int NewTier;
        public string Reason;
    }

    /// <summary>
    /// Pure C# hysteresis & cooldown policy for optional runtime quality adaptation.
    /// Prevents oscillation and guarantees a single transient frame spike never drops quality.
    /// </summary>
    public sealed class AdaptiveQualityPolicy
    {
        public const int DowngradeConsecutiveWindowsRequired = 3;
        public const int UpgradeConsecutiveWindowsRequired = 6;
        public const float DowngradeCooldownSeconds = 8.0f;
        public const float UpgradeCooldownSeconds = 15.0f;
        public const int MinSamplesPerWindow = 45;

        private int _badWindows;
        private int _goodWindows;
        private float _lastChangeTimeSec = -999f;

        public void Reset(float nowSec = 0f)
        {
            _badWindows = 0;
            _goodWindows = 0;
            _lastChangeTimeSec = nowSec - DowngradeCooldownSeconds;
        }

        public AdaptiveDecision EvaluateWindow(
            bool adaptiveEnabled,
            int currentTier,
            int ceilingTier,
            IReadOnlyList<float> windowFrameTimesMs,
            int thermalStatus,
            bool isLowRamDevice,
            bool isPowerSaveMode,
            float nowSec)
        {
            int minTier = UnityGraphicsPresets.MinTier;
            int maxAllowedTier = Math.Max(minTier, Math.Min(UnityGraphicsPresets.MaxTier, ceilingTier));

            if (!adaptiveEnabled)
            {
                _badWindows = 0;
                _goodWindows = 0;
                return new AdaptiveDecision { ShouldChange = false, NewTier = currentTier, Reason = "adaptive_disabled" };
            }

            // Immediate safety cap on severe/critical thermal pressure (with cooldown protection)
            if (thermalStatus >= 4 && currentTier > 3)
            {
                _badWindows = 0;
                _goodWindows = 0;
                _lastChangeTimeSec = nowSec;
                return new AdaptiveDecision { ShouldChange = true, NewTier = 3, Reason = "critical_thermal_cap" };
            }
            if (thermalStatus == 3 && currentTier > 5 && (nowSec - _lastChangeTimeSec) >= 3.0f)
            {
                _badWindows = 0;
                _goodWindows = 0;
                _lastChangeTimeSec = nowSec;
                return new AdaptiveDecision { ShouldChange = true, NewTier = 5, Reason = "severe_thermal_cap" };
            }
            if (isLowRamDevice && currentTier > 4)
            {
                _badWindows = 0;
                _goodWindows = 0;
                _lastChangeTimeSec = nowSec;
                return new AdaptiveDecision { ShouldChange = true, NewTier = 4, Reason = "low_ram_cap" };
            }

            if (windowFrameTimesMs == null || windowFrameTimesMs.Count < MinSamplesPerWindow)
            {
                return new AdaptiveDecision { ShouldChange = false, NewTier = currentTier, Reason = "insufficient_samples" };
            }

            BenchmarkFrameSummary s = BenchmarkMetricsCalculator.Summarize(windowFrameTimesMs);
            UnityGraphicsPreset preset = UnityGraphicsPresets.Get(currentTier);
            float budgetMs = 1000f / Math.Max(30, preset.TargetFps);

            // Sustained miss: average OR p95 misses budget over a full multi-second window
            bool sustainedMiss = s.AvgFrameMs > budgetMs * 1.18f || s.P95FrameMs > budgetMs * 1.45f;
            bool comfortableHeadroom =
                s.AvgFrameMs < budgetMs * 0.78f &&
                s.P95FrameMs < budgetMs * 0.95f &&
                thermalStatus <= 1 &&
                !isPowerSaveMode;

            if (sustainedMiss)
            {
                _badWindows++;
                _goodWindows = 0;
                if (_badWindows >= DowngradeConsecutiveWindowsRequired &&
                    currentTier > minTier &&
                    (nowSec - _lastChangeTimeSec) >= DowngradeCooldownSeconds)
                {
                    _badWindows = 0;
                    _lastChangeTimeSec = nowSec;
                    return new AdaptiveDecision
                    {
                        ShouldChange = true,
                        NewTier = currentTier - 1,
                        Reason = $"sustained_frame_budget_miss_avg{s.AvgFrameMs:F1}ms_p95_{s.P95FrameMs:F1}ms"
                    };
                }
            }
            else if (comfortableHeadroom)
            {
                _goodWindows++;
                _badWindows = 0;
                if (_goodWindows >= UpgradeConsecutiveWindowsRequired &&
                    currentTier < maxAllowedTier &&
                    (nowSec - _lastChangeTimeSec) >= UpgradeCooldownSeconds)
                {
                    _goodWindows = 0;
                    _lastChangeTimeSec = nowSec;
                    return new AdaptiveDecision
                    {
                        ShouldChange = true,
                        NewTier = currentTier + 1,
                        Reason = $"sustained_headroom_avg{s.AvgFrameMs:F1}ms_p95_{s.P95FrameMs:F1}ms"
                    };
                }
            }
            else
            {
                // Inside hysteresis deadband: decay counters gradually so oscillation never happens.
                if (_badWindows > 0) _badWindows--;
                if (_goodWindows > 0) _goodWindows--;
            }

            return new AdaptiveDecision { ShouldChange = false, NewTier = currentTier, Reason = "steady" };
        }
    }

    /// <summary>
    /// Optional runtime adaptive quality controller wrapping AdaptiveQualityPolicy.
    /// Keeps recommendedTier, manualTargetTier (ceiling), and currentActiveTier strictly distinct.
    /// </summary>
    public class AdaptiveQualityGovernor : MonoBehaviour
    {
        public QualityTierApplier qualityApplier;
        public SolarPlantVisualQualityController visualQualityController;
        public Light sunLight;
        public AndroidBridgeReceiver bridgeReceiver;

        public bool adaptiveEnabled = true;
        public int RecommendedTier { get; private set; } = 5;
        public int TargetCeilingTier { get; private set; } = 5;
        public int CurrentActiveTier { get; private set; } = 5;
        public int ThermalStatus { get; private set; } = -1;
        public bool IsLowRamDevice { get; private set; }
        public bool IsPowerSaveMode { get; private set; }

        private readonly AdaptiveQualityPolicy _policy = new AdaptiveQualityPolicy();
        private readonly List<float> _windowSamples = new List<float>(128);
        private float _windowTimer;
        private bool _suspended;

        public void SetSuspended(bool suspended)
        {
            _suspended = suspended;
            if (suspended)
            {
                _windowSamples.Clear();
                _windowTimer = 0f;
            }
        }

        public void Configure(
            bool enabled,
            int recommendedTier,
            int targetCeilingTier,
            bool isLowRam,
            int thermalStatus,
            bool isPowerSave)
        {
            adaptiveEnabled = enabled;
            RecommendedTier = Mathf.Clamp(recommendedTier, 1, 10);
            TargetCeilingTier = Mathf.Clamp(targetCeilingTier, 1, 10);
            IsLowRamDevice = isLowRam;
            ThermalStatus = thermalStatus;
            IsPowerSaveMode = isPowerSave;

            int initialSafe = UnityGraphicsPresets.ClampToHardwareCapabilities(
                TargetCeilingTier,
                SystemInfo.systemMemorySize,
                SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR),
                SystemInfo.graphicsShaderLevel >= 30,
                isLowRam,
                thermalStatus);
            ApplyTierInternal(initialSafe, "configured");
            _policy.Reset(Time.unscaledTime);
        }

        public void ApplyManualTarget(int tier)
        {
            TargetCeilingTier = Mathf.Clamp(tier, 1, 10);
            _windowSamples.Clear();
            _windowTimer = 0f;
            _policy.Reset(Time.unscaledTime);
            ApplyTierInternal(TargetCeilingTier, "manual_target");
        }

        private void Update()
        {
            if (_suspended || !adaptiveEnabled) return;

            float dtMs = Time.unscaledDeltaTime * 1000f;
            if (dtMs <= BenchmarkMetricsCalculator.MinValidFrameMs || dtMs >= BenchmarkMetricsCalculator.MaxValidFrameMs)
            {
                return;
            }

            _windowSamples.Add(dtMs);
            _windowTimer += Time.unscaledDeltaTime;

            if (_windowTimer >= 1.5f && _windowSamples.Count >= AdaptiveQualityPolicy.MinSamplesPerWindow)
            {
                AdaptiveDecision decision = _policy.EvaluateWindow(
                    adaptiveEnabled,
                    CurrentActiveTier,
                    TargetCeilingTier,
                    _windowSamples,
                    ThermalStatus,
                    IsLowRamDevice,
                    IsPowerSaveMode,
                    Time.unscaledTime);

                _windowSamples.Clear();
                _windowTimer = 0f;

                if (decision.ShouldChange && decision.NewTier != CurrentActiveTier)
                {
                    ApplyTierInternal(decision.NewTier, decision.Reason);
                    string sid = bridgeReceiver != null ? bridgeReceiver.ActiveSessionId : "";
                    AndroidBridgeSender.SendAdaptiveTierChanged(sid, CurrentActiveTier, RecommendedTier, decision.Reason);
                }
            }
        }

        private void ApplyTierInternal(int tier, string reason)
        {
            CurrentActiveTier = Mathf.Clamp(tier, 1, 10);
            if (qualityApplier != null) qualityApplier.ApplyTier(CurrentActiveTier, sunLight);
            if (visualQualityController != null) visualQualityController.ApplyVisualTier(CurrentActiveTier);
        }
    }
}
