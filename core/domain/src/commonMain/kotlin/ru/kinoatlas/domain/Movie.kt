package ru.kinoatlas.domain

data class Movie(
    val id: Int,
    val title: String,
    val originalTitle: String = "",
    val year: Int? = null,
    val rating: Double? = null,
    val genres: String = "",
    val countries: String = "",
    val description: String = "",
    val poster: String = "",
    val minutes: Int? = null,
)

data class MoviePage(val items: List<Movie>, val page: Int, val totalPages: Int)

interface MovieSource {
    suspend fun catalog(page: Int): MoviePage
    suspend fun details(id: Int): Movie
}
