package com.example.app_de_ejercicios.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// Additional shape tokens for specific components
val CardShape = RoundedCornerShape(28.dp)
val ChipShape = RoundedCornerShape(50)
val ButtonShape = RoundedCornerShape(50)
val BottomNavShape = RoundedCornerShape(32.dp)
