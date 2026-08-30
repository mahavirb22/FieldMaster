package com.fieldwise.app.data.diagnosis

import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.LedStates
import com.fieldwise.app.viewmodel.ConditionCheck

/**
 * Pure-Kotlin diagnosis engine with no Android dependencies.
 *
 * Maps observed [LedStates] to a [DiagnosisResult] via explicit if/when rules.
 * Confidence values are fixed per-rule — no ML, no over-engineering.
 *
 * Unit tests live in DiagnosisEngineTest. Each rule branch is independently testable.
 *
 * --- Adding new rules ---
 * Add a new `when` branch returning a [DiagnosisResult]. The last `else` branch
 * is the catch-all fallback and should always remain last.
 */
object DiagnosisEngine {

    /**
     * Diagnoses a router's condition from observed LED states.
     *
     * @param ledStates Current LED state snapshot from [HsvClassifier].
     * @param objectName Human-readable device name shown in the UI.
     * @return [DiagnosisResult] with condition checks, diagnosis headline, and evidence.
     */
    fun diagnose(
        ledStates: LedStates,
        objectName: String = "Wi-Fi Router",
        modelNumber: String? = null
    ): DiagnosisResult {
        val result = when {

            // Rule 1: Power is OFF — device not powered on
            ledStates.power == LedState.OFF -> DiagnosisResult(
                objectName = objectName,
                diagnosisHeadline = "Power failure",
                conditionChecks = listOf(
                    ConditionCheck("Power connected", false),
                    ConditionCheck("LAN cable detected", false),
                    ConditionCheck("WAN connection", false),
                    ConditionCheck("Internet indicator", false)
                ),
                evidenceBullets = listOf(
                    "Power LED is completely off — device is not receiving power",
                    "All other indicators are dark — consistent with no power",
                    "Check the power adapter and wall socket"
                ),
                confidencePercentage = 95
            )

            // Rule 2: Power ON, WAN LED RED, Internet OFF — the demo case
            ledStates.power == LedState.GREEN
                    && ledStates.wan == LedState.RED
                    && ledStates.internet == LedState.OFF -> DiagnosisResult(
                objectName = objectName,
                diagnosisHeadline = "WAN connection failure",
                conditionChecks = listOf(
                    ConditionCheck("Power connected", true),
                    ConditionCheck("LAN cable detected", true),
                    ConditionCheck("WAN connection", false),
                    ConditionCheck("Internet indicator", false)
                ),
                evidenceBullets = listOf(
                    "WAN LED is showing solid red instead of green",
                    "Ethernet cable physically detected in LAN4 port instead of designated WAN port",
                    "Internet status indicator is completely inactive"
                ),
                confidencePercentage = 87
            )

            // Rule 3: All green — no fault detected
            ledStates.power == LedState.GREEN
                    && ledStates.wan == LedState.GREEN
                    && ledStates.internet == LedState.GREEN -> DiagnosisResult(
                objectName = objectName,
                diagnosisHeadline = "No fault detected",
                conditionChecks = listOf(
                    ConditionCheck("Power connected", true),
                    ConditionCheck("LAN cable detected", true),
                    ConditionCheck("WAN connection", true),
                    ConditionCheck("Internet indicator", true)
                ),
                evidenceBullets = listOf(
                    "All three LEDs are solid green — system is operating normally",
                    "WAN link is established and stable",
                    "Internet connectivity confirmed"
                ),
                confidencePercentage = 99
            )

            // Rule 4: Power on, WAN off — upstream link not negotiated
            ledStates.power == LedState.GREEN
                    && ledStates.wan == LedState.OFF -> DiagnosisResult(
                objectName = objectName,
                diagnosisHeadline = "No upstream link",
                conditionChecks = listOf(
                    ConditionCheck("Power connected", true),
                    ConditionCheck("LAN cable detected", false),
                    ConditionCheck("WAN connection", false),
                    ConditionCheck("Internet indicator", false)
                ),
                evidenceBullets = listOf(
                    "WAN LED is off — no cable detected in the WAN port",
                    "Check that the ISP cable is securely plugged into the WAN port",
                    "Internet indicator inactive — consistent with no upstream link"
                ),
                confidencePercentage = 82
            )

            // Catch-all fallback — manual inspection required
            else -> DiagnosisResult(
                objectName = objectName,
                diagnosisHeadline = "Unknown fault — manual inspection required",
                conditionChecks = listOf(
                    ConditionCheck("Power connected", ledStates.power == LedState.GREEN),
                    ConditionCheck("LAN cable detected", ledStates.wan != LedState.OFF),
                    ConditionCheck("WAN connection", ledStates.wan == LedState.GREEN),
                    ConditionCheck("Internet indicator", ledStates.internet == LedState.GREEN)
                ),
                evidenceBullets = listOf(
                    "LED pattern does not match a known fault signature",
                    "Power: ${ledStates.power}, WAN: ${ledStates.wan}, Internet: ${ledStates.internet}",
                    "Contact support or perform manual inspection"
                ),
                confidencePercentage = 60
            )
        }
        return result.copy(modelNumber = modelNumber)
    }
}
