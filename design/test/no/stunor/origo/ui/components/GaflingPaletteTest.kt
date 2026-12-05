package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class GaflingPaletteTest {
    @Test
    fun paletteCyclesAndAvoidsCommonPurple() {
        assertEquals("#D32F2F", gaflingColorHex(0))
        assertEquals("#1976D2", gaflingColorHex(1))
        assertEquals(gaflingColorHex(0), gaflingColorHex(6))
        (0..5).forEach { assertNotEquals(COURSE_COMMON_COLOR_HEX, gaflingColorHex(it)) }
    }

    @Test
    fun parseHexColorArgbAddsOpaqueAlpha() {
        assertEquals(0xFFD32F2F, parseHexColorArgb("#D32F2F"))
    }
}
