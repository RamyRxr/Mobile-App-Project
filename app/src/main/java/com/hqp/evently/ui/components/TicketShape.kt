package com.hqp.evently.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Which piece of a torn ticket a surface is; the notches sit on the side facing the other piece. */
enum class TicketPart { START, END, TOP, BOTTOM }

/** Rounded on the outside, with a punched notch on both corners of the perforated side. */
class TicketShape(
    private val part: TicketPart,
    private val corner: Dp = 14.dp,
    private val notch: Dp = 8.dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { notch.toPx() }
        val round = CornerRadius(with(density) { corner.toPx() })
        val none = CornerRadius.Zero
        val isLtr = layoutDirection == LayoutDirection.Ltr
        val notchLeft = if (isLtr) part == TicketPart.END else part == TicketPart.START
        val notchRight = if (isLtr) part == TicketPart.START else part == TicketPart.END
        val notchTop = part == TicketPart.BOTTOM
        val notchBottom = part == TicketPart.TOP

        val topLeft = notchLeft || notchTop
        val topRight = notchRight || notchTop
        val bottomLeft = notchLeft || notchBottom
        val bottomRight = notchRight || notchBottom

        val body = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(Offset.Zero, size),
                    topLeft = if (topLeft) none else round,
                    topRight = if (topRight) none else round,
                    bottomRight = if (bottomRight) none else round,
                    bottomLeft = if (bottomLeft) none else round
                )
            )
        }
        val holes = Path().apply {
            if (topLeft) addOval(Rect(Offset.Zero, radius))
            if (topRight) addOval(Rect(Offset(size.width, 0f), radius))
            if (bottomLeft) addOval(Rect(Offset(0f, size.height), radius))
            if (bottomRight) addOval(Rect(Offset(size.width, size.height), radius))
        }
        return Outline.Generic(Path.combine(PathOperation.Difference, body, holes))
    }
}

/** Dashed tear line along the top edge of the bottom half of a ticket. */
@Composable
fun Modifier.topPerforation(color: Color): Modifier = drawBehind {
    val inset = 16.dp.toPx()
    drawLine(
        color = color,
        start = Offset(inset, 0f),
        end = Offset(size.width - inset, 0f),
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
    )
}
