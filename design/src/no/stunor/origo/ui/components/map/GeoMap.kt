package no.stunor.origo.ui.components.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import no.stunor.origo.ui.components.ControlMarkerShape
import no.stunor.origo.ui.components.drawControlSymbol
import no.stunor.origo.ui.components.rememberReducedMotion
import no.stunor.origo.ui.icons.OrigoIcons
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.map_zoom_in
import origo.design.generated.resources.map_zoom_out
import kotlin.math.abs
import kotlin.math.ln
import coil3.size.Size as CoilSize

/**
 * Et bilde lagt over kartet, strukket over [bounds] i Web Mercator: et o-kart som er tegnet nordover opp i
 * Web Mercator. [url] er bildet som vises vanligvis; et [detailUrl] med flere piksler brukes når bildet er
 * zoomet inn forbi oppløsningen til [url] ([pixelWidth]). Nøklene gjør at et bilde som er lastet, ikke
 * lastes på nytt når lenken byttes (forhåndssignerte lenker går ut).
 *
 * Med [outline] tegnes omrisset (en mangekant per del) rundt bildet, og bare et trykk innenfor det treffer;
 * uten tegnes en ramme rundt [bounds], og med [framed] av ingen ramme. Uten [url] står bare omrisset.
 * [muted] tegner omrisset dempet, for det brukeren ser, men ikke kan åpne.
 */
data class GeoImageOverlay(
    val id: String,
    val bounds: GeoBounds,
    val url: String?,
    val cacheKey: String = url.orEmpty(),
    val pixelWidth: Int = Int.MAX_VALUE,
    val detailUrl: String? = null,
    val detailCacheKey: String? = null,
    val outline: List<List<GeoPoint>>? = null,
    val muted: Boolean = false,
    val framed: Boolean = true,
)

/**
 * Et merke på kartet: en prikk, eller med [symbol] o-symbolet for en post (start, post, mål), tegnet som
 * [no.stunor.origo.ui.components.ControlSymbol] tegner det. [label] står ved siden av, som postnummeret på
 * et o-kart. [color] er fargen, `null` for temaets hovedfarge; [muted] demper den. Et trykk på merket gir
 * [id] til `onMarkerClick`.
 */
data class GeoMarker(
    val id: String,
    val point: GeoPoint,
    val color: Color? = null,
    val muted: Boolean = false,
    val symbol: ControlMarkerShape? = null,
    val label: String? = null,
)

/**
 * En linje gjennom [points], [width] bred, stiplet med [dashed]. [color] skal være en temafarge. Med [gap]
 * stopper hvert stykke så langt fra punktene i hver ende, som løypelinjene på et o-kart stopper ved
 * postringen: [SymbolGap] passer til merkene med symbol ([GeoMarker.symbol]).
 */
data class GeoLine(
    val points: List<GeoPoint>,
    val color: Color,
    val width: Dp = 3.dp,
    val dashed: Boolean = false,
    val gap: Dp = 0.dp,
) {
    companion object {
        /** Avstanden fra midten av et postsymbol til der linjen stopper. */
        val SymbolGap: Dp = 14.dp
    }
}

/** `testTag`-ene i [GeoMap]. */
object GeoMapTags {
    const val MAP = "geo-map"
    const val ZOOM_IN = "geo-map-zoom-in"
    const val ZOOM_OUT = "geo-map-zoom-out"
    const val SCALE_BAR = "geo-map-scale-bar"
    const val ATTRIBUTION = "geo-map-attribution"
}

