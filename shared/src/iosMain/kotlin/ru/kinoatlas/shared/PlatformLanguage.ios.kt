package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun PlatformLanguage(tag: String, content: @Composable () -> Unit) {
    // NSLocale.preferredLanguages consults the app's AppleLanguages preference.
    val defaults = NSUserDefaults.standardUserDefaults
    if (defaults.stringArrayForKey("AppleLanguages")?.firstOrNull() != tag) {
        defaults.setObject(listOf(tag), forKey = "AppleLanguages")
    }
    content()
}
