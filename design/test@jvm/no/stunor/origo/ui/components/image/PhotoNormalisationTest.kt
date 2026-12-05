package no.stunor.origo.ui.components.image

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Resultatet skal være enig med seg selv: kvadratisk, oppreist, uten metadata. Påstanden om at
 * EXIF er borte er den som gjør hele fiksen sann — uten den kan alt annet stemme og bildet
 * fortsatt bli forvrengt hos en forbruker som leser taggen.
 */
class PhotoNormalisationTest {

    /**
     * Dekoder og normaliserer i ett, slik `PersonScreen` gjør: den dekoder én gang for
     * utsnittsarket og sender DET bildet videre til normaliseringen (#872). Hjelperen eier bildet
     * her og lukker det, akkurat som skjermen gjør.
     *
     * Testene under sier derfor fortsatt «bytes inn, bytes ut», mens produksjonssignaturen tar et
     * `DecodedImage`. Det er med vilje: det de handler om er hva fila blir, ikke hvor dekodingen
     * skjer. `assertNotNull` på dekodingen er en del av påstanden — et fikstur som ikke lot seg
     * dekode ville ellers sett ut som en normalisering som svarte null.
     */
    private fun normalised(bytes: ByteArray, crop: CropRect? = null): ByteArray? {
        val image = assertNotNull(decodeUpright(bytes), "fiksturet lot seg ikke dekode")
        return try {
            normalisePersonPhoto(image, crop)
        } finally {
            image.close()
        }
    }

    private fun jpeg(width: Int, height: Int): ByteArray {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        for (y in 0 until height) for (x in 0 until width) {
            img.setRGB(x, y, if ((x / 20 + y / 20) % 2 == 0) 0xFF5000 else 0x2060C0)
        }
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", out)
        return out.toByteArray()
    }

