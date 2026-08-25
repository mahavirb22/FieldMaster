package com.fieldwise.app.ui.screens

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.fieldwise.app.data.vision.FrameAnalyzer
import java.util.concurrent.Executors

/**
 * Composable that embeds a CameraX live preview via [PreviewView].
 *
 * Sets up two CameraX use cases:
 * - [Preview]       → feeds the [PreviewView] surface.
 * - [ImageAnalysis] → feeds frames to [analyzer] with STRATEGY_KEEP_ONLY_LATEST
 *   backpressure, ensuring slow ML processing never blocks the preview.
 *
 * Camera binding is scoped to the [LocalLifecycleOwner] and automatically
 * released on composition disposal.
 *
 * @param modifier   Modifier applied to the underlying [PreviewView].
 * @param analyzer   Optional [FrameAnalyzer] to attach for object/LED detection.
 *                   Pass null to display live preview only (no analysis).
 */
@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    analyzer: FrameAnalyzer? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }

            val imageAnalysis = analyzer?.let { frameAnalyzer ->
                ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imageAnalysis ->
                        imageAnalysis.setAnalyzer(cameraExecutor, frameAnalyzer)
                    }
            }

            val useCases = listOfNotNull(preview, imageAnalysis).toTypedArray()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    *useCases
                )
            } catch (e: Exception) {
                // Log in debug; don't crash the app
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
