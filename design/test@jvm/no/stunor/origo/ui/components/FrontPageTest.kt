package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class FrontPageTest {

    private fun layoutAt(width: Int): Map<String, DpRect> {
        val bounds = mutableMapOf<String, DpRect>()
        runSkikoComposeUiTest(size = Size(width.toFloat(), 1200f)) {
            setContent {
                OriGoTheme(darkTheme = false, brand = OriBrand.Organiser) {
                    FrontPage(
                        highlight = { Box(Modifier.fillMaxWidth().height(160.dp).testTag("highlight")) },
                        side = { Box(Modifier.fillMaxWidth().height(100.dp).testTag("side")) },
                    ) { Box(Modifier.fillMaxWidth().height(300.dp).testTag("content")) }
                }
            }
            for (tag in listOf("highlight", "side", "content", FRONT_PAGE_HERO_TAG)) bounds[tag] = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        }
        return bounds
    }

    @Test
    fun aPhoneShowsEverythingBelowEachOtherWithTheCardOverTheImage() {
        val at = layoutAt(390)
        assertTrue(at.getValue("highlight").top < at.getValue(FRONT_PAGE_HERO_TAG).bottom)
        assertTrue(at.getValue("side").top >= at.getValue("highlight").bottom)
        assertTrue(at.getValue("content").top >= at.getValue("side").bottom)
    }

    @Test
    fun aStandingTabletHasTheCardAndTheSideBesideEachOther() {
        val at = layoutAt(800)
        assertTrue(at.getValue("side").left >= at.getValue("highlight").right)
        assertTrue(at.getValue("content").top >= at.getValue("side").bottom)
    }

    @Test
    fun aLyingTabletHasTheContentToTheLeft() {
        val at = layoutAt(1180)
        assertTrue(at.getValue("content").right <= at.getValue("highlight").left)
        assertTrue(at.getValue("side").top >= at.getValue("highlight").bottom)
    }

    @Test
    fun tilesThatDoNotFitAreBehindMore() = runSkikoComposeUiTest(size = Size(390f, 600f)) {
        var more = 0
        setContent {
            OriGoTheme(darkTheme = false) {
                ShortcutTiles(List(6) { ShortcutTile(OrigoIcons.Event, "$it", {}, tag = "tile-$it") }, onMore = { more++ })
            }
        }
        onNodeWithTag("tile-2").assertExists()
        onNodeWithTag("tile-3").assertDoesNotExist()
        onNodeWithTag(SHORTCUT_TILES_MORE_TAG).performClick()
        assertEquals(1, more)
    }

    @Test
    fun aPromptWithoutAnActionHasNoButton() = runSkikoComposeUiTest(size = Size(390f, 600f)) {
        setContent { OriGoTheme(darkTheme = false) { PromptCard(OrigoIcons.Club, "No club", "Files of your club are here.") } }
        onNodeWithTag(PROMPT_CARD_ACTION_TAG).assertDoesNotExist()
    }
}
