package com.fieldwise.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fieldwise.app.data.JobItem
import com.fieldwise.app.ui.components.FieldwiseBottomNavigation
import com.fieldwise.app.ui.components.FieldwiseCard
import com.fieldwise.app.ui.components.FieldwisePrimaryButton
import com.fieldwise.app.ui.theme.CanvasBackground
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.SoftGraySecondary
import com.fieldwise.app.ui.theme.SuccessGreen
import com.fieldwise.app.ui.theme.SuccessGreenContainer
import com.fieldwise.app.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToScan: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "FieldMaster",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepNavy,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Your AI Field Engineer",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGraySecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Profile Click */ }) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(DeepNavy, ChipShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "👤",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            FieldwiseBottomNavigation(
                selectedRoute = "home",
                onItemClick = { item ->
                    if (item.route == "scan") {
                        onNavigateToScan()
                    }
                }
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
            // Section 1: Large Primary CTA Card
            item {
                FieldwiseCard {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFFEECE9), ChipShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⚡",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CoralPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.inlineGutter))
                            Column {
                                Text(
                                    text = "Field Inspection Ready",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Diagnose & Fix",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftGraySecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.stackGapMd))
                        Text(
                            text = "Launch high-precision AI vision scan to identify hardware faults, retrieve telemetry, and generate guided repair steps.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepNavy
                        )
                        Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.stackGapMd))
                        FieldwisePrimaryButton(
                            text = "Start New Inspection →",
                            onClick = onNavigateToScan
                        )
                    }
                }
            }

            // Section 2: Recent Jobs Header & LazyColumn Items
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Jobs",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.recentJobs.size} completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftGraySecondary
                    )
                }
            }

            items(uiState.recentJobs, key = { it.id }) { job ->
                JobHistoryItemCard(job = job)
            }

            item {
                Spacer(modifier = Modifier.height(FieldwiseTheme.spacing.bottomClearance))
            }
        }
    }
}

@Composable
fun JobHistoryItemCard(
    job: JobItem,
    modifier: Modifier = Modifier
) {
    FieldwiseCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Green checkmark icon container
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(SuccessGreenContainer, ChipShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.inlineGutter))
                Column {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = DeepNavy,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${job.location} • ${job.timestamp}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGraySecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.stackGapSm))
            // Status Chip
            Box(
                modifier = Modifier
                    .background(SuccessGreenContainer, ChipShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = job.status,
                    style = FieldwiseTheme.extendedTypography.labelCaps,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
