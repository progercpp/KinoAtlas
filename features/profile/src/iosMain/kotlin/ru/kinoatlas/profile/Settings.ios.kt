package ru.kinoatlas.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
actual fun rememberSettings(): ProfileSettings = remember {
    val prefs = NSUserDefaults.standardUserDefaults
    object : ProfileSettings {
        override fun read() = ProfileState(
            language = prefs.stringForKey("profile.language") ?: "ru",
            dark = prefs.objectForKey("profile.dark") == null || prefs.boolForKey("profile.dark"),
        )

        override fun write(value: ProfileState) {
            prefs.setObject(value.language, forKey = "profile.language")
            prefs.setBool(value.dark, forKey = "profile.dark")
        }
    }
}
