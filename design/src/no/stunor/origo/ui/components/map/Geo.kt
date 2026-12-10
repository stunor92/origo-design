package no.stunor.origo.ui.components.map

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sinh
import kotlin.math.tan

/** Et punkt på jorda, i grader (WGS 84). */
data class GeoPoint(val lat: Double, val lon: Double)

/** Et rektangel på jorda, i grader, nordover opp. */
data class GeoBounds(val north: Double, val south: Double, val east: Double, val west: Double) {
    /** Midten i Web Mercator, ikke i grader: der kartet står når det viser hele rektangelet. */
    val center: GeoPoint
        get() = WebMercator.toPoint(
            (WebMercator.x(west) + WebMercator.x(east)) / 2,
            (WebMercator.y(north) + WebMercator.y(south)) / 2,
        )

    companion object {
        /** Det minste rektangelet rundt alle, eller null for en tom liste. */
        fun around(bounds: List<GeoBounds>): GeoBounds? = if (bounds.isEmpty()) null else GeoBounds(
            north = bounds.maxOf { it.north },
            south = bounds.minOf { it.south },
            east = bounds.maxOf { it.east },
            west = bounds.minOf { it.west },
        )

        /** Det minste rektangelet rundt punktene, eller null uten punkter. */
        fun of(points: List<GeoPoint>): GeoBounds? = if (points.isEmpty()) null else GeoBounds(
            north = points.maxOf { it.lat },
            south = points.minOf { it.lat },
            east = points.maxOf { it.lon },
            west = points.minOf { it.lon },
        )
    }
}

/**
 * Web Mercator (EPSG:3857), som flisene bruker, i normaliserte koordinater: x og y fra 0 til 1, med
 * (0, 0) i nordvest. På zoomnivå z er verden `TILE_SIZE · 2^z` dp bred.
 */
object WebMercator {
    /** Bredden på en flis, i dp. */
    const val TILE_SIZE = 256.0

    /** Så langt mot polene Web Mercator går. */
    const val MAX_LAT = 85.05112878

    /** Omkretsen ved ekvator i meter, som Web Mercator regner med. */
    const val EQUATOR_METERS = 40_075_016.686

    fun x(lon: Double): Double = (lon + 180.0) / 360.0

    fun y(lat: Double): Double {
        val clamped = lat.coerceIn(-MAX_LAT, MAX_LAT) * PI / 180.0
        return (1.0 - ln(tan(clamped) + 1.0 / cos(clamped)) / PI) / 2.0
    }

    fun toPoint(x: Double, y: Double): GeoPoint =
        GeoPoint(lat = atan(sinh(PI * (1.0 - 2.0 * y))) * 180.0 / PI, lon = x * 360.0 - 180.0)

    /** Hvor mange piksler verden er bred på [zoom] (også mellom hele nivåer) med fliser på [tileSize] piksler. */
    fun worldSize(zoom: Double, tileSize: Double = TILE_SIZE): Double = tileSize * 2.0.pow(zoom)

    /**
     * Zoomnivået der [bounds] akkurat fyller et vindu på [width] × [height] piksler, med [padding]
     * piksler fri rundt.
     */
    fun zoomToFit(bounds: GeoBounds, width: Double, height: Double, padding: Double = 0.0, tileSize: Double = TILE_SIZE): Double {
        val spanX = (x(bounds.east) - x(bounds.west)).coerceAtLeast(1e-9)
        val spanY = (y(bounds.south) - y(bounds.north)).coerceAtLeast(1e-9)
        val zx = log2((width - 2 * padding).coerceAtLeast(1.0) / (spanX * tileSize))
        val zy = log2((height - 2 * padding).coerceAtLeast(1.0) / (spanY * tileSize))
        return minOf(zx, zy)
    }

    /** Meter på bakken per piksel ved breddegraden [lat] på [zoom]. */
    fun metersPerPixel(lat: Double, zoom: Double, tileSize: Double = TILE_SIZE): Double =
        EQUATOR_METERS * cos(lat.coerceIn(-MAX_LAT, MAX_LAT) * PI / 180.0) / worldSize(zoom, tileSize)

    private fun log2(value: Double) = ln(value) / ln(2.0)
}

/**
 * Det kartet viser: [center] midt i et vindu på [width] × [height] piksler, på [zoom], med fliser på
 * [tileSize] piksler (256 dp i piksler). Regner mellom jorda og pikslene i vinduet.
 */
