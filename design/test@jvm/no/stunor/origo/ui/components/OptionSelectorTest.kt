package no.stunor.origo.ui.components
import no.stunor.origo.ui.icons.OrigoIcons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class OptionSelectorTest {

    private enum class Mode { SEARCH, ESCAN, MANUAL }

    private fun options(vararg modes: Mode) =
        modes.map { SelectorOption(value = it, label = it.name, testTag = "opt:${it.name}") }

    @Test
    fun segmentedRendersOneSegmentPerOptionAndSwitches() = runComposeUiTest {
        var selected by mutableStateOf(Mode.SEARCH)
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN, Mode.MANUAL),
                    selected = selected,
                    onSelect = { selected = it },
                    style = OptionSelectorStyle.Segmented,
                )
            }
        }
        onNodeWithTag("opt:SEARCH").assertIsDisplayed().assertIsSelected()
        onNodeWithTag("opt:MANUAL").performClick()
        onNodeWithTag("opt:MANUAL").assertIsSelected()
    }

    /** Et nedtonet segment synes, men kan ikke velges — metoden plattformen ikke kan, i «Utstyr». */
    @Test
    fun a_disabled_segment_cannot_be_chosen() = runComposeUiTest {
        var chosen: Mode? = null
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = listOf(
                        SelectorOption(Mode.SEARCH, "SEARCH", testTag = "opt:SEARCH"),
                        SelectorOption(Mode.ESCAN, "ESCAN", testTag = "opt:ESCAN", enabled = false),
                    ),
                    selected = Mode.SEARCH,
                    onSelect = { chosen = it },
                    style = OptionSelectorStyle.Segmented,
                )
            }
        }
        onNodeWithTag("opt:ESCAN").assertIsDisplayed().assertIsNotEnabled()
        onNodeWithTag("opt:ESCAN").performClick()
        assertEquals(null, chosen)
    }

    @Test
    fun tabsRenderOneTabPerOptionAndSwitch() = runComposeUiTest {
        var selected by mutableStateOf(Mode.SEARCH)
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN, Mode.MANUAL),
                    selected = selected,
                    onSelect = { selected = it },
                    style = OptionSelectorStyle.Tabs,
                )
            }
        }
        onNodeWithTag("opt:SEARCH").assertIsDisplayed().assertIsSelected()
        onNodeWithTag("opt:ESCAN").performClick()
        onNodeWithTag("opt:ESCAN").assertIsSelected()
        onAllNodesWithTag("opt:CAMERA").assertCountEquals(0)
    }

    @Test
    fun singleOptionRendersNothing() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Tabs,
                )
            }
        }
        onAllNodesWithTag("opt:SEARCH").assertCountEquals(0)
    }

    @Test
    fun singleOptionStillRendersWhenHidingIsTurnedOff() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Segmented,
                    hideWhenSingle = false,
                )
            }
        }
        onNodeWithTag("opt:SEARCH").assertIsDisplayed()
    }

    /** Handlingen er den eneste veien til flere valg, så raden må fram selv om den er tom. */
    @Test
    fun actionKeepsTheRowAliveAndIsNeverSelected() = runComposeUiTest {
        var added = 0
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(),
                    selected = null,
                    onSelect = {},
                    style = OptionSelectorStyle.Tabs,
                    action = SelectorAction(
                        icon = OrigoIcons.Plus,
                        contentDescription = "legg til",
                        onClick = { added++ },
                        testTag = "opt:add",
                    ),
                )
            }
        }
        onNodeWithTag("opt:add").assertIsDisplayed().assertIsNotSelected()
        onNodeWithTag("opt:add").performClick()
        assertEquals(1, added)
    }

    /** Ett valg pluss en handling: valget skal fortsatt vises, i motsetning til uten handling. */
    @Test
    fun actionOverridesHideWhenSingle() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Tabs,
                    action = SelectorAction(
                        icon = OrigoIcons.Plus,
                        contentDescription = "legg til",
                        onClick = {},
                        testTag = "opt:add",
                    ),
                )
            }
        }
        onNodeWithTag("opt:SEARCH").assertIsDisplayed()
        onNodeWithTag("opt:add").assertIsDisplayed()
    }

    /**
     * En løpsdagsvelger for et ukesløp får ikke plass på en telefon. Da skal raden rulle, og hver
     * eneste løpsdag skal fortsatt være mulig å nå og velge.
     */
    @Test
    fun manyTabsStayReachableAndSelectable() = runComposeUiTest {
        val stages = (1..12).map { "Etapp $it" }
        var selected by mutableStateOf(stages[9])
        setContent {
            OriGoTheme {
                Box(modifier = Modifier.width(320.dp)) {
                    OptionSelector(
                        options = stages.map { SelectorOption(value = it, label = it, testTag = "opt:$it") },
                        selected = selected,
                        onSelect = { selected = it },
                        style = OptionSelectorStyle.Tabs,
                    )
                }
            }
        }
        onNodeWithTag("opt:Etapp 10").assertIsSelected()
        onNodeWithTag("opt:Etapp 12").performScrollTo().assertIsDisplayed()
        onNodeWithTag("opt:Etapp 1").performScrollTo().assertIsDisplayed().performClick()
        onNodeWithTag("opt:Etapp 1").assertIsSelected()
    }

    /** Får fanene plass, deler de bredden likt — da er alle synlige uten å rulle. */
    @Test
    fun fewTabsAreAllVisibleWithoutScrolling() = runComposeUiTest {
        val stages = listOf("Etapp 1", "Etapp 2", "Etapp 3")
        setContent {
            OriGoTheme {
                Box(modifier = Modifier.width(600.dp)) {
                    OptionSelector(
                        options = stages.map { SelectorOption(value = it, label = it, testTag = "opt:$it") },
                        selected = stages.first(),
                        onSelect = {},
                        style = OptionSelectorStyle.Tabs,
                    )
                }
            }
        }
        stages.forEach { onNodeWithTag("opt:$it").assertIsDisplayed() }
    }

    /** Etappevelgeren er en segmentrad, og et ukesløp må rulle der slik fanene gjorde. */
    @Test
    fun manySegmentsStayReachableAndSelectable() = runComposeUiTest {
        val stages = (1..12).map { "Etapp $it" }
        var selected by mutableStateOf(stages[9])
        setContent {
            OriGoTheme {
                Box(modifier = Modifier.width(320.dp)) {
                    OptionSelector(
                        options = stages.map { SelectorOption(value = it, label = it, testTag = "opt:$it") },
                        selected = selected,
                        onSelect = { selected = it },
                        style = OptionSelectorStyle.Segmented,
                    )
                }
            }
        }
        onNodeWithTag("opt:Etapp 10").assertIsSelected()
        onNodeWithTag("opt:Etapp 12").performScrollTo().assertIsDisplayed()
        onNodeWithTag("opt:Etapp 1").performScrollTo().assertIsDisplayed().performClick()
        onNodeWithTag("opt:Etapp 1").assertIsSelected()
    }

    /** Får segmentene plass, deler de bredden likt — da er alle synlige uten å rulle. */
    @Test
    fun fewSegmentsAreAllVisibleWithoutScrolling() = runComposeUiTest {
        val stages = listOf("Etapp 1", "Etapp 2", "Etapp 3")
        setContent {
            OriGoTheme {
                Box(modifier = Modifier.width(600.dp)) {
                    OptionSelector(
                        options = stages.map { SelectorOption(value = it, label = it, testTag = "opt:$it") },
                        selected = stages.first(),
                        onSelect = {},
                        style = OptionSelectorStyle.Segmented,
                    )
                }
            }
        }
        stages.forEach { onNodeWithTag("opt:$it").assertIsDisplayed() }
    }

    @Test
    fun optionsFitOnlyWhenEveryOptionGetsItsShareOfTheWidth() {
        fun fits(widest: Int, count: Int) =
            optionsFitInRow(widest.dp, optionCount = count, chrome = 32.dp, available = 400.dp)

        assertTrue(fits(widest = 60, count = 3))
        assertFalse(fits(widest = 60, count = 12))
        // Bredden deles likt, så det bredeste valget avgjør for alle.
        assertFalse(fits(widest = 200, count = 2))
        assertFalse(fits(widest = 40, count = 0))
        // En rad som ikke får plass ruller på sin egen bredde, og den er summen av valgene.
        assertEquals(276.dp, rowWidthForOptions(60.dp, optionCount = 3, chrome = 32.dp))
    }

    @Test
    fun unknownSelectionRendersNothing() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN),
                    selected = Mode.MANUAL,
                    onSelect = {},
                    style = OptionSelectorStyle.Tabs,
                )
            }
        }
        onAllNodesWithTag("opt:SEARCH").assertCountEquals(0)
    }

    /** Etappefanene: «Etappe 1» der det er plass, «E1» på en smal skjerm — aldri en rullende pille. */
    private fun legs() = (1..3).map { leg ->
        SelectorOption(value = leg, label = "Etappe nummer $leg i stafettlaget", shortLabel = "E$leg", testTag = "leg:$leg")
    }

    @Test
    fun segmentedKeepsFullLabelsWhenTheyFit() = runComposeUiTest {
        setContent {
            OriGoTheme {
                Box(Modifier.width(1200.dp)) {
                    OptionSelector(options = legs(), selected = 1, onSelect = {}, style = OptionSelectorStyle.Segmented)
                }
            }
        }
        onNodeWithText("Etappe nummer 2 i stafettlaget").assertExists()
        onAllNodesWithText("E2").assertCountEquals(0)
    }

    @Test
    fun segmentedSwitchesToShortLabelsWhenCramped() = runComposeUiTest {
        setContent {
            OriGoTheme {
                // Den ytre boksen slipper vinduets minstebredde, så den indre faktisk blir smal.
                Box {
                    Box(Modifier.width(260.dp)) {
                        OptionSelector(options = legs(), selected = 1, onSelect = {}, style = OptionSelectorStyle.Segmented)
                    }
                }
            }
        }
        onNodeWithText("E2").assertExists()
        // Skjermleseren får fortsatt den fulle etiketten.
        onNodeWithContentDescription("Etappe nummer 2 i stafettlaget").assertExists()
        onNodeWithTag("leg:3").assertIsDisplayed()
    }

    /** Fanene i «Klasser og løyper» på en telefon: ikoner for de andre, og alt synlig uten å rulle. */
    @Test
    fun crampedSegmentsWithIconsShowEveryOptionWithoutScrolling() = runComposeUiTest {
        val labels = listOf("Fordel klasser", "Klasser", "Løyper", "Poster")
        var selected by mutableStateOf("Klasser")
        setContent {
            OriGoTheme {
                Box {
                    Box(Modifier.width(300.dp)) {
                        OptionSelector(
                            options = labels.map { SelectorOption(it, it, icon = OrigoIcons.Map, testTag = "opt:$it") },
                            selected = selected,
                            onSelect = { selected = it },
                            style = OptionSelectorStyle.Segmented,
                            compactWhenCramped = true,
                        )
                    }
                }
            }
        }
        labels.forEach { onNodeWithTag("opt:$it").assertIsDisplayed() }
        onNodeWithTag("opt:Løyper").assert(hasContentDescription("Løyper"))
        onNodeWithTag("opt:Fordel klasser").performClick()
        onNodeWithTag("opt:Fordel klasser").assertIsSelected()
        labels.forEach { onNodeWithTag("opt:$it").assertIsDisplayed() }
    }

    @Test
    fun compactSegmentsGiveTheNameTheWidthItNeeds() {
        // Alle får en lik andel når navnene får plass i den.
        assertEquals(CompactSegments(100.dp, 100.dp, 300.dp), compactSegments(40.dp, 60.dp, 3, 300.dp))
        // Ellers får det valgte plass til det bredeste navnet, og ikonene deler resten.
        assertEquals(CompactSegments(132.dp, 56.dp, 300.dp), compactSegments(40.dp, 100.dp, 4, 300.dp))
        // Ikonene blir aldri smalere enn en trykkflate; da ruller raden.
        assertEquals(CompactSegments(132.dp, 48.dp, 372.dp), compactSegments(100.dp, 100.dp, 6, 300.dp))
    }

    @Test
    fun groupedTabsShowEachHeadingOnceAndReadTheGroupOnEveryOption() = runComposeUiTest {
        val grouped = listOf(
            SelectorOption(value = "a", label = "Post 31", testTag = "opt:a", group = "Etappe 1"),
            SelectorOption(value = "b", label = "Veksling 1", testTag = "opt:b", group = "Etappe 1"),
            SelectorOption(value = "c", label = "Post 31", testTag = "opt:c", group = "Etappe 2"),
            SelectorOption(value = "d", label = "Mål", testTag = "opt:d", group = "Etappe 2"),
        )
        var selected by mutableStateOf("a")
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = grouped,
                    selected = selected,
                    onSelect = { selected = it },
                    style = OptionSelectorStyle.Tabs,
                )
            }
        }
        onAllNodesWithTag(selectorGroupHeadingTag("opt:a"), useUnmergedTree = true).assertCountEquals(1)
        onAllNodesWithTag(selectorGroupHeadingTag("opt:b"), useUnmergedTree = true).assertCountEquals(0)
        onAllNodesWithTag(selectorGroupHeadingTag("opt:c"), useUnmergedTree = true).assertCountEquals(1)
        // Samme «Post 31» står på to etapper; skjermleseren skiller dem på gruppen.
        onNodeWithTag("opt:c").assert(hasContentDescription("Etappe 2", substring = true))
        onNodeWithTag("opt:b").assert(hasContentDescription("Etappe 1", substring = true))
        onNodeWithTag("opt:d").performClick()
        onNodeWithTag("opt:d").assertIsSelected()
        assertEquals("d", selected)
    }

    @Test
    fun ungroupedTabsHaveNoHeadings() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Tabs,
                )
            }
        }
        onAllNodesWithTag(selectorGroupHeadingTag("opt:SEARCH"), useUnmergedTree = true).assertCountEquals(0)
    }
    @Test
    fun chipsRenderOneChipPerOptionAndSwitch() = runComposeUiTest {
        var selected by mutableStateOf(Mode.SEARCH)
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN, Mode.MANUAL),
                    selected = selected,
                    onSelect = { selected = it },
                    style = OptionSelectorStyle.Chips,
                )
            }
        }
        onNodeWithTag("opt:SEARCH").assertIsDisplayed().assertIsSelected()
        onNodeWithTag("opt:ESCAN").assertIsNotSelected()
        onNodeWithTag("opt:MANUAL").performClick()
        onNodeWithTag("opt:MANUAL").assertIsSelected()
        assertEquals(Mode.MANUAL, selected)
    }

    @Test
    fun singleChipRendersNothingUnlessHidingIsTurnedOff() = runComposeUiTest {
        var hide by mutableStateOf(true)
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Chips,
                    hideWhenSingle = hide,
                )
            }
        }
        onAllNodesWithTag("opt:SEARCH").assertCountEquals(0)
        hide = false
        onNodeWithTag("opt:SEARCH").assertIsDisplayed()
    }

    @Test
    fun chipsWithAnUnknownSelectionRenderNothing() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN),
                    selected = Mode.MANUAL,
                    onSelect = {},
                    style = OptionSelectorStyle.Chips,
                )
            }
        }
        onAllNodesWithTag("opt:SEARCH").assertCountEquals(0)
    }

    /**
     * Postene og vekslingene på en stafett får ikke plass på en telefon: raden ruller, og det valgte
     * valget er rullet fram uten at noen må lete etter det.
     */
    @Test
    fun manyChipsScrollTheSelectedOneIntoViewAndStayReachable() = runComposeUiTest {
        val posts = (1..12).map { "Post $it" }
        var selected by mutableStateOf(posts[10])
        setContent {
            OriGoTheme {
                Box {
                    Box(modifier = Modifier.width(320.dp)) {
                        OptionSelector(
                            options = posts.map { SelectorOption(value = it, label = it, testTag = "opt:$it") },
                            selected = selected,
                            onSelect = { selected = it },
                            style = OptionSelectorStyle.Chips,
                        )
                    }
                }
            }
        }
        onNodeWithTag("opt:Post 11").assertIsDisplayed().assertIsSelected()
        onNodeWithTag("opt:Post 1").assertIsNotDisplayed()
        onNodeWithTag("opt:Post 1").performScrollTo().assertIsDisplayed().performClick()
        onNodeWithTag("opt:Post 1").assertIsSelected()
    }

    @Test
    fun groupedChipsShowEachHeadingOnceAndReadTheGroupOnEveryOption() = runComposeUiTest {
        val grouped = listOf(
            SelectorOption(value = "a", label = "Post 31", testTag = "opt:a", group = "Etappe 1"),
            SelectorOption(value = "b", label = "Veksling 1", testTag = "opt:b", group = "Etappe 1"),
            SelectorOption(value = "c", label = "Post 31", testTag = "opt:c", group = "Etappe 2"),
            SelectorOption(value = "d", label = "Mål", testTag = "opt:d", group = "Etappe 2"),
        )
        var selected by mutableStateOf("a")
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = grouped,
                    selected = selected,
                    onSelect = { selected = it },
                    style = OptionSelectorStyle.Chips,
                )
            }
        }
        onAllNodesWithTag(selectorGroupHeadingTag("opt:a"), useUnmergedTree = true).assertCountEquals(1)
        onAllNodesWithTag(selectorGroupHeadingTag("opt:b"), useUnmergedTree = true).assertCountEquals(0)
        onAllNodesWithTag(selectorGroupHeadingTag("opt:c"), useUnmergedTree = true).assertCountEquals(1)
        onNodeWithTag("opt:c").assert(hasContentDescription("Etappe 2", substring = true))
        onNodeWithTag("opt:b").assert(hasContentDescription("Etappe 1", substring = true))
        onNodeWithTag("opt:d").performClick()
        onNodeWithTag("opt:d").assertIsSelected()
        assertEquals("d", selected)
    }

    @Test
    fun aChipThatIsVisibleStaysWhereItIsAndOneOutsideIsCentred() {
        // Synlig i sin helhet: raden står stille, så et trykk ikke flytter den.
        assertEquals(null, chipScrollTarget(left = 100, width = 80, viewport = 300, scroll = 0, maxScroll = 900))
        // Ute til høyre: midt i raden.
        assertEquals(490, chipScrollTarget(left = 600, width = 80, viewport = 300, scroll = 0, maxScroll = 900))
        // Delvis avkuttet til venstre teller som utenfor, men raden rulles ikke forbi starten.
        assertEquals(0, chipScrollTarget(left = 0, width = 80, viewport = 300, scroll = 40, maxScroll = 900))
        // Ikke forbi slutten heller.
        assertEquals(900, chipScrollTarget(left = 1150, width = 80, viewport = 300, scroll = 0, maxScroll = 900))
    }

    @Test
    fun ungroupedChipsHaveNoHeadings() = runComposeUiTest {
        setContent {
            OriGoTheme {
                OptionSelector(
                    options = options(Mode.SEARCH, Mode.ESCAN),
                    selected = Mode.SEARCH,
                    onSelect = {},
                    style = OptionSelectorStyle.Chips,
                )
            }
        }
        onAllNodesWithTag(selectorGroupHeadingTag("opt:SEARCH"), useUnmergedTree = true).assertCountEquals(0)
    }
}
