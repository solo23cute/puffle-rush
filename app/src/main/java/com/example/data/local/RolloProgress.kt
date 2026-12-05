package com.example.data.local

import android.content.SharedPreferences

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
        const val KEY_DAILY_STREAK = "daily_streak"
        const val MIN_DAILY_DISTANCE_METERS = 1L
        const val KEY_REDUCE_MOTION = "reduce_motion"
        const val KEY_HAPTICS = "haptics_enabled"
        const val KEY_TIPS_SEEN = "tips_seen"
        const val KEY_RUN_SNAPSHOT = "run_snapshot"
        const val KEY_LEVEL_BEST_PREFIX = "level_best_"

        /** Pure merge of offline/online Rollo Rush career values: max of each field. */
        fun mergeCareerBests(
            onlineBest: Long,
            onlineRuns: Long,
            offlineBest: Long,
            offlineRuns: Long
        ): Pair<Long, Long> =
            Pair(maxOf(onlineBest, offlineBest), maxOf(onlineRuns, offlineRuns))

        /** True when the offline values are ahead of the online ones and a write is needed. */
        fun needsCareerSync(
            onlineBest: Long,
            onlineRuns: Long,
            offlineBest: Long,
            offlineRuns: Long
        ): Boolean = offlineBest > onlineBest || offlineRuns > onlineRuns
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

    val dailyStreak: Int
        get() = preferences.getInt(KEY_DAILY_STREAK, 0)

    fun bestDistanceForLevel(levelNumber: Int): Long =
        preferences.getLong(KEY_LEVEL_BEST_PREFIX + levelNumber, 0L)

    /** Folds a run into that level's record and returns the (possibly new) best. */
    fun recordLevelBest(levelNumber: Int, distanceMeters: Long): Long {
        val best = maxOf(bestDistanceForLevel(levelNumber), distanceMeters)
        preferences.edit().putLong(KEY_LEVEL_BEST_PREFIX + levelNumber, best).apply()
        return best
    }

    /**
     * Clears today's daily challenge only after a run has actually covered ground, so backing
     * out at 0m (or an instant game over) does not consume the clear.
     */
    /**
     * Clears today's daily challenge only after a run has actually covered ground, so backing
     * out at 0m (or an instant game over) does not consume the clear.
     * Advances the consecutive-day streak when yesterday was also cleared; otherwise resets to 1.
     * Idempotent within a day: a second call on the same day is a no-op.
     */
    fun completeDailyIfEligible(day: Long, distanceMeters: Long): Boolean {
        if (distanceMeters < MIN_DAILY_DISTANCE_METERS) return false
        if (dailyDoneOn(day)) return false
        val newStreak = if (dailyDoneOn(day - 1)) dailyStreak + 1 else 1
        preferences.edit()
            .putLong(KEY_DAILY_DONE_DAY, day)
            .putInt(KEY_DAILY_STREAK, newStreak)
            .apply()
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

    /** Encoded snapshot of the run in progress, kept until it finishes or is quit. */
    var runSnapshot: String?
        get() = preferences.getString(KEY_RUN_SNAPSHOT, null)
        set(value) {
            // commit() (not apply()) so the snapshot is on disk before a background kill.
            preferences.edit().putString(KEY_RUN_SNAPSHOT, value).commit()
        }

    fun clearRunSnapshot() {
        preferences.edit().remove(KEY_RUN_SNAPSHOT).commit()
    }
}
