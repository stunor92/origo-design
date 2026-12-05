package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * [getCountryFromAlpha3] feeds both [Flag] and the country name next to it, and the codes it gets
 * come straight from Eventor: an organisation or person with no country set arrives as an empty
 * string. `Alpha3Code` throws on anything that is not three uppercase letters, so without the
 * shape check every screen drawing such a record would take down its whole composition — which is
 * exactly how the club page first failed.
 */
class CountryLookupTest {

    @Test
    fun `a blank code is not a country and must not throw`() {
        assertNull(getCountryFromAlpha3(""))
    }

    @Test
    fun `codes of the wrong shape are not countries`() {
        assertNull(getCountryFromAlpha3("NO"))
        assertNull(getCountryFromAlpha3("nor"))
        assertNull(getCountryFromAlpha3("NORW"))
        assertNull(getCountryFromAlpha3("N0R"))
    }

    /** A well-formed code that is not a country still resolves to null rather than throwing. */
    @Test
    fun `a well-formed code that is not a country resolves to null`() {
        assertNull(getCountryFromAlpha3("XXX"))
    }

    @Test
    fun `a real code still resolves`() {
        assertEquals("NOR", getCountryFromAlpha3("NOR")?.alpha3?.value)
    }
}
