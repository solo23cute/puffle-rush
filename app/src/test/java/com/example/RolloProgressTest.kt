package com.example

import android.content.Context
import com.example.data.local.RolloProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RolloProgressTest {

    private lateinit var context: Context
    private lateinit var progress: RolloProgress

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences(RolloProgress.PREFS_NAME, Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
        progress = RolloProgress(preferences)
    }

    @Test
    fun careerStartsEmptyAndRecordsFirstRunAsBest() {
        assertEquals(0L, progress.bestDistanceMeters)
        assertEquals(0L, progress.bestScore)
        assertEquals(0, progress.totalRuns)

        val record = progress.recordRun(distanceMeters = 420L, score = 5_000L)

        assertTrue(record.isNewBestDistance)
        assertEquals(420L, record.bestDistanceMeters)
        assertEquals(5_000L, record.bestScore)
        assertEquals(1, record.totalRuns)
    }

    @Test
    fun weakerRunsKeepBestsButStillIncreaseRuns() {
        progress.recordRun(distanceMeters = 800L, score = 9_000L)
        val weaker = progress.recordRun(distanceMeters = 300L, score = 2_000L)

        assertFalse(weaker.isNewBestDistance)
        assertEquals(800L, weaker.bestDistanceMeters)
        assertEquals(9_000L, weaker.bestScore)
        assertEquals(2, weaker.totalRuns)
    }

    @Test
    fun dailyClearOnlyCountsForItsOwnDay() {
        assertFalse(progress.dailyDoneOn(100L))
        progress.completeDailyIfEligible(day = 100L, distanceMeters = 500L)
        assertTrue(progress.dailyDoneOn(100L))
        assertFalse(progress.dailyDoneOn(101L))
    }

    @Test
    fun zeroDistanceRunDoesNotClearTheDailyChallenge() {
        assertFalse(
            "A 0m run must not count as a daily clear",
            progress.completeDailyIfEligible(day = 100L, distanceMeters = 0L)
        )
        assertFalse(progress.dailyDoneOn(100L))

        assertTrue(progress.completeDailyIfEligible(day = 100L, distanceMeters = 1L))
        assertTrue(progress.dailyDoneOn(100L))
    }

    @Test
    fun comfortTogglesPersistAcrossInstances() {
        progress.reduceMotion = true
        progress.hapticsEnabled = false
        progress.tipsSeen = true

        val reloaded = RolloProgress(
            context.getSharedPreferences(RolloProgress.PREFS_NAME, Context.MODE_PRIVATE)
        )
        assertTrue(reloaded.reduceMotion)
        assertFalse(reloaded.hapticsEnabled)
        assertTrue(reloaded.tipsSeen)
    }

    @Test
    fun levelBestsAreTrackedPerLevel() {
        assertEquals(0L, progress.bestDistanceForLevel(2))
        assertEquals(120L, progress.recordLevelBest(2, 120L))
        assertEquals(120L, progress.recordLevelBest(2, 80L))

        assertEquals(0L, progress.bestDistanceForLevel(3))
        assertEquals(240L, progress.recordLevelBest(3, 240L))
        assertEquals(120L, progress.bestDistanceForLevel(2))
    }

    @Test
    fun careerMergeUsesMaxForBestsAndRuns() {
        val (best, runs) = RolloProgress.mergeCareerBests(
            onlineBest = 100L, onlineRuns = 5L,
            offlineBest = 250L, offlineRuns = 3L
        )
        assertEquals(250L, best)
        assertEquals(5L, runs)

        val (best2, runs2) = RolloProgress.mergeCareerBests(
            onlineBest = 100L, onlineRuns = 5L,
            offlineBest = 50L, offlineRuns = 9L
        )
        assertEquals(100L, best2)
        assertEquals(9L, runs2)
    }

    @Test
    fun careerSyncNeededOnlyWhenOfflineAhead() {
        assertFalse(
            RolloProgress.needsCareerSync(
                onlineBest = 200L, onlineRuns = 10L,
                offlineBest = 100L, offlineRuns = 5L
            )
        )
        assertTrue(
            RolloProgress.needsCareerSync(
                onlineBest = 100L, onlineRuns = 5L,
                offlineBest = 200L, offlineRuns = 5L
            )
        )
        assertTrue(
            RolloProgress.needsCareerSync(
                onlineBest = 100L, onlineRuns = 5L,
                offlineBest = 100L, offlineRuns = 9L
            )
        )
        assertFalse(
            RolloProgress.needsCareerSync(
                onlineBest = 100L, onlineRuns = 5L,
                offlineBest = 100L, offlineRuns = 5L
            )
        )
    }

    @Test
    fun dailyStreakAdvancesOnConsecutiveDays() {
        assertEquals(0, progress.dailyStreak)
        assertTrue(progress.completeDailyIfEligible(day = 10L, distanceMeters = 100L))
        assertEquals(1, progress.dailyStreak)
        assertTrue(progress.dailyDoneOn(10L))

        // Same day is a no-op and does not double-count.
        assertFalse(progress.completeDailyIfEligible(day = 10L, distanceMeters = 100L))
        assertEquals(1, progress.dailyStreak)

        // Next consecutive day advances the streak.
        assertTrue(progress.completeDailyIfEligible(day = 11L, distanceMeters = 100L))
        assertEquals(2, progress.dailyStreak)

        // A gap resets the streak to 1.
        assertTrue(progress.completeDailyIfEligible(day = 13L, distanceMeters = 100L))
        assertEquals(1, progress.dailyStreak)

        // Short run does not count or change the streak.
        assertFalse(progress.completeDailyIfEligible(day = 14L, distanceMeters = 0L))
        assertEquals(1, progress.dailyStreak)
    }
}
