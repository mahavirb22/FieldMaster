package com.fieldwise.app.viewmodel

import android.graphics.RectF
import androidx.lifecycle.ViewModel
import com.fieldwise.app.data.diagnosis.DiagnosisEngine
import com.fieldwise.app.data.vision.DetectionResult
import com.fieldwise.app.data.vision.LedRegionConfig
import com.fieldwise.app.data.vision.LedStates
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * UI State for the Object Scanner screen.
 *
 * [boundingBox] is in normalized coordinates [0,1] relative to the camera frame.
 * The overlay composable maps this to screen pixels.
 */
data class ScanUiState(
    val isObjectDetected: Boolean = false,
    val detectedObjectLabel: String = "ROUTER",
    val modelMatch: String = "Scanning...",
    val confidenceLevel: String = "—",
    val scanProgress: Float = 0f,
    val statusText: String = "Point camera at router",
    val isAnalyzing: Boolean = false,
    val boundingBox: RectF? = null,
    val ledStates: LedStates? = null,
    val modelNumber: String? = null,
    // Mock fallback: show a centered bounding box when no real detection is available
    val useMockDetection: Boolean = true
)

/**
 * Interface contract for ScanViewModel.
 * The UI layer depends on this interface — the real CameraX/ML Kit implementation
 * can be dropped in without structural UI changes.
 */
interface IScanViewModel {
    val uiState: StateFlow<ScanUiState>
    fun onFrameAnalyzed(result: DetectionResult?)
    fun onAnalyzeClicked(appViewModel: AppViewModel, onSuccess: () -> Unit)
    fun setMockMode(enabled: Boolean)
}

/**
 * Default implementation of [IScanViewModel].
 *
 * In mock mode (default): shows the hardcoded router bounding box so the demo
 * works without a physical device. In real mode: consumes [DetectionResult] from
 * [RouterDetector] via [onFrameAnalyzed].
 */
class ScanViewModel : ViewModel(), IScanViewModel {

    private val _uiState = MutableStateFlow(ScanUiState())
    override val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    /**
     * Called on every camera frame by [RouterDetector].
     * Updates bounding box, LED state, and recognized model number in the UI state.
     * Null result = no object detected in this frame.
     */
    override fun onFrameAnalyzed(result: DetectionResult?) {
        if (result == null) {
            _uiState.update {
                it.copy(
                    isObjectDetected = false,
                    statusText = "Searching for router...",
                    scanProgress = 0f,
                    boundingBox = null,
                    modelNumber = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isObjectDetected = true,
                    detectedObjectLabel = result.label,
                    confidenceLevel = "${(result.confidence * 100).toInt()}%",
                    scanProgress = result.confidence,
                    statusText = "Router detected — scanning indicators...",
                    boundingBox = result.boundingBox,
                    ledStates = result.ledStates,
                    modelNumber = result.modelNumber ?: it.modelNumber,
                    useMockDetection = false,
                    modelMatch = result.modelNumber ?: result.label
                )
            }
        }
    }

    /**
     * Called when the user taps "ANALYZE".
     * Runs [DiagnosisEngine] on real LED states (or falls back to mock demo data)
     * and stores the result in [appViewModel] for the Diagnosis screen to consume.
     */
    override fun onAnalyzeClicked(appViewModel: AppViewModel, onSuccess: () -> Unit) {
        _uiState.update { it.copy(isAnalyzing = true) }

        val currentState = _uiState.value
        val leds = currentState.ledStates
        val model = currentState.modelNumber

        val result = if (leds != null) {
            // Real path: use detected LED states & OCR model number
            DiagnosisEngine.diagnose(leds, "Wi-Fi Router", modelNumber = model)
        } else {
            // Mock fallback: use the demo WAN-failure scenario
            DiagnosisEngine.diagnose(
                com.fieldwise.app.data.vision.LedStates(
                    power    = com.fieldwise.app.data.vision.LedState.GREEN,
                    wan      = com.fieldwise.app.data.vision.LedState.RED,
                    internet = com.fieldwise.app.data.vision.LedState.OFF
                ),
                "Wi-Fi Router",
                modelNumber = model
            )
        }

        appViewModel.setDiagnosisResult(result)
        _uiState.update { it.copy(isAnalyzing = false) }
        onSuccess()
    }

    override fun setMockMode(enabled: Boolean) {
        _uiState.update { state ->
            if (enabled) {
                state.copy(
                    useMockDetection = true,
                    isObjectDetected = true,
                    detectedObjectLabel = "ROUTER",
                    modelMatch = "eero Pro 6E",
                    confidenceLevel = "High",
                    scanProgress = 0.85f,
                    statusText = "Scanning indicators..."
                )
            } else {
                state.copy(useMockDetection = false)
            }
        }
    }
}
