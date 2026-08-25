package com.fieldwise.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fieldwise.app.data.JobItem
import com.fieldwise.app.data.persistence.JobSession
import com.fieldwise.app.data.persistence.JobSessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val userName: String = "Field Engineer",
    val userRole: String = "Senior Systems Technician",
    val recentJobs: List<JobItem> = emptyList(),
    val activeTab: Int = 0
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JobSessionRepository(application)

    // Seed mock jobs shown before any real sessions are saved
    private val mockJobs = listOf(
        JobItem("JOB-9042", "Enterprise Router Inspection", "Today, 14:30 PM", "Server Room B"),
        JobItem("JOB-9041", "Optic Switch Calibration", "Yesterday, 11:15 AM", "Data Center North"),
        JobItem("JOB-9039", "Base Station Gateway Sync", "2026-08-20, 09:45 AM", "Tower Site 44")
    )

    private val _uiState = MutableStateFlow(HomeUiState(recentJobs = mockJobs))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initialize()
            repository.sessions.collect { sessions ->
                val realJobs = sessions.map { it.toJobItem() }
                // Show real jobs first, then mock jobs padded up to 5 total
                val combined = realJobs + mockJobs.take((5 - realJobs.size).coerceAtLeast(0))
                _uiState.update { it.copy(recentJobs = combined) }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(activeTab = tabIndex) }
    }

    private fun JobSession.toJobItem(): JobItem {
        val fmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
        val timeStr = fmt.format(Date(startTimeMs))
        val elapsedMin = elapsedMs / 60000
        return JobItem(
            id = id,
            title = diagnosedProblem.replaceFirstChar { it.uppercase() },
            timestamp = "$timeStr · ${elapsedMin}m elapsed",
            location = objectName,
            status = "Verified"
        )
    }
}
