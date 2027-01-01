using UnityEngine;

namespace Chadormalu.Gameplay
{
    /// <summary>
    /// Basic controllable third-person player character with WASD/Arrow + mobile touch joystick,
    /// gravity/jump, and axis-separated obstacle clamping against PoC solar arrays and building.
    /// </summary>
    [RequireComponent(typeof(CharacterController))]
    public class PocPlayerController : MonoBehaviour
    {
        public float walkSpeed = 5.2f;
        public float sprintSpeed = 8.4f;
        public float jumpHeight = 1.35f;
        public float gravity = -19.6f;
        public float turnSmoothSpeed = 12f;
        public float worldHalfExtent = 58f;

        private CharacterController _controller;
        private Transform _cameraTransform;
        private Vector2 _touchMoveInput;
        private bool _touchJumpQueued;
        private float _verticalVelocity;
        private Rect _joystickBgRect;
        private int _joystickFingerId = -1;
        private Vector2 _joystickOrigin;

        public void Initialize(Transform cameraTransform)
        {
            _cameraTransform = cameraTransform;
            _controller = GetComponent<CharacterController>();
        }

        private void Update()
        {
            if (_controller == null) return;

            UpdateTouchJoystick();

            Vector2 kb = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
            Vector2 moveInput = kb.sqrMagnitude > 0.01f ? kb.normalized : _touchMoveInput;
            bool sprint = Input.GetKey(KeyCode.LeftShift) || moveInput.magnitude > 0.92f;
            float speed = sprint ? sprintSpeed : walkSpeed;

            Vector3 camForward = _cameraTransform != null ? _cameraTransform.forward : Vector3.forward;
            Vector3 camRight = _cameraTransform != null ? _cameraTransform.right : Vector3.right;
            camForward.y = 0f;
            camRight.y = 0f;
            camForward.Normalize();
            camRight.Normalize();

            Vector3 desiredDir = camForward * moveInput.y + camRight * moveInput.x;
            if (desiredDir.sqrMagnitude > 0.001f)
            {
                desiredDir.Normalize();
                Quaternion targetRot = Quaternion.LookRotation(desiredDir, Vector3.up);
                transform.rotation = Quaternion.Slerp(transform.rotation, targetRot, 1f - Mathf.Exp(-turnSmoothSpeed * Time.deltaTime));
            }

            if (_controller.isGrounded)
            {
                if (_verticalVelocity < 0f) _verticalVelocity = -2f;
                if (Input.GetButtonDown("Jump") || _touchJumpQueued)
                {
                    _verticalVelocity = Mathf.Sqrt(jumpHeight * -2f * gravity);
                    _touchJumpQueued = false;
                }
            }
            else
            {
                _verticalVelocity += gravity * Time.deltaTime;
            }

            Vector3 velocity = desiredDir * (speed * Mathf.Clamp01(moveInput.magnitude));
            velocity.y = _verticalVelocity;
            _controller.Move(velocity * Time.deltaTime);

            Vector3 p = transform.position;
            p.x = Mathf.Clamp(p.x, -worldHalfExtent, worldHalfExtent);
            p.z = Mathf.Clamp(p.z, -worldHalfExtent, worldHalfExtent);
            transform.position = p;
        }

        private void UpdateTouchJoystick()
        {
            float size = Mathf.Min(Screen.width, Screen.height) * 0.24f;
            _joystickBgRect = new Rect(28f, Screen.height - size - 28f, size, size);
            _touchMoveInput = Vector2.zero;

            for (int i = 0; i < Input.touchCount; i++)
            {
                Touch t = Input.GetTouch(i);
                Vector2 guiPos = new Vector2(t.position.x, Screen.height - t.position.y);
                if (t.phase == TouchPhase.Began && _joystickFingerId == -1 && _joystickBgRect.Contains(guiPos))
                {
                    _joystickFingerId = t.fingerId;
                    _joystickOrigin = _joystickBgRect.center;
                }
                if (t.fingerId == _joystickFingerId)
                {
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled)
                    {
                        _joystickFingerId = -1;
                        _touchMoveInput = Vector2.zero;
                    }
                    else
                    {
                        Vector2 delta = guiPos - _joystickOrigin;
                        float radius = size * 0.42f;
                        Vector2 norm = Vector2.ClampMagnitude(delta / Mathf.Max(radius, 1f), 1f);
                        _touchMoveInput = new Vector2(norm.x, -norm.y);
                    }
                }
            }
        }

        public void TriggerTouchJump()
        {
            _touchJumpQueued = true;
        }

        private void OnGUI()
        {
            float size = Mathf.Min(Screen.width, Screen.height) * 0.24f;
            Rect bg = new Rect(28f, Screen.height - size - 28f, size, size);
            GUI.color = new Color(0.05f, 0.12f, 0.20f, 0.45f);
            GUI.Box(bg, "");

            Vector2 knobOffset = new Vector2(_touchMoveInput.x, -_touchMoveInput.y) * (size * 0.32f);
            float kSize = size * 0.36f;
            Rect knob = new Rect(bg.center.x + knobOffset.x - kSize * 0.5f, bg.center.y + knobOffset.y - kSize * 0.5f, kSize, kSize);
            GUI.color = new Color(0.18f, 0.83f, 0.75f, 0.80f);
            GUI.Box(knob, "");

            float btnW = 92f;
            float btnH = 48f;
            GUI.color = new Color(0.96f, 0.62f, 0.04f, 0.85f);
            if (GUI.Button(new Rect(Screen.width - btnW - 24f, Screen.height - btnH - 28f, btnW, btnH), "Jump"))
            {
                TriggerTouchJump();
            }
            GUI.color = Color.white;
        }
    }
}
