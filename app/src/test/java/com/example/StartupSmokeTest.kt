package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app exits splash and switches all main tabs cleanly`() {
        composeRule.mainClock.autoAdvance = true
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("home_screen_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()

        // Navigate across every primary tab to verify zero runtime crashes in LocalAppShell
        listOf("nav_learning", "nav_practice", "nav_leaderboard", "nav_profile", "nav_home").forEach { tag ->
            composeRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
    }
}
