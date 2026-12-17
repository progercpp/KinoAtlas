package ru.kinoatlas.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.kinoatlas.domain.*

data class FavoritesState(
    val movies: List<Movie> = emptyList(),
    val ids: Set<Int> = emptySet(),
    val loading: Boolean = true,
    val failed: Boolean = false,
    val writeFailed: Boolean = false,
)

class FavoritesViewModel(
    private val favoriteIds: GetFavoriteIds,
    private val favorites: GetFavorites,
    private val save: SetFavorite,
) : ViewModel() {
    private val current = MutableStateFlow(FavoritesState())
    val state = current.asStateFlow()
    private var started = false

    fun observe() {
        if (started && !current.value.failed) return
        started = true
        combine(favoriteIds(), favorites(Int.MAX_VALUE, 0)) { ids, movies ->
            FavoritesState(movies, ids, loading = false)
        }.catch { current.update { it.copy(loading = false, failed = true) } }
            .onEach { next -> current.update { next.copy(writeFailed = it.writeFailed) } }
            .launchIn(viewModelScope)
    }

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
