package ru.kinoatlas.shared

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        if (!inDetails) Header(demoMode)
        if (saved.writeFailed) {
            TextButton(onClick = favorites::clearError) { Text(stringResource(Res.string.write_error)) }
        }
        NavDisplay(
            backStack = stack,
            onBack = nav::back,
            modifier = Modifier.weight(1f),
            entryProvider = entryProvider {
                entry<Catalog> {
                    CatalogScreen(
                        list.movies, saved.ids, list.loading, list.failed, list.hasNext,
                        catalog::loadNextPage, catalog::loadNextPage, nav::open, favorites::toggle,
                        gridState = grid,
                    )
                }
                entry<Favorites> {
                    FavoritesScreen(
                        saved, favoritesGrid, nav::open, favorites::toggle,
                        favorites::observe, favorites::loadNextPage,
                    )
                }
                entry<Profile> {
                    ProfileScreen(preferences, profile::setLanguage, profile::setDark, demoMode)
                }
                entry<Details> { route ->
                    val id = route.movieId
                    LaunchedEffect(id) { detail.open(id) }
                    val state = film.takeIf { it.id == id } ?: DetailState(id, loading = true)
                    DetailScreen(
                        state.movie, id in saved.ids, state.loading, state.failed,
                        { detail.open(id) }, nav::back, { favorites.toggle(id) },
                    )
                }
            },
        )
        if (!inDetails) Sections(nav.section, nav::select)
    }
}
