package ru.kinoatlas.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.kinoatlas.domain.GetMovies
import ru.kinoatlas.domain.Movie

data class CatalogState(
    val movies: List<Movie> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false,
)

class CatalogViewModel(private val getMovies: GetMovies) : ViewModel() {
    private val current = MutableStateFlow(CatalogState())
    val state = current.asStateFlow()

    fun load() {
        if (current.value.loading || current.value.movies.isNotEmpty()) return
        current.value = CatalogState(loading = true)
        viewModelScope.launch {
            getMovies(1)
                .catch { current.update { it.copy(loading = false, failed = true) } }
                .collect { page -> current.value = CatalogState(page.items) }
        }
    }
}
