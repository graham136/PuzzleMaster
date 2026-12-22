package com.example.puzzlemaster.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.ui.components.ScaledTitle

@Composable
fun MainMenuScreen(
    hasSavedGame: Boolean,
    dailyInProgress: Boolean, // the saved game is today's daily puzzle
    dailyDone: Boolean,
    dailyStreak: Int,
    onContinueClicked: () -> Unit,
    onDailyClicked: () -> Unit,
    onNewPuzzleClicked: () -> Unit,
    onStatsClicked: () -> Unit,
    onExitClicked: () -> Unit
) {
    val context = LocalContext.current
    // Action waiting for the player to agree to lose the puzzle in progress
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    pendingAction?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = {
                Text("Start another puzzle?", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "You have a puzzle in progress. Starting another one will lose that progress.",
                    color = Color.White
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingAction = null
                        action()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD50000))
                ) {
                    Text("Start New", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text("Keep Current", color = Color(0xFFFFCC80))
                }
            },
            containerColor = Color(0xFF2A123D),
            shape = RoundedCornerShape(16.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F0824), // Dark Violet
                        Color(0xFF3B1028), // Deep Magenta / Crimson
                        Color(0xFF140417)  // Deep Midnight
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
            // Scaled Title
            ScaledTitle(
                text = "Puzzle Master",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Centered Menu Buttons Column
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 320.dp)
            ) {
                // Continue Puzzle Button (ONLY displayed if there is an uncompleted saved puzzle!)
                if (hasSavedGame) {
                    MenuButton(
                        text = "Continue Puzzle",
                        containerColor = Color(0xFFFF9800),
                        contentColor = Color.White,
                        onClick = onContinueClicked
                    )
                }

                // Daily Puzzle: today's in-progress daily just continues; any other saved game asks first
                MenuButton(
                    text = "Daily Puzzle",
                    subtitle = when {
                        dailyInProgress -> "Continue today's puzzle"
                        dailyDone -> "✓ Done today · 🔥 $dailyStreak"
                        dailyStreak > 0 -> "🔥 $dailyStreak-day streak — keep it going"
                        else -> "A new picture every day"
                    },
                    containerColor = Color(0xFF7B1FA2),
                    contentColor = Color.White,
                    onClick = {
                        if (hasSavedGame && !dailyInProgress) pendingAction = onDailyClicked else onDailyClicked()
                    }
                )

                // New Puzzle Button
                MenuButton(
                    text = "New Puzzle",
                    containerColor = Color(0xFFFF6D00),
                    contentColor = Color.White,
                    onClick = {
                        // Ask first if this would throw away a puzzle in progress
                        if (hasSavedGame) pendingAction = onNewPuzzleClicked else onNewPuzzleClicked()
                    }
                )

                MenuButton(
                    text = "Statistics",
                    containerColor = Color(0xFF5E35B1),
                    contentColor = Color.White,
                    onClick = onStatsClicked
                )

                // Exit Button
                MenuButton(
                    text = "Exit",
                    containerColor = Color(0xFFD50000),
                    contentColor = Color.White,
                    onClick = {
                        onExitClicked()
                        (context as? Activity)?.finish()
                    }
                )
            }
        }
    }
}

@Composable
fun MenuButton(
    text: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(if (subtitle != null) 64.dp else 56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            if (subtitle != null) {
                Text(text = subtitle, fontSize = 12.sp, color = contentColor.copy(alpha = 0.9f))
            }
        }
    }
}
