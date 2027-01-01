using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Smooth third-person follow camera supporting drag orbit (yaw/pitch) and collision clamp.
    /// </summary>
    public class PocThirdPersonCamera : MonoBehaviour
    {
        public Transform target;
        public float distance = 8.5f;
        public float heightOffset = 1.7f;
        public float minPitch = 10f;
        public float maxPitch = 68f;
        public float smoothTime = 0.08f;

        private float _yaw = 25f;
        private float _pitch = 24f;
        private Vector3 _smoothVel;

        private void LateUpdate()
        {
            if (target == null) return;

            if (Input.touchCount == 1)
            {
                Touch t = Input.GetTouch(0);
                // Only orbit on touches outside bottom-left joystick region
                if (t.position.x > Screen.width * 0.30f && t.phase == TouchPhase.Moved)
                {
                    _yaw += t.deltaPosition.x * 0.22f;
                    _pitch = Mathf.Clamp(_pitch - t.deltaPosition.y * 0.16f, minPitch, maxPitch);
                }
            }
            else if (Input.GetMouseButton(1))
            {
                _yaw += Input.GetAxis("Mouse X") * 3.0f;
                _pitch = Mathf.Clamp(_pitch - Input.GetAxis("Mouse Y") * 2.5f, minPitch, maxPitch);
            }

            Vector3 pivot = target.position + Vector3.up * heightOffset;
            Quaternion orbit = Quaternion.Euler(_pitch, _yaw, 0f);
            Vector3 desiredOffset = orbit * (Vector3.back * distance);
            Vector3 desiredPos = pivot + desiredOffset;

            if (Physics.Linecast(pivot, desiredPos, out RaycastHit hit))
            {
                desiredPos = hit.point + hit.normal * 0.35f;
            }

            desiredPos.y = Mathf.Max(desiredPos.y, 0.8f);
            transform.position = Vector3.SmoothDamp(transform.position, desiredPos, ref _smoothVel, smoothTime);
            transform.LookAt(pivot);
        }
    }
}
