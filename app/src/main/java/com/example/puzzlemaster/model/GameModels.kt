package com.example.puzzlemaster.model

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path

/**
 * Square grids only, so every piece has the same shape as the (square) picture's cells.
 * Enum names are stored in saved games: EASY and HARD keep their old grids so those saves still
 * load (an old 8x4 NORMAL save no longer matches 6x6 and is discarded on load).
 */
enum class Difficulty(
    val displayName: String,
    val cols: Int,
    val rows: Int,
    val hintsAllowed: Boolean,
    val color: Long
) {
    STARTER("Starter", 3, 3, hintsAllowed = true, color = 0xFF26A69A),
    EASY("Easy", 4, 4, hintsAllowed = true, color = 0xFF4CAF50),
    NORMAL("Normal", 6, 6, hintsAllowed = true, color = 0xFFFF9800),
    HARD("Hard", 8, 8, hintsAllowed = false, color = 0xFFE53935),
    EXPERT("Expert", 10, 10, hintsAllowed = false, color = 0xFF8E24AA);

    val pieceCount: Int get() = cols * rows

    val description: String
        get() = "$pieceCount pieces · " + if (hintsAllowed) "hints" else "peek only"
}

/** Colour of the empty puzzle board, chosen by the player. */
enum class BoardBackground(val displayName: String, val color: Long, val lineColor: Long) {
    MIDNIGHT("Midnight", 0xFF1B0B28, 0x44FFFFFF),
    NAVY("Navy", 0xFF0D1B2A, 0x44FFFFFF),
    FELT("Felt", 0xFF1E3B2A, 0x55FFFFFF),
    WOOD("Wood", 0xFF4A3222, 0x55FFFFFF),
    SLATE("Slate", 0xFF3A3F47, 0x55FFFFFF),
    LINEN("Linen", 0xFFE8E2D6, 0x66000000)
}

enum class PieceStyle(val displayName: String) {
    JIGSAW("Jigsaw"),
    RECTANGLE("Rectangles")
}

/** Gallery sections, in display order. */
enum class PuzzleCategory(val displayName: String) {
    BUILDING("Landmarks"),
    NATURE("Nature"),
    ANIMAL("Animals"),
    FLOWER("Flowers & Gardens"),
    SEASON("Seasons & Holidays"),
    HOME("Cozy Homes"),
    FOOD("Food"),
    ART("Art")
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
    val hintsUsed: Int = 0,
    val rotationMode: Boolean = false,
    val rotations: Map<Int, Int> = emptyMap(), // pieceId -> quarter turns clockwise (1..3)
    val elapsedSeconds: Int = 0,
    val mistakes: Int = 0,
    val dailyDay: Int? = null // day number when this is a daily puzzle
)
