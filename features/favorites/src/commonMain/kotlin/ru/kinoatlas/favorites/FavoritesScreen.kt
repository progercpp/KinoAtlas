package ru.kinoatlas.favorites

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.kinoatlas.ui.MovieGrid

@Composable
fun FavoritesScreen(
    state: FavoritesState,
    grid: LazyGridState,
    onOpen: (Int) -> Unit,
    onFavorite: (Int) -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    selectedId: Int? = null,
) {
    MovieGrid(
        movies = state.movies, favoriteIds = state.ids, loading = state.loading,
        failed = state.failed, canLoadMore = state.hasNext, onNext = onNext, onRetry = onRetry,
        onOpen = onOpen, onFavorite = onFavorite, modifier = modifier,
        selectedId = selectedId, gridState = grid, favoritesOnly = true,
    )
}
