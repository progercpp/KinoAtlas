package ru.kinoatlas.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.json.Json
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage
import ru.kinoatlas.domain.MovieSource

private const val FILMS = "https://kinopoiskapiunofficial.tech/api/v2.2/films"

// При смене ключа можно переиспользовать соединения. Сам ключ хранится только в источнике.
private val sharedClient by lazy { HttpClient { configureMovies() } }

val demoMode: Boolean get() = API_KEY.isBlank()

fun createSource(key: String = API_KEY): MovieSource =
    if (key.isBlank()) DemoSource() else KinopoiskSource(key.trim(), sharedClient)

internal fun HttpClientConfig<*>.configureMovies() {
    // Не пересылать X-API-KEY на другой адрес при перенаправлении.
    followRedirects = false
    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
    }
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

internal class KinopoiskSource(
    private val key: String,
    private val client: HttpClient,
) : MovieSource {
    override suspend fun catalog(page: Int): MoviePage {
        require(page in 1..50) { "Номер страницы должен быть от 1 до 50" }
        val collection = fetch<CollectionDto>("collections") {
            parameter("type", "TOP_250_MOVIES")
            parameter("page", page)
        }
        return MoviePage(
            items = collection.items.map { it.toMovie() },
            page = page,
            totalPages = collection.totalPages,
        )
    }

    override suspend fun details(id: Int): Movie {
        require(id > 0) { "Неверный номер фильма" }
        return fetch<MovieDto>(id.toString()).toMovie()
    }

    private suspend inline fun <reified T> fetch(
        path: String,
        crossinline configure: HttpRequestBuilder.() -> Unit = {},
    ): T {
        val response = try {
            client.get("$FILMS/$path") {
                header("X-API-KEY", key)
                configure()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("Нет связи с Кинопоиском. Проверьте подключение к интернету.", e)
        }
        check(response.status.isSuccess()) {
            when (response.status.value) {
                401, 403 -> "Сервис отклонил ключ API. Проверьте ключ."
                402 -> "Лимит запросов для этого ключа исчерпан."
                404 -> "Фильм или подборка не найдены."
                429 -> "Слишком много запросов. Повторите через несколько секунд."
                else -> "Сервис недоступен. Код ответа ${response.status.value}."
            }
        }
        return try {
            response.body<T>()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw IllegalStateException("Не удалось прочитать ответ Кинопоиска.", e)
        }
    }
}
