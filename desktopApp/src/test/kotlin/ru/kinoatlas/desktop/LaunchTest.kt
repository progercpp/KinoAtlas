package ru.kinoatlas.desktop

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import org.junit.Assume.assumeTrue
import org.junit.Rule
import ru.kinoatlas.network.demoMode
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

    private fun awaitTag(tag: String): SemanticsNodeInteraction {
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size == 1
        }
        return compose.onNodeWithTag(tag)
    }

    @Test fun browseAndSaveFromDetails() {
        assumeTrue(demoMode)
        compose.setContent { App() }
        awaitTag("movie_258687").performClick()
        awaitTag("list_pane").assertIsDisplayed()
        awaitTag("detail_save").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("detail_save") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        awaitTag("detail_back").performClick()
        awaitTag("nav_favorites").performClick()
        awaitTag("movie_258687").performClick()
        awaitTag("detail_save").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag("detail_save") and isNotSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        awaitTag("detail_back").performClick()
        compose.onNodeWithTag("movie_258687").assertDoesNotExist()
    }

    @Test fun scrollToTheThirdPageAndReturnFromMovie() {
        assumeTrue(demoMode)
        compose.setContent { App() }
        awaitTag("movie_258687")
        val grid = compose.onNode(hasScrollToIndexAction())
        grid.performScrollToIndex(12)
        awaitTag("movie_361")
        grid.performScrollToIndex(24)
        awaitTag("movie_389")
        grid.performScrollToIndex(36)
        awaitTag("movie_958722").performClick()
        awaitTag("detail_back").performClick()
        awaitTag("movie_958722").assertIsDisplayed()
    }
}
