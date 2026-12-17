package ru.kinoatlas.detail

import androidx.lifecycle.ViewModel
import ru.kinoatlas.domain.GetMovie

class DetailViewModel(private val movie: GetMovie) : ViewModel() {
    fun load(id: Int) = movie(id)
}
