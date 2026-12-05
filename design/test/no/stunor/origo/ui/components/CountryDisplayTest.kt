package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import org.kimplify.countries.Countries
import org.kimplify.countries.model.Alpha3Code

class CountryDisplayTest {
    private val norway = Countries.repository.findByAlpha3(Alpha3Code("NOR"))!!

    @Test
    fun `norway uses correct app language labels`() {
        assertEquals("Norway", localizedCountryName(norway, "en"))
        assertEquals("Norge", localizedCountryName(norway, "nb"))
        assertEquals("Norge", localizedCountryName(norway, "no"))
        assertEquals("Noreg", localizedCountryName(norway, "nn"))
        assertEquals("Norge", localizedCountryName(norway, "sv"))
    }
}
