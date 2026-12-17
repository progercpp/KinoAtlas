package ru.kinoatlas.shared

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.IOException
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import ru.kinoatlas.db.MovieDatabase
import ru.kinoatlas.db.MovieStore
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage
import ru.kinoatlas.domain.MovieSource

class CachedMovieRepositoryTest {
    private val directory = createTempDirectory("kinoatlas-repository").toFile()
    private val network = TestSource()

    @AfterTest
    fun cleanUp() {
        directory.deleteRecursively()
    }

    private suspend fun withRepository(test: suspend CachedMovieRepository.() -> Unit) {
        val file = directory.resolve("test.db")
        val database = Room.databaseBuilder<MovieDatabase>(name = file.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .build()
        try {
            CachedMovieRepository(network, MovieStore(database), "api").test()
        } finally {
            database.close()
        }
    }

    @Test
    fun offlineEditsSurviveRestartAndReconnect() = runBlocking {
        val first = Movie(1, "Солярис")
        val second = Movie(2, "Сталкер")
        val full = first.copy(description = "Экспедиция")
        network.movies = listOf(first, second)
        withRepository {
            assertEquals(network.movies, catalog(1).single().items)
            setFavorite(first.id, true)
        }

        network.online = false
        withRepository {
            // single() дожидается завершения попытки обновить данные после выдачи кэша.
            assertEquals(listOf(full, second), catalog(1).single().items)
            assertEquals(listOf(full), favorites(10, 0).first())
            assertEquals(full, details(first.id).single())
            setFavorite(first.id, false)
            setFavorite(second.id, true)
            assertEquals(listOf(second), favorites(10, 0).first())
        }

        withRepository {
            assertEquals(setOf(second.id), favoriteIds().first())
            assertEquals(second, details(second.id).single())
            network.online = true
            val updated = second.copy(rating = 8.5)
            network.movies = listOf(first, updated)
            assertEquals(
                listOf(listOf(full, second), listOf(full, updated)),
                catalog(1).toList().map { it.items },
            )
            assertEquals(listOf(updated), favorites(10, 0).first())
            assertEquals(setOf(second.id), favoriteIds().first())
        }
    }

    @Test
    fun offlineRequestsWithoutCachedDataPropagateNetworkErrors() = runBlocking {
        network.online = false
        withRepository {
            assertFailsWith<IOException> { catalog(1).toList() }
            assertFailsWith<IOException> { details(1).toList() }
            assertEquals(emptyList(), favorites(10, 0).first())
        }
    }

    private class TestSource : MovieSource {
        var online = true
        var movies = emptyList<Movie>()

        override suspend fun catalog(page: Int): MoviePage {
            if (!online) throw IOException("Offline")
            return MoviePage(movies, page, totalPages = 1)
        }

        override suspend fun details(id: Int): Movie {
            if (!online) throw IOException("Offline")
            return movies.single { it.id == id }.copy(description = "Экспедиция")
        }
    }
}
