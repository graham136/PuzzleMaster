package com.example.puzzlemaster.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import com.example.puzzlemaster.model.PieceGeometry
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.PuzzlePiece
import kotlin.math.min
import kotlin.random.Random

/** Cuts a puzzle image into rectangular tiles or interlocking jigsaw pieces. */
object PieceCutter {

    /** Knob height as a fraction of the piece's shorter side. */
    private const val TAB_FRACTION = 0.22f

    data class CutResult(
        val pieces: Map<Int, PuzzlePiece>,
        val geometry: PieceGeometry
    )

    /**
     * [seed] fixes which edges get a knob and which get a hole, so the same puzzle and
     * difficulty always cut the same way (a resumed game matches the one that was saved).
     */
    fun cut(fullImage: ImageBitmap, cols: Int, rows: Int, style: PieceStyle, seed: Int): CutResult {
        val source = fullImage.asAndroidBitmap()
        val pieceW = source.width / cols
        val pieceH = source.height / rows
        return when (style) {
            PieceStyle.RECTANGLE -> cutRectangles(source, cols, rows, pieceW, pieceH)
            PieceStyle.JIGSAW -> cutJigsaw(source, cols, rows, pieceW, pieceH, seed)
        }
    }

    private fun cutRectangles(source: Bitmap, cols: Int, rows: Int, pieceW: Int, pieceH: Int): CutResult {
        val map = mutableMapOf<Int, PuzzlePiece>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val id = r * cols + c
                val cropped = Bitmap.createBitmap(source, c * pieceW, r * pieceH, pieceW, pieceH)
                map[id] = PuzzlePiece(id, r, c, cropped.asImageBitmap())
            }
        }
        return CutResult(map, PieceGeometry(pieceW, pieceH, tab = 0))
    }

    private fun cutJigsaw(source: Bitmap, cols: Int, rows: Int, pieceW: Int, pieceH: Int, seed: Int): CutResult {
        val tab = (min(pieceW, pieceH) * TAB_FRACTION).toInt()
        val geometry = PieceGeometry(pieceW, pieceH, tab)
        val random = Random(seed)

        // +1 = knob sticks out of the piece above/left of the edge, -1 = knob goes into it.
        val horizontalEdges = Array(rows - 1) { IntArray(cols) { if (random.nextBoolean()) 1 else -1 } }
        val verticalEdges = Array(rows) { IntArray(cols - 1) { if (random.nextBoolean()) 1 else -1 } }

        val clipPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = 0x66000000
        }

        val map = mutableMapOf<Int, PuzzlePiece>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val id = r * cols + c
                // Edge types from this piece's point of view: +1 knob out, -1 hole in, 0 flat border.
                val top = if (r == 0) 0 else -horizontalEdges[r - 1][c]
                val bottom = if (r == rows - 1) 0 else horizontalEdges[r][c]
                val left = if (c == 0) 0 else -verticalEdges[r][c - 1]
                val right = if (c == cols - 1) 0 else verticalEdges[r][c]

                val outline = piecePath(geometry, top, right, bottom, left)
                val bitmap = Bitmap.createBitmap(geometry.bitmapWidth, geometry.bitmapHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                val androidPath = outline.asAndroidPath()

                canvas.save()
                canvas.clipPath(androidPath)
                // Place the full image so this piece's cell lands at (tab, tab)
                canvas.drawBitmap(
                    source,
                    (tab - c * pieceW).toFloat(),
                    (tab - r * pieceH).toFloat(),
                    clipPaint
                )
                canvas.restore()
                canvas.drawPath(androidPath, outlinePaint)

                map[id] = PuzzlePiece(id, r, c, bitmap.asImageBitmap(), outline)
            }
        }
        return CutResult(map, geometry)
    }

    /** Outline of one piece, traced clockwise, in padded-bitmap pixel coordinates. */
    private fun piecePath(g: PieceGeometry, top: Int, right: Int, bottom: Int, left: Int): Path {
        val t = g.tab.toFloat()
        val x0 = t
        val y0 = t
        val x1 = t + g.pieceWidth
        val y1 = t + g.pieceHeight
        return Path().apply {
            moveTo(x0, y0)
            edge(x0, y0, x1, y0, top, t)
            edge(x1, y0, x1, y1, right, t)
            edge(x1, y1, x0, y1, bottom, t)
            edge(x0, y1, x0, y0, left, t)
            close()
        }
    }

    /**
     * Draws one edge from (ax, ay) to (bx, by). The knob is centred on the edge and sized in
     * units of the tab height [t]: (u, v) is u along the edge from its centre, v outwards.
     */
    private fun Path.edge(ax: Float, ay: Float, bx: Float, by: Float, type: Int, t: Float) {
        if (type == 0) {
            lineTo(bx, by)
            return
        }
        val length = kotlin.math.hypot(bx - ax, by - ay)
        val dx = (bx - ax) / length
        val dy = (by - ay) / length
        // Outward normal of a clockwise outline
        val nx = dy
        val ny = -dx
        val cx = (ax + bx) / 2
        val cy = (ay + by) / 2
        val sign = type.toFloat()

        fun px(u: Float, v: Float) = cx + dx * u * t + nx * v * t * sign
        fun py(u: Float, v: Float) = cy + dy * u * t + ny * v * t * sign

        lineTo(px(-0.6f, 0f), py(-0.6f, 0f))
        cubicTo(px(-0.4f, 0f), py(-0.4f, 0f), px(-0.4f, 0.25f), py(-0.4f, 0.25f), px(-0.6f, 0.45f), py(-0.6f, 0.45f))
        cubicTo(px(-0.9f, 0.75f), py(-0.9f, 0.75f), px(-0.5f, 1f), py(-0.5f, 1f), px(0f, 1f), py(0f, 1f))
        cubicTo(px(0.5f, 1f), py(0.5f, 1f), px(0.9f, 0.75f), py(0.9f, 0.75f), px(0.6f, 0.45f), py(0.6f, 0.45f))
        cubicTo(px(0.4f, 0.25f), py(0.4f, 0.25f), px(0.4f, 0f), py(0.4f, 0f), px(0.6f, 0f), py(0.6f, 0f))
        lineTo(bx, by)
    }
}
