package no.stunor.origo.ui.web

import no.stunor.origo.ui.theme.OriBrand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WebLanguageTest {
    private val bokmal = WebLanguages.Bokmal
    private val english = WebLanguages.English

    @Test
    fun `a supported language is chosen by its code with or without region`() {
        assertEquals(english, resolveWebLanguage("en-GB", listOf(bokmal, english)))
        assertEquals(bokmal, resolveWebLanguage("nb", listOf(bokmal, english)))
        assertEquals(bokmal, resolveWebLanguage("NB-no", listOf(bokmal, english)))
    }

    @Test
    fun `no is Norwegian Bokmal`() {
        assertEquals(bokmal, resolveWebLanguage("no", listOf(english, bokmal)))
    }

    @Test
    fun `an unknown or missing language falls back to the first the app supports`() {
        assertEquals(bokmal, resolveWebLanguage("sv-SE", listOf(bokmal)))
        assertEquals(bokmal, resolveWebLanguage(null, listOf(bokmal, english)))
        assertEquals(bokmal, resolveWebLanguage("", listOf(bokmal, english)))
    }

    @Test
    fun `every language has a flag`() {
        WebLanguages.all.forEach { assertTrue(it.flagCountry.length == 3, it.code) }
    }

    @Test
    fun `the app switcher knows OriGo OriMap and OriDrive by their web address`() {
        val apps = OriApps.all.associateBy { it.brand }

        assertEquals("https://ori-go.app", apps.getValue(OriBrand.OriGo).url)
        assertEquals("https://ori-map.app", apps.getValue(OriBrand.OriMap).url)
        assertEquals("https://ori-drive.app", apps.getValue(OriBrand.OriDrive).url)
    }
}
