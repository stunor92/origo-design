package no.stunor.origo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import org.jetbrains.skia.Image
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The round flag iOS draws from Kotlin, so it is the same picture as `Flag` in Compose. */
class RoundFlagTest {
    @Test
    fun `an alpha-3 code and its alpha-2 code give the same flag`() {
        assertEquals(flagVector("NOR")?.name, flagVector("NO")?.name)
        assertNotNull(flagVector("SWE"))
    }

    @Test
    fun `a code without a country has no flag`() {
        assertNull(flagVector("IOF"))
        assertNull(flagVector(""))
        assertNull(flagVector("no"))
        assertNull(renderRoundFlag("IOF", 32))
    }

    @Test
    fun `the flag fills a circle and the corners stay transparent`() {
        val pixels = renderRoundFlag("JPN", 64)!!.toPixelMap()

        assertEquals(0f, pixels[0, 0].alpha)
        assertEquals(0f, pixels[63, 63].alpha)
        // The red disc in the middle of Japan's flag.
        assertRed(pixels[32, 32])
        // White field to the left of it, inside the circle.
        val field = pixels[4, 32]
        assertEquals(1f, field.alpha)
        assertTrue(field.red > 0.9f && field.green > 0.9f && field.blue > 0.9f, "Expected white, got $field")
    }

    @Test
    fun `the flag is cropped to the middle like ContentScale Crop`() {
        // FlagKit's Norway is 21 × 15. Cropped to a square of 64, a flag unit is 64 / 15 px and the
        // flag starts 12.8 px left of the image: the blue cross (x 7–8) lands at px 17–21, and red
        // shows on both sides of it inside the circle.
        val pixels = renderRoundFlag("NOR", 64)!!.toPixelMap()
        assertRed(pixels[6, 22])
        assertRed(pixels[58, 22])
        val cross = pixels[19, 10]
        assertTrue(cross.blue > 0.3f && cross.red < 0.3f, "Expected the blue cross, got $cross")
    }

    @Test
    fun `the png decodes back to the requested size`() {
        val png = assertNotNull(roundFlagPng("SWE", 48))
        val image = Image.makeFromEncoded(png)
        assertEquals(48, image.width)
        assertEquals(48, image.height)
        image.close()
        assertNull(roundFlagPng("IOF", 48))
    }

    private fun assertRed(color: Color) {
        assertTrue(color.alpha == 1f && color.red > 0.7f && color.green < 0.35f && color.blue < 0.35f, "Expected red, got $color")
    }
}
