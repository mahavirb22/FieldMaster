package com.fieldwise.app.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Precision Enterprise Shape Specifications
val CardShape = RoundedCornerShape(14.dp)
val ActionShape = RoundedCornerShape(10.dp) // Buttons and Input fields
val ChipShape = RoundedCornerShape(9999.dp) // Status indicator pills

val FieldwiseShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = ActionShape,   // 10.dp for inputs & standard controls
    large = CardShape,      // 14.dp for cards & bottom sheets
    extraLarge = ChipShape  // Pill shape
)
