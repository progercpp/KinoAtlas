package ru.kinoatlas.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import java.util.Properties

@Composable
actual fun rememberSettings(): ProfileSettings = remember {
    val file = File(System.getProperty("user.home"), ".kinoatlas/settings.properties")
    object : ProfileSettings {
        override fun read(): ProfileState {
            val prefs = Properties()
            if (file.isFile) file.inputStream().use { prefs.load(it) }
            return ProfileState(
                language = prefs.getProperty("language", "ru"),
                dark = prefs.getProperty("dark", "true").toBoolean(),
            )
        }

        override fun write(value: ProfileState) {
            val prefs = Properties().apply {
                setProperty("language", value.language)
                setProperty("dark", value.dark.toString())
            }
            file.parentFile.mkdirs()
            file.outputStream().use { prefs.store(it, "KinoAtlas") }
        }
    }
}
