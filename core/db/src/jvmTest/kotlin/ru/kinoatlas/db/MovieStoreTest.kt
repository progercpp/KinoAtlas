package ru.kinoatlas.db

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MovieStoreTest {
    private val directory = createTempDirectory("kinoatlas-store").toFile()

    private suspend fun withStore(test: suspend MovieStore.() -> Unit) {
        val db = openDatabaseFile(directory.resolve(DATABASE_NAME))
        try {
            MovieStore(db).test()
        } finally {
            db.close()
        }
    }

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    @Test
    fun offlineCatalogAndFavoriteSurviveRefreshRestartAndRemoval() = runBlocking {
        val movie = Movie(5, "Солярис", year = 1972, description = "Коротко")
        val details = movie.copy(description = "Подробный синопсис", minutes = 167)
        val updated = details.copy(rating = 8.1)
        withStore {
            savePage("api", MoviePage(listOf(movie), 1, 2))
            setFavorite(5, true)
            saveDetails(details)
            savePage("api", MoviePage(listOf(movie.copy(rating = 8.1)), 1, 2))
            savePage("api", MoviePage(emptyList(), 1, 0))
        }
        withStore {
            assertEquals(MoviePage(listOf(updated), 1, 2), cachedPage("api", 1))
            assertEquals(updated, find(5))
            assertEquals(setOf(5), favoriteIds().first())
            assertEquals(listOf(updated), favorites(10, 0).first())
            setFavorite(5, false)
        }
        withStore {
            assertEquals(emptySet(), favoriteIds().first())
            assertEquals(updated, find(5))
        }
    }

    @Test
    fun catalogUsesFeedAndPageAndKeepsFavoritesOutsideRefreshedLists() = runBlocking {
        val one = Movie(1, "Один")
        val two = Movie(2, "Два")
        withStore {
            assertNull(cachedPage("demo", 1))
            savePage("demo", MoviePage(listOf(two, one, two), 1, 2))
            savePage("demo", MoviePage(listOf(Movie(3, "Три")), 2, 2))
            setFavorite(1, true)
            savePage("api", MoviePage(listOf(two), 1, 1))
            assertEquals(listOf(two, one), cachedPage("demo", 1)?.items)
            assertEquals(listOf(two), cachedPage("api", 1)?.items)
            savePage("demo", MoviePage(listOf(two), 1, 1))
            assertNull(cachedPage("demo", 2))
            assertEquals(listOf(one), favorites(5, 0).first())
        }
    }

    @Test
    fun favoritesPageByAdditionOrderAndIgnoreRepeatedWrites() = runBlocking {
        val movies = (1..5).map { Movie(it, "Фильм $it") }
        withStore {
            savePage("demo", MoviePage(movies, 1, 1))
            listOf(3, 1, 4, 2, 5, 1).forEach { setFavorite(it, true) }
            assertEquals(listOf(5, 2), favorites(2, 0).first().map { it.id })
            assertEquals(listOf(4, 1), favorites(2, 2).first().map { it.id })
            assertEquals(listOf(3), favorites(2, 4).first().map { it.id })
            assertEquals(emptyList(), favorites(2, 5).first())
            setFavorite(4, false)
            assertEquals(listOf(1, 3), favorites(2, 2).first().map { it.id })
        }
    }

    @Test
    fun favoriteIdsObserverSeesChangesWhileSubscribed() = runBlocking {
        withStore {
            saveDetails(Movie(42, "Фильм"))
            val states = withTimeout(5_000) {
                favoriteIds().take(2).onEach { if (it.isEmpty()) setFavorite(42, true) }.toList()
            }
            assertEquals(listOf(emptySet(), setOf(42)), states)
        }
    }
}
