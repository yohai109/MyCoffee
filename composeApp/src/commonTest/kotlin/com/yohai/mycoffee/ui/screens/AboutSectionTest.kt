package com.yohai.mycoffee.ui.screens

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.yohai.mycoffee.AppVersion
import kotlin.test.Test

class AboutSectionTest {

    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @Test
    fun aboutSectionShowsVersionLicensesAndLinks() = runComposeUiTest {
        setContent {
            AboutSection(version = AppVersion("1.2.3", 45))
        }

        onNodeWithText("Version 1.2.3 (45)").assertIsDisplayed()
        onNodeWithText("Open-source licenses").assertIsDisplayed()
        onNodeWithText("Compose Multiplatform (Apache License 2.0)")
            .assertIsDisplayed()
            .assertHasClickAction()
        onNodeWithText("AndroidX, Room, and SQLite (Apache License 2.0)")
            .assertIsDisplayed()
            .assertHasClickAction()
        onNodeWithText("Kotlin and kotlinx (Apache License 2.0)")
            .assertIsDisplayed()
            .assertHasClickAction()
        onNodeWithText("Privacy policy").assertIsDisplayed().assertHasClickAction()
        onNodeWithText("Contact support").assertIsDisplayed().assertHasClickAction()
    }

    @OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
    @Test
    fun aboutSectionWithoutVersionCodeShowsVersionName() = runComposeUiTest {
        setContent {
            AboutSection(version = AppVersion("1.2.3"))
        }

        onNodeWithText("Version 1.2.3").assertIsDisplayed()
    }
}
