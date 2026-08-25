package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TaskVerifiedUiState(
    val jobTitle: String = "Router Troubleshooting",
    val initialProblem: String = "WAN connection failure",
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
}
