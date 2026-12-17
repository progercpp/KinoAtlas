package ru.kinoatlas.network

import kotlinx.serialization.Serializable
import ru.kinoatlas.domain.Movie

@Serializable
internal data class CollectionDto(
    val totalPages: Int,
    val items: List<MovieDto>,
)

// Подборка и карточка используют одни имена полей. В подборке может не быть описания и длины.
@Serializable
internal data class MovieDto(
    val kinopoiskId: Int,
    val nameRu: String? = null,
    val nameOriginal: String? = null,
    val nameEn: String? = null,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val genres: List<GenreDto> = emptyList(),
    val countries: List<CountryDto> = emptyList(),
    val description: String? = null,
    val shortDescription: String? = null,
    val posterUrl: String? = null,
    val posterUrlPreview: String? = null,
    val filmLength: Int? = null,
) {
    fun toMovie(): Movie {
        val original = nameOriginal.clean().ifEmpty { nameEn.clean() }
        val title = nameRu.clean().ifEmpty { original }.ifEmpty { "Фильм №$kinopoiskId" }
        val poster = posterUrl.clean().ifEmpty { posterUrlPreview.clean() }
        return Movie(
            id = kinopoiskId,
            title = title,
            originalTitle = original.takeUnless { it.equals(title, ignoreCase = true) }.orEmpty(),
            year = year,
            rating = ratingKinopoisk,
            genres = genres.joinToString { it.genre },
            countries = countries.joinToString { it.country },
            description = description.clean().ifEmpty { shortDescription.clean() },
            poster = poster.replaceFirst("http://", "https://"),
            minutes = filmLength,
        )
    }
}

@Serializable
internal data class GenreDto(val genre: String)

@Serializable
internal data class CountryDto(val country: String)

private fun String?.clean() = this?.trim().orEmpty()
