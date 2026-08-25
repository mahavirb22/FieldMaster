package com.fieldwise.app.data.vision

/**
 * Aggregated LED state snapshot for a router.
 *
 * Three standard indicator LEDs are classified:
 *  - [power]    : device power / system health
 *  - [wan]      : WAN / upstream connection
 *  - [internet] : end-to-end internet connectivity
 *
 * Default state is OFF for all, representing "not yet classified".
 */
data class LedStates(
    val power: LedState = LedState.OFF,
    val wan: LedState = LedState.OFF,
    val internet: LedState = LedState.OFF
)
