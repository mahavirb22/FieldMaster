package com.fieldwise.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldwise.app.ui.components.FieldwiseCard
import com.fieldwise.app.ui.components.FieldwiseHeader
import com.fieldwise.app.ui.components.FieldwisePrimaryButton
import com.fieldwise.app.ui.theme.CanvasBackground
import com.fieldwise.app.ui.theme.CardShape
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SurfaceContainerLow
import com.fieldwise.app.viewmodel.JobReportViewModel

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.fieldwise.app.data.persistence.JobOutcome
import com.fieldwise.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobReportScreen(
    onNavigateToHome: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: JobReportViewModel = viewModel(),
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
                title = "Job Report",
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
            // 1. Brand Document Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CoralPrimary, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "FW",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.inlineGutter))
                    Text(
                        text = "FieldMaster JOB REPORT",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 2. Receipt / Official Document Card
            item {
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FieldwiseCard {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Subtly rotated background watermark
                            Text(
                                text = "VERIFIED",
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Black,
                                color = CoralPrimary.copy(alpha = 0.06f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .rotate(12f)
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapMd)
                            ) {
                                // Report ID Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "REPORT ID",
                                        style = FieldwiseTheme.extendedTypography.labelCaps,
                                        color = SoftGraySecondary
                                    )
                                    Text(
                                        text = uiState.reportId,
                                        style = FieldwiseTheme.extendedTypography.numericDisplay,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(OutlineBorder)
                                )

                                // Labeled Summary Table Rows
                                ReportSummaryRow(label = "Task", value = uiState.taskName)
                                if (!uiState.modelNumber.isNullOrBlank()) {
                                    ReportSummaryRow(label = "Model", value = uiState.modelNumber!!)
                                }
                                ReportSummaryRow(label = "Problem", value = uiState.problemStatement)
                                ReportSummaryRow(label = "Evidence", value = uiState.evidenceSummary, iconText = "📷")
                                ReportSummaryRow(label = "Actions", value = uiState.actionsVerified)
                                ReportSummaryRow(label = "Result", value = uiState.resultStatus, valueColor = SuccessGreen)
                                ReportSummaryRow(label = "Time Elapsed", value = uiState.elapsedTime, isNumeric = true)

                                Spacer(modifier = Modifier.height(4.dp))

                                // Summary Info Container
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(CardShape)
                                        .background(SurfaceContainerLow)
                                        .border(1.dp, OutlineBorder, CardShape)
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text(
                                            text = "ℹ ",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DeepNavy
                                        )
                                        Text(
                                            text = uiState.summaryNotes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SoftGraySecondary,
                                            lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Stamp-Style Rotated Verification Badge
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .rotate(-4f)
                                            .background(CoralPrimary.copy(alpha = 0.08f), ChipShape)
                                            .border(1.5.dp, CoralPrimary.copy(alpha = 0.4f), ChipShape)
                                            .padding(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "✓ ",
                                                color = CoralPrimary,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                                text = uiState.stampStatus,
                                                style = FieldwiseTheme.extendedTypography.labelCaps,
                                                color = CoralPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Primary Action CTAs
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(FieldwiseTheme.spacing.stackGapSm)
                ) {
                    FieldwisePrimaryButton(
                        text = "Share PDF Report 📄",
                        onClick = onNavigateToHome
                    )
                    Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.bottomClearance))
                }
            }
        }
    }
}

@Composable
fun ReportSummaryRow(
    label: String,
    value: String,
    iconText: String? = null,
    valueColor: Color = DeepNavy,
    isNumeric: Boolean = false
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = SoftGraySecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (iconText != null) {
                    Text(
                        text = iconText,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    style = if (isNumeric) FieldwiseTheme.extendedTypography.numericDisplay else MaterialTheme.typography.bodyMedium,
                    color = valueColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(OutlineBorder.copy(alpha = 0.5f))
        )
    }
}
