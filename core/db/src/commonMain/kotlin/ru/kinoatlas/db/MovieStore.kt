package ru.kinoatlas.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage

class MovieStore(database: MovieDatabase) {
    private val dao = database.movies()

    suspend fun savePage(feed: String, page: MoviePage) = dao.savePage(feed, page)

    suspend fun cachedPage(feed: String, page: Int): MoviePage? = observePage(feed, page).first()

    fun observePage(feed: String, page: Int): Flow<MoviePage?> =
        dao.observePage(feed, page).map { rows ->
            rows.firstOrNull()?.let { first ->
                MoviePage(rows.map { it.film.toDomain() }, page, first.totalPages)
            }
        }.distinctUntilChanged()

    suspend fun saveDetails(movie: Movie) = dao.saveDetails(movie)

    suspend fun find(id: Int): Movie? = dao.find(id)?.toDomain()

    fun favoriteIds(): Flow<Set<Int>> = dao.favoriteIds().map { it.toSet() }.distinctUntilChanged()

    fun favorites(limit: Int, offset: Int): Flow<List<Movie>> {
        require(limit > 0 && offset >= 0)
        return dao.favorites(limit, offset).map { films ->
            films.map { it.toDomain() }
        }.distinctUntilChanged()
    }

    suspend fun setFavorite(id: Int, value: Boolean) = dao.setFavorite(id, value)
}
