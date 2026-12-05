package no.stunor.origo.ui.components.image

/**
 * Bildeformater vi kan lese en header ut av, og — viktigere — hva plattformenes dekodere gjør med
 * EXIF-orienteringen på egen hånd. Se `decodeUpright` i `src@skia`, som er den eneste kalleren som
 * bryr seg om den forskjellen.
 */
internal enum class ExifContainer { Jpeg, Png, WebP }

/** Hvilken container [bytes] er, lest av de magiske bytene — eller null for noe annet. */
internal fun exifContainer(bytes: ByteArray): ExifContainer? {
    fun u8(i: Int) = bytes[i].toInt() and 0xFF
    if (bytes.size >= 3 && u8(0) == 0xFF && u8(1) == 0xD8 && u8(2) == 0xFF) return ExifContainer.Jpeg
    if (
        bytes.size >= 8 &&
        u8(0) == 0x89 && u8(1) == 0x50 && u8(2) == 0x4E && u8(3) == 0x47 &&
        u8(4) == 0x0D && u8(5) == 0x0A && u8(6) == 0x1A && u8(7) == 0x0A
    ) return ExifContainer.Png
    if (
        bytes.size >= 12 &&
        u8(0) == 0x52 && u8(1) == 0x49 && u8(2) == 0x46 && u8(3) == 0x46 &&
        u8(8) == 0x57 && u8(9) == 0x45 && u8(10) == 0x42 && u8(11) == 0x50
    ) return ExifContainer.WebP
    return null
}

/**
 * Taket på hvor mange piksler et bilde kan ha før vi avviser det uten å prøve å dekode det.
 *
 * ## Hva dette tallet ER, og hva det ikke er
 *
 * Det er en PLATTFORMVAKT, ikke en produktbeslutning om maks bildestørrelse. `decodeUpright` i
 * `src@skia` allokerer `w*h*4` byte for rasteret. På jvm absorberes en mislykket allokering av
 * 3,6 GB greit som `false`; i wasm sitt lineære minne er en mislykket minnevekst derimot ikke
 * nødvendigvis et fangbart kast — fanen kan dø i stedet. Taket finnes for den forskjellen.
 *
 * 100 megapiksler er langt over det noen telefon leverer: 200 MP-sensorer binner til 12 MP. I
 * praksis treffer dette derfor bare forfalskede headere. Tallet skal ikke justeres som om det var
 * en produktgrense.
 *
 * ## Hvorfor det likevel er DELT og ikke bare skia-privat (#902 punkt 3)
 *
 * Fordi meldingen skal være sann. Fram til nå lå taket bare inne i skias `decodeUpright`, og et
 * bilde over det svarte `null` på nøyaktig samme måte som en heic-fil — så brukeren fikk «fila må
 * være et PNG-, JPEG- eller WebP-bilde» om en fil som var alle tre deler. Å skille de to krever at
 * noen kan spørre om størrelsen UTEN å dekode, og det svaret må finnes på alle plattformer for at
 * meldingen skal bli lik overalt.
 *
 * Android har fortsatt ingen tilsvarende vakt i sin egen dekodesti, og skal ikke ha en: der er en
 * mislykket allokering et fangbart `OutOfMemoryError`. Det taket brukes til her er å velge riktig
 * BESKJED når dekodingen først har feilet, ikke å innføre en ny grense på Android.
 */
internal const val MaxImagePixels: Long = 100_000_000L

/**
 * Bildets mål lest av headeren alene — uten å dekode en eneste piksel — eller null når bytene ikke
 * er en container vi kjenner, eller headeren er kuttet.
 *
 * Poenget med å lese headeren selv er at den kan leses når dekodingen IKKE kan gjennomføres: et
 * bilde som er for stort til å allokeres har likevel en lesbar header, og det er den forskjellen
 * som lar [MaxImagePixels] velge mellom «for stort» og «ikke et bilde vi tar imot».
 *
 * Målene er slik de står i fila, altså FØR en eventuell EXIF-rotasjon. Til et pikselantall spiller
 * det ingen rolle — `w*h` er det samme uansett vei — og det er det eneste denne funksjonen brukes
 * til.
 */
