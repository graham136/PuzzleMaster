package com.example.puzzlemaster.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.sin

@Composable
fun PhoenixGraphic(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "PhoenixAnimation")

    // Wing flap animation
    val wingFlap by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WingFlap"
    )

    // Rising oscillation
    val riseOffsetY by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "RiseOffset"
    )

    // Glow pulse
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowAlpha"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f + riseOffsetY

        // Aura Background Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD54F).copy(alpha = glowAlpha),
                    Color(0xFFFF9800).copy(alpha = glowAlpha * 0.6f),
                    Color(0xFFFF3D00).copy(alpha = 0f)
                ),
                center = Offset(centerX, centerY),
                radius = width * 0.45f
            ),
            center = Offset(centerX, centerY),
            radius = width * 0.45f
        )

        // Floating ember sparks
        for (i in 0..15) {
            val sparkX = centerX + sin(i * 1.3f + riseOffsetY * 0.1f) * (width * 0.35f)
            val sparkY = centerY - (i * 18f + (riseOffsetY * 2f)) % (height * 0.4f)
            val sparkRadius = 3f + (i % 4) * 2f
            val sparkAlpha = (1f - (centerY - sparkY) / (height * 0.4f)).coerceIn(0.1f, 0.9f)

            drawCircle(
                color = if (i % 2 == 0) Color(0xFFFFEB3B).copy(alpha = sparkAlpha)
                else Color(0xFFFF5722).copy(alpha = sparkAlpha),
                center = Offset(sparkX, sparkY),
                radius = sparkRadius
            )
        }

        // Phoenix Body & Head
        val phoenixScale = (width / 400f).coerceIn(0.6f, 1.8f)

        scale(phoenixScale, phoenixScale, pivot = Offset(centerX, centerY)) {
            // Tail Feathers
            val tailPath = Path().apply {
                moveTo(centerX, centerY + 20f)
                cubicTo(centerX - 40f, centerY + 100f, centerX - 60f, centerY + 160f, centerX - 10f, centerY + 180f)
                cubicTo(centerX, centerY + 140f, centerX + 10f, centerY + 100f, centerX, centerY + 20f)

                moveTo(centerX, centerY + 20f)
                cubicTo(centerX + 40f, centerY + 100f, centerX + 60f, centerY + 160f, centerX + 10f, centerY + 180f)
                cubicTo(centerX, centerY + 140f, centerX - 10f, centerY + 100f, centerX, centerY + 20f)
            }
            drawPath(
                path = tailPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF9800), Color(0xFFFFEB3B), Color(0xFFFF3D00)),
                    startY = centerY,
                    endY = centerY + 180f
                )
            )

            // Left Wing
            rotate(degrees = -15f + (wingFlap * 40f), pivot = Offset(centerX, centerY)) {
                drawWing(this, centerX, centerY, isLeft = true)
            }

            // Right Wing
            rotate(degrees = 15f - (wingFlap * 40f), pivot = Offset(centerX, centerY)) {
                drawWing(this, centerX, centerY, isLeft = false)
            }

            // Body
            val bodyPath = Path().apply {
                moveTo(centerX, centerY - 60f) // Head top
                cubicTo(centerX + 25f, centerY - 30f, centerX + 30f, centerY + 20f, centerX, centerY + 60f) // Right body
                cubicTo(centerX - 30f, centerY + 20f, centerX - 25f, centerY - 30f, centerX, centerY - 60f) // Left body
                close()
            }
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF176), // Bright yellow head
                        Color(0xFFFF9800), // Vibrant orange chest
                        Color(0xFFE65100)  // Deep amber
                    ),
                    startY = centerY - 60f,
                    endY = centerY + 60f
                )
            )

            // Crown / Crest Feathers
            val crownPath = Path().apply {
                moveTo(centerX, centerY - 60f)
                lineTo(centerX - 12f, centerY - 95f)
                lineTo(centerX, centerY - 72f)
                lineTo(centerX + 12f, centerY - 95f)
                lineTo(centerX, centerY - 60f)
                close()
            }
            drawPath(crownPath, color = Color(0xFFFFEB3B))

            // Beak
            val beakPath = Path().apply {
                moveTo(centerX, centerY - 52f)
                lineTo(centerX + 18f, centerY - 48f)
                lineTo(centerX, centerY - 42f)
                close()
            }
            drawPath(beakPath, color = Color(0xFFFFC107))
        }
    }
}

private fun drawWing(drawScope: DrawScope, cx: Float, cy: Float, isLeft: Boolean) {
    val dir = if (isLeft) -1f else 1f

    // Layer 1: Outer Primary Feathers (Fiery Orange/Red)
    val outerWing = Path().apply {
        moveTo(cx, cy)
        cubicTo(
            cx + (100f * dir), cy - 120f,
            cx + (180f * dir), cy - 60f,
            cx + (190f * dir), cy + 10f
        )
        cubicTo(
            cx + (150f * dir), cy + 30f,
            cx + (80f * dir), cy + 40f,
            cx, cy + 20f
        )
        close()
    }
    drawScope.drawPath(
        path = outerWing,
        brush = Brush.horizontalGradient(
            colors = if (isLeft) listOf(Color(0xFFFF3D00), Color(0xFFFF9800), Color(0xFFFFEB3B))
            else listOf(Color(0xFFFFEB3B), Color(0xFFFF9800), Color(0xFFFF3D00)),
            startX = cx,
            endX = cx + (190f * dir)
        )
    )

    // Layer 2: Inner Feathers (Bright Yellow/Orange)
    val innerWing = Path().apply {
        moveTo(cx, cy - 10f)
        cubicTo(
            cx + (80f * dir), cy - 90f,
            cx + (140f * dir), cy - 40f,
            cx + (150f * dir), cy + 15f
        )
        cubicTo(
            cx + (110f * dir), cy + 25f,
            cx + (60f * dir), cy + 30f,
            cx, cy + 10f
        )
        close()
    }
    drawScope.drawPath(
        path = innerWing,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFEB3B), Color(0xFFFF9800)),
            startX = cx,
            endX = cx + (150f * dir)
        )
    )
}
