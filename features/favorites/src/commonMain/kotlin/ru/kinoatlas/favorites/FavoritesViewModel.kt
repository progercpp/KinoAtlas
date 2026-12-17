package ru.kinoatlas.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import ru.kinoatlas.domain.*

data class FavoritesState(
    val movies: List<Movie> = emptyList(),
    val ids: Set<Int> = emptySet(),
    val loading: Boolean = true,
    val failed: Boolean = false,
    val hasNext: Boolean = false,
    val writeFailed: Boolean = false,
)

class FavoritesViewModel(
    private val favoriteIds: GetFavoriteIds,
    private val favorites: GetFavorites,
    private val save: SetFavorite,
) : ViewModel() {
    private val current = MutableStateFlow(FavoritesState())
    val state = current.asStateFlow()
    private val pages = mutableMapOf<Int, List<Movie>>()
    private val observers = mutableListOf<Job>()
    private var requestedPages = 0
    private val pageSize = 12

    fun observe() {
        if (observers.isNotEmpty() && !current.value.failed) return
        observers.forEach { it.cancel() }
        observers.clear()
        pages.clear()
        current.value = FavoritesState()
        observers += favoriteIds()
            .onEach { ids ->
                current.update { it.copy(ids = ids, hasNext = ids.size > pages.size * pageSize) }
            }
            .catch { onError() }
            .launchIn(viewModelScope)
        watchPage(0)
    }

    fun loadNextPage() {
        val old = current.value
        if (old.loading || old.failed || !old.hasNext) return
        current.value = old.copy(loading = true)
        watchPage(pages.size)
    }

    // Retain a subscription for each loaded slice. Room shifts pages when a film is removed.
    private fun watchPage(index: Int) {
        requestedPages = index + 1
        observers += favorites(pageSize, index * pageSize)
            .onEach { page ->
                pages[index] = page
                val visible = (0 until pages.size).flatMap { pages[it].orEmpty() }.distinctBy(Movie::id)
                current.update {
                    it.copy(
                        movies = visible, loading = pages.size < requestedPages,
                        hasNext = it.ids.size > pages.size * pageSize,
                    )
                }
            }
            .catch { onError() }
            .launchIn(viewModelScope)
    }

    private fun onError() = current.update { it.copy(loading = false, failed = true) }

    fun toggle(id: Int) {
        val add = id !in current.value.ids
        viewModelScope.launch {
            try {
                save(id, add)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.update { it.copy(writeFailed = true) }
            }
        }
    }

    fun clearError() = current.update { it.copy(writeFailed = false) }
}
