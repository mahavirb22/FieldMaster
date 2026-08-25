package com.fieldwise.app.data.vision

/**
 * Contract for verifying completion of a [RepairStep].
 *
 * Each step may have a different verification strategy:
 * - [LedTransitionVerifier]: checks LED state change (e.g., WAN LED turns OFF after cable disconnect).
 * - [MotionSettleVerifier]:  detects hand movement then stillness (fallback for physical actions).
 * - null: manual-only — only the "🎤 Say 'Done'" tap-confirm is available.
 *
 * The manual tap-confirm is ALWAYS available as a fallback, regardless of which
 * verifier is attached. This is the demo safety net.
 */
fun interface StepVerifier {
    /**
     * Returns true if the current [LedStates] confirm the step is complete.
     * Called on every camera frame while the step is active.
     */
    fun verify(ledStates: LedStates): Boolean
}
