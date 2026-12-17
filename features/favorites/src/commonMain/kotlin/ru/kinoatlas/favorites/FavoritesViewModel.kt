package ru.kinoatlas.favorites

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.kinoatlas.domain.Movie

class FavoritesViewModel : ViewModel() {
    private val movies = MutableStateFlow(emptyList<Movie>())
    val state = movies.asStateFlow()
}
