package no.stunor.origo.ui.components.image

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Matrix33

actual class DecodedImage(internal val image: Image, private val raster: Bitmap) {
    actual val width: Int get() = image.width
    actual val height: Int get() = image.height

    // Lat, men bare én gang: `asComposeImageBitmap()` pakker inn det samme rasteret uten å kopiere,
    // og `PhotoCropSheet` husker resultatet per `DecodedImage` uansett. Feltet finnes for at
    // klassen skal kunne holde på selve `Bitmap`-en — det er den [close] må lukke, og den som
    // faktisk eier pikslene.
    private val composeBitmap: ImageBitmap by lazy { raster.asComposeImageBitmap() }

    actual fun toImageBitmap(): ImageBitmap = composeBitmap

    // Begge, og i denne rekkefølgen: `Image.makeFromBitmap` deler pikselminne med en immutable
    // `Bitmap` (se kommentaren i `decodeUpright` under), så `image` peker inn i `raster`. Lukkes
    // rasteret først, står `image` igjen og peker på frigjort minne.
    //
    // Skias objekter er `Managed` og ville til slutt blitt ryddet av skikos egen opprydder, men
    // «til slutt» er ikke godt nok her: i wasm sitt lineære minne er det plassen til NESTE bilde
    // som står på spill, og et 12-megapikslers raster er rundt 48 MB.
    actual fun close() {
        image.close()
        raster.close()
    }
}

