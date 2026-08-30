package com.fieldwise.app.viewmodel

import androidx.lifecycle.ViewModel
import com.fieldwise.app.data.diagnosis.DiagnosisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConditionCheck(
    val label: String,
    val passed: Boolean
)

data class DiagnosisUiState(
    val objectName: String = "Wi-Fi Router",
    val modelNumber: String? = null,
    val conditionChecks: List<ConditionCheck> = listOf(
        ConditionCheck("Power connected", true),
        ConditionCheck("LAN cable detected", true),
        ConditionCheck("WAN connection", false),
        ConditionCheck("Internet indicator", false)
    ),
    val confidencePercentage: Int = 87,
    val diagnosisHeadline: String = "WAN connection failure",
    val evidenceBullets: List<String> = listOf(
        "WAN LED is showing solid red instead of green",
        "Ethernet cable physically detected in LAN4 port instead of designated WAN port",
        "Internet status indicator is completely inactive"
    )
)

class DiagnosisViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DiagnosisUiState())
    val uiState: StateFlow<DiagnosisUiState> = _uiState.asStateFlow()

    /**
     * Loads a real [DiagnosisResult] produced by [DiagnosisEngine].
     * Called from the NavGraph after ScanViewModel stores the result in AppViewModel.
     * If never called, the mock default state from [DiagnosisUiState] is used as a
     * demo fallback.
     */
    fun loadResult(result: DiagnosisResult) {
        _uiState.value = DiagnosisUiState(
            objectName            = result.objectName,
            modelNumber           = result.modelNumber,
            conditionChecks       = result.conditionChecks,
            confidencePercentage  = result.confidencePercentage,
            diagnosisHeadline     = result.diagnosisHeadline,
            evidenceBullets       = result.evidenceBullets
        )
    }
}
