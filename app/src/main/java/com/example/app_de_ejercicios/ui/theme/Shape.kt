package com.example.app_de_ejercicios.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

// Additional shape tokens for specific components
val CardShape = RoundedCornerShape(34.dp)
val ChipShape = RoundedCornerShape(50)
val ButtonShape = RoundedCornerShape(50)
val BottomNavShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
val BottomNavClearance = 220.dp
