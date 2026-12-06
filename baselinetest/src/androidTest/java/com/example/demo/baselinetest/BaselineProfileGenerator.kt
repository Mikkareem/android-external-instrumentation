package com.example.demo.baselinetest

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.regex.Pattern


/**
 * Runs the critical user journeys so the generated profile covers startup and every page.
 * Generate with: ./gradlew :app:generateBaselineProfile
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    private val TARGET_PACKAGE: String =
        InstrumentationRegistry.getInstrumentation().targetContext.packageName

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        includeInStartupProfile = true,
    ) {
        pressHome()
        startActivityAndWait()

        tap("btn_increment")
        tap("btn_reset")
        tap("hint_switch")

        tap("tab_form")
        findByTag("name_input").setText("Irsath")
        tap("agree_checkbox")
        tap("submit_button")

        tap("tab_todo")
        findByTag("todo_input").setText("Buy milk")
        tap("add_todo")
        tap("delete_0")
    }
}

private fun MacrobenchmarkScope.tap(tag: String) {
    findByTag(tag).click()
    device.waitForIdle()
}

private fun MacrobenchmarkScope.findByTag(tag: String) =
    device.findObject(byTag(tag)) ?: throw AssertionError("Element with tag '$tag' not found")

private fun byTag(tag: String): BySelector =
    By.res(Pattern.compile("^(.*:id/)?${Pattern.quote(tag)}$"))
