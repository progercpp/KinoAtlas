package ru.kinoatlas.main

import androidx.lifecycle.ViewModel
import ru.kinoatlas.domain.GetMovies
import ru.kinoatlas.domain.MoviePage

class CatalogViewModel(private val movies: GetMovies) : ViewModel() {
    suspend fun load(): MoviePage = movies(1)
}
