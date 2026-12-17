package ru.kinoatlas.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration
import ru.kinoatlas.detail.*
import ru.kinoatlas.favorites.*
import ru.kinoatlas.main.*
import ru.kinoatlas.network.demoMode
import ru.kinoatlas.ui.AtlasTheme
import ru.kinoatlas.profile.*
import ru.kinoatlas.ui.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun App() {
    val database = appDatabase()
    val settings = rememberSettings()
    KoinApplication(configuration = koinConfiguration {
        modules(appModules(database) + profileModule(settings))
    }) {
        val profile = koinViewModel<ProfileViewModel>()
        val preferences by profile.state.collectAsState()
        WithLanguage(preferences.language) {
            AtlasTheme(dark = preferences.dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Library(profile, preferences)
                }
            }
        }
    }
}

@Composable
private fun Library(
    profile: ProfileViewModel,
    preferences: ProfileState,
    catalog: CatalogViewModel = koinViewModel(),
    detail: DetailViewModel = koinViewModel(),
    favorites: FavoritesViewModel = koinViewModel(),
) {
    val stack = rememberRoutes()
    val nav = remember(stack) { Navigator(stack) }
    val list by catalog.state.collectAsState()
    val film by detail.state.collectAsState()
    val saved by favorites.state.collectAsState()
    val grid = rememberLazyGridState()
    val favoritesGrid = rememberLazyGridState()
    val inDetails = stack.last() is Details

    LaunchedEffect(Unit) {
        catalog.load()
        favorites.observe()
    }
    val movies: @Composable (Boolean, Int?) -> Unit = { inFavorites, selectedId ->
        if (inFavorites) {
            FavoritesScreen(
                saved, favoritesGrid, nav::open, favorites::toggle,
                favorites::observe, favorites::loadNextPage, selectedId = selectedId,
            )
        } else {
            CatalogScreen(
                list.movies, saved.ids, list.loading, list.failed, list.hasNext,
                catalog::loadNextPage, catalog::loadNextPage, nav::open, favorites::toggle,
                gridState = grid, selectedId = selectedId,
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val expanded = maxWidth >= 840.dp
        val paneWidth = (maxWidth * 0.44f).coerceAtMost(540.dp)
        Column(Modifier.fillMaxSize()) {
            if (expanded || !inDetails) Header(demoMode, expanded, nav)
            if (saved.writeFailed) {
                TextButton(onClick = favorites::clearError) { Text(stringResource(Res.string.write_error)) }
            }
            NavDisplay(
                backStack = stack,
                onBack = nav::back,
                modifier = Modifier.weight(1f),
                entryProvider = entryProvider {
                    entry<Catalog> { movies(false, null) }
                    entry<Favorites> { movies(true, null) }
                    entry<Profile> {
                        ProfileScreen(preferences, profile::setLanguage, profile::setDark, demoMode)
                    }
                    entry<Details> { route ->
                        val id = route.movieId
                        LaunchedEffect(id) { detail.open(id) }
                        val state = film.takeIf { it.id == id } ?: DetailState(id, loading = true)
                        Row(Modifier.fillMaxSize()) {
                            if (expanded) {
                                Box(Modifier.weight(1f).testTag("list_pane")) {
                                    movies(nav.section == Favorites, id)
                                }
                                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            DetailScreen(
                                state.movie, id in saved.ids, state.loading, state.failed,
                                { detail.open(id) }, nav::back, { favorites.toggle(id) },
                                modifier = if (expanded) Modifier.width(paneWidth).fillMaxHeight() else Modifier.fillMaxSize(),
                            )
                        }
                    }
                },
            )
            if (!expanded && !inDetails) BottomTabs(nav)
        }
    }
}
