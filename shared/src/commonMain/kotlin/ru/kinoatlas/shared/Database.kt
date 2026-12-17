package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import ru.kinoatlas.db.MovieDatabase

@Composable
internal expect fun appDatabase(): MovieDatabase
