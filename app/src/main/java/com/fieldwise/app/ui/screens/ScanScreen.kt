package com.fieldwise.app.ui.screens

import android.Manifest
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldwise.app.BuildConfig
import com.fieldwise.app.data.vision.LedRegionConfig
import com.fieldwise.app.data.vision.LedState
import com.fieldwise.app.data.vision.RouterDetector
import com.fieldwise.app.ui.components.FieldwiseCard
import com.fieldwise.app.ui.components.FieldwisePrimaryButton
import com.fieldwise.app.ui.theme.CardSurface
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SuccessGreenContainer
import com.fieldwise.app.viewmodel.AppViewModel
import com.fieldwise.app.viewmodel.ScanViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(
    onNavigateToDiagnosis: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: ScanViewModel = viewModel(),
    appViewModel: AppViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    // Request camera permission on first composition
    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    // Build the analyzer once; it calls viewModel.onFrameAnalyzed on every frame
    val analyzer = remember {
        RouterDetector(
            config = LedRegionConfig.default,
            onResult = { result -> viewModel.onFrameAnalyzed(result) }
        )
    }

    // Pulsing animation for "Object detected" indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(animation = tween(800), repeatMode = RepeatMode.Reverse),
        label = "alpha"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Object Camera Scanner",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White, fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text("←", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepNavy.copy(alpha = 0.8f))
            )
        },
        containerColor = DeepNavy
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {

            // ── Viewfinder area ──────────────────────────────────────────────
            Box(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.60f),
                contentAlignment = Alignment.TopCenter
            ) {
                if (cameraPermission.status.isGranted) {
                    // Real camera preview
                    CameraPreviewView(
                        modifier = Modifier.fillMaxSize(),
                        analyzer = analyzer
                    )
                } else {
                    // Placeholder when permission is denied
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF141C28)),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Camera permission required",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { cameraPermission.launchPermissionRequest() },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                            ) { Text("Grant Permission") }
                        }
                    }
                }

                // ── Detection status badge (top-left) ──
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = FieldwiseTheme.spacing.pagePadding, top = 16.dp)
                        .background(DeepNavy.copy(alpha = 0.85f), ChipShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), ChipShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).alpha(
                            if (uiState.isObjectDetected) pulseAlpha else 0.2f
                        ).background(
                            if (uiState.isObjectDetected) CoralPrimary else SoftGraySecondary, ChipShape
                        ))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isObjectDetected) "Object detected" else "Searching...",
                            style = FieldwiseTheme.extendedTypography.labelCaps,
                            color = Color.White, fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // ── Bounding-box overlay ──
                if (uiState.isObjectDetected) {
                    BoundingBoxOverlay(
                        label = uiState.detectedObjectLabel,
                        modelNumber = uiState.modelNumber,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // ── Debug overlay (debug builds only) ──
                if (BuildConfig.DEBUG && uiState.ledStates != null) {
                    LedDebugOverlay(ledStates = uiState.ledStates!!)
                }
            }

            // ── Bottom sheet panel ───────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(CardSurface)
                    .padding(FieldwiseTheme.spacing.pagePadding)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                ) {
                    // Drag handle
                    Box(modifier = Modifier.align(Alignment.CenterHorizontally)
                        .width(40.dp).height(4.dp).background(OutlineBorder, ChipShape))

                    // Header
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp)
                            .background(CoralPrimary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center) {
                            Text("FW", color = Color.White, fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.inlineGutter))
                        Text("FieldMaster", style = MaterialTheme.typography.headlineMedium,
                            color = DeepNavy, fontWeight = FontWeight.Bold)
                    }

                    // Status row
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (uiState.isObjectDetected) "Router detected" else "Scanning...",
                            style = FieldwiseTheme.extendedTypography.headlineLgMobile,
                            color = DeepNavy, fontWeight = FontWeight.Bold
                        )
                        if (uiState.isObjectDetected) {
                            Box(modifier = Modifier.size(28.dp).background(SuccessGreenContainer, ChipShape),
                                contentAlignment = Alignment.Center) {
                                Text("✓", color = SuccessGreen, fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    // Scan progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(uiState.statusText, style = MaterialTheme.typography.bodySmall,
                                color = SoftGraySecondary)
                            Text("${(uiState.scanProgress * 100).toInt()}%",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = CoralPrimary, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { uiState.scanProgress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(ChipShape),
                            color = CoralPrimary, trackColor = OutlineBorder
                        )
                    }

                    // Confidence / model details card
                    FieldwiseCard {
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("CONFIDENCE", style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = SoftGraySecondary)
                            Text(uiState.confidenceLevel,
                                style = FieldwiseTheme.extendedTypography.numericDisplay,
                                color = DeepNavy, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(OutlineBorder))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("MODEL MATCH", style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = SoftGraySecondary)
                            Text(uiState.modelMatch, style = MaterialTheme.typography.bodyMedium,
                                color = DeepNavy, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // ANALYZE button
                    FieldwisePrimaryButton(
                        text = if (uiState.isAnalyzing) "Analyzing..." else "ANALYZE →",
                        onClick = {
                            if (!uiState.isAnalyzing) {
                                viewModel.onAnalyzeClicked(
                                    appViewModel = appViewModel,
                                    onSuccess = onNavigateToDiagnosis
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Draws a dashed bounding box with coral-red corner brackets and a label tag.
 * In real mode the box tracks the detected object; in mock mode it's centered.
 */
@Composable
private fun BoundingBoxOverlay(
    label: String,
    modelNumber: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .fillMaxHeight(0.80f)
                .drawWithContent {
                    drawContent()
                    val stroke = Stroke(
                        width = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f), 0f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.8f),
                        size = size, cornerRadius = CornerRadius(14.dp.toPx()), style = stroke
                    )
                    val bLen = 20.dp.toPx(); val bStr = 4.dp.toPx()
                    // Corner brackets
                    drawLine(CoralPrimary, Offset(0f, 0f), Offset(bLen, 0f), bStr)
                    drawLine(CoralPrimary, Offset(0f, 0f), Offset(0f, bLen), bStr)
                    drawLine(CoralPrimary, Offset(size.width, 0f), Offset(size.width - bLen, 0f), bStr)
                    drawLine(CoralPrimary, Offset(size.width, 0f), Offset(size.width, bLen), bStr)
                    drawLine(CoralPrimary, Offset(0f, size.height), Offset(bLen, size.height), bStr)
                    drawLine(CoralPrimary, Offset(0f, size.height), Offset(0f, size.height - bLen), bStr)
                    drawLine(CoralPrimary, Offset(size.width, size.height), Offset(size.width - bLen, size.height), bStr)
                    drawLine(CoralPrimary, Offset(size.width, size.height), Offset(size.width, size.height - bLen), bStr)
                },
            contentAlignment = Alignment.TopCenter
        ) {
            val tagText = if (modelNumber != null) "$label • Model: $modelNumber" else label
            Box(
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .background(CoralPrimary, ChipShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⟡", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(tagText, style = FieldwiseTheme.extendedTypography.labelCaps,
                        color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Debug overlay showing classified LED states.
 * Visible only in DEBUG builds — used for calibrating [LedRegionConfig] offsets.
 * Toggle the `showDebugOverlay` state in the ViewModel to disable without removing.
 */
@Composable
private fun LedDebugOverlay(
    ledStates: com.fieldwise.app.data.vision.LedStates,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(end = 8.dp, bottom = 8.dp)
            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("🔬 LED DEBUG", color = Color.Yellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            LedDebugRow("PWR", ledStates.power)
            LedDebugRow("WAN", ledStates.wan)
            LedDebugRow("NET", ledStates.internet)
        }
    }
}

@Composable
private fun LedDebugRow(name: String, state: LedState) {
    val color = when (state) {
        LedState.GREEN -> Color.Green
        LedState.RED   -> Color.Red
        LedState.OFF   -> Color.Gray
    }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(name, color = Color.White, fontSize = 10.sp)
        Box(modifier = Modifier.size(10.dp).background(color, ChipShape))
        Text(state.name, color = color, fontSize = 10.sp)
    }
}
