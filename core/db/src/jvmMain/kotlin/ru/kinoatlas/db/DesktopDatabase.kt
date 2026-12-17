package ru.kinoatlas.db

import androidx.room.Room
import java.io.File

fun openDatabase(): MovieDatabase {
    val directory = File(System.getProperty("user.home"), ".kinoatlas")
    check(directory.isDirectory || directory.mkdirs()) { "Cannot create ${directory.absolutePath}" }
    return openDatabaseFile(File(directory, DATABASE_NAME))
}

internal fun openDatabaseFile(file: File): MovieDatabase =
    Room.databaseBuilder<MovieDatabase>(name = file.absolutePath).buildMovieDatabase()
