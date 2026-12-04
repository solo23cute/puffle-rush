package com.example

import com.example.domain.DailyChallenge
import com.example.domain.DailyModifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyChallengeTest {

    @Test
    fun everyKeeperSeesTheSameModifierOnTheSameDay() {
        val noon = DailyChallenge.MILLIS_PER_DAY * 20_000L + 43_200_000L
        val day = DailyChallenge.todayDay(noon)
        assertEquals(day, DailyChallenge.todayDay(noon + 3_600_000L))
        assertEquals(DailyModifier.forDay(day), DailyModifier.forDay(DailyChallenge.todayDay(noon + 3_600_000L)))
    }

    @Test
    fun modifiersRotateAcrossConsecutiveDaysAndWrapForever() {
        val days = (0L until 12L).map { DailyModifier.forDay(it) }
        assertEquals(DailyModifier.entries.size, days.toSet().size)
        days.zipWithNext().forEach { (a, b) -> assertNotEquals(a, b) }
        assertEquals(DailyModifier.forDay(0L), DailyModifier.forDay(DailyModifier.entries.size.toLong()))
        assertEquals(DailyModifier.forDay(0L), DailyModifier.forDay(-DailyModifier.entries.size.toLong()))
    }

    @Test
    fun eachModifierBoostsAtLeastOneRewardAndNeverPenalises() {
        DailyModifier.entries.forEach { modifier ->
            assertTrue(modifier.title.isNotBlank())
            assertTrue(modifier.blurb.isNotBlank())
            assertTrue(modifier.scoreMultiplier >= 1f)
            assertTrue(modifier.coinMultiplier >= 1f)
            assertTrue(modifier.scoreMultiplier > 1f || modifier.coinMultiplier > 1f)
        }
    }

    @Test
    fun dayForUsesWholeUtcDays() {
        assertEquals(1L, DailyChallenge.dayFor(DailyChallenge.MILLIS_PER_DAY))
        assertEquals(1L, DailyChallenge.dayFor(DailyChallenge.MILLIS_PER_DAY * 2L - 1L))
        assertEquals(0L, DailyChallenge.dayFor(0L))
        assertEquals(-1L, DailyChallenge.dayFor(-1L))
    }
}