internal fun imageDimensions(bytes: ByteArray): Pair<Int, Int>? {
    fun u8(i: Int) = bytes[i].toInt() and 0xFF
    fun be16(i: Int) = (u8(i) shl 8) or u8(i + 1)
    fun be32(i: Int) = (u8(i) shl 24) or (u8(i + 1) shl 16) or (u8(i + 2) shl 8) or u8(i + 3)
    fun le16(i: Int) = (u8(i + 1) shl 8) or u8(i)
    fun le24(i: Int) = (u8(i + 2) shl 16) or (u8(i + 1) shl 8) or u8(i)
    fun le32(i: Int) = (u8(i + 3) shl 24) or (u8(i + 2) shl 16) or (u8(i + 1) shl 8) or u8(i)

    return when (exifContainer(bytes)) {
        null -> null

        // IHDR er alltid den første chunken, og bredde/høyde står først i den.
        ExifContainer.Png -> {
            if (bytes.size < 24 || be32(i = 12) != 0x49484452) return null // "IHDR"
            val width = be32(16)
            val height = be32(20)
            if (width <= 0 || height <= 0) null else width to height
        }

        // SOFn bærer målene. C4 (huffman-tabeller), C8 og CC er ikke SOF-markører selv om de
        // ligger i samme tallområde — derfor listen og ikke et enkelt intervall.
        ExifContainer.Jpeg -> {
            var i = 2
            var found: Pair<Int, Int>? = null
            while (found == null && i + 3 < bytes.size) {
                if (u8(i) != 0xFF) { i++; continue }
                val marker = u8(i + 1)
                if (marker == 0xDA || marker == 0xD9) break
                if (marker == 0xD8 || marker in 0xD0..0xD7) { i += 2; continue }
                val segLen = be16(i + 2)
                if (segLen < 2) break
                val isSof = marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC
                if (isSof) {
                    if (i + 9 > bytes.size) break
                    // SOFn: lengde(2), presisjon(1), høyde(2), bredde(2)
                    val height = be16(i + 5)
                    val width = be16(i + 7)
                    if (width > 0 && height > 0) found = width to height else break
                }
                i += 2 + segLen
            }
            found
        }

        // Tre varianter, i den rekkefølgen de kan opptre: VP8X bærer lerretsmålene for en utvidet
        // fil, mens en enkel fil har målene inne i selve VP8-/VP8L-bitstrømmen.
        ExifContainer.WebP -> {
            var i = 12
            var found: Pair<Int, Int>? = null
            while (found == null && i + 8 <= bytes.size) {
                val type = be32(i)
                val length = le32(i + 4)
                if (length < 0 || i + 8 + length > bytes.size) break
                val data = i + 8
                found = when {
                    // VP8X: flagg(1) + reservert(3) + (bredde-1)(3, LE) + (høyde-1)(3, LE)
                    type == 0x56503858 && length >= 10 -> (le24(data + 4) + 1) to (le24(data + 7) + 1)
                    // "VP8 ": frame-tag(3) + sync(3) + bredde(2, LE, 14 bit) + høyde(2, LE, 14 bit)
                    type == 0x56503820 && length >= 10 ->
                        (le16(data + 6) and 0x3FFF) to (le16(data + 8) and 0x3FFF)
                    // "VP8L": signatur(1) + 14 bit bredde-1 + 14 bit høyde-1, LSB først
                    type == 0x5650384C && length >= 5 && u8(data) == 0x2F -> {
                        val bits = le32(data + 1)
                        ((bits and 0x3FFF) + 1) to (((bits ushr 14) and 0x3FFF) + 1)
                    }
                    else -> null
                }
                i += 8 + length + (length and 1)
            }
            found?.takeIf { it.first > 0 && it.second > 0 }
        }
    }
}

/**
 * Om [bytes] er et bilde vi kjenner formatet på, men som er for stort til å dekodes — altså det
 * tilfellet der «prøv en annen fil» er feil råd og «prøv et mindre bilde» er riktig.
 *
 * Svarer false for alt vi ikke kan lese målene på, inkludert heic: da vet vi ikke at størrelsen er
 * problemet, og «ikke et format vi tar imot» er den ærlige beskjeden.
 */
fun isImageTooManyPixels(bytes: ByteArray): Boolean {
    val (width, height) = imageDimensions(bytes) ?: return false
    return width.toLong() * height.toLong() > MaxImagePixels
}
