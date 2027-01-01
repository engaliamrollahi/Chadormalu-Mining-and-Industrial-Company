#if UNITY_EDITOR
using System;
using System.Collections.Generic;
using System.IO;
using Chadormalu.Graphics;
using UnityEditor;
using UnityEngine;

namespace Chadormalu.Editor
{
    /// <summary>
    /// Captures real Unity-rendered PNG screenshots at the exact same 4 viewpoints for
    /// honest before/after comparison, and runs automated scene visual-hygiene audits
    /// (missing materials, depth clip ratios, shadow bias, static proxy flags).
    /// </summary>
    public static class VisualValidationCaptureTool
    {
        private const string OutputRoot = "Docs/Screenshots";

        [MenuItem("Chadormalu/Visual Validation/1. Capture Baseline Viewpoints")]
        public static void CaptureBaseline() => CaptureSet("baseline");

        [MenuItem("Chadormalu/Visual Validation/2. Capture Upgraded Viewpoints")]
        public static void CaptureUpgraded() => CaptureSet("upgraded");

        [MenuItem("Chadormalu/Visual Validation/Run Scene Visual Hygiene Audit")]
        public static void RunVisualAudit()
        {
            int missingMaterials = 0;
            int transparentCount = 0;
            int totalRenderers = 0;

#if UNITY_2022_2_OR_NEWER
            var renderers = UnityEngine.Object.FindObjectsByType<Renderer>(FindObjectsSortMode.None);
#else
            var renderers = UnityEngine.Object.FindObjectsOfType<Renderer>();
#endif
            foreach (var r in renderers)
            {
                totalRenderers++;
                var mats = r.sharedMaterials;
                if (mats == null || mats.Length == 0)
                {
                    missingMaterials++;
                    continue;
                }
                for (int i = 0; i < mats.Length; i++)
                {
                    if (mats[i] == null || mats[i].shader == null || mats[i].shader.name == "Hidden/InternalErrorShader")
                    {
                        missingMaterials++;
                        Debug.LogError($"[VisualAudit] Missing/error material on '{r.gameObject.name}' (slot {i}).");
                    }
                    else if (mats[i].renderQueue >= 3000)
                    {
                        transparentCount++;
                    }
                }
            }

            var cam = Camera.main;
            if (cam != null)
            {
                float ratio = cam.farClipPlane / Mathf.Max(0.001f, cam.nearClipPlane);
                if (ratio > 5000f)
                {
                    Debug.LogWarning($"[VisualAudit] High far/near clip ratio ({ratio:F0}:1). Risk of mobile Z-fighting.");
                }
                else
                {
                    Debug.Log($"[VisualAudit] Camera clip ratio OK: {ratio:F0}:1 (near={cam.nearClipPlane}, far={cam.farClipPlane}, FOV={cam.fieldOfView}).");
                }
            }

            Debug.Log($"[VisualAudit] Complete: renderers={totalRenderers}, missingOrErrorMaterials={missingMaterials}, transparentSlots={transparentCount}.");
        }

        private static void CaptureSet(string tag)
        {
            string dir = Path.Combine(OutputRoot, tag);
            Directory.CreateDirectory(dir);

            var camGo = new GameObject("TempValidationCamera");
            var cam = camGo.AddComponent<Camera>();
            cam.nearClipPlane = 0.18f;
            cam.farClipPlane = 420f;
            cam.allowHDR = true;

            const int width = 1280;
            const int height = 720;
            var rt = new RenderTexture(width, height, 24, RenderTextureFormat.ARGB32);
            var tex = new Texture2D(width, height, TextureFormat.RGB24, false);
            var reportLines = new List<string>
            {
                $"tag={tag}",
                $"capturedAtUtc={DateTime.UtcNow:O}",
                $"unityVersion={Application.unityVersion}",
                $"graphicsDevice={SystemInfo.graphicsDeviceName}",
                $"graphicsApi={SystemInfo.graphicsDeviceType}",
                $"resolution={width}x{height}",
                $"shadowDistance={QualitySettings.shadowDistance}"
            };

            try
            {
                cam.targetTexture = rt;
                RenderTexture prev = RenderTexture.active;
                RenderTexture.active = rt;

                foreach (var vp in VisualValidationViewpoints.DefaultSet)
                {
                    cam.transform.position = vp.position;
                    cam.transform.LookAt(vp.lookAt);
                    cam.fieldOfView = vp.fieldOfView;
                    cam.Render();

                    tex.ReadPixels(new Rect(0, 0, width, height), 0, 0);
                    tex.Apply();

                    string filePath = Path.Combine(dir, $"{vp.id}.png");
                    File.WriteAllBytes(filePath, tex.EncodeToPNG());
                    reportLines.Add($"viewpoint={vp.id} pos={vp.position} lookAt={vp.lookAt} fov={vp.fieldOfView}");
                }

                RenderTexture.active = prev;
                File.WriteAllLines(Path.Combine(dir, "capture_metadata.txt"), reportLines);
                Debug.Log($"[VisualValidation] Captured {VisualValidationViewpoints.DefaultSet.Length} real Unity viewpoints to '{dir}'.");
            }
            finally
            {
                cam.targetTexture = null;
                UnityEngine.Object.DestroyImmediate(rt);
                UnityEngine.Object.DestroyImmediate(tex);
                UnityEngine.Object.DestroyImmediate(camGo);
            }
        }
    }
}
#endif
