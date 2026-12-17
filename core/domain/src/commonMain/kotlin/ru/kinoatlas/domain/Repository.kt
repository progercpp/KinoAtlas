package ru.kinoatlas.domain

class MovieRepository(private val source: MovieSource) {
    suspend fun catalog(page: Int) = source.catalog(page)
    suspend fun details(id: Int) = source.details(id)
}

class GetMovies(private val repository: MovieRepository) {
    suspend operator fun invoke(page: Int) = repository.catalog(page)
}

class GetMovie(private val repository: MovieRepository) {
    suspend operator fun invoke(id: Int) = repository.details(id)
}
