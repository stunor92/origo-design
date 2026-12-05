package no.stunor.origo.ui.components.image

/**
 * Bildets EXIF-orientering, 1–8, eller 1 når den ikke finnes eller ikke lar seg lese.
 *
 * Leses her framfor å overlates til plattformen, av samme grunn som `imageMimeType` leser magiske
 * bytes framfor å tro på `File.type`: plattformene er uenige. Coil på wasm melder bildets mål fra
 * FØR rotasjonen mens den dekodede bitmappen har den anvendt, og da regner ContentScale mot
 * omvendt sideforhold og forvrenger bildet. Når vi leser taggen selv og baker rotasjonen inn i
 * pikslene, finnes ikke uenigheten lenger — fila er enig med seg selv.
 *
 * Det symptomet er også det beste indisiet vi har for at `decodeUpright` i `src@skia` (som dekker
 * jvm, men også iosArm64, iosSimulatorArm64 og wasmJs) er trygg på wasm uten å slå opp denne
 * funksjonen: en kodek som melder mål fra FØR rotasjonen mens pikslene har den anvendt, er FORENLIG
 * MED en kodek som retter opp orienteringen selv ved dekoding — samme oppførsel som er MÅLT for
 * Skias `Image.makeFromEncoded` på jvm. Det er ikke et bevis: symptomet er observert i Coils
 * pipeline, og Coil kan selv anvende EXIF-orienteringen oppå Skia (i stedet for at
 * `Image.makeFromEncoded` gjør det direkte) — i så fall ville et rått `Image.makeFromEncoded`-kall
 * på wasm ikke nødvendigvis orientere selv, og antakelsen ville ikke holdt der uten Coil i veien.
 * Ingen tilsvarende observasjon finnes for iOS.
 *
 * Alt som ikke lar seg lese gir 1. En ødelagt tag skal ikke koste brukeren bildet; i verste fall
 * vises det rotert, og det er uendelig mye bedre enn en feilmelding.
 *
 * ## Tre containere, én TIFF-leser (#902 punkt 2)
 *
 * Orienteringstaggen bor i den samme TIFF-strukturen uansett filformat; det som skiller formatene
 * er bare hvor den strukturen er gjemt. JPEG bærer den i et APP1-segment med «Exif\0\0» foran,
 * PNG i en `eXIf`-chunk og WebP i en `EXIF`-chunk inne i RIFF-en. Derfor finner
 * [orientationTiffRange] fram til strukturen per container, og [orientationInTiff] leser den —
 * én parser, ikke tre.
 *
 * Fram til #902 leste denne funksjonen bare JPEG og svarte 1 på alt annet. Det gjorde at en PNG
 * med en ekte `eXIf`-chunk aldri ble rettet opp, verken i visningen eller i lagringen.
 *
 * **Å utvide DENNE funksjonen alene ville vært en feil**, og det er verdt å skrive ned: Android
 * roterer manuelt basert på svaret herfra, mens skia-siden stolte på at dekoderen orienterte selv.
 * Det gjør den for JPEG (målt), men IKKE for PNG (også målt — se `DecodedImage.skia.kt`). En
 * utvidet parser uten den tilhørende endringen i skias dekodesti ville derfor gitt en NY
 * plattformforskjell: en rotert PNG-logo rettet opp på Android og stående skjev på web. De to
 * endringene hører sammen.
 */
internal fun exifOrientation(bytes: ByteArray): Int {
    val range = orientationTiffRange(bytes) ?: return 1
    return orientationInTiff(bytes, range.first, range.second) ?: 1
}

/**
 * Hvor TIFF-strukturen med orienteringstaggen ligger i [bytes] — `from` til `until` — eller null
 * når containeren ikke bærer en.
 *
 * Hver gren går gjennom containerens egen segment-/chunk-liste framfor å lete etter «Exif» i rå
 * bytes. Et søk ville truffet strengen hvor som helst, også midt i komprimerte pikseldata.
 */
