package com.hqp.evently.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.hqp.evently.ui.theme.CategoryStyle
import com.hqp.evently.ui.theme.PosterPattern
import com.hqp.evently.ui.theme.categoryStyle
import kotlin.math.ceil
import kotlin.math.hypot

private const val SHADE_ALPHA = 0.22f
private const val POSTER_CELLS = 3.4f

/**
 * Artwork drawn from the event category, so events look distinct without needing image files.
 * [seed] (the event id) varies the composition. Use [quiet] when text sits on top:
 * only tones darker than the base are drawn, which keeps white text readable.
 */
@Composable
fun EventPoster(category: String, seed: Long, modifier: Modifier = Modifier, quiet: Boolean = false) {
    val style = categoryStyle(category)
    Canvas(modifier.clipToBounds()) {
        drawRect(style.base)
        val variant = (seed % 4).toInt()
        when (style.pattern) {
            PosterPattern.DOTS -> dots(style, variant, quiet)
            PosterPattern.TILES -> tiles(style, variant, quiet)
            PosterPattern.WAVES -> waves(style, variant, quiet)
            PosterPattern.LANES -> lanes(style, variant, quiet)
            PosterPattern.FRAMES -> frames(style, variant, quiet)
            PosterPattern.PLATES -> plates(style, variant, quiet)
        }
    }
}

private fun shade() = Color.Black.copy(alpha = SHADE_ALPHA)

private fun CategoryStyle.highlight(quiet: Boolean): Color = if (quiet) shade() else accent

/** Conference: an audience of dots growing toward the stage. */
private fun DrawScope.dots(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val step = size.minDimension / 5.5f
    val columns = ceil(size.width / step).toInt()
    val rows = ceil(size.height / step).toInt()
    for (row in 0..rows) {
        for (column in 0..columns) {
            val progress = (row + column).toFloat() / (rows + columns)
            val isLit = (row * 3 + column + variant) % 7 == 0
            drawCircle(
                color = if (isLit) style.highlight(quiet) else shade(),
                radius = step * (0.14f + 0.30f * progress),
                center = Offset((column + 0.5f) * step, (row + 0.5f) * step)
            )
        }
    }
}

/** Workshop: half-square tiles, like a zellige panel being assembled. */
private fun DrawScope.tiles(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val step = size.minDimension / POSTER_CELLS
    val columns = ceil(size.width / step).toInt()
    val rows = ceil(size.height / step).toInt()
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            val turn = (row * 5 + column * 3 + variant) % 4
            val isLit = (row + column * 2 + variant) % 4 == 0
            val origin = Offset(column * step, row * step)
            rotate(turn * 90f, pivot = origin + Offset(step / 2, step / 2)) {
                val triangle = Path().apply {
                    moveTo(origin.x, origin.y)
                    lineTo(origin.x + step, origin.y)
                    lineTo(origin.x, origin.y + step)
                    close()
                }
                drawPath(triangle, if (isLit) style.highlight(quiet) else shade())
            }
        }
    }
}

/** Concert: sound waves leaving a speaker placed in one corner. */
private fun DrawScope.waves(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val source = Offset(
        x = if (variant % 2 == 0) size.width * 0.82f else size.width * 0.18f,
        y = if (variant < 2) size.height * 0.95f else size.height * 0.1f
    )
    val step = size.minDimension / 6f
    val rings = ceil(hypot(size.width, size.height) / step).toInt()
    for (ring in rings downTo 1) {
        drawCircle(
            color = if (ring % 3 == 1) style.highlight(quiet) else shade(),
            radius = ring * step,
            center = source,
            style = Stroke(width = step * 0.34f)
        )
    }
    drawCircle(style.highlight(quiet), radius = step * 0.45f, center = source)
}

/** Sport: the curved lanes of a running track. */
private fun DrawScope.lanes(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val lane = size.minDimension / 5f
    val center = Offset(size.width * (0.05f + 0.12f * variant), size.height * 1.15f)
    val lanes = ceil(hypot(size.width, size.height * 1.2f) / lane).toInt() + 1
    for (index in 1..lanes) {
        val isLit = index % 4 == 3
        drawOval(
            color = if (isLit) style.highlight(quiet) else shade(),
            topLeft = Offset(center.x - index * lane * 1.25f, center.y - index * lane),
            size = Size(index * lane * 2.5f, index * lane * 2f),
            style = Stroke(width = if (isLit) lane * 0.42f else lane * 0.12f)
        )
    }
}

/** Exhibition: frames hung on a wall. */
private fun DrawScope.frames(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val unit = size.minDimension / 4f
    val columns = ceil(size.width / (unit * 1.7f)).toInt()
    val rows = ceil(size.height / (unit * 1.9f)).toInt()
    for (row in 0..rows) {
        for (column in 0..columns) {
            val isTall = (row + column + variant) % 2 == 0
            val frame = if (isTall) Size(unit, unit * 1.5f) else Size(unit * 1.35f, unit)
            val origin = Offset(unit * (0.3f + column * 1.7f), unit * (0.3f + row * 1.9f))
            val isLit = (row * 2 + column + variant) % 3 == 0
            drawRect(if (isLit) style.highlight(quiet) else shade(), origin, frame)
            val inset = unit * 0.2f
            drawRect(
                color = style.base,
                topLeft = origin + Offset(inset, inset),
                size = Size(frame.width - inset * 2, frame.height - inset * 2)
            )
        }
    }
}

/** Gastronomy: a table laid with plates. */
private fun DrawScope.plates(style: CategoryStyle, variant: Int, quiet: Boolean) {
    val step = size.minDimension / 2.2f
    val columns = ceil(size.width / step).toInt()
    val rows = ceil(size.height / step).toInt()
    for (row in 0..rows) {
        for (column in 0..columns) {
            val shift = if (row % 2 == 0) 0f else step / 2
            val center = Offset(column * step + shift, (row + 0.4f) * step)
            val isLit = (row * 2 + column + variant) % 3 == 0
            drawCircle(shade(), radius = step * 0.44f, center = center)
            drawCircle(if (isLit) style.highlight(quiet) else style.base, radius = step * 0.34f, center = center)
            drawCircle(shade(), radius = step * 0.18f, center = center)
        }
    }
}
