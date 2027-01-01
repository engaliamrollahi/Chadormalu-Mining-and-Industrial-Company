using System;
using System.Collections.Generic;
using Chadormalu.Bridge;
using UnityEngine;
using UnityEngine.Profiling;

namespace Chadormalu.Graphics
{
    public enum UnityBenchmarkPhase
    {
        Idle = 0,
        Warmup = 1,
        Sampling = 2,
        Completed = 3,
        Cancelled = 4,
        Failed = 5
    }

    /// <summary>
    /// Runs an evidence-based graphics benchmark inside the ACTUAL Unity solar-power-plant scene
    /// (real GLB models, URP shadows, PBR materials, animation sweep, and dust particles).
    ///
    /// Honesty guarantees:
    /// - Warm-up phase eliminates shader compilation spikes before sampling.
    /// - Uses FrameTimingManager only when supported by the runtime/API; otherwise explicitly
    ///   labels gpuTimingSource as UNAVAILABLE (never fabricates GPU time from CPU frame delta).
    /// - Safely cancels on pause, backgrounding, low memory, or explicit host command.
    /// </summary>
    public class UnitySceneBenchmarkRunner : MonoBehaviour
    {
        [Header("Scene References")]
        public Camera benchmarkCamera;
        public AdaptiveQualityGovernor adaptiveGovernor;
        public QualityTierApplier qualityApplier;
        public SolarPlantVisualQualityController visualQualityController;
        public AndroidBridgeReceiver bridgeReceiver;

        [Header("Timing Budgets")]
        public int warmupFrames = 24;
        public int targetSampleFrames = 120;
        public float maxDurationSeconds = 6.0f;

        public UnityBenchmarkPhase Phase { get; private set; } = UnityBenchmarkPhase.Idle;
        public bool IsRunning => Phase == UnityBenchmarkPhase.Warmup || Phase == UnityBenchmarkPhase.Sampling;

        public event Action<float, string, float> OnProgress;
        public event Action<BridgeEventEnvelope> OnCompleted;

        private readonly List<float> _frameSamplesMs = new List<float>(160);
        private readonly List<float> _cpuTimingSamplesMs = new List<float>(160);
        private readonly List<float> _gpuTimingSamplesMs = new List<float>(160);
        private readonly FrameTiming[] _timingBuffer = new FrameTiming[1];

        private int _warmupCounter;
        private float _elapsedSec;
        private float _sampleStartWallSec;
        private float _progressEmitTimer;
        private Vector3 _savedCamPos;
        private Quaternion _savedCamRot;
        private float _savedCamFov;
        private bool _savedCamValid;
        private int _testTier = 5;
        private bool _isLowRam;
        private int _thermalStatus = -1;
        private bool _isPowerSaveMode;
        private string _sessionId = "";

        public void StartBenchmark(string sessionId, int startTier, bool isLowRam, int thermalStatus, bool isPowerSave)
        {
            if (IsRunning) return;

            _sessionId = sessionId ?? "";
            _isLowRam = isLowRam;
            _thermalStatus = thermalStatus;
            _isPowerSaveMode = isPowerSave;

            // Clamp probe tier sensibly to avoid OOM crash on low-RAM devices during calibration
            _testTier = UnityGraphicsPresets.ClampToHardwareCapabilities(
                startTier > 0 ? startTier : 5,
                SystemInfo.systemMemorySize,
                SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR),
                SystemInfo.graphicsShaderLevel >= 30,
                isLowRam,
                thermalStatus);

            if (benchmarkCamera == null) benchmarkCamera = Camera.main;
            if (benchmarkCamera != null)
            {
                _savedCamPos = benchmarkCamera.transform.position;
                _savedCamRot = benchmarkCamera.transform.rotation;
                _savedCamFov = benchmarkCamera.fieldOfView;
                _savedCamValid = true;
            }

            if (adaptiveGovernor != null) adaptiveGovernor.SetSuspended(true);
            if (qualityApplier != null) qualityApplier.ApplyTier(_testTier);
            if (visualQualityController != null) visualQualityController.ApplyVisualTier(_testTier);

            _frameSamplesMs.Clear();
            _cpuTimingSamplesMs.Clear();
            _gpuTimingSamplesMs.Clear();
            _warmupCounter = 0;
            _elapsedSec = 0f;
            _progressEmitTimer = 0f;
            Phase = UnityBenchmarkPhase.Warmup;

            EmitProgress(0f, "WARMUP", 0f);
        }

        public void CancelBenchmark(string reason = "cancelled_by_user")
        {
            if (!IsRunning) return;
            RestoreStateAfterRun();
            Phase = UnityBenchmarkPhase.Cancelled;

            int fallbackTier = BenchmarkMetricsCalculator.FallbackTier(_isLowRam, _thermalStatus, _isPowerSaveMode);
            var evt = BuildEventEnvelope(
                summary: null,
                recommendedTier: fallbackTier,
                cancelled: true,
                failed: false,
                reason: reason);
            SendAndNotify(evt);
        }

