package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.data.persistence.JobSession
import com.fieldwise.app.data.persistence.VerificationMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class JobReportUiState(
    val reportId: String = "FW-8492-B",
    val taskName: String = "Router Troubleshooting",
    val modelNumber: String? = null,
    val problemStatement: String = "WAN connection failure",
    val evidenceSummary: String = "4 observations",
    val actionsVerified: String = "4/4 camera-verified",
    val resultStatus: String = "Issue resolved",
    val elapsedTime: String = "02:47",
    val outcome: JobOutcome = JobOutcome.RESOLVED,
    val summaryNotes: String = "All diagnostic checks processed. Final verification gate evaluated camera feed.",
    val stampStatus: String = "STATUS: ✓ VERIFIED"
)

class JobReportViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(JobReportUiState())
    val uiState: StateFlow<JobReportUiState> = _uiState.asStateFlow()

    fun loadSession(session: JobSession) {
        val seconds = (session.elapsedMs / 1000) % 60
        val minutes = (session.elapsedMs / 1000) / 60
        val formattedTime = String.format("%02d:%02d", minutes, seconds)

        val cameraCount = session.completedSteps.count { it.verificationMethod == VerificationMethod.AUTO_VISION }
        val manualCount = session.completedSteps.count { it.verificationMethod != VerificationMethod.AUTO_VISION }
        val totalCount = session.completedSteps.size

        val actionsText = if (manualCount > 0) {
            "$cameraCount/$totalCount camera-verified, $manualCount/$totalCount manually confirmed"
        } else {
            "$totalCount/$totalCount camera-verified"
        }

        val stamp = when (session.outcome) {
            JobOutcome.RESOLVED -> "STATUS: ✓ VERIFIED"
            JobOutcome.MANUALLY_CONFIRMED -> "STATUS: ✓ MANUALLY CONFIRMED"
            JobOutcome.ESCALATED -> "STATUS: ⚠ ESCALATED — NOT CONFIRMED"
        }

        val notes = when (session.outcome) {
            JobOutcome.RESOLVED -> "All repair steps completed and camera-verified via final HSV LED verification gate. Target operational parameters restored."
            JobOutcome.MANUALLY_CONFIRMED -> "Repair steps completed with manual technician confirmation. Final gate confirmed target LED operational states via camera."
            JobOutcome.ESCALATED -> "Standard repair steps executed, but final verification gate failed to confirm target LED states. Unresolved fault escalated to tier-2 support."
        }

        _uiState.value = JobReportUiState(
            reportId = session.id.takeLast(8).uppercase(),
            taskName = session.objectName,
            modelNumber = session.modelNumber,
            problemStatement = session.diagnosedProblem,
            evidenceSummary = "${session.evidenceList.size} observations",
            actionsVerified = actionsText,
            resultStatus = session.result,
            elapsedTime = formattedTime,
            outcome = session.outcome,
            summaryNotes = notes,
            stampStatus = stamp
        )
    }
}
