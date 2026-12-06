package com.example.demo.releaseuitest

import android.content.Intent
import android.content.pm.ApplicationInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.regex.Pattern

private const val TARGET_PACKAGE = "com.example.demo.releaseui"
private const val WAIT_MS = 5_000L

/**
 * Same user journeys as the debug UI tests, run against the minified release build.
 * R8 renames classes and strips code, so these catch regressions that only appear after shrinking.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseAppUiTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device: UiDevice = UiDevice.getInstance(instrumentation)

    @Before
    fun launchTargetApp() {
        device.pressHome()
        // Start every test from a clean state.
        device.executeShellCommand("am force-stop $TARGET_PACKAGE")

        val intent = instrumentation.context.packageManager.getLaunchIntentForPackage(TARGET_PACKAGE)
            ?: error("$TARGET_PACKAGE is not installed. Run ./gradlew :releaseui-app:installRelease first.")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        instrumentation.context.startActivity(intent)

        assertTrue(
            "$TARGET_PACKAGE did not come to the foreground",
            device.wait(Until.hasObject(By.pkg(TARGET_PACKAGE).depth(0)), WAIT_MS)
        )
    }

    @Test
    fun installedApp_isNotDebuggable() {
        val info = instrumentation.context.packageManager.getApplicationInfo(TARGET_PACKAGE, 0)
        assertFalse("Installed app must be the release build", info.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0)
    }

    @Test
    fun counter_incrementsAndResets() {
        tap("btn_increment")
        tap("btn_increment")
        assertEquals("Count: 2", textOf("counter_text"))

        tap("btn_reset")
        assertEquals("Count: 0", textOf("counter_text"))
    }

    @Test
    fun home_hintSwitchShowsTip() {
        assertTrue(!device.hasObject(byTag("hint_text")))
        tap("hint_switch")
        assertNotNull(findByTag("hint_text"))
    }

    @Test
    fun form_showsGreeting_whenNameAndAgreementProvided() {
        openTab("tab_form")
        findByTag("name_input").setText("Irsath")
        tap("agree_checkbox")
        tap("submit_button")

        assertEquals("Hello, Irsath!", textOf("result_text"))
    }

    @Test
    fun form_requiresAgreement() {
        openTab("tab_form")
        findByTag("name_input").setText("Irsath")
        tap("submit_button")

        assertEquals("Please agree to continue", textOf("result_text"))
    }

    @Test
    fun todo_addAndDeleteItem() {
        openTab("tab_todo")
        assertNotNull(findByTag("empty_text"))

        findByTag("todo_input").setText("Buy milk")
        tap("add_todo")
        assertTrue(device.wait(Until.hasObject(By.text("Buy milk")), WAIT_MS))

        tap("delete_0")
        assertTrue(device.wait(Until.gone(By.text("Buy milk")), WAIT_MS))
    }

    // ---- helpers -----------------------------------------------------------

    /** Compose testTags appear as resource-ids because the app sets testTagsAsResourceId = true. */
    private fun byTag(tag: String): BySelector =
        By.res(Pattern.compile("^(.*:id/)?${Pattern.quote(tag)}$"))

    private fun findByTag(tag: String): UiObject2 =
        device.wait(Until.findObject(byTag(tag)), WAIT_MS)
            ?: throw AssertionError("Element with tag '$tag' not found")

    private fun tap(tag: String) {
        findByTag(tag).click()
        device.waitForIdle()
    }

    private fun textOf(tag: String): String? = findByTag(tag).text

    private fun openTab(tag: String) {
        tap(tag)
        device.waitForIdle()
    }
}
