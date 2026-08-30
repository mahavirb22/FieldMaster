package com.fieldwise.app.data.vision

import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.viewmodel.AppViewModel
import com.fieldwise.app.viewmodel.GuidedRepairViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FinalVerificationGateTest {

    @Test
    fun `final gate resolves to MANUALLY_CONFIRMED when manual steps were used and all LEDs match green`() {
        val viewModel = GuidedRepairViewModel()
        val appViewModel = AppViewModel()
        var completedCalled = false

        val greenStates = LedStates(
            power = LedState.GREEN,
            wan = LedState.GREEN,
            internet = LedState.GREEN
        )
        val offStates = LedStates(power = LedState.GREEN, wan = LedState.OFF, internet = LedState.OFF)

        // Complete steps 1-4
        viewModel.onFrameAnalyzed(offStates, appViewModel) { } // Step 1 (Auto WAN OFF)
        viewModel.onFrameAnalyzed(greenStates, appViewModel) { } // Step 2 (Auto WAN GREEN)
        viewModel.simulateVoiceConfirmation(appViewModel) { } // Step 3 (Manual Power Cycle)
        viewModel.onFrameAnalyzed(greenStates, appViewModel) { } // Step 4 (Auto Internet GREEN -> triggers gate)

        // Verify final gate is active
        assertTrue(viewModel.uiState.value.isFinalGateActive)
        assertTrue(viewModel.uiState.value.isGateConfirming)

        // Camera frame analyzed during gate with all green LEDs
        viewModel.onFrameAnalyzed(greenStates, appViewModel) {
            completedCalled = true
        }

        assertTrue(completedCalled)
        assertEquals(JobOutcome.MANUALLY_CONFIRMED, appViewModel.activeJobSession.value?.outcome)
    }

    @Test
    fun `markUnresolved sets outcome to ESCALATED and navigates`() {
        val viewModel = GuidedRepairViewModel()
        val appViewModel = AppViewModel()
        var completedCalled = false

        // Simulate confirmation through to final step
        for (i in 1..4) {
            viewModel.simulateVoiceConfirmation(appViewModel) { }
        }

        assertTrue(viewModel.uiState.value.isFinalGateActive)

        // User marks unresolved
        viewModel.markUnresolved(appViewModel) {
            completedCalled = true
        }

        assertTrue(completedCalled)
        assertEquals(JobOutcome.ESCALATED, appViewModel.activeJobSession.value?.outcome)
        assertEquals("ESCALATED — NOT RESOLVED", appViewModel.activeJobSession.value?.result)
    }

    @Test
    fun `retryGateCheck resets gate confirming state`() {
        val viewModel = GuidedRepairViewModel()
        val appViewModel = AppViewModel()

        for (i in 1..4) {
            viewModel.simulateVoiceConfirmation(appViewModel) { }
        }

        // Retry gate check
        viewModel.retryGateCheck { }

        assertTrue(viewModel.uiState.value.isGateConfirming)
        assertFalse(viewModel.uiState.value.showUnresolvedPrompt)
        assertEquals(15, viewModel.uiState.value.gateTimerSecondsRemaining)
    }
}
