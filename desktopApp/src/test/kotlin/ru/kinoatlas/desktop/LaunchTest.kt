package ru.kinoatlas.desktop

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Rule
import org.junit.Test
import ru.kinoatlas.shared.App

class LaunchTest {
    @get:Rule val compose = createComposeRule()

    @Test fun appOpens() {
        compose.setContent { App() }
        compose.onNodeWithText("Киноатлас").assertIsDisplayed()
    }

    @Test fun switchToFavoritesAndBack() {
        compose.setContent { App() }
        compose.onNodeWithTag("nav_favorites").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("nav_catalog").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Киноатлас").assertIsDisplayed()
    }

    @Test fun languageChangesOnScreen() {
        compose.setContent { App() }
        compose.onNodeWithTag("nav_profile").performClick()
        compose.onNodeWithTag("language_en").performClick()
        compose.onNodeWithText("App language").assertIsDisplayed()
        compose.onNodeWithTag("nav_catalog").performClick()
        compose.onAllNodesWithText("Catalog").assertCountEquals(2)
        compose.onNodeWithTag("nav_profile").performClick()
        compose.onNodeWithTag("language_ru").performClick()
        compose.onNodeWithText("Язык приложения").assertIsDisplayed()
    }
}
