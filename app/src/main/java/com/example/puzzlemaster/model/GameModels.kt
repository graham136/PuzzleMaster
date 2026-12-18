package com.example.puzzlemaster.model

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path

enum class Difficulty(
    val displayName: String,
    val pieceCount: Int,
    val cols: Int,
    val rows: Int,
    val hintsAllowed: Boolean,
    val description: String
) {
    EASY(
        displayName = "Easy",
        pieceCount = 16,
        cols = 4,
        rows = 4,
        hintsAllowed = true,
        description = "16 pieces with hints"
    ),
    NORMAL(
        displayName = "Normal",
        pieceCount = 32,
        cols = 8,
        rows = 4,
        hintsAllowed = true,
        description = "32 pieces with hints"
    ),
    HARD(
        displayName = "Hard",
        pieceCount = 64,
        cols = 8,
        rows = 8,
        hintsAllowed = false,
        description = "64 pieces no hints"
    )
}

enum class PieceStyle(val displayName: String) {
    JIGSAW("Jigsaw"),
    RECTANGLE("Rectangles")
}

enum class PuzzleCategory {
    BUILDING,
    NATURE
}

data class PuzzlePiece(
    val id: Int, // Correct index in grid: row * cols + col
    val correctRow: Int,
    val correctCol: Int,
    val imageBitmap: ImageBitmap,
    // Jigsaw outline in the piece bitmap's pixel coordinates (null for rectangular tiles)
    val outline: Path? = null
)

/**
 * Size of every piece in source-image pixels. Jigsaw pieces are drawn on a bitmap padded by
 * [tab] pixels on every side so the knobs can stick out into neighbouring cells.
 */
data class PieceGeometry(
    val pieceWidth: Int,
    val pieceHeight: Int,
    val tab: Int
) {
    val bitmapWidth: Int get() = pieceWidth + 2 * tab
    val bitmapHeight: Int get() = pieceHeight + 2 * tab
}

data class SavedGameState(
    val puzzleId: Int,
    val difficulty: Difficulty,
    val placedPieces: Map<Int, Int>, // slotIndex -> pieceId
    val remainingPieceIds: List<Int>,
    val pieceStyle: PieceStyle = PieceStyle.JIGSAW,
    val hintsUsed: Int = 0
)
