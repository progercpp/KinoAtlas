package ru.kinoatlas.main

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.ui.MovieGrid

@Composable
fun CatalogScreen(
    movies: List<Movie>,
    favoriteIds: Set<Int>,
    loading: Boolean,
    failed: Boolean,
    canLoadMore: Boolean,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onOpen: (Int) -> Unit,
    onFavorite: ((Int) -> Unit)?,
    modifier: Modifier = Modifier,
    selectedId: Int? = null,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    MovieGrid(
        movies = movies,
        favoriteIds = favoriteIds,
        loading = loading,
        failed = failed,
        canLoadMore = canLoadMore,
        onNext = onNext,
        onRetry = onRetry,
        onOpen = onOpen,
        onFavorite = onFavorite,
        modifier = modifier,
        selectedId = selectedId,
        gridState = gridState,
    )
}
