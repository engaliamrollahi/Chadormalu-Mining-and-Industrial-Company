using System;
using UnityEngine;

namespace Chadormalu.Environment
{
    /// <summary>
    /// Representative, parameterized layout configuration for the modular industrial solar plant.
    /// IMPORTANT: Dimensions and spacing are REPRESENTATIVE_LAYOUT_NOT_SURVEYED starter parameters
    /// for visual/performance prototyping — they are NOT derived from surveyed Chadormalu drawings.
    /// </summary>
    [CreateAssetMenu(
        fileName = "SolarPlantLayoutConfig",
        menuName = "Chadormalu/Solar Plant Layout Config")]
    public class SolarPlantLayoutConfig : ScriptableObject
    {
        public const string LayoutProvenance = "REPRESENTATIVE_LAYOUT_NOT_SURVEYED";

        [Header("PV Array Blocks (2x2 blocks, representative row spacing)")]
        [Min(1)] public int blockColumns = 2;
        [Min(1)] public int blockRows = 2;
        [Min(1)] public int rowsPerBlock = 6;
        [Min(1)] public int tablesPerRow = 3;

        [Tooltip("Center-to-center distance along east-west table axis (meters).")]
        public float tableSpacingX = 7.4f;
        [Tooltip("Row pitch along north-south axis to limit shading (meters).")]
        public float rowPitchZ = 6.2f;
        [Tooltip("Corridor width between adjacent PV blocks (meters).")]
        public float blockGapX = 10.0f;
        [Tooltip("Central service road aisle between north and south blocks (meters).")]
        public float blockGapZ = 14.0f;

        [Header("Site & Terrain Bounds")]
        public float siteHalfWidth = 62f;
        public float siteHalfDepth = 56f;
        public float terrainSize = 260f;
        public float terrainHeight = 24f;
        public float fenceSegmentLength = 6.0f;

        [Header("LOD & Mobile Shadows")]
        [Range(0.05f, 0.9f)] public float pvLod0ScreenHeight = 0.24f;
        [Range(0.01f, 0.3f)] public float pvLod1ScreenHeight = 0.045f;
        [Range(20f, 140f)] public float mobileShadowDistance = 68f;

        [Header("Balance of Plant & Context Placement")]
        public Vector3 controlBuildingPosition = new Vector3(44f, 0f, -2f);
        public Vector3 serviceVehicleProxyPosition = new Vector3(29f, 0f, 4.5f);
        public float serviceVehicleYaw = 90f;
        public Vector3 hseEngineerProxyPosition = new Vector3(24.5f, 0f, -1.8f);
        public float hseEngineerYaw = -110f;

        public Vector3[] InverterOffsetsRelativeToBlock => new[]
        {
            new Vector3(0f, 0f, 0f) // Computed per block inside SolarPlantAssembler
        };
    }
}
