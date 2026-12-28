#if UNITY_EDITOR
using System;
using System.IO;
using Chadormalu.Gameplay;
using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEngine;
using UnityEngine.Rendering;

namespace Chadormalu.Editor
{
    public static class BuildAndroidExport
    {
        private const string ExportPath = "../unity_export";
        private const string PocScenePath = "Assets/_Chadormalu/Scenes/ChadormaluPoc.unity";

        [MenuItem("Chadormalu/Build PoC Scene Objects")]
        public static void BuildPocSceneObjects()
        {
            var builder = UnityEngine.Object.FindFirstObjectByType<PocSceneBuilder>();
            if (builder == null)
            {
                var go = new GameObject("AndroidBridge");
                go.AddComponent<Chadormalu.Bridge.AndroidBridgeReceiver>();
                go.AddComponent<Chadormalu.Graphics.QualityTierApplier>();
                builder = go.AddComponent<PocSceneBuilder>();
                go.AddComponent<PocBootstrap>();
            }
            builder.BuildIfNeeded();
        }

        [MenuItem("Chadormalu/Export Android unityLibrary")]
        public static void ExportUnityLibrary()
        {
            PlayerSettings.colorSpace = ColorSpace.Linear;
            PlayerSettings.SetGraphicsAPIs(BuildTarget.Android, new[] { GraphicsDeviceType.Vulkan, GraphicsDeviceType.OpenGLES3 });
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel24;
            PlayerSettings.Android.targetSdkVersion = (AndroidSdkVersions)36;
            PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            EditorUserBuildSettings.exportAsGoogleAndroidProject = true;
            EditorUserBuildSettings.buildAppBundle = false;

            string fullExport = Path.GetFullPath(Path.Combine(Application.dataPath, "..", ExportPath));
            Directory.CreateDirectory(fullExport);

            var options = new BuildPlayerOptions
            {
                scenes = new[] { PocScenePath },
                locationPathName = fullExport,
                target = BuildTarget.Android,
                options = BuildOptions.AcceptExternalModificationsToPlayer
            };

            BuildReport report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != BuildResult.Succeeded)
            {
                throw new Exception($"Unity Android export failed: {report.summary.result} ({report.summary.totalErrors} errors)");
            }
            Debug.Log($"[Chadormalu] Exported unityLibrary to {fullExport} in {report.summary.totalTime.TotalSeconds:F1}s");
        }
    }
}
#endif
