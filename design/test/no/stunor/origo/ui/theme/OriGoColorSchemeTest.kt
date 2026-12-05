package no.stunor.origo.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class OriGoColorSchemeTest {

    @Test
    fun theParticipantAppKeepsTheRedAccent() {
        assertEquals(red, origoColorScheme(darkTheme = false).primary)
        assertEquals(red, origoColorScheme(darkTheme = true).primary)
    }

    @Test
    fun theOrganiserAppAccentIsTheSameOrangeAsTheNativeIosScreens() {
        val light = origoColorScheme(darkTheme = false, accent = OriGoAccent.Organiser)
        val dark = origoColorScheme(darkTheme = true, accent = OriGoAccent.Organiser)

        assertEquals(darkOrange, light.primary)
        assertEquals(lightOrange, dark.primary)
        // Black on the light orange in dark mode, like the organiser header: white is too faint there.
        assertEquals(Color.White, light.onPrimary)
        assertEquals(Color.Black, dark.onPrimary)
    }

    @Test
    fun theOrganiserAccentChangesOnlyTheAccent() {
        for (dark in listOf(false, true)) {
            val brand = origoColorScheme(dark)
            val organiser = origoColorScheme(dark, OriGoAccent.Organiser)
            assertEquals(brand.error, organiser.error)
            assertEquals(brand.surfaceContainer, organiser.surfaceContainer)
            assertEquals(brand.background, organiser.background)
            assertEquals(brand.primaryContainer, organiser.primaryContainer)
        }
    }
}
