package ru.kinoatlas.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ru.kinoatlas.shared.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Киноатлас",
        state = rememberWindowState(width = 1160.dp, height = 800.dp)
    ) { App() }
}
