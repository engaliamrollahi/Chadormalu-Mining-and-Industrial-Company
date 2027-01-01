using UnityEngine;

namespace Chadormalu.InputSystem
{
    /// <summary>
    /// Zero-allocation snapshot of player input sampled once per frame.
    /// Cleared automatically on pause, focus loss, or disable so controls never stick.
    /// </summary>
    public struct PlayerInputState
    {
        public Vector2 Move;          // Normalized/clamped [-1..1] XZ move stick (x=strafe/steer, y=forward/throttle)
        public Vector2 LookDelta;     // Accumulated look delta for this frame (degrees before sensitivity)
        public bool SprintHeld;
        public bool JumpPressed;      // Edge-triggered per frame
        public bool InteractPressed;  // Edge-triggered per frame
        public bool CancelPressed;    // Edge-triggered (Android back / Esc)

        public void ClearAll()
        {
            Move = Vector2.zero;
            LookDelta = Vector2.zero;
            SprintHeld = false;
            JumpPressed = false;
            InteractPressed = false;
            CancelPressed = false;
        }

        public void ConsumeEdgeTriggers()
        {
            LookDelta = Vector2.zero;
            JumpPressed = false;
            InteractPressed = false;
            CancelPressed = false;
        }
    }

    /// <summary>
    /// Mobile-first touch input handler providing:
    /// - Left-side virtual thumbstick (floating or fixed anchor) for walk/run or vehicle drive/steer.
    /// - Right-side drag zone for smooth camera orbit with adjustable sensitivity.
    /// - Action button triggers (Sprint, Jump, Interact/Exit) usable by uGUI/IMGUI buttons.
    /// - Optional Unity Editor keyboard/mouse fallback for desktop testing.
    /// - Guaranteed state reset on OnApplicationPause / OnApplicationFocus / OnDisable.
    /// </summary>
    public class MobileTouchInput : MonoBehaviour
    {
        [Header("Touch Layout (normalized screen coordinates)")]
        [Range(0.25f, 0.55f)] public float moveZoneMaxX = 0.45f;
        [Range(40f, 160f)] public float joystickRadiusPx = 90f;
        [Range(0.05f, 0.35f)] public float joystickDeadZone = 0.14f;

        [Header("Look Sensitivity")]
        [Range(0.2f, 3.0f)] public float cameraSensitivity = 1.0f;
        [Range(0.04f, 0.5f)] public float touchDegreesPerPixel = 0.18f;
        public bool invertLookY = false;

        [Header("Sprint Threshold")]
        [Range(0.6f, 0.99f)] public float autoSprintStickThreshold = 0.92f;
        public bool allowAutoSprintOnFullStick = false;

        [Header("Editor Fallback")]
        public bool enableEditorKeyboardFallback = true;

        private PlayerInputState _state;
        private int _moveFingerId = -1;
        private int _lookFingerId = -1;
        private Vector2 _moveOriginPx;
        private Vector2 _moveCurrentPx;
        private bool _sprintButtonHeld;
        private bool _jumpQueued;
        private bool _interactQueued;
        private bool _cancelQueued;
        private bool _isPausedOrUnfocused;
        private bool _showTouchStickVisual;

        public PlayerInputState Current => _state;
        public bool IsUsingTouchStick => _moveFingerId != -1;
        public Vector2 MoveStickOriginPx => _moveOriginPx;
        public Vector2 MoveStickCurrentPx => _moveCurrentPx;
        public bool ShowTouchStickVisual => _showTouchStickVisual;
        public bool IsPausedOrUnfocused => _isPausedOrUnfocused;

        public void SetCameraSensitivity(float value)
        {
            cameraSensitivity = Mathf.Clamp(value, 0.2f, 3.0f);
        }

        public void SetSprintHeld(bool held)
        {
            _sprintButtonHeld = !_isPausedOrUnfocused && held;
        }

        public void QueueJump()
        {
            if (!_isPausedOrUnfocused) _jumpQueued = true;
        }

        public void QueueInteract()
        {
            if (!_isPausedOrUnfocused) _interactQueued = true;
        }

        public void QueueCancel()
        {
            if (!_isPausedOrUnfocused) _cancelQueued = true;
        }

        /// <summary>
        /// Clears all active fingers, queued buttons, and cached vectors.
        /// Safe to call anytime (pause, focus loss, scene transition, enter/exit vehicle).
        /// </summary>
        public void ResetInputState()
        {
            _moveFingerId = -1;
            _lookFingerId = -1;
            _moveOriginPx = Vector2.zero;
            _moveCurrentPx = Vector2.zero;
            _sprintButtonHeld = false;
            _jumpQueued = false;
            _interactQueued = false;
            _cancelQueued = false;
            _showTouchStickVisual = false;
            _state.ClearAll();
        }

