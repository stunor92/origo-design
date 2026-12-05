package no.stunor.origo.ui.components.image

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * En logo er ikke rund og skal ikke beskjæres. Og den skal ikke røres i det hele tatt når det
 * ikke er noe å rette — klubblogoer er ofte PNG med gjennomsiktig bakgrunn, og en omkoding til
 * JPEG ville lagt en svart eller hvit firkant bak hver logo i appen.
 */
class LogoNormalisationTest {

    private fun pngWithTransparency(width: Int, height: Int): ByteArray {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        for (y in 0 until height) for (x in 0 until width) {
            img.setRGB(x, y, if (x < width / 2) 0x00000000 else 0xFF2060C0.toInt())
        }
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "png", out)
        return out.toByteArray()
    }

    /**
     * Samme sjekk som `PhotoNormalisationTest.hasExif`, duplisert lokalt i stedet for delt: denne
     * fila skal ikke røre `PhotoNormalisation.*`-testene, og en delt hjelper ville krevd akkurat
     * det.
     */
    private fun hasExif(bytes: ByteArray): Boolean {
        var i = 2
        while (i + 3 < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            if (b0 != 0xFF) { i++; continue }
            val marker = bytes[i + 1].toInt() and 0xFF
            if (marker == 0xDA || marker == 0xD9) return false
            if (marker == 0xD8 || marker in 0xD0..0xD7) { i += 2; continue }
            val len = ((bytes[i + 2].toInt() and 0xFF) shl 8) or (bytes[i + 3].toInt() and 0xFF)
            if (marker == 0xE1) return true
            i += 2 + len
        }
        return false
    }

    /**
     * Samme mønster som `PhotoNormalisationTest.dimensionsOf`/`outputCornerColor`, duplisert
     * lokalt av samme grunn som `hasExif` over: leser de FERDIGE resultatbytene med `ImageIO` i
     * stedet for å sende dem gjennom `decodeUpright` igjen.
     *
     * Det er ikke en stilvelger. `decodeUpright` anvender EXIF-orienteringen VED DEKODING — så
     * `decodeUpright(original)` og `decodeUpright(riktig_rettet_resultat)` gir identisk svar for
     * en kilde som har en ekte orienteringstag, uansett om `normaliseOrganisationLogo` faktisk
     * gjorde noe med bytene. En test som leser resultatet via `decodeUpright(out)` kan derfor ikke
     * skille en korrekt rettet fil fra en helt urørt original. Fiksrunde 2s hovedfunn, MÅLT: med
     * hele kroppen i `normaliseOrganisationLogo` erstattet med `return bytes`, besto 6 av 7 tester
     * i denne fila — inkludert testen som brukte `decodeUpright(out)` for å bevise at bildet ble
     * rotert. `dimensionsOf`/`outputCornerColor` under leser rå JPEG-piksler fra bytene direkte,
     * uten den gjennomkjøringen.
     */
    private fun dimensionsOf(bytes: ByteArray): Pair<Int, Int> {
        val img = ImageIO.read(bytes.inputStream())
        return img.width to img.height
    }

    /** Se KDoc-en på [dimensionsOf]. */
    private fun outputCornerColor(bytes: ByteArray, fromRight: Boolean): String {
        val img = ImageIO.read(bytes.inputStream())
        val x = if (fromRight) img.width - 10 else 10
        return dominantColor(img.getRGB(x, 10))
    }

    /**
     * Den viktigste påstanden i denne fila: bytene skal komme ut nøyaktig slik de gikk inn.
     * Enhver omkoding, selv til PNG igjen, er en unødvendig risiko for en fil som var i orden.
     */
    @Test
    fun `a logo with nothing to correct comes back byte for byte`() {
        val original = pngWithTransparency(200, 80)
        val out = normaliseOrganisationLogo(original, "image/png")
        assertContentEquals(original, out)
    }

    @Test
    fun `a logo keeps its own shape and is never squared`() {
        val original = pngWithTransparency(400, 100)
        val out = normaliseOrganisationLogo(original, "image/png")
        val (width, height) = dimensionsOf(out)
        assertTrue(width > height, "logoen ble kvadratisk: ${width}x$height")
    }

    @Test
    fun `bytes that are not an image are left alone rather than discarded`() {
        val junk = ByteArray(64) { 0x7F }
        val out = normaliseOrganisationLogo(junk, "image/png")
        assertContentEquals(junk, out)
    }

    /**
     * Dekker grenen `decodeUpright(bytes) ?: return bytes` i `normaliseOrganisationLogo` — ingen
     * av testene over treffer den linja i det hele tatt. `bytes that are not an image are left
     * alone rather than discarded` bruker `ByteArray(64) { 0x7F }`, som ikke starter med `FFD8`:
     * `exifOrientation` gir 1 for den, og den TIDLIGERE tidlig-returen (`exifOrientation(bytes)
     * == 1`) tar den, lenge før `decodeUpright` noensinne kalles.
     *
     * Kilden her har derimot en ekte, dekodbar orientering-6-EXIF-blokk (`exifOrientation` gir 6,
     * ikke 1, så den tidlig-returen tas IKKE), men ingen faktiske bildedata bak SOI/EOI — bare
     * SOI, APP1 med orienteringstaggen, EOI. `exifOrientation`s parser bryr seg bare om
     * segmentene og finner taggen fint; `decodeUpright` derimot kan ikke rasterisere noe uten et
     * SOF/SOS-par, og gir `null`. MÅLT ved å kjøre denne testen mot koden slik den står: den
     * består, altså gir `decodeUpright` faktisk `null` her og ikke et (feilaktig) bilde.
     *
     * Mutasjonstestet: bytter `decodeUpright(bytes) ?: return bytes` til
     * `decodeUpright(bytes) ?: return null` — som ikke lenger kompilerer etter fiksrunde 2s
     * M2-endring til ikke-nullbar returtype, så mutasjonen som faktisk ble prøvd var
     * `decodeUpright(bytes)!!` i stedet. Den kaster en `NullPointerException`, og testen blir rød
     * (ingen `ByteArray` kommer tilbake i det hele tatt). Uten `?: return bytes`-fiksen der er
     * altså resultatet enten et kast eller — før M2 — en tapt logo via `null`; begge er nøyaktig
     * det denne testen vokter mot.
     */
    @Test
    fun `an orientation tag on bytes that will not decode still falls back to the original`() {
        val original = withOrientation(
            byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()),
            6,
        )
        val out = normaliseOrganisationLogo(original, "image/jpeg")
        assertContentEquals(original, out)
    }

    /**
     * Alle tre PNG/junk-testene over treffer bare tidlig-returen: en PNG-fikstur har ingen
     * JPEG-markør, så `exifOrientation` gir 1 og bytene går rett gjennom uten at `decodeUpright`
     * eller `encodeSameFormat` noensinne kjøres. Denne testen bruker
     * `withOrientation(cornerJpeg(400, 300), 6)` for å faktisk tvinge korrigeringsstien: en ekte,
     * dekodbar orientering-6-blokk gjør at `exifOrientation` gir 6, ikke 1, og tidlig-returen tas
     * ikke.
     *
     * Kilden er 400×300 (liggende); orientering 6 er en 90°-rotasjon, så et korrekt oppreist
     * resultat skal være 300×400 (stående) — sideforholdet snudd, ikke bevart som tall, men
     * bevart som EGENSKAP. Hjørnefargene er MÅLT ved å kjøre `PhotoNormalisationTest`s
     * tilsvarende test for samme kilde og samme orientering, ikke regnet ut for hånd: blå havner
     * øverst til venstre, rød øverst til høyre.
     *
     * RETTET i fiksrunde 2: leste tidligere via `decodeUpright(out)` — se KDoc-en på
     * [dimensionsOf] for hvorfor det gjorde testen blind. Leser nå resultatbytene direkte med
     * `dimensionsOf`/`outputCornerColor`.
     */
    @Test
    fun `an orientation that needs correcting is actually rotated`() {
        val out = normaliseOrganisationLogo(withOrientation(cornerJpeg(400, 300), 6), "image/jpeg")
        val (width, height) = dimensionsOf(out)
        assertEquals(300, width, "bredden er ikke den ombyttede kanten")
        assertEquals(400, height, "høyden er ikke den ombyttede kanten")
        assertEquals(
            "blue",
            outputCornerColor(out, fromRight = false),
            "øverst til venstre i resultatet – pikslene kom ikke oppreist ut",
        )
        assertEquals(
            "red",
            outputCornerColor(out, fromRight = true),
            "øverst til høyre i resultatet – pikslene kom ikke oppreist ut",
        )
    }

    /**
     * Enig med seg selv, på samme måte som profilbildet i `PhotoNormalisationTest`: et resultat
     * som fortsatt bar en orienteringstag kunne bli forvrengt igjen av neste forbruker som leser
     * den.
     */
    @Test
    fun `a corrected logo carries no exif`() {
        val out = normaliseOrganisationLogo(withOrientation(cornerJpeg(400, 300), 6), "image/jpeg")
        assertTrue(!hasExif(out), "resultatet har fortsatt en APP1-blokk")
        assertEquals(1, exifOrientation(out))
    }

    /**
     * Den egenskapen som skiller `normaliseOrganisationLogo` fra `normalisePersonPhoto`: en logo
     * skal ALDRI beskjæres til et kvadrat, selv når orienteringen må rettes og bildet dermed må
     * dekodes og kodes på nytt. 400×300 med orientering 6 skal komme ut 300×400 — ikke 300×300 —
     * altså med sideforholdet fra kilden bevart (bare aksene byttet av selve rotasjonen), ikke
     * plattet ut til et kvadrat.
     *
     * Mutasjonstestet (gjør for MYE): kaller `normaliseOrganisationLogo`
     * `normalisePersonPhoto(bytes, crop = null)` i stedet, blir denne testen rød — resultatet blir
     * 300×300, ikke 300×400, fordi `normalisePersonPhoto` legger et midtstilt kvadrat over det
     * oppreiste bildet før koding. Ingen exception, ingen tomt bilde: den røde kommer av at bredde
     * og høyde faktisk blir like, som er nøyaktig det denne testen vokter mot. Reversert til
     * `normaliseOrganisationLogo` igjen ga byte-identisk fil.
     *
     * RETTET i fiksrunde 2: leste tidligere via `decodeUpright(out)`, samme blindsone som testen
     * over — `decodeUpright` anvender EXIF på nytt uansett om fila faktisk ble rettet, så testen
     * fanget beskjæring men sa ingenting om at korrigeringen faktisk skjedde (rapportens ord: en
     * test som «vokter aldri beskjær» men ikke «vokter at det ble rettet»). Leser nå
     * `dimensionsOf(out)` (rå ImageIO-bytes, se [dimensionsOf]). Sideeffekt: denne testen fanger
     * nå OGSÅ «gjør for LITE» (no-op-/manglende-koder-fella fra V1) — en `return bytes`-mutasjon i
     * `normaliseOrganisationLogo` gir `dimensionsOf(out)` = 400×300 (kildens rå, urørte mål, ikke
     * de EXIF-korrigerte), og `assertEquals(300, width)` feiler.
     */
    @Test
    fun `a logo is never cropped square even when it needs rotating`() {
        val out = normaliseOrganisationLogo(withOrientation(cornerJpeg(400, 300), 6), "image/jpeg")
        val (width, height) = dimensionsOf(out)
        assertNotEquals(width, height, "logoen ble beskåret til et kvadrat")
        assertEquals(300, width)
        assertEquals(400, height)
    }

    /**
     * `encodeSameFormat` returnerer `null` for et `contentType` den ikke kjenner igjen.
     * `normaliseOrganisationLogo` skal da falle tilbake til de opprinnelige bytene i stedet for å
     * miste logoen — samme kontrakt som når bildet ikke lar seg dekode i det hele tatt.
     *
     * Kilden har en ekte orientering-6-blokk, slik at tidlig-returen ikke tar snarveien og
     * `encodeSameFormat` faktisk blir kalt og faktisk gir `null`.
     *
     * MERK (fiksrunde 2, V3): `"image/gif"` er et `contentType` `imageMimeType` aldri produserer
     * (den kjenner bare igjen png/jpeg/webp, se `ImagePicker.kt`). Denne testen kaller
     * `normaliseOrganisationLogo` direkte med et `contentType` ingen reell inngang i appen noen
     * gang kan gi den — bytene og `contentType` kommer alltid fra samme kilde i praksis. Testen er
     * beholdt fordi den dekker `encodeSameFormat`s `else -> return null`-gren og
     * `normaliseOrganisationLogo`s fallback-kontrakt ved et direkte kall, men den beviser IKKE at
     * et realistisk scenario når denne stien — se KDoc-en på `encodeSameFormat` i
     * `LogoNormalisation.kt` for hvorfor PNG/WebP (de formatene som faktisk kunne gitt `null` her
     * i praksis) aldri når fram til `encodeSameFormat` fra en reell logo-opplasting i dag.
     */
    @Test
    fun `an unknown content type falls back to the original bytes unchanged`() {
        val original = withOrientation(cornerJpeg(400, 300), 6)
        val out = normaliseOrganisationLogo(original, "image/gif")
        assertContentEquals(original, out)
    }

    /**
     * #873 punkt 1: WebP omkodes ikke, på noen plattform. Android har en tapsfri koder og skia har
     * ingen — MÅLT, tallene står i `LogoNormalisation.skia.kt` — så den eneste semantikken som er
     * lik overalt OG forenlig med «aldri mist logoen» er å la bytene gå urørt gjennom. Se
     * husregelen i KDoc-en på `encodeSameFormat`.
     *
     * Kilden har en ekte orientering-6-blokk, så tidlig-returen i `normaliseOrganisationLogo` ikke
     * tar snarveien: `encodeSameFormat` blir faktisk kalt med `"image/webp"`, og skal faktisk svare
     * null. At bytene er JPEG mens `contentType` sier webp er samme konstruksjon som testen over
     * bruker, og av samme grunn — i appen kommer de to alltid fra samme kilde, så kombinasjonen
     * finnes bare for å nå grenen.
     *
     * Mutasjonstestet: settes `"image/webp"` tilbake til `EncodedImageFormat.WEBP` i
     * `LogoNormalisation.skia.kt`, blir denne rød — resultatet er da en omkodet, tapsbasert fil og
     * ikke de opprinnelige bytene.
     */
    @Test
    fun `a webp logo is never re-encoded and comes back byte for byte`() {
        val original = withOrientation(cornerJpeg(400, 300), 6)
        val out = normaliseOrganisationLogo(original, "image/webp")
        assertContentEquals(original, out)
    }
}
