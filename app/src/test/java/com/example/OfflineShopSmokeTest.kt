package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.screens.RolloOfflineScreen
import com.example.ui.theme.PuffleRushTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The downloadable build runs without Firebase, so the offline session is the whole game:
 * entering the shop and rendering every shop tab must work there.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class OfflineShopSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun offlineHubOpensShopAndEveryTabRenders() {
        // The offline session ticks care decay every 7s, so let the test drive the clock itself.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PuffleRushTheme {
                RolloOfflineScreen()
            }
        }
        composeRule.mainClock.advanceTimeBy(500)

        composeRule.onNodeWithTag("roll_to_sanctuary_button").performScrollTo().performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithText("Puffle Shop").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_breeding").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithText("Puffle Shop").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_studio").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithText("Puffle Shop").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_sanctuary").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithText("Puffle Shop").assertIsDisplayed()

        composeRule.onNodeWithTag("shop_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithTag("roll_to_sanctuary_button").assertIsDisplayed()
    }
}
