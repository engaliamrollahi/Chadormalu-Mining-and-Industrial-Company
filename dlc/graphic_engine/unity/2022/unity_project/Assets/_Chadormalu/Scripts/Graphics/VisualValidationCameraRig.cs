using System;
using UnityEngine;

namespace Chadormalu.Graphics
{
    [Serializable]
    public struct ValidationViewpointSpec
    {
        public string id;
        public string label;
        public Vector3 position;
        public Vector3 lookAt;
        public float fieldOfView;

        public ValidationViewpointSpec(string id, string label, Vector3 position, Vector3 lookAt, float fieldOfView)
        {
            this.id = id;
            this.label = label;
            this.position = position;
            this.lookAt = lookAt;
            this.fieldOfView = fieldOfView;
        }
    }

    /// <summary>
    /// Defines the four exact, repeatable viewpoints used for before/after visual validation:
    /// 1. Ground-level player view.
    /// 2. Close inspection of a solar-panel row.
    /// 3. Industrial equipment inspection (inverter, transformer, cabinet).
    /// 4. Elevated overview of the solar farm.
    /// </summary>
    public static class VisualValidationViewpoints
    {
        public static readonly ValidationViewpointSpec[] DefaultSet =
        {
            new ValidationViewpointSpec(
                id: "01_ground_player_view",
                label: "Ground-Level Player View",
                position: new Vector3(29.8f, 2.3f, -5.2f),
                lookAt: new Vector3(14.0f, 1.5f, 4.0f),
                fieldOfView: 54f
            ),
            new ValidationViewpointSpec(
                id: "02_solar_row_close_inspection",
                label: "Solar Panel Row Close Inspection",
                position: new Vector3(-2.0f, 2.2f, 16.5f),
                lookAt: new Vector3(-12.0f, 1.6f, 20.5f),
                fieldOfView: 48f
            ),
            new ValidationViewpointSpec(
                id: "03_industrial_equipment_inspection",
                label: "Inverter, Transformer & Cabinet Inspection",
                position: new Vector3(15.5f, 2.8f, -2.5f),
                lookAt: new Vector3(9.5f, 1.4f, 6.2f),
                fieldOfView: 50f
            ),
            new ValidationViewpointSpec(
                id: "04_elevated_farm_overview",
                label: "Elevated Solar Farm Overview",
                position: new Vector3(58.0f, 34.0f, 52.0f),
                lookAt: new Vector3(-4.0f, 0.5f, 0.0f),
                fieldOfView: 52f
            )
        };
    }
}
