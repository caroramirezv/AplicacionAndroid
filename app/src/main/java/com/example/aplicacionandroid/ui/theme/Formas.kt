package com.example.aplicacionandroid.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val FormaControl = RoundedCornerShape(14.dp)

val FormaTarjeta = RoundedCornerShape(16.dp)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = FormaControl,
    large = FormaTarjeta
)