        private void Update()
        {
            if (!IsRunning) return;

            float dt = Time.unscaledDeltaTime;
            float dtMs = dt * 1000f;
            _elapsedSec += dt;

            // Drive camera across the 4 representative plant viewpoints during warmup & sampling
            float sweepT = Mathf.Clamp01(_elapsedSec / Math.Max(1f, maxDurationSeconds));
            ApplyRepresentativeCameraSweep(sweepT);

            // Probe hardware timing API honestly (returns 0 when unsupported on device/API)
            FrameTimingManager.CaptureFrameTimings();
            uint captured = FrameTimingManager.GetLatestTimings((uint)_timingBuffer.Length, _timingBuffer);

            if (Phase == UnityBenchmarkPhase.Warmup)
            {
                _warmupCounter++;
                if (_warmupCounter >= warmupFrames || _elapsedSec >= 1.2f)
                {
                    Phase = UnityBenchmarkPhase.Sampling;
                    _elapsedSec = 0f;
                    _sampleStartWallSec = Time.realtimeSinceStartup;
                }
                else
                {
                    _progressEmitTimer += dt;
                    if (_progressEmitTimer >= 0.2f)
                    {
                        _progressEmitTimer = 0f;
                        EmitProgress(Mathf.Lerp(0f, 0.2f, _warmupCounter / (float)Math.Max(1, warmupFrames)), "WARMUP", 0f);
                    }
                }
                return;
            }

            if (dtMs > BenchmarkMetricsCalculator.MinValidFrameMs && dtMs < BenchmarkMetricsCalculator.MaxValidFrameMs)
            {
                _frameSamplesMs.Add(dtMs);
            }

            if (captured > 0)
            {
                double cpuMs = _timingBuffer[0].cpuFrameTime;
                double gpuMs = _timingBuffer[0].gpuFrameTime;
                if (cpuMs > 0.1 && cpuMs < 500.0) _cpuTimingSamplesMs.Add((float)cpuMs);
                if (gpuMs > 0.1 && gpuMs < 500.0) _gpuTimingSamplesMs.Add((float)gpuMs);
            }

            float sampleProgress = Mathf.Max(
                _frameSamplesMs.Count / (float)Math.Max(1, targetSampleFrames),
                _elapsedSec / Math.Max(1f, maxDurationSeconds));
            float liveFps = dtMs > 0.5f ? Mathf.Clamp(1000f / dtMs, 1f, 240f) : 0f;

            _progressEmitTimer += dt;
            if (_progressEmitTimer >= 0.15f)
            {
                _progressEmitTimer = 0f;
                EmitProgress(Mathf.Lerp(0.2f, 0.99f, Mathf.Clamp01(sampleProgress)), "SAMPLING", liveFps);
            }

            if (_frameSamplesMs.Count >= targetSampleFrames || _elapsedSec >= maxDurationSeconds)
            {
                FinishBenchmark();
            }
        }

        private void FinishBenchmark()
        {
            RestoreStateAfterRun();
            Phase = UnityBenchmarkPhase.Completed;

            float medianCpuMs = _cpuTimingSamplesMs.Count >= 10
                ? BenchmarkMetricsCalculator.Summarize(_cpuTimingSamplesMs).MedianFrameMs
                : -1f;
            float medianGpuMs = _gpuTimingSamplesMs.Count >= 10
                ? BenchmarkMetricsCalculator.Summarize(_gpuTimingSamplesMs).MedianFrameMs
                : -1f;

            BenchmarkClassificationOutput output = BenchmarkMetricsCalculator.Classify(
                samplesMs: _frameSamplesMs,
                systemRamMb: SystemInfo.systemMemorySize,
                supportsHdr: SystemInfo.SupportsRenderTextureFormat(RenderTextureFormat.DefaultHDR),
                supportsEs3OrCompute: SystemInfo.graphicsShaderLevel >= 30,
                isLowRamDevice: _isLowRam,
                thermalStatus: _thermalStatus,
                isPowerSaveMode: _isPowerSaveMode,
                gpuFrameMsIfDirectlyMeasured: medianGpuMs);

            var evt = BuildEventEnvelope(
                summary: output.Summary,
                recommendedTier: output.RecommendedTier,
                cancelled: false,
                failed: false,
                reason: output.ReasonEn,
                cpuFrameMs: medianCpuMs,
                cpuSource: medianCpuMs > 0f ? BenchmarkMetricSource.DIRECTLY_MEASURED : BenchmarkMetricSource.UNAVAILABLE,
                gpuFrameMs: medianGpuMs,
                gpuSource: medianGpuMs > 0f ? BenchmarkMetricSource.DIRECTLY_MEASURED : BenchmarkMetricSource.UNAVAILABLE);

            EmitProgress(1f, "COMPLETED", output.Summary.AvgFps);
            SendAndNotify(evt);
        }

