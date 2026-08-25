package com.fieldwise.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fieldwise.app.ui.theme.ChipShape
import com.fieldwise.app.ui.theme.CoralPrimary
import com.fieldwise.app.ui.theme.DeepNavy
import com.fieldwise.app.ui.theme.FieldwiseTheme
import com.fieldwise.app.ui.theme.OutlineBorder
import com.fieldwise.app.ui.theme.SoftGraySecondary

@Composable
fun ConfidenceGauge(
    percentage: Int,
    label: String = "AI CONFIDENCE",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = FieldwiseTheme.extendedTypography.labelCaps,
                color = SoftGraySecondary
            )
            LinearProgressIndicator(
                progress = { percentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(ChipShape),
                color = CoralPrimary,
                trackColor = OutlineBorder
            )
        }
        Spacer(modifier = Modifier.width(FieldwiseTheme.spacing.stackGapLg))
        Text(
            text = "$percentage%",
            style = FieldwiseTheme.extendedTypography.headlineLgMobile,
            color = DeepNavy,
            fontWeight = FontWeight.Bold
        )
    }
}
