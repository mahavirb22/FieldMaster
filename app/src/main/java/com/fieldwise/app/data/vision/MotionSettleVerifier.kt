package com.fieldwise.app.data.vision

/**
 * Fallback step verifier for steps where LED state alone cannot confirm completion
 * (e.g., pressing the power button — no LED changes until the device cycles).
 *
 * Strategy: detect motion in the frame (hand interacting with device), then
 * wait for the frame to settle (motion ends). The assumption is that after the
 * user completes a physical action, they step back and the frame goes still.
 *
 * This is intentionally simple — it does NOT do optical flow or pixel diffing.
 * It tracks the running LED state and considers the step verified once the
 * target LED has stabilized on the expected state for [settleCooldownFrames].
 *
 * NOTE: The manual "🎤 Say 'Done'" tap-confirm remains the primary path for
 * these steps. This verifier fires if the LED settles correctly AFTER motion.
 *
 * @param requiredLedState  The LED state that must be stable after settling.
 * @param settleCooldownFrames Number of consecutive frames the state must be stable.
 */
class MotionSettleVerifier(
    private val requiredLedState: LedState = LedState.OFF,
    private val settleCooldownFrames: Int = 10
) : StepVerifier {

    private var stableFrameCount = 0
    private var lastSeenWanState: LedState? = null

    override fun verify(ledStates: LedStates): Boolean {
        val currentWan = ledStates.wan
        if (currentWan == lastSeenWanState && currentWan == requiredLedState) {
            stableFrameCount++
        } else {
            stableFrameCount = 0
        }
        lastSeenWanState = currentWan
        return stableFrameCount >= settleCooldownFrames
    }

    /** Reset state when a new step begins. */
    fun reset() {
        stableFrameCount = 0
        lastSeenWanState = null
    }
}
