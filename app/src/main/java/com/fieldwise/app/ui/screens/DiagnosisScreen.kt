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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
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
import com.fieldwise.app.ui.theme.CardShape
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.ErrorRed
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SuccessGreenContainer
import com.fieldwise.app.viewmodel.DiagnosisViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosisScreen(
    onNavigateToGuidedRepair: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: DiagnosisViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            FieldwiseHeader(
                title = "FieldMaster ANALYSIS",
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
            // 1. Object Identification
            item {
                Column {
                    Text(
                        text = "OBJECT",
                        style = FieldwiseTheme.extendedTypography.labelCaps,
                        color = SoftGraySecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.objectName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    if (!uiState.modelNumber.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Model: ",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = SoftGraySecondary
                            )
                            Text(
                                text = uiState.modelNumber!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = CoralPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. Detected Conditions Checklist Card
            item {
                FieldwiseCard {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        uiState.conditionChecks.forEachIndexed { index, check ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (check.passed) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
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
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(Color(0xFFFFDAD6), ChipShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "✗",
                                                color = ErrorRed,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.inlineGutter))
                                    Text(
                                        text = check.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = if (check.passed) "PASS" else "FAIL",
                                    style = FieldwiseTheme.extendedTypography.labelCaps,
                                    color = if (check.passed) SuccessGreen else ErrorRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (index < uiState.conditionChecks.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(OutlineBorder)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Confidence Indicator Gauge
            item {
                ConfidenceGauge(
                    percentage = uiState.confidencePercentage,
                    label = "CONFIDENCE LEVEL"
                )
            }

            // 4. Navy-Background "LIKELY PROBLEM" Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(DeepNavy)
                        .padding(FieldwiseTheme.spacing.cardPadding)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "⚠",
                                color = CoralPrimary,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIKELY PROBLEM",
                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                color = CoralPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.diagnosisHeadline,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 5. "Why?" Evidence / Reasoning Trace Section (Visually Distinct & Always Visible)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapSm)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🧠",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WHY? — REASONING TRACE",
                            style = FieldwiseTheme.extendedTypography.labelCaps,
                            color = SoftGraySecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Left-bordered bulleted container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp)
                            .drawWithContent {
                                drawContent()
                                drawLine(
                                    color = CoralPrimary.copy(alpha = 0.5f),
                                    start = Offset(0f, 0f),
                                    end = Offset(0f, size.height),
                                    strokeWidth = 3.dp.toPx()
                                )
                            }
                            .padding(start = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            uiState.evidenceBullets.forEach { evidence ->
                                Row(
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "• ",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = CoralPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = evidence,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepNavy,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Action Button
            item {
                Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.stackGapSm))
                FieldwisePrimaryButton(
                    text = "START GUIDED REPAIR →",
                    onClick = onNavigateToGuidedRepair
                )
                Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.bottomClearance))
            }
        }
    }
}
