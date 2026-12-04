package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.catalog.GameCatalog
import com.example.data.model.PetRecord
import com.example.domain.PuffleStatSystem
import com.example.ui.screens.Rollo3DRunScreen
import com.example.ui.theme.PuffleRushTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The 3D runner is the whole game now, so it has to survive being composed, swiped, tapped,
 * paused and left without a crash.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Rollo3DRunScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun theRunRendersAcceptsGesturesPausesAndExits() {
        var exits = 0
        val pet = PetRecord(speciesId = "frost_puffle")

        // The run ticks a frame loop, so the test drives the clock itself.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PuffleRushTheme {
                Rollo3DRunScreen(
                    activePet = pet,
                    petStats = PuffleStatSystem.statsFor(pet),
                    level = GameCatalog.sanctuaryLevels.first(),
                    bestDistanceMeters = 0L,
                    onBankRun = { _, _, _, _, _, _, _ -> },
                    onGateCleared = {},
                    onSelectLevel = {},
                    pickCapsuleReward = { "frost_puffle" },
                    onExit = { exits++ }
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(500)

        composeRule.onNodeWithTag("rollo3d_track").assertIsDisplayed()
        composeRule.onNodeWithTag("rollo3d_health").assertIsDisplayed()
        composeRule.onNodeWithTag("rollo3d_pause").assertIsDisplayed()

        // Tap to jump, swipe lanes both ways, then jump again.
        composeRule.onNodeWithTag("rollo3d_track").performTouchInput { click() }
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithTag("rollo3d_track").performTouchInput { swipeLeft() }
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithTag("rollo3d_track").performTouchInput { swipeRight() }
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithTag("rollo3d_track").performTouchInput { click() }
        composeRule.mainClock.advanceTimeBy(600)

        // Still rendering after the input, and the HUD is alive.
        composeRule.onNodeWithTag("rollo3d_health").assertIsDisplayed()
        composeRule.onNodeWithTag("rollo3d_pause").assertIsDisplayed()

        // Pause shows the sheet, resume closes it.
        composeRule.onNodeWithTag("rollo3d_pause").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithText("Paused").assertIsDisplayed()
        composeRule.onNodeWithTag("rollo3d_resume").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithText("Paused").assertDoesNotExist()

        // Pause again and leave, which must fire the exit callback exactly once.
        composeRule.onNodeWithTag("rollo3d_pause").performClick()
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.onNodeWithText("Main Menu").performClick()
        composeRule.mainClock.advanceTimeBy(300)

        assertEquals(1, exits)
    }
}
