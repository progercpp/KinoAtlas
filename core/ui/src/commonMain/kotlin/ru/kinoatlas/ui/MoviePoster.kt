package ru.kinoatlas.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import ru.kinoatlas.domain.Movie
import kotlin.random.Random

internal val PosterShape = RoundedCornerShape(14.dp)

@Composable
fun MoviePoster(movie: Movie, modifier: Modifier = Modifier) {
    var loaded by remember(movie.poster) { mutableStateOf(false) }
    Box(modifier.aspectRatio(2f / 3f).clip(PosterShape)) {
        if (!loaded) {
            CoverArt(movie)
        }
        if (movie.poster.isNotBlank()) {
            AsyncImage(
                model = movie.poster,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { loaded = true },
                onError = { loaded = false },
            )
        }
    }
}

private data class Palette(val sky: Color, val horizon: Color, val sun: Color, val ink: Color)

private val palettes = listOf(
    Palette(Color(0xFF1F3947), Color(0xFF70BEC9), Color(0xFFF9E6C6), Color(0xFF071624)),
    Palette(Color(0xFF51243B), Color(0xFFFF8670), Color(0xFFFFD18B), Color(0xFF210F28)),
    Palette(Color(0xFF643B78), Color(0xFFEE9B9E), Color(0xFFFFDFB2), Color(0xFF291530)),
    Palette(Color(0xFF903921), Color(0xFFFDAE55), Color(0xFFFFE6A7), Color(0xFF311518)),
    Palette(Color(0xFF172945), Color(0xFF7289B9), Color(0xFFEDEDD8), Color(0xFF080C24)),
    Palette(Color(0xFF332079), Color(0xFFD04B87), Color(0xFFFFBA75), Color(0xFF100B32)),
)

// The demo selection keeps the same illustrated covers offline. Other movies use a stable seed.
@Composable
private fun CoverArt(movie: Movie) {
    val palette = when (movie.id) {
        258687 -> palettes[0]
        370 -> palettes[1]
        683999 -> palettes[2]
        409424 -> palettes[3]
        326 -> palettes[4]
        679486 -> palettes[5]
        else -> palettes[movie.id.mod(palettes.size)]
    }
    val space = movie.id == 258687 || movie.id == 279102
    val city = movie.id == 683999 || movie.id == 447301 || movie.id == 841081
    val randomSeed = movie.id
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(palette.sky, palette.horizon, palette.ink)))
            scale(size.width / 200f, size.height / 300f, pivot = Offset.Zero) {
                val random = Random(randomSeed)
                repeat(48) {
                    val point = Offset(random.nextFloat() * 200f, random.nextFloat() * 128f)
                    drawCircle(palette.sun.copy(alpha = 0.6f), random.nextFloat() * 0.9f, point)
                }
                val center = Offset(65f + random.nextInt(70), 110f)
                drawCircle(palette.sun.copy(alpha = 0.16f), 53f, center)
                drawCircle(palette.sun, 42f, center)
                if (space) {
                    rotate(-18f, center) {
                        drawOval(
                            palette.sun,
                            topLeft = center - Offset(85f, 10f),
                            size = Size(170f, 20f),
                            style = Stroke(2.5f),
                        )
                    }
                }
                if (city || (!space && movie.id % 3 == 0)) {
                    drawSkyline(palette, random)
                } else {
                    drawHills(palette, random)
                }
            }
        }
        Text(
            text = movie.title.uppercase(),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 18.dp),
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.6.sp,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun DrawScope.drawHills(palette: Palette, random: Random) {
    repeat(3) { layer ->
        val horizon = 139f + layer * 24f
        val path = Path().apply {
            moveTo(0f, 300f)
            lineTo(0f, horizon)
            for (step in 1..4) {
                val y = horizon + random.nextInt(-24, 24)
                quadraticTo(step * 50f - 30f, y - 12f, step * 50f, y)
            }
            lineTo(200f, 300f)
            close()
        }
        drawPath(path, palette.ink.copy(alpha = 0.32f + layer * 0.34f))
    }
}

private fun DrawScope.drawSkyline(palette: Palette, random: Random) {
    repeat(2) { layer ->
        var x = 0f
        while (x < 200f) {
            val width = random.nextInt(12, 31).toFloat()
            val top = random.nextInt(95, 155) + 35f * layer
            drawRect(palette.ink.copy(alpha = if (layer == 0) 0.5f else 1f), Offset(x, top), Size(width, 300f - top))
            for (floor in 0..4) {
                if (random.nextBoolean()) {
                    drawRect(palette.sun, Offset(x + 5f, top + 6f + floor * 7f), Size(3f, 3f))
                }
            }
            x += width
        }
    }
}
