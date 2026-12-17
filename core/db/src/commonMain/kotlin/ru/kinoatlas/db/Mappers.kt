package ru.kinoatlas.db

import ru.kinoatlas.domain.Movie

internal fun FilmEntity.toDomain() = Movie(
    id = kinopoiskId,
    title = title,
    originalTitle = originalTitle,
    year = year,
    rating = rating,
    genres = genres,
    countries = countries,
    description = description,
    poster = poster,
    minutes = minutes,
)

internal fun Movie.toEntity(old: FilmEntity?, details: Boolean): FilmEntity {
    // Полный синопсис из карточки важнее короткой аннотации из списка.
    val previousDescription = old?.description.orEmpty()
    return FilmEntity(
        kinopoiskId = id,
        title = title.ifBlank { old?.title.orEmpty() },
        originalTitle = originalTitle.ifBlank { old?.originalTitle.orEmpty() },
        year = year ?: old?.year,
        rating = rating ?: old?.rating,
        genres = genres.ifBlank { old?.genres.orEmpty() },
        countries = countries.ifBlank { old?.countries.orEmpty() },
        description = if (details) description.ifBlank { previousDescription }
                      else previousDescription.ifBlank { description },
        poster = poster.ifBlank { old?.poster.orEmpty() },
        minutes = minutes ?: old?.minutes,
        favorite = old?.favorite ?: false,
        favoriteOrder = old?.favoriteOrder ?: 0,
    )
}
