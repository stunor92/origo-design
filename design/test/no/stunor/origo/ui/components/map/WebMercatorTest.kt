package no.stunor.origo.ui.components.map

import kotlin.math.abs
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WebMercatorTest {
    private fun near(expected: Double, actual: Double, tolerance: Double = 1e-6) =
        assertTrue(abs(expected - actual) < tolerance, "ventet $expected, fikk $actual")

    @Test
    fun `nullmeridianen og ekvator er midt i verden`() {
        near(0.5, WebMercator.x(0.0))
        near(0.5, WebMercator.y(0.0))
        near(0.0, WebMercator.x(-180.0))
        near(0.0, WebMercator.y(WebMercator.MAX_LAT), 1e-6)
    }

    @Test
    fun `fram og tilbake gir samme punkt`() {
        val bergen = GeoPoint(60.39, 5.32)
        val back = WebMercator.toPoint(WebMercator.x(bergen.lon), WebMercator.y(bergen.lat))
        near(bergen.lat, back.lat)
        near(bergen.lon, back.lon)
    }

    @Test
    fun `midten av vinduet er senteret`() {
        val center = GeoPoint(60.39, 5.32)
        val viewport = GeoViewport(center, 12.0, 800.0, 600.0)
        val (x, y) = viewport.toScreen(center)
        near(400.0, x)
        near(300.0, y)
        val geo = viewport.toGeo(400.0, 300.0)
        near(center.lat, geo.lat)
        near(center.lon, geo.lon)
    }

    @Test
    fun `å dra flytter innholdet med fingeren`() {
        val viewport = GeoViewport(GeoPoint(60.0, 5.0), 10.0, 800.0, 600.0)
        val point = viewport.toGeo(100.0, 100.0)
        val (x, y) = viewport.panBy(50.0, -20.0).toScreen(point)
        near(150.0, x, 1e-6)
        near(80.0, y, 1e-6)
    }

    @Test
    fun `zoom holder punktet under musa i ro`() {
        val viewport = GeoViewport(GeoPoint(60.0, 5.0), 10.0, 800.0, 600.0)
        val under = viewport.toGeo(200.0, 450.0)
        val zoomed = viewport.zoomAround(12.5, 200.0, 450.0)
        val (x, y) = zoomed.toScreen(under)
        near(200.0, x, 1e-6)
        near(450.0, y, 1e-6)
        assertEquals(12.5, zoomed.zoom)
    }

    @Test
    fun `zoom som passer viser hele rektangelet`() {
        val bounds = GeoBounds(north = 60.45, south = 60.35, east = 5.40, west = 5.20)
        val zoom = WebMercator.zoomToFit(bounds, 800.0, 600.0, padding = 24.0)
        val rect = GeoViewport(bounds.center, zoom, 800.0, 600.0).toScreen(bounds)
        assertTrue(rect.left >= 24.0 - 1e-6 && rect.right <= 776.0 + 1e-6, "$rect")
        assertTrue(rect.top >= 24.0 - 1e-6 && rect.bottom <= 576.0 + 1e-6, "$rect")
        // Og den lengste siden fyller vinduet.
        assertTrue(abs(rect.width - 752.0) < 1e-6 || abs(rect.height - 552.0) < 1e-6, "$rect")
    }

    @Test
    fun `flisene dekker vinduet på nærmeste hele zoomnivå`() {
        val viewport = GeoViewport(GeoPoint(60.39, 5.32), 10.4, 800.0, 600.0)
        val tiles = viewport.tiles(minZoom = 3, maxZoom = 18)
        assertTrue(tiles.all { it.z == 10 })
        val size = tiles.first().rect.width
        near(256.0 * 2.0.pow(0.4), size, 1.0)
        assertTrue(tiles.minOf { it.rect.left } <= 0.0 && tiles.maxOf { it.rect.right } >= 800.0)
        assertTrue(tiles.minOf { it.rect.top } <= 0.0 && tiles.maxOf { it.rect.bottom } >= 600.0)
        assertEquals(tiles.size, tiles.map { it.key }.toSet().size)
    }

    @Test
    fun `verden gjentar seg når den er smalere enn vinduet`() {
        val viewport = GeoViewport(GeoPoint(0.0, 0.0), 1.0, 1600.0, 512.0)
        val tiles = viewport.tiles(minZoom = 0, maxZoom = 18)
        assertTrue(tiles.all { it.x in 0..1 })
        assertEquals(tiles.size, tiles.map { it.key }.toSet().size, "kopiene har hver sin nøkkel")
    }

    @Test
    fun `et trykk treffer innenfor omrisset og ikke i hjørnet av rammen`() {
        val triangle = listOf(0.0 to 0.0, 100.0 to 0.0, 0.0 to 100.0)
        assertTrue(insidePolygon(triangle, 10.0, 10.0))
        assertTrue(!insidePolygon(triangle, 90.0, 90.0))
        assertTrue(!insidePolygon(triangle, -1.0, 50.0))
    }
}
