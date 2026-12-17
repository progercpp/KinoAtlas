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
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.main.*
import ru.kinoatlas.ui.*
import ru.kinoatlas.network.demoMode

@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration { modules(appModules) }) {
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
) {
    var items by remember { mutableStateOf(emptyList<Movie>()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var movie by remember { mutableStateOf<Movie?>(null) }
    var attempt by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    val grid = rememberLazyGridState()
    LaunchedEffect(selected, attempt) {
        val id = selected
        movie = null
        failed = false
        loading = true
        try {
            if (id != null) movie = detail.load(id)
            else if (items.isEmpty()) items = catalog.load().items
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
        }
        if (selected == null) {
            CatalogScreen(items, emptySet(), loading, failed, false, {}, { attempt++ },
                { selected = it }, null, gridState = grid)
        } else {
            DetailScreen(movie, false, loading, failed, { attempt++ }, { selected = null }, null)
        }
    }
}
