package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import ru.kinoatlas.db.MovieDatabase
import ru.kinoatlas.db.openDatabase

private val database by lazy { openDatabase() }

@Composable
internal actual fun appDatabase(): MovieDatabase = database
