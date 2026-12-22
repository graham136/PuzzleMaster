package com.example.puzzlemaster.data

import android.content.Context
import android.content.SharedPreferences
import com.example.puzzlemaster.model.BoardBackground
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.SavedGameState
import kotlin.random.Random

/** What finishing a puzzle changed, for the victory dialog. */
data class CompletionResult(
    val seconds: Int,
    val mistakes: Int,
    val previousBest: Int?,
    val isNewBest: Boolean,
    val dailyStreak: Int? // set when today's daily puzzle was just completed
)

data class DifficultyStats(val completed: Int, val bestSeconds: Int?)

data class PlayerStats(
    val totalCompleted: Int,
    val totalSeconds: Long,
    val flawless: Int,
    val picturesSolved: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val perDifficulty: Map<Difficulty, DifficultyStats>
)

class PuzzleRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("puzzle_master_prefs", Context.MODE_PRIVATE)

    companion object {
        // Random-pick pool (puzzles solved since the pool last reset)
        private const val KEY_SOLVED_PUZZLES = "solved_puzzles"

        // Saved game
        private const val KEY_HAS_SAVED_GAME = "has_saved_game"
        private const val KEY_SAVED_PUZZLE_ID = "saved_puzzle_id"
        private const val KEY_SAVED_DIFFICULTY = "saved_difficulty"
        private const val KEY_SAVED_PLACED = "saved_placed" // "slot:piece,slot:piece"
        private const val KEY_SAVED_REMAINING = "saved_remaining" // "piece,piece"
        private const val KEY_SAVED_HINTS = "saved_hints"
        private const val KEY_SAVED_STYLE = "saved_piece_style"
        private const val KEY_SAVED_ROTATION_MODE = "saved_rotation_mode"
        private const val KEY_SAVED_ROTATIONS = "saved_rotations" // "piece:turns,piece:turns"
        private const val KEY_SAVED_ELAPSED = "saved_elapsed"
        private const val KEY_SAVED_MISTAKES = "saved_mistakes"
        private const val KEY_SAVED_DAILY_DAY = "saved_daily_day"
        private val SAVED_KEYS = listOf(
            KEY_HAS_SAVED_GAME, KEY_SAVED_PUZZLE_ID, KEY_SAVED_DIFFICULTY, KEY_SAVED_PLACED,
            KEY_SAVED_REMAINING, KEY_SAVED_HINTS, KEY_SAVED_STYLE, KEY_SAVED_ROTATION_MODE,
            KEY_SAVED_ROTATIONS, KEY_SAVED_ELAPSED, KEY_SAVED_MISTAKES, KEY_SAVED_DAILY_DAY
        )

        // Settings for new puzzles
        private const val KEY_PIECE_STYLE = "piece_style"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_ROTATION_MODE = "rotation_mode"
        private const val KEY_BACKGROUND = "board_background"

        // Statistics
        private const val KEY_COMPLETED_IDS = "completed_ids" // every picture ever completed
        private const val KEY_TOTAL_SECONDS = "total_seconds"
        private const val KEY_FLAWLESS = "flawless"
        private fun bestKey(puzzleId: Int, d: Difficulty) = "best_${puzzleId}_${d.name}"
        private fun countKey(d: Difficulty) = "count_${d.name}"
        private fun diffBestKey(d: Difficulty) = "best_any_${d.name}"

        // Daily puzzle
        private const val KEY_DAILY_LAST_DAY = "daily_last_day"
        private const val KEY_DAILY_STREAK = "daily_streak"
        private const val KEY_DAILY_BEST_STREAK = "daily_best_streak"
    }

    // ---------------------------------------------------------------- random pick pool

    private fun getSolvedPuzzleIds(): Set<Int> = getIntSet(KEY_SOLVED_PUZZLES)

    fun getNextPuzzle(): PuzzleData {
        val all = PuzzleCatalog.ALL_PUZZLES
        val solved = getSolvedPuzzleIds()

        val unsolved = all.filter { it.id !in solved }
        val pool = if (unsolved.isEmpty()) {
            // All puzzles solved! Reset the solved set so user can replay all
            putIntSet(KEY_SOLVED_PUZZLES, emptySet())
            all
        } else {
            unsolved
        }

        return pool[Random.nextInt(pool.size)]
    }

    // ---------------------------------------------------------------- settings

    fun getPieceStyle(): PieceStyle = enumOr(prefs.getString(KEY_PIECE_STYLE, null), PieceStyle.JIGSAW)
    fun setPieceStyle(style: PieceStyle) = prefs.edit().putString(KEY_PIECE_STYLE, style.name).apply()

    fun getDifficulty(): Difficulty = enumOr(prefs.getString(KEY_DIFFICULTY, null), Difficulty.EASY)
    fun setDifficulty(d: Difficulty) = prefs.edit().putString(KEY_DIFFICULTY, d.name).apply()

    fun getRotationMode(): Boolean = prefs.getBoolean(KEY_ROTATION_MODE, false)
    fun setRotationMode(on: Boolean) = prefs.edit().putBoolean(KEY_ROTATION_MODE, on).apply()

    fun getBackground(): BoardBackground = enumOr(prefs.getString(KEY_BACKGROUND, null), BoardBackground.MIDNIGHT)
    fun setBackground(b: BoardBackground) = prefs.edit().putString(KEY_BACKGROUND, b.name).apply()

    // ---------------------------------------------------------------- saved game

    fun hasSavedGame(): Boolean = loadGameState() != null

    fun saveGameState(state: SavedGameState) {
        prefs.edit()
            .putBoolean(KEY_HAS_SAVED_GAME, true)
            .putInt(KEY_SAVED_PUZZLE_ID, state.puzzleId)
            .putString(KEY_SAVED_DIFFICULTY, state.difficulty.name)
            .putString(KEY_SAVED_PLACED, state.placedPieces.entries.joinToString(",") { "${it.key}:${it.value}" })
            .putString(KEY_SAVED_REMAINING, state.remainingPieceIds.joinToString(","))
            .putInt(KEY_SAVED_HINTS, state.hintsUsed)
            .putString(KEY_SAVED_STYLE, state.pieceStyle.name)
            .putBoolean(KEY_SAVED_ROTATION_MODE, state.rotationMode)
            .putString(KEY_SAVED_ROTATIONS, state.rotations.entries.joinToString(",") { "${it.key}:${it.value}" })
            .putInt(KEY_SAVED_ELAPSED, state.elapsedSeconds)
            .putInt(KEY_SAVED_MISTAKES, state.mistakes)
            .putInt(KEY_SAVED_DAILY_DAY, state.dailyDay ?: -1)
            .apply()
    }

    /** The saved game, or null if there is none or it no longer fits its difficulty's grid. */
    fun loadGameState(): SavedGameState? {
        if (!prefs.getBoolean(KEY_HAS_SAVED_GAME, false)) return null

        val difficulty = Difficulty.entries.firstOrNull {
            it.name == prefs.getString(KEY_SAVED_DIFFICULTY, null)
        } ?: return null
        val placed = parsePairs(prefs.getString(KEY_SAVED_PLACED, "") ?: "")
        val remaining = (prefs.getString(KEY_SAVED_REMAINING, "") ?: "")
            .split(",").mapNotNull { it.toIntOrNull() }

        // A save from an older grid for this difficulty (e.g. 8x4 Normal) can't be resumed
        val ids = placed.values + remaining
        if (ids.size != difficulty.pieceCount || ids.toSet().size != ids.size ||
            ids.any { it !in 0 until difficulty.pieceCount }
        ) {
            clearSavedGame()
            return null
        }

        val dailyDay = prefs.getInt(KEY_SAVED_DAILY_DAY, -1)
        return SavedGameState(
            puzzleId = prefs.getInt(KEY_SAVED_PUZZLE_ID, 0),
            difficulty = difficulty,
            placedPieces = placed,
            remainingPieceIds = remaining,
            // Games saved before piece styles existed were rectangular tiles
            pieceStyle = enumOr(prefs.getString(KEY_SAVED_STYLE, null), PieceStyle.RECTANGLE),
            hintsUsed = prefs.getInt(KEY_SAVED_HINTS, 0),
            rotationMode = prefs.getBoolean(KEY_SAVED_ROTATION_MODE, false),
            rotations = parsePairs(prefs.getString(KEY_SAVED_ROTATIONS, "") ?: ""),
            elapsedSeconds = prefs.getInt(KEY_SAVED_ELAPSED, 0),
            mistakes = prefs.getInt(KEY_SAVED_MISTAKES, 0),
            dailyDay = dailyDay.takeIf { it >= 0 }
        )
    }

    fun clearSavedGame() {
        prefs.edit().apply { SAVED_KEYS.forEach { remove(it) } }.apply()
    }

    // ---------------------------------------------------------------- completion & stats

    /**
     * Records a finished puzzle: random-pick pool, best times, totals and (for today's daily
     * puzzle) the streak. Also clears the saved game.
     */
    fun recordCompletion(
        puzzleId: Int,
        difficulty: Difficulty,
        seconds: Int,
        mistakes: Int,
        dailyDay: Int?
    ): CompletionResult {
        val previousBest = getBestTime(puzzleId, difficulty)
        val isNewBest = previousBest == null || seconds < previousBest
        val diffBest = prefs.getInt(diffBestKey(difficulty), -1)

        val edit = prefs.edit()
        if (isNewBest) edit.putInt(bestKey(puzzleId, difficulty), seconds)
        if (diffBest < 0 || seconds < diffBest) edit.putInt(diffBestKey(difficulty), seconds)
        edit.putInt(countKey(difficulty), prefs.getInt(countKey(difficulty), 0) + 1)
        edit.putLong(KEY_TOTAL_SECONDS, prefs.getLong(KEY_TOTAL_SECONDS, 0) + seconds)
        if (mistakes == 0) edit.putInt(KEY_FLAWLESS, prefs.getInt(KEY_FLAWLESS, 0) + 1)
        edit.putStringSet(KEY_COMPLETED_IDS, (getCompletedPuzzleIds() + puzzleId).map { it.toString() }.toSet())
        edit.putStringSet(KEY_SOLVED_PUZZLES, (getSolvedPuzzleIds() + puzzleId).map { it.toString() }.toSet())
        edit.apply()

        var streak: Int? = null
        if (dailyDay != null && dailyDay == DailyPuzzle.today()) {
            streak = recordDailyCompleted(dailyDay)
        }
        clearSavedGame()
        return CompletionResult(seconds, mistakes, previousBest, isNewBest, streak)
    }

    fun getBestTime(puzzleId: Int, difficulty: Difficulty): Int? =
        prefs.getInt(bestKey(puzzleId, difficulty), -1).takeIf { it >= 0 }

    // Includes the random-pick pool so pictures solved before statistics existed still count
    fun getCompletedPuzzleIds(): Set<Int> = getIntSet(KEY_COMPLETED_IDS) + getSolvedPuzzleIds()

    fun getStats(): PlayerStats {
        val per = Difficulty.entries.associateWith {
            DifficultyStats(
                completed = prefs.getInt(countKey(it), 0),
                bestSeconds = prefs.getInt(diffBestKey(it), -1).takeIf { s -> s >= 0 }
            )
        }
        return PlayerStats(
            totalCompleted = per.values.sumOf { it.completed },
            totalSeconds = prefs.getLong(KEY_TOTAL_SECONDS, 0),
            flawless = prefs.getInt(KEY_FLAWLESS, 0),
            picturesSolved = getCompletedPuzzleIds().size,
            currentStreak = getDailyStreak(),
            bestStreak = prefs.getInt(KEY_DAILY_BEST_STREAK, 0),
            perDifficulty = per
        )
    }

    // ---------------------------------------------------------------- daily puzzle

    fun isDailyDone(day: Int = DailyPuzzle.today()): Boolean = prefs.getInt(KEY_DAILY_LAST_DAY, -1) == day

    /** Current streak: still alive if the last daily was completed today or yesterday. */
    fun getDailyStreak(): Int {
        val last = prefs.getInt(KEY_DAILY_LAST_DAY, -1)
        return if (last >= DailyPuzzle.today() - 1) prefs.getInt(KEY_DAILY_STREAK, 0) else 0
    }

    private fun recordDailyCompleted(day: Int): Int {
        val last = prefs.getInt(KEY_DAILY_LAST_DAY, -1)
        val streak = when (last) {
            day -> return prefs.getInt(KEY_DAILY_STREAK, 1)
            day - 1 -> prefs.getInt(KEY_DAILY_STREAK, 0) + 1
            else -> 1
        }
        prefs.edit()
            .putInt(KEY_DAILY_LAST_DAY, day)
            .putInt(KEY_DAILY_STREAK, streak)
            .putInt(KEY_DAILY_BEST_STREAK, maxOf(streak, prefs.getInt(KEY_DAILY_BEST_STREAK, 0)))
            .apply()
        return streak
    }

    // ---------------------------------------------------------------- helpers

    private fun getIntSet(key: String): Set<Int> =
        (prefs.getStringSet(key, emptySet()) ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()

    private fun putIntSet(key: String, ids: Set<Int>) =
        prefs.edit().putStringSet(key, ids.map { it.toString() }.toSet()).apply()

    private fun parsePairs(s: String): Map<Int, Int> =
        s.split(",").mapNotNull { pair ->
            val parts = pair.split(":")
            val k = parts.getOrNull(0)?.toIntOrNull()
            val v = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size == 2 && k != null && v != null) k to v else null
        }.toMap()

    private inline fun <reified T : Enum<T>> enumOr(name: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default
}
