package com.example.puzzlemaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.ui.components.ScaledTitle

@Composable
fun DifficultyScreen(
    pieceStyle: PieceStyle,
    onPieceStyleChanged: (PieceStyle) -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
    onBackClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F0824),
                        Color(0xFF3B1028),
                        Color(0xFF140417)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Title
            ScaledTitle(
                text = "Puzzle Master",
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Select Difficulty",
                color = Color(0xFFFFCC80),
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            PieceStylePicker(
                selected = pieceStyle,
                onSelected = onPieceStyleChanged,
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .padding(bottom = 24.dp)
            )

            // Centered Buttons Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 340.dp)
            ) {
                // Easy: 16 pieces with hints
                DifficultyOptionButton(
                    title = "Easy",
                    subtitle = "16 pieces with hints",
                    containerColor = Color(0xFF4CAF50), // Green
                    onClick = { onDifficultySelected(Difficulty.EASY) }
                )

                // Normal: 32 pieces with hints
                DifficultyOptionButton(
                    title = "Normal",
                    subtitle = "32 pieces with hints",
                    containerColor = Color(0xFFFF9800), // Orange
                    onClick = { onDifficultySelected(Difficulty.NORMAL) }
                )

                // Hard: 64 pieces no hints
                DifficultyOptionButton(
                    title = "Hard",
                    subtitle = "64 pieces no hints",
                    containerColor = Color(0xFFE53935), // Red
                    onClick = { onDifficultySelected(Difficulty.HARD) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Back Button
                OutlinedButton(
                    onClick = onBackClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFFCC80))
                ) {
                    Text(
                        text = "Back to Menu",
                        color = Color(0xFFFFCC80),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** Lets the player choose jigsaw-shaped pieces or plain rectangular tiles for new puzzles. */
@Composable
fun PieceStylePicker(
    selected: PieceStyle,
    onSelected: (PieceStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Piece Shape",
            color = Color(0xFFFFCC80),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PieceStyle.entries.forEach { style ->
                val isSelected = style == selected
                OutlinedButton(
                    onClick = { onSelected(style) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) Color(0xFFFFCC80) else Color.Transparent
                    ),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFFCC80))
                ) {
                    Text(
                        text = style.displayName,
                        color = if (isSelected) Color(0xFF2A0A20) else Color(0xFFFFCC80),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DifficultyOptionButton(
    title: String,
    subtitle: String,
    containerColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
