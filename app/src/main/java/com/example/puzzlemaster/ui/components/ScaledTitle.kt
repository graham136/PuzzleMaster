package com.example.puzzlemaster.ui.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScaledTitle(
    text: String = "Puzzle Master",
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val fontSize = (maxWidth.value * 0.12f).coerceIn(28f, 56f).sp

        Text(
            text = text,
            style = TextStyle(
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFE082), // Golden Yellow
                        Color(0xFFFF9800), // Fiery Orange
                        Color(0xFFFF3D00)  // Deep Amber/Red
                    )
                ),
                shadow = Shadow(
                    color = Color(0x99000000),
                    offset = Offset(4f, 6f),
                    blurRadius = 8f
                )
            )
        )
    }
}
