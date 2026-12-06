package com.example.demo.benchmarktest

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.regex.Pattern


/** Measures frame timing while a user moves through all three pages of the app. */
@LargeTest
@RunWith(AndroidJUnit4::class)
class JourneyBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    private val TARGET_PACKAGE: String =
        InstrumentationRegistry.getInstrumentation().targetContext.packageName

    @Test
    fun pageJourney() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.UseIfAvailable),
        startupMode = StartupMode.WARM,
        iterations = 5,
        setupBlock = {
            pressHome()
            startActivityAndWait()
        },
    ) {
        journey()
    }
}

/** Same user path the UIAutomator tests take. Shared with the baseline profile generator in spirit, not code. */
internal fun MacrobenchmarkScope.journey() {
    tap("btn_increment")
    tap("btn_increment")
    tap("btn_reset")

    tap("tab_form")
    tap("agree_checkbox")
    tap("submit_button")

    tap("tab_todo")
    findByTag("todo_input").setText("Buy milk")
    tap("add_todo")
    tap("delete_0")
}

private fun MacrobenchmarkScope.tap(tag: String) {
    findByTag(tag).click()
    device.waitForIdle()
}

private fun MacrobenchmarkScope.findByTag(tag: String) =
    device.findObject(byTag(tag)) ?: throw AssertionError("Element with tag '$tag' not found")

/** Compose testTags surface as resource IDs because the app sets testTagsAsResourceId = true. */
private fun byTag(tag: String): BySelector =
    By.res(Pattern.compile("^(.*:id/)?${Pattern.quote(tag)}$"))
