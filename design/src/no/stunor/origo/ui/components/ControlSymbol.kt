package no.stunor.origo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.purpleColor

/**
 * The orienteering symbol a post is drawn with: start triangle, control ring, finish double ring, a
 * crossing point's two arcs, or the bar at the end of a marked route. An app maps its own post types to
 * these, so every renderer, in a list or on a map, draws a post the same way.
 */
enum class ControlMarkerShape {
    Triangle,
    Ring,
    DoubleRing,
    CrossingArcs,
    MarkedRouteEnd,
}

/** The finish's inner ring as a share of the outer one, in [drawControlSymbol] and `OrigoIcons.Finish` alike. */
private const val DOUBLE_RING_INNER_RATIO = 0.55f

/** The stroke a list symbol is drawn with, and the inset that keeps it inside its bounds. */
private const val SYMBOL_STROKE_DP = 1.6f

/** The size a control symbol is drawn at in a list row, matching the other leading icons there. */
val ControlSymbolSize: Dp = 20.dp

/**
 * A post drawn as its own orienteering symbol, a ring for a control, two rings for the finish, a
 * triangle for the start, instead of an icon that merely resembles one.
 *
 * The geometry is [drawControlSymbol], the same routine a map draws its markers with, so a post has one
 * shape whether it is read in a list or found on the map.
 *
 * [contentDescription] is not decoration. A row that shows this symbol writes nothing about what kind of
 * post it is, so a screen reader has nothing else to go on.
 */
@Composable
fun ControlSymbol(
    shape: ControlMarkerShape,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = purpleColor(),
    size: Dp = ControlSymbolSize,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
    ) {
        drawControlSymbol(
            shape = shape,
            center = Offset(this.size.width / 2f, this.size.height / 2f),
            color = tint,
            strokeWidth = SYMBOL_STROKE_DP.dp.toPx(),
            radius = this.size.minDimension / 2f - SYMBOL_STROKE_DP.dp.toPx(),
        )
    }
}

/**
 * The stroked outline of one orienteering symbol, centred on [center] and bounded by [radius]. Shared by
 * every renderer that draws a post: [ControlSymbol], the map markers of an app, and the course in
 * [no.stunor.origo.ui.illustration.OrigoIllustration.Courses].
 */
fun DrawScope.drawControlSymbol(
    shape: ControlMarkerShape,
    center: Offset,
    color: Color,
    strokeWidth: Float,
    radius: Float,
) {
    val stroke = Stroke(width = strokeWidth)
    when (shape) {
        ControlMarkerShape.Triangle -> {
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x - radius, center.y + radius * 0.8f)
                lineTo(center.x + radius, center.y + radius * 0.8f)
                close()
            }
            drawPath(path, color, style = stroke)
        }
        ControlMarkerShape.Ring -> drawCircle(color, radius * 0.85f, center, style = stroke)
        ControlMarkerShape.DoubleRing -> {
            drawCircle(color, radius, center, style = stroke)
            drawCircle(color, radius * DOUBLE_RING_INNER_RATIO, center, style = stroke)
        }
        ControlMarkerShape.CrossingArcs -> {
            // Two facing arcs with the passage open between them: a crossing point.
            drawArc(
                color = color,
                startAngle = 130f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(2 * radius, 2 * radius),
                style = stroke,
            )
            drawArc(
                color = color,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(2 * radius, 2 * radius),
                style = stroke,
            )
        }
        ControlMarkerShape.MarkedRouteEnd -> {
            // Marked route running into the bar where it ends.
            val bar = center.y - radius * 0.4f
            drawLine(color, Offset(center.x - radius, bar), Offset(center.x + radius, bar), strokeWidth)
            drawLine(color, Offset(center.x, bar), Offset(center.x, center.y + radius), strokeWidth)
        }
    }
}
