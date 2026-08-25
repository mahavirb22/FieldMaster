package com.fieldwise.app.data.vision

/**
 * Discrete LED state classifications produced by HsvClassifier.
 *
 * Named constants rather than raw hue ranges so calibration is done here,
 * not scattered through logic code.
 */
enum class LedState {
    /** LED is emitting in the green hue range — connection nominal. */
    GREEN,

    /** LED is emitting in the red/amber hue range — fault indicator. */
    RED,

    /** No significant light emission detected — LED is off or occluded. */
    OFF
}
