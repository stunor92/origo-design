package no.stunor.origo.ui.components.image

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * [cropRectFrom] er en ren funksjon av `Int`/`Float`/[Offset] — ingen Compose, ingen rendering,
 * ingen viewport-måling, og etter Task 5 fiksrunde 2 heller ingen [DecodedImage] — og kan derfor
 * testes uttømmende og billig, på alle plattformer. Det er her nesten hele risikoen i
 * utsnittsvelgeren ligger: en Compose-test kan bevise at riktig kodesti kjøres, men ikke at
 * matematikken i den er riktig, fordi den samme, gale, konstanten kan skjule seg bak riktig
 * oppførsel i akkurat det ene tilfellet testen sjekker (se `PhotoCropSheetTest`s «confirming
 * without adjusting»-test, som ikke skiller en riktig målt Canvas fra en stille fallback).
 *
 * Hver test her stiller spørsmålet: ville denne bestått om [cropRectFrom] ikke gjorde noe (dvs.
 * alltid returnerte [centredSquare])? Testene som IKKE bruker degenererte viewport/scale-verdier
 * er skrevet slik at svaret er nei.
 */
class CropRectFromTest {

    /** Sjekker invarianten som gjør et utsnitt gyldig, uansett hvilket input som produserte det. */
    private fun assertValidCrop(rect: CropRect, width: Int, height: Int) {
        assertTrue(rect.x >= 0, "x (${rect.x}) er negativ")
        assertTrue(rect.y >= 0, "y (${rect.y}) er negativ")
        assertTrue(rect.side > 0, "side (${rect.side}) er ikke positiv")
        assertTrue(rect.x + rect.side <= width, "x+side (${rect.x + rect.side}) overskrider bredden $width")
        assertTrue(rect.y + rect.side <= height, "y+side (${rect.y + rect.side}) overskrider høyden $height")
    }

    /**
     * Bredde og høyde er forskjellige, og resultatets x og y er forskjellige. Dette er testen som
     * manglet i forrige runde: `CropRect(250, 250, 51)` på et 300×300-bilde gjorde en x/y-ombytting
     * usynlig for hele suiten, fordi x og y var like. Her er de det ikke.
     */
    @Test
    fun `asymmetric offset on a non square image is not silently swapped`() {
        val rect = cropRectFrom(width = 500, height = 300, viewport = 100f, scale = 2f, offset = Offset(-40f, -10f))

        assertEquals(CropRect(x = 20, y = 5, side = 50), rect)
        assertValidCrop(rect, 500, 300)
    }

    /**
     * Regnet ut på forhånd: uklemt gir `-offset.x / scale == 201`, og `201 + side(100) == 301 ==
     * width(300) + 1`. Uten `coerceIn` ville dette gitt et utsnitt som stikker én piksel utenfor
     * bildet. Med klemmingen skal det ligge nøyaktig inntil kanten.
     */
    @Test
    fun `rounding that would land one pixel past the edge is clamped inside the image`() {
        val rect = cropRectFrom(width = 300, height = 300, viewport = 100f, scale = 1f, offset = Offset(-201f, 0f))

        assertEquals(CropRect(x = 200, y = 0, side = 100), rect)
        assertValidCrop(rect, 300, 300)
    }

    /**
     * `viewport <= 0` betyr «Canvas-en er ikke målt ennå» — det finnes ingenting å beregne mot, og
     * funksjonen skal falle tilbake på det midtstilte kvadratet, ikke krasje og ikke gi et tomt
     * utsnitt.
     */
    @Test
    fun `non positive viewport gives the centred square instead of crashing`() {
        val expected = centredSquare(400, 300)

        for (viewport in listOf(0f, -1f, -100f)) {
            val rect = cropRectFrom(width = 400, height = 300, viewport = viewport, scale = 3f, offset = Offset(123f, -456f))
            assertEquals(expected, rect, "viewport=$viewport")
        }
    }

    /**
     * `scale <= 0` er like ubrukelig som en umålt viewport — én pixel i visningen ville tilsvart
     * uendelig mange (eller negativt mange) piksler i kilden. Samme fallback som over.
     */
    @Test
    fun `non positive scale gives the centred square instead of crashing`() {
        val expected = centredSquare(400, 300)

        for (scale in listOf(0f, -1f, -0.01f)) {
            val rect = cropRectFrom(width = 400, height = 300, viewport = 100f, scale = scale, offset = Offset(10f, 10f))
            assertEquals(expected, rect, "scale=$scale")
        }
    }

    /**
     * Et utsnitt som (før klemming) er større enn selve bildet skal krympes til det minste av de to
     * kantene, ikke til noe som stikker utenfor.
     */
    @Test
    fun `a side larger than the image is clamped to the shorter image edge`() {
        val rect = cropRectFrom(width = 400, height = 300, viewport = 1000f, scale = 1f, offset = Offset.Zero)

        assertEquals(300, rect.side)
        assertEquals(CropRect(x = 0, y = 0, side = 300), rect)
        assertValidCrop(rect, 400, 300)
    }

    /**
     * Invarianten skal holde for et bredt spekter av input, ikke bare de håndplukkede tilfellene
     * over: ekstreme skalaer — inkludert `scale`-er langt utenfor det `PhotoCropSheet`s egen
     * `rememberTransformableState` noensinne produserer (taket der er `minScale * 8`; casen under
     * med `scale = 1000f` på et 400×300-bilde er langt forbi det) — store negative og positive
     * forskyvninger, og et bilde ned til 1×1. Funksjonen er en ren funksjon uten egen skalagrense,
     * og skal ikke gi et tomt utsnitt for noe av dette.
     */
    @Test
    fun `the crop invariant holds across a spread of inputs`() {
        data class Case(val width: Int, val height: Int, val viewport: Float, val scale: Float, val offset: Offset)

        val cases = listOf(
            Case(500, 300, 100f, 2f, Offset(-40f, -10f)),
            Case(300, 300, 100f, 1f, Offset(-201f, 0f)),
            Case(400, 300, 1000f, 1f, Offset.Zero),
            Case(400, 300, 50f, 0.001f, Offset(-5f, -5f)),
            Case(400, 300, 50f, 1000f, Offset(-999999f, -999999f)),
            Case(400, 300, 50f, 1000f, Offset(999999f, 999999f)),
            Case(1, 1, 10f, 1f, Offset.Zero),
            Case(300, 500, 40f, 4f, Offset(-30f, -600f)),
        )

        for (case in cases) {
            val rect = cropRectFrom(case.width, case.height, case.viewport, case.scale, case.offset)
            assertValidCrop(rect, case.width, case.height)
        }
    }
}
