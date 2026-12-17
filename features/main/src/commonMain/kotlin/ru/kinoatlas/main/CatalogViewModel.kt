package ru.kinoatlas.main

import androidx.lifecycle.ViewModel
import ru.kinoatlas.domain.GetMovies

class CatalogViewModel(private val movies: GetMovies) : ViewModel() {
    fun load() = movies(1)
}
