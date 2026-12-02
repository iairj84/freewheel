package app.freewheel.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Every card in Freewheel uses this, so they all curve the same way. */
val CardShape: Shape = SquircleShape(12.dp)

/**
 * A rounded rectangle with continuous corners. A quarter circle meets the
 * straight edge at a visible seam; here each corner is a quarter of a
 * superellipse (x⁴ + y⁴ = 1), whose curvature falls to zero exactly where it
 * joins the edge, so the card reads as one solid shape rather than a box with
 * its corners shaved off.
 */
class SquircleShape(private val radius: Dp = 12.dp) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect(Offset.Zero, size))
        }
        val r = with(density) { radius.toPx() }.coerceAtMost(minOf(size.width, size.height) / 2f)
        if (r <= 1f) return Outline.Rectangle(Rect(Offset.Zero, size))
        return Outline.Generic(cornerPath(size, r))
    }
}

/** The superellipse coordinate for one axis: sign(v) · |v|^(2/4). */
private fun bend(v: Float): Float {
    val magnitude = abs(v).pow(0.5f)
    return if (v < 0f) -magnitude else magnitude
}

private const val CORNER_STEPS = 40
private const val QUARTER = (PI / 2).toFloat()

private fun cornerPath(size: Size, r: Float): Path {
    val w = size.width
    val h = size.height
    val path = Path()

    // Each corner starts and ends exactly on the edge it joins, so the line
    // between two corners is the straight side of the card.
    fun corner(cx: Float, cy: Float, from: Float, to: Float) {
        for (step in 0..CORNER_STEPS) {
            val angle = from + (to - from) * step / CORNER_STEPS
            path.lineTo(
                cx + r * bend(cos(angle)),
                cy + r * bend(sin(angle))
            )
        }
    }

    path.moveTo(r, 0f)
    path.lineTo(w - r, 0f)
    corner(w - r, r, -QUARTER, 0f)          // top right
    corner(w - r, h - r, 0f, QUARTER)       // bottom right
    corner(r, h - r, QUARTER, 2 * QUARTER)  // bottom left
    corner(r, r, 2 * QUARTER, 3 * QUARTER)  // top left
    path.close()
    return path
}
