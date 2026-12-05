package no.stunor.origo.ui.components.form

import kotlin.test.Test
import kotlin.test.assertEquals

class NumberFieldInputTest {
    @Test
    fun tomt_felt_er_tomt() {
        assertEquals(NumberFieldInput.Empty, "".toIntFieldInput(1..5))
    }

    @Test
    fun tall_i_området_er_en_verdi() {
        assertEquals(NumberFieldInput.Value(3), "3".toIntFieldInput(1..5))
        assertEquals(NumberFieldInput.Value(12), "1 2".toIntFieldInput(1..99))
    }

    @Test
    fun tall_utenfor_området_er_ugyldig() {
        assertEquals(NumberFieldInput.Invalid, "0".toIntFieldInput(1..5))
        assertEquals(NumberFieldInput.Invalid, "6".toIntFieldInput(1..5))
        assertEquals(NumberFieldInput.Value(123), "1234".toIntFieldInput(1..999, maxDigits = 3))
    }

    @Test
    fun desimal_med_komma_leses() {
        assertEquals(NumberFieldInput.Value(2.5), "2,5".toDecimalFieldInput(0.0..10.0))
        assertEquals(NumberFieldInput.Empty, "abc".toDecimalFieldInput(0.0..10.0))
        assertEquals(NumberFieldInput.Invalid, "11".toDecimalFieldInput(0.0..10.0))
    }
}