/**
 * Kartet appene viser: fliser fra [tiles] (OpenStreetMap), med [overlays] (o-kart), [lines] og [markers]
 * over, i den rekkefølgen. Det samme kartet på alle plattformer, så det ser og oppfører seg likt i alle
 * appene.
 *
 * Kartet dras med musa eller fingeren og glir videre når det slippes. Det zoomes med hjulet eller
 * styreflaten ([wheelZoom]), med to fingre, med dobbeltklikk og med knappene ([zoomButtons]), mykt mot
 * punktet under pekeren. Der kartet står i en side som ruller med hjulet, slås [wheelZoom] av: da ruller
 * hjulet siden, og Ctrl (⌘) + hjulet eller knipe på styreflaten zoomer kartet. Målestokken
 * ([scaleBar]) og kildehenvisningen står nederst. Mens nye fliser lastes, står de forrige igjen, forstørret
 * eller forminsket, så kartet ikke blinker.
 *
 * Et trykk treffer det øverste: en prikk ([onMarkerClick]), et o-kart ([onOverlayClick]) eller ellers
 * kartet ([onMapClick], med punktet). Et bilde som er for lite til å se, får en prikk midt på.
 *
 * Med [showTiles] av hentes og tegnes ingen fliser, og kildehenvisningen står ikke: da står bare det appen
 * selv tegner, som et o-kart alene. [drawLayer] tegner appens eget lag over [overlays] og under [lines] og
 * [markers], med [GeoViewport.toScreen] for å finne fram. [onHover] får punktet på skjermen der musa står
 * over kartet, og `null` når den går ut eller en knapp holdes nede, så appen kan vise hva som er der.
 *
 * [contentPadding] er det som ligger over kartet langs kantene, som et kort: knappene, målestokken og
 * kildehenvisningen rykker inn forbi det, og [GeoMapState.fit] legger utsnittet midt i resten.
 */
