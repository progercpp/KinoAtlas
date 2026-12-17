package ru.kinoatlas.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.kinoatlas.domain.GetMovies
import ru.kinoatlas.domain.Movie

data class CatalogState(
    val movies: List<Movie> = emptyList(),
    val page: Int = 0,
    val loading: Boolean = false,
    val failed: Boolean = false,
    val hasNext: Boolean = true,
)

class CatalogViewModel(private val getMovies: GetMovies) : ViewModel() {
    private val current = MutableStateFlow(CatalogState())
    val state = current.asStateFlow()

    fun load() {
        if (current.value.page == 0) loadNextPage()
    }

    fun loadNextPage() {
        val previous = current.value
        if (previous.loading || !previous.hasNext) return
        val page = previous.page + 1
        current.value = previous.copy(loading = true, failed = false)
        viewModelScope.launch {
            getMovies(page)
                .onEach { next ->
                    // A cached page and its network update replace the same slice.
                    current.value = CatalogState(
                        movies = (previous.movies + next.items).distinctBy(Movie::id),
                        page = page,
                        hasNext = next.items.isNotEmpty() && page < next.totalPages,
                        loading = true,
                    )
                }
                .catch { current.update { it.copy(failed = true) } }
                .onCompletion { current.update { it.copy(loading = false) } }
                .collect()
        }
    }
}
