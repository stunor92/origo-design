package no.stunor.origo.ui.components.image

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Android-halvdelen av #902 punkt 2, og den som gjør endringen til én fiks framfor to feil.
 *
 * `PngWebPOrientationTest` i `test@jvm` måler at en PNG med `eXIf`-orientering 6 kommer ut som
 * 300×400 med blå øverst til venstre og rød øverst til høyre på skia-siden. **Denne fila stiller
 * nøyaktig de samme påstandene mot ekte `android.graphics`.** Hvis de to noen gang går fra
 * hverandre, er det plattformforskjellen #902 advarte mot — en rotert PNG-logo rettet opp på én
 * plattform og stående skjev på den andre — og da er én av dem gal, ikke begge riktige.
 *
 * Android trengte ingen endring i sin egen dekodesti for dette: `BitmapFactory` orienterer ingen
 * container selv, så `decodeUpright` roterte allerede manuelt uansett. Det som manglet var at
 * `exifOrientation` svarte 1 på alt som ikke var JPEG. Testene her er derfor et dekningsbevis for
 * at parserutvidelsen alene holder HER, samtidig som skia-siden trengte en ny gren.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PngOrientationAndroidTest {

    /** Samme påstand som `PngWebPOrientationTest.a png with an orientation tag is rotated on decode`. */
    @Test
    fun `a png with an orientation tag is rotated on decode`() {
        val decoded = decodeUpright(pngWithOrientationTag(cornerPngBytes(400, 300), 6))
        assertNotNull("PNG-en dekodet ikke i det hele tatt", decoded)
        decoded!!
        try {
            assertEquals("bredden er ikke den ombyttede kanten", 300, decoded.width)
            assertEquals("høyden er ikke den ombyttede kanten", 400, decoded.height)
            assertEquals(
                "øverst til venstre — pikslene kom ikke oppreist ut",
                "blue",
                cornerChannel(decoded, fromRight = false),
            )
            assertEquals(
                "øverst til høyre — pikslene kom ikke oppreist ut",
                "red",
                cornerChannel(decoded, fromRight = true),
            )
        } finally {
            decoded.close()
        }
    }

    /** Samme påstand som skia-sidens `a png tagged 180 degrees ...`. */
    @Test
    fun `a png tagged 180 degrees keeps its dimensions and moves its corners`() {
        val decoded = decodeUpright(pngWithOrientationTag(cornerPngBytes(400, 300), 3))!!
        try {
            assertEquals(400, decoded.width)
            assertEquals(300, decoded.height)
            assertEquals("white", cornerChannel(decoded, fromRight = false))
            assertEquals("blue", cornerChannel(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    @Test
    fun `a png without an orientation tag is not rotated`() {
        val decoded = decodeUpright(cornerPngBytes(400, 300))!!
        try {
            assertEquals(400, decoded.width)
            assertEquals(300, decoded.height)
            assertEquals("red", cornerChannel(decoded, fromRight = false))
            assertEquals("green", cornerChannel(decoded, fromRight = true))
        } finally {
            decoded.close()
        }
    }

    /**
     * Og den andre retningen på Android også: `BitmapFactory` orienterer ingenting selv, heller
     * ikke en PNG. Går denne rød, har Android begynt å orientere PNG selv, og da roterer
     * `decodeUpright` DOBBELT.
     */
    @Test
    fun `BitmapFactory does not orient a png either`() {
        val tagged = pngWithOrientationTag(cornerPngBytes(400, 200), 6)
        val raw = android.graphics.BitmapFactory.decodeByteArray(tagged, 0, tagged.size)
        assertNotNull(raw)
        assertEquals("BitmapFactory roterte PNG-en selv", 400, raw!!.width)
        assertEquals("BitmapFactory roterte PNG-en selv", 200, raw.height)
    }
}
