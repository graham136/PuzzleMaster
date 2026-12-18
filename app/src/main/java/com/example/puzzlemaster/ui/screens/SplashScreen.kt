package com.example.puzzlemaster.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.ui.components.PhoenixGraphic
import com.example.puzzlemaster.ui.components.ScaledTitle
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    // Leave the splash once, whether by timer or tap
    fun finish() {
        if (!finished) {
            finished = true
            onSplashFinished()
        }
    }

    LaunchedEffect(Unit) {
        visible = true
        // Start the ~2.5s timer only once the splash has actually been drawn; on a cold
        // start the first frame can take seconds, which used to eat most of the splash time.
        // The second frame callback only arrives after the first frame has been rendered.
        withFrameNanos { }
        withFrameNanos { }
        delay(2500)
        finish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A002C), // Deep Indigo / Dark Violet
                        Color(0xFF33001B), // Dark Burgundy
                        Color(0xFF0F0010)  // Near Black
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                finish()
            },
        contentAlignment = Alignment.Center
    ) {
        // Background Phoenix Graphic
        PhoenixGraphic(
            modifier = Modifier.fillMaxSize()
        )

        // Foreground Title & Subtitle Overlay
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(40.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ScaledTitle(
                        text = "Puzzle Master",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Unleash Your Inner Genius",
                        color = Color(0xFFFFCC80),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "Tap anywhere to continue",
                    color = Color(0xAAFFFFFF),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
            }
        }
    }
}
