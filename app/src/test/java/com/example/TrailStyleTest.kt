package com.example

import com.example.domain.TrailStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrailStyleTest {

    @Test
    fun trailNameLookupFallsBackToSpectrum() {
        assertEquals(TrailStyle.COSMIC, TrailStyle.fromName("COSMIC"))
        assertEquals(TrailStyle.SPECTRUM, TrailStyle.fromName(null))
        assertEquals(TrailStyle.SPECTRUM, TrailStyle.fromName("NOT_A_TRAIL"))
    }

    @Test
    fun trailsUnlockAtAscendingCareerDistances() {
        assertEquals("Spectrum is the free starter trail", 0L, TrailStyle.SPECTRUM.unlockDistanceMeters)
        assertTrue(TrailStyle.SPECTRUM.isUnlocked(0L))

        TrailStyle.entries.zipWithNext().forEach { (earlier, later) ->
            assertTrue(
                "${later.name} must unlock after ${earlier.name}",
                later.unlockDistanceMeters >= earlier.unlockDistanceMeters
            )
        }

        TrailStyle.entries.forEach { trail ->
            assertTrue(trail.isUnlocked(trail.unlockDistanceMeters))
            if (trail.unlockDistanceMeters > 0L) {
                assertFalse(trail.isUnlocked(trail.unlockDistanceMeters - 1L))
            }
        }
        assertFalse(TrailStyle.COSMIC.isUnlocked(1_499L))
        assertTrue(TrailStyle.COSMIC.isUnlocked(1_500L))
    }

    @Test
    fun trailsCoverEveryStyleWithValidHexPalettes() {
        assertEquals(8, TrailStyle.entries.size)
        assertEquals(
            "Trail labels must stay distinct",
            TrailStyle.entries.size,
            TrailStyle.entries.map { it.label }.toSet().size
        )
        TrailStyle.entries.forEach { trail ->
            assertTrue("${trail.name} needs a label", trail.label.isNotBlank())
            assertTrue("${trail.name} needs at least 3 colors", trail.colorHexes.size >= 3)
            trail.colorHexes.forEach { hex ->
                assertTrue("$hex should be a valid color", hex.matches(Regex("^#[0-9A-Fa-f]{6}$")))
            }
        }
    }
}
