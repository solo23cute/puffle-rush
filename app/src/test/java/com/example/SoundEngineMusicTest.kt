package com.example

import android.content.Context
import com.example.audio.SoundEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class SoundEngineMusicTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        SoundEngine.stopBackgroundMusic()
        preferences().edit().clear().commit()
    }

    private fun preferences() =
        context.getSharedPreferences(SoundEngine.PREFS_NAME, Context.MODE_PRIVATE)

    @Test
    fun initializeRestoresPersistedMusicOff() {
        preferences().edit().putBoolean(SoundEngine.KEY_MUSIC_ENABLED, false).commit()

        SoundEngine.initialize(context)

        assertFalse(SoundEngine.isMusicEnabled.value)
    }

    @Test
    fun initializeRestoresPersistedMusicOn() {
        SoundEngine.setMusicEnabled(false)
        preferences().edit().putBoolean(SoundEngine.KEY_MUSIC_ENABLED, true).commit()

        SoundEngine.initialize(context)

        assertTrue(SoundEngine.isMusicEnabled.value)
    }

    @Test
    fun toggleMusicPersistsChoice() {
        SoundEngine.initialize(context)
        assertTrue(SoundEngine.isMusicEnabled.value)

        SoundEngine.toggleMusic()
        assertFalse(SoundEngine.isMusicEnabled.value)
        assertFalse(preferences().getBoolean(SoundEngine.KEY_MUSIC_ENABLED, true))

        SoundEngine.toggleMusic()
        assertTrue(SoundEngine.isMusicEnabled.value)
        assertTrue(preferences().getBoolean(SoundEngine.KEY_MUSIC_ENABLED, false))
    }
}
