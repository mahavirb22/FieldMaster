package com.fieldwise.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldwise.app.ui.components.FieldwiseCard
import com.fieldwise.app.ui.components.FieldwiseHeader
import com.fieldwise.app.ui.components.FieldwisePrimaryButton
import com.fieldwise.app.ui.components.FieldwiseSecondaryButton
import com.fieldwise.app.ui.theme.CanvasBackground
import com.fieldwise.app.ui.theme.CardShape
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SuccessGreenContainer
import com.fieldwise.app.viewmodel.GuidedRepairViewModel

import com.fieldwise.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedRepairScreen(
    onNavigateToTaskVerified: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: GuidedRepairViewModel = viewModel(),
    appViewModel: AppViewModel? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentStep = uiState.steps.getOrElse(uiState.currentStepIndex) { uiState.steps.first() }

    Scaffold(
        topBar = {
            FieldwiseHeader(
                title = "Guided Repair",
                onBackClick = onBackClick
            )
        },
        containerColor = CanvasBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(FieldwiseTheme.spacing.pagePadding),
            verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapLg)
        ) {
            // 1. Segmented Step Progress Indicator
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Step ${uiState.currentStepIndex + 1} of ${uiState.steps.size}",
                            style = FieldwiseTheme.extendedTypography.labelCaps,
                            color = SoftGraySecondary
                        )
                        Text(
                            text = currentStep.title,
                            style = FieldwiseTheme.extendedTypography.labelCaps,
                            color = CoralPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Segmented progress bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.steps.forEachIndexed { index, _ ->
                            val isActive = index <= uiState.currentStepIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(ChipShape)
                                    .background(if (isActive) CoralPrimary else OutlineBorder)
                            )
                        }
                    }
                }
            }

            // 2. Verified Action Banner Transition
            item {
                AnimatedVisibility(
                    visible = uiState.showVerificationBanner,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CardShape)
                            .background(SuccessGreenContainer)
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✅",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Action verified — Advancing step...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. Isolated Main Instruction Headline
            item {
                FieldwiseCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapSm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFFEECE9), ChipShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🔌",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CoralPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentStep.instruction,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentStep.detail,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftGraySecondary
                        )
                    }
                }
            }

            // 4. Framed "LIVE VIEW" Camera Window Placeholder
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(CoralPrimary, ChipShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE VIEW ANALYSIS",
                            style = FieldwiseTheme.extendedTypography.labelCaps,
                            color = SoftGraySecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Live View Viewport Frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.33f)
                            .clip(CardShape)
                            .background(Color(0xFF141C28))
                            .border(1.dp, OutlineBorder, CardShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // Reticle Overlay
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .drawWithContent {
                                    drawContent()
                                    drawRoundRect(
                                        color = CoralPrimary.copy(alpha = 0.6f),
                                        size = size,
                                        cornerRadius = CornerRadius(8.dp.toPx())
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🎯",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }

                        // Target Acquired Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .background(DeepNavy.copy(alpha = 0.85f), ChipShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Target Acquired • Monitoring",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (uiState.isFinalGateActive && uiState.isGateConfirming)
                                "🔄 Confirming fix... (${uiState.gateTimerSecondsRemaining}s)"
                            else
                                "🔄 Waiting for physical action...",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.isFinalGateActive && uiState.isGateConfirming) CoralPrimary else SoftGraySecondary
                        )
                    }
                }
            }

            // 5. Secondary "🎤 Say 'Done'" Voice Confirmation & Primary Action / Final Gate Prompt
            item {
                if (uiState.showUnresolvedPrompt) {
                    FieldwiseCard {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚠", color = CoralPrimary, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FINAL VERIFICATION UNCONFIRMED",
                                    style = FieldwiseTheme.extendedTypography.labelCaps,
                                    color = CoralPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Still not seeing the expected change. Retry the check, or mark this unresolved?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepNavy
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FieldwiseSecondaryButton(
                                    text = "🔄 Retry Check",
                                    onClick = { viewModel.retryGateCheck(onNavigateToTaskVerified) },
                                    modifier = Modifier.weight(1f)
                                )
                                FieldwisePrimaryButton(
                                    text = "⚠ Mark Unresolved",
                                    onClick = { viewModel.markUnresolved(appViewModel, onNavigateToTaskVerified) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    // Voice listening indicator animation
                    val voiceTransition = rememberInfiniteTransition(label = "voicePulse")
                    val voicePulse by voiceTransition.animateFloat(
                        initialValue = 0.4f, targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                        label = "voiceAlpha"
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapSm)
                    ) {
                        // Listening status indicator row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .then(
                                        if (uiState.isListeningForVoice)
                                            Modifier.background(
                                                SuccessGreen.copy(alpha = voicePulse), ChipShape
                                            )
                                        else
                                            Modifier.background(OutlineBorder, ChipShape)
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (uiState.isListeningForVoice) "Listening..." else "Tap or say 'Done' to verify",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = if (uiState.isListeningForVoice) SuccessGreen else SoftGraySecondary
                            )
                        }

                        FieldwiseSecondaryButton(
                            text = if (uiState.isListeningForVoice) "🎤 Listening... (tap to confirm)" else "🎤 Say 'Done'",
                            onClick = {
                                viewModel.simulateVoiceConfirmation(appViewModel, onNavigateToTaskVerified)
                            }
                        )

                        FieldwisePrimaryButton(
                            text = if (uiState.isFinalGateActive) "Confirming Fix..." else if (uiState.currentStepIndex < uiState.steps.size - 1) "Verify & Next Step →" else "Verify Final Step →",
                            onClick = {
                                viewModel.simulateVoiceConfirmation(appViewModel, onNavigateToTaskVerified)
                            }
                        )
                        Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.bottomClearance))
                    }
                }
            }
        }
    }
}