@Composable
fun GeoMap(
    state: GeoMapState,
    modifier: Modifier = Modifier,
    overlays: List<GeoImageOverlay> = emptyList(),
    lines: List<GeoLine> = emptyList(),
    markers: List<GeoMarker> = emptyList(),
    tiles: TileSource = TileSource.OpenStreetMap,
    /** Hvor nært kartet kan zoomes. Forbi [TileSource.maxZoom] forstørres flisene. */
    maxZoom: Double = 20.0,
    wheelZoom: Boolean = true,
    zoomButtons: Boolean = true,
    scaleBar: Boolean = true,
    onOverlayClick: (id: String) -> Unit = {},
    onMarkerClick: (id: String) -> Unit = {},
    onMapClick: ((GeoPoint) -> Unit)? = null,
    showTiles: Boolean = true,
    drawLayer: (DrawScope.(GeoViewport) -> Unit)? = null,
    onHover: ((Offset?) -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val layoutDirection = LocalLayoutDirection.current
    state.insets = with(LocalDensity.current) {
        Insets(
            contentPadding.calculateLeftPadding(layoutDirection).toPx().toDouble(),
            contentPadding.calculateTopPadding().toPx().toDouble(),
            contentPadding.calculateRightPadding(layoutDirection).toPx().toDouble(),
            contentPadding.calculateBottomPadding().toPx().toDouble(),
        )
    }
    state.minZoom = tiles.minZoom.toDouble()
    state.maxZoom = maxOf(maxZoom, state.minZoom)
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val markerRadius = with(density) { 6.dp.toPx() }
    val outlineWidth = with(density) { 1.5.dp.toPx() }
    val symbolRadius = with(density) { 11.dp.toPx() }
    val symbolStroke = with(density) { 2.dp.toPx() }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelMedium
    val context = LocalPlatformContext.current
    val scope = rememberCoroutineScope()
    val smooth = !rememberReducedMotion()
    val cache = remember { TileCache() }
    val currentOverlays by rememberUpdatedState(overlays)
    val currentMarkers by rememberUpdatedState(markers)
    val currentOnOverlayClick by rememberUpdatedState(onOverlayClick)
    val currentOnMarkerClick by rememberUpdatedState(onMarkerClick)
    val currentOnMapClick by rememberUpdatedState(onMapClick)
    val currentOnHover by rememberUpdatedState(onHover)

    Box(
        modifier
            .clipToBounds()
            .background(colors.surfaceVariant)
            .onSizeChanged { state.layout(it, density.density) }
            .testTag(GeoMapTags.MAP),
    ) {
        val viewport = state.viewport ?: return@Box
        val placedTiles = if (showTiles) viewport.tiles(tiles.minZoom, tiles.maxZoom) else emptyList()
        val headers = remember(tiles.userAgent) {
            tiles.userAgent?.takeUnless { tilesFetchedByBrowser }?.let { NetworkHeaders.Builder().set("User-Agent", it).build() }
        }
        val tilePainters = placedTiles.map { tile ->
            key(tile.key) {
                val url = tiles.url(tile.z, tile.x, tile.y)
                val request = remember(url, headers) {
                    ImageRequest.Builder(context)
                        .data(url)
                        .memoryCacheKey(url)
                        .size(CoilSize.ORIGINAL)
                        .apply { headers?.let { httpHeaders(it) } }
                        .build()
                }
                tile to rememberAsyncImagePainter(request, onSuccess = { cache.put(tile.imageKey, it.painter) })
            }
        }

        val placedOverlays = overlays.map { it to viewport.toScreen(it.bounds) }
        val overlayDraws = placedOverlays
            .filter { (_, rect) -> rect.intersects(viewport.width, viewport.height) && rect.width >= markerRadius * 2 }
            .map { (overlay, rect) ->
                key(overlay.id) {
                    val base = overlay.url?.let { rememberImage(it, overlay.cacheKey) }
                    // Det store bildet bare når det lille er strukket mer enn en fjerdedel forbi pikslene sine.
                    val detail = if (overlay.detailUrl != null && rect.width > overlay.pixelWidth * 1.25) {
                        rememberImage(overlay.detailUrl, overlay.detailCacheKey ?: overlay.detailUrl)
                    } else {
                        null
                    }
                    OverlayDraw(overlay, rect, base, detail, overlay.outline?.map { ring -> ring.map { viewport.toScreen(it) } })
                }
            }
        val overlayDots = placedOverlays.filter { (_, rect) -> rect.width < markerRadius * 2 }.map { (overlay, rect) ->
            Offset((rect.left + rect.width / 2).toFloat(), (rect.top + rect.height / 2).toFloat()) to overlay.muted
        }

        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(state) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        state.stopAnimation()
                        val slop = viewConfiguration.touchSlop
                        val tracker = VelocityTracker()
                        tracker.addPosition(down.uptimeMillis, down.position)
                        var moving = false
                        var multiTouch = false
                        var travelled = Offset.Zero
                        var zoomed = 1f
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.none { it.pressed }) break
                            val zoomChange = event.calculateZoom()
                            val pan = event.calculatePan()
                            if (!moving) {
                                travelled += pan
                                zoomed *= zoomChange
                                val pinched = abs(1 - zoomed) * event.calculateCentroidSize(useCurrent = false)
                                moving = travelled.getDistance() > slop || pinched > slop
                            }
                            if (moving) {
                                val vp = state.viewport ?: break
                                var next = vp.panBy(pan.x.toDouble(), pan.y.toDouble())
                                if (zoomChange != 1f) {
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    next = next.zoomAround(
                                        (vp.zoom + ln(zoomChange.toDouble()) / ln(2.0)).coerceIn(state.lowestZoom, state.maxZoom),
                                        centroid.x.toDouble(),
                                        centroid.y.toDouble(),
                                    )
                                }
                                state.set(next)
                                event.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.size > 1) {
                                multiTouch = true
                            } else if (!multiTouch) {
                                pressed.firstOrNull()?.let { tracker.addPosition(it.uptimeMillis, it.position) }
                            }
                        }
                        if (moving && !multiTouch && smooth) {
                            val velocity = tracker.calculateVelocity()
                            val fling = Offset(velocity.x, velocity.y)
                            if (fling.getDistance() > FlingMinVelocity * density.density) state.fling(scope, fling)
                        }
                    }
                }
                .pointerInput(state, wheelZoom, smooth) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type != PointerEventType.Scroll) continue
                            val change = event.changes.firstOrNull() ?: continue
                            val pinchOrModifier = event.keyboardModifiers.isCtrlPressed || event.keyboardModifiers.isMetaPressed
                            if (!wheelZoom && !pinchOrModifier) continue
                            val delta = change.scrollDelta.y
                            if (delta == 0f) continue
                            // Knip på styreflaten kommer som Ctrl + hjul i små steg; gi dem litt mer fart.
                            val speed = if (pinchOrModifier) 2.0 else 1.0
                            val step = (-delta / wheelDeltaPerZoomLevel * speed).coerceIn(-1.0, 1.0)
                            state.animateZoomBy(scope, step, change.position, smooth)
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
                .pointerInput(state) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val hover = currentOnHover ?: continue
                            val change = event.changes.firstOrNull() ?: continue
                            when {
                                event.type == PointerEventType.Exit || change.pressed -> hover(null)
                                event.type == PointerEventType.Move || event.type == PointerEventType.Enter -> hover(change.position)
                            }
                        }
                    }
                }
                .pointerInput(state) {
                    detectTapGestures(
                        onDoubleTap = { state.animateZoomBy(scope, 1.0, it, smooth) },
                        onTap = { position ->
                            val vp = state.viewport ?: return@detectTapGestures
                            val slop = symbolRadius * 1.5
                            val x = position.x.toDouble()
                            val y = position.y.toDouble()
                            val marker = currentMarkers.lastOrNull { marker ->
                                val (mx, my) = vp.toScreen(marker.point)
                                abs(mx - x) <= slop && abs(my - y) <= slop
                            }
                            if (marker != null) {
                                currentOnMarkerClick(marker.id)
                                return@detectTapGestures
                            }
                            val overlay = currentOverlays.lastOrNull { overlay -> overlayHit(overlay, vp, x, y, slop) }
                            when {
                                overlay != null -> currentOnOverlayClick(overlay.id)
                                else -> currentOnMapClick?.invoke(vp.toGeo(x, y))
                            }
                        },
                    )
                },
        ) {
            // Leses her, så kartet tegnes på nytt når en flis er lastet.
            cache.version
            if (showTiles) {
                drawFallbackTiles(placedTiles, cache, tiles)
                tilePainters.forEach { (tile, painter) -> drawPainter(painter, tile.rect) }
            }

            overlayDraws.forEach { draw ->
                draw.base?.let { drawPainter(it, draw.rect) }
                draw.detail?.let { drawPainter(it, draw.rect) }
                val lineColor = if (draw.overlay.muted) colors.outline else colors.primary
                if (draw.outline != null) {
                    draw.outline.filter { it.size >= 3 }.forEach { ring ->
                        val path = Path().apply {
                            moveTo(ring[0].first.toFloat(), ring[0].second.toFloat())
                            ring.drop(1).forEach { (px, py) -> lineTo(px.toFloat(), py.toFloat()) }
                            close()
                        }
                        drawPath(path, color = lineColor, style = Stroke(outlineWidth, join = StrokeJoin.Round))
                    }
                } else if (draw.overlay.framed) {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(draw.rect.left.toFloat(), draw.rect.top.toFloat()),
                        size = Size(draw.rect.width.toFloat(), draw.rect.height.toFloat()),
                        style = Stroke(outlineWidth),
                    )
                }
            }
            drawLayer?.invoke(this, viewport)
            lines.filter { it.points.size >= 2 }.forEach { line ->
                val screen = line.points.map { point -> viewport.toScreen(point).let { (px, py) -> Offset(px.toFloat(), py.toFloat()) } }
                val gap = line.gap.toPx()
                val path = Path().apply {
                    if (gap <= 0f) {
                        screen.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
                    } else {
                        screen.zipWithNext().forEach { (from, to) ->
                            trimmed(from, to, gap)?.let { (a, b) ->
                                moveTo(a.x, a.y)
                                lineTo(b.x, b.y)
                            }
                        }
                    }
                }
                val width = line.width.toPx()
                val dash = if (line.dashed) PathEffect.dashPathEffect(floatArrayOf(width * 3, width * 2)) else null
                drawPath(path, line.color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash))
            }
            overlayDots.forEach { (center, muted) -> drawDot(center, if (muted) colors.outline else colors.primary, colors.surface, markerRadius, outlineWidth) }
            markers.forEach { marker ->
                val (mx, my) = viewport.toScreen(marker.point)
                val center = Offset(mx.toFloat(), my.toFloat())
                val color = if (marker.muted) colors.outline else marker.color ?: colors.primary
                if (marker.symbol != null) {
                    // En lys kant under, så symbolet synes på et mørkt kart.
                    drawControlSymbol(marker.symbol, center, colors.surface.copy(alpha = 0.85f), symbolStroke * 2.5f, symbolRadius)
                    drawControlSymbol(marker.symbol, center, color, symbolStroke, symbolRadius)
                } else {
                    drawDot(center, color, colors.surface, markerRadius, outlineWidth)
                }
                marker.label?.let { label ->
                    val layout = textMeasurer.measure(label, labelStyle.copy(color = color))
                    val gap = (if (marker.symbol != null) symbolRadius else markerRadius) + outlineWidth * 2
                    val topLeft = Offset(center.x + gap, center.y - gap - layout.size.height / 2f)
                    drawText(layout, color = colors.surface, topLeft = topLeft, drawStyle = Stroke(symbolStroke * 2, join = StrokeJoin.Round))
                    drawText(layout, topLeft = topLeft)
                }
            }
        }

        if (zoomButtons) {
            ZoomButtons(
                canZoomIn = state.zoom < state.maxZoom - 0.001,
                canZoomOut = state.zoom > state.lowestZoom + 0.001,
                onZoom = { delta -> state.animateZoomBy(scope, delta, Offset(viewport.width.toFloat() / 2, viewport.height.toFloat() / 2), smooth) },
                modifier = Modifier.align(Alignment.TopEnd).padding(contentPadding).padding(8.dp),
            )
        }
        if (scaleBar) {
            ScaleBarView(
                ScaleBar.fitting(viewport.metersPerPixel, with(density) { ScaleBarMaxWidth.toPx() }.toDouble()),
                modifier = Modifier.align(Alignment.BottomStart).padding(contentPadding).padding(8.dp),
            )
        }
        if (showTiles) Attribution(tiles, Modifier.align(Alignment.BottomEnd).padding(contentPadding))
    }
}

