package ru.kinoatlas.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.ui.resources.*
import kotlin.math.roundToInt

@Composable
fun MovieGrid(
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
    favoritesOnly: Boolean = false,
) {
    val requestNext by rememberUpdatedState(onNext)
    // Header occupies index 0. Request the next page once when the last three cards appear.
    LaunchedEffect(gridState, movies.size, loading, failed, canLoadMore) {
        if (movies.isNotEmpty() && canLoadMore && !loading && !failed) {
            snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
                .first { index -> index >= (movies.size - 2).coerceAtLeast(1) }
            requestNext()
        }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        val inset = if (wide) 28.dp else 16.dp
        val columns = when {
            maxWidth < 296.dp -> GridCells.Fixed(1)
            maxWidth < 480.dp -> GridCells.Fixed(2)
            else -> GridCells.Adaptive(if (wide) 168.dp else 138.dp)
        }
        LazyVerticalGrid(
            columns = columns,
            state = gridState,
            contentPadding = PaddingValues(start = inset, end = inset, top = 14.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(if (wide) 20.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (wide) 24.dp else 20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "title", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(if (favoritesOnly) Res.string.atlas_favorites else Res.string.atlas_catalog),
                    modifier = Modifier.semantics { heading() },
                    style = if (wide) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(movies, key = { it.id }) { movie ->
                MovieCard(
                    movie = movie,
                    favorite = movie.id in favoriteIds,
                    active = selectedId == movie.id,
                    onOpen = { onOpen(movie.id) },
                    onFavorite = onFavorite?.let { toggle -> { toggle(movie.id) } },
                )
            }
            if (loading || failed || movies.isEmpty()) {
                item(key = "status", span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = if (movies.isEmpty()) 48.dp else 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            loading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                            failed -> RetryPanel(onRetry)
                            favoritesOnly -> EmptyFavorites()
                            else -> Text(stringResource(Res.string.atlas_empty_catalog))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieCard(
    movie: Movie,
    favorite: Boolean,
    active: Boolean,
    onOpen: () -> Unit,
    onFavorite: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
            .testTag("movie_${movie.id}")
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { selected = active },
    ) {
        val highlight = if (active) Modifier.border(3.dp, colors.primary, PosterShape) else Modifier
        Box(Modifier.fillMaxWidth().then(highlight)) {
            MoviePoster(movie, Modifier.fillMaxWidth())
            movie.rating?.let { RatingBadge(it, Modifier.align(Alignment.TopStart).padding(10.dp)) }
            if (onFavorite != null) {
                IconButton(
                    onClick = onFavorite,
                    modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).size(48.dp)
                        .testTag("save_${movie.id}").semantics { selected = favorite },
                ) {
                    Box(
                        modifier = Modifier.size(34.dp).background(
                            color = if (favorite) colors.primary else Color(0xD415161B),
                            shape = CircleShape,
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        AtlasIcon(
                            icon = if (favorite) AtlasSymbol.Saved else AtlasSymbol.Bookmark,
                            modifier = Modifier.size(20.dp),
                            tint = if (favorite) colors.onPrimary else Color.White,
                            description = stringResource(if (favorite) Res.string.atlas_remove else Res.string.atlas_save),
                        )
                    }
                }
            }
        }
        Text(
            text = movie.title,
            modifier = Modifier.padding(top = 9.dp),
            color = if (active) colors.primary else colors.onBackground,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val genre = movie.genres.substringBefore(',').trim().ifBlank { null }
        val metadata = listOfNotNull(movie.year?.toString(), genre).joinToString("  ·  ")
        if (metadata.isNotEmpty()) {
            Text(
                text = metadata,
                modifier = Modifier.padding(top = 3.dp),
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    val value = ((rating * 10).roundToInt() / 10.0).toString()
    val spoken = stringResource(Res.string.atlas_rating, value)
    Row(
        modifier = modifier
            .background(Color(0xE3121317), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clearAndSetSemantics { contentDescription = spoken },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AtlasIcon(AtlasSymbol.Star, Modifier.size(14.dp), tint = Color(0xFFC0F36B))
        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun RetryPanel(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            stringResource(Res.string.atlas_error),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.atlas_offline_error),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        OutlinedButton(onClick = onRetry) {
            AtlasIcon(AtlasSymbol.Refresh, Modifier.size(18.dp))
            Text(stringResource(Res.string.atlas_retry), Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun EmptyFavorites() {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(68.dp).background(colors.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            AtlasIcon(AtlasSymbol.Bookmark, Modifier.size(32.dp), tint = colors.onPrimaryContainer)
        }
        Text(
            stringResource(Res.string.atlas_empty_favorites),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.atlas_favorites_hint),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}
