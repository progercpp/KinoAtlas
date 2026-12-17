package ru.kinoatlas.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.dp
import javax.imageio.ImageIO
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import ru.kinoatlas.shared.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Киноатлас",
        icon = remember {
            val stream = object {}.javaClass.getResourceAsStream("/kinoatlas.png")
            stream?.use { BitmapPainter(ImageIO.read(it).toComposeImageBitmap()) }
        },
        state = rememberWindowState(width = 1160.dp, height = 800.dp)
    ) { App() }
}
