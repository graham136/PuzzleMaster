package com.example.puzzlemaster.model

import androidx.compose.ui.graphics.ImageBitmap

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

enum class PuzzleCategory {
    BUILDING,
    NATURE
}

data class PuzzlePiece(
    val id: Int, // Correct index in grid: row * cols + col
    val correctRow: Int,
    val correctCol: Int,
    val imageBitmap: ImageBitmap
)

data class SavedGameState(
    val puzzleId: Int,
    val difficulty: Difficulty,
    val placedPieces: Map<Int, Int>, // slotIndex -> pieceId
    val remainingPieceIds: List<Int>,
    val hintsUsed: Int = 0
)
