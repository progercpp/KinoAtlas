package ru.kinoatlas.db

import android.content.Context
import androidx.room.Room

fun openDatabase(context: Context): MovieDatabase {
    val app = context.applicationContext
    val file = app.getDatabasePath(DATABASE_NAME)
    return Room.databaseBuilder<MovieDatabase>(app, file.absolutePath).buildMovieDatabase()
}
