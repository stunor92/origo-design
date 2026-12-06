package no.stunor.origo.ui.web

import no.stunor.origo.ui.icons.OrigoIcons
import kotlin.test.Test
import kotlin.test.assertSame

class WebDestinationTest {
    @Test
    fun theTopBarShowsTheFilledSymbol() {
        assertSame(OrigoIcons.OverviewFilled, WebDestination("Hjem", OrigoIcons.Overview) {}.shownIcon())
        assertSame(OrigoIcons.CalendarFilled, WebDestination("Kalender", OrigoIcons.Calendar) {}.shownIcon())
    }

    @Test
    fun aSymbolWithoutAFilledVersionStaysAsItIs() {
        assertSame(OrigoIcons.Help, WebDestination("Hjelp", OrigoIcons.Help) {}.shownIcon())
    }
}
