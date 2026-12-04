package com.example

import android.content.Context
import com.example.data.local.TrailPreferences
import com.example.domain.TrailStyle
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class TrailPreferenceTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun savedTrailSurvivesPreferenceReload() {
        val preferences = context.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
        assertEquals("No saved trail should default to Spectrum", TrailStyle.SPECTRUM, TrailPreferences.load(preferences))

        TrailPreferences.save(preferences, TrailStyle.EMBER)

        val reloaded = context.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
        assertEquals(TrailStyle.EMBER, TrailPreferences.load(reloaded))
    }

    @Test
    fun eachTrailRoundTripsThroughPreferences() {
        val preferences = context.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
        TrailStyle.entries.forEach { trail ->
            TrailPreferences.save(preferences, trail)
            assertEquals(trail, TrailPreferences.load(preferences))
        }
    }

    @Test
    fun unknownStoredValueFallsBackToSpectrum() {
        val preferences = context.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
        preferences.edit().putString(TrailPreferences.KEY_TRAIL, "NOT_A_TRAIL").commit()
        assertEquals(TrailStyle.SPECTRUM, TrailPreferences.load(preferences))
    }
}
