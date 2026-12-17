package ru.kinoatlas.detail

import androidx.lifecycle.ViewModel
import ru.kinoatlas.domain.GetMovie
import ru.kinoatlas.domain.Movie

class DetailViewModel(private val movie: GetMovie) : ViewModel() {
    suspend fun load(id: Int): Movie = movie(id)
}
