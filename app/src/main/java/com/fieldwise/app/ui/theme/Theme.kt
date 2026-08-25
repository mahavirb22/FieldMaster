package com.fieldwise.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = OnCoralPrimary,
    primaryContainer = CoralPrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = SoftGraySecondary,
    onSecondary = Color.White,
    secondaryContainer = SurfaceContainerLow,
    onSecondaryContainer = SoftGrayVariant,
    tertiary = DeepNavy,
    onTertiary = Color.White,
    background = CanvasBackground,
    onBackground = OnNavyText,
    surface = CardSurface,
    onSurface = DeepNavy,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = SoftGraySecondary,
    outline = OutlineBorder,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    errorContainer = ErrorContainerRed,
    onError = OnErrorRed
)

@Composable
fun FieldwiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val spacing = Spacing()
    val extendedTypography = ExtendedTypography()

    CompositionLocalProvider(
        LocalSpacing provides spacing,
        LocalExtendedTypography provides extendedTypography
    ) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = FieldwiseTypography,
            shapes = FieldwiseShapes,
            content = content
        )
    }
}

object FieldwiseTheme {
    val spacing: Spacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val extendedTypography: ExtendedTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedTypography.current
}
