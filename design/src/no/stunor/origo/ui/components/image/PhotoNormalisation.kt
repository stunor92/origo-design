package no.stunor.origo.ui.components.image

/**
 * Største kant på et lagret profilbilde.
 *
 * Flatene i appen trenger langt mindre — største tegning er 80 dp, altså 240 px ved tre ganger
 * pikseltetthet. 2048 er for arena-storskjermen, der et ansikt kan fylle en betydelig del av en
 * 4K-flate. Å lagre for lite nå ville betydd at hver bruker måtte laste opp på nytt den dagen,
 * og det får man ikke folk til.
 */
internal const val PersonPhotoTargetPx = 2048

/**
 * Kvaliteten vi koder JPEG med, uansett hvem som ber om det.
 *
 * 85 er der komprimeringsartefakter slutter å synes i et ansikt. Den gjelder også en rotert
 * klubblogo som må kodes på nytt — men bare når den er JPEG; se KDoc-en på `encodeSameFormat` i
 * `LogoNormalisation.kt` for hvorfor en PNG- eller WebP-logo i praksis aldri når en koder som
 * bruker denne konstanten. Derfor et navn uten «person» i seg.
 */
internal const val ImageJpegQuality = 85

/**
 * Utsnittet, i piksler på det OPPREISTE bildet — altså etter at [decodeUpright] har bakt inn
 * rotasjonen. Alltid kvadratisk: profilbildet tegnes i en sirkel overalt.
 */
data class CropRect(val x: Int, val y: Int, val side: Int)

/** Det midtstilte kvadratet. Forslaget velgeren åpner med. */
internal fun centredSquare(width: Int, height: Int): CropRect {
    val side = minOf(width, height)
    return CropRect(x = (width - side) / 2, y = (height - side) / 2, side = side)
}

/**
 * Bildet slik det skal lagres: kvadratisk JPEG uten EXIF, høyst [PersonPhotoTargetPx] på kanten.
 *
 * Tar et ferdig dekodet [image] og ikke bytes, av to grunner som henger sammen:
 *
 * 1. **Ett raster, ikke to (#872).** Kalleren har allerede dekodet bildet for å vise det i
 *    utsnittsarket. Tok denne funksjonen bytes, ville den dekodet de samme bytene om igjen — for et
 *    12-megapikslers bilde to fulle rasteriseringer og to ~48 MB-allokeringer, der én alt er i
 *    hånden.
 * 2. **Null betyr én ting (#874).** Med dekodingen utenfor kan `null` herfra bare bety at [crop]
 *    ikke lot seg klemme til noe kvadratisk innenfor bildet (se [clampToImage]), eller at kodingen
 *    feilet. Begge deler er «bildet kunne ikke lagres», aldri «dette er ikke et bilde vi tar imot»
 *    — den beskjeden hører til [decodeUpright], som kjørte før arket ble vist. Kalleren kan derfor
 *    si det riktige uten å gjette.
 *
 * Funksjonen eier ikke [image] og lukker det ikke. Den som dekodet, lukker — se
 * [DecodedImage.close].
 *
 * [crop] null betyr det midtstilte kvadratet. Et bilde som allerede er mindre enn målet skaleres
 * ikke opp: å blåse 200 px til 2048 gir en uskarp fil som er mange ganger større uten å inneholde
 * mer.
 */
fun normalisePersonPhoto(image: DecodedImage, crop: CropRect?): ByteArray? {
    val rect = clampToImage(crop ?: centredSquare(image.width, image.height), image.width, image.height)
        ?: return null
    val target = minOf(PersonPhotoTargetPx, rect.side)
    return encodeSquareJpeg(image, rect, target, ImageJpegQuality)
}

/**
 * Klemmer [rect] til å ligge helt innenfor et bilde på [width]×[height], eller `null` når det ikke
 * lar seg klemme til noe kvadratisk i det hele tatt.
 *
 * Task 4s utsnittsvelger er dragbasert: float→Int-avrunding på kanten kan gi f.eks.
 * `rect.x + rect.side == width + 1`. ANTATT, ikke målt: at ingen av plattformenes tegnekall
 * (`Canvas.drawImageRect` på Skia, `Canvas.drawBitmap` på Android) kaster på det, men i stedet
 * stille produserer hvert sitt gale bilde — ingen test i denne modulen sender et overhengende
 * `rect` forbi denne klemmingen og ned i et faktisk tegnekall. Risikoen ved å ta feil er uansett
 * null: klemmingen under skjer først og ubetinget, så et upinnet tegnekall aldri når et
 * ugyldig `rect`. Denne klemmingen skjer her, i felles kode, ett sted, framfor å stole på at
 * [rect] alltid er gyldig i begge plattformimplementasjonene.
 *
 * Ved overheng krympes kvadratet (ankret i `rect.x`/`rect.y`) til å få plass — det er fortsatt et
 * ærlig, om enn litt mindre, utsnitt av det brukeren valgte. Bare når det ikke finnes noe positivt
 * kvadrat igjen (f.eks. `rect.x >= width`) gis `null` tilbake: en `null` her er ærligere enn et
 * skjevt eller tomt bilde.
 */
internal fun clampToImage(rect: CropRect, width: Int, height: Int): CropRect? {
    val x = rect.x.coerceIn(0, maxOf(0, width))
    val y = rect.y.coerceIn(0, maxOf(0, height))
    val side = minOf(rect.side, width - x, height - y)
    if (side <= 0) return null
    return CropRect(x, y, side)
}

/**
 * Tegner [crop] fra [image] inn i et kvadrat på [targetPx] og koder det som JPEG uten metadata.
 *
 * Plattformspesifikk fordi kodingen er det, ikke fordi logikken er det — avgjørelsene om hva som
 * skal beskjæres og hvor stort det blir tas i felles kode over.
 */
internal expect fun encodeSquareJpeg(
    image: DecodedImage,
    crop: CropRect,
    targetPx: Int,
    quality: Int,
): ByteArray?
