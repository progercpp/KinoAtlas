package ru.kinoatlas.android

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isNotSelected
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.kinoatlas.network.demoMode

@RunWith(AndroidJUnit4::class)
class DemoFlowTest {
    companion object {
        @BeforeClass
        @JvmStatic
        fun requireDemoCatalog() {
            // До запуска MainActivity, чтобы тест не делал запросов с личным ключом.
            assumeTrue("Для UI-тестов нужен встроенный каталог", demoMode)
        }
    }

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val movie = hasTestTag("movie_258687")
    private val bookmark = hasTestTag("save_258687")
    private val detailSave = hasTestTag("detail_save")
    private val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
    private val catalogRu = heading and hasText("Каталог")
    private val catalogEn = heading and hasText("Catalog")

    @Test
    fun favoriteAddedFromDetailsCanBeRemovedFromFavorites() {
        await(movie and hasText("Интерстеллар")).assertIsDisplayed().performClick()
        await(heading and hasText("Интерстеллар")).performScrollTo().assertIsDisplayed()
        await(detailSave and isNotSelected()).performScrollTo().assertIsDisplayed().performClick()
        await(detailSave and isSelected()).assertExists()
        tap("detail_back")

        await(bookmark and isSelected()).assertIsDisplayed()
        tap("nav_favorites")
        await(heading and (hasText("Избранное") or hasText("Favorites"))).assertIsDisplayed()
        await(movie and hasText("Интерстеллар")).assertIsDisplayed()
        await(bookmark and isSelected()).assertIsDisplayed().performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(movie).fetchSemanticsNodes().isEmpty()
        }
        compose.onNode(movie).assertDoesNotExist()

        tap("nav_catalog")
        await(catalogRu or catalogEn).assertIsDisplayed()
        await(bookmark and isNotSelected()).assertIsDisplayed()
    }

    @Test
    fun switchingLanguageChangesCatalogHeadingInBothDirections() {
        await(catalogRu or catalogEn).assertIsDisplayed()
        val initiallyRussian = compose.onAllNodes(catalogRu).fetchSemanticsNodes().isNotEmpty()
        if (initiallyRussian) {
            switchLanguage("language_en", catalogEn)
            switchLanguage("language_ru", catalogRu)
        } else {
            switchLanguage("language_ru", catalogRu)
            switchLanguage("language_en", catalogEn)
        }
    }

    private fun switchLanguage(languageTag: String, expectedHeading: SemanticsMatcher) {
        tap("nav_profile")
        tap(languageTag)
        tap("nav_catalog")
        await(expectedHeading).assertIsDisplayed()
    }

    private fun tap(tag: String) {
        await(hasTestTag(tag)).assertIsDisplayed().performClick()
    }

    private fun await(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodes(matcher).fetchSemanticsNodes().size == 1
        }
        return compose.onNode(matcher)
    }
}
