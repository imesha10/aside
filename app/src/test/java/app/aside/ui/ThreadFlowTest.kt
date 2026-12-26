package app.aside.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeRight
import app.aside.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Drives the real activity from start to finish. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ThreadFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text, substring = true), 5_000)
    private fun waitForHome() = compose.waitUntilAtLeastOneExists(hasContentDescription("Start thread"), 5_000)
    private fun waitGone(text: String) = compose.waitUntilDoesNotExist(hasText(text, substring = true), 5_000)
    private fun back() = compose.onNodeWithContentDescription("Back").performClick()

    private fun startThread(topic: String, vararg texts: String) {
        waitForHome()
        compose.onNodeWithContentDescription("Start thread").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("topic"), 5_000)
        compose.onNodeWithTag("topic").performTextInput(topic)
        compose.onNodeWithTag("topic").performImeAction()
        compose.onNodeWithTag("composer").assertIsFocused()
        for (text in texts) {
            compose.onNodeWithTag("composer").performTextInput(text)
            compose.onNodeWithContentDescription("Send").performClick()
            compose.waitUntilAtLeastOneExists(hasContentDescription(text, substring = true), 5_000)
            compose.onNodeWithTag("composer").assertIsFocused()
        }
    }

    private fun swipeAway(topic: String) = compose.onNodeWithText(topic).performTouchInput {
        swipe(centerRight, centerRight.copy(x = centerRight.x - 900f), 300)
    }

    @Test fun writeArchiveUndoAndReopen() {
        waitFor("No threads yet")
        startThread("Airports", "why do I like them", "nobody expects anything")
        back()
        waitForHome()
        waitFor("nobody expects anything")

        swipeAway("Airports")
        waitFor("Undo")
        waitFor("No threads yet")
        compose.onNodeWithText("Undo").performClick()
        waitFor("Airports")

        // The row must come back at rest and be swipeable again.
        swipeAway("Airports")
        waitFor("No threads yet")

        compose.onNodeWithContentDescription("More options").performClick()
        compose.onNode(hasText("Archived") and hasClickAction()).performClick()   // the undo bar says it too
        waitFor("Airports")
        swipeAway("Airports")
        waitFor("Nothing archived")
        back()
        waitFor("Airports")
    }

    @Test fun draftSurvivesLeaving() {
        startThread("Later", "one")
        compose.onNodeWithTag("composer").performTextInput("half a sent")
        back()
        waitFor("half a sent")
        compose.onNodeWithText("Later").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("composer").and(hasText("half a sent")), 5_000)
        compose.onNodeWithTag("composer").assertTextContains("half a sent")
    }

    @Test fun topicAloneIsKeptAndNothingIsNotKept() {
        startThread("Only a topic")
        back()
        waitFor("Only a topic")
        waitFor("No texts yet")
        startThread("")
        back()
        waitForHome()
        compose.waitForIdle()
        compose.onAllNodesWithText("Untitled").assertCountEquals(0)
    }

    @Test fun editDeleteAndUndo() {
        startThread("Edits", "frist")
        compose.onNodeWithText("frist").performTouchInput { down(center); advanceEventTime(1_000); up() }
        waitFor("Edit")
        compose.onNode(hasText("Edit")).performClick()
        waitFor("Editing")
        compose.onNodeWithTag("composer").performTextInput(" fixed")
        compose.onNodeWithContentDescription("Save").performClick()
        waitFor("frist fixed")
        waitGone("Editing")

        compose.onNodeWithText("frist fixed").performTouchInput { down(center); advanceEventTime(1_000); up() }
        waitFor("Copy")
        compose.onNodeWithText("Delete").performClick()
        waitFor("Text deleted")
        compose.onNodeWithText("Undo").performClick()
        waitFor("frist fixed")
    }

    @Test fun searchFindsArchivedTexts() {
        startThread("Gate", "needle in here")
        back()
        waitForHome()
        swipeAway("Gate")
        waitFor("No threads yet")
        compose.onNodeWithContentDescription("Search").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("search"), 5_000)
        compose.onNodeWithTag("search").performTextInput("NEEDLE")
        waitFor("needle in here")
        compose.onNodeWithText("needle in here").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("composer"), 5_000)
        waitFor("needle in here")
    }

    @Test fun continuingAnOldThreadTakesTypedWordsAlong() {
        startThread("Garden", "beans")
        back()
        startThread("gar")
        compose.onNodeWithTag("composer").performTextInput("also peas")
        waitFor("Continue a thread")
        compose.onNodeWithText("Garden").performClick()
        compose.waitUntilAtLeastOneExists(hasTestTag("composer").and(hasText("also peas")), 5_000)
        back()
        waitForHome()
        compose.waitForIdle()
        compose.onAllNodesWithText("Garden").assertCountEquals(1)
        compose.onAllNodesWithText("gar").assertCountEquals(0)
    }

    @Test fun swipingRightDoesNothing() {
        startThread("Stay", "put")
        back()
        waitFor("Stay")
        compose.onNodeWithText("Stay").performTouchInput { swipeRight() }
        compose.waitForIdle()
        waitFor("Stay")
    }

}