private fun orientationTiffRange(bytes: ByteArray): Pair<Int, Int>? {
    fun u8(i: Int) = bytes[i].toInt() and 0xFF
    fun be16(i: Int) = (u8(i) shl 8) or u8(i + 1)
    fun be32(i: Int) = (u8(i) shl 24) or (u8(i + 1) shl 16) or (u8(i + 2) shl 8) or u8(i + 3)
    fun le32(i: Int) = (u8(i + 3) shl 24) or (u8(i + 2) shl 16) or (u8(i + 1) shl 8) or u8(i)

    return when (exifContainer(bytes)) {
        null -> null

        ExifContainer.Jpeg -> {
            var i = 2
            var found: Pair<Int, Int>? = null
            while (found == null && i + 3 < bytes.size) {
                if (u8(i) != 0xFF) { i++; continue }
                val marker = u8(i + 1)
                // Start of scan eller end of image: herfra er det bildedata, ingen flere segmenter.
                if (marker == 0xDA || marker == 0xD9) break
                if (marker == 0xD8 || marker in 0xD0..0xD7) { i += 2; continue }
                val segLen = be16(i + 2)
                if (segLen < 2) break
                val until = minOf(i + 2 + segLen, bytes.size)
                // APP1 begynner med «Exif\0\0»; TIFF-en står rett etter de seks bytene.
                if (marker == 0xE1 && until - (i + 4) >= 6 &&
                    u8(i + 4) == 0x45 && u8(i + 5) == 0x78 && u8(i + 6) == 0x69 &&
                    u8(i + 7) == 0x66 && u8(i + 8) == 0 && u8(i + 9) == 0
                ) {
                    found = (i + 10) to until
                }
                i += 2 + segLen
            }
            found
        }

        // PNG: 8 byte signatur, så chunks på formen lengde(4, big-endian) + type(4) + data + crc(4).
        // `eXIf`-chunkens data ER TIFF-strukturen, uten «Exif\0\0» foran.
        ExifContainer.Png -> {
            var i = 8
            var found: Pair<Int, Int>? = null
            while (found == null && i + 8 <= bytes.size) {
                val length = be32(i)
                if (length < 0 || i + 12 + length > bytes.size) break
                val type = be32(i + 4)
                if (type == 0x49454E44) break // IEND
                if (type == 0x65584966) found = (i + 8) to (i + 8 + length) // eXIf
                i += 12 + length
            }
            found
        }

        // WebP: RIFF-header på 12 byte, så chunks på formen type(4) + lengde(4, LITTLE-endian) +
        // data, hver padet til partall. `EXIF`-chunkens data er TIFF-strukturen — men enkelte
        // skrivere legger «Exif\0\0» foran den likevel, så den hoppes over når den er der.
        ExifContainer.WebP -> {
            var i = 12
            var found: Pair<Int, Int>? = null
            while (found == null && i + 8 <= bytes.size) {
                val type = be32(i)
                val length = le32(i + 4)
                if (length < 0 || i + 8 + length > bytes.size) break
                if (type == 0x45584946) { // EXIF
                    var from = i + 8
                    val until = i + 8 + length
                    if (until - from >= 6 &&
                        u8(from) == 0x45 && u8(from + 1) == 0x78 && u8(from + 2) == 0x69 &&
                        u8(from + 3) == 0x66 && u8(from + 4) == 0 && u8(from + 5) == 0
                    ) {
                        from += 6
                    }
                    found = from to until
                }
                i += 8 + length + (length and 1)
            }
            found
        }
    }
}

/**
 * Orienteringen i TIFF-strukturen mellom [from] og [until], eller null når den ikke bærer taggen.
 *
 * Tar TIFF-en direkte og ikke containerens innpakning: [orientationTiffRange] har alt pekt forbi
 * «Exif\0\0» der den finnes, slik at denne leseren er den samme for JPEG, PNG og WebP.
 */
private fun orientationInTiff(bytes: ByteArray, from: Int, until: Int): Int? {
    fun u8(i: Int) = bytes[i].toInt() and 0xFF
    if (until > bytes.size || until - from < 8) return null

    val tiff = from
    val bigEndian = when {
        u8(tiff) == 0x4D && u8(tiff + 1) == 0x4D -> true   // "MM"
        u8(tiff) == 0x49 && u8(tiff + 1) == 0x49 -> false  // "II"
        else -> return null
    }
    fun u16(i: Int) = if (bigEndian) (u8(i) shl 8) or u8(i + 1) else (u8(i + 1) shl 8) or u8(i)
    fun u32(i: Int) = if (bigEndian) {
        (u8(i) shl 24) or (u8(i + 1) shl 16) or (u8(i + 2) shl 8) or u8(i + 3)
    } else {
        (u8(i + 3) shl 24) or (u8(i + 2) shl 16) or (u8(i + 1) shl 8) or u8(i)
    }

    if (u16(tiff + 2) != 42) return null
    // Offseten er et 32-bits tall fra fila. Med høyeste bit satt blir den negativ som Int, og en
    // sjekk som bare ser oppover ville sluppet den forbi og indeksert utenfor arrayet. Bytene kommer
    // fra en fil brukeren valgte, så dette er en vakt mot ekte input og ikke mot en tenkt.
    val ifdOffset = u32(tiff + 4)
    if (ifdOffset < 0 || ifdOffset > until - tiff) return null
    val ifd = tiff + ifdOffset
    if (ifd < tiff || ifd + 2 > until) return null
    val fields = u16(ifd)
    for (f in 0 until fields) {
        val entry = ifd + 2 + f * 12
        if (entry + 12 > until) return null
        if (u16(entry) == 0x0112) {
            val value = u16(entry + 8)
            return if (value in 1..8) value else 1
        }
    }
    return null
}
