package com.fieldwise.app.data.vision

import android.graphics.RectF

/**
 * Result emitted by the RouterDetector after processing a camera frame.
 *
 * @param boundingBox Detected object bounding box in normalized image coordinates (0..1).
 * @param label       Human-readable label (e.g., "ROUTER").
 * @param confidence  Detection confidence in [0, 1].
 * @param ledStates   LED states sampled from sub-regions within the bounding box. Null
 *                    if the LED classifier has not yet run (e.g., object just detected).
 */
data class DetectionResult(
    val boundingBox: RectF,
    val label: String,
    val confidence: Float,
    val ledStates: LedStates? = null,
    val recognizedText: String? = null,
    val modelNumber: String? = null
)
