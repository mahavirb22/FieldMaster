package com.fieldwise.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class Spacing(
    val pagePadding: Dp = 24.dp,
    val cardPadding: Dp = 16.dp,
    val stackGapSm: Dp = 8.dp,
    val stackGapMd: Dp = 16.dp,
    val stackGapLg: Dp = 24.dp,
    val inlineGutter: Dp = 12.dp,
    val bottomClearance: Dp = 32.dp
)

val LocalSpacing = staticCompositionLocalOf { Spacing() }
