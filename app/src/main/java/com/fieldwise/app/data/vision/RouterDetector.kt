package com.fieldwise.app.data.vision

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.YuvImage
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import java.io.ByteArrayOutputStream

/**
 * CameraX [FrameAnalyzer] that:
 * 1. Runs ML Kit Object Detection (STREAM_MODE) on each frame.
 * 2. Finds the first detected object (router) and extracts its bounding box.
 * 3. Invokes [HsvClassifier] on the configured LED sub-regions.
 * 4. Emits a [DetectionResult] via [onResult].
 *
 * Uses STRATEGY_KEEP_ONLY_LATEST backpressure (configured in CameraManager) so
 * slow ML frames never block the preview.
 *
 * @param config   LED region configuration — tune against physical device.
 * @param onResult Callback invoked on the main thread with each detection result.
 *                 Called with null when no object is detected in the frame.
 */
class RouterDetector(
    private val config: LedRegionConfig = LedRegionConfig.default,
    private val onResult: (DetectionResult?) -> Unit
) : FrameAnalyzer {

    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableMultipleObjects()
        .build()

    private val detector = ObjectDetection.getClient(options)

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        detector.process(inputImage)
            .addOnSuccessListener { detectedObjects ->
                if (detectedObjects.isEmpty()) {
                    onResult(null)
                } else {
                    // Take the first (highest-confidence) detected object as the router
                    val obj = detectedObjects.first()
                    val imgWidth  = imageProxy.width.toFloat()
                    val imgHeight = imageProxy.height.toFloat()

                    // Normalize bounding box to [0,1] coordinates
                    val boundingBox = RectF(
                        obj.boundingBox.left   / imgWidth,
                        obj.boundingBox.top    / imgHeight,
                        obj.boundingBox.right  / imgWidth,
                        obj.boundingBox.bottom / imgHeight
                    )

                    // Attempt LED classification using a bitmap crop of the frame
                    val ledStates = tryClassifyLeds(imageProxy, boundingBox)

                    val label = obj.labels.firstOrNull()?.text ?: "ROUTER"
                    val confidence = obj.labels.firstOrNull()?.confidence ?: 0.85f

                    onResult(
                        DetectionResult(
                            boundingBox = boundingBox,
                            label = label.uppercase(),
                            confidence = confidence,
                            ledStates = ledStates
                        )
                    )
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    /**
     * Converts the YUV ImageProxy to a Bitmap and runs the HSV classifier.
     * Returns null if conversion fails (defensive — never crashes the analyzer).
     */
    private fun tryClassifyLeds(imageProxy: ImageProxy, boundingBox: RectF): LedStates? {
        return try {
            val bitmap = imageProxy.toBitmap() ?: return null
            HsvClassifier.classifyFromBoundingBox(bitmap, boundingBox, config)
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Converts a YUV_420_888 [ImageProxy] to an ARGB [Bitmap].
 * Returns null if the image format is unsupported.
 */
private fun ImageProxy.toBitmap(): Bitmap? {
    val image = this.image ?: return null
    if (image.format != ImageFormat.YUV_420_888) return null

    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)
    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)

    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, width, height), 85, out)
    val bytes = out.toByteArray()
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}
