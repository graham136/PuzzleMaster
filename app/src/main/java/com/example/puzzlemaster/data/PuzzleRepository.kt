package com.example.puzzlemaster.data

import android.content.Context
import android.content.SharedPreferences
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.SavedGameState
import kotlin.random.Random

class PuzzleRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("puzzle_master_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_SOLVED_PUZZLES = "solved_puzzles"
        private const val KEY_HAS_SAVED_GAME = "has_saved_game"
        private const val KEY_SAVED_PUZZLE_ID = "saved_puzzle_id"
        private const val KEY_SAVED_DIFFICULTY = "saved_difficulty"
        private const val KEY_SAVED_PLACED = "saved_placed" // "slot:piece,slot:piece"
        private const val KEY_SAVED_REMAINING = "saved_remaining" // "piece,piece"
        private const val KEY_SAVED_HINTS = "saved_hints"
        private const val KEY_SAVED_STYLE = "saved_piece_style"
        private const val KEY_PIECE_STYLE = "piece_style" // user's preferred style for new puzzles
    }

    fun getSolvedPuzzleIds(): Set<Int> {
        val stringSet = prefs.getStringSet(KEY_SOLVED_PUZZLES, emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    private fun saveSolvedPuzzleIds(ids: Set<Int>) {
        prefs.edit()
            .putStringSet(KEY_SOLVED_PUZZLES, ids.map { it.toString() }.toSet())
            .apply()
    }

    fun getNextPuzzle(): PuzzleData {
        val all = PuzzleCatalog.ALL_PUZZLES
        val solved = getSolvedPuzzleIds()

        val unsolved = all.filter { it.id !in solved }
        val pool = if (unsolved.isEmpty()) {
            // All puzzles solved! Reset the solved set so user can replay all
            saveSolvedPuzzleIds(emptySet())
            all
        } else {
            unsolved
        }

        return pool[Random.nextInt(pool.size)]
    }

    fun markPuzzleSolved(puzzleId: Int) {
        val current = getSolvedPuzzleIds().toMutableSet()
        current.add(puzzleId)
        saveSolvedPuzzleIds(current)
        clearSavedGame()
    }

    fun getPieceStyle(): PieceStyle = parseStyle(prefs.getString(KEY_PIECE_STYLE, null))

    fun setPieceStyle(style: PieceStyle) {
        prefs.edit().putString(KEY_PIECE_STYLE, style.name).apply()
    }

    private fun parseStyle(name: String?): PieceStyle =
        PieceStyle.entries.firstOrNull { it.name == name } ?: PieceStyle.JIGSAW

    fun hasSavedGame(): Boolean {
        return prefs.getBoolean(KEY_HAS_SAVED_GAME, false)
    }

    fun saveGameState(state: SavedGameState) {
        val placedStr = state.placedPieces.entries.joinToString(",") { "${it.key}:${it.value}" }
        val remainingStr = state.remainingPieceIds.joinToString(",")

        prefs.edit()
            .putBoolean(KEY_HAS_SAVED_GAME, true)
            .putInt(KEY_SAVED_PUZZLE_ID, state.puzzleId)
            .putString(KEY_SAVED_DIFFICULTY, state.difficulty.name)
            .putString(KEY_SAVED_PLACED, placedStr)
            .putString(KEY_SAVED_REMAINING, remainingStr)
            .putInt(KEY_SAVED_HINTS, state.hintsUsed)
            .putString(KEY_SAVED_STYLE, state.pieceStyle.name)
            .apply()
    }

    fun loadGameState(): SavedGameState? {
        if (!hasSavedGame()) return null

        val puzzleId = prefs.getInt(KEY_SAVED_PUZZLE_ID, 0)
        val diffName = prefs.getString(KEY_SAVED_DIFFICULTY, Difficulty.EASY.name) ?: Difficulty.EASY.name
        val difficulty = try { Difficulty.valueOf(diffName) } catch (_: Exception) { Difficulty.EASY }

        val placedStr = prefs.getString(KEY_SAVED_PLACED, "") ?: ""
        val placedMap = mutableMapOf<Int, Int>()
        if (placedStr.isNotBlank()) {
            placedStr.split(",").forEach { pair ->
                val parts = pair.split(":")
                if (parts.size == 2) {
                    val slot = parts[0].toIntOrNull()
                    val piece = parts[1].toIntOrNull()
                    if (slot != null && piece != null) {
                        placedMap[slot] = piece
                    }
                }
            }
        }

        val remainingStr = prefs.getString(KEY_SAVED_REMAINING, "") ?: ""
        val remainingList = if (remainingStr.isNotBlank()) {
            remainingStr.split(",").mapNotNull { it.toIntOrNull() }
        } else {
            emptyList()
        }

        val hints = prefs.getInt(KEY_SAVED_HINTS, 0)
        // Games saved before piece styles existed were rectangular tiles
        val style = prefs.getString(KEY_SAVED_STYLE, null)?.let { parseStyle(it) } ?: PieceStyle.RECTANGLE

        return SavedGameState(
            puzzleId = puzzleId,
            difficulty = difficulty,
            placedPieces = placedMap,
            remainingPieceIds = remainingList,
            pieceStyle = style,
            hintsUsed = hints
        )
    }

    fun clearSavedGame() {
        prefs.edit()
            .remove(KEY_HAS_SAVED_GAME)
            .remove(KEY_SAVED_PUZZLE_ID)
            .remove(KEY_SAVED_DIFFICULTY)
            .remove(KEY_SAVED_PLACED)
            .remove(KEY_SAVED_REMAINING)
            .remove(KEY_SAVED_HINTS)
            .remove(KEY_SAVED_STYLE)
            .apply()
    }
}
