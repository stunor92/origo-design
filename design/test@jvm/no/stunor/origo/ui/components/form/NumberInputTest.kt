package no.stunor.origo.ui.components.form

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Desimalfeltene ber om iOS' desimaltastatur, og det tastaturet gir en norsk bruker komma. Et felt
 * som kastet kommaet ville gjort «5,5» til 55 — en løypelengde eller en pris ti ganger for stor.
 */
class NumberInputTest {

    @Test
    fun `kommaet overlever tastingen`() {
        assertEquals("5,5", "5,5".filterAsDecimalInput())
        assertEquals(5.5, "5,5".toDoubleInput())
    }

    @Test
    fun `punktum virker fortsatt`() {
        assertEquals("5.5", "5.5".filterAsDecimalInput())
        assertEquals(5.5, "5.5".toDoubleInput())
    }

    @Test
    fun `bare én separator slipper gjennom`() {
        assertEquals("5.55", "5.5.5".filterAsDecimalInput())
        assertEquals("5,55", "5,5,5".filterAsDecimalInput())
    }

    @Test
    fun `bokstaver og tegn faller bort`() {
        assertEquals("42", "4kr2 ".filterAsDecimalInput())
        assertEquals("", "kr".filterAsDecimalInput())
    }

    @Test
    fun `et halvskrevet tall er ikke et tall`() {
        assertNull("".toDoubleInput())
        assertNull(",".toDoubleInput())
    }

    // Koordinatfeltene er de eneste som trenger fortegn: en breddegrad sør for ekvator og en
    // lengdegrad vest for Greenwich er negative, og det usignerte filteret spiser minusen.
    @Test
    fun `minus foran overlever i det signerte filteret`() {
        assertEquals("-33,86", "-33,86".filterAsSignedDecimalInput())
        assertEquals(-33.86, "-33,86".toDoubleInput())
    }

    @Test
    fun `minus inne i tallet faller bort`() {
        assertEquals("3386", "33-86".filterAsSignedDecimalInput())
        assertEquals("-3386", "-33-86".filterAsSignedDecimalInput())
    }

    @Test
    fun `det usignerte filteret spiser fortsatt minusen`() {
        assertEquals("33,86", "-33,86".filterAsDecimalInput())
    }

    @Test
    fun `heltallsfilteret slipper bare sifre gjennom`() {
        assertEquals("42", "4 kr2,-".filterAsIntInput())
        assertEquals("", "kr".filterAsIntInput())
    }

    /** Nullen får stå: den er både et gyldig svar i seg selv og første halvdel av «10». */
    @Test
    fun `nullen overlever heltallsfilteret`() {
        assertEquals("0", "0".filterAsIntInput())
        assertEquals("01", "01".filterAsIntInput())
    }

    @Test
    fun `maxDigits kutter det feltet ikke kan bety`() {
        assertEquals("1984", "19845".filterAsIntInput(maxDigits = 4))
        assertEquals("12", "12".filterAsIntInput(maxDigits = 4))
    }

    /**
     * Halen `Double.toString()` henger på hele tall hører til representasjonen, ikke til tallet.
     * Sto den i feltet, skrev neste tastetrykk inn i den: «5.0» + «5» ble «5.05».
     */
    @Test
    fun `et helt desimaltall vises uten punktum-null`() {
        assertEquals("5", 5.0.toFieldText())
        assertEquals("0", 0.0.toFieldText())
        assertEquals("5.5", 5.5.toFieldText())
    }
}
