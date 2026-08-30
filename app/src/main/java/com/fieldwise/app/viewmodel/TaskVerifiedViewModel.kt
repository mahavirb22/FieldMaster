package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.data.persistence.JobSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TaskVerifiedUiState(
    val jobTitle: String = "Router Troubleshooting",
    val initialProblem: String = "WAN connection failure",
    val outcome: JobOutcome = JobOutcome.RESOLVED,
    val escalationSubtitle: String? = null,
    val verifiedActions: List<String> = listOf(
        "Cable removed",
        "Correct port identified",
        "Cable reconnected",
        "Router restarted"
    ),
    val finalVerifications: List<String> = listOf(
        "WAN LED",
        "Internet LED",
        "Connection restored"
    ),
    val aiConfidence: Int = 94,
    val statusText: String = "RESOLVED"
)

class TaskVerifiedViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TaskVerifiedUiState())
    val uiState: StateFlow<TaskVerifiedUiState> = _uiState.asStateFlow()

    fun loadSession(session: JobSession) {
        val actions = session.completedSteps.map {
            "${it.title} [${it.verificationMethod.name}]"
        }

        when (session.outcome) {
            JobOutcome.ESCALATED -> {
                _uiState.value = TaskVerifiedUiState(
                    jobTitle = session.objectName,
                    initialProblem = session.diagnosedProblem,
                    outcome = JobOutcome.ESCALATED,
                    escalationSubtitle = "Standard fix applied correctly, but the expected state was not confirmed. Recommend escalating to a technician or replacing the affected hardware.",
                    verifiedActions = actions,
                    finalVerifications = listOf(
                        "Power LED: GREEN",
                        "WAN LED: RED (UNCONFIRMED)",
                        "Internet LED: OFF (UNCONFIRMED)"
                    ),
                    aiConfidence = session.confidencePercentage,
                    statusText = "ESCALATED — UNRESOLVED"
                )
            }
            JobOutcome.MANUALLY_CONFIRMED -> {
                _uiState.value = TaskVerifiedUiState(
                    jobTitle = session.objectName,
                    initialProblem = session.diagnosedProblem,
                    outcome = JobOutcome.MANUALLY_CONFIRMED,
                    escalationSubtitle = null,
                    verifiedActions = actions,
                    finalVerifications = listOf(
                        "Power LED: GREEN",
                        "WAN LED: GREEN (CAMERA CONFIRMED)",
                        "Internet LED: GREEN (CAMERA CONFIRMED)"
                    ),
                    aiConfidence = session.confidencePercentage,
                    statusText = "RESOLVED (MANUAL OVERRIDE)"
                )
            }
            JobOutcome.RESOLVED -> {
                _uiState.value = TaskVerifiedUiState(
                    jobTitle = session.objectName,
                    initialProblem = session.diagnosedProblem,
                    outcome = JobOutcome.RESOLVED,
                    escalationSubtitle = null,
                    verifiedActions = actions,
                    finalVerifications = listOf(
                        "Power LED: GREEN",
                        "WAN LED: GREEN",
                        "Internet LED: GREEN"
                    ),
                    aiConfidence = session.confidencePercentage,
                    statusText = "RESOLVED"
                )
            }
        }
    }
}
