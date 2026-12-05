package no.stunor.origo.ui.components.image

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Et dekodet bilde med rotasjonen allerede bakt inn i pikslene.
 *
 * [width] og [height] er målene slik bildet SKAL vises, ikke slik bytene lå. Det er forskjellen
 * som gjorde profilbilder forvrengt på web, og etter dekodingen finnes den ikke lenger.
 */
expect class DecodedImage {
    val width: Int
    val height: Int

    /** Til visning i utsnittsvelgeren. */
    fun toImageBitmap(): ImageBitmap

    /**
     * Frigjør rasteret bak bildet. Idempotent er ikke lovet — kall den én gang, når bildet er
     * ferdig brukt.
     *
     * Rasteret er ikke noe søppelsamleren rydder i tide: på Android er det en `Bitmap` som må
     * resirkuleres, på Skia native minne bak et `Image`/`Bitmap`-par. Et 12-megapikslers bilde er
     * rundt 48 MB, og uten denne kunne ikke kalleren gi det fra seg i det hele tatt — hver
     * fallback-sti forkastet et fullt raster og lot det ligge (#872).
     *
     * [toImageBitmap] deler piksler med rasteret, så alt som fortsatt tegner bildet må være ute av
     * bildet før dette kalles. Se `PersonScreen`, som knytter lukkingen til at bildet slutter å
     * være utsnittsarkets tilstand — da er arket tatt ut av komposisjonen før lukkingen skjer.
     */
    fun close()
}

/**
 * Dekoder [bytes] og baker inn EXIF-rotasjonen, eller null når det ikke er et bilde vi kan lese.
 *
 * Null og ikke et kast: en fil som ikke lar seg dekode skal møte brukeren som «dette er ikke et
 * bilde vi tar imot», ikke som en krasj. Det er også det eneste stedet den beskjeden hører hjemme:
 * alt som skjer ETTER at dekodingen lyktes — beskjæringen, kodingen — har med lagringen å gjøre og
 * skal si «kunne ikke lagres» (#874). Derfor tar [normalisePersonPhoto] et ferdig dekodet bilde og
 * ikke bytes.
 *
 * Kalleren eier bildet som kommer ut og skal lukke det med [DecodedImage.close] når det er ferdig
 * brukt. Ingen av funksjonene som TAR et [DecodedImage] lukker det for deg.
 *
 * Denne felles kontrakten lover ingen øvre grense på bildestørrelse — og det finnes ingen delt en.
 * `DecodedImage.skia.kt` avviser bilder over 100 megapiksler, som en plattformvakt mot ikke-fangbar
 * minnevekst i wasm sitt lineære minne (se KDoc-en der); Android har ingen tilsvarende grense.
 * Asymmetrien er bevisst, ikke et hull i denne kontrakten.
 */
expect fun decodeUpright(bytes: ByteArray): DecodedImage?
