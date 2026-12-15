package no.stunor.origo.ui.components.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.OriGoTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GeoMapTest {
    private val bergen = GeoPoint(60.39, 5.32)

    @Test
    fun zoomButtonsZoomOneLevelAroundTheCentre() = runComposeUiTest {
        val state = GeoMapState(bergen, 10.0)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp)) } }
        onNodeWithTag(GeoMapTags.ZOOM_IN).performClick()
        waitForIdle()
        assertTrue(abs(state.zoom - 11.0) < 0.01, "zoom ${state.zoom}")
        assertTrue(abs(state.center.lat - bergen.lat) < 1e-6 && abs(state.center.lon - bergen.lon) < 1e-6)
        onNodeWithTag(GeoMapTags.ZOOM_OUT).performClick()
        onNodeWithTag(GeoMapTags.ZOOM_OUT).performClick()
        waitForIdle()
        assertTrue(abs(state.zoom - 9.0) < 0.01, "zoom ${state.zoom}")
    }

    @Test
    fun zoomInStopsAtTheDeepestLevel() = runComposeUiTest {
        val state = GeoMapState(bergen, 18.0)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp), maxZoom = 18.0) } }
        onNodeWithTag(GeoMapTags.ZOOM_IN).assertIsNotEnabled()
    }

    @Test
    fun fitCentresInThePartNotCoveredByTheContentPadding() = runComposeUiTest {
        val state = GeoMapState(bergen, 4.0)
        val bounds = GeoBounds(north = 60.40, south = 60.38, west = 5.30, east = 5.34)
        setContent {
            OriGoTheme(darkTheme = false) {
                // I en Box: vinduet ville ellers strukket kartet til sin egen størrelse.
                Box { GeoMap(state, Modifier.size(400.dp, 300.dp), contentPadding = PaddingValues(end = 200.dp)) }
            }
        }
        state.fit(bounds, padding = 0.dp)
        waitForIdle()
        val viewport = state.viewport!!
        val (x, y) = viewport.toScreen(bounds.center)
        // Midt i de 200 dp til venstre, og midt i høyden.
        assertTrue(abs(x - viewport.width / 4) < 1.0, "x $x av ${viewport.width}")
        assertTrue(abs(y - viewport.height / 2) < 1.0, "y $y av ${viewport.height}")
        val (east, _) = viewport.toScreen(GeoPoint(bounds.center.lat, bounds.east))
        assertTrue(east <= viewport.width / 2 + 1.0, "østkanten $east")
    }

    @Test
    fun zoomButtonsMoveInsideTheContentPadding() = runComposeUiTest {
        val state = GeoMapState(bergen, 10.0)
        setContent {
            OriGoTheme(darkTheme = false) {
                // I en Box: vinduet ville ellers strukket kartet til sin egen størrelse.
                Box { GeoMap(state, Modifier.size(400.dp, 300.dp), contentPadding = PaddingValues(end = 200.dp)) }
            }
        }
        val button = onNodeWithTag(GeoMapTags.ZOOM_IN).getBoundsInRoot()
        assertTrue(button.right <= 200.dp, "knappen slutter ved ${button.right}")
    }

    @Test
    fun scaleBarAndAttributionAreShown() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp)) } }
        onNodeWithTag(GeoMapTags.SCALE_BAR).assertIsDisplayed()
        onNodeWithTag(GeoMapTags.ATTRIBUTION).assertIsDisplayed()
    }

    @Test
    fun withoutTilesTheAttributionIsGone() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp), showTiles = false) } }
        onNodeWithTag(GeoMapTags.ATTRIBUTION).assertDoesNotExist()
        onNodeWithTag(GeoMapTags.SCALE_BAR).assertIsDisplayed()
    }

    @Test
    fun drawLayerGetsTheViewportOfTheMap() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        var drawn: GeoViewport? = null
        setContent {
            OriGoTheme(darkTheme = false) {
                GeoMap(state, Modifier.size(400.dp, 300.dp), drawLayer = { drawn = it })
            }
        }
        waitForIdle()
        val viewport = drawn
        assertNotEquals(null, viewport)
        assertEquals(state.viewport, viewport)
        val (x, y) = viewport!!.toScreen(bergen)
        assertTrue(abs(x - viewport.width / 2) < 0.5 && abs(y - viewport.height / 2) < 0.5, "$x $y")
    }

    @Test
    fun hoverGivesThePointerAndNullWhenItLeaves() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        val seen = mutableListOf<Offset?>()
        setContent {
            OriGoTheme(darkTheme = false) {
                GeoMap(state, Modifier.size(400.dp, 300.dp), zoomButtons = false, onHover = { seen += it })
            }
        }
        onNodeWithTag(GeoMapTags.MAP).performMouseInput {
            moveTo(Offset(100f, 80f))
            moveTo(Offset(120f, 90f))
            exit()
        }
        waitForIdle()
        assertEquals(Offset(120f, 90f), seen.lastOrNull { it != null })
        assertEquals(null, seen.last())
    }

    @Test
    fun dragMovesTheMap() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp), zoomButtons = false) } }
        onNodeWithTag(GeoMapTags.MAP).performTouchInput { swipe(Offset(300f, 150f), Offset(100f, 150f), durationMillis = 400) }
        waitForIdle()
        // Innholdet følger fingeren mot vest, så midten går mot øst.
        assertTrue(state.center.lon > bergen.lon, "lon ${state.center.lon}")
    }

    @Test
    fun tapGivesThePointUnderTheFinger() = runComposeUiTest {
        val state = GeoMapState(bergen, 12.0)
        var picked: GeoPoint? = null
        setContent {
            OriGoTheme(darkTheme = false) {
                GeoMap(state, Modifier.size(400.dp, 300.dp), zoomButtons = false, scaleBar = false, onMapClick = { picked = it })
            }
        }
        onNodeWithTag(GeoMapTags.MAP).performClick()
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        val point = picked
        assertNotEquals(null, point)
        assertTrue(abs(point!!.lat - bergen.lat) < 1e-3 && abs(point.lon - bergen.lon) < 1e-3, "$point")
    }

    @Test
    fun fitShowsTheWholeBounds() = runComposeUiTest {
        val state = GeoMapState(bergen, 4.0)
        val bounds = GeoBounds(north = 60.45, south = 60.35, east = 5.40, west = 5.20)
        state.fit(bounds)
        setContent { OriGoTheme(darkTheme = false) { GeoMap(state, Modifier.size(400.dp, 300.dp)) } }
        waitForIdle()
        val vp = state.viewport!!
        val rect = vp.toScreen(bounds)
        assertTrue(rect.left >= 0 && rect.right <= vp.width && rect.top >= 0 && rect.bottom <= vp.height, "$rect")
        assertEquals(bounds.center.lat, state.center.lat, 1e-6)
    }
}
