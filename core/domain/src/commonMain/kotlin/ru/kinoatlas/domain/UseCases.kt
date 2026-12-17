package ru.kinoatlas.domain

class GetMovies(private val repository: MovieRepository) {
    operator fun invoke(page: Int) = repository.catalog(page)
}

class GetMovie(private val repository: MovieRepository) {
    operator fun invoke(id: Int) = repository.details(id)
}

class GetFavoriteIds(private val repository: MovieRepository) {
    operator fun invoke() = repository.favoriteIds()
}

class GetFavorites(private val repository: MovieRepository) {
    operator fun invoke(limit: Int, offset: Int) = repository.favorites(limit, offset)
}

class SetFavorite(private val repository: MovieRepository) {
    suspend operator fun invoke(id: Int, value: Boolean) = repository.setFavorite(id, value)
}
