package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TadiranRemoteUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivityLaunchesAndControlsWorkWithoutCrash() {
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ac_digital_display").assertIsDisplayed()
        composeRule.onNodeWithTag("ir_hardware_status_badge").assertIsDisplayed()

        // Exercise tactile remote controls
        composeRule.onNodeWithTag("power_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("temp_up_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quick_heat_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quick_cool_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("fan_speed_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("swing_toggle_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Open protocol selector sheet and switch protocol + language
        composeRule.onNodeWithTag("protocol_selector_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("protocol_option_electra").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lang_he_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("send_test_signal_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }
}
