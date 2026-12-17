package ru.kinoatlas.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import ru.kinoatlas.domain.MovieSource

class MovieSourceTest {
    @Test
    fun blankKeyUsesPagedCatalogWithoutApi() = runTest {
        val source = createSource("  ")
        assertIs<DemoSource>(source)
        val first = source.catalog(1)
        assertEquals(3, first.totalPages)
        val movies = (1..first.totalPages).flatMap { source.catalog(it).items }
        assertEquals(36, movies.size)
        assertEquals(movies.size, movies.distinctBy { it.id }.size)
        for (movie in movies) {
            assertEquals(movie, source.details(movie.id))
            assertTrue(movie.description.isNotBlank())
            assertTrue(movie.poster.startsWith("https://"))
        }
        assertTrue(source.catalog(first.totalPages + 1).items.isEmpty())
        assertFailsWith<IllegalArgumentException> { source.catalog(0) }
        assertFailsWith<IllegalStateException> { source.details(-1) }
    }

    @Test
    fun catalogUsesHeaderAndPassesThroughPagination() = runTest {
        withApi({ request ->
            assertEquals("kinopoiskapiunofficial.tech", request.url.host)
            assertEquals("/api/v2.2/films/collections", request.url.encodedPath)
            assertEquals("TOP_250_MOVIES", request.url.parameters["type"])
            assertEquals("2", request.url.parameters["page"])
            assertEquals("test-only", request.headers["X-API-KEY"])
            assertFalse(request.url.toString().contains("test-only"))
            respond(
                content = """
                    {
                      "total": 250,
                      "totalPages": 13,
                      "items": [
                        {
                          "kinopoiskId": 258687, "nameRu": "Интерстеллар", "nameOriginal": "Interstellar",
                          "year": 2014, "ratingKinopoisk": 8.7,
                          "countries": [{"country": "США"}, {"country": "Канада"}],
                          "genres": [{"genre": "фантастика"}, {"genre": "драма"}],
                          "posterUrl": "http://example.org/poster.jpg", "unknownField": 4
                        },
                        {"kinopoiskId": 301, "nameRu": null, "nameEn": "The Matrix", "ratingKinopoisk": null}
                      ]
                    }
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) { source ->
            val page = source.catalog(2)
            assertEquals(2, page.page)
            assertEquals(13, page.totalPages)
            val (first, second) = page.items
            assertEquals(258687, first.id)
            assertEquals("Интерстеллар", first.title)
            assertEquals("Interstellar", first.originalTitle)
            assertEquals(2014, first.year)
            assertEquals(8.7, first.rating)
            assertEquals("фантастика, драма", first.genres)
            assertEquals("США, Канада", first.countries)
            assertEquals("https://example.org/poster.jpg", first.poster)
            assertEquals("The Matrix", second.title)
            assertNull(second.rating)
        }
    }

    @Test
    fun detailsUseIdAndFallbackFields() = runTest {
        withApi({ request ->
            assertEquals("/api/v2.2/films/301", request.url.encodedPath)
            assertEquals("test-only", request.headers["X-API-KEY"])
            respond(
                content = """
                    {
                      "kinopoiskId": 301, "nameRu": "Матрица", "nameOriginal": "The Matrix",
                      "description": null, "shortDescription": "Выбор Нео.", "filmLength": 136,
                      "posterUrlPreview": "https://example.org/preview.jpg"
                    }
                """.trimIndent(),
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) { source ->
            val movie = source.details(301)
            assertEquals("Матрица", movie.title)
            assertEquals("Выбор Нео.", movie.description)
            assertEquals(136, movie.minutes)
            assertEquals("https://example.org/preview.jpg", movie.poster)
        }
    }

    @Test
    fun rejectedKeyNeverFallsBackToDemoOrShowsServerBody() = runTest {
        withApi({ respond("Invalid key: test-only", HttpStatusCode.Unauthorized) }) { source ->
            val failure = assertFailsWith<IllegalStateException> { source.catalog(1) }
            assertTrue("ключ" in failure.message.orEmpty())
            assertFalse("test-only" in failure.message.orEmpty())
        }
    }

    private suspend fun withApi(handler: MockRequestHandler, test: suspend (MovieSource) -> Unit) {
        val engine = MockEngine(handler)
        val client = HttpClient(engine) { configureMovies() }
        try {
            test(KinopoiskSource("test-only", client))
        } finally {
            client.close()
            engine.close()
        }
    }
}
