using System;
using System.Collections.Generic;

namespace Chadormalu.Graphics
{
    public enum BenchmarkMetricSource
    {
        DIRECTLY_MEASURED = 0,
        ESTIMATED = 1,
        UNAVAILABLE = 2
    }

    public sealed class BenchmarkFrameSummary
    {
        public int SampleCount;
        public float AvgFrameMs;
        public float AvgFps;
        public float MedianFrameMs;
        public float P95FrameMs;
        public float P99FrameMs;
        public float StdDevFrameMs;
        public float SustainedPacingScore; // 0..100 (penalizes jitter & tail spikes; never rewards brief peaks)
    }

    public sealed class BenchmarkClassificationOutput
    {
        public int RecommendedTier;
        public BenchmarkFrameSummary Summary;
        public string ReasonEn;
        public string ReasonFa;
        public bool WasHardwareCapped;
    }

    /// <summary>
    /// Pure C# frame-time statistics and evidence-based tier classifier mirroring
    /// Android's GraphicsBenchmarkClassifier. Zero UnityEngine dependency for clean unit testing.
    /// </summary>
    public static class BenchmarkMetricsCalculator
    {
        public const float MinValidFrameMs = 0.25f;
        public const float MaxValidFrameMs = 500.0f;

        public static BenchmarkFrameSummary Summarize(IReadOnlyList<float> rawFrameSamplesMs)
        {
            var clean = new List<float>(rawFrameSamplesMs?.Count ?? 0);
            if (rawFrameSamplesMs != null)
            {
                for (int i = 0; i < rawFrameSamplesMs.Count; i++)
                {
                    float v = rawFrameSamplesMs[i];
                    if (!float.IsNaN(v) && !float.IsInfinity(v) && v > MinValidFrameMs && v < MaxValidFrameMs)
                    {
                        clean.Add(v);
                    }
                }
            }

            if (clean.Count == 0)
            {
                return new BenchmarkFrameSummary
                {
                    SampleCount = 0,
                    AvgFrameMs = 33.3f,
                    AvgFps = 30f,
                    MedianFrameMs = 33.3f,
                    P95FrameMs = 50.0f,
                    P99FrameMs = 66.7f,
                    StdDevFrameMs = 10.0f,
                    SustainedPacingScore = 0f
                };
            }

            clean.Sort();
            double sum = 0.0;
            for (int i = 0; i < clean.Count; i++) sum += clean[i];
            float avg = (float)(sum / clean.Count);
            float avgFps = Clamp(1000f / Math.Max(avg, 1f), 1f, 240f);

            float median = PercentileSorted(clean, 0.50);
            float p95 = PercentileSorted(clean, 0.95);
            float p99 = PercentileSorted(clean, 0.99);

            double sq = 0.0;
            for (int i = 0; i < clean.Count; i++)
            {
                double d = clean[i] - avg;
                sq += d * d;
            }
            float stdDev = (float)Math.Sqrt(sq / clean.Count);

            // Sustained pacing rewards tight frame delivery where p95/p99 stay close to median
            float tailRatio = p95 / Math.Max(median, 1f);
            float jitterPenalty = Clamp(stdDev * 2.5f, 0f, 45f);
            float tailPenalty = Clamp((tailRatio - 1.0f) * 35f, 0f, 45f);
            float pacing = Clamp(100f - jitterPenalty - tailPenalty, 0f, 100f);

            return new BenchmarkFrameSummary
            {
                SampleCount = clean.Count,
                AvgFrameMs = avg,
                AvgFps = avgFps,
                MedianFrameMs = median,
                P95FrameMs = p95,
                P99FrameMs = p99,
                StdDevFrameMs = stdDev,
                SustainedPacingScore = pacing
            };
        }

