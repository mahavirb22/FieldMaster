package com.fieldwise.app.data.vision

/**
 * Verifies a step by checking that a specific LED transitions to an expected state.
 *
 * Example usage:
 * - "Disconnect cable" step: verify when [targetLed] WAN transitions to [expectedState] OFF.
 * - "Reconnect cable" step: verify when [targetLed] WAN transitions to [expectedState] GREEN.
 *
 * @param targetLed     Which LED to watch.
 * @param expectedState The state that LED must reach for this step to be verified.
 */
class LedTransitionVerifier(
    private val targetLed: TargetLed,
    private val expectedState: LedState
) : StepVerifier {

    enum class TargetLed { POWER, WAN, INTERNET }

    override fun verify(ledStates: LedStates): Boolean {
        val actual = when (targetLed) {
            TargetLed.POWER    -> ledStates.power
            TargetLed.WAN      -> ledStates.wan
            TargetLed.INTERNET -> ledStates.internet
        }
        return actual == expectedState
    }
}
