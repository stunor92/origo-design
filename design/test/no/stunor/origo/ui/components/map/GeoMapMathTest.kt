package no.stunor.origo.ui.components.map

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeoMapMathTest {
    private fun near(expected: Double, actual: Double, tolerance: Double = 1e-6) =
        assertTrue(abs(expected - actual) < tolerance, "ventet $expected, fikk $actual")

    @Test
    fun `målestokken er en rund avstand som får plass`() {
        val bar = ScaleBar.fitting(metersPerPixel = 3.7, maxPixels = 96.0)
        assertEquals(200.0, bar.meters)
        near(200.0 / 3.7, bar.pixels)
        assertEquals("200 m", bar.label)
    }

    @Test
    fun `lange avstander står i kilometer`() {
        assertEquals("2 km", ScaleBar.fitting(metersPerPixel = 30.0, maxPixels = 96.0).label)
        assertEquals("5 km", ScaleBar.fitting(metersPerPixel = 60.0, maxPixels = 96.0).label)
        assertEquals("10 m", ScaleBar.fitting(metersPerPixel = 0.15, maxPixels = 96.0).label)
    }

    @Test
    fun `en meter per piksel ved ekvator er omkretsen delt på verden`() {
        near(WebMercator.EQUATOR_METERS / 256.0, WebMercator.metersPerPixel(0.0, 0.0))
        // Halvparten ved 60 grader nord.
        near(WebMercator.metersPerPixel(0.0, 10.0) / 2, WebMercator.metersPerPixel(60.0, 10.0), 1e-6)
    }

    @Test
    fun `på en tett skjerm dekker en flis flere piksler og samme zoomnivå`() {
        val sharp = GeoViewport(GeoPoint(60.39, 5.32), 12.0, 1600.0, 1200.0, tileSize = 512.0)
        val tiles = sharp.tiles(minZoom = 0, maxZoom = 19)
        assertTrue(tiles.all { it.z == 12 })
        near(512.0, tiles.first().rect.width, 1.0)
    }

    @Test
    fun `naboflisene møtes uten glipe`() {
        val viewport = GeoViewport(GeoPoint(60.39, 5.32), 10.37, 801.0, 599.0)
        val tiles = viewport.tiles(minZoom = 0, maxZoom = 19)
        val row = tiles.filter { it.y == tiles.first().y }.sortedBy { it.rect.left }
        row.zipWithNext().forEach { (a, b) -> assertEquals(a.rect.right, b.rect.left) }
    }

    @Test
    fun `en flis som ikke er lastet får den lastede flisen over seg forstørret`() {
        val viewport = GeoViewport(GeoPoint(60.39, 5.32), 12.0, 512.0, 512.0)
        val tiles = viewport.tiles(minZoom = 0, maxZoom = 19)
        val first = tiles.first()
        val parent = tileKey(11, first.x / 2, first.y / 2)
        val fallback = fallbackTiles(tiles, { it == parent }, minZoom = 0, maxZoom = 19)
        val drawn = fallback.single { it.imageKey == parent }
        near(first.rect.width * 2, drawn.rect.width, 1.0)
        // Foreldreflisen dekker barnet der det står.
        assertTrue(drawn.rect.left <= first.rect.left + 1e-6 && drawn.rect.right >= first.rect.right - 1e-6)
        assertTrue(drawn.rect.top <= first.rect.top + 1e-6 && drawn.rect.bottom >= first.rect.bottom - 1e-6)
    }

    @Test
    fun `uten flisen over brukes de fire under forminsket`() {
        val viewport = GeoViewport(GeoPoint(60.39, 5.32), 12.0, 512.0, 512.0)
        val tile = viewport.tiles(minZoom = 0, maxZoom = 19).first()
        val children = (0..1).flatMap { dy -> (0..1).map { dx -> tileKey(13, tile.x * 2 + dx, tile.y * 2 + dy) } }.toSet()
        val fallback = fallbackTiles(listOf(tile), { it in children }, minZoom = 0, maxZoom = 19)
        assertEquals(children, fallback.map { it.imageKey }.toSet())
        fallback.forEach { near(tile.rect.width / 2, it.rect.width, 1e-6) }
    }

    @Test
    fun `en lastet flis trenger ingen reserve`() {
        val viewport = GeoViewport(GeoPoint(60.39, 5.32), 12.0, 512.0, 512.0)
        val tiles = viewport.tiles(minZoom = 0, maxZoom = 19)
        assertTrue(fallbackTiles(tiles, { true }, minZoom = 0, maxZoom = 19).isEmpty())
    }

    @Test
    fun `løypelinjen stopper ved postringen i hver ende`() {
        val (a, b) = trimmed(Offset(0f, 0f), Offset(100f, 0f), gap = 14f)!!
        assertEquals(Offset(14f, 0f), a)
        assertEquals(Offset(86f, 0f), b)
        assertEquals(null, trimmed(Offset(0f, 0f), Offset(20f, 0f), gap = 14f), "for kort til å synes")
    }

    @Test
    fun `rektangelet rundt punktene`() {
        val bounds = GeoBounds.of(listOf(GeoPoint(60.0, 5.0), GeoPoint(61.0, 4.0), GeoPoint(60.5, 6.0)))
        assertEquals(GeoBounds(north = 61.0, south = 60.0, east = 6.0, west = 4.0), bounds)
    }
}