        private void Update()
        {
            if (_isPausedOrUnfocused)
            {
                _state.ClearAll();
                return;
            }

            _state.ConsumeEdgeTriggers();

            Vector2 move = Vector2.zero;
            Vector2 look = Vector2.zero;

            SampleTouches(ref move, ref look);

#if UNITY_EDITOR || UNITY_STANDALONE
            if (enableEditorKeyboardFallback)
            {
                SampleDesktopFallback(ref move, ref look);
            }
#endif

            float mag = move.magnitude;
            if (mag > 1f) move /= mag;
            if (mag < joystickDeadZone) move = Vector2.zero;

            _state.Move = move;
            _state.LookDelta = look * cameraSensitivity;
            _state.SprintHeld = _sprintButtonHeld
                || (allowAutoSprintOnFullStick && mag >= autoSprintStickThreshold)
                || (enableEditorKeyboardFallback && UnityEngine.Input.GetKey(KeyCode.LeftShift));

            _state.JumpPressed = _jumpQueued;
            _state.InteractPressed = _interactQueued;
            _state.CancelPressed = _cancelQueued || UnityEngine.Input.GetKeyDown(KeyCode.Escape);

            _jumpQueued = false;
            _interactQueued = false;
            _cancelQueued = false;
        }

        private void SampleTouches(ref Vector2 move, ref Vector2 look)
        {
            int count = UnityEngine.Input.touchCount;
            float splitX = Screen.width * moveZoneMaxX;
            bool moveAlive = false;
            bool lookAlive = false;

            for (int i = 0; i < count; i++)
            {
                Touch t = UnityEngine.Input.GetTouch(i);

                if (t.phase == TouchPhase.Began)
                {
                    if (_moveFingerId == -1 && t.position.x <= splitX && t.position.y <= Screen.height * 0.85f)
                    {
                        _moveFingerId = t.fingerId;
                        _moveOriginPx = t.position;
                        _moveCurrentPx = t.position;
                        _showTouchStickVisual = true;
                        moveAlive = true;
                    }
                    else if (_lookFingerId == -1 && t.position.x > splitX)
                    {
                        _lookFingerId = t.fingerId;
                        lookAlive = true;
                    }
                    continue;
                }

                if (t.fingerId == _moveFingerId)
                {
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled)
                    {
                        _moveFingerId = -1;
                        _showTouchStickVisual = false;
                    }
                    else
                    {
                        Vector2 delta = t.position - _moveOriginPx;
                        Vector2 clamped = Vector2.ClampMagnitude(delta, joystickRadiusPx);
                        _moveCurrentPx = _moveOriginPx + clamped;
                        move = clamped / Mathf.Max(1f, joystickRadiusPx);
                        moveAlive = true;
                    }
                }
                else if (t.fingerId == _lookFingerId)
                {
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled)
                    {
                        _lookFingerId = -1;
                    }
                    else
                    {
                        float dy = invertLookY ? t.deltaPosition.y : -t.deltaPosition.y;
                        look.x += t.deltaPosition.x * touchDegreesPerPixel;
                        look.y += dy * touchDegreesPerPixel;
                        lookAlive = true;
                    }
                }
            }

            if (_moveFingerId != -1 && !moveAlive)
            {
                _moveFingerId = -1;
                _showTouchStickVisual = false;
            }
            if (_lookFingerId != -1 && !lookAlive)
            {
                _lookFingerId = -1;
            }
        }

#if UNITY_EDITOR || UNITY_STANDALONE
        private void SampleDesktopFallback(ref Vector2 move, ref Vector2 look)
        {
            if (_moveFingerId == -1)
            {
                float h = 0f;
                float v = 0f;
                if (UnityEngine.Input.GetKey(KeyCode.A) || UnityEngine.Input.GetKey(KeyCode.LeftArrow)) h -= 1f;
                if (UnityEngine.Input.GetKey(KeyCode.D) || UnityEngine.Input.GetKey(KeyCode.RightArrow)) h += 1f;
                if (UnityEngine.Input.GetKey(KeyCode.S) || UnityEngine.Input.GetKey(KeyCode.DownArrow)) v -= 1f;
                if (UnityEngine.Input.GetKey(KeyCode.W) || UnityEngine.Input.GetKey(KeyCode.UpArrow)) v += 1f;
                if (Mathf.Abs(h) > 0.01f || Mathf.Abs(v) > 0.01f)
                {
                    move = new Vector2(h, v);
                }
            }

            if (_lookFingerId == -1 && UnityEngine.Input.GetMouseButton(1))
            {
                float dy = invertLookY ? UnityEngine.Input.GetAxis("Mouse Y") : -UnityEngine.Input.GetAxis("Mouse Y");
                look.x += UnityEngine.Input.GetAxis("Mouse X") * 3.0f;
                look.y += dy * 3.0f;
            }

            if (UnityEngine.Input.GetKeyDown(KeyCode.Space)) _jumpQueued = true;
            if (UnityEngine.Input.GetKeyDown(KeyCode.E) || UnityEngine.Input.GetKeyDown(KeyCode.F)) _interactQueued = true;
        }
#endif

        private void OnApplicationPause(bool pauseStatus)
        {
            _isPausedOrUnfocused = pauseStatus;
            if (pauseStatus) ResetInputState();
        }

        private void OnApplicationFocus(bool hasFocus)
        {
            _isPausedOrUnfocused = !hasFocus;
            if (!hasFocus) ResetInputState();
        }

        private void OnDisable()
        {
            ResetInputState();
        }
    }
}
