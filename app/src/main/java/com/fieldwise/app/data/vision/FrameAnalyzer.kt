package com.fieldwise.app.data.vision

import androidx.camera.core.ImageAnalysis

/**
 * SAM interface wrapping CameraX ImageAnalysis.Analyzer.
 * Implement this to plug any frame-level processor into the camera pipeline
 * without modifying ScanScreen or CameraManager.
 *
 * TODO (Stage C): RouterDetector implements this interface.
 */
fun interface FrameAnalyzer : ImageAnalysis.Analyzer
