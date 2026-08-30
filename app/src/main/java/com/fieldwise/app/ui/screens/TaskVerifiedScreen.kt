package com.fieldwise.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldwise.app.ui.components.ConfidenceGauge
import com.fieldwise.app.ui.components.FieldwiseCard
import com.fieldwise.app.ui.components.FieldwiseHeader
import com.fieldwise.app.ui.components.FieldwisePrimaryButton
import com.fieldwise.app.ui.theme.CanvasBackground
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SuccessGreenContainer
import com.fieldwise.app.viewmodel.TaskVerifiedViewModel

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskVerifiedScreen(
    onNavigateToJobReport: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: TaskVerifiedViewModel = viewModel(),
    appViewModel: AppViewModel? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeSession by (appViewModel?.activeJobSession?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) })

    LaunchedEffect(activeSession) {
        activeSession?.let { session ->
            viewModel.loadSession(session)
        }
    }

    Scaffold(
        topBar = {
            FieldwiseHeader(
                title = "Verification Complete",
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
            // 1. Navy Badge Header & Job Title
            item {
                val isEscalated = uiState.outcome == JobOutcome.ESCALATED
                val isManual = uiState.outcome == JobOutcome.MANUALLY_CONFIRMED

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .background(DeepNavy, ChipShape)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(
                                        if (isEscalated) CoralPrimary.copy(alpha = 0.2f) else SuccessGreenContainer,
                                        ChipShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isEscalated) "⚠" else "✓",
                                    color = if (isEscalated) CoralPrimary else SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isEscalated -> "ESCALATED — NOT RESOLVED"
                                    isManual -> "TASK VERIFIED (MANUAL OVERRIDE)"
                                    else -> "TASK VERIFIED"
                                },
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.stackGapMd))
                    Text(
                        text = uiState.jobTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.escalationSubtitle != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.escalationSubtitle!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGraySecondary,
                            modifier = Modifier.padding(horizontal = 16.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // 2. Summary Card
            item {
                FieldwiseCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                    ) {
                        // Initial Problem
                        Column {
                            Text(
                                text = "INITIAL PROBLEM",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = SoftGraySecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.initialProblem,
                                style = MaterialTheme.typography.bodyLarge,
                                color = DeepNavy,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(OutlineBorder)
                        )

                        // Verified Actions
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "ACTIONS",
                                    style = FieldwiseTheme.extendedTypography.labelCaps,
                                    color = SoftGraySecondary
                                )
                                Text(
                                    text = "${uiState.verifiedActions.size}/${uiState.verifiedActions.size} VERIFIED",
                                    style = FieldwiseTheme.extendedTypography.labelCaps,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            uiState.verifiedActions.forEach { action ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "✓",
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = action,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepNavy
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(OutlineBorder)
                        )

                        // Final Verification (Green LED Status Rows)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "FINAL VERIFICATION",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = SoftGraySecondary
                            )

                            uiState.finalVerifications.forEach { verification ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(SuccessGreen, ChipShape)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = verification,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(OutlineBorder)
                        )

                        // AI Confidence Gauge (Reused Component)
                        ConfidenceGauge(
                            percentage = uiState.aiConfidence,
                            label = "AI CONFIDENCE"
                        )
                    }
                }
            }

            // 3. Resolved Banner & View AI Report CTA
            item {
                val isEscalated = uiState.outcome == JobOutcome.ESCALATED
                val statusColor = if (isEscalated) CoralPrimary else SuccessGreen
                val iconChar = if (isEscalated) "⚠" else "✓"

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = iconChar,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.statusText,
                            style = MaterialTheme.typography.headlineLarge,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    FieldwisePrimaryButton(
                        text = "VIEW AI REPORT →",
                        onClick = onNavigateToJobReport
                    )
                    Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.bottomClearance))
                }
            }
        }
    }
}
