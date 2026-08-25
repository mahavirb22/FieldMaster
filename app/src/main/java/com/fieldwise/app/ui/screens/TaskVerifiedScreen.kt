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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskVerifiedScreen(
    onNavigateToJobReport: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: TaskVerifiedViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                                    .background(SuccessGreenContainer, ChipShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✓",
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TASK VERIFIED",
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
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✓",
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.statusText,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SuccessGreen,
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
