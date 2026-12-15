package no.stunor.origo.ui.components.map

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ln

/**
 * Hvor kartet står ([center]) og hvor nært det er ([zoom], som i OpenStreetMap: 0 er hele verden i én flis
 * på 256 dp). Overlever at kartet tegnes på nytt. Lag den med [rememberGeoMapState].
 */
@Stable
class GeoMapState(center: GeoPoint, zoom: Double) {
    var center by mutableStateOf(center)
        private set
    var zoom by mutableStateOf(zoom)
        private set

    internal var size by mutableStateOf(IntSize.Zero)
        private set

    /** Pikslene i en flis: 256 dp. */
    internal var tileSize by mutableStateOf(WebMercator.TILE_SIZE)
        private set
    internal var density = 1f
        private set

    internal var minZoom = 0.0
    internal var maxZoom = 20.0

    private var pendingFit: Pair<GeoBounds, Dp>? = null

    /**
     * Det som ligger over kartet langs kantene (venstre, topp, høyre, bunn, i piksler), fra
     * `GeoMap(contentPadding)`: [fit] legger utsnittet i resten.
     */
    internal var insets = Insets.Zero
    private var animation: Job? = null
    private var zoomTarget: Double? = null
    private var zoomAnchor = Offset.Zero

    /** Det kartet viser nå, eller `null` før det har fått en størrelse. */
    val viewport: GeoViewport?
        get() = size.takeIf { it.width > 0 && it.height > 0 }
            ?.let { GeoViewport(center, zoom, it.width.toDouble(), it.height.toDouble(), tileSize) }

    /**
     * Viser hele [bounds] med [padding] fri rundt, i den delen av kartet som ikke ligger under noe (se
     * `contentPadding` i `GeoMap`). Venter til kartet har fått en størrelse.
     */
    fun fit(bounds: GeoBounds, padding: Dp = 24.dp) {
        stopAnimation()
        pendingFit = bounds to padding
        applyFit()
    }

    /** Står på [center], på [zoom] om den er gitt. */
    fun moveTo(center: GeoPoint, zoom: Double = this.zoom) {
        stopAnimation()
        pendingFit = null
        set(GeoViewport(center, zoom, size.width.toDouble(), size.height.toDouble(), tileSize))
    }

    internal fun layout(newSize: IntSize, newDensity: Float) {
        density = newDensity
        tileSize = WebMercator.TILE_SIZE * newDensity
        size = newSize
        applyFit()
    }

    private fun applyFit() {
        val (bounds, padding) = pendingFit ?: return
        if (size.width <= 0 || size.height <= 0) return
        pendingFit = null
        val width = size.width.toDouble()
        val height = size.height.toDouble()
        val (left, top, right, bottom) = insets
        val fitted = WebMercator.zoomToFit(
            bounds,
            (width - left - right).coerceAtLeast(1.0),
            (height - top - bottom).coerceAtLeast(1.0),
            padding = padding.value * density.toDouble(),
            tileSize = tileSize,
        )
        // Midt i den frie delen: flyttet med halve forskjellen mellom kantene.
        set(GeoViewport(bounds.center, fitted, width, height, tileSize).panBy((left - right) / 2, (top - bottom) / 2))
    }

    /** Det minste nivået: verden fyller minst høyden av vinduet, så det blir ingen tomme felt over og under. */
    internal val lowestZoom: Double
        get() {
            val fill = if (size.height > 0) ln(size.height / tileSize) / ln(2.0) else minZoom
            return maxOf(minZoom, fill).coerceAtMost(maxZoom)
        }

    internal fun set(viewport: GeoViewport) {
        val newZoom = viewport.zoom.coerceIn(lowestZoom, maxZoom)
        zoom = newZoom
        center = clampCenter(viewport.center, newZoom)
    }

    /** Midten flyttet så nord- og sørkanten av verden ikke kommer inn i vinduet. */
    private fun clampCenter(point: GeoPoint, zoom: Double): GeoPoint {
        val world = WebMercator.worldSize(zoom, tileSize)
        val half = size.height / 2.0 / world
        val y = WebMercator.y(point.lat)
        val clampedY = if (half >= 0.5) 0.5 else y.coerceIn(half, 1 - half)
        val lon = ((point.lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        return GeoPoint(WebMercator.toPoint(0.0, clampedY).lat, lon)
    }

    internal fun panBy(dx: Double, dy: Double) {
        viewport?.let { set(it.panBy(dx, dy)) }
    }

    internal fun zoomAround(newZoom: Double, sx: Double, sy: Double) {
        val vp = viewport ?: return
        set(vp.zoomAround(newZoom.coerceIn(lowestZoom, maxZoom), sx, sy))
    }

    /** Stopper en zoom eller et kast som pågår: fingeren tar over. */
    internal fun stopAnimation() {
        animation?.cancel()
        animation = null
        zoomTarget = null
    }

    /**
     * Zoomer [delta] nivåer rundt [anchor], mykt: hvert hakk på hjulet, knappetrykk eller dobbelttrykk legger
     * til målet, og kartet glir dit. Små steg (en styreflate) kommer så tett at de følger fingrene.
     */
    internal fun animateZoomBy(scope: CoroutineScope, delta: Double, anchor: Offset, smooth: Boolean = true) {
        val target = ((zoomTarget ?: zoom) + delta).coerceIn(lowestZoom, maxZoom)
        if (!smooth) {
            stopAnimation()
            zoomAround(target, anchor.x.toDouble(), anchor.y.toDouble())
            return
        }
        zoomTarget = target
        zoomAnchor = anchor
        if (animation?.isActive == true) return
        animation = scope.launch {
            while (true) {
                withFrameNanos { }
                val goal = zoomTarget ?: break
                val diff = goal - zoom
                if (abs(diff) < 0.002) {
                    zoomAround(goal, zoomAnchor.x.toDouble(), zoomAnchor.y.toDouble())
                    break
                }
                // Omtrent 150 ms til målet: en tredjedel av resten per bilde.
                zoomAround(zoom + diff * 0.3, zoomAnchor.x.toDouble(), zoomAnchor.y.toDouble())
            }
            zoomTarget = null
        }
    }

    /** Lar kartet gli videre med [velocity] (piksler per sekund) etter at fingeren slipper. */
    internal fun fling(scope: CoroutineScope, velocity: Offset) {
        stopAnimation()
        animation = scope.launch {
            var last = Offset.Zero
            Animatable(Offset.Zero, Offset.VectorConverter).animateDecay(velocity, exponentialDecay(frictionMultiplier = 1.6f)) {
                val step = value - last
                last = value
                panBy(step.x.toDouble(), step.y.toDouble())
            }
        }
    }
}

/** En [GeoMapState] som står på [center] på [zoom] til noe annet sies. Standard er Norge. */
@Composable
fun rememberGeoMapState(center: GeoPoint = GeoPoint(64.5, 12.0), zoom: Double = 4.0): GeoMapState =
    remember { GeoMapState(center, zoom) }

/** Kantene [GeoMapState.fit] holder fri, i piksler. */
internal data class Insets(val left: Double, val top: Double, val right: Double, val bottom: Double) {
    companion object {
        val Zero = Insets(0.0, 0.0, 0.0, 0.0)
    }
}
