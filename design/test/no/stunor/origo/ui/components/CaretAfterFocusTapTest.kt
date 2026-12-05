package no.stunor.origo.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import kotlin.test.Test
import kotlin.test.assertEquals

class CaretAfterFocusTapTest {

    private val current = TextFieldValue("4559902", TextRange(7))

    @Test
    fun `trykket som gir fokus legger markøren bakerst`() {
        val tap = current.copy(selection = TextRange(0))

        assertEquals(TextRange(7), caretAfterFocusTap(current, tap, justFocused = true).selection)
    }

    @Test
    fun `et trykk i et felt som allerede har fokus lander der det traff`() {
        val tap = current.copy(selection = TextRange(3))

        assertEquals(TextRange(3), caretAfterFocusTap(current, tap, justFocused = false).selection)
    }

    @Test
    fun `et utvalg slippes gjennom selv rett etter fokus`() {
        val selectWord = current.copy(selection = TextRange(0, 7))

        assertEquals(TextRange(0, 7), caretAfterFocusTap(current, selectWord, justFocused = true).selection)
    }

    @Test
    fun `en tekstendring rett etter fokus beholder markøren sin`() {
        val typed = TextFieldValue("45599021", TextRange(8))

        assertEquals(typed, caretAfterFocusTap(current, typed, justFocused = true))
    }
}
