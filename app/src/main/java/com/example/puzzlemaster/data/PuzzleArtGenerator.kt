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
            // Apply subtle photographic vignette overlay for realistic camera photo effect
            drawPhotoVignette(canvas, paint, width, height)

            bitmap.asImageBitmap()
        }
    }

    // Helper: Photorealistic multi-stop gradient background
    private fun drawSkyGradient(canvas: Canvas, paint: Paint, width: Int, height: Int, colors: IntArray, positions: FloatArray? = null) {
        paint.shader = LinearGradient(
            0f, 0f, 0f, height.toFloat(),
            colors, positions, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
    }

    // Helper: Camera lens vignette overlay for realistic photographic depth
    private fun drawPhotoVignette(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = (w.coerceAtLeast(h) * 0.75f)

        paint.shader = RadialGradient(
            cx, cy, radius,
            intArrayOf(Color.TRANSPARENT, Color.argb(40, 0, 0, 0), Color.argb(120, 0, 0, 0)),
            floatArrayOf(0f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
    }

    // Helper: Radial Sun flare glow
    private fun drawSunGlow(canvas: Canvas, paint: Paint, cx: Float, cy: Float, radius: Float, innerColor: Int, outerColor: Int) {
        paint.shader = RadialGradient(
            cx, cy, radius,
            intArrayOf(innerColor, outerColor, Color.TRANSPARENT),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, paint)
        paint.shader = null
    }

    // Helper: Realistic clouds
    private fun drawRealisticClouds(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        paint.color = Color.argb(60, 255, 255, 255)
        for (i in 0..4) {
            val cx = w * (0.15f + i * 0.22f)
            val cy = h * (0.12f + (i % 2) * 0.08f)
            canvas.drawCircle(cx, cy, w * 0.12f, paint)
            canvas.drawCircle(cx + w * 0.08f, cy + h * 0.02f, w * 0.09f, paint)
            canvas.drawCircle(cx - w * 0.08f, cy + h * 0.02f, w * 0.08f, paint)
        }
    }

    // 0: Eiffel Tower (Photorealistic Sunset Paris)
    private fun drawEiffelTower(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(18, 12, 45),
            Color.rgb(75, 25, 80),
            Color.rgb(185, 60, 60),
            Color.rgb(240, 140, 50),
            Color.rgb(255, 210, 110)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.65f, w * 0.35f, Color.argb(220, 255, 240, 180), Color.argb(120, 255, 120, 40))
        drawRealisticClouds(canvas, paint, w, h)

        // Seine River with Realistic Water Reflections
        paint.shader = LinearGradient(0f, h * 0.8f, 0f, h.toFloat(), intArrayOf(Color.rgb(45, 60, 95), Color.rgb(20, 30, 55)), null, Shader.TileMode.CLAMP)
        val riverPath = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(w * 0.3f, h * 0.82f, w * 0.7f, h * 0.88f, w.toFloat(), h * 0.85f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(riverPath, paint)
        paint.shader = null

        // River sunset reflections & city ripples
        paint.color = Color.argb(120, 255, 180, 80)
        for (i in 0..12) {
            val ry = h * (0.86f + i * 0.01f)
            val rx = w * (0.35f - i * 0.01f)
            canvas.drawRect(rx, ry, rx + w * (0.3f + i * 0.02f), ry + 3f, paint)
        }

        // Champ de Mars Lawns & Trees
        paint.color = Color.rgb(25, 60, 35)
        canvas.drawRect(0f, h * 0.74f, w.toFloat(), h * 0.85f, paint)

        // Tree Silhouettes
        paint.color = Color.rgb(15, 40, 25)
        for (i in 0..15) {
            val tx = (i * 55) % w
            canvas.drawCircle(tx.toFloat(), h * 0.76f, 16f, paint)
        }

        // Eiffel Tower Metallic Iron Lattice Structure with Warm Lights
        paint.color = Color.rgb(35, 28, 32)
        // Base legs
        val baseLegs = Path().apply {
            moveTo(w * 0.28f, h * 0.76f)
            lineTo(w * 0.35f, h * 0.52f)
            lineTo(w * 0.43f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.76f)
            close()
            moveTo(w * 0.60f, h * 0.76f)
            lineTo(w * 0.57f, h * 0.52f)
            lineTo(w * 0.65f, h * 0.52f)
            lineTo(w * 0.72f, h * 0.76f)
            close()
        }
        canvas.drawPath(baseLegs, paint)

        // Base Arch
        val arch = Path().apply {
            moveTo(w * 0.40f, h * 0.76f)
            cubicTo(w * 0.43f, h * 0.62f, w * 0.57f, h * 0.62f, w * 0.60f, h * 0.76f)
            lineTo(w * 0.64f, h * 0.76f)
            cubicTo(w * 0.58f, h * 0.59f, w * 0.42f, h * 0.59f, w * 0.36f, h * 0.76f)
            close()
        }
        canvas.drawPath(arch, paint)

        // Middle Platforms
        canvas.drawRect(w * 0.34f, h * 0.52f, w * 0.66f, h * 0.54f, paint)
        canvas.drawRect(w * 0.38f, h * 0.35f, w * 0.62f, h * 0.37f, paint)

        // Spire Tower Body
        val spire = Path().apply {
            moveTo(w * 0.40f, h * 0.52f)
            lineTo(w * 0.475f, h * 0.12f)
            lineTo(w * 0.525f, h * 0.12f)
            lineTo(w * 0.60f, h * 0.52f)
            close()
        }
        canvas.drawPath(spire, paint)

        // Top Searchlight Beam
        paint.color = Color.argb(100, 255, 255, 210)
        val beam = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.05f, 0f)
            lineTo(w * 0.25f, 0f)
            close()
        }
        canvas.drawPath(beam, paint)

        // Illuminated Amber Lights on Tower
        paint.color = Color.rgb(255, 215, 110)
        canvas.drawCircle(w * 0.5f, h * 0.12f, 6f, paint)
        paint.strokeWidth = 3f
        canvas.drawLine(w * 0.34f, h * 0.53f, w * 0.66f, h * 0.53f, paint)
        canvas.drawLine(w * 0.38f, h * 0.36f, w * 0.62f, h * 0.36f, paint)
    }

    // 1: Taj Mahal (Photorealistic Sunrise Marble & Pool Reflection)
    private fun drawTajMahal(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(220, 130, 160),
            Color.rgb(245, 175, 170),
            Color.rgb(255, 215, 180),
            Color.rgb(255, 235, 200)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.3f, w * 0.4f, Color.argb(140, 255, 245, 210), Color.argb(40, 255, 180, 150))
        drawRealisticClouds(canvas, paint, w, h)

        // Gardens & Base Platform
        paint.color = Color.rgb(45, 95, 55)
        canvas.drawRect(0f, h * 0.62f, w.toFloat(), h.toFloat(), paint)

        // Central Reflecting Pool
        paint.shader = LinearGradient(0f, h * 0.65f, 0f, h.toFloat(), intArrayOf(Color.rgb(180, 205, 220), Color.rgb(140, 175, 195)), null, Shader.TileMode.CLAMP)
        val pool = Path().apply {
            moveTo(w * 0.28f, h * 0.65f)
            lineTo(w * 0.72f, h * 0.65f)
            lineTo(w * 0.95f, h.toFloat())
            lineTo(w * 0.05f, h.toFloat())
            close()
        }
        canvas.drawPath(pool, paint)
        paint.shader = null

        // Taj Building Base Platform (White Marble)
        paint.color = Color.rgb(245, 242, 238)
        canvas.drawRect(w * 0.18f, h * 0.52f, w * 0.82f, h * 0.62f, paint)

        // Main Taj Building Block
        canvas.drawRect(w * 0.28f, h * 0.35f, w * 0.72f, h * 0.52f, paint)

        // Main Archway Shadow
        paint.color = Color.rgb(75, 60, 65)
        val arch = Path().apply {
            moveTo(w * 0.42f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.42f)
            cubicTo(w * 0.42f, h * 0.36f, w * 0.58f, h * 0.36f, w * 0.58f, h * 0.42f)
            lineTo(w * 0.58f, h * 0.52f)
            close()
        }
        canvas.drawPath(arch, paint)

        // Central Marble Dome
        paint.color = Color.rgb(252, 250, 245)
        val dome = Path().apply {
            moveTo(w * 0.37f, h * 0.35f)
            cubicTo(w * 0.34f, h * 0.18f, w * 0.66f, h * 0.18f, w * 0.63f, h * 0.35f)
            close()
        }
        canvas.drawPath(dome, paint)

        // Golden Finial
        paint.color = Color.rgb(220, 180, 80)
        canvas.drawRect(w * 0.495f, h * 0.14f, w * 0.505f, h * 0.2f, paint)

        // Corner Minarets (Towers)
        paint.color = Color.rgb(242, 238, 232)
        canvas.drawRect(w * 0.16f, h * 0.28f, w * 0.20f, h * 0.62f, paint)
        canvas.drawRect(w * 0.80f, h * 0.28f, w * 0.84f, h * 0.62f, paint)
        canvas.drawCircle(w * 0.18f, h * 0.27f, w * 0.026f, paint)
        canvas.drawCircle(w * 0.82f, h * 0.27f, w * 0.026f, paint)

        // Reflection of Taj in Water Pool
        paint.color = Color.argb(90, 240, 235, 225)
        val refl = Path().apply {
            moveTo(w * 0.3f, h * 0.65f)
            lineTo(w * 0.5f, h * 0.92f)
            lineTo(w * 0.7f, h * 0.65f)
            close()
        }
        canvas.drawPath(refl, paint)
    }

    // 2: Colosseum (Photorealistic Roman Sunlight & Stone Ruins)
    private fun drawColosseum(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(35, 105, 195),
            Color.rgb(110, 175, 235),
            Color.rgb(220, 215, 200)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.82f, h * 0.22f, w * 0.25f, Color.argb(200, 255, 245, 200), Color.argb(80, 255, 200, 120))
        drawRealisticClouds(canvas, paint, w, h)

        // Italian Landscape Hill
        paint.color = Color.rgb(155, 135, 85)
        canvas.drawOval(RectF(-w * 0.2f, h * 0.62f, w * 1.2f, h * 1.1f), paint)

        // Colosseum Travertine Stone Structure
        paint.color = Color.rgb(215, 180, 130)
        val colRect = RectF(w * 0.08f, h * 0.35f, w * 0.92f, h * 0.75f)
        canvas.drawRoundRect(colRect, 35f, 35f, paint)

        // Outer Tier Ruined Cutaway
        paint.color = Color.rgb(235, 215, 185)
        val cutaway = Path().apply {
            moveTo(w * 0.48f, h * 0.35f)
            lineTo(w * 0.92f, h * 0.46f)
            lineTo(w * 0.92f, h * 0.35f)
            close()
        }
        canvas.drawPath(cutaway, paint)

        // Arch Shadows Grid (3 Tiers)
        paint.color = Color.rgb(75, 45, 25)
        for (row in 0..2) {
            val rowY = h * (0.42f + row * 0.1f)
            for (col in 0..7) {
                val archX = w * (0.13f + col * 0.095f)
                val archPath = Path().apply {
                    addRoundRect(RectF(archX, rowY, archX + w * 0.055f, rowY + h * 0.075f), 12f, 12f, Path.Direction.CW)
                }
                canvas.drawPath(archPath, paint)
            }
        }

        // Cypress Trees
        paint.color = Color.rgb(30, 70, 40)
        canvas.drawOval(RectF(w * 0.02f, h * 0.58f, w * 0.07f, h * 0.78f), paint)
        canvas.drawOval(RectF(w * 0.93f, h * 0.58f, w * 0.98f, h * 0.78f), paint)
    }

    // 3: Big Ben (Photorealistic London Dusk & Thames Reflection)
    private fun drawBigBen(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(10, 20, 45),
            Color.rgb(30, 45, 85),
            Color.rgb(140, 65, 40),
            Color.rgb(210, 110, 50)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.35f, h * 0.55f, w * 0.3f, Color.argb(150, 255, 180, 90), Color.argb(40, 255, 100, 40))

        // River Thames Water
        paint.shader = LinearGradient(0f, h * 0.75f, 0f, h.toFloat(), intArrayOf(Color.rgb(15, 30, 55), Color.rgb(8, 18, 35)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // River Lights Reflection
        paint.color = Color.argb(120, 255, 200, 100)
        canvas.drawRect(w * 0.42f, h * 0.77f, w * 0.72f, h.toFloat(), paint)

        // Westminster Palace Base
        paint.color = Color.rgb(65, 55, 50)
        canvas.drawRect(w * 0.1f, h * 0.55f, w * 0.9f, h * 0.78f, paint)

        // Big Ben Tower Body
        paint.color = Color.rgb(75, 65, 60)
        canvas.drawRect(w * 0.46f, h * 0.15f, w * 0.68f, h * 0.78f, paint)

        // Clock Face Frame
        paint.color = Color.rgb(95, 85, 80)
        canvas.drawRect(w * 0.44f, h * 0.22f, w * 0.70f, h * 0.36f, paint)

        // Glowing Clock Face
        paint.color = Color.rgb(255, 245, 190)
        canvas.drawCircle(w * 0.57f, h * 0.29f, w * 0.095f, paint)
        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(w * 0.57f, h * 0.29f, w * 0.085f, paint)
        canvas.drawLine(w * 0.57f, h * 0.29f, w * 0.57f, h * 0.23f, paint)
        canvas.drawLine(w * 0.57f, h * 0.29f, w * 0.62f, h * 0.29f, paint)
        paint.style = Paint.Style.FILL

        // Spire Roof
        paint.color = Color.rgb(45, 40, 38)
        val spire = Path().apply {
            moveTo(w * 0.46f, h * 0.15f)
            lineTo(w * 0.57f, h * 0.02f)
            lineTo(w * 0.68f, h * 0.15f)
            close()
        }
        canvas.drawPath(spire, paint)
    }

    // 4: Great Wall of China (Photorealistic Mountain Haze Vista)
    private fun drawGreatWall(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(105, 165, 235),
            Color.rgb(180, 215, 250),
            Color.rgb(230, 235, 245)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.2f, h * 0.2f, w * 0.2f, Color.argb(180, 255, 245, 200), Color.argb(50, 255, 210, 140))
        drawRealisticClouds(canvas, paint, w, h)

        // Distant Hazy Mountains
        paint.color = Color.rgb(100, 140, 110)
        val m1 = Path().apply {
            moveTo(0f, h * 0.55f)
            lineTo(w * 0.35f, h * 0.32f)
            lineTo(w * 0.75f, h * 0.5f)
            lineTo(w.toFloat(), h * 0.38f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(m1, paint)

        // Closer Mountain Ridge
        paint.color = Color.rgb(55, 110, 60)
        val m2 = Path().apply {
            moveTo(0f, h * 0.68f)
            lineTo(w * 0.5f, h * 0.42f)
            lineTo(w.toFloat(), h * 0.6f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(m2, paint)

        // Winding Stone Wall
        paint.color = Color.rgb(175, 165, 145)
        val wall = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.3f, h * 0.72f, w * 0.45f, h * 0.55f, w * 0.62f, h * 0.48f)
            lineTo(w * 0.70f, h * 0.51f)
            cubicTo(w * 0.48f, h * 0.6f, w * 0.35f, h * 0.78f, 0f, h * 0.98f)
            close()
        }
        canvas.drawPath(wall, paint)

        // Watchtower Structure
        paint.color = Color.rgb(135, 125, 110)
        canvas.drawRect(w * 0.58f, h * 0.40f, w * 0.70f, h * 0.50f, paint)
        paint.color = Color.rgb(90, 80, 70)
        val roof = Path().apply {
            moveTo(w * 0.56f, h * 0.40f)
            lineTo(w * 0.64f, h * 0.35f)
            lineTo(w * 0.72f, h * 0.40f)
            close()
        }
        canvas.drawPath(roof, paint)
    }

    // 5: Statue of Liberty (Photorealistic NYC Harbor Sunset)
    private fun drawStatueOfLiberty(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(135, 30, 85),
            Color.rgb(215, 75, 55),
            Color.rgb(250, 160, 70),
            Color.rgb(255, 210, 110)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.65f, h * 0.45f, w * 0.3f, Color.argb(190, 255, 235, 170), Color.argb(60, 255, 100, 40))

        // Harbor Water
        paint.shader = LinearGradient(0f, h * 0.72f, 0f, h.toFloat(), intArrayOf(Color.rgb(25, 50, 80), Color.rgb(12, 28, 48)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.72f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Stone Pedestal
        paint.color = Color.rgb(135, 125, 115)
        canvas.drawRect(w * 0.36f, h * 0.54f, w * 0.64f, h * 0.78f, paint)

        // Copper Verdigris Statue Body
        paint.color = Color.rgb(85, 155, 135)
        val body = Path().apply {
            moveTo(w * 0.43f, h * 0.54f)
            lineTo(w * 0.45f, h * 0.28f)
            lineTo(w * 0.55f, h * 0.28f)
            lineTo(w * 0.57f, h * 0.54f)
            close()
        }
        canvas.drawPath(body, paint)

        // Head & Spiked Crown
        canvas.drawCircle(w * 0.5f, h * 0.23f, w * 0.045f, paint)
        paint.strokeWidth = 4f
        for (i in -3..3) {
            val angle = i * 25.0 * PI / 180.0
            val x2 = w * 0.5f + (sin(angle) * w * 0.08f).toFloat()
            val y2 = h * 0.23f - (cos(angle) * h * 0.08f).toFloat()
            canvas.drawLine(w * 0.5f, h * 0.23f, x2, y2, paint)
        }

        // Arm & Glowing Torch
        paint.style = Paint.Style.FILL
        val arm = Path().apply {
            moveTo(w * 0.54f, h * 0.30f)
            lineTo(w * 0.63f, h * 0.12f)
            lineTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.57f, h * 0.32f)
            close()
        }
        canvas.drawPath(arm, paint)
        drawSunGlow(canvas, paint, w * 0.64f, h * 0.10f, w * 0.08f, Color.rgb(255, 235, 100), Color.argb(100, 255, 120, 0))
    }

    // 6: Pyramids of Giza (Photorealistic Desert Sunset Dunes)
    private fun drawPyramids(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(30, 15, 50),
            Color.rgb(160, 50, 45),
            Color.rgb(245, 120, 40),
            Color.rgb(255, 195, 70)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.42f, w * 0.28f, Color.argb(230, 255, 230, 120), Color.argb(100, 255, 90, 30))

        // Dunes background
        paint.color = Color.rgb(205, 130, 45)
        val d1 = Path().apply {
            moveTo(0f, h * 0.64f)
            cubicTo(w * 0.3f, h * 0.6f, w * 0.6f, h * 0.68f, w.toFloat(), h * 0.62f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(d1, paint)

        // Great Pyramid
        paint.color = Color.rgb(175, 105, 35)
        val p1 = Path().apply {
            moveTo(w * 0.18f, h * 0.64f)
            lineTo(w * 0.55f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.64f)
            close()
        }
        canvas.drawPath(p1, paint)

        // Pyramid Shadow Face
        paint.color = Color.rgb(125, 65, 22)
        val shadow = Path().apply {
            moveTo(w * 0.55f, h * 0.24f)
            lineTo(w * 0.86f, h * 0.64f)
            lineTo(w * 0.52f, h * 0.64f)
            close()
        }
        canvas.drawPath(shadow, paint)

        // Foreground Dune
        paint.color = Color.rgb(225, 150, 55)
        val d2 = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.4f, h * 0.68f, w * 0.7f, h * 0.82f, w.toFloat(), h * 0.74f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(d2, paint)
    }

    // 7: Sydney Opera House (Photorealistic Harbour Sails)
    private fun drawSydneyOpera(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(55, 135, 225),
            Color.rgb(165, 205, 250),
            Color.rgb(225, 240, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.2f, h * 0.2f, w * 0.22f, Color.argb(180, 255, 255, 220), Color.argb(50, 180, 220, 255))
        drawRealisticClouds(canvas, paint, w, h)

        // Harbour Water
        paint.shader = LinearGradient(0f, h * 0.62f, 0f, h.toFloat(), intArrayOf(Color.rgb(15, 75, 145), Color.rgb(8, 45, 95)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.62f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Base Platform
        paint.color = Color.rgb(85, 80, 75)
        canvas.drawRect(w * 0.08f, h * 0.58f, w * 0.92f, h * 0.65f, paint)

        // Opera Shells (Ceramic Sail Shadows & Highlights)
        fun drawOperaShell(cx: Float, cy: Float, size: Float) {
            paint.color = Color.rgb(248, 246, 240)
            val s = Path().apply {
                moveTo(cx - size, cy)
                cubicTo(cx - size * 0.2f, cy - size * 1.55f, cx + size * 0.8f, cy - size * 0.5f, cx + size, cy)
                close()
            }
            canvas.drawPath(s, paint)
            // Inner Shell Shadow
            paint.color = Color.rgb(205, 200, 190)
            val shadow = Path().apply {
                moveTo(cx - size * 0.2f, cy - size * 1.55f)
                lineTo(cx + size * 0.8f, cy - size * 0.5f)
                lineTo(cx + size, cy)
                close()
            }
            canvas.drawPath(shadow, paint)
        }

        drawOperaShell(w * 0.35f, h * 0.58f, w * 0.18f)
        drawOperaShell(w * 0.55f, h * 0.58f, w * 0.15f)
        drawOperaShell(w * 0.72f, h * 0.58f, w * 0.12f)
    }

    // 8: Leaning Tower of Pisa (Photorealistic Tuscan Sun & Lawn)
    private fun drawLeaningTower(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(85, 160, 235),
            Color.rgb(195, 225, 255)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.8f, h * 0.2f, w * 0.22f, Color.argb(180, 255, 245, 200), Color.argb(40, 255, 200, 120))
        drawRealisticClouds(canvas, paint, w, h)

        // Tuscan Lawn
        paint.color = Color.rgb(65, 155, 65)
        canvas.drawRect(0f, h * 0.74f, w.toFloat(), h.toFloat(), paint)

        // Leaning Campanile (White Marble)
        canvas.save()
        canvas.rotate(8f, w * 0.5f, h * 0.74f)

        paint.color = Color.rgb(248, 244, 235)
        canvas.drawRect(w * 0.42f, h * 0.18f, w * 0.58f, h * 0.74f, paint)

        // Tier arches & shading
        paint.color = Color.rgb(175, 165, 155)
        for (i in 1..6) {
            val tierY = h * (0.18f + i * 0.08f)
            canvas.drawLine(w * 0.42f, tierY, w * 0.58f, tierY, paint)
        }
        canvas.restore()
    }

    // 9: Burj Khalifa (Photorealistic Dubai Night Skyline)
    private fun drawBurjKhalifa(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(8, 8, 25),
            Color.rgb(35, 15, 60),
            Color.rgb(80, 30, 95)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Downtown City Lights
        paint.color = Color.argb(160, 255, 190, 90)
        for (i in 0..40) {
            val rx = (i * 23) % w
            val ry = h * 0.68f + (i * 11) % (h * 0.22f)
            canvas.drawCircle(rx.toFloat(), ry, 3f, paint)
        }

        // Burj Spire Structure
        paint.color = Color.rgb(175, 195, 215)
        val tower = Path().apply {
            moveTo(w * 0.34f, h * 0.85f)
            lineTo(w * 0.42f, h * 0.58f)
            lineTo(w * 0.45f, h * 0.32f)
            lineTo(w * 0.495f, h * 0.06f)
            lineTo(w * 0.505f, h * 0.06f)
            lineTo(w * 0.55f, h * 0.32f)
            lineTo(w * 0.58f, h * 0.58f)
            lineTo(w * 0.66f, h * 0.85f)
            close()
        }
        canvas.drawPath(tower, paint)

        // LED Beacon Beam
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.06f, w * 0.08f, Color.CYAN, Color.argb(80, 0, 255, 255))
    }

    // 10: Enchanted Forest (Photorealistic Volumetric God Rays & Woodland)
    private fun drawEnchantedForest(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(8, 30, 20),
            Color.rgb(18, 65, 40),
            Color.rgb(35, 115, 65)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Volumetric Sunbeams (God Rays)
        paint.color = Color.argb(45, 255, 255, 180)
        for (i in 0..2) {
            val ray = Path().apply {
                moveTo(w * (0.35f + i * 0.15f), 0f)
                lineTo(w * (0.05f + i * 0.25f), h.toFloat())
                lineTo(w * (0.25f + i * 0.25f), h.toFloat())
                close()
            }
            canvas.drawPath(ray, paint)
        }

        // Redwood Tree Trunks
        paint.color = Color.rgb(45, 28, 18)
        canvas.drawRect(w * 0.08f, 0f, w * 0.22f, h.toFloat(), paint)
        canvas.drawRect(w * 0.78f, 0f, w * 0.90f, h.toFloat(), paint)

        // Forest Moss & Stream
        paint.color = Color.rgb(25, 85, 35)
        canvas.drawRect(0f, h * 0.78f, w.toFloat(), h.toFloat(), paint)

        // Winding Stream
        paint.color = Color.rgb(40, 130, 160)
        val stream = Path().apply {
            moveTo(w * 0.4f, h * 0.78f)
            cubicTo(w * 0.45f, h * 0.85f, w * 0.35f, h * 0.9f, w * 0.5f, h.toFloat())
            lineTo(w * 0.65f, h.toFloat())
            cubicTo(w * 0.5f, h * 0.9f, w * 0.55f, h * 0.85f, w * 0.5f, h * 0.78f)
            close()
        }
        canvas.drawPath(stream, paint)

        // Magic Mushrooms
        paint.color = Color.MAGENTA
        canvas.drawCircle(w * 0.32f, h * 0.84f, w * 0.045f, paint)
        paint.color = Color.CYAN
        canvas.drawCircle(w * 0.68f, h * 0.86f, w * 0.035f, paint)
    }

    // 11: Tropical Beach (Photorealistic Maldives Sunset & Water)
    private fun drawTropicalBeach(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(105, 30, 125),
            Color.rgb(225, 80, 75),
            Color.rgb(255, 175, 70)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.52f, w * 0.28f, Color.argb(230, 255, 235, 170), Color.argb(100, 255, 100, 40))

        // Ocean Water
        paint.shader = LinearGradient(0f, h * 0.55f, 0f, h * 0.72f, intArrayOf(Color.rgb(15, 125, 145), Color.rgb(25, 165, 175)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.55f, w.toFloat(), h * 0.72f, paint)
        paint.shader = null

        // Wet Golden Sand
        paint.color = Color.rgb(225, 180, 125)
        val sand = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(w * 0.4f, h * 0.64f, w * 0.7f, h * 0.74f, w.toFloat(), h * 0.70f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(sand, paint)

        // Palm Tree Trunk & Fronds
        paint.color = Color.rgb(55, 35, 18)
        paint.strokeWidth = 14f
        paint.style = Paint.Style.STROKE
        val trunk = Path().apply {
            moveTo(w * 0.88f, h.toFloat())
            cubicTo(w * 0.78f, h * 0.6f, w * 0.68f, h * 0.4f, w * 0.72f, h * 0.22f)
        }
        canvas.drawPath(trunk, paint)
        paint.style = Paint.Style.FILL

        // Palm Leaves
        paint.color = Color.rgb(18, 70, 25)
        canvas.drawCircle(w * 0.72f, h * 0.22f, w * 0.14f, paint)
    }

    // 12: Alpine Mountain & Lake (Photorealistic Swiss Peak & Reflection)
    private fun drawAlpineMountain(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(60, 120, 210),
            Color.rgb(175, 205, 245)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.8f, h * 0.2f, w * 0.25f, Color.argb(180, 255, 245, 210), Color.argb(40, 180, 210, 255))
        drawRealisticClouds(canvas, paint, w, h)

        // Jagged Granite Peak
        paint.color = Color.rgb(85, 95, 105)
        val peak = Path().apply {
            moveTo(w * 0.08f, h * 0.6f)
            lineTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.92f, h * 0.6f)
            close()
        }
        canvas.drawPath(peak, paint)

        // Snow Cap
        paint.color = Color.WHITE
        val snow = Path().apply {
            moveTo(w * 0.36f, h * 0.28f)
            lineTo(w * 0.5f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.28f)
            lineTo(w * 0.5f, h * 0.32f)
            close()
        }
        canvas.drawPath(snow, paint)

        // Mirror Turquoise Lake
        paint.shader = LinearGradient(0f, h * 0.6f, 0f, h.toFloat(), intArrayOf(Color.rgb(35, 105, 135), Color.rgb(18, 70, 95)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.6f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Mirrored Peak Reflection
        paint.color = Color.argb(90, 75, 85, 95)
        val refl = Path().apply {
            moveTo(w * 0.18f, h * 0.6f)
            lineTo(w * 0.5f, h * 0.96f)
            lineTo(w * 0.82f, h * 0.6f)
            close()
        }
        canvas.drawPath(refl, paint)
    }

    // 13: Majestic Waterfall (Photorealistic Iguazu Falls & Rainbow)
    private fun drawWaterfall(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(18, 55, 35),
            Color.rgb(45, 115, 75)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Dark Jungle Cliffs
        paint.color = Color.rgb(35, 30, 25)
        canvas.drawRect(0f, 0f, w * 0.32f, h.toFloat(), paint)
        canvas.drawRect(w * 0.68f, 0f, w.toFloat(), h.toFloat(), paint)

        // Waterfall Stream
        paint.shader = LinearGradient(0f, 0f, 0f, h * 0.78f, intArrayOf(Color.rgb(235, 245, 255), Color.rgb(180, 220, 245)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(w * 0.32f, 0f, w * 0.68f, h * 0.78f, paint)
        paint.shader = null

        // Misty Spray Pool
        paint.color = Color.rgb(90, 175, 215)
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), paint)

        // Photorealistic Rainbow Arc
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 12f
        paint.color = Color.argb(160, 255, 90, 90)
        canvas.drawArc(RectF(w * 0.18f, h * 0.48f, w * 0.82f, h * 0.90f), 180f, 180f, false, paint)
        paint.color = Color.argb(160, 90, 255, 90)
        canvas.drawArc(RectF(w * 0.20f, h * 0.50f, w * 0.80f, h * 0.88f), 180f, 180f, false, paint)
        paint.style = Paint.Style.FILL
    }

    // 14: Golden Desert Dunes (Photorealistic Sahara Sand Contrast)
    private fun drawDesertDunes(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(165, 45, 35),
            Color.rgb(230, 120, 45),
            Color.rgb(255, 190, 75)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.4f, w * 0.25f, Color.argb(210, 255, 225, 130), Color.argb(80, 255, 100, 30))

        // Dunes (Windward Side)
        paint.color = Color.rgb(215, 125, 35)
        val d1 = Path().apply {
            moveTo(0f, h * 0.48f)
            cubicTo(w * 0.4f, h * 0.42f, w * 0.7f, h * 0.62f, w.toFloat(), h * 0.52f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(d1, paint)

        // Dune Shadow Side
        paint.color = Color.rgb(160, 70, 25)
        val shadow = Path().apply {
            moveTo(w * 0.4f, h * 0.45f)
            cubicTo(w * 0.6f, h * 0.58f, w * 0.8f, h * 0.72f, w.toFloat(), h * 0.82f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(w * 0.4f, h.toFloat())
            close()
        }
        canvas.drawPath(shadow, paint)
    }

    // 15: Northern Lights Aurora (Photorealistic Arctic Sky)
    private fun drawNorthernLights(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(4, 8, 22),
            Color.rgb(8, 25, 45)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Starry Sky
        paint.color = Color.WHITE
        for (i in 0..50) {
            val sx = (i * 37) % w
            val sy = (i * 23) % (h / 2)
            canvas.drawCircle(sx.toFloat(), sy.toFloat(), 2f, paint)
        }

        // Green & Violet Aurora Curtains
        paint.color = Color.argb(170, 45, 250, 140)
        val aurora = Path().apply {
            moveTo(0f, h * 0.18f)
            cubicTo(w * 0.3f, h * 0.04f, w * 0.6f, h * 0.38f, w.toFloat(), h * 0.12f)
            lineTo(w.toFloat(), h * 0.42f)
            cubicTo(w * 0.6f, h * 0.58f, w * 0.3f, h * 0.18f, 0f, h * 0.38f)
            close()
        }
        canvas.drawPath(aurora, paint)

        // Snow-capped Arctic Mountains
        paint.color = Color.rgb(18, 30, 45)
        val mtn = Path().apply {
            moveTo(0f, h * 0.68f)
            lineTo(w * 0.35f, h * 0.48f)
            lineTo(w * 0.7f, h * 0.72f)
            lineTo(w.toFloat(), h * 0.58f)
            lineTo(w.toFloat(), h.toFloat())
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(mtn, paint)
    }

    // 16: Grand Canyon (Photorealistic Red Rock Strata)
    private fun drawGrandCanyon(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(90, 155, 225),
            Color.rgb(215, 205, 185)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Left Canyon Wall
        paint.color = Color.rgb(175, 65, 45)
        val left = Path().apply {
            moveTo(0f, h * 0.28f)
            lineTo(w * 0.42f, h * 0.38f)
            lineTo(w * 0.32f, h * 0.78f)
            lineTo(0f, h.toFloat())
            close()
        }
        canvas.drawPath(left, paint)

        // Right Canyon Wall
        paint.color = Color.rgb(135, 45, 35)
        val right = Path().apply {
            moveTo(w.toFloat(), h * 0.22f)
            lineTo(w * 0.56f, h * 0.32f)
            lineTo(w * 0.66f, h * 0.82f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(right, paint)

        // Colorado River
        paint.color = Color.rgb(35, 115, 125)
        canvas.drawRect(w * 0.32f, h * 0.82f, w * 0.66f, h.toFloat(), paint)
    }

    // 17: Golden Autumn Woods (Photorealistic Autumn Canopy & Light)
    private fun drawAutumnWoods(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(250, 175, 75),
            Color.rgb(255, 215, 135)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Leaf Ground
        paint.color = Color.rgb(175, 75, 18)
        canvas.drawRect(0f, h * 0.68f, w.toFloat(), h.toFloat(), paint)

        // Autumn Canopies (Vibrant Crimson, Blaze Orange, Gold)
        paint.color = Color.rgb(225, 85, 18)
        canvas.drawCircle(w * 0.2f, h * 0.32f, w * 0.24f, paint)

        paint.color = Color.rgb(235, 155, 18)
        canvas.drawCircle(w * 0.5f, h * 0.22f, w * 0.28f, paint)

        paint.color = Color.rgb(195, 35, 25)
        canvas.drawCircle(w * 0.8f, h * 0.32f, w * 0.24f, paint)

        // Tree Trunks
        paint.color = Color.rgb(55, 35, 25)
        canvas.drawRect(w * 0.18f, h * 0.42f, w * 0.22f, h * 0.72f, paint)
        canvas.drawRect(w * 0.48f, h * 0.38f, w * 0.52f, h * 0.72f, paint)
        canvas.drawRect(w * 0.78f, h * 0.42f, w * 0.82f, h * 0.72f, paint)
    }

    // 18: Volcanic Lava Lake (Photorealistic Crater Molten Glow)
    private fun drawVolcano(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(12, 8, 18),
            Color.rgb(55, 18, 25),
            Color.rgb(135, 35, 18)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)

        // Basalt Volcano Peak
        paint.color = Color.rgb(30, 25, 30)
        val volc = Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(w * 0.34f, h * 0.35f)
            lineTo(w * 0.66f, h * 0.35f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(volc, paint)

        // Molten Lava River
        paint.shader = LinearGradient(0f, h * 0.35f, 0f, h.toFloat(), intArrayOf(Color.rgb(255, 210, 50), Color.rgb(255, 90, 0)), null, Shader.TileMode.CLAMP)
        val lava = Path().apply {
            moveTo(w * 0.45f, h * 0.35f)
            cubicTo(w * 0.4f, h * 0.58f, w * 0.6f, h * 0.68f, w * 0.48f, h.toFloat())
            lineTo(w * 0.65f, h.toFloat())
            cubicTo(w * 0.7f, h * 0.68f, w * 0.55f, h * 0.58f, w * 0.55f, h * 0.35f)
            close()
        }
        canvas.drawPath(lava, paint)
        paint.shader = null

        // Crater Glow Flare
        drawSunGlow(canvas, paint, w * 0.5f, h * 0.35f, w * 0.2f, Color.rgb(255, 230, 80), Color.argb(100, 255, 80, 0))
    }

    // 19: Cherry Blossom Garden (Photorealistic Kyoto Sakura & Bridge)
    private fun drawCherryBlossoms(canvas: Canvas, paint: Paint, w: Int, h: Int) {
        val skyColors = intArrayOf(
            Color.rgb(175, 205, 235),
            Color.rgb(225, 235, 250)
        )
        drawSkyGradient(canvas, paint, w, h, skyColors)
        drawRealisticClouds(canvas, paint, w, h)

        // Pagoda Silhouette
        paint.color = Color.rgb(55, 35, 45)
        canvas.drawRect(w * 0.64f, h * 0.28f, w * 0.86f, h * 0.68f, paint)

        // Koi Pond Water
        paint.shader = LinearGradient(0f, h * 0.68f, 0f, h.toFloat(), intArrayOf(Color.rgb(55, 115, 135), Color.rgb(25, 75, 95)), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, h * 0.68f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Red Wooden Bridge Arc
        paint.color = Color.rgb(195, 45, 35)
        paint.strokeWidth = 14f
        paint.style = Paint.Style.STROKE
        canvas.drawArc(RectF(w * 0.08f, h * 0.62f, w * 0.62f, h * 0.82f), 180f, 180f, false, paint)
        paint.style = Paint.Style.FILL

        // Sakura Blossom Pink Canopy
        paint.color = Color.rgb(250, 165, 195)
        canvas.drawCircle(w * 0.2f, h * 0.24f, w * 0.17f, paint)
        canvas.drawCircle(w * 0.35f, h * 0.18f, w * 0.14f, paint)
    }
}