        public static BenchmarkClassificationOutput Classify(
            IReadOnlyList<float> samplesMs,
            int systemRamMb,
            bool supportsHdr,
            bool supportsEs3OrCompute,
            bool isLowRamDevice,
            int thermalStatus,
            bool isPowerSaveMode,
            float gpuFrameMsIfDirectlyMeasured = -1f)
        {
            BenchmarkFrameSummary summary = Summarize(samplesMs);
            if (summary.SampleCount < 15)
            {
                int safe = FallbackTier(isLowRamDevice, thermalStatus, isPowerSaveMode);
                return new BenchmarkClassificationOutput
                {
                    RecommendedTier = safe,
                    Summary = summary,
                    ReasonEn = $"Insufficient valid samples ({summary.SampleCount}); applied conservative fallback tier {safe}.",
                    ReasonFa = $"نمونه معتبر کافی نبود ({summary.SampleCount})؛ سطح محافظه‌کارانه {safe} اعمال شد.",
                    WasHardwareCapped = true
                };
            }

            // Use the slower of CPU wall frame time and directly measured GPU time when available.
            float effectiveP95 = summary.P95FrameMs;
            if (gpuFrameMsIfDirectlyMeasured > 0.25f && gpuFrameMsIfDirectlyMeasured < MaxValidFrameMs)
            {
                effectiveP95 = Math.Max(effectiveP95, gpuFrameMsIfDirectlyMeasured * 1.08f);
            }

            // Evaluate sustained frame delivery using BOTH median/avg AND high-percentile (p95) pacing.
            int tier;
            if (summary.AvgFps >= 105f && effectiveP95 <= 12.5f && summary.P99FrameMs <= 16.0f) tier = 10;
            else if (summary.AvgFps >= 88f && effectiveP95 <= 15.0f && summary.P99FrameMs <= 19.0f) tier = 9;
            else if (summary.AvgFps >= 72f && effectiveP95 <= 18.0f && summary.P99FrameMs <= 24.0f) tier = 8;
            else if (summary.AvgFps >= 58f && effectiveP95 <= 21.0f && summary.P99FrameMs <= 28.0f) tier = 7;
            else if (summary.AvgFps >= 49f && effectiveP95 <= 25.0f) tier = 6;
            else if (summary.AvgFps >= 41f && effectiveP95 <= 30.0f) tier = 5;
            else if (summary.AvgFps >= 34f && effectiveP95 <= 36.0f) tier = 4;
            else if (summary.AvgFps >= 27f && effectiveP95 <= 45.0f) tier = 3;
            else if (summary.AvgFps >= 20f && effectiveP95 <= 60.0f) tier = 2;
            else tier = 1;

            var notesEn = new List<string>();
            var notesFa = new List<string>();
            bool capped = false;

            if (summary.SustainedPacingScore < 55f)
            {
                tier -= 2;
                capped = true;
                notesEn.Add("poor sustained pacing");
                notesFa.Add("نوسان شدید ریتم فریم");
            }
            else if (summary.SustainedPacingScore < 72f || summary.StdDevFrameMs > 6.5f)
            {
                tier -= 1;
                capped = true;
                notesEn.Add("moderate frame jitter");
                notesFa.Add("نوسان متوسط زمان فریم");
            }

            if (isPowerSaveMode && tier > 4)
            {
                tier = 4;
                capped = true;
                notesEn.Add("battery saver active");
                notesFa.Add("فعال‌بودن ذخیره باتری");
            }

            int beforeCap = Math.Max(1, Math.Min(10, tier));
            int afterCap = UnityGraphicsPresets.ClampToHardwareCapabilities(
                beforeCap, systemRamMb, supportsHdr, supportsEs3OrCompute, isLowRamDevice, thermalStatus);

            if (afterCap < beforeCap)
            {
                capped = true;
                if (isLowRamDevice || (systemRamMb > 0 && systemRamMb < 4200))
                {
                    notesEn.Add("memory headroom cap");
                    notesFa.Add("محدودیت حافظه رم");
                }
                if (thermalStatus >= 2)
                {
                    notesEn.Add($"thermal status {thermalStatus}");
                    notesFa.Add($"محدودیت دمایی ({thermalStatus})");
                }
                if (!supportsHdr || !supportsEs3OrCompute)
                {
                    notesEn.Add("graphics API capability cap");
                    notesFa.Add("محدودیت قابلیت گرافیکی");
                }
            }

            string reasonEn = notesEn.Count == 0
                ? $"Unity scene: {summary.AvgFps:F0} FPS avg (p50 {summary.MedianFrameMs:F1}ms, p95 {summary.P95FrameMs:F1}ms, p99 {summary.P99FrameMs:F1}ms, pacing {summary.SustainedPacingScore:F0}/100)"
                : $"Unity scene: {summary.AvgFps:F0} FPS avg; adjusted for {string.Join(", ", notesEn)}";

            string reasonFa = notesFa.Count == 0
                ? $"صحنه Unity: میانگین {summary.AvgFps:F0} FPS (میانه {summary.MedianFrameMs:F1}ms، صدک ۹۵ {summary.P95FrameMs:F1}ms، پایداری {summary.SustainedPacingScore:F0}/100)"
                : $"صحنه Unity: میانگین {summary.AvgFps:F0} FPS؛ تعدیل‌شده برای {string.Join(" و ", notesFa)}";

            return new BenchmarkClassificationOutput
            {
                RecommendedTier = afterCap,
                Summary = summary,
                ReasonEn = reasonEn,
                ReasonFa = reasonFa,
                WasHardwareCapped = capped
            };
        }

        public static int FallbackTier(bool isLowRamDevice, int thermalStatus, bool isPowerSaveMode)
        {
            if (isLowRamDevice || thermalStatus >= 4) return 3; // LOW_PLUS
            if (thermalStatus == 3 || isPowerSaveMode) return 4; // MEDIUM_LOW
            return 5; // MEDIUM
        }

        private static float PercentileSorted(List<float> sorted, double q)
        {
            if (sorted.Count == 0) return 0f;
            int idx = (int)Math.Ceiling(sorted.Count * q) - 1;
            if (idx < 0) idx = 0;
            if (idx >= sorted.Count) idx = sorted.Count - 1;
            return sorted[idx];
        }

        private static float Clamp(float v, float min, float max) => v < min ? min : (v > max ? max : v);
    }
}
