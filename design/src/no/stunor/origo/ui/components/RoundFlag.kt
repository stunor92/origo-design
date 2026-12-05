package no.stunor.origo.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import dev.carlsen.flagkit.FlagKit
import kotlin.math.max

/**
 * The flag for an Eventor (alpha-3) or ISO alpha-2 country code, or null when there is none: IOF, an
 * empty nationality, a code no country has. The same picture `Flag` draws.
 */
fun flagVector(countryCode: String): ImageVector? {
    val alpha2 = when (countryCode.length) {
        3 -> getCountryFromAlpha3(countryCode)?.alpha2?.value
        2 -> countryCode.takeIf { code -> code.all { it in 'A'..'Z' } }
        else -> null
    } ?: return null
    return FlagKit.getFlag(countryCode = alpha2)
}

/**
 * The flag for [countryCode] as a round picture, [sizePx] wide and high, or null when there is no flag
 * ([flagVector]). Cropped to the middle and clipped to a circle as `Flag` does it in Compose, so a screen
 * that cannot hold a composable (the SwiftUI screens of the iOS organiser app) shows the same flag.
 */
fun renderRoundFlag(countryCode: String, sizePx: Int): ImageBitmap? {
    require(sizePx > 0) { "sizePx must be positive, was $sizePx" }
    val vector = flagVector(countryCode) ?: return null
    val side = sizePx.toFloat()
    val bitmap = ImageBitmap(sizePx, sizePx)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(side, side)) {
        drawRect(Color.Transparent, blendMode = BlendMode.Clear)
        clipPath(Path().apply { addOval(Rect(0f, 0f, side, side)) }) {
            // ContentScale.Crop: fill the square with the shorter side and centre the longer one.
            val factor = max(side / vector.viewportWidth, side / vector.viewportHeight)
            translate(
                left = (side - vector.viewportWidth * factor) / 2f,
                top = (side - vector.viewportHeight * factor) / 2f,
            ) {
                scale(factor, factor, pivot = Offset.Zero) { drawGroup(vector.root) }
            }
        }
    }
    return bitmap
}

/** A group as `VectorPainter` draws it: pivot, rotation, scale and translation, then its clip. */
private fun DrawScope.drawGroup(group: VectorGroup) {
    withTransform({
        translate(group.translationX + group.pivotX, group.translationY + group.pivotY)
        rotate(group.rotation, pivot = Offset.Zero)
        scale(group.scaleX, group.scaleY, pivot = Offset.Zero)
        translate(-group.pivotX, -group.pivotY)
        if (group.clipPathData.isNotEmpty()) clipPath(group.clipPathData.toPath())
    }) {
        group.forEach { node -> drawNode(node) }
    }
}

private fun DrawScope.drawNode(node: VectorNode) {
    when (node) {
        is VectorGroup -> drawGroup(node)
        is VectorPath -> {
            val path = node.pathData.toPath().apply { fillType = node.pathFillType }
            node.fill?.let { drawPath(path, it, alpha = node.fillAlpha) }
            node.stroke?.let {
                drawPath(
                    path,
                    it,
                    alpha = node.strokeAlpha,
                    style = Stroke(
                        width = node.strokeLineWidth,
                        miter = node.strokeLineMiter,
                        cap = node.strokeLineCap,
                        join = node.strokeLineJoin,
                    ),
                )
            }
        }
    }
}

private fun List<PathNode>.toPath(): Path = PathParser().addPathNodes(this).toPath()
