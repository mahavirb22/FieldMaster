package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import com.fieldwise.app.data.diagnosis.DiagnosisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Activity-scoped ViewModel for passing data between Scan and Diagnosis screens
 * without serializing to NavArguments.
 *
 * Obtained via `viewModel<AppViewModel>()` in both ScanScreen and DiagnosisScreen
 * (both share the same instance when scoped to the same Activity's ViewModelStore).
 *
 * Also holds the latest [JobSession] built during a GuidedRepair run so JobReport
 * can display real data.
 */
import com.fieldwise.app.data.persistence.JobSession

class AppViewModel : ViewModel() {

    private val _diagnosisResult = MutableStateFlow<DiagnosisResult?>(null)
    val diagnosisResult: StateFlow<DiagnosisResult?> = _diagnosisResult.asStateFlow()

    private val _activeJobSession = MutableStateFlow<JobSession?>(null)
    val activeJobSession: StateFlow<JobSession?> = _activeJobSession.asStateFlow()

    fun setDiagnosisResult(result: DiagnosisResult) {
        _diagnosisResult.value = result
    }

    fun clearDiagnosisResult() {
        _diagnosisResult.value = null
    }

    fun setActiveJobSession(session: JobSession) {
        _activeJobSession.value = session
    }

    fun clearActiveJobSession() {
        _activeJobSession.value = null
    }
}