actual fun decodeUpright(bytes: ByteArray): DecodedImage? {
    if (bytes.isEmpty()) return null
    // Målt, ikke antatt — på jvm med skiko-awt på macOS arm64: for JPEG retter
    // `Image.makeFromEncoded` selv opp EXIF-orienteringen ved dekoding, også de speilvendte taggene
    // (2, 4, 5, 7) — bildet som kommer ut står allerede rett vei, uavhengig av hva SOF0 sier. For
    // JPEG er det derfor ingen manuell rotasjon her: å anvende orienteringen en gang til ville
    // kansellert det Skia allerede gjorde og gitt tilbake akkurat den forvrengningen denne
    // funksjonen finnes for å fjerne. Androids `BitmapFactory` gjør IKKE dette for noen container —
    // se `DecodedImage.android.kt`, som derfor alltid roterer manuelt.
    //
    // For PNG gjør Skia det IKKE (#902, MÅLT: en 400×200 med `eXIf`-orientering 6 kommer ut som
    // 400×200 — urørt). Den forskjellen speiles nederst i denne funksjonen, se
    // [uprightOrientationFor]; testen `skia still does not orient a png on its own` er der for å
    // gå rød den dagen Skia begynner å gjøre det, slik at grenen fjernes framfor å dobbeltrotere.
    //
    // `src@skia` gjelder også iosArm64, iosSimulatorArm64 og wasmJs, og ingen test her rører de
    // plattformene. For wasm er `ExifOrientation.kt`s egen KDoc et indisium (ikke et bevis) på at
    // antakelsen holder der også: den beskriver Coil som melder mål fra FØR rotasjonen mens den
    // dekodede bitmappen har den anvendt — forenlig med en kodek som orienterer selv, samme symptom
    // som er målt her, men se forbeholdet i `ExifOrientation.kt`: Coil kan selv anvende EXIF oppå
    // Skia, så et rått `Image.makeFromEncoded`-kall på wasm ville ikke nødvendigvis orientere selv.
    // For iOS finnes ingen tilsvarende observasjon; det er fortsatt en antakelse der.
    //
    // `Image.makeFromEncoded` er lat: den leser bare headeren og utsetter selve rasteriseringen av
    // pikslene. En forfalsket SOF0 (dimensjoner uten piksler bak seg) kan derfor gi et ikke-null
    // `Image` som lyver om målene sine, uten at noe har feilet ennå — feilen ville først dukket opp
    // langt unna, i et tegnepass. Merk at `Canvas(bitmap).drawImage(image, ...)` (som bibliotekets
    // egen `Image.toComposeImageBitmap()` bruker) IKKE duger til å avdekke dette: MÅLT her lykkes den
    // stille for et 30000×30000-forfalsket bilde uten piksler bak seg — en tegneoperasjon er laget
    // for å være robust, ikke for å rapportere feil.
    //
    // Under tvinges rasteriseringen fram i to steg, `allocPixels` så `readPixels`, hver med sin egen
    // `check`-melding. MÅLT (ikke antatt), FØR 100-megapiksel-taket under fantes: for nettopp det
    // 30000×30000-forfalskede bildet var det `allocPixels` som svarte `false` (allokeringen av
    // ~3,6 GB feilet) — aldri `readPixels`, som ikke nås i det tilfellet. Det var derfor feil av en
    // tidligere versjon av denne kommentaren å tilskrive rasteriseringsfeilen til `readPixels`; det
    // er rettet her. De to sjekkene er likevel begge beholdt, for det finnes ingen garanti for at et
    // bilde som består taket under alltid har nok ledig minne til å allokeres, og selv med en
    // vellykket allokering kan selve rasteriseringen mislykkes av andre grunner enn manglende
    // piksler bak en forfalsket header.
    //
    // Pikseltaket ([MaxImagePixels]) er en PLATTFORMVAKT, ikke en produktregel om bildestørrelse.
    // Tallet og hele begrunnelsen bor nå i `ImageHeader.kt`, fordi `PersonScreen` må kunne stille
    // det samme spørsmålet UTEN å dekode for å velge riktig beskjed (#902 punkt 3). Kort sagt: uten det
    // ville `w*h*4`-allokeringen i `allocPixels` skje for ETHVERT bilde, forfalsket eller ekte, og på
    // jvm absorberes en mislykket allokering av 3,6 GB greit som `false` (se over). I wasm sitt
    // lineære minne er en mislykket minnevekst derimot ikke nødvendigvis et fangbart kast — fanen kan
    // dø i stedet for at `allocPixels` bare svarer `false`. Vakten under avviser derfor bilder over
    // 100 MP FØR allokeringen, uavhengig av om de er ekte eller forfalsket. MÅLT, med taket på plass:
    // det er NÅ dimensjonssjekken som svarer for det samme 30000×30000-forfalskede bildet (900 MP,
    // over taket) — `allocPixels`/`readPixels` når ikke lenger fram i akkurat det tilfellet, selv om
    // det historisk var `allocPixels` som gjorde det, se over. 100 MP er langt over det noen telefon
    // leverer som standard (200 MP-sensorer binner til 12 MP), så i praksis treffer dette bare
    // forfalskede headere — men tallet skal ikke justeres som en produktbeslutning om maks
    // bildestørrelse; det er en vakt mot en ikke-fangbar allokeringsfeil på én plattform.
    //
    // MÅLT: en kuttet JPEG (halvert midt i skanndataene) dekoder likevel fullt ut til et gyldig
    // 400×300-bilde her — Skias JPEG-dekoder er tydeligvis lenient om for lite skanndata og fyller
    // resten. Det er ingen bug i denne funksjonen; det er bare ikke det udekodbare tilfellet vi
    // trodde det var. Se testen for det målte, ikke antatte, utfallet.
    return runCatching {
        val encoded = Image.makeFromEncoded(bytes)
        val width = encoded.width
        val height = encoded.height
        check(width > 0 && height > 0 && width.toLong() * height <= MaxImagePixels) {
            "avviser ${width}x${height}: ugyldig eller over $MaxImagePixels piksler"
        }
        val bitmap = Bitmap()
        val allocated = bitmap.allocPixels(ImageInfo.makeN32Premul(width, height))
        check(allocated) { "allokering av ${width}x${height} feilet" }
        check(encoded.readPixels(bitmap)) { "rasterisering av ${width}x${height} feilet" }
        // `bitmap` er nå det fullstendige, rasteriserte bildet — allerede betalt for over. Gjør det
        // immutable og bygg `image`-feltet FRA rasteret (`Image.makeFromBitmap`) i stedet for å
        // beholde det opprinnelige, late `encoded`-bildet: Skia deler pikselminne for immutable
        // bitmaps, så én og samme raster betjener både denne valideringen, Task 3s
        // `canvas.drawImageRect(image.image, ...)` og visningen via `toImageBitmap()` — uten at noen
        // av dem trigger en ny rasterisering eller kopierer fulloppløsningspikslene på nytt.
        bitmap.setImmutable()
        val image = Image.makeFromBitmap(bitmap)

        // Containere Skia IKKE orienterer selv, rettes opp her (#902 punkt 2). Se
        // [uprightOrientationFor] for hvilke, og hvorfor JPEG ikke er blant dem.
        val orientation = uprightOrientationFor(bytes)
        if (orientation == 1) {
            DecodedImage(image, bitmap)
        } else {
            val rotated = rotateRaster(image, width, height, orientation)
            // Kilden er ferdig brukt uansett utfall: enten er den erstattet av den roterte kopien,
            // eller rotasjonen feilet og vi svarer null på hele bildet framfor å levere det
            // sideveis tilbake som om det sto rett vei. Samme regel som `DecodedImage.android.kt`.
            image.close()
            bitmap.close()
            checkNotNull(rotated) { "rotasjon $orientation av ${width}x${height} feilet" }
        }
    }.getOrNull()
}

