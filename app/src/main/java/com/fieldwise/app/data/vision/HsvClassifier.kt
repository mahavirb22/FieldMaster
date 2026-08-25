package com.fieldwise.app.data.vision

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF

/**
 * Classifies the state of each LED by sampling pixels within configured regions
 * and converting them to HSV color space.
 *
 * This is pure Kotlin with no Android UI dependencies, making it fully unit-testable.
 *
 * --- Calibration Constants ---
 * Adjust these named constants to match the physical LED characteristics
 * of your demo router without changing any logic code.
 */
object HsvClassifier {

    // --- HSV Hue Range Constants (degrees, 0–360) ---

    /** Upper bound of the red hue range (red wraps around 0°/360°). */
    private const val HUE_RED_MAX = 15f

    /** Lower bound of the second red segment (red also occupies ~345°–360°). */
    private const val HUE_RED_WRAP_MIN = 345f

    /** Lower bound of the green hue range. */
    private const val HUE_GREEN_MIN = 85f

    /** Upper bound of the green hue range. */
    private const val HUE_GREEN_MAX = 165f

    // --- Saturation / Value Thresholds ---

    /** Minimum saturation for a pixel to be considered "colored" (not white/gray). */
    private const val SAT_MIN = 0.35f

    /** Minimum value (brightness) for a pixel to be considered "lit". */
    private const val VAL_MIN = 0.30f

    /** Fraction of sampled pixels that must agree on a color for a confident call. */
    private const val AGREEMENT_THRESHOLD = 0.45f

    /**
     * Classifies the LED state for a single [region] within [bitmap].
     *
     * The region coordinates are absolute pixel values within the bitmap.
     * Use [classifyFromBoundingBox] for the normalized-coordinate version.
     *
     * @param bitmap Source image (from CameraX ImageProxy converted to Bitmap).
     * @param region Pixel-space rectangle to sample.
     * @return Classified [LedState].
     */
    fun classify(bitmap: Bitmap, region: RectF): LedState {
        val left   = (region.left.coerceIn(0f, bitmap.width.toFloat() - 1)).toInt()
        val top    = (region.top.coerceIn(0f, bitmap.height.toFloat() - 1)).toInt()
        val right  = (region.right.coerceIn(left.toFloat() + 1, bitmap.width.toFloat())).toInt()
        val bottom = (region.bottom.coerceIn(top.toFloat() + 1, bitmap.height.toFloat())).toInt()

        val hsv = FloatArray(3)
        var redCount   = 0
        var greenCount = 0
        var totalSampled = 0

        // Sample a grid within the region for efficiency (skip every 2nd pixel)
        val step = 2
        for (y in top until bottom step step) {
            for (x in left until right step step) {
                val pixel = bitmap.getPixel(x, y)
                Color.colorToHSV(pixel, hsv)
                val h = hsv[0]
                val s = hsv[1]
                val v = hsv[2]

                totalSampled++

                // Skip dark / achromatic pixels — they are not meaningful for LED classification
                if (s < SAT_MIN || v < VAL_MIN) continue

                when {
                    h <= HUE_RED_MAX || h >= HUE_RED_WRAP_MIN -> redCount++
                    h in HUE_GREEN_MIN..HUE_GREEN_MAX          -> greenCount++
                }
            }
        }

        if (totalSampled == 0) return LedState.OFF
        val total = totalSampled.toFloat()

        return when {
            greenCount / total >= AGREEMENT_THRESHOLD -> LedState.GREEN
            redCount   / total >= AGREEMENT_THRESHOLD -> LedState.RED
            else                                       -> LedState.OFF
        }
    }

    /**
     * Convenience overload: classifies all three LEDs from a normalized bounding box.
     *
     * @param bitmap      Full camera frame bitmap.
     * @param boundingBox Detected object bounding box in normalized coordinates [0,1].
     * @param config      LED region configuration (offsets relative to bounding box).
     * @return Aggregated [LedStates] for power, WAN, and internet LEDs.
     */
    fun classifyFromBoundingBox(
        bitmap: Bitmap,
        boundingBox: RectF,
        config: LedRegionConfig = LedRegionConfig.default
    ): LedStates {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        val boxW = (boundingBox.right - boundingBox.left) * bw
        val boxH = (boundingBox.bottom - boundingBox.top) * bh
        val boxLeft = boundingBox.left * bw
        val boxTop  = boundingBox.top * bh

        fun regionToRect(led: LedRegion): RectF {
            val x = boxLeft + led.offsetX * boxW
            val y = boxTop  + led.offsetY * boxH
            val w = led.width * boxW
            val h = led.height * boxH
            return RectF(x, y, x + w, y + h)
        }

        return LedStates(
            power    = classify(bitmap, regionToRect(config.power)),
            wan      = classify(bitmap, regionToRect(config.wan)),
            internet = classify(bitmap, regionToRect(config.internet))
        )
    }
}
