package com.example.demo.inprocesstest

import android.app.Activity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.demo.DefaultGreetingService
import com.example.demo.DemoDependencies
import com.example.demo.GreetingService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * MockK + app internals: the test replaces the app's GreetingService with a mock, then drives the UI.
 * Only possible because the test runs in the app's process and shares its DemoDependencies object.
 */
@RunWith(AndroidJUnit4::class)
class MockkGreetingTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val greeter = mockk<GreetingService>()
    private lateinit var scenario: ActivityScenario<Activity>

    @Before
    fun setUp() {
        every { greeter.greet("Irsath") } returns "Mocked hello"
        DemoDependencies.greetingService = greeter
        scenario = launchMainActivity()
    }

    @After
    fun tearDown() {
        scenario.close()
        DemoDependencies.greetingService = DefaultGreetingService
    }

    @Test
    fun form_showsTheMockedGreeting() {
        compose.onNodeWithTag("tab_form").performClick()
        compose.onNodeWithTag("name_input").performTextInput("Irsath")
        compose.onNodeWithTag("agree_checkbox").performClick()
        compose.onNodeWithTag("submit_button").performClick()

        compose.onNodeWithTag("result_text").assertTextEquals("Mocked hello")
        verify(exactly = 1) { greeter.greet("Irsath") }
    }
}
