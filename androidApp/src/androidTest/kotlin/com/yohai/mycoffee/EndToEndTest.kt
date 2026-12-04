package com.yohai.mycoffee

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isNotSelected
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class EndToEndTest {
    @get:Rule(order = 0)
    val cleanDatabase =
        object : ExternalResource() {
            override fun before() {
                ApplicationProvider.getApplicationContext<Context>()
                    .deleteDatabase(MainActivity.E2E_DATABASE_NAME)
            }

            override fun after() {
                ApplicationProvider.getApplicationContext<Context>()
                    .deleteDatabase(MainActivity.E2E_DATABASE_NAME)
            }
        }

    @get:Rule(order = 1)
    val composeRule: AndroidComposeTestRule<ActivityScenarioRule<MainActivity>, MainActivity> =
        AndroidComposeTestRule(
            ActivityScenarioRule(
                Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_DATABASE_NAME, MainActivity.E2E_DATABASE_NAME),
            ),
        ) { rule -> activityFrom(rule) }

    private fun activityFrom(rule: ActivityScenarioRule<MainActivity>): MainActivity {
        val latch = CountDownLatch(1)
        var activity: MainActivity? = null
        rule.scenario.onActivity {
            activity = it
            latch.countDown()
        }
        check(latch.await(30, TimeUnit.SECONDS)) { "MainActivity did not launch" }
        return checkNotNull(activity)
    }

    @Test
    fun appStartsOnStockAndPrimaryNavigationWorks() {
        composeRule.onAllNodesWithText("Stock").onFirst().assertIsDisplayed()
        composeRule.onAllNodesWithText("Brew").onFirst().performClick()
        composeRule.waitForText("Your brew journal is quiet")
        composeRule.onAllNodesWithText("Settings").onFirst().performClick()
        composeRule.waitForText("App settings and preferences")
        composeRule.onAllNodesWithText("Stock").onFirst().performClick()
        composeRule.waitForText("Your shelf is waiting")
    }

    @Test
    fun overflowDestinationsReturnToTheirOriginatingPrimaryScreen() {
        composeRule.openOverflow("Recipes")
        composeRule.waitForText("Search recipes")
        composeRule.pressBack()
        composeRule.waitForText("Your shelf is waiting")

        composeRule.onAllNodesWithText("Brew").onFirst().performClick()
        composeRule.waitForText("Your brew journal is quiet")
        composeRule.openOverflow("Timer")
        composeRule.waitForText("Brew timer")
        composeRule.pressBack()
        composeRule.waitForText("Your brew journal is quiet")
    }

    @Test
    fun stockCanBeAddedEditedOpenedAndFinished() {
        composeRule.onNodeWithText("Add coffee").performClick()
        composeRule.onNodeWithText("Coffee Name").performTextInput("Morning Roast")
        composeRule.onNodeWithText("Roaster").performTextInput("Local Roaster")
        composeRule.onNodeWithText("Roast Date").performClick()
        composeRule.onNodeWithText("OK").performClick()
        hideKeyboard()
        composeRule.onNodeWithText("Add").performClick()
        composeRule.waitForNode(hasContentDescription("Edit"))
        composeRule.onNodeWithText("Morning Roast").assertIsDisplayed()

        composeRule.onAllNodesWithContentDescription("Edit").onFirst().performClick()
        composeRule.onNodeWithText("Coffee Name").performTextClearance()
        composeRule.onNodeWithText("Coffee Name").performTextInput("Evening Roast")
        hideKeyboard()
        composeRule.onNodeWithText("Save").performClick()
        composeRule.waitForNode(hasText("Open") and hasClickAction())
        composeRule.onNodeWithText("Evening Roast").assertIsDisplayed()
        composeRule.onNode(hasText("Open") and hasClickAction()).performClick()
        composeRule.waitForText("State: OPEN")
        composeRule.onNode(hasText("Finish") and hasClickAction()).performClick()
        composeRule.onNode(hasText("Finish") and hasAnyAncestor(isDialog())).performClick()
        composeRule.waitForText("Finished Bags (1)")
    }

    @Test
    fun invalidStockInputCannotBeSaved() {
        composeRule.onNodeWithText("Add coffee").performClick()
        composeRule.onNodeWithText("Coffee Name").performTextInput("Invalid Roast")
        composeRule.onNodeWithText("Roaster").performTextInput("Local Roaster")
        composeRule.onNodeWithText("Size (grams)").performTextClearance()
        composeRule.onNodeWithText("Size (grams)").performTextInput("0")
        composeRule.onNodeWithText("Enter 0.1 to 10000.0").assertIsDisplayed()
        composeRule.onNodeWithText("Add").assertIsNotEnabled()
    }

    @Test
    fun settingsPreferencePersistsAfterNavigationAndRelaunch() {
        composeRule.onAllNodesWithText("Settings").onFirst().performClick()
        composeRule.waitForText("App settings and preferences")
        composeRule.onNode(hasAnySibling(hasText("Ounces")) and isSelectable() and isNotSelected()).performClick()
        composeRule.onAllNodesWithText("Stock").onFirst().performClick()
        composeRule.waitForText("Your shelf is waiting")
        composeRule.activityRule.scenario.recreate()
        composeRule.waitForText("Your shelf is waiting")
        composeRule.onAllNodesWithText("Settings").onFirst().performClick()
        composeRule.waitForText("App settings and preferences")
        composeRule.onNode(hasAnySibling(hasText("Ounces")) and isSelectable() and isSelected()).assertIsSelected()
        composeRule.onNodeWithText("Size (oz)").assertIsDisplayed()
    }

    @Test
    fun brewRecipesAndTimerShowTheirCurrentStates() {
        composeRule.onAllNodesWithText("Brew").onFirst().performClick()
        composeRule.waitForText("Your brew journal is quiet")
        composeRule.openOverflow("Recipes")
        composeRule.waitForText("Search recipes")
        composeRule.onNodeWithText("New recipe").assertIsDisplayed()
        composeRule.openOverflow("Timer")
        composeRule.waitForText("Brew timer")
        composeRule.onNodeWithText("Seconds").performTextClearance()
        composeRule.onNodeWithText("Seconds").performTextInput("60")
        hideKeyboard()
        composeRule.onNodeWithText("Start").performClick()
        composeRule.waitForText("Stop")
        composeRule.onNodeWithText("Stop").performClick()
        composeRule.onNodeWithText("Reset").performClick()
        composeRule.waitForText("Start")
    }

    private fun ComposeTestRule.waitForNode(matcher: SemanticsMatcher) {
        try {
            waitUntil(30_000) { onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        } catch (error: androidx.compose.ui.test.ComposeTimeoutException) {
            println("E2E_NODE_TIMEOUT $matcher")
            printTree()
            throw error
        }
    }

    private fun ComposeTestRule.printTree() {
        val roots = onAllNodes(isRoot())
        repeat(roots.fetchSemanticsNodes().size) { index ->
            println(roots[index].printToString(maxDepth = 16))
        }
    }

    private fun hideKeyboard() {
        closeSoftKeyboard()
        composeRule.waitForIdle()
    }

    private fun ComposeTestRule.waitForText(text: String) {
        try {
            waitUntil(30_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        } catch (error: androidx.compose.ui.test.ComposeTimeoutException) {
            println("E2E_TEXT_TIMEOUT $text")
            printTree()
            throw error
        }
        onNodeWithText(text).assertIsDisplayed()
    }

    private fun ComposeTestRule.openOverflow(destination: String) {
        onNodeWithContentDescription("More destinations").performClick()
        onNodeWithText(destination).performClick()
        waitForIdle()
    }

    private fun ComposeTestRule.pressBack() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        waitForIdle()
    }
}
