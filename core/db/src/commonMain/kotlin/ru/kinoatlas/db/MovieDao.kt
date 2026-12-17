package ru.kinoatlas.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.domain.MoviePage

@Dao
internal abstract class MovieDao {
    @Query("""
        SELECT films.*, catalogs.totalPages
        FROM catalog_entries AS entries
        JOIN films ON films.kinopoiskId = entries.filmId
        JOIN catalogs ON catalogs.feed = entries.feed
        WHERE entries.feed = :feed AND entries.page = :page
        ORDER BY entries.position
    """)
    abstract fun observePage(feed: String, page: Int): Flow<List<CatalogRow>>

    @Query("SELECT * FROM films WHERE kinopoiskId = :id")
    abstract suspend fun find(id: Int): FilmEntity?

    @Query("SELECT * FROM films WHERE kinopoiskId IN (:ids)")
    protected abstract suspend fun findAll(ids: List<Int>): List<FilmEntity>

    @Upsert
    protected abstract suspend fun saveFilms(films: List<FilmEntity>)

    @Upsert
    protected abstract suspend fun saveCatalog(catalog: Catalog)

    @Insert
    protected abstract suspend fun addEntries(entries: List<CatalogEntry>)

    @Query("DELETE FROM catalog_entries WHERE feed = :feed AND (page = :page OR page > :totalPages)")
    protected abstract suspend fun clearEntries(feed: String, page: Int, totalPages: Int)

    // Чтение локальных флагов и запись фильма в одной транзакции.
    // При смене состава страницы удаляем только позиции, сами фильмы оставляем.
    @Transaction
    open suspend fun savePage(feed: String, page: MoviePage) {
        val movies = page.items.distinctBy { it.id }
        if (movies.isEmpty()) return
        val old = findAll(movies.map { it.id }).associateBy { it.kinopoiskId }
        saveFilms(movies.map { it.toEntity(old[it.id], details = false) })
        saveCatalog(Catalog(feed, page.totalPages))
        clearEntries(feed, page.page, page.totalPages)
        addEntries(movies.mapIndexed { index, movie -> CatalogEntry(feed, page.page, index, movie.id) })
    }

    @Transaction
    open suspend fun saveDetails(movie: Movie) {
        saveFilms(listOf(movie.toEntity(find(movie.id), details = true)))
    }

    @Query("SELECT kinopoiskId FROM films WHERE favorite = 1")
    abstract fun favoriteIds(): Flow<List<Int>>

    @Query("""
        SELECT * FROM films WHERE favorite = 1
        ORDER BY favoriteOrder DESC, kinopoiskId DESC LIMIT :limit OFFSET :offset
    """)
    abstract fun favorites(limit: Int, offset: Int): Flow<List<FilmEntity>>

    // Порядок добавления не зависит от часов устройства. Повторный выбор
    // того же состояния не переносит фильм в начало списка.
    @Query("""
        UPDATE films
        SET favorite = :value,
            favoriteOrder = CASE WHEN :value
                THEN (SELECT COALESCE(MAX(favoriteOrder), 0) + 1 FROM films WHERE favorite = 1)
                ELSE 0 END
        WHERE kinopoiskId = :id AND favorite != :value
    """)
    abstract suspend fun setFavorite(id: Int, value: Boolean)
}
