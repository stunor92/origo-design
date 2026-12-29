package no.stunor.origo.ui.icons

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OrigoIconsTest {
    /** Hvert symbol bygger, står på Phosphors rutenett og har et navn — en feil i en sti feiler her, ikke på skjermen. */
    @Test
    fun every_icon_builds_on_the_shared_grid() {
        OrigoIcons.all.forEach { icon ->
            assertEquals(24.dp, icon.defaultWidth)
            assertEquals(256f, icon.viewportWidth)
            assertEquals(256f, icon.viewportHeight)
            assertTrue(icon.name.isNotBlank())
            assertTrue(icon.root.size > 0, "${icon.name} har ingen stier")
        }
        assertEquals(OrigoIcons.all.size, OrigoIcons.all.map { it.name }.toSet().size)
    }

    /**
     * Statusmerkene er én fylt flate hver, med tegnet som et hull i den — så tinten farger merket og
     * bakgrunnen viser gjennom haken, krysset eller utropstegnet.
     */
    @Test
    fun status_marks_are_one_filled_path_each() {
        with(OrigoIcons) {
            listOf(StatusDone, StatusMinus, StatusError, StatusWarning, StatusInfo).forEach { icon ->
                val paths = paths(icon)
                assertEquals(1, paths.size, icon.name)
                assertNotNull(paths.single().fill, icon.name)
                assertNull(paths.single().stroke, icon.name)
            }
        }
    }

    @Test
    fun stroked_symbols_have_the_chosen_parts() {
        with(OrigoIcons) {
            listOf(CaretDown, CaretUp, CaretLeft, CaretRight, StatusNotStarted).forEach { icon ->
                val paths = paths(icon)
                assertEquals(1, paths.size, icon.name)
                assertNotNull(paths.single().stroke, icon.name)
            }
            // Tre hoder som fylte prikker og tre skuldre som strek.
            assertEquals(3, paths(Participants).count { it.stroke != null })
            assertEquals(3, paths(Participants).count { it.fill != null })
        }
    }

    @Test
    fun the_new_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val added = listOf(
                Participants, CaretDown, CaretUp, CaretLeft, CaretRight,
                StatusNotStarted, StatusDone, StatusMinus, StatusError, StatusWarning, StatusInfo,
            )
            assertTrue(all.containsAll(added))
        }
    }

    /** Kartet er tre paneler med to bretter, og kartfila det samme kartet på et ark. */
    @Test
    fun the_map_and_the_map_file_are_in_the_set() {
        with(OrigoIcons) {
            assertTrue(all.containsAll(listOf(Map, MapFile)))
            assertEquals(3, paths(Map).size)
            assertEquals(5, paths(MapFile).size)
        }
    }

    /** De generelle tegnene: piler, lukk, hake, meny, søk, rediger, oppdater, minus og «mer». */
    @Test
    fun the_general_signs_are_in_the_set() {
        with(OrigoIcons) {
            val general = listOf(
                ArrowRight, ArrowUp, ArrowDown, Close, Check, Menu, Search, Edit, Refresh, Minus, More, Clear,
            )
            assertTrue(all.containsAll(general))
            // Pilene er et skaft og en spiss, hver for seg.
            listOf(ArrowRight, ArrowUp, ArrowDown).forEach { assertEquals(2, paths(it).size, it.name) }
            assertEquals(1, paths(Check).size)
            assertEquals(3, paths(Menu).size)
            // «Mer» er tre fylte prikker, og «Tøm feltet» én fylt flate med krysset som hull, som statusmerkene.
            assertEquals(3, paths(More).count { it.fill != null && it.stroke == null })
            assertEquals(1, paths(Clear).size)
            assertNull(paths(Clear).single().stroke)
        }
    }

    /** Arrangørmenyen: hvert menypunkt og hver gruppe har sitt eget symbol. */
    @Test
    fun the_organiser_menu_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val menu = listOf(
                Overview, SetupWizard, Classes, Courses, Control, TimingStation, Registration, CallUp, Start, Finish,
                ChipCheck, StartTimes, CourseAssignment, Publish, RedZone, Speaker, Display, Podium, Stopwatch,
                Printer, Results, OverallResults, CloseRace, Settlement, ChangeLog, Event, RaceData, Preparation,
                RaceDay, AfterRace, Guide, Feedback, Account, Calendar,
            )
            assertTrue(all.containsAll(menu))
            // Målet er to ringer og starten én trekant, som på kartet.
            assertEquals(2, paths(Finish).size)
            assertEquals(1, paths(Start).size)
            // Sammenlagt er to medaljer: bånd, lås og to ringer hver.
            assertEquals(10, paths(OverallResults).size)
            // Postflagget har den ene halvdelen fylt.
            assertEquals(1, paths(Control).count { it.fill != null })
        }
    }

    /**
     * Karttypene: skog, innendørs og lekeplass er nye, sprint, ski og sykkel finnes fra før. Alle er strek,
     * og plantegningen har en åpning i ytterveggen (døra), så den ikke leses som et lukket hus.
     */
    @Test
    fun the_map_type_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val mapTypes = listOf(Forest, FloorPlan, Playground, Sprint, SkiO, MtbO)
            assertTrue(all.containsAll(mapTypes))
            listOf(Forest, FloorPlan, Playground).forEach { icon ->
                assertTrue(paths(icon).all { it.stroke != null && it.fill == null }, icon.name)
            }
            assertEquals(2, paths(Forest).size)
        }
    }

    /** Løp og resultater: plasseringer, startnummer, lister, idrettene, distansene og avspillingen. */
    @Test
    fun the_race_and_result_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val race = listOf(
                Place1, Place2, Place3, Place1Filled, Place2Filled, Place3Filled, Bib, Hash, Clock, BulletList,
                NumberedList, FootO, SkiO, MtbO, PreO, Club, NoClub, Area, Cancelled, Championship, Sprint,
                MiddleDistance, LongDistance, UltraLongDistance, Play, Pause, Table, Chart, SwapRunner, RemoveRunner,
                Filter,
            )
            assertTrue(all.containsAll(race))
            // Plasseringene finnes som ring med tall, og fylt: én skive med tallet som hull, som statusmerkene.
            listOf(Place1, Place2, Place3).forEach { assertNotNull(paths(it).first().stroke, it.name) }
            listOf(Place1Filled, Place2Filled, Place3Filled).forEach { icon ->
                assertEquals(1, paths(icon).size, icon.name)
                assertNull(paths(icon).single().stroke, icon.name)
            }
            // Klubbløs er klubbflagget med én strek over.
            assertEquals(paths(Club).size + 1, paths(NoClub).size)
            // Avspillingsknappene er fylte, så de leses som knapper også i 16 pt.
            assertEquals(1, paths(Play).count { it.fill != null })
            assertEquals(2, paths(Pause).count { it.fill != null })
        }
    }

    /** Utstyr og filer: tilkoblingene, brikkeleseren, kamera og lykt, arkene og deling. */
    @Test
    fun the_equipment_and_file_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val equipment = listOf(
                Usb, Bluetooth, Devices, ChipReader, Numpad, QrCode, Camera, Torch, TorchOn, File, Document,
                ImageFile, CourseFile, Image, Link, Upload, Share, Copy,
            )
            assertTrue(all.containsAll(equipment))
            // Brikkeleseren er boksen med tre bølger, og skiller seg fra livestasjonens koffert med to.
            assertEquals(4, paths(ChipReader).size)
            // Lykta som er på, er den samme lykta med tre stråler.
            assertEquals(paths(Torch).size + 3, paths(TorchOn).size)
            // Talltastaturet er ti fylte prikker.
            assertEquals(10, paths(Numpad).count { it.fill != null && it.stroke == null })
        }
    }

    /** De fylte utgavene er én flate hver, og den valgte fanen får dem; et symbol uten fylt utgave står som det er. */
    @Test
    fun the_selected_tab_gets_the_filled_symbol() {
        with(OrigoIcons) {
            val filled = mapOf(
                Overview to OverviewFilled,
                Calendar to CalendarFilled,
                Account to AccountFilled,
                Results to ResultsFilled,
                Club to ClubFilled,
            )
            filled.forEach { (outline, solid) ->
                assertTrue(all.contains(solid))
                assertEquals(solid, selected(outline))
                assertEquals(1, paths(solid).size, solid.name)
                assertNull(paths(solid).single().stroke, solid.name)
            }
            assertEquals(Menu, selected(Menu))
        }
    }

    /** Tema, hjelp og resten av settet: det siste som erstattet Phosphor. */
    @Test
    fun the_theme_help_and_remaining_symbols_are_in_the_set() {
        with(OrigoIcons) {
            val rest = listOf(
                Sun, Moon, ThemeSystem, Help, Flask, DragHandle, ArenaDisplay, Notice, Fullscreen, StatusIncluded, Level, Dot,
            )
            assertTrue(all.containsAll(rest))
            // Hjelp er bygd som statusmerkene: én fylt flate med tegnet som hull.
            assertEquals(1, paths(Help).size)
            assertNull(paths(Help).single().stroke)
            // Dra-håndtaket er seks fylte prikker, så det ikke leses som menyens tre streker.
            assertEquals(6, paths(DragHandle).count { it.fill != null && it.stroke == null })
            // «Inkludert» er ringen fra «Ikke påbegynt» med en hake i.
            assertEquals(paths(StatusNotStarted).size + 1, paths(StatusIncluded).size)
        }
    }

    /** Transportmidlene på en holdeplass: buss, trikk, tog, T-bane og båt, tegnet av oss. */
    @Test
    fun the_transport_symbols_are_in_the_set() {
        with(OrigoIcons) {
            assertTrue(all.containsAll(listOf(Bus, Tram, Train, Metro, Boat)))
            // Buss og trikk har to fylte lykter.
            listOf(Bus, Tram).forEach { icon ->
                assertEquals(2, paths(icon).count { it.fill != null && it.stroke == null }, icon.name)
            }
            // Tog og T-bane har ingen lykter, så de ikke leses som trikken.
            listOf(Train, Metro).forEach { icon ->
                assertTrue(paths(icon).all { it.stroke != null && it.fill == null }, icon.name)
            }
            // Arenaskjermen er en skjerm på fot, ikke de fire rutene til «Arrangement».
            assertEquals(5, paths(ArenaDisplay).size)
        }
    }

    /** Det en språkmodell har laget: to gnister med buede sider, ikke veiviserens plusstegn. */
    @Test
    fun the_generated_symbol_is_two_sparkles() {
        with(OrigoIcons) {
            assertTrue(all.contains(Generated))
            assertEquals(2, paths(Generated).size)
            assertTrue(paths(Generated).all { it.stroke != null && it.fill == null })
        }
    }

    /** Klubbens kort i OriGo Arrangør og lagringen i Kart og Filer: de valgte tegningene, med hver sine deler. */
    @Test
    fun the_club_symbols_have_the_chosen_parts() {
        with(OrigoIcons) {
            listOf(Licence, Key, Palette, Archive, Storage).forEach { assertTrue(all.contains(it), it.name) }
            // Seglet med haken, uten fylte deler: det skal ikke leses som statusmerket [StatusDone].
            assertEquals(2, paths(Licence).size)
            assertTrue(paths(Licence).all { it.fill == null })
            // Hullet i nøkkelen og de tre fargeklattene er fylte.
            assertEquals(1, paths(Key).count { it.fill != null })
            assertEquals(3, paths(Palette).count { it.fill != null })
            assertEquals(3, paths(Archive).size)
            assertEquals(3, paths(Storage).size)
        }
    }

    private fun paths(icon: ImageVector): List<VectorPath> = (0 until icon.root.size).map { icon.root[it] as VectorPath }
}
