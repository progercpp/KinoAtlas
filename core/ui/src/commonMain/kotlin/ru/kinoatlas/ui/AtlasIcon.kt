package ru.kinoatlas.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class AtlasSymbol { Catalog, Bookmark, Saved, Profile, Back, Star, Mark, Close, Refresh }

@Composable
fun AtlasIcon(
    icon: AtlasSymbol,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    description: String? = null,
) {
    val label = if (description == null) Modifier else Modifier.semantics {
        contentDescription = description
    }
    Canvas(modifier.size(24.dp).then(label)) {
        scale(size.minDimension / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (icon) {
                AtlasSymbol.Catalog -> {
                    for (x in listOf(3f, 14f)) for (y in listOf(3f, 14f)) {
                        drawRoundRect(tint, Offset(x, y), Size(7f, 7f), CornerRadius(1.7f), style = stroke)
                    }
                }
                AtlasSymbol.Bookmark, AtlasSymbol.Saved -> {
                    val path = Path().apply {
                        moveTo(5f, 21f)
                        lineTo(5f, 6f)
                        quadraticTo(5f, 3f, 8f, 3f)
                        lineTo(16f, 3f)
                        quadraticTo(19f, 3f, 19f, 6f)
                        lineTo(19f, 21f)
                        lineTo(12f, 16.3f)
                        close()
                    }
                    drawPath(path, tint, style = if (icon == AtlasSymbol.Saved) Fill else stroke)
                }
                AtlasSymbol.Profile -> {
                    drawCircle(tint, 4f, Offset(12f, 7f), style = stroke)
                    drawPath(Path().apply {
                        moveTo(4f, 21f)
                        cubicTo(4f, 12f, 20f, 12f, 20f, 21f)
                    }, tint, style = stroke)
                }
                AtlasSymbol.Back -> {
                    drawPath(Path().apply {
                        moveTo(11f, 5f)
                        lineTo(4f, 12f)
                        lineTo(11f, 19f)
                        moveTo(4f, 12f)
                        lineTo(20f, 12f)
                    }, tint, style = stroke)
                }
                AtlasSymbol.Star -> {
                    drawPath(Path().apply {
                        moveTo(12f, 1f)
                        lineTo(15.3f, 8f)
                        lineTo(23f, 9.1f)
                        lineTo(17.5f, 14.5f)
                        lineTo(18.9f, 22f)
                        lineTo(12f, 18.4f)
                        lineTo(5.1f, 22f)
                        lineTo(6.5f, 14.5f)
                        lineTo(1f, 9.1f)
                        lineTo(8.7f, 8f)
                        close()
                    }, tint)
                }
                AtlasSymbol.Mark -> {
                    // A K built from a projector beam and the edge of a film frame.
                    drawPath(Path().apply {
                        moveTo(1f, 2f)
                        lineTo(7f, 2f)
                        lineTo(7f, 22f)
                        lineTo(1f, 22f)
                        close()
                        moveTo(9f, 12f)
                        lineTo(16f, 2f)
                        lineTo(23f, 2f)
                        lineTo(16f, 12f)
                        lineTo(23f, 22f)
                        lineTo(16f, 22f)
                        close()
                    }, tint)
                }
                AtlasSymbol.Close -> {
                    drawLine(tint, Offset(6f, 6f), Offset(18f, 18f), 2f, StrokeCap.Round)
                    drawLine(tint, Offset(6f, 18f), Offset(18f, 6f), 2f, StrokeCap.Round)
                }
                AtlasSymbol.Refresh -> {
                    drawArc(tint, -42f, 302f, false, Offset(4f, 4f), Size(16f, 16f), style = stroke)
                    drawPath(Path().apply {
                        moveTo(18f, 2.5f)
                        lineTo(18f, 7.5f)
                        lineTo(13f, 7.5f)
                    }, tint, style = stroke)
                }
            }
        }
    }
}
