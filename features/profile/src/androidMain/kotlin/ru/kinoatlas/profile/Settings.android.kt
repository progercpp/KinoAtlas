package ru.kinoatlas.profile

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberSettings(): ProfileSettings {
    val app = LocalContext.current.applicationContext
    return remember(app) {
        val prefs = app.getSharedPreferences("kinoatlas_profile", Context.MODE_PRIVATE)
        object : ProfileSettings {
            override fun read() = ProfileState(
                language = prefs.getString("language", "ru") ?: "ru",
                dark = prefs.getBoolean("dark", true),
            )

            override fun write(value: ProfileState) {
                prefs.edit().putString("language", value.language).putBoolean("dark", value.dark).apply()
            }
        }
    }
}
