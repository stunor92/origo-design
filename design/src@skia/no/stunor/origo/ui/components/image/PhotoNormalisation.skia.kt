package no.stunor.origo.ui.components.image

import org.jetbrains.skia.Color
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Surface

internal actual fun encodeSquareJpeg(
    image: DecodedImage,
    crop: CropRect,
    targetPx: Int,
    quality: Int,
): ByteArray? = runCatching {
    // `Surface`, snapshot-`Image`-et og `Data`-en fra `encodeToData` må alle lukkes, men IKKE med
    // `use {}`: skikos `Managed` implementerer `AutoCloseable` bare på JVM. På wasmJs, iosArm64 og
    // iosSimulatorArm64 — som alle er med i `skia`-aliaset — finnes ikke den konformansen, og
    // `use` gir «actual type is Surface, but AutoCloseable? was expected». MÅLT: `./kotlin build -p
    // wasmJs` og `-p iosSimulatorArm64` feilet på nøyaktig de tre kallene. `close()` finnes derimot
    // på alle fire målene, så try/finally er den bærbare formen.
    //
    // `image.image` (kildebildet, eid av `DecodedImage`) skal IKKE lukkes her — bare det vi selv
    // allokerer i denne funksjonen.
    val surface = Surface.makeRasterN32Premul(targetPx, targetPx)
    try {
        // `Surface.makeRasterN32Premul` starter gjennomsiktig, og JPEG har ingen alfakanal —
        // `encodeToData` under flater ut det som står på flata, og alfa 0 blir svart uten dette.
        // MÅLT (sluttreview): en 400×400 PNG med venstre halvdel hvit og høyre halvdel helt
        // gjennomsiktig, kjørt gjennom `normalisePersonPhoto(..., crop = null)`, ga
        // venstre=(255,255,255) høyre=(0,0,0) SVART før denne linja fantes. Dette er en regresjon:
        // før denne greina gikk de plukkede bytene rett opp, så en PNG med gjennomsiktighet beholdt
        // den. Utsnittsvelgeren tegner `ImageBitmap`-en med alfa intakt, så brukeren ser
        // gjennomsiktig i arket og fikk svart i fila — appen viste én ting og lagret en annen.
        // Hvitt og ikke svart: det konvensjonelle valget når JPEG flater ut alfa, og svart bak et
        // ansikt ser ut som en feil mens hvitt ser ut som en bakgrunn.
        surface.canvas.clear(Color.WHITE)
        surface.canvas.drawImageRect(
            image.image,
            Rect.makeXYWH(
                crop.x.toFloat(),
                crop.y.toFloat(),
                crop.side.toFloat(),
                crop.side.toFloat(),
            ),
            Rect.makeWH(targetPx.toFloat(), targetPx.toFloat()),
            // Mipmap-sampling, ikke kubisk (MITCHELL, fiksrunde 1s valg — se RETTELSE i
            // fiksrunde 2-rapporten): `decodeUpright` slipper gjennom opptil 100 megapiksler, så en
            // utsnittsside kan komme opp mot ~10000 px inn mot 2048 px ut, en ~5x nedskalering.
            // MITCHELL sampler et fast 4×4-nabolag og bruker ikke mipmaps — ved 5x består
            // aliaseringen i hovedsak, og kubisk kan i tillegg gi ringing på skarpe kanter. Skias
            // egen anbefaling for minifisering er mipmap-sampling. MÅLT (ikke antatt) at
            // `FilterMipmap`, `FilterMode` og `MipmapMode` finnes på alle fire målene i
            // `skia`-aliaset: klassefilene i `skiko-awt-0.150.1.jar` (jvm, `javap`) og strengene
            // `FilterMipmap`/`MipmapMode`/`FilterMode` i klib-linkdataen (`default/ir/strings.knt`)
            // til `skiko-wasm-js-0.150.1.klib`, `skiko-iosarm64-0.150.1.klib` og
            // `skiko-iossimulatorarm64-0.150.1.klib`. Selve aliaseringsforskjellen MITCHELL vs.
            // mipmap er derimot IKKE målt her (ingen piksel-for-piksel-referansetest i denne
            // modulen) — bare at symbolet finnes og kompilerer på alle fire mål.
            FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR),
            null,
            true,
        )
        val snapshot = surface.makeImageSnapshot()
        try {
            // MÅLT på jvm (testen «the result carries no exif at all» i `PhotoNormalisationTest.kt`
            // leser resultatbytene byte for byte og finner ingen APP1-blokk): `encodeToData` skriver
            // ingen EXIF. `src@skia` gjelder også wasmJs, iosArm64 og iosSimulatorArm64, og ingen
            // test her rører de plattformene — der er den samme påstanden en antakelse, ikke en
            // måling, akkurat som `DecodedImage.skia.kt` skiller mellom målt og antatt for sin egen
            // EXIF-relaterte påstand.
            val data = snapshot.encodeToData(EncodedImageFormat.JPEG, quality)
            try {
                data?.bytes
            } finally {
                data?.close()
            }
        } finally {
            snapshot.close()
        }
    } finally {
        surface.close()
    }
}.getOrNull()
