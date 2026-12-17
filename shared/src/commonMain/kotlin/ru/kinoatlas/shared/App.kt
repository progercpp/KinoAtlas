package ru.kinoatlas.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration
import ru.kinoatlas.detail.*
import ru.kinoatlas.favorites.FavoritesViewModel
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.main.*
import ru.kinoatlas.ui.*
import ru.kinoatlas.network.demoMode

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
    var items by remember { mutableStateOf(emptyList<Movie>()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var movie by remember { mutableStateOf<Movie?>(null) }
    var attempt by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    val ids by favorites.ids.collectAsState(emptySet())
    val saved by favorites.movies.collectAsState(emptyList())
    var showSaved by remember { mutableStateOf(false) }
    val toggle: (Int) -> Unit = { favorites.setFavorite(it, it !in ids) }
    LaunchedEffect(selected, attempt) {
        val id = selected
        movie = null
        failed = false
        loading = true
        try {
            if (id != null) detail.load(id).collect { movie = it; loading = false }
            else if (items.isEmpty()) catalog.load().collect { items = it.items; loading = false }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        } finally {
            loading = false
        }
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
        if (selected == null && showSaved) {
            MovieGrid(saved, ids, false, false, false, {}, {}, { selected = it }, toggle, favoritesOnly = true)
        } else if (selected == null) {
            CatalogScreen(items, ids, loading, failed, false, {}, { attempt++ },
                { selected = it }, toggle, gridState = grid)
        } else {
            DetailScreen(movie, selected in ids, loading, failed, { attempt++ }, { selected = null },
                { movie?.id?.let(toggle) })
        }
    }
}
