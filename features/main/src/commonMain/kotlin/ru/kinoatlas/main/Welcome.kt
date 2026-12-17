package ru.kinoatlas.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun Welcome(platform: String) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFC0F36B))) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF101114)) {
            Column(Modifier.safeContentPadding(), Arrangement.Center, Alignment.CenterHorizontally) {
                Text("Киноатлас", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text("Каталог фильмов  ·  $platform", color = Color(0xFFE3E5ED))
            }
        }
    }
}