/** Kartet fra 1.2, uten [contentPadding]. */
@Deprecated("Har fått contentPadding.", level = DeprecationLevel.HIDDEN)
@Composable
fun GeoMap(
    state: GeoMapState,
    modifier: Modifier = Modifier,
    overlays: List<GeoImageOverlay> = emptyList(),
    lines: List<GeoLine> = emptyList(),
    markers: List<GeoMarker> = emptyList(),
    tiles: TileSource = TileSource.OpenStreetMap,
    maxZoom: Double = 20.0,
    wheelZoom: Boolean = true,
    zoomButtons: Boolean = true,
    scaleBar: Boolean = true,
    onOverlayClick: (id: String) -> Unit = {},
    onMarkerClick: (id: String) -> Unit = {},
    onMapClick: ((GeoPoint) -> Unit)? = null,
    showTiles: Boolean = true,
    drawLayer: (DrawScope.(GeoViewport) -> Unit)? = null,
    onHover: ((Offset?) -> Unit)? = null,
) = GeoMap(
    state, modifier, overlays, lines, markers, tiles, maxZoom, wheelZoom, zoomButtons, scaleBar,
    onOverlayClick, onMarkerClick, onMapClick, showTiles, drawLayer, onHover, PaddingValues(0.dp),
)

/** Under denne farten (dp per sekund) stopper kartet der fingeren slipper. */
private const val FlingMinVelocity = 300f