data class GeoViewport(
    val center: GeoPoint,
    val zoom: Double,
    val width: Double,
    val height: Double,
    val tileSize: Double = WebMercator.TILE_SIZE,
) {
    private val world = WebMercator.worldSize(zoom, tileSize)
    private val left = WebMercator.x(center.lon) * world - width / 2
    private val top = WebMercator.y(center.lat) * world - height / 2

    /** Pikselen i vinduet for et punkt. */
    fun toScreen(point: GeoPoint): Pair<Double, Double> =
        WebMercator.x(point.lon) * world - left to WebMercator.y(point.lat) * world - top

    /** Punktet under pikselen ([sx], [sy]) i vinduet. */
    fun toGeo(sx: Double, sy: Double): GeoPoint = WebMercator.toPoint((left + sx) / world, (top + sy) / world)

    /** Rektangelet [bounds] i vinduets piksler. */
    fun toScreen(bounds: GeoBounds): ScreenRect {
        val x0 = WebMercator.x(bounds.west) * world - left
        val x1 = WebMercator.x(bounds.east) * world - left
        val y0 = WebMercator.y(bounds.north) * world - top
        val y1 = WebMercator.y(bounds.south) * world - top
        return ScreenRect(x0, y0, x1 - x0, y1 - y0)
    }

    /** Flyttet [dx], [dy] piksler: innholdet følger fingeren, så midten går motsatt vei. */
    fun panBy(dx: Double, dy: Double): GeoViewport = copy(center = toGeo(width / 2 - dx, height / 2 - dy))

    /** Zoomet til [newZoom] slik at punktet under ([sx], [sy]) blir liggende under samme piksel. */
    fun zoomAround(newZoom: Double, sx: Double, sy: Double): GeoViewport {
        val anchor = toGeo(sx, sy)
        val zoomed = copy(zoom = newZoom)
        val (ax, ay) = zoomed.toScreen(anchor)
        return zoomed.panBy(sx - ax, sy - ay)
    }

    /** Meter på bakken per piksel midt i vinduet. */
    val metersPerPixel: Double get() = WebMercator.metersPerPixel(center.lat, zoom, tileSize)

    /** Nivået flisene hentes fra: nærmeste hele zoomnivå, innenfor [minZoom]–[maxZoom]. */
    fun tileZoom(minZoom: Int, maxZoom: Int): Int = round(zoom).toInt().coerceIn(minZoom, maxZoom)

    /**
     * Flisene som synes på [tileZoom], med plasseringen i vinduet. Kantene er avrundet til hele piksler
     * slik at naboflisene møtes uten en lys strek mellom seg.
     */
    fun tiles(minZoom: Int, maxZoom: Int): List<PlacedTile> {
        val z = tileZoom(minZoom, maxZoom)
        val count = 1 shl z
        val tilePixels = world / count
        val firstX = floor(left / tilePixels).toInt()
        val lastX = floor((left + width) / tilePixels).toInt()
        val firstY = floor(top / tilePixels).toInt().coerceAtLeast(0)
        val lastY = floor((top + height) / tilePixels).toInt().coerceAtMost(count - 1)
        return buildList {
            for (ty in firstY..lastY) for (tx in firstX..lastX) {
                // Verden gjentar seg mot øst og vest.
                val wrapped = ((tx % count) + count) % count
                val copy = floor(tx.toDouble() / count).toInt()
                val x0 = round(tx * tilePixels - left)
                val y0 = round(ty * tilePixels - top)
                val x1 = round((tx + 1) * tilePixels - left)
                val y1 = round((ty + 1) * tilePixels - top)
                add(PlacedTile(z, wrapped, ty, copy, ScreenRect(x0, y0, x1 - x0, y1 - y0)))
            }
        }
    }
}

/** Et rektangel i vinduets piksler. */
data class ScreenRect(val left: Double, val top: Double, val width: Double, val height: Double) {
    val right get() = left + width
    val bottom get() = top + height

    fun contains(x: Double, y: Double) = x in left..right && y in top..bottom

    fun intersects(width: Double, height: Double) = right >= 0 && bottom >= 0 && left <= width && top <= height
}

/** Flisen z/x/y, og hvor den står i vinduet. [copy] skiller kopiene av verden når den gjentar seg. */
data class PlacedTile(val z: Int, val x: Int, val y: Int, val copy: Int, val rect: ScreenRect) {
    /** Bildet: det samme for alle kopiene. */
    val imageKey get() = tileKey(z, x, y)
    val key get() = "$z/$x/$y/$copy"
}

internal fun tileKey(z: Int, x: Int, y: Int) = "$z/$x/$y"

/** En målestokk: [meters] på bakken er [pixels] lang. [label] er «500 m» eller «2 km». */
data class ScaleBar(val meters: Double, val pixels: Double) {
    val label: String
        get() = if (meters >= 1000) "${formatNumber(meters / 1000)} km" else "${formatNumber(meters)} m"

    companion object {
        /**
         * Den lengste runde avstanden (1, 2 eller 5 ganger en tierpotens) som får plass på [maxPixels]
         * når én piksel er [metersPerPixel] meter.
         */
        fun fitting(metersPerPixel: Double, maxPixels: Double): ScaleBar {
            val maxMeters = metersPerPixel * maxPixels
            val power = 10.0.pow(floor(log10(maxMeters)))
            val meters = listOf(5.0, 2.0, 1.0).map { it * power }.first { it <= maxMeters }
            return ScaleBar(meters, meters / metersPerPixel)
        }

        private fun formatNumber(value: Double): String =
            if (value >= 1 && value == floor(value)) value.toLong().toString() else value.toString()
    }
}
