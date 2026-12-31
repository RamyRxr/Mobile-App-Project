package com.hqp.evently.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class PosterPattern { DOTS, TILES, WAVES, LANES, FRAMES, PLATES }

/**
 * Visual identity of an event category.
 * [base] keeps at least 4.5:1 contrast with white text; [tint] is the readable variant on dark surfaces.
 */
data class CategoryStyle(
    val base: Color,
    val accent: Color,
    val tint: Color,
    val pattern: PosterPattern
)

private val Conference = CategoryStyle(Color(0xFF1F4E9E), Color(0xFF9CC4FF), Color(0xFFA9C7FF), PosterPattern.DOTS)
private val Workshop = CategoryStyle(Color(0xFF9A5200), Color(0xFFFFC46B), Color(0xFFFFB95C), PosterPattern.TILES)
private val Concert = CategoryStyle(Color(0xFF7A1F4B), Color(0xFFFF9DB8), Color(0xFFFFB0C8), PosterPattern.WAVES)
private val Sport = CategoryStyle(Color(0xFFB8321F), Color(0xFFFFC2A8), Color(0xFFFFB4A3), PosterPattern.LANES)
private val Exhibition = CategoryStyle(Color(0xFF0B6670), Color(0xFF9BE3E6), Color(0xFF86D5DB), PosterPattern.FRAMES)
private val Food = CategoryStyle(Color(0xFF52691A), Color(0xFFDDEB8E), Color(0xFFC3D67B), PosterPattern.PLATES)
private val Fallback = CategoryStyle(Green700, Saffron, Green300, PosterPattern.TILES)

fun categoryStyle(category: String): CategoryStyle = when (category) {
    "Conférence" -> Conference
    "Atelier" -> Workshop
    "Concert" -> Concert
    "Sport" -> Sport
    "Exposition" -> Exhibition
    "Gastronomie" -> Food
    else -> Fallback
}

/** Category colour that stays readable as text on the current surface. */
@Composable
fun CategoryStyle.onSurfaceColor(): Color = if (LocalDarkTheme.current) tint else base
