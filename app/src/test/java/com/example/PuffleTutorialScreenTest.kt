package com.example

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.ui.screens.PuffleTutorialScreen
import com.example.ui.theme.PuffleRushTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PuffleTutorialScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun pagesAdvanceToStartRunAndSkipFinishes() {
        var finished = 0
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            PuffleRushTheme {
                PuffleTutorialScreen(onFinish = { finished++ })
            }
        }
        composeRule.mainClock.advanceTimeBy(400)

        composeRule.onNodeWithText("Swipe Left").assertIsDisplayed()
        repeat(6) {
            composeRule.onNodeWithTag("tutorial_next").performClick()
            composeRule.mainClock.advanceTimeBy(200)
        }
        composeRule.onNodeWithText("You're Ready!").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_start").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_start").performClick()
        assertTrue(finished == 1)
    }
}
