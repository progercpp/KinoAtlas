package ru.kinoatlas.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration
import ru.kinoatlas.detail.*
import ru.kinoatlas.favorites.*
import ru.kinoatlas.main.*
import ru.kinoatlas.network.demoMode
import ru.kinoatlas.ui.*

@Composable
fun App() {
    val database = appDatabase()
    KoinApplication(configuration = koinConfiguration { modules(appModules(database)) }) {
        AtlasTheme(dark = true) {
            Surface(color = MaterialTheme.colorScheme.background) {
                Library()
            }
        }
    }
}

@Composable
private fun Library(
    catalog: CatalogViewModel = koinViewModel(),
    detail: DetailViewModel = koinViewModel(),
    favorites: FavoritesViewModel = koinViewModel(),
) {
    val list by catalog.state.collectAsState()
    val film by detail.state.collectAsState()
    val saved by favorites.state.collectAsState()
    var selected by remember { mutableStateOf<Int?>(null) }
    var showSaved by remember { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    val favoritesGrid = rememberLazyGridState()
    val open: (Int) -> Unit = { id -> detail.open(id); selected = id }

    LaunchedEffect(Unit) {
        catalog.load()
        favorites.observe()
    }
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AtlasIcon(AtlasSymbol.Mark, tint = MaterialTheme.colorScheme.primary)
            Text("Киноатлас", style = MaterialTheme.typography.titleLarge)
            if (demoMode) Text("Демо", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = { selected = null; showSaved = !showSaved }) {
                Text(if (showSaved) "Каталог" else "Избранное")
            }
        }
        if (saved.writeFailed) {
            TextButton(onClick = favorites::clearError) { Text("Не удалось изменить избранное · Закрыть") }
        }
        val id = selected
        when {
            id != null -> DetailScreen(
                film.movie, id in saved.ids, film.loading, film.failed,
                { detail.open(id) }, { selected = null }, { favorites.toggle(id) }
            )
            showSaved -> FavoritesScreen(
                saved, favoritesGrid, open, favorites::toggle, favorites::observe, favorites::loadNextPage
            )
            else -> CatalogScreen(
                list.movies, saved.ids, list.loading, list.failed, list.hasNext,
                catalog::loadNextPage, catalog::loadNextPage, open, favorites::toggle, gridState = grid
            )
        }
    }
}
