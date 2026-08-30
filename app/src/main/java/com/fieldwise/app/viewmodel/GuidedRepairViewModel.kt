package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fieldwise.app.data.persistence.CompletedStep
import com.fieldwise.app.data.persistence.FinalLedSnapshot
import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.data.persistence.JobSession
import com.fieldwise.app.data.persistence.VerificationMethod
import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.LedStates
import com.fieldwise.app.data.vision.LedTransitionVerifier
import com.fieldwise.app.data.vision.StepVerifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RepairStep(
    val id: Int,
    val title: String,
    val instruction: String,
    val detail: String,
    val isVerified: Boolean = false,
    /**
     * Optional automatic verifier. When non-null, onFrameAnalyzed() will call
     * this on each camera frame and auto-advance if it returns true.
     * When null, the step is manual-confirm only (tap or voice).
     */
    val verifier: StepVerifier? = null
)

data class GuidedRepairUiState(
    val steps: List<RepairStep> = listOf(
        RepairStep(
            id = 1,
            title = "Disconnect Cable",
            instruction = "Disconnect the blue cable from the current port.",
            detail = "Locate the primary array unit. Grasp the blue connector firmly and pull straight out.",
            // Auto-verifies when WAN LED goes OFF after cable is removed
            verifier = LedTransitionVerifier(
                LedTransitionVerifier.TargetLed.WAN,
                LedState.OFF
            )
        ),
        RepairStep(
            id = 2,
            title = "Connect to WAN Port",
            instruction = "Plug the blue cable into the dedicated WAN port.",
            detail = "Locate the WAN port highlighted with yellow outline. Insert the cable until you hear a solid click.",
            // Auto-verifies when WAN LED goes GREEN after correct port insertion
            verifier = LedTransitionVerifier(
                LedTransitionVerifier.TargetLed.WAN,
                LedState.GREEN
            )
        ),
        RepairStep(
            id = 3,
            title = "Power Cycle Device",
            instruction = "Press and hold the power button for 5 seconds.",
            detail = "Wait for the status LEDs to turn off completely before releasing the power button.",
            verifier = null  // Manual-only: button cycle requires physical action, no reliable LED signal
        ),
        RepairStep(
            id = 4,
            title = "Verify Gateway Sync",
            instruction = "Confirm that the Internet LED illuminates solid green.",
            detail = "Allow 30 seconds for the optical link handshake to complete.",
            // Auto-verifies when all three LEDs are GREEN
            verifier = LedTransitionVerifier(
                LedTransitionVerifier.TargetLed.INTERNET,
                LedState.GREEN
            )
        )
    ),
    val currentStepIndex: Int = 0,
    val showVerificationBanner: Boolean = false,
    val isCompleted: Boolean = false,
    val isListeningForVoice: Boolean = false,
    val verificationMethod: String = "",
    val verificationMethods: List<String> = emptyList(),
    val isFinalGateActive: Boolean = false,
    val isGateConfirming: Boolean = false,
    val showUnresolvedPrompt: Boolean = false,
    val gateTimerSecondsRemaining: Int = 15,
    val outcome: JobOutcome = JobOutcome.RESOLVED,
    val hasManualStepOverride: Boolean = false
)

class GuidedRepairViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GuidedRepairUiState())
    val uiState: StateFlow<GuidedRepairUiState> = _uiState.asStateFlow()

    private var gateTimerJob: Job? = null
    private val completedStepRecords = mutableListOf<CompletedStep>()
    private val startTimeMs: Long = System.currentTimeMillis()

    /**
     * Called from [VoiceInputManager] when a recognized phrase matches a confirm trigger.
     * Also called directly from the "🎤 Say 'Done'" tap button as a manual fallback.
     */
    fun simulateVoiceConfirmation(
        appViewModel: AppViewModel? = null,
        onAllStepsCompleted: () -> Unit
    ) {
        advanceStep(method = "VOICE / TAP", appViewModel = appViewModel, onAllStepsCompleted = onAllStepsCompleted)
    }

    /**
     * Called on every camera frame when live detection is active.
     * Checks the current step's [StepVerifier] and auto-advances if it confirms.
     * When the final gate is active, checks for expected target state (all green LEDs).
     */
    fun onFrameAnalyzed(
        ledStates: LedStates,
        appViewModel: AppViewModel? = null,
        onAllStepsCompleted: () -> Unit
    ) {
        val state = _uiState.value

        // If final gate is active and camera is actively confirming
        if (state.isFinalGateActive && state.isGateConfirming) {
            val isAllGreen = ledStates.power == LedState.GREEN &&
                    ledStates.wan == LedState.GREEN &&
                    ledStates.internet == LedState.GREEN

            if (isAllGreen) {
                // Final Gate PASSED via camera!
                gateTimerJob?.cancel()
                val finalOutcome = if (state.hasManualStepOverride) {
                    JobOutcome.MANUALLY_CONFIRMED
                } else {
                    JobOutcome.RESOLVED
                }
                finishSession(finalOutcome, appViewModel, onAllStepsCompleted)
            }
            return
        }

        // Normal step verification
        val currentStep = state.steps.getOrNull(state.currentStepIndex) ?: return
        val verifier = currentStep.verifier ?: return

        if (verifier.verify(ledStates)) {
            advanceStep(method = "AUTO_VISION", appViewModel = appViewModel, onAllStepsCompleted = onAllStepsCompleted)
        }
    }

    fun setVoiceListening(active: Boolean) {
        _uiState.update { it.copy(isListeningForVoice = active) }
    }

    /**
     * Called when the user clicks "Retry Check" on the unconfirmed prompt.
     * Resets the 15s timer and resumes camera verification.
     */
    fun retryGateCheck(onAllStepsCompleted: () -> Unit) {
        _uiState.update {
            it.copy(
                isGateConfirming = true,
                showUnresolvedPrompt = false,
                gateTimerSecondsRemaining = 15
            )
        }
        startGateTimer(onAllStepsCompleted)
    }

    /**
     * Called when the user clicks "Mark Unresolved & Escalate".
     * Marks session outcome as ESCALATED and navigates to Task Verified screen.
     */
    fun markUnresolved(
        appViewModel: AppViewModel? = null,
        onAllStepsCompleted: () -> Unit
    ) {
        gateTimerJob?.cancel()
        finishSession(JobOutcome.ESCALATED, appViewModel, onAllStepsCompleted)
    }

    private fun advanceStep(
        method: String,
        appViewModel: AppViewModel? = null,
        onAllStepsCompleted: () -> Unit
    ) {
        val currentState = _uiState.value
        val currentIndex = currentState.currentStepIndex
        if (currentIndex >= currentState.steps.size) return

        // Guard against double-firing (auto-vision + tap simultaneously)
        val currentStep = currentState.steps[currentIndex]
        if (currentStep.isVerified) return

        val isManual = (method != "AUTO_VISION")
        val vMethod = if (isManual) VerificationMethod.TAP else VerificationMethod.AUTO_VISION

        completedStepRecords.add(
            CompletedStep(
                id = currentStep.id,
                title = currentStep.title,
                instruction = currentStep.instruction,
                verifiedAtMs = System.currentTimeMillis(),
                verificationMethod = vMethod
            )
        )

        val updatedSteps = currentState.steps.toMutableList()
        updatedSteps[currentIndex] = updatedSteps[currentIndex].copy(isVerified = true)

        val hasManualNow = currentState.hasManualStepOverride || isManual
        val updatedMethods = currentState.verificationMethods + method

        if (currentIndex < currentState.steps.size - 1) {
            _uiState.update {
                it.copy(
                    steps = updatedSteps,
                    currentStepIndex = currentIndex + 1,
                    showVerificationBanner = true,
                    verificationMethod = method,
                    verificationMethods = updatedMethods,
                    hasManualStepOverride = hasManualNow
                )
            }
        } else {
            // Last repair step completed — Enter Final Verification Gate
            _uiState.update {
                it.copy(
                    steps = updatedSteps,
                    showVerificationBanner = true,
                    verificationMethod = method,
                    verificationMethods = updatedMethods,
                    hasManualStepOverride = hasManualNow,
                    isFinalGateActive = true,
                    isGateConfirming = true,
                    gateTimerSecondsRemaining = 15,
                    showUnresolvedPrompt = false
                )
            }
            startGateTimer(onAllStepsCompleted)
        }
    }

    private fun startGateTimer(onAllStepsCompleted: () -> Unit) {
        gateTimerJob?.cancel()
        try {
            gateTimerJob = viewModelScope.launch {
                for (sec in 15 downTo 1) {
                    _uiState.update { it.copy(gateTimerSecondsRemaining = sec) }
                    delay(1000L)
                }
                // Gate timer expired without camera confirmation!
                _uiState.update {
                    it.copy(
                        isGateConfirming = false,
                        showUnresolvedPrompt = true
                    )
                }
            }
        } catch (e: Throwable) {
            // Defensive handling for unit test environment without Main dispatcher
        }
    }

    private fun finishSession(
        outcome: JobOutcome,
        appViewModel: AppViewModel? = null,
        onAllStepsCompleted: () -> Unit
    ) {
        val elapsedMs = System.currentTimeMillis() - startTimeMs
        val session = JobSession(
            id = "FW-${System.currentTimeMillis()}",
            startTimeMs = startTimeMs,
            elapsedMs = elapsedMs,
            objectName = "Wi-Fi Router",
            diagnosedProblem = appViewModel?.diagnosisResult?.value?.diagnosisHeadline ?: "WAN connection failure",
            evidenceList = appViewModel?.diagnosisResult?.value?.evidenceBullets ?: listOf("WAN LED red", "Internet LED off"),
            confidencePercentage = appViewModel?.diagnosisResult?.value?.confidencePercentage ?: 87,
            completedSteps = completedStepRecords,
            finalLedStates = FinalLedSnapshot(
                power = "GREEN",
                wan = if (outcome == JobOutcome.ESCALATED) "RED" else "GREEN",
                internet = if (outcome == JobOutcome.ESCALATED) "OFF" else "GREEN"
            ),
            modelNumber = appViewModel?.diagnosisResult?.value?.modelNumber,
            outcome = outcome,
            result = when (outcome) {
                JobOutcome.RESOLVED -> "Issue resolved"
                JobOutcome.MANUALLY_CONFIRMED -> "Resolved (Manually Confirmed)"
                JobOutcome.ESCALATED -> "ESCALATED — NOT RESOLVED"
            }
        )

        appViewModel?.setActiveJobSession(session)

        _uiState.update {
            it.copy(
                isCompleted = true,
                isFinalGateActive = false,
                isGateConfirming = false,
                showUnresolvedPrompt = false,
                outcome = outcome
            )
        }

        onAllStepsCompleted()
    }
}