    /**
     * `cornerJpeg`/`withOrientation` i `PhotoTestFixtures.kt` lager JPEG, som ikke kan uttrykke
     * gjennomsiktighet i det hele tatt — de duger ikke til F1. Denne bruker `TYPE_INT_ARGB` og
     * skriver PNG, med venstre halvdel ugjennomsiktig hvit og høyre halvdel helt gjennomsiktig
     * (alfa 0), samme kilde som ble målt i sluttreviewen.
     */
    private fun halfTransparentPng(width: Int, height: Int): ByteArray {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        for (y in 0 until height) for (x in 0 until width) {
            img.setRGB(x, y, if (x < width / 2) 0xFFFFFFFF.toInt() else 0x00000000)
        }
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "png", out)
        return out.toByteArray()
    }

    private fun dimensionsOf(bytes: ByteArray): Pair<Int, Int> {
        val img = ImageIO.read(bytes.inputStream())
        return img.width to img.height
    }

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
     * Samme hjørnesjekk som den delte `cornerColor(DecodedImage, Boolean)`-hjelperen i
     * `PhotoTestFixtures.kt`, men lest fra de FERDIGE resultatbytene med `ImageIO` i stedet for fra
     * en `DecodedImage`: `normalisePersonPhoto` gir bare ut kodede bytes, ikke noe Skia-objekt.
     * Eget navn (ikke en overbelastning på parametertype) fordi det å lese fra ferdig-kodede
     * utdatabytes er en annen lesemekanisme enn den delte hjelperens `toImageBitmap()`-sti — et
     * eget navn sparer neste leser for å måtte sjekke hvilken overload som traff.
     */
    private fun outputCornerColor(bytes: ByteArray, fromRight: Boolean): String {
        val img = ImageIO.read(bytes.inputStream())
        val x = if (fromRight) img.width - 10 else 10
        return dominantColor(img.getRGB(x, 10))
    }

    @Test
    fun `a landscape photo comes out square`() {
        val out = normalised(jpeg(400, 300), crop = null)
        val (w, h) = dimensionsOf(assertNotNull(out))
        assertTrue(w == h, "bredden $w matchet ikke høyden $h")
    }

    @Test
    fun `a portrait photo comes out square`() {
        val out = normalised(jpeg(300, 400), crop = null)
        val (w, h) = dimensionsOf(assertNotNull(out))
        assertTrue(w == h, "bredden $w matchet ikke høyden $h")
    }

    /**
     * Bruker `cornerJpeg` (hjørnefarget kilde, løftet til `PhotoTestFixtures.kt`) i stedet for den
     * lokale sjakkbrett-`jpeg(...)`, men merk hva den IKKE beviser alene: for 800×200 med
     * `crop = null` er det midtstilte kvadratet `CropRect(x=300, y=0, side=200)`, og hjørnet nær
     * utdataens (10, 10) faller i kildens øverste venstre kvadrant (rød) — men en implementasjon
     * som ignorerer `crop` og strekker HELE 800×200-kilden til 200×200 gir samme røde hjørne her,
     * for kilden er horisontalt symmetrisk i fargelegging. Assertionen pinner altså kvadrering pluss
     * «et plausibelt venstre-hjørne», ikke posisjonen til det midtstilte utsnittet i seg selv — se
     * `an explicit crop is drawn from its own position not the centre` for testen som faktisk
     * skiller riktig posisjon fra full strekking. Verdien er målt ved å kjøre testen, ikke bare
     * regnet ut for hånd.
     */
    @Test
    fun `a very wide photo comes out square`() {
        val out = normalised(cornerJpeg(800, 200), crop = null)
        val (w, h) = dimensionsOf(assertNotNull(out))
        assertTrue(w == h, "bredden $w matchet ikke høyden $h")
        assertEquals(
            "red",
            outputCornerColor(out, fromRight = false),
            "hjørnefargen er ikke konsistent med et midtstilt utsnitt av cornerJpeg",
        )
    }

    @Test
    fun `an already square photo stays square`() {
        val out = normalised(jpeg(500, 500), crop = null)
        val (w, h) = dimensionsOf(assertNotNull(out))
        assertTrue(w == h, "bredden $w matchet ikke høyden $h")
    }

    /**
     * Uten denne er fiksen ikke sann. Et resultat som fortsatt bærer en orienteringstag kan bli
     * forvrengt igjen av den neste forbrukeren som leser den.
     *
     * Inputen er en ekte, dekodbar EXIF-orientering-6-blokk spleiset inn i en hjørnefarget kilde
     * (`withOrientation`/`cornerJpeg`, løftet til `PhotoTestFixtures.kt`), ikke en plain
     * `jpeg(400, 300)`. `ImageIO.write(..., "jpg", ...)` skriver aldri noen APP1-blokk selv, så
     * inputen hadde ingen EXIF å begynne med — en implementasjon som kopierte kildebytene rått ut i
     * stedet for å dekode/beskjære/kode på nytt ville ha bestått den gamle testen stille, fordi
     * «ingen EXIF inn» trivielt gir «ingen EXIF ut» uansett hva koden gjør. Med en ekte EXIF-blokk i
     * inputen blir den rå-kopi-mutasjonen dødelig (se fiksrunde 1-rapporten).
     *
     * Hjørnefarge-assertionene pinner i tillegg at pikslene faktisk kommer ut oppreist: med
     * `crop = null` går det midtstilte kvadratet mot det ROTERTE bildets mål
     * (`centredSquare(image.width, image.height)`), så et resultat som glemte å bake inn
     * orienteringen ville krysset et annet utsnitt og gitt andre hjørnefarger her enn en
     * implementasjon som roterer riktig. Verdiene er målt ved å kjøre testen, ikke bare utledet.
     */
    @Test
    fun `the result carries no exif at all`() {
        val out = assertNotNull(normalised(withOrientation(cornerJpeg(400, 300), 6), crop = null))
        assertTrue(!hasExif(out), "resultatet har fortsatt en APP1-blokk")
        assertEquals(1, exifOrientation(out))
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
     * F1 (sluttreview) — blokkerende regresjon: `Surface.makeRasterN32Premul` (skia) og
     * `Bitmap.createBitmap(ARGB_8888)` (android) starter gjennomsiktige, og JPEG-koderen flater
     * alfa 0 til svart uten et eksplisitt bunnfyll. MÅLT i sluttreviewen, uten fyllet: samme kilde
     * som her (400×400, venstre halvdel hvit, høyre halvdel helt gjennomsiktig) ga
     * venstre=(255,255,255) høyre=(0,0,0) SVART. Dette er en regresjon — før denne greina gikk de
     * plukkede bytene rett opp, så en PNG med gjennomsiktighet beholdt den — og en brukervendt en:
     * utsnittsvelgeren tegner `ImageBitmap`-en med alfa intakt, så brukeren ser gjennomsiktig i
     * arket mens fila som faktisk lagres ble svart. Hvitt er fasiten, ikke bare "ikke svart": det
     * er det konvensjonelle valget når JPEG flater ut alfa.
     *
     * Ville denne bestått om fyllet ikke fantes? Nei — verifisert manuelt ved å fjerne
     * `surface.canvas.clear(Color.WHITE)`/`out.eraseColor(Color.WHITE)` og kjøre testen: den blir
     * rød fordi høyre hjørne kommer ut svart (dominantColor havner i `unknown(0,0,0)`, ikke
     * "white"), ikke av noen annen grunn — venstre halvdel (alt opaque) er upåvirket, så det er
     * spesifikt det gjennomsiktige feltet som svikter uten fyllet.
     */
    @Test
    fun `a transparent area comes out white not black`() {
        val out = assertNotNull(normalised(halfTransparentPng(400, 400), crop = null))
        assertEquals(
            "white",
            outputCornerColor(out, fromRight = false),
            "venstre halvdel var ugjennomsiktig hvit i kilden og skal fortsatt være hvit",
        )
        assertEquals(
            "white",
            outputCornerColor(out, fromRight = true),
            "høyre halvdel var helt gjennomsiktig i kilden — skal fylles hvitt, ikke bli svart",
        )
    }

    @Test
    fun `a photo larger than the target is scaled down to it`() {
        val out = assertNotNull(normalised(jpeg(3000, 2400), crop = null))
        val (w, _) = dimensionsOf(out)
        assertEquals(PersonPhotoTargetPx, w)
    }

    /**
     * Et lite bilde blir ikke blåst opp. Å skalere 200 px til 2048 gir en uskarp fil som er ti
     * ganger større uten å inneholde mer.
     */
    @Test
    fun `a photo smaller than the target keeps its own size`() {
        val out = assertNotNull(normalised(jpeg(200, 200), crop = null))
        val (w, _) = dimensionsOf(out)
        assertEquals(200, w)
    }

    @Test
    fun `the default crop is the centred square`() {
        assertEquals(CropRect(50, 0, 300), centredSquare(400, 300))
        assertEquals(CropRect(0, 50, 300), centredSquare(300, 400))
        assertEquals(CropRect(0, 0, 300), centredSquare(300, 300))
    }

    /**
     * Etter #874 er dette DEKODINGENS svar, ikke normaliseringens: `normalisePersonPhoto` tar et
     * ferdig dekodet bilde inn og kan ikke lenger svare «dette er ikke et bilde». Det er nettopp
     * det skillet som lar `PersonScreen` si «kunne ikke lagres» om en koding som svikter etter at
     * bildet er vist, i stedet for «ikke et format vi tar imot».
     */
    @Test
    fun `bytes that are not an image never reach the normaliser`() {
        assertNull(decodeUpright(ByteArray(64) { 0x7F }))
    }

    /**
     * Grensa gjelder fila som faktisk lastes opp. Et tolvmegapikslers originalbilde er langt over
     * 5 MB og skal bli lite nok, ikke avvist — brukeren skjønner ikke hvorfor telefonens eget
     * kamerabilde er «for stort».
     */
    @Test
    fun `a twelve megapixel original ends up well under the bucket limit`() {
        val out = assertNotNull(normalised(jpeg(4032, 3024), crop = null))
        assertTrue(out.size < 5 * 1024 * 1024, "resultatet var ${out.size} byte")
    }

    /**
     * `clampToImage` er det eneste stedet `crop` blir gjort trygt før det når en
     * plattformimplementasjon. Task 4s utsnittsvelger er dragbasert, så et rektangel som akkurat
     * overhenger kanten (float→Int-avrunding) er et realistisk inndata, ikke et påfunnet
     * kanttilfelle.
     */
    @Test
    fun `clampToImage shrinks a crop that overhangs the image edge`() {
        assertEquals(CropRect(250, 250, 50), clampToImage(CropRect(250, 250, 51), width = 300, height = 300))
    }

    @Test
    fun `clampToImage leaves an in bounds crop untouched`() {
        assertEquals(CropRect(50, 0, 300), clampToImage(CropRect(50, 0, 300), width = 400, height = 300))
    }

    /**
     * Ingen positivt kvadrat er igjen å klemme til når utsnittet starter på eller utenfor kanten.
     * `null` her er ærligere enn et tomt eller skjevt bilde.
     */
    @Test
    fun `clampToImage gives nothing when the crop starts outside the image`() {
        assertNull(clampToImage(CropRect(300, 0, 50), width = 300, height = 300))
        assertNull(clampToImage(CropRect(0, 300, 50), width = 300, height = 300))
    }

    /**
     * Samme klemming, men gjennom `normalisePersonPhoto` – beviser at et overhengende `crop` ikke
     * kaster eller stille produserer et skjevt bilde, men i stedet gir et ærlig, mindre kvadrat.
     */
    @Test
    fun `a crop rect that overhangs the edge by one pixel still normalises`() {
        val out = assertNotNull(normalised(jpeg(300, 300), crop = CropRect(250, 250, 51)))
        val (w, h) = dimensionsOf(out)
        assertTrue(w == h, "bredden $w matchet ikke høyden $h")
        assertEquals(50, w, "klemmingen skulle gitt en 50 px kant, ikke $w")
    }

    @Test
    fun `a crop rect entirely outside the image normalises to nothing`() {
        assertNull(normalised(jpeg(300, 300), crop = CropRect(300, 0, 50)))
    }

    /**
     * Ingen test over rører pikselinnholdet for et eksplisitt `crop` — `a crop rect that overhangs
     * the edge by one pixel still normalises` bruker `CropRect(250, 250, 51)` på et kvadratisk
     * 300×300-bilde, symmetrisk i x og y, og sjekker bare dimensjoner. En x/y-ombytting i en
     * plattformimplementasjon (f.eks. `Rect.makeXYWH(crop.y, crop.x, ...)`) ville vært usynlig for
     * hele suiten slik den sto.
     *
     * `cornerJpeg(400, 300)`: venstre er `x < 200`, topp er `y < 150`. `CropRect(250, 0, 50)` ligger
     * rent til høyre (`x` fra 250 til 300) og øverst (`y` fra 0 til 50) — grønn kvadrant.
     * `CropRect(0, 200, 50)` ligger rent til venstre (`x` fra 0 til 50) og nederst (`y` fra 200 til
     * 250) — blå kvadrant. Begge rektanglene er asymmetriske i BEGGE akser: en implementasjon som
     * bytter om `x` og `y` før tegning ville for det første rektanglet i stedet truffet `x` fra 0 til
     * 50 og `y` fra 250 til 300 (venstre, nederst — blå, ikke grønn), og for det andre `x` fra 200 til
     * 250 og `y` fra 0 til 50 (høyre, øverst — grønn, ikke blå): begge assertions ville feilet, hver
     * med akkurat den andre testens forventede farge. Fargene er målt ved å kjøre testen, ikke bare
     * regnet ut for hånd.
     */
    @Test
    fun `an explicit crop is drawn from its own position not the centre`() {
        assertEquals(
            "green",
            outputCornerColor(
                assertNotNull(normalised(cornerJpeg(400, 300), CropRect(250, 0, 50))),
                fromRight = false,
            ),
        )
        assertEquals(
            "blue",
            outputCornerColor(
                assertNotNull(normalised(cornerJpeg(400, 300), CropRect(0, 200, 50))),
                fromRight = false,
            ),
        )
    }
}
