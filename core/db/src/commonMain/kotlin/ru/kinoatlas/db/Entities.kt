package ru.kinoatlas.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "films", indices = [Index("favorite", "favoriteOrder")])
internal data class FilmEntity(
    @PrimaryKey val kinopoiskId: Int,
    val title: String,
    val originalTitle: String,
    val year: Int?,
    val rating: Double?,
    val genres: String,
    val countries: String,
    val description: String,
    val poster: String,
    val minutes: Int?,
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false,
    @ColumnInfo(defaultValue = "0") val favoriteOrder: Long = 0,
)

@Entity(tableName = "catalogs")
internal data class Catalog(
    @PrimaryKey val feed: String,
    val totalPages: Int,
)

// Один фильм может занимать разные места в нескольких подборках.
@Entity(
    tableName = "catalog_entries",
    primaryKeys = ["feed", "page", "position"],
    foreignKeys = [
        ForeignKey(Catalog::class, parentColumns = ["feed"], childColumns = ["feed"]),
        ForeignKey(FilmEntity::class, parentColumns = ["kinopoiskId"], childColumns = ["filmId"]),
    ],
    indices = [Index("filmId")],
)
internal data class CatalogEntry(
    val feed: String,
    val page: Int,
    val position: Int,
    val filmId: Int,
)

internal data class CatalogRow(
    @Embedded val film: FilmEntity,
    val totalPages: Int,
)
