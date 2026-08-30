package com.fieldwise.app.data.diagnosis

import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.LedStates
import com.fieldwise.app.viewmodel.ConditionCheck

/**
 * Result produced by [DiagnosisEngine.diagnose].
 *
 * Mirrors the fields needed by [DiagnosisUiState] so the ViewModel can
 * load this directly without any further transformation.
 */
data class DiagnosisResult(
    val objectName: String,
    val diagnosisHeadline: String,
    val conditionChecks: List<ConditionCheck>,
    val evidenceBullets: List<String>,
    val confidencePercentage: Int,
    val modelNumber: String? = null
)
