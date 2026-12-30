package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

/** Bare på JVM: hvilke språk systemet kan, varierer mellom plattformene. */
class PlatformCountryNameTest {
    @Test
    fun `the nordic languages name the other countries too`() {
        assertEquals("Sverige", countryName("SWE", "nb"))
        assertEquals("Sverige", countryName("SWE", "no"))
        assertEquals("Sverige", countryName("SWE", "nn"))
        assertEquals("Sveits", countryName("CHE", "nb"))
        assertEquals("Schweiz", countryName("CHE", "sv"))
    }
}
