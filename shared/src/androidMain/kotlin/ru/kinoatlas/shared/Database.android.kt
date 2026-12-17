package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import ru.kinoatlas.db.MovieDatabase
import ru.kinoatlas.db.openDatabase

private var instance: MovieDatabase? = null

@Composable
internal actual fun appDatabase(): MovieDatabase {
    val context = LocalContext.current.applicationContext
    return instance ?: openDatabase(context).also { instance = it }
}
