package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class JobReportUiState(
    val reportId: String = "FW-8492-B",
    val taskName: String = "Router Troubleshooting",
    val problemStatement: String = "WAN connection failure",
    val evidenceSummary: String = "4 observations",
    val actionsVerified: String = "4/4 verified",
    val resultStatus: String = "Issue resolved",
    val elapsedTime: String = "02:47",
    val summaryNotes: String = "All diagnostic checks passed. System restored to normal operational parameters. Client notified via automated SMS.",
    val stampStatus: String = "STATUS: VERIFIED"
)

class JobReportViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(JobReportUiState())
    val uiState: StateFlow<JobReportUiState> = _uiState.asStateFlow()
}
