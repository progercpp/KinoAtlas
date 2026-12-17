package ru.kinoatlas.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

// A static local invalidates the whole subtree without resetting navigation or scroll state.
private val LocalLanguageTag = staticCompositionLocalOf { "" }

@Composable
fun WithLanguage(language: String, content: @Composable () -> Unit) {
    val tag = language.replace('_', '-')
    PlatformLanguage(tag) {
        CompositionLocalProvider(LocalLanguageTag provides tag, content = content)
    }
}

@Composable
internal expect fun PlatformLanguage(tag: String, content: @Composable () -> Unit)
