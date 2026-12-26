package app.aside.ui

import android.content.Context
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import app.aside.MainActivity
import app.aside.TestApp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** Draws every screen with the sample data into app/build/shots, in light, dark, and large type. */
@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
class ScreenshotTest {
    @get:Rule val compose = createEmptyComposeRule()

    private var suffix = "light"

    private fun shot(name: String) {
        compose.waitForIdle()
        captureScreenRoboImage("build/shots/$name-$suffix.png")
    }

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text, substring = true), 5_000)

    private fun open(samples: Boolean = true) {
        val app = RuntimeEnvironment.getApplication() as TestApp
        if (samples) app.fillWithSamples()
        ActivityScenario.launch(MainActivity::class.java)
        waitFor(if (samples) "Quit in March?" else "No threads yet")
    }

    private fun openThread(name: String) {
        compose.onNodeWithText(name).performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("texts"), 5_000)
        compose.waitUntilAtLeastOneExists(hasContentDescription("More options"), 5_000)
    }

    private fun home() { open(); shot("home") }
    private fun thread() { open(); openThread("Why do I like airports so much"); shot("thread") }

    private fun typing() {
        open(); openThread("Quit in March?")
        compose.onNodeWithTag("composer").performTextInput("ok real question")
        shot("thread-typing")
    }

    private fun menus() {
        open()
        compose.onNodeWithContentDescription("More options").performClick(); waitFor("Settings"); shot("home-menu")
        compose.onNodeWithText("Archived").performClick(); waitFor("Nothing archived"); shot("archived-empty")
        compose.onNodeWithContentDescription("Back").performClick(); waitFor("Quit in March?")
        openThread("Names for the band")
        compose.onNodeWithText("Late Checkout").performTouchInput { down(center); advanceEventTime(1_000); up() }
        waitFor("Copy"); shot("thread-menu")
        compose.onNodeWithText("Edit").performClick(); waitFor("Editing"); shot("thread-editing")
    }

    private fun swipe() {
        open()
        compose.onNodeWithText("Garden along the back fence").performTouchInput {
            down(center)
            repeat(20) { moveBy(androidx.compose.ui.geometry.Offset(-26f, 0f)) }
        }
        shot("home-swipe-armed")
        compose.onNodeWithText("Garden along the back fence").performTouchInput { up() }
        waitFor("Undo"); shot("home-undo")
    }

    private fun newThread() {
        open()
        compose.onNodeWithContentDescription("Start thread").performClick()
        waitFor("Continue a thread"); shot("new-thread")
        compose.onNodeWithTag("topic").performTextInput("air")
        compose.waitUntilDoesNotExist(hasText("Quit in March?"), 5_000)
        shot("new-thread-matches")
    }

    private fun search() {
        open()
        compose.onNodeWithContentDescription("Search").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("search"), 5_000)
        compose.onNodeWithTag("search").performTextInput("the")
        waitFor("Texts"); shot("search")
    }

    private fun settings() {
        open()
        compose.onNodeWithContentDescription("More options").performClick(); waitFor("Settings")
        compose.onNodeWithText("Settings").performClick(); waitFor("Enter key sends"); shot("settings")
    }

    private fun deleteDialog() {
        open(); openThread("Why do I like airports so much")
        compose.onNodeWithContentDescription("More options").performClick(); waitFor("Share")
        compose.onNodeWithText("Delete").performClick(); waitFor("gone for good"); shot("delete-dialog")
    }

    private fun inDark(block: () -> Unit) {
        RuntimeEnvironment.setQualifiers("+night")
        suffix = "dark"
        block()
    }

    private fun inLargeType(block: () -> Unit) {
        RuntimeEnvironment.setFontScale(1.3f)
        suffix = "large"
        block()
    }

    @Test fun homeLight() = home()
    @Test fun homeDark() = inDark(::home)
    @Test fun homeLarge() = inLargeType(::home)
    @Test fun homeEmpty() { open(samples = false); shot("home-empty") }
    @Test fun threadLight() = thread()
    @Test fun threadDark() = inDark(::thread)
    @Test fun threadLarge() = inLargeType(::thread)
    @Test fun typingLight() = typing()
    @Test fun typingDark() = inDark(::typing)
    @Test fun menusLight() = menus()
    @Test fun menusDark() = inDark(::menus)
    @Test fun swipeLight() = swipe()
    @Test fun swipeDark() = inDark(::swipe)
    @Test fun newThreadLight() = newThread()
    @Test fun newThreadDark() = inDark(::newThread)
    @Test fun searchLight() = search()
    @Test fun searchDark() = inDark(::search)
    @Test fun settingsLight() = settings()
    @Test fun settingsDark() = inDark(::settings)
    @Test fun settingsLarge() = inLargeType(::settings)
    @Test fun deleteDialogLight() = deleteDialog()
    @Test fun deleteDialogDark() = inDark(::deleteDialog)
}
