package com.example.puzzlemaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.model.BoardBackground
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle

val ScreenGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF1F0824), Color(0xFF3B1028), Color(0xFF140417))
)
private val Peach = Color(0xFFFFCC80)

/**
 * Set up a new puzzle: difficulty, piece shape, rotation mode and board background (all
 * remembered), then either pick a picture from the gallery or let the app choose one.
 */
@Composable
fun NewPuzzleScreen(
    difficulty: Difficulty,
    pieceStyle: PieceStyle,
    rotationMode: Boolean,
    background: BoardBackground,
    onDifficultyChanged: (Difficulty) -> Unit,
    onPieceStyleChanged: (PieceStyle) -> Unit,
    onRotationModeChanged: (Boolean) -> Unit,
    onBackgroundChanged: (BoardBackground) -> Unit,
    onChoosePicture: () -> Unit,
    onSurpriseMe: () -> Unit,
    onBackClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "New Puzzle",
                color = Color(0xFFFFD54F),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            Column(
                modifier = Modifier.widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                DifficultyPicker(difficulty, onDifficultyChanged)

                OptionPicker(
                    label = "Piece Shape",
                    options = PieceStyle.entries,
                    selected = pieceStyle,
                    labelOf = { it.displayName },
                    onSelected = onPieceStyleChanged
                )

                OptionPicker(
                    label = "Rotation",
                    options = listOf(false, true),
                    selected = rotationMode,
                    labelOf = { if (it) "On" else "Off" },
                    onSelected = onRotationModeChanged,
                    footnote = if (rotationMode) "Pieces start turned. Tap a selected piece to rotate it." else null
                )

                BackgroundPicker(background, onBackgroundChanged)

                Spacer(modifier = Modifier.height(4.dp))

                ActionButton("Choose Picture", Color(0xFFFF9800), onChoosePicture)
                ActionButton("Surprise Me", Color(0xFF4CAF50), onSurpriseMe)

                OutlinedButton(
                    onClick = onBackClicked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(2.dp, Peach)
                ) {
                    Text("Back to Menu", color = Peach, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = Peach,
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun DifficultyPicker(selected: Difficulty, onSelected: (Difficulty) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SectionLabel("Difficulty")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Difficulty.entries.forEach { d ->
                val isSelected = d == selected
                val color = Color(d.color)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) color else Color.Transparent)
                        .border(BorderStroke(2.dp, color), RoundedCornerShape(12.dp))
                        .clickable { onSelected(d) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${d.pieceCount}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = d.displayName,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }
        }
        Text(
            text = "${selected.displayName}: ${selected.description}",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

/** A row of mutually exclusive pill buttons. */
@Composable
fun <T> OptionPicker(
    label: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelected: (T) -> Unit,
    footnote: String? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SectionLabel(label)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                OutlinedButton(
                    onClick = { onSelected(option) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) Peach else Color.Transparent
                    ),
                    border = BorderStroke(2.dp, Peach)
                ) {
                    Text(
                        text = labelOf(option),
                        color = if (isSelected) Color(0xFF2A0A20) else Peach,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (footnote != null) {
            Text(
                text = footnote,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun BackgroundPicker(selected: BoardBackground, onSelected: (BoardBackground) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SectionLabel("Board Background")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoardBackground.entries.forEach { bg ->
                val isSelected = bg == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(CircleShape)
                        .background(Color(bg.color))
                        .border(
                            BorderStroke(if (isSelected) 3.dp else 1.dp, if (isSelected) Color(0xFFFFD54F) else Color(0x88FFFFFF)),
                            CircleShape
                        )
                        .clickable { onSelected(bg) }
                )
            }
        }
        Text(
            text = selected.displayName,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun ActionButton(text: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
