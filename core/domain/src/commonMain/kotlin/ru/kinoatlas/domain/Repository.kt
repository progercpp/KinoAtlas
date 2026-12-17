package ru.kinoatlas.domain

import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun catalog(page: Int): Flow<MoviePage>
    fun details(id: Int): Flow<Movie>
    fun favoriteIds(): Flow<Set<Int>>
    fun favorites(limit: Int, offset: Int): Flow<List<Movie>>
    suspend fun setFavorite(id: Int, value: Boolean)
}
