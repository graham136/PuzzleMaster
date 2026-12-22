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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.data.PlayerStats
import com.example.puzzlemaster.data.PuzzleCatalog
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.ui.formatDuration
import com.example.puzzlemaster.ui.formatTime

private val CardColor = Color(0xFF2A123D)

@Composable
fun StatsScreen(stats: PlayerStats, onBackClicked: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBackClicked) {
                Text("‹ Back", color = Color(0xFFFFCC80), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Statistics", color = Color(0xFFFFD54F), fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Puzzles completed", "${stats.totalCompleted}", Modifier.weight(1f))
                    StatTile(
                        "Pictures solved",
                        "${stats.picturesSolved} / ${PuzzleCatalog.ALL_PUZZLES.size}",
                        Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Time puzzling", formatDuration(stats.totalSeconds), Modifier.weight(1f))
                    StatTile("No-mistake solves", "${stats.flawless}", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Daily streak", "🔥 ${stats.currentStreak}", Modifier.weight(1f))
                    StatTile("Best streak", "${stats.bestStreak}", Modifier.weight(1f))
                }

                Spacer(Modifier.height(8.dp))
                Text("By difficulty", color = Color(0xFFFFCC80), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CardColor, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row {
                        TableText("Level", Modifier.weight(1.4f), header = true)
                        TableText("Solved", Modifier.weight(1f), header = true)
                        TableText("Best time", Modifier.weight(1f), header = true)
                    }
                    Difficulty.entries.forEach { d ->
                        val s = stats.perDifficulty[d]
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(modifier = Modifier.weight(1.4f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(10.dp)
                                        .background(Color(d.color), CircleShape)
                                )
                                Spacer(Modifier.size(8.dp))
                                TableText("${d.displayName} (${d.pieceCount})")
                            }
                            TableText("${s?.completed ?: 0}", Modifier.weight(1f))
                            TableText(s?.bestSeconds?.let { formatTime(it) } ?: "—", Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(CardColor, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

@Composable
private fun TableText(text: String, modifier: Modifier = Modifier, header: Boolean = false) {
    Text(
        text,
        modifier = modifier,
        color = if (header) Color(0xFFFFCC80) else Color.White,
        fontSize = 14.sp,
        fontWeight = if (header) FontWeight.SemiBold else FontWeight.Normal
    )
}
