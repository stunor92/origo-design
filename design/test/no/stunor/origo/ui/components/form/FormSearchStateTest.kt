package no.stunor.origo.ui.components.form

import kotlin.test.Test
import kotlin.test.assertEquals

class FormSearchStateTest {

    @Test
    fun `a query shorter than the minimum is no search`() {
        assertEquals(SearchState.Idle, searchState("k", listOf("Kari"), minLength = 2))
        assertEquals(SearchState.Idle, searchState("  ", listOf("Kari")))
    }

    @Test
    fun `no answer yet is searching - not no hits`() {
        assertEquals(SearchState.Searching, searchState("kari", null))
    }

    @Test
    fun `an empty answer is found with no hits`() {
        assertEquals(SearchState.Found(emptyList<String>()), searchState("kari", emptyList<String>()))
    }

    @Test
    fun `minimum zero shows the list with an empty field`() {
        assertEquals(SearchState.Found(listOf("Ås IL")), searchState("", listOf("Ås IL"), minLength = 0))
    }

    @Test
    fun `the limit cuts the hits and keeps the total`() {
        val state = searchState("a", (1..10).map { "$it" }, limit = 3)
        assertEquals(SearchState.Found(listOf("1", "2", "3"), total = 10), state)
    }

    @Test
    fun `limitedTo counts what is hidden`() {
        val limited = listOf(1, 2, 3, 4).limitedTo(3)
        assertEquals(listOf(1, 2, 3), limited.shown)
        assertEquals(4, limited.total)
        assertEquals(1, limited.hidden)
        assertEquals(0, listOf(1).limitedTo(3).hidden)
    }
}
