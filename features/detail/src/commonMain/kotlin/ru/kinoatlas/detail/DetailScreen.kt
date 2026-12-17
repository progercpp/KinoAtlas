package ru.kinoatlas.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import ru.kinoatlas.domain.Movie
import ru.kinoatlas.ui.AtlasIcon
import ru.kinoatlas.ui.AtlasSymbol
import ru.kinoatlas.ui.MoviePoster
import ru.kinoatlas.ui.RatingBadge
import ru.kinoatlas.ui.RetryPanel
import ru.kinoatlas.ui.resources.*

@Composable
fun DetailScreen(
    movie: Movie?,
    favorite: Boolean,
    loading: Boolean,
    failed: Boolean,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onFavorite: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier.fillMaxSize().background(colors.background)) {
        val wide = maxWidth >= 600.dp
        val compactPosterWidth = (maxWidth * 0.5f).coerceAtMost(184.dp)
        val inset = if (wide) 28.dp else 20.dp
        if (movie == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when {
                    loading -> CircularProgressIndicator()
                    failed -> RetryPanel(onRetry)
                    else -> Text(
                        stringResource(Res.string.atlas_select_movie),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        } else key(movie.id) {
            val tint = Brush.verticalGradient(listOf(colors.surfaceVariant, colors.background))
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (wide) {
                    Box(
                        Modifier.fillMaxWidth().background(tint).padding(start = inset, end = inset, top = 70.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Row(
                            Modifier.widthIn(max = 780.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                        ) {
                            MoviePoster(movie, Modifier.width(206.dp).shadow(10.dp, RoundedCornerShape(14.dp)))
                            MovieSummary(movie, favorite, onFavorite, Modifier.weight(1f))
                        }
                    }
                } else {
                    Box(
                        Modifier.fillMaxWidth().background(tint).padding(top = 24.dp, bottom = 22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MoviePoster(
                            movie,
                            Modifier.width(compactPosterWidth)
                                .shadow(10.dp, RoundedCornerShape(14.dp)),
                        )
                    }
                    MovieSummary(movie, favorite, onFavorite, Modifier.fillMaxWidth().padding(horizontal = inset))
                }
                Column(
                    Modifier.padding(horizontal = inset, vertical = 24.dp)
                        .widthIn(max = 780.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (movie.description.isNotBlank()) {
                        Text(
                            stringResource(Res.string.atlas_about),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onBackground,
                        )
                        Text(
                            movie.description.trim(),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onBackground,
                        )
                    }
                    if (failed) RetryPanel(onRetry)
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
        if (movie != null || failed || loading) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back").align(Alignment.TopStart).padding(start = inset - 4.dp, top = 10.dp)
                    .size(48.dp).background(Color(0xDB18191C), CircleShape),
            ) {
                AtlasIcon(
                    AtlasSymbol.Back,
                    tint = Color.White,
                    description = stringResource(Res.string.atlas_back),
                )
            }
        }
    }
}

@Composable
private fun MovieSummary(
    movie: Movie,
    favorite: Boolean,
    onFavorite: (() -> Unit)?,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = movie.title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        if (movie.originalTitle.isNotBlank() && movie.originalTitle != movie.title) {
            Text(movie.originalTitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        val minutes = movie.minutes?.takeIf { it > 0 }?.let { stringResource(Res.string.atlas_minutes, it) }
        val dateAndLength = listOfNotNull(movie.year?.toString(), minutes).joinToString("   ·   ")
        if (movie.rating != null || dateAndLength.isNotBlank()) {
            Row(
                Modifier.padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                movie.rating?.let { RatingBadge(it) }
                if (dateAndLength.isNotBlank()) {
                    Text(dateAndLength, style = MaterialTheme.typography.titleSmall, color = colors.onBackground)
                }
            }
        }
        val origin = listOf(movie.countries, movie.genres).filter { it.isNotBlank() }.joinToString("  ·  ")
        if (origin.isNotBlank()) {
            Text(origin, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        if (onFavorite != null) {
            val button = Modifier.testTag("detail_save").semantics { selected = favorite }
                .padding(top = 8.dp).fillMaxWidth().heightIn(min = 50.dp)
            if (favorite) {
                OutlinedButton(onClick = onFavorite, modifier = button) {
                    AtlasIcon(
                        AtlasSymbol.Saved,
                        Modifier.size(20.dp),
                        description = stringResource(Res.string.atlas_remove),
                    )
                    Text(stringResource(Res.string.atlas_saved), Modifier.padding(start = 8.dp))
                }
            } else {
                Button(onClick = onFavorite, modifier = button) {
                    AtlasIcon(AtlasSymbol.Bookmark, Modifier.size(20.dp))
                    Text(stringResource(Res.string.atlas_save), Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}
