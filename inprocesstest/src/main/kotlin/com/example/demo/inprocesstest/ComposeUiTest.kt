package com.example.demo.inprocesstest

import android.app.Activity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose UI tests: the Compose test rule runs inside the app, so it reads the semantics tree directly. */
@RunWith(AndroidJUnit4::class)
class ComposeUiTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<Activity>

    @Before
    fun launch() {
        scenario = launchMainActivity()
    }

    @After
    fun close() {
        scenario.close()
    }

    @Test
    fun counter_incrementsAndResets() {
        compose.onNodeWithTag("btn_increment").performClick()
        compose.onNodeWithTag("btn_increment").performClick()
        compose.onNodeWithTag("counter_text").assertTextEquals("Count: 2")

        compose.onNodeWithTag("btn_reset").performClick()
        compose.onNodeWithTag("counter_text").assertTextEquals("Count: 0")
    }

    @Test
    fun hintSwitch_showsTip() {
        compose.onNodeWithTag("hint_text").assertDoesNotExist()
        compose.onNodeWithTag("hint_switch").performClick()
        compose.onNodeWithTag("hint_text").assertIsDisplayed()
    }
}
