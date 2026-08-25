package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fieldwise.app.data.vision.DetectionResult
import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.LedStates
import com.fieldwise.app.data.vision.LedTransitionVerifier
import com.fieldwise.app.data.vision.StepVerifier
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
    val verificationMethod: String = ""
)

class GuidedRepairViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GuidedRepairUiState())
    val uiState: StateFlow<GuidedRepairUiState> = _uiState.asStateFlow()

    /**
     * Called from [VoiceInputManager] when a recognized phrase matches a confirm trigger.
     * Also called directly from the "🎤 Say 'Done'" tap button as a manual fallback.
     */
    fun simulateVoiceConfirmation(onAllStepsCompleted: () -> Unit) {
        advanceStep(method = "VOICE / TAP", onAllStepsCompleted = onAllStepsCompleted)
    }

    /**
     * Called on every camera frame when live detection is active.
     * Checks the current step's [StepVerifier] and auto-advances if it confirms.
     */
    fun onFrameAnalyzed(ledStates: LedStates, onAllStepsCompleted: () -> Unit) {
        val currentStep = _uiState.value.steps.getOrNull(_uiState.value.currentStepIndex) ?: return
        val verifier = currentStep.verifier ?: return

        if (verifier.verify(ledStates)) {
            advanceStep(method = "AUTO_VISION", onAllStepsCompleted = onAllStepsCompleted)
        }
    }

    fun setVoiceListening(active: Boolean) {
        _uiState.update { it.copy(isListeningForVoice = active) }
    }

    private fun advanceStep(method: String, onAllStepsCompleted: () -> Unit) {
        val currentState = _uiState.value
        val currentIndex = currentState.currentStepIndex
        if (currentIndex >= currentState.steps.size) return

        // Guard against double-firing (auto-vision + tap simultaneously)
        val currentStep = currentState.steps[currentIndex]
        if (currentStep.isVerified) return

        val updatedSteps = currentState.steps.toMutableList()
        updatedSteps[currentIndex] = updatedSteps[currentIndex].copy(isVerified = true)

        if (currentIndex < currentState.steps.size - 1) {
            _uiState.update {
                it.copy(
                    steps = updatedSteps,
                    currentStepIndex = currentIndex + 1,
                    showVerificationBanner = true,
                    verificationMethod = method
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    steps = updatedSteps,
                    showVerificationBanner = true,
                    isCompleted = true,
                    verificationMethod = method
                )
            }
            viewModelScope.launch {
                onAllStepsCompleted()
            }
        }
    }
}
