package ru.kinoatlas.shared

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import ru.kinoatlas.db.MovieStore
import ru.kinoatlas.domain.*

class CachedMovieRepository(
    private val source: MovieSource,
    private val store: MovieStore,
    private val feed: String,
) : MovieRepository {
    override fun catalog(page: Int) = flow {
        val cached = store.cachedPage(feed, page)
        if (cached != null) emit(cached)
        val fresh = refresh(cached) { source.catalog(page) } ?: return@flow
        store.savePage(feed, fresh)
        emit(if (fresh.items.isEmpty()) fresh else store.cachedPage(feed, page) ?: fresh)
    }.distinctUntilChanged()

    override fun details(id: Int) = flow {
        val cached = store.find(id)
        if (cached != null) emit(cached)
        val fresh = refresh(cached) { source.details(id) } ?: return@flow
        store.saveDetails(fresh)
        emit(store.find(id) ?: fresh)
    }.distinctUntilChanged()

    // Cached content remains usable when the refresh fails, including on a cold offline start.
    private suspend fun <T> refresh(cached: T?, request: suspend () -> T): T? = try {
        request()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        if (cached == null) throw e
        null
    }

    override fun favoriteIds() = store.favoriteIds()
    override fun favorites(limit: Int, offset: Int) = store.favorites(limit, offset)

    override suspend fun setFavorite(id: Int, value: Boolean) {
        // Store the flag first. A failed detail request must never undo an offline edit.
        store.setFavorite(id, value)
        if (value) {
            val current = store.find(id) ?: return
            if (current.description.isBlank()) {
                refresh(current) { source.details(id) }?.let { store.saveDetails(it) }
            }
        }
    }
}
