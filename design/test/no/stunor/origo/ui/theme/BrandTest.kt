package no.stunor.origo.ui.theme

import androidx.compose.ui.graphics.Color
import no.stunor.origo.ui.components.BrandLogoShapes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class BrandTest {

    @Test
    fun theLogoColoursAreTheOnesInTheBrandTokens() {
        assertEquals(Color(0xFFC55C14), OriBrand.OriGo.palette.logo)
        assertEquals(Color(0xFFCC0000), OriBrand.Maps.palette.logo)
        assertEquals(Color(0xFF048DA4), OriBrand.Drive.palette.logo)
        assertEquals(Color(0xFFA0259F), OriBrand.Course.palette.logo)
        assertEquals(Color(0xFF5E7F1B), OriBrand.Organiser.palette.logo)
    }

    @Test
    fun originsInterfaceColourIsTheOrangeTheAppAlreadyUses() {
        assertEquals(darkOrange, OriBrand.OriGo.palette.primary(darkTheme = false))
        assertEquals(lightOrange, OriBrand.OriGo.palette.primary(darkTheme = true))
        assertEquals(darkBackgroundOrange, OriBrand.OriGo.palette.deep(darkTheme = false))
        assertEquals(lightBackgroundOrange, OriBrand.OriGo.palette.deep(darkTheme = true))
    }

    @Test
    fun choosingOriGoLeavesTheColourSchemeAsItWas() {
        for (dark in listOf(false, true)) {
            for (accent in OriGoAccent.entries) {
                assertEquals(origoColorScheme(dark, accent), origoColorScheme(dark, accent, OriBrand.OriGo))
            }
        }
    }

    @Test
    fun theOtherBrandsGetTheirOwnAccentWhicheverAccentIsAsked() {
        for (accent in OriGoAccent.entries) {
            assertEquals(Color(0xFFCC0000), origoColorScheme(false, accent, OriBrand.Maps).primary)
            assertEquals(Color(0xFFFF3B30), origoColorScheme(true, accent, OriBrand.Maps).primary)
            assertEquals(Color(0xFF067E93), origoColorScheme(false, accent, OriBrand.Drive).primary)
            assertEquals(Color(0xFF0DBDDB), origoColorScheme(true, accent, OriBrand.Drive).primary)
            assertEquals(Color(0xFF8E1F8D), origoColorScheme(false, accent, OriBrand.Course).primary)
            assertEquals(Color(0xFFE870E6), origoColorScheme(true, accent, OriBrand.Course).primary)
            assertEquals(Color(0xFF4F6B16), origoColorScheme(false, accent, OriBrand.Organiser).primary)
            assertEquals(Color(0xFF9CC54A), origoColorScheme(true, accent, OriBrand.Organiser).primary)
        }
    }

    @Test
    fun theTintedPanelOfAnotherBrandIsItsOwnSurfaceToken() {
        assertEquals(Color(0xFFFAF0F0), origoColorScheme(false, brand = OriBrand.Maps).surfaceContainer)
        assertEquals(Color(0xFFEBF5F7), origoColorScheme(false, brand = OriBrand.Drive).surfaceContainer)
        assertEquals(Color(0xFFF7F0F6), origoColorScheme(false, brand = OriBrand.Course).surfaceContainer)
        assertEquals(Color(0xFFF1F4EC), origoColorScheme(false, brand = OriBrand.Organiser).surfaceContainer)
    }

    @Test
    fun anotherBrandKeepsTheSharedErrorAndBackgroundColours() {
        for (dark in listOf(false, true)) {
            val origo = origoColorScheme(dark)
            for (brand in OriBrand.entries - OriBrand.OriGo) {
                val other = origoColorScheme(dark, brand = brand)
                assertEquals(origo.error, other.error)
                assertEquals(origo.background, other.background)
                assertEquals(origo.surface, other.surface)
                assertNotEquals(origo.surfaceContainer, other.surfaceContainer)
            }
        }
    }

    @Test
    fun theLogoFontHasEveryLetterOfTheProductNames() {
        // Samme navn som brand_product_* i strings.xml på de fire språkene.
        val names = listOf("Arrangør", "Arrangör", "Organiser", "Kart", "Karta", "Maps", "Filer", "Drive", "Løype", "Bana", "Course")
        names.flatMap { it.toList() }.forEach { assertTrue(it in BrandLogoShapes.FONT_CHARACTERS, "OriGo Grotesk mangler «$it»") }
    }

    @Test
    fun theLogoFontHasTheNordicAlphabetsDigitsAndPunctuation() {
        val letters = ('A'..'Z').joinToString("") + ('a'..'z').joinToString("") +
            "ÆØÅÄÖæøåäöÁÉÍÓÚÝáéíóúýÐðÞþČčĐđŊŋŠšŦŧŽž"
        val digitsAndPunctuation = "0123456789.,:;!?-–—'’‘\"”“«»()/&+%@…"
        (letters + digitsAndPunctuation).forEach { assertTrue(it in BrandLogoShapes.FONT_CHARACTERS, "OriGo Grotesk mangler «$it»") }
    }
}
