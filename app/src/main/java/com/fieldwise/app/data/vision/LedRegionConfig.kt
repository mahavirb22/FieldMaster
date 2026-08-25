package com.fieldwise.app.data.vision

/**
 * Configures the relative position and size of each LED sampling region
 * within the detected bounding box. All values are in [0, 1] relative to
 * the bounding box dimensions.
 *
 * Default values are calibrated for a generic mesh router (eero Pro 6E style).
 * Tune these against your physical demo device using the debug overlay on the
 * Scan screen (enabled automatically in debug builds via BuildConfig.DEBUG).
 *
 * @param offsetX  Horizontal offset from left edge of bounding box (0 = left, 1 = right).
 * @param offsetY  Vertical offset from top edge of bounding box (0 = top, 1 = bottom).
 * @param width    Sampling region width as fraction of bounding box width.
 * @param height   Sampling region height as fraction of bounding box height.
 */
data class LedRegion(
    val offsetX: Float,
    val offsetY: Float,
    val width: Float = 0.06f,
    val height: Float = 0.04f
)

/**
 * Full LED region configuration for a router model.
 * Override [default] with router-specific values when you have calibration data.
 */
data class LedRegionConfig(
    val power: LedRegion,
    val wan: LedRegion,
    val internet: LedRegion
) {
    companion object {
        /**
         * Default calibration for a typical mesh router (eero / TP-Link Deco style).
         * LEDs are typically arranged vertically on the left side of the device,
         * roughly at 15%, 22%, and 29% down from the top of the bounding box.
         *
         * CALIBRATION TIP: enable the debug overlay on the Scan screen (debug builds)
         * to see the sampled regions drawn on the live viewfinder, then adjust these
         * offsets until each region tightly wraps its target LED.
         */
        val default = LedRegionConfig(
            power    = LedRegion(offsetX = 0.08f, offsetY = 0.15f),
            wan      = LedRegion(offsetX = 0.08f, offsetY = 0.22f),
            internet = LedRegion(offsetX = 0.08f, offsetY = 0.29f)
        )
    }
}