private val ScaleBarMaxWidth = 96.dp

private fun overlayHit(overlay: GeoImageOverlay, vp: GeoViewport, x: Double, y: Double, slop: Double): Boolean {
    val rect = vp.toScreen(overlay.bounds)
    return when {
        // En prikk: et trykk i nærheten holder.
        rect.width < slop -> ScreenRect(rect.left - slop, rect.top - slop, rect.width + slop * 2, rect.height + slop * 2).contains(x, y)
        overlay.outline != null -> overlay.outline.any { ring -> insidePolygon(ring.map { vp.toScreen(it) }, x, y) }
        else -> rect.contains(x, y)
    }
}

@Composable
private fun ZoomButtons(canZoomIn: Boolean, canZoomOut: Boolean, onZoom: (Double) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column {
            IconButton(onClick = { onZoom(1.0) }, enabled = canZoomIn, modifier = Modifier.size(40.dp).testTag(GeoMapTags.ZOOM_IN)) {
                Icon(OrigoIcons.Plus, contentDescription = stringResource(Res.string.map_zoom_in), modifier = Modifier.size(20.dp))
            }
            HorizontalDivider(Modifier.width(40.dp), color = MaterialTheme.colorScheme.outlineVariant)
            IconButton(onClick = { onZoom(-1.0) }, enabled = canZoomOut, modifier = Modifier.size(40.dp).testTag(GeoMapTags.ZOOM_OUT)) {
                Icon(OrigoIcons.Minus, contentDescription = stringResource(Res.string.map_zoom_out), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun ScaleBarView(bar: ScaleBar, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface
    val width = with(LocalDensity.current) { bar.pixels.toFloat().toDp() }
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), MaterialTheme.shapes.extraSmall)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(GeoMapTags.SCALE_BAR),
    ) {
        Text(bar.label, style = MaterialTheme.typography.labelSmall, color = color)
        Canvas(Modifier.width(width).height(5.dp)) {
            val stroke = 1.5.dp.toPx()
            val bottom = size.height - stroke / 2
            drawLine(color, Offset(0f, bottom), Offset(size.width, bottom), stroke)
            drawLine(color, Offset(stroke / 2, 0f), Offset(stroke / 2, size.height), stroke)
            drawLine(color, Offset(size.width - stroke / 2, 0f), Offset(size.width - stroke / 2, size.height), stroke)
        }
    }
}

@Composable
private fun Attribution(tiles: TileSource, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Text(
        tiles.attribution,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
            .then(tiles.attributionUrl?.let { url -> Modifier.clickable { openUri(uriHandler, url) } } ?: Modifier)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(GeoMapTags.ATTRIBUTION),
    )
}

/** Åpner kildehenvisningen; der det ikke er noen nettleser, skjer ingenting. */
private fun openUri(handler: UriHandler, url: String) {
    try {
        handler.openUri(url)
    } catch (e: Exception) {
        // Ingen nettleser å åpne den i.
    }
}

private class OverlayDraw(
    val overlay: GeoImageOverlay,
    val rect: ScreenRect,
    val base: Painter?,
    val detail: Painter?,
    val outline: List<List<Pair<Double, Double>>>?,
)

/**
 * Flisene som er lastet, så kartet kan tegne et forstørret eller forminsket bilde mens de nye kommer.
 * Holder de siste [capacity]; bildene selv ligger i Coils minne, dette er bare hvor de er.
 */
@Stable
internal class TileCache(private val capacity: Int = 256) {
    private val painters = LinkedHashMap<String, Painter>()
    var version by mutableIntStateOf(0)
        private set

    fun put(key: String, painter: Painter) {
        painters.remove(key)
        painters[key] = painter
        while (painters.size > capacity) painters.remove(painters.keys.first())
        version++
    }

    operator fun get(key: String): Painter? = painters[key]

    operator fun contains(key: String) = key in painters
}

/**
 * Under en flis som ikke er lastet ennå: den nærmeste lastede flisen over (forstørret, når det zoomes inn)
 * eller de fire under (forminsket, når det zoomes ut). Laster ingenting selv.
 */
internal fun fallbackTiles(placed: List<PlacedTile>, loaded: (String) -> Boolean, minZoom: Int, maxZoom: Int): List<PlacedTile> {
    val result = LinkedHashMap<String, PlacedTile>()
    for (tile in placed) {
        if (loaded(tile.imageKey)) continue
        var found = false
        for (up in 1..4) {
            val z = tile.z - up
            if (z < minZoom) break
            val ax = tile.x shr up
            val ay = tile.y shr up
            if (!loaded(tileKey(z, ax, ay))) continue
            val scale = 1 shl up
            val size = tile.rect.width * scale
            val left = tile.rect.left - (tile.x - (ax shl up)) * tile.rect.width
            val top = tile.rect.top - (tile.y - (ay shl up)) * tile.rect.height
            val ancestor = PlacedTile(z, ax, ay, tile.copy, ScreenRect(left, top, size, tile.rect.height * scale))
            if (ancestor.key !in result) result[ancestor.key] = ancestor
            found = true
            break
        }
        if (found || tile.z + 1 > maxZoom) continue
        for (dy in 0..1) for (dx in 0..1) {
            val cx = tile.x * 2 + dx
            val cy = tile.y * 2 + dy
            if (!loaded(tileKey(tile.z + 1, cx, cy))) continue
            val w = tile.rect.width / 2
            val h = tile.rect.height / 2
            val child = PlacedTile(tile.z + 1, cx, cy, tile.copy, ScreenRect(tile.rect.left + dx * w, tile.rect.top + dy * h, w, h))
            if (child.key !in result) result[child.key] = child
        }
    }
    // De groveste først, så de finere legger seg over.
    return result.values.sortedBy { it.z }
}

private fun DrawScope.drawFallbackTiles(placed: List<PlacedTile>, cache: TileCache, tiles: TileSource) {
    fallbackTiles(placed, { it in cache }, tiles.minZoom, tiles.maxZoom).forEach { tile ->
        cache[tile.imageKey]?.let { drawPainter(it, tile.rect) }
    }
}

/** Stykket fra [from] til [to] med [gap] tatt av i hver ende, eller null når det blir for kort. */
internal fun trimmed(from: Offset, to: Offset, gap: Float): Pair<Offset, Offset>? {
    val delta = to - from
    val length = delta.getDistance()
    if (length <= gap * 2) return null
    val unit = delta / length
    return (from + unit * gap) to (to - unit * gap)
}

private fun DrawScope.drawDot(center: Offset, color: Color, ring: Color, radius: Float, ringWidth: Float) {
    drawCircle(ring, radius = radius + ringWidth, center = center)
    drawCircle(color, radius = radius, center = center)
}

/** Om ([x], [y]) er innenfor mangekanten (strålemetoden). */
internal fun insidePolygon(ring: List<Pair<Double, Double>>, x: Double, y: Double): Boolean {
    var inside = false
    var j = ring.lastIndex
    for (i in ring.indices) {
        val (xi, yi) = ring[i]
        val (xj, yj) = ring[j]
        if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
        j = i
    }
    return inside
}

@Composable
private fun rememberImage(url: String, cacheKey: String): Painter {
    val context = LocalPlatformContext.current
    // Nøkkelen, ikke lenken: en ny lenke til samme bilde skal ikke laste det på nytt.
    val request = remember(cacheKey, url) {
        ImageRequest.Builder(context).data(url).memoryCacheKey(cacheKey).size(CoilSize.ORIGINAL).build()
    }
    return rememberAsyncImagePainter(request, filterQuality = FilterQuality.Medium)
}

private fun DrawScope.drawPainter(painter: Painter, rect: ScreenRect) {
    translate(rect.left.toFloat(), rect.top.toFloat()) {
        with(painter) { draw(Size(rect.width.toFloat(), rect.height.toFloat())) }
    }
}
