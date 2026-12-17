package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import java.util.Locale

@Composable
internal actual fun PlatformLanguage(tag: String, content: @Composable () -> Unit) {
    val original = remember { Locale.getDefault() }
    val locale = remember(tag) { Locale.forLanguageTag(tag) }
    if (Locale.getDefault() != locale) Locale.setDefault(locale)
    DisposableEffect(Unit) {
        onDispose { Locale.setDefault(original) }
    }
    content()
}
