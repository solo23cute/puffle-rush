package com.example

import com.example.data.model.PetRecord
import com.example.data.model.PuffleState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PuffleStateTest {

    @Test
    fun fromPetComputesRadiantMoodAndWellbeingWithoutDecay() {
        val pet = PetRecord(
            id = "pet-1",
            name = "Pip",
            speciesId = "frost_puffle",
            hunger = 90L,
            happiness = 90L,
            hygiene = 90L,
            level = 4L,
            xp = 120L
        )

        val state = PuffleState.fromPet(pet, isPeriodicActive = true, tickCount = 3L)

        assertEquals("pet-1", state.petId)
        assertEquals("Pip", state.name)
        assertEquals(90L, state.hunger)
        assertEquals(90L, state.happiness)
        assertEquals(90L, state.hygiene)
        assertEquals(90L, state.overallWellbeing)
        assertEquals("Radiant", state.moodLabel)
        assertTrue(state.isPeriodicUpdatesActive)
        assertEquals(3L, state.tickCount)
        assertFalse(state.isHungry)
        assertFalse(state.isDirty)
        assertFalse(state.isBored)
    }

    @Test
    fun fromPetAppliesDecayClampsToZeroAndSetsLowStatMoods() {
        val pet = PetRecord(
            id = "pet-2",
            name = "Sparky",
            speciesId = "ember_puffle",
            hunger = 30L,
            happiness = 80L,
            hygiene = 80L
        )

        val hungryState = PuffleState.fromPet(pet, hungerDecay = 45L)
        assertEquals(0L, hungryState.hunger)
        assertEquals("Hungry", hungryState.moodLabel)
        assertTrue(hungryState.isHungry)

        val messyState = PuffleState.fromPet(
            pet.copy(hunger = 80L, hygiene = 40L),
            hygieneDecay = 12L
        )
        assertEquals(28L, messyState.hygiene)
        assertEquals("Messy Fur", messyState.moodLabel)
        assertTrue(messyState.isDirty)

        val boredState = PuffleState.fromPet(
            pet.copy(hunger = 80L, hygiene = 80L, happiness = 38L),
            happinessDecay = 10L
        )
        assertEquals(28L, boredState.happiness)
        assertEquals("Bored", boredState.moodLabel)
        assertTrue(boredState.isBored)
    }
}
