using UnityEngine;

namespace Chadormalu.Interaction
{
    /// <summary>
    /// Zero-allocation proximity scanner using OverlapSphereNonAlloc on a throttled interval.
    /// Avoids repeated GameObject.Find calls and per-frame allocations.
    /// </summary>
    public class InteractionScanner : MonoBehaviour
    {
        public float scanRadius = 5.5f;
        public float scanIntervalSeconds = 0.12f;
        public LayerMask interactableLayers = ~0;

        private readonly Collider[] _overlapBuffer = new Collider[24];
        private float _nextScanTimer;

        public IInteractable FocusedTarget { get; private set; }
        public string FocusedPrompt { get; private set; } = "";

        public void ClearFocus()
        {
            FocusedTarget = null;
            FocusedPrompt = "";
        }

        public void TickScan(Transform actor, Transform lookBasis, float dt, bool suppressed)
        {
            if (suppressed || actor == null)
            {
                ClearFocus();
                return;
            }

            _nextScanTimer -= Mathf.Max(0f, dt);
            if (_nextScanTimer > 0f) return;
            _nextScanTimer = Mathf.Max(0.05f, scanIntervalSeconds);

            Vector3 origin = actor.position + Vector3.up * 1.0f;
            Vector3 forward = lookBasis != null ? lookBasis.forward : actor.forward;
            int hitCount = Physics.OverlapSphereNonAlloc(origin, scanRadius, _overlapBuffer, interactableLayers, QueryTriggerInteraction.Collide);

            var ctx = new InteractionContext(actor.gameObject, actor.position);
            IInteractable best = null;
            float bestScore = float.NegativeInfinity;

            for (int i = 0; i < hitCount; i++)
            {
                Collider col = _overlapBuffer[i];
                if (col == null) continue;
                var candidate = col.GetComponentInParent<IInteractable>();
                if (candidate == null || !candidate.CanInteract(ctx)) continue;

                float score = InteractionTargetingMath.ComputeScore(origin, forward, candidate.InteractionPoint, candidate.InteractionRange);
                if (score > bestScore)
                {
                    bestScore = score;
                    best = candidate;
                }
            }

            FocusedTarget = best;
            FocusedPrompt = best != null ? best.GetPromptText(ctx) : "";
        }
    }
}
