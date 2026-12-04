package com.example.data.local

import android.content.SharedPreferences
import com.example.data.model.TrainingLevels

/**
 * Offline-first career and comfort state for Rollo Rush: lifetime records, today's
 * daily-challenge clear, the first-run tips flag and accessibility toggles.
 * Kept next to [TrailPreferences] so the whole mode works without an account.
 */
class RolloProgress(private val preferences: SharedPreferences) {

    data class RunRecord(
        val bestDistanceMeters: Long,
        val bestScore: Long,
        val totalRuns: Int,
        val isNewBestDistance: Boolean
    )

    companion object {
        const val PREFS_NAME = "rollo_progress"
        const val KEY_BEST_DISTANCE = "best_distance"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_TOTAL_RUNS = "total_runs"
        const val KEY_DAILY_DONE_DAY = "daily_done_day"
        const val MIN_DAILY_DISTANCE_METERS = 1L
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_TIPS_SEEN = "tips_seen"
        const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        const val KEY_KEEPER_XP = "keeper_xp"
        const val KEY_TRAIN_SPEED = "train_speed"
        const val KEY_TRAIN_JUMP = "train_jump"
        const val KEY_TRAIN_LUCK = "train_luck"
        const val KEY_TRAIN_COIN = "train_coin"

        /** First Play shows the tutorial; every later Play starts the run directly. */
        fun shouldStartRun(tutorialSeen: Boolean): Boolean = tutorialSeen
        const val KEY_TRAIN_MAGNET = "train_magnet"
    }

    val bestDistanceMeters: Long
        get() = preferences.getLong(KEY_BEST_DISTANCE, 0L)

    val bestScore: Long
        get() = preferences.getLong(KEY_BEST_SCORE, 0L)

    val totalRuns: Int
        get() = preferences.getInt(KEY_TOTAL_RUNS, 0)

    /** Folds one finished run into the career record and reports whether it beat the distance best. */
    fun recordRun(distanceMeters: Long, score: Long): RunRecord {
        val previousBestDistance = bestDistanceMeters
        val previousRuns = totalRuns
        val newBestDistance = maxOf(previousBestDistance, distanceMeters)
        val newBestScore = maxOf(bestScore, score)

        preferences.edit()
            .putLong(KEY_BEST_DISTANCE, newBestDistance)
            .putLong(KEY_BEST_SCORE, newBestScore)
            .putInt(KEY_TOTAL_RUNS, previousRuns + 1)
            .apply()

        return RunRecord(
            bestDistanceMeters = newBestDistance,
            bestScore = newBestScore,
            totalRuns = previousRuns + 1,
            isNewBestDistance = distanceMeters > previousBestDistance
        )
    }

    fun dailyDoneOn(day: Long): Boolean =
        preferences.getLong(KEY_DAILY_DONE_DAY, Long.MIN_VALUE) == day

    /**
     * Clears today's daily challenge only after a run has actually covered ground, so backing
     * out at 0m (or an instant game over) does not consume the clear.
     */
    fun completeDailyIfEligible(day: Long, distanceMeters: Long): Boolean {
        if (distanceMeters < MIN_DAILY_DISTANCE_METERS) return false
        preferences.edit().putLong(KEY_DAILY_DONE_DAY, day).apply()
        return true
    }

    var reduceMotion: Boolean
        get() = preferences.getBoolean(KEY_REDUCE_MOTION, false)
        set(value) {
            preferences.edit().putBoolean(KEY_REDUCE_MOTION, value).apply()
        }

    var hapticsEnabled: Boolean
        get() = preferences.getBoolean(KEY_HAPTICS, true)
        set(value) {
            preferences.edit().putBoolean(KEY_HAPTICS, value).apply()
        }

    var tipsSeen: Boolean
        get() = preferences.getBoolean(KEY_TIPS_SEEN, false)
        set(value) {
            preferences.edit().putBoolean(KEY_TIPS_SEEN, value).apply()
        }

    /** The full tutorial screen runs once before the first run, and can be replayed from settings. */
    var tutorialSeen: Boolean
        get() = preferences.getBoolean(KEY_TUTORIAL_SEEN, false)
        set(value) {
            preferences.edit().putBoolean(KEY_TUTORIAL_SEEN, value).apply()
        }

    /** Lifetime keeper XP; levels and skill points are derived from it, never stored twice. */
    val keeperXp: Long
        get() = preferences.getLong(KEY_KEEPER_XP, 0L)

    fun addKeeperXp(gain: Long): Long {
        val next = (keeperXp + gain.coerceAtLeast(0L)).coerceIn(0L, 100_000_000L)
        preferences.edit().putLong(KEY_KEEPER_XP, next).apply()
        return next
    }

    fun trainingLevels(): TrainingLevels = TrainingLevels(
        speed = preferences.getInt(KEY_TRAIN_SPEED, 0),
        jump = preferences.getInt(KEY_TRAIN_JUMP, 0),
        luck = preferences.getInt(KEY_TRAIN_LUCK, 0),
        coinBonus = preferences.getInt(KEY_TRAIN_COIN, 0),
        magnet = preferences.getInt(KEY_TRAIN_MAGNET, 0)
    )

    fun saveTrainingLevels(levels: TrainingLevels) {
        preferences.edit()
            .putInt(KEY_TRAIN_SPEED, levels.speed)
            .putInt(KEY_TRAIN_JUMP, levels.jump)
            .putInt(KEY_TRAIN_LUCK, levels.luck)
            .putInt(KEY_TRAIN_COIN, levels.coinBonus)
            .putInt(KEY_TRAIN_MAGNET, levels.magnet)
            .apply()
    }
}
