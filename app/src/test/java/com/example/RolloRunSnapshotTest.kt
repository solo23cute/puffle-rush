package com.example

import android.content.Context
import com.example.data.local.RolloProgress
import com.example.data.local.RolloRunSnapshot
import com.example.data.local.RolloRunSnapshotCodec
import com.example.data.model.PowerJuice
import com.example.domain.PowerUpKind
import com.example.ui.screens.PickupKind
import com.example.ui.screens.RolloHazard
import com.example.ui.screens.RolloHazardKind
import com.example.ui.screens.RolloPickup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RolloRunSnapshotTest {

    private lateinit var context: Context
    private lateinit var progress: RolloProgress

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        val preferences = context.getSharedPreferences(RolloProgress.PREFS_NAME, Context.MODE_PRIVATE)
        preferences.edit().clear().commit()
        progress = RolloProgress(preferences)
    }

    private fun sampleSnapshot() = RolloRunSnapshot(
        petId = "cotton-candy",
        levelNumber = 3,
        stageLevelNumber = 4,
        endlessLap = 2,
        levelStartMeters = 900L,
        nextLevelGoalMeters = 1_400L,
        nextMilestoneMeters = 1_120L,
        worldScroll = 0.75f,
        distanceMeters = 1_234L,
        playerNormY = 0.5f,
        playerLane = -1,
        playerVelY = 820f,
        rollMomentum = 1.28f,
        feverCharge = 0.4f,
        feverTimer = 2.5f,
        jumpsUsed = 3,
        rollAngle = 12.5f,
        dashTimer = 0.2f,
        dashCooldown = 1.5f,
        bonusRolls = 2,
        shieldReady = true,
        shieldRecharge = 4.5f,
        powerUpsCollected = 2,
        perfectCombo = 5,
        nearMisses = 7,
        maxAirThisJump = 0.65f,
        cameraElevation = 18f,
        dayNightPhase = 0.35f,
        elevatorTimer = 0f,
        isSliding = true,
        slideTimer = 0.3f,
        score = 4_200L,
        lastLostPoints = 50L,
        coinsCollected = 88L,
        hungerGained = 12L,
        hygieneGained = 8L,
        happinessGained = 15L,
        levelsClearedInRun = 1,
        statusBanner = "Endless Lv.4: Frost Fizz! Bounce at 1,400m!",
        caughtCapsuleSpecies = listOf("crystal", "sakura"),
        hazards = listOf(
            RolloHazard(
                x = 0.6f,
                width = 0.1f,
                height = 0.2f,
                kind = RolloHazardKind.CRATE,
                lane = -1,
                smashed = false,
                passed = true,
                engaged = true
            ),
            RolloHazard(
                x = 0.9f,
                width = 0.12f,
                height = 0.3f,
                kind = RolloHazardKind.OVERHEAD,
                lane = 0,
                smashed = false,
                passed = false,
                engaged = false
            )
        ),
        pickups = listOf(
            RolloPickup(
                x = 0.4f,
                y = 0.6f,
                kind = PickupKind.POWER_JUICE,
                juiceReward = PowerJuice.TURBO_BERRY,
                powerUp = PowerUpKind.SPEED_SURGE,
                collected = false
            ),
            RolloPickup(x = 0.2f, y = 0.7f, kind = PickupKind.COIN, collected = true)
        )
    )

    @Test
    fun roundTripPreservesEveryField() {
        val snapshot = sampleSnapshot()

        val decoded = RolloRunSnapshotCodec.decode(RolloRunSnapshotCodec.encode(snapshot))

        assertEquals(snapshot, decoded)
    }

    @Test
    fun decodeRejectsBlankGarbageAndUnknownVersions() {
        assertNull(RolloRunSnapshotCodec.decode(null))
        assertNull(RolloRunSnapshotCodec.decode(""))
        assertNull(RolloRunSnapshotCodec.decode("not a snapshot"))
        assertNull(RolloRunSnapshotCodec.decode("{\"v\":99}"))
    }

    @Test
    fun progressStoresAndClearsTheSnapshot() {
        assertNull(progress.runSnapshot)

        val encoded = RolloRunSnapshotCodec.encode(sampleSnapshot())
        progress.runSnapshot = encoded
        assertEquals(encoded, progress.runSnapshot)

        progress.clearRunSnapshot()
        assertNull(progress.runSnapshot)
    }
}
