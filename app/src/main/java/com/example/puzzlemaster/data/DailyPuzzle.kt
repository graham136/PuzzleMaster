package com.example.puzzlemaster.data

import com.example.puzzlemaster.model.Difficulty
import java.util.TimeZone
import kotlin.random.Random

/**
 * The daily puzzle is picked from the date alone, so it works offline and everyone playing on
 * the same day gets the same picture. It is always played at [DIFFICULTY].
 */
object DailyPuzzle {

    val DIFFICULTY = Difficulty.NORMAL

    /** Days since 1 Jan 1970 in the device's time zone (java.time needs API 26). */
    fun today(): Int {
        val now = System.currentTimeMillis()
        return ((now + TimeZone.getDefault().getOffset(now)) / 86_400_000L).toInt()
    }

    fun puzzleFor(day: Int): PuzzleData {
        val all = PuzzleCatalog.ALL_PUZZLES
        fun raw(d: Int) = Random(d.toLong() * 7919L + 17L).nextInt(all.size)
        var index = raw(day)
        // Never the same picture two days running
        if (index == raw(day - 1)) index = (index + 1) % all.size
        return all[index]
    }
}
