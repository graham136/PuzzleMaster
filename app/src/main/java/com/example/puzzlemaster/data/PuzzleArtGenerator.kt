package com.example.puzzlemaster.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object PuzzleArtGenerator {

    private val cache = mutableMapOf<Int, ImageBitmap>()

    fun getPuzzleImage(puzzleId: Int, width: Int = 800, height: Int = 800): ImageBitmap {
        return cache.getOrPut(puzzleId) {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)

            when (puzzleId) {
                0 -> drawEiffelTower(canvas, paint, width, height)
                1 -> drawTajMahal(canvas, paint, width, height)
                2 -> drawColosseum(canvas, paint, width, height)
                3 -> drawBigBen(canvas, paint, width, height)
                4 -> drawGreatWall(canvas, paint, width, height)
                5 -> drawStatueOfLiberty(canvas, paint, width, height)
                6 -> drawPyramids(canvas, paint, width, height)
                7 -> drawSydneyOpera(canvas, paint, width, height)
                8 -> drawLeaningTower(canvas, paint, width, height)
                9 -> drawBurjKhalifa(canvas, paint, width, height)
                10 -> drawEnchantedForest(canvas, paint, width, height)
                11 -> drawTropicalBeach(canvas, paint, width, height)
                12 -> drawAlpineMountain(canvas, paint, width, height)
                13 -> drawWaterfall(canvas, paint, width, height)
                14 -> drawDesertDunes(canvas, paint, width, height)
                15 -> drawNorthernLights(canvas, paint, width, height)
                16 -> drawGrandCanyon(canvas, paint, width, height)
                17 -> drawAutumnWoods(canvas, paint, width, height)
                18 -> drawVolcano(canvas, paint, width, height)
                19 -> drawCherryBlossoms(canvas, paint, width, height)
                else -> drawEnchantedForest(canvas, paint, width, height)
            }
            bitmap.asImageBitmap()
        }
    }

    // Helper gradient background
    private fun drawSkyGradient(canvas: Canvas, paint: Paint, width: Int, height: Int, colors: IntArray) {
        paint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            colors, null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
    }

    // 0: Eiffel Tower
    private fun drawEiffelTower(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(25, 15, 60),
            Color.rgb(100, 40, 100),
            Color.rgb(220, 100, 50),
            Color.rgb(255, 180, 80)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Sun glow
        paint.color = Color.argb(180, 255, 220, 100)
        canvas.drawCircle(w * 0.5f, h * 0.65f, w * 0.25f, paint)

        // Seine river
        paint.color = Color.rgb(40, 80, 120)
        val riverPath = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.3f, h * 0.8f, w * 0.7f, h * 0.9f, w.toFloat(), h * 0.85f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(riverPath, paint)

        // Lawns
        paint.color = Color.rgb(30, 90, 40)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h * 0.85f, paint)

        // Eiffel Tower Structure
        paint.color = Color.rgb(50, 40, 45)
        paint.style = Paint.Style.FILL

        // Base arch
        val towerPath = Path().apply {
            // Left leg
            moveTo(w * 0.3f, h * 0.76f)
            lineTo(w * 0.36f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.76f)

            // Inner Arch
            cubicTo(w * 0.44f, h * 0.65f, w * 0.56f, h * 0.65f, w * 0.58f, h * 0.76f)
            lineTo(w * 0.56f, h * 0.76f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.64f, h * 0.52f)
            lineTo(w * 0.7f, h * 0.76f)
            close()
        }
        canvas.drawPath(towerPath, paint)

        // Mid section
        canvas.drawRect(w * 0.35f, h * 0.5f, w * 0.65f, h * 0.53f, paint)

        // Upper Spire
        val spirePath = Path().apply {
            moveTo(w * 0.38f, h * 0.5f)
            lineTo(w * 0.47f, h * 0.2f)
            lineTo(w * 0.48f, h * 0.1f)
            lineTo(w * 0.52f, h * 0.1f)
            lineTo(w * 0.53f, h * 0.2f)
            lineTo(w * 0.62f, h * 0.5f)
            close()
        }
        canvas.drawPath(spirePath, paint)

        // Light beam from top
        paint.color = Color.argb(120, 255, 255, 200)
        val beamPath = Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.2f, 0f)
            lineTo(w * 0.35f, 0f)
            close()
        }
        canvas.drawPath(beamPath, paint)

        // Golden lights overlay on tower
        paint.color = Color.rgb(255, 210, 100)
        paint.strokeWidth = 3f
        canvas.drawLine(w * 0.35f, h * 0.52f, w * 0.65f, h * 0.52f, paint)
        canvas.drawCircle(w * 0.5f, h * 0.1f, 6f, paint)
    }

    // 1: Taj Mahal
    private fun drawTajMahal(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(240, 160, 180),
            Color.rgb(255, 200, 180),
            Color.rgb(255, 230, 200)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Base & Lawn
        paint.color = Color.rgb(60, 120, 70)
        canvas.drawRect(0f, h * 0.6f, w.toFloat(), h.toFloat(), paint)

        // Reflecting Pool
        paint.color = Color.rgb(180, 210, 220)
        val pool = Path().apply {
            moveTo(w * 0.3f, h * 0.65f)
            lineTo(w * 0.7f, h * 0.65f)
            lineTo(w * 0.9f, h.toFloat())
            lineTo(w * 0.1f, h.toFloat())
            close()
        }
        canvas.drawPath(pool, paint)

        // Taj Building Base Platform
        paint.color = Color.rgb(245, 242, 235)
        canvas.drawRect(w * 0.2f, h * 0.52f, w * 0.8f, h * 0.6f, paint)

        // Main Block
        canvas.drawRect(w * 0.3f, h * 0.35f, w * 0.7f, h * 0.52f, paint)

        // Main Arch
        paint.color = Color.rgb(60, 50, 60)
        val archPath = Path().apply {
            moveTo(w * 0.42f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.42f)
            cubicTo(w * 0.42f, h * 0.37f, w * 0.58f, h * 0.37f, w * 0.58f, h * 0.42f)
            lineTo(w * 0.58f, h * 0.52f)
            close()
        }
        canvas.drawPath(archPath, paint)

        // Main Dome
        paint.color = Color.rgb(250, 248, 240)
        val domePath = Path().apply {
            moveTo(w * 0.38f, h * 0.35f)
            cubicTo(w * 0.35f, h * 0.2f, w * 0.65f, h * 0.2f, w * 0.62f, h * 0.35f)
            close()
        }
        canvas.drawPath(domePath, paint)
        // Finial
        paint.color = Color.rgb(210, 170, 80)
        canvas.drawRect(w * 0.495f, h * 0.16f, w * 0.505f, h * 0.22f, paint)

        // Side Minarets (4 towers)
        paint.color = Color.rgb(240, 235, 225)
        canvas.drawRect(w * 0.18f, h * 0.3f, w * 0.22f, h * 0.6f, paint)
        canvas.drawRect(w * 0.78f, h * 0.3f, w * 0.82f, h * 0.6f, paint)
        // Minaret Domes
        canvas.drawCircle(w * 0.2f, h * 0.29f, w * 0.025f, paint)
        canvas.drawCircle(w * 0.8f, h * 0.29f, w * 0.025f, paint)
    }

    // 2: Colosseum
    private fun drawColosseum(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(50, 120, 200),
            Color.rgb(130, 180, 230),
            Color.rgb(240, 220, 180)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Sun
        paint.color = Color.rgb(255, 240, 180)
        canvas.drawCircle(w * 0.8f, h * 0.25f, w * 0.12f, paint)

        // Hill ground
        paint.color = Color.rgb(160, 140, 90)
        canvas.drawOval(RectF(-w * 0.2f, h * 0.65f, w * 1.2f, h * 1.1f), paint)

        // Colosseum Structure
        paint.color = Color.rgb(210, 175, 125)
        val colRect = RectF(w * 0.1f, h * 0.35f, w * 0.9f, h * 0.75f)
        canvas.drawRoundRect(colRect, 40f, 40f, paint)

        // Broken top right section curve
        paint.color = Color.rgb(240, 220, 180)
        val topPath = Path().apply {
            moveTo(w * 0.5f, h * 0.35f)
            lineTo(w * 0.9f, h * 0.45f)
            lineTo(w * 0.9f, h * 0.35f)
            close()
        }
        canvas.drawPath(topPath, paint) // Cut out top right

        // Arches grid (3 rows)
        paint.color = Color.rgb(80, 50, 30)
        for (row in 0..2) {
            val rowY = h * (0.42f + row * 0.1f)
            for (col in 0..6) {
                val archX = w * (0.16f + col * 0.1f)
                canvas.drawRect(archX, rowY, archX + w * 0.06f, rowY + h * 0.07f, paint)
            }
        }
    }

    // 3: Big Ben
    private fun drawBigBen(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(15, 25, 50),
            Color.rgb(40, 50, 90),
            Color.rgb(180, 90, 40)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // River Thames
        paint.color = Color.rgb(20, 40, 70)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)

        // River reflections
        paint.color = Color.argb(100, 255, 180, 80)
        canvas.drawRect(w * 0.4f, h * 0.78f, w * 0.7f, h.toFloat(), paint)

        // Clock Tower Body
        paint.color = Color.rgb(70, 60, 55)
        canvas.drawRect(w * 0.45f, h * 0.15f, w * 0.7f, h * 0.78f, paint)

        // Clock Face Box
        paint.color = Color.rgb(90, 80, 75)
        canvas.drawRect(w * 0.43f, h * 0.22f, w * 0.72f, h * 0.36f, paint)

        // Clock Face (Glowing)
        paint.color = Color.rgb(255, 240, 180)
        canvas.drawCircle(w * 0.575f, h * 0.29f, w * 0.1f, paint)
        paint.color = Color.BLACK
        paint.strokeWidth = 4f
        canvas.drawCircle(w * 0.575f, h * 0.29f, w * 0.09f, paint) // rim
        // Hands
        canvas.drawLine(w * 0.575f, h * 0.29f, w * 0.575f, h * 0.23f, paint)
        canvas.drawLine(w * 0.575f, h * 0.29f, w * 0.62f, h * 0.29f, paint)

        // Spire Top
        paint.color = Color.rgb(50, 45, 40)
        val spire = Path().apply {
            moveTo(w * 0.45f, h * 0.15f)
            lineTo(w * 0.575f, h * 0.03f)
            lineTo(w * 0.7f, h * 0.15f)
            close()
        }
        canvas.drawPath(spire, paint)
    }

    // 4: Great Wall of China
    private fun drawGreatWall(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(120, 180, 240),
            Color.rgb(200, 225, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Sun
        paint.color = Color.rgb(255, 240, 200)
        canvas.drawCircle(w * 0.2f, h * 0.2f, w * 0.1f, paint)

        // Mountains background
        paint.color = Color.rgb(60, 120, 70)
        val mtn1 = Path().apply {
            moveTo(0f, h * 0.6f)
            lineTo(w * 0.4f, h * 0.35f)
            lineTo(w * 0.8f, h * 0.55f)
            lineTo(w.toFloat(), h * 0.4f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(mtn1, paint)

        paint.color = Color.rgb(40, 95, 50)
        val mtn2 = Path().apply {
            moveTo(0f, h * 0.7f)
            lineTo(w * 0.5f, h * 0.45f)
            lineTo(w.toFloat(), h * 0.65f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(mtn2, paint)

        // Winding Wall
        paint.color = Color.rgb(180, 170, 150)
        val wallPath = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.3f, h * 0.7f, w * 0.4f, h * 0.55f, w * 0.6f, h * 0.5f)
            lineTo(w * 0.68f, h * 0.53f)
            cubicTo(w * 0.45f, h * 0.6f, w * 0.35f, h * 0.75f, 0f, h * 0.95f)
            close()
        }
        canvas.drawPath(wallPath, paint)

        // Watchtower
        paint.color = Color.rgb(140, 130, 115)
        canvas.drawRect(w * 0.55f, h * 0.42f, w * 0.68f, h * 0.52f, paint)
        paint.color = Color.rgb(100, 90, 80)
        // Tower roof
        val roof = Path().apply {
            moveTo(w * 0.53f, h * 0.42f)
            lineTo(w * 0.615f, h * 0.37f)
            lineTo(w * 0.7f, h * 0.42f)
            close()
        }
        canvas.drawPath(roof, paint)
    }

    // 5: Statue of Liberty
    private fun drawStatueOfLiberty(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(160, 40, 100),
            Color.rgb(230, 100, 60),
            Color.rgb(255, 180, 90)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Harbor Water
        paint.color = Color.rgb(30, 60, 90)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)

        // Stone Pedestal
        paint.color = Color.rgb(140, 130, 120)
        canvas.drawRect(w * 0.35f, h * 0.55f, w * 0.65f, h * 0.78f, paint)

        // Statue Body (Copper green)
        paint.color = Color.rgb(90, 160, 140)
        val body = Path().apply {
            moveTo(w * 0.42f, h * 0.55f)
            lineTo(w * 0.44f, h * 0.28f)
            lineTo(w * 0.56f, h * 0.28f)
            lineTo(w * 0.58f, h * 0.55f)
            close()
        }
        canvas.drawPath(body, paint)

        // Head & Crown
        canvas.drawCircle(w * 0.5f, h * 0.23f, w * 0.045f, paint)
        // Spikes
        paint.strokeWidth = 4f
        for (i in -3..3) {
            val angle = i * 25.0 * PI / 180.0
            val x2 = w * 0.5f + (sin(angle) * w * 0.08f).toFloat()
            val y2 = h * 0.23f - (cos(angle) * h * 0.08f).toFloat()
            canvas.drawLine(w * 0.5f, h * 0.23f, x2, y2, paint)
        }

        // Arm & Torch
        paint.style = Paint.Style.FILL
        val arm = Path().apply {
            moveTo(w * 0.54f, h * 0.3f)
            lineTo(w * 0.64f, h * 0.12f)
            lineTo(w * 0.67f, h * 0.14f)
            lineTo(w * 0.57f, h * 0.32f)
            close()
        }
        canvas.drawPath(arm, paint)

        // Flame glow
        paint.color = Color.rgb(255, 220, 50)
        canvas.drawCircle(w * 0.65f, h * 0.1f, w * 0.05f, paint)
    }

    // 6: Pyramids of Giza
    private fun drawPyramids(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(40, 20, 60),
            Color.rgb(180, 60, 50),
            Color.rgb(255, 140, 40)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Huge Sun
        paint.color = Color.rgb(255, 220, 100)
        canvas.drawCircle(w * 0.5f, h * 0.45f, w * 0.2f, paint)

        // Sand Dunes
        paint.color = Color.rgb(210, 140, 50)
        val dune1 = Path().apply {
            moveTo(0f, h * 0.65f)
            cubicTo(w * 0.3f, h * 0.6f, w * 0.6f, h * 0.7f, w.toFloat(), h * 0.62f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(dune1, paint)

        // Great Pyramid
        paint.color = Color.rgb(180, 110, 40)
        val p1 = Path().apply {
            moveTo(w * 0.2f, h * 0.65f)
            lineTo(w * 0.55f, h * 0.25f)
            lineTo(w * 0.85f, h * 0.65f)
            close()
        }
        canvas.drawPath(p1, paint)
        // Pyramid Shadow Side
        paint.color = Color.rgb(130, 70, 25)
        val p1Shadow = Path().apply {
            moveTo(w * 0.55f, h * 0.25f)
            lineTo(w * 0.85f, h * 0.65f)
            lineTo(w * 0.52f, h * 0.65f)
            close()
        }
        canvas.drawPath(p1Shadow, paint)

        // Smaller Pyramid
        paint.color = Color.rgb(190, 120, 45)
        val p2 = Path().apply {
            moveTo(w * 0.05f, h * 0.65f)
            lineTo(w * 0.28f, h * 0.4f)
            lineTo(w * 0.48f, h * 0.65f)
            close()
        }
        canvas.drawPath(p2, paint)

        // Foreground Dune
        paint.color = Color.rgb(230, 160, 60)
        val dune2 = Path().apply {
            moveTo(0f, h * 0.75f)
            cubicTo(w * 0.4f, h * 0.7f, w * 0.7f, h * 0.85f, w.toFloat(), h * 0.75f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(dune2, paint)
    }

    // 7: Sydney Opera House
    private fun drawSydneyOpera(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(60, 140, 230),
            Color.rgb(170, 210, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Harbour Water
        paint.color = Color.rgb(20, 80, 150)
        canvas.drawRect(0f, h * 0.6f, w.toFloat(), h.toFloat(), paint)

        // Base Platform
        paint.color = Color.rgb(90, 85, 80)
        canvas.drawRect(w * 0.1f, h * 0.58f, w * 0.9f, h * 0.65f, paint)

        // Shells (White sails)
        paint.color = Color.rgb(245, 245, 240)
        fun drawShell(cx: Float, cy: Float, size: Float) {
            val s = Path().apply {
                moveTo(cx - size, cy)
                cubicTo(cx - size * 0.2f, cy - size * 1.5f, cx + size * 0.8f, cy - size * 0.5f, cx + size, cy)
                close()
            }
            canvas.drawPath(s, paint)
        }
        drawShell(w * 0.35f, h * 0.58f, w * 0.18f)
        drawShell(w * 0.55f, h * 0.58f, w * 0.15f)
        drawShell(w * 0.72f, h * 0.58f, w * 0.12f)
    }

    // 8: Leaning Tower of Pisa
    private fun drawLeaningTower(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(100, 170, 240),
            Color.rgb(210, 235, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Lawn
        paint.color = Color.rgb(70, 160, 70)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)

        // Leaning Tower
        canvas.save()
        canvas.rotate(8f, w * 0.5f, h * 0.75f) // Lean angle!

        paint.color = Color.rgb(245, 240, 230)
        canvas.drawRect(w * 0.42f, h * 0.18f, w * 0.58f, h * 0.75f, paint)

        // Tier arches
        paint.color = Color.rgb(180, 170, 160)
        for (i in 1..6) {
            val tierY = h * (0.18f + i * 0.08f)
            canvas.drawLine(w * 0.42f, tierY, w * 0.58f, tierY, paint)
        }
        canvas.restore()
    }

    // 9: Burj Khalifa
    private fun drawBurjKhalifa(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(10, 10, 30),
            Color.rgb(40, 20, 70),
            Color.rgb(90, 40, 100)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Distant City Lights
        paint.color = Color.argb(150, 255, 200, 100)
        for (i in 0..30) {
            val rx = (i * 27) % w
            val ry = h * 0.7f + (i * 13) % (h * 0.2f)
            canvas.drawCircle(rx.toFloat(), ry, 3f, paint)
        }

        // Burj Spire
        paint.color = Color.rgb(180, 200, 220)
        val tower = Path().apply {
            moveTo(w * 0.35f, h * 0.85f)
            lineTo(w * 0.42f, h * 0.6f)
            lineTo(w * 0.45f, h * 0.35f)
            lineTo(w * 0.49f, h * 0.08f)
            lineTo(w * 0.51f, h * 0.08f)
            lineTo(w * 0.55f, h * 0.35f)
            lineTo(w * 0.58f, h * 0.6f)
            lineTo(w * 0.65f, h * 0.85f)
            close()
        }
        canvas.drawPath(tower, paint)

        // Beacon light
        paint.color = Color.CYAN
        canvas.drawCircle(w * 0.5f, h * 0.08f, 6f, paint)
    }

    // 10: Enchanted Forest
    private fun drawEnchantedForest(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(10, 40, 30),
            Color.rgb(20, 80, 50),
            Color.rgb(40, 130, 80)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // God Rays
        paint.color = Color.argb(40, 255, 255, 180)
        val ray = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.1f, h.toFloat())
            lineTo(w * 0.3f, h.toFloat())
            close()
        }
        canvas.drawPath(ray, paint)

        // Tree Trunks
        paint.color = Color.rgb(50, 30, 20)
        canvas.drawRect(w * 0.1f, 0f, w * 0.22f, h.toFloat(), paint)
        canvas.drawRect(w * 0.75f, 0f, w * 0.88f, h.toFloat(), paint)

        // Magic Mushrooms
        paint.color = Color.MAGENTA
        canvas.drawCircle(w * 0.4f, h * 0.85f, w * 0.05f, paint)
        paint.color = Color.CYAN
        canvas.drawCircle(w * 0.55f, h * 0.88f, w * 0.04f, paint)

        // Ground Moss
        paint.color = Color.rgb(30, 100, 40)
        canvas.drawRect(0f, h * 0.8f, w.toFloat(), h.toFloat(), paint)
    }

    // 11: Tropical Beach
    private fun drawTropicalBeach(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(120, 40, 140),
            Color.rgb(240, 90, 80),
            Color.rgb(255, 190, 80)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Setting Sun
        paint.color = Color.rgb(255, 240, 180)
        canvas.drawCircle(w * 0.5f, h * 0.55f, w * 0.15f, paint)

        // Sea
        paint.color = Color.rgb(20, 140, 160)
        canvas.drawRect(0f, h * 0.58f, w.toFloat(), h * 0.75f, paint)

        // Sand
        paint.color = Color.rgb(230, 190, 130)
        val sand = Path().apply {
            moveTo(0f, h * 0.7f)
            cubicTo(w * 0.4f, h * 0.65f, w * 0.7f, h * 0.75f, w.toFloat(), h * 0.72f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(sand, paint)

        // Palm Tree Trunk
        paint.color = Color.rgb(60, 40, 20)
        paint.strokeWidth = 16f
        paint.style = Paint.Style.STROKE
        val palmTrunk = Path().apply {
            moveTo(w * 0.9f, h.toFloat())
            cubicTo(w * 0.8f, h * 0.6f, w * 0.7f, h * 0.4f, w * 0.75f, h * 0.25f)
        }
        canvas.drawPath(palmTrunk, paint)
        paint.style = Paint.Style.FILL

        // Palm Leaves
        paint.color = Color.rgb(20, 80, 30)
        canvas.drawCircle(w * 0.75f, h * 0.25f, w * 0.12f, paint)
    }

    // 12: Alpine Mountain & Lake
    private fun drawAlpineMountain(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(70, 130, 220),
            Color.rgb(180, 210, 250)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Mountain Peak
        paint.color = Color.rgb(90, 100, 110)
        val peak = Path().apply {
            moveTo(w * 0.1f, h * 0.6f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.9f, h * 0.6f)
            close()
        }
        canvas.drawPath(peak, paint)

        // Snow Cap
        paint.color = Color.WHITE
        val snow = Path().apply {
            moveTo(w * 0.38f, h * 0.28f)
            lineTo(w * 0.5f, h * 0.15f)
            lineTo(w * 0.62f, h * 0.28f)
            lineTo(w * 0.5f, h * 0.32f)
            close()
        }
        canvas.drawPath(snow, paint)

        // Mirror Lake
        paint.color = Color.rgb(40, 110, 140)
        canvas.drawRect(0f, h * 0.6f, w.toFloat(), h.toFloat(), paint)

        // Reflection of Peak
        paint.color = Color.argb(100, 70, 80, 90)
        val refl = Path().apply {
            moveTo(w * 0.2f, h * 0.6f)
            lineTo(w * 0.5f, h * 0.95f)
            lineTo(w * 0.8f, h * 0.6f)
            close()
        }
        canvas.drawPath(refl, paint)
    }

    // 13: Majestic Waterfall
    private fun drawWaterfall(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(20, 60, 40),
            Color.rgb(50, 120, 80)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Dark Cliffs
        paint.color = Color.rgb(40, 35, 30)
        canvas.drawRect(0f, 0f, w * 0.35f, h.toFloat(), paint)
        canvas.drawRect(w * 0.65f, 0f, w.toFloat(), h.toFloat(), paint)

        // Waterfall stream
        paint.color = Color.rgb(200, 230, 255)
        canvas.drawRect(w * 0.35f, 0f, w * 0.65f, h * 0.8f, paint)

        // Spray Pool
        paint.color = Color.rgb(100, 180, 220)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)

        // Rainbow Arc
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f
        paint.color = Color.argb(180, 255, 100, 100)
        canvas.drawArc(RectF(w * 0.2f, h * 0.5f, w * 0.8f, h * 0.9f), 180f, 180f, false, paint)
        paint.color = Color.argb(180, 100, 255, 100)
        canvas.drawArc(RectF(w * 0.22f, h * 0.52f, w * 0.78f, h * 0.88f), 180f, 180f, false, paint)
        paint.style = Paint.Style.FILL
    }

    // 14: Golden Desert Dunes
    private fun drawDesertDunes(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(180, 50, 40),
            Color.rgb(240, 130, 50),
            Color.rgb(255, 200, 80)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Dunes
        paint.color = Color.rgb(220, 130, 40)
        val d1 = Path().apply {
            moveTo(0f, h * 0.5f)
            cubicTo(w * 0.4f, h * 0.45f, w * 0.7f, h * 0.65f, w.toFloat(), h * 0.55f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(d1, paint)

        paint.color = Color.rgb(170, 80, 30) // Shadow side
        val d2 = Path().apply {
            moveTo(w * 0.4f, h * 0.48f)
            cubicTo(w * 0.6f, h * 0.6f, w * 0.8f, h * 0.75f, w.toFloat(), h * 0.85f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(w * 0.4f, h.toFloat())
            close()
        }
        canvas.drawPath(d2, paint)
    }

    // 15: Northern Lights Aurora
    private fun drawNorthernLights(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(5, 10, 25),
            Color.rgb(10, 30, 50)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Stars
        paint.color = Color.WHITE
        for (i in 0..40) {
            val sx = (i * 37) % w
            val sy = (i * 23) % (h / 2)
            canvas.drawCircle(sx.toFloat(), sy.toFloat(), 2f, paint)
        }

        // Aurora Ribbon (Green & Violet)
        paint.color = Color.argb(180, 50, 255, 150)
        val aurora1 = Path().apply {
            moveTo(0f, h * 0.2f)
            cubicTo(w * 0.3f, h * 0.05f, w * 0.6f, h * 0.4f, w.toFloat(), h * 0.15f)
            lineTo(w.toFloat(), h * 0.45f)
            cubicTo(w * 0.6f, h * 0.6f, w * 0.3f, h * 0.2f, 0f, h * 0.4f)
            close()
        }
        canvas.drawPath(aurora1, paint)

        // Snow Mountains
        paint.color = Color.rgb(20, 35, 50)
        val snowMtn = Path().apply {
            moveTo(0f, h * 0.7f)
            lineTo(w * 0.35f, h * 0.5f)
            lineTo(w * 0.7f, h * 0.75f)
            lineTo(w.toFloat(), h * 0.6f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(snowMtn, paint)
    }

    // 16: Grand Canyon
    private fun drawGrandCanyon(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(100, 160, 230),
            Color.rgb(220, 210, 190)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Canyon Wall Left
        paint.color = Color.rgb(180, 70, 50)
        val cLeft = Path().apply {
            moveTo(0f, h * 0.3f)
            lineTo(w * 0.4f, h * 0.4f)
            lineTo(w * 0.3f, h * 0.8f)
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(cLeft, paint)

        // Canyon Wall Right
        paint.color = Color.rgb(140, 50, 40)
        val cRight = Path().apply {
            moveTo(w.toFloat(), h * 0.25f)
            lineTo(w * 0.55f, h * 0.35f)
            lineTo(w * 0.65f, h * 0.85f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(cRight, paint)

        // River at bottom
        paint.color = Color.rgb(40, 120, 130)
        canvas.drawRect(w * 0.3f, h * 0.85f, w * 0.65f, h.toFloat(), paint)
    }

    // 17: Golden Autumn Woods
    private fun drawAutumnWoods(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(255, 180, 80),
            Color.rgb(255, 220, 140)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Ground Leaves
        paint.color = Color.rgb(180, 80, 20)
        canvas.drawRect(0f, h * 0.7f, w.toFloat(), h.toFloat(), paint)

        // Tree Canopies (Orange/Gold/Red)
        paint.color = Color.rgb(230, 90, 20)
        canvas.drawCircle(w * 0.2f, h * 0.35f, w * 0.25f, paint)

        paint.color = Color.rgb(240, 160, 20)
        canvas.drawCircle(w * 0.5f, h * 0.25f, w * 0.3f, paint)

        paint.color = Color.rgb(200, 40, 30)
        canvas.drawCircle(w * 0.8f, h * 0.35f, w * 0.25f, paint)

        // Trunks
        paint.color = Color.rgb(60, 40, 30)
        canvas.drawRect(w * 0.18f, h * 0.45f, w * 0.22f, h * 0.75f, paint)
        canvas.drawRect(w * 0.48f, h * 0.4f, w * 0.52f, h * 0.75f, paint)
        canvas.drawRect(w * 0.78f, h * 0.45f, w * 0.82f, h * 0.75f, paint)
    }

    // 18: Volcanic Lava Lake
    private fun drawVolcano(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(15, 10, 20),
            Color.rgb(60, 20, 30),
            Color.rgb(140, 40, 20)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Volcano Peak
        paint.color = Color.rgb(35, 30, 35)
        val volc = Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(w * 0.35f, h * 0.35f)
            lineTo(w * 0.65f, h * 0.35f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(volc, paint)

        // Lava Flow
        paint.color = Color.rgb(255, 100, 0)
        val lava = Path().apply {
            moveTo(w * 0.45f, h * 0.35f)
            cubicTo(w * 0.4f, h * 0.6f, w * 0.6f, h * 0.7f, w * 0.5f, h.toFloat())
            lineTo(w * 0.65f, h.toFloat())
            cubicTo(w * 0.7f, h * 0.7f, w * 0.55f, h * 0.6f, w * 0.55f, h * 0.35f)
            close()
        }
        canvas.drawPath(lava, paint)

        // Crater Glow
        paint.color = Color.rgb(255, 220, 50)
        canvas.drawRect(w * 0.35f, h * 0.33f, w * 0.65f, h * 0.37f, paint)
    }

    // 19: Cherry Blossom Garden
    private fun drawCherryBlossoms(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(180, 210, 240),
            Color.rgb(230, 240, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Japanese Pagoda Silhouette
        paint.color = Color.rgb(60, 40, 50)
        canvas.drawRect(w * 0.65f, h * 0.3f, w * 0.85f, h * 0.7f, paint)

        // Roof 1 & Roof 2
        val r1 = Path().apply {
            moveTo(w * 0.6f, h * 0.45f)
            lineTo(w * 0.75f, h * 0.38f)
            lineTo(w * 0.9f, h * 0.45f)
            close()
        }
        canvas.drawPath(r1, paint)
        val r2 = Path().apply {
            moveTo(w * 0.62f, h * 0.32f)
            lineTo(w * 0.75f, h * 0.25f)
            lineTo(w * 0.88f, h * 0.32f)
            close()
        }
        canvas.drawPath(r2, paint)

        // Pond & Red Bridge
        paint.color = Color.rgb(60, 120, 140)
        canvas.drawRect(0f, h * 0.7f, w.toFloat(), h.toFloat(), paint)

        paint.color = Color.rgb(200, 50, 40)
        paint.strokeWidth = 12f
        paint.style = Paint.Style.STROKE
        canvas.drawArc(RectF(w * 0.1f, h * 0.65f, w * 0.6f, h * 0.85f), 180f, 180f, false, paint)
        paint.style = Paint.Style.FILL

        // Sakura Blossoms (Pink clouds)
        paint.color = Color.rgb(255, 170, 200)
        canvas.drawCircle(w * 0.2f, h * 0.25f, w * 0.18f, paint)
        canvas.drawCircle(w * 0.35f, h * 0.2f, w * 0.15f, paint)
    }
}
