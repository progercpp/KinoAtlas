package ru.kinoatlas.network

import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage
import ru.kinoatlas.domain.MovieSource

/** Локальный каталог для запуска без регистрации в API. Постеры загружает интерфейс. */
class DemoSource : MovieSource {
    private val pages = demoMovies.chunked(12)

    override suspend fun catalog(page: Int): MoviePage {
        require(page > 0) { "Нумерация страниц начинается с единицы" }
        return MoviePage(
            items = pages.getOrNull(page - 1).orEmpty(),
            page = page,
            totalPages = pages.size,
        )
    }

    override suspend fun details(id: Int): Movie =
        demoMovies.firstOrNull { it.id == id } ?: error("Этого фильма нет в демокаталоге.")
}
