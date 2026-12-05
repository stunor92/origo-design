package no.stunor.origo.ui.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class InitialsAvatarTest {

    @Test fun `two-word name gives two initials`() =
        assertEquals("ON", initialsFor("Ola Nordmann"))

    @Test fun `single word gives one initial`() =
        assertEquals("O", initialsFor("Ola"))

    @Test fun `more than two words uses only first two`() =
        assertEquals("OA", initialsFor("Ola Anders Nordmann"))

    @Test fun `extra whitespace is trimmed`() =
        assertEquals("ON", initialsFor("  Ola  Nordmann  "))

    @Test fun `initials are uppercased`() =
        assertEquals("ON", initialsFor("ola nordmann"))

    @Test fun `avatarColorFor returns a color from the palette`() {
        val color = avatarColorFor("Ola Nordmann")
        assertNotNull(color)
    }

    @Test fun `same name always gives same color`() =
        assertEquals(avatarColorFor("Ola Nordmann"), avatarColorFor("Ola Nordmann"))

    @Test fun `different names may give different colors`() {
        val a = avatarColorFor("Ola Nordmann")
        val b = avatarColorFor("Kari Hansen")
        assertNotNull(a)
        assertNotNull(b)
    }

    @Test fun `single initial gets a larger font ratio than two initials`() {
        val single = avatarFontSize(20.dp, "G").value
        val double = avatarFontSize(20.dp, "ON").value
        assertTrue(single > double)
    }

    @Test fun `single initial font is 0_6 of size`() =
        assertEquals(12f, avatarFontSize(20.dp, "G").value)

    @Test fun `two initials font is 0_4 of size`() =
        assertEquals(8f, avatarFontSize(20.dp, "ON").value)
}
