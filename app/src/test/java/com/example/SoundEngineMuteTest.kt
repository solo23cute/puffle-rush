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
class SoundEngineMuteTest {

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
    fun initializeRestoresPersistedMute() {
        preferences().edit().putBoolean(SoundEngine.KEY_MUTE_ALL, true).commit()

        SoundEngine.initialize(context)

        assertTrue(SoundEngine.isMuted.value)
    }

    @Test
    fun initializeRestoresPersistedUnmute() {
        SoundEngine.setMuted(true)
        preferences().edit().putBoolean(SoundEngine.KEY_MUTE_ALL, false).commit()

        SoundEngine.initialize(context)

        assertFalse(SoundEngine.isMuted.value)
    }

    @Test
    fun toggleMutePersistsChoice() {
        SoundEngine.initialize(context)
        assertFalse(SoundEngine.isMuted.value)

        SoundEngine.toggleMute()
        assertTrue(SoundEngine.isMuted.value)
        assertTrue(preferences().getBoolean(SoundEngine.KEY_MUTE_ALL, false))

        SoundEngine.toggleMute()
        assertFalse(SoundEngine.isMuted.value)
        assertFalse(preferences().getBoolean(SoundEngine.KEY_MUTE_ALL, true))
    }
}