        private void ApplyRepresentativeCameraSweep(float t)
        {
            if (benchmarkCamera == null) return;
            VisualValidationViewpoint[] views = VisualValidationViewpoints.DefaultSet;
            if (views == null || views.Length < 2) return;

            float scaled = t * (views.Length - 1);
            int idxA = Mathf.Clamp(Mathf.FloorToInt(scaled), 0, views.Length - 1);
            int idxB = Mathf.Clamp(idxA + 1, 0, views.Length - 1);
            float frac = scaled - idxA;

            benchmarkCamera.transform.position = Vector3.Lerp(views[idxA].position, views[idxB].position, frac);
            Vector3 look = Vector3.Lerp(views[idxA].lookAt, views[idxB].lookAt, frac);
            benchmarkCamera.transform.LookAt(look, Vector3.up);
            benchmarkCamera.fieldOfView = Mathf.Lerp(views[idxA].fieldOfView, views[idxB].fieldOfView, frac);
        }

        private void RestoreStateAfterRun()
        {
            if (_savedCamValid && benchmarkCamera != null)
            {
                benchmarkCamera.transform.position = _savedCamPos;
                benchmarkCamera.transform.rotation = _savedCamRot;
                benchmarkCamera.fieldOfView = _savedCamFov;
                _savedCamValid = false;
            }
            if (adaptiveGovernor != null) adaptiveGovernor.SetSuspended(false);
        }

        private BridgeEventEnvelope BuildEventEnvelope(
            BenchmarkFrameSummary summary,
            int recommendedTier,
            bool cancelled,
            bool failed,
            string reason,
            float cpuFrameMs = -1f,
            BenchmarkMetricSource cpuSource = BenchmarkMetricSource.UNAVAILABLE,
            float gpuFrameMs = -1f,
            BenchmarkMetricSource gpuSource = BenchmarkMetricSource.UNAVAILABLE)
        {
            float usedMb = (float)(Profiler.GetTotalAllocatedMemoryLong() / (1024.0 * 1024.0));
            float reservedMb = (float)(Profiler.GetTotalReservedMemoryLong() / (1024.0 * 1024.0));
            double refreshHz = Screen.currentResolution.refreshRateRatio.value;

            return new BridgeEventEnvelope
            {
                type = "ON_BENCHMARK_COMPLETE",
                sessionId = _sessionId,
                graphicsApi = SystemInfo.graphicsDeviceType.ToString(),
                gpuName = SystemInfo.graphicsDeviceName,
                activeQualityLevel = _testTier,
                recommendedQualityLevel = recommendedTier,
                benchmarkDurationMs = summary != null && summary.SampleCount > 0
                    ? (long)Math.Max(0f, (Time.realtimeSinceStartup - _sampleStartWallSec) * 1000f)
                    : 0L,
                benchmarkSampleFrames = summary != null ? summary.SampleCount : 0,
                benchmarkSource = "UNITY_SCENE",
                avgFps = summary != null ? summary.AvgFps : 0f,
                frameTimeMs = summary != null ? summary.AvgFrameMs : 0f,
                medianFrameMs = summary != null ? summary.MedianFrameMs : 0f,
                p95FrameMs = summary != null ? summary.P95FrameMs : 0f,
                p99FrameMs = summary != null ? summary.P99FrameMs : 0f,
                frameVarianceMs = summary != null ? summary.StdDevFrameMs : 0f,
                sustainedPacingScore = summary != null ? summary.SustainedPacingScore : 0f,
                cpuFrameMs = cpuFrameMs,
                cpuTimingSource = cpuSource.ToString(),
                gpuFrameMs = gpuFrameMs,
                gpuTimingSource = gpuSource.ToString(),
                usedMemoryMb = usedMb,
                reservedMemoryMb = reservedMb,
                systemRamMb = SystemInfo.systemMemorySize,
                deviceModel = SystemInfo.deviceModel,
                androidVersion = SystemInfo.operatingSystem,
                screenWidth = Screen.width,
                screenHeight = Screen.height,
                refreshRateHz = (float)refreshHz,
                thermalStatus = _thermalStatus,
                isPowerSaveMode = _isPowerSaveMode,
                cancelled = cancelled,
                failed = failed,
                reason = reason ?? ""
            };
        }

        private void EmitProgress(float progress, string phase, float liveFps)
        {
            OnProgress?.Invoke(progress, phase, liveFps);
            AndroidBridgeSender.SendBenchmarkProgress(_sessionId, progress, phase, liveFps);
        }

        private void SendAndNotify(BridgeEventEnvelope evt)
        {
            OnCompleted?.Invoke(evt);
            AndroidBridgeSender.Send(evt);
        }

        private void OnApplicationPause(bool pauseStatus)
        {
            if (pauseStatus && IsRunning) CancelBenchmark("paused_or_backgrounded");
        }

        private void OnApplicationFocus(bool hasFocus)
        {
            if (!hasFocus && IsRunning) CancelBenchmark("lost_focus");
        }

        private void OnLowMemory()
        {
            if (IsRunning) CancelBenchmark("low_memory_interrupt");
        }
    }
}