/**
 * Orienteringen som fortsatt må bakes inn i pikslene etter at Skia har dekodet [bytes] — eller 1
 * når det ikke er noe igjen å gjøre.
 *
 * Dette er den betingede halvdelen av #902 punkt 2, og betingelsen er hele poenget:
 *
 * * **JPEG gir alltid 1 herfra.** `Image.makeFromEncoded` retter opp JPEG-ens orientering selv —
 *   MÅLT, se kommentaren i [decodeUpright]. Å anvende den en gang til ville dobbeltrotert, som er
 *   nøyaktig feilen #871 rettet.
 * * **PNG og WebP gir taggen.** MÅLT (#902): Skia retter IKKE opp PNG-ens `eXIf`-chunk selv —
 *   en 400×200 med orientering 6 kommer ut som 400×200, altså urørt. Uten denne grenen ville en
 *   utvidet `exifOrientation` gitt en NY plattformforskjell i stedet for å fjerne en: Android
 *   roterer manuelt uansett container, så den samme PNG-en ville stått rett vei der og skjevt her.
 *
 * Asymmetrien mellom containerne er altså Skias, ikke vår — vi speiler den bare.
 */
private fun uprightOrientationFor(bytes: ByteArray): Int =
    when (exifContainer(bytes)) {
        ExifContainer.Png, ExifContainer.WebP -> exifOrientation(bytes).takeIf { it in 2..8 } ?: 1
        ExifContainer.Jpeg, null -> 1
    }

/**
 * Tegner [image] på nytt med [orientation] bakt inn i pikslene, eller null når det ikke lot seg
 * gjøre.
 *
 * De åtte tilfellene uttrykt som affine avbildninger framfor en serie canvas-kall: matrisa er det
 * som faktisk står i EXIF-spesifikasjonen, og rekkefølgen på `translate`/`rotate`/`scale` er den
 * lette tingen å få feil. De fire som inneholder en 90°-dreining (5–8) bytter om målene.
 */
private fun rotateRaster(image: Image, width: Int, height: Int, orientation: Int): DecodedImage? {
    val w = width.toFloat()
    val h = height.toFloat()
    val matrix = when (orientation) {
        2 -> Matrix33(-1f, 0f, w, 0f, 1f, 0f, 0f, 0f, 1f)
        3 -> Matrix33(-1f, 0f, w, 0f, -1f, h, 0f, 0f, 1f)
        4 -> Matrix33(1f, 0f, 0f, 0f, -1f, h, 0f, 0f, 1f)
        5 -> Matrix33(0f, 1f, 0f, 1f, 0f, 0f, 0f, 0f, 1f)
        6 -> Matrix33(0f, -1f, h, 1f, 0f, 0f, 0f, 0f, 1f)
        7 -> Matrix33(0f, -1f, h, -1f, 0f, w, 0f, 0f, 1f)
        8 -> Matrix33(0f, 1f, 0f, -1f, 0f, w, 0f, 0f, 1f)
        else -> return null
    }
    val swaps = orientation in 5..8
    val targetWidth = if (swaps) height else width
    val targetHeight = if (swaps) width else height

    val target = Bitmap()
    if (!target.allocPixels(ImageInfo.makeN32Premul(targetWidth, targetHeight))) {
        target.close()
        return null
    }
    return runCatching {
        val canvas = Canvas(target)
        canvas.concat(matrix)
        canvas.drawImage(image, 0f, 0f)
        target.setImmutable()
        DecodedImage(Image.makeFromBitmap(target), target)
    }.getOrElse {
        target.close()
        null
    }
}
