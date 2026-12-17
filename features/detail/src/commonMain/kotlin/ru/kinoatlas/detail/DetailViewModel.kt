package ru.kinoatlas.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.kinoatlas.domain.GetMovie
import ru.kinoatlas.domain.Movie

data class DetailState(
    val id: Int? = null,
    val movie: Movie? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
)

class DetailViewModel(private val getMovie: GetMovie) : ViewModel() {
    private val current = MutableStateFlow(DetailState())
    val state = current.asStateFlow()
    private var request: Job? = null

    fun open(id: Int) {
        if (current.value.id == id && !current.value.failed) return
        request?.cancel()
        current.value = DetailState(id = id, loading = true)
        request = viewModelScope.launch {
            getMovie(id)
                .catch { current.update { it.copy(loading = false, failed = true) } }
                .collect { movie -> current.value = DetailState(id, movie) }
        }
    }
}
