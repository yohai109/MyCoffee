package com.yohai.mycoffee

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EndToEndTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun resetAppDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.deleteDatabase(MainActivity.E2E_DATABASE_NAME)
        scenario = ActivityScenario.launch(e2eIntent(context))
        composeRule.waitForIdle()
    }

    @After
    fun removeE2eDatabase() {
        scenario.close()
        ApplicationProvider.getApplicationContext<Context>().deleteDatabase(MainActivity.E2E_DATABASE_NAME)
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
        composeRule.onNodeWithText("Add").performClick()
        composeRule.waitForText("Morning Roast")

        composeRule.onAllNodesWithContentDescription("Edit").onFirst().performClick()
        composeRule.onNodeWithText("Coffee Name").performTextClearance()
        composeRule.onNodeWithText("Coffee Name").performTextInput("Evening Roast")
        composeRule.onNodeWithText("Save").performClick()
        composeRule.waitForText("Evening Roast")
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
        composeRule.onNode(hasAnySibling(hasText("Ounces"))).performClick()
        composeRule.onAllNodesWithText("Stock").onFirst().performClick()
        composeRule.waitForText("Your shelf is waiting")
        scenario.recreate()
        composeRule.waitForText("Your shelf is waiting")
        composeRule.onAllNodesWithText("Settings").onFirst().performClick()
        composeRule.waitForText("App settings and preferences")
        composeRule.onNode(hasAnySibling(hasText("Ounces"))).assertIsSelected()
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
        composeRule.onNodeWithText("Start").performClick()
        composeRule.waitForText("Stop")
        composeRule.onNodeWithText("Stop").performClick()
        composeRule.onNodeWithText("Reset").performClick()
        composeRule.waitForText("Start")
    }

    private fun e2eIntent(context: Context): Intent = Intent(context, MainActivity::class.java)
        .putExtra(MainActivity.EXTRA_DATABASE_NAME, MainActivity.E2E_DATABASE_NAME)

    private fun ComposeTestRule.waitForText(text: String) {
        waitUntil(30_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithText(text).assertIsDisplayed()
    }

    private fun ComposeTestRule.openOverflow(destination: String) {
        onNodeWithContentDescription("More destinations").performClick()
        onNodeWithText(destination).performClick()
        waitForIdle()
    }

    private fun ComposeTestRule.pressBack() {
        scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        waitForIdle()
    }
}
