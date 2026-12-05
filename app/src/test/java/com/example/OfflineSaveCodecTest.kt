package com.example

import android.content.Context
import com.example.data.local.OfflineSave
import com.example.data.local.OfflineSaveStore
import com.example.data.model.EggRecord
import com.example.data.model.PetRecord
import com.example.data.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class OfflineSaveCodecTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences(OfflineSaveStore.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    private fun sampleSave(): OfflineSave {
        val profile = UserProfile(
            id = "offline-keeper",
            userId = "offline-keeper",
            displayName = "Offline Keeper",
            coins = 1234L,
            researchPoints = 56L,
            unlockedSpecies = listOf("frost_puffle", "coral_otter")
        )
        val pets = listOf(
            PetRecord(id = "p1", name = "Pip", speciesId = "frost_puffle", hunger = 70L, level = 3L),
            PetRecord(id = "p2", name = "Ripple", speciesId = "coral_otter", favoriteFlag = true)
        )
        val eggs = listOf(
            EggRecord(id = "e1", eggName = "Wild Egg", previewSpeciesId = "dragon_puff", tapsRemaining = 2L)
        )
        return OfflineSave(
            profile = profile,
            pets = pets,
            eggs = eggs,
            clearedLevels = setOf(1, 3, 5),
            activePetId = "p2",
            currentLevelNumber = 4
        )
    }

    @Test
    fun encodeDecodeRoundTripsAllFields() {
        val original = sampleSave()
        val json = OfflineSaveStore.encode(original)
        val decoded = OfflineSaveStore.decode(json)

        assertEquals(original.profile.id, decoded.profile.id)
        assertEquals(original.profile.coins, decoded.profile.coins)
        assertEquals(original.profile.researchPoints, decoded.profile.researchPoints)
        assertEquals(original.profile.unlockedSpecies, decoded.profile.unlockedSpecies)

        assertEquals(original.pets.size, decoded.pets.size)
        assertEquals("Pip", decoded.pets[0].name)
        assertEquals(70L, decoded.pets[0].hunger)
        assertEquals(3L, decoded.pets[0].level)
        assertTrue(decoded.pets[1].favoriteFlag)

        assertEquals(1, decoded.eggs.size)
        assertEquals("Wild Egg", decoded.eggs[0].eggName)
        assertEquals(2L, decoded.eggs[0].tapsRemaining)

        assertEquals(setOf(1, 3, 5), decoded.clearedLevels)
        assertEquals("p2", decoded.activePetId)
        assertEquals(4, decoded.currentLevelNumber)
    }

    @Test
    fun corruptJsonReturnsNullFromLoad() {
        val prefs = context.getSharedPreferences(OfflineSaveStore.PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(OfflineSaveStore.KEY_JSON, "{not valid json").commit()
        assertNull(OfflineSaveStore.load(prefs))
    }

    @Test
    fun saveAndLoadThroughSharedPreferences() {
        val original = sampleSave()
        OfflineSaveStore.save(context, original)
        val reloaded = OfflineSaveStore.load(context)
        assertEquals(original.profile.coins, reloaded!!.profile.coins)
        assertEquals(original.pets.map { it.id }, reloaded.pets.map { it.id })
        assertEquals(original.clearedLevels, reloaded.clearedLevels)
        assertEquals(original.activePetId, reloaded.activePetId)
        assertEquals(original.currentLevelNumber, reloaded.currentLevelNumber)
    }

    @Test
    fun clearRemovesSavedData() {
        OfflineSaveStore.save(context, sampleSave())
        OfflineSaveStore.clear(context.getSharedPreferences(OfflineSaveStore.PREFS_NAME, Context.MODE_PRIVATE))
        assertNull(OfflineSaveStore.load(context))
    }
}