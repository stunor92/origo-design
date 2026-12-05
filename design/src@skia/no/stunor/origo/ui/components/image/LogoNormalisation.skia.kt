package no.stunor.origo.ui.components.image

import org.jetbrains.skia.EncodedImageFormat

internal actual fun encodeSameFormat(image: DecodedImage, contentType: String): ByteArray? {
    val format = when (contentType) {
        "image/png" -> EncodedImageFormat.PNG
        "image/jpeg" -> EncodedImageFormat.JPEG
        // WebP omkodes ikke — vi svarer null, og `normaliseOrganisationLogo` beholder originalen.
        // Grunnen er ikke forsiktighet: skia KAN ikke kode tapsfri WebP gjennom API-et vi har.
        //
        // MÅLT (jvm, skiko 0.150.1), på logo-lignende innhold og ikke et fotografi: et 200×200
        // rutemønster i flate farger. Varianten er lest av chunk-signaturen i de kodede bytene:
        //
        //   ugjennomsiktig,  quality  85 -> "VP8 " (tapsbasert),  7430 byte, 38733/40000 endret
        //   ugjennomsiktig,  quality 100 -> "VP8 " (tapsbasert),  9046 byte, 34324/40000 endret
        //   med alfakvadrant, quality 85 -> "VP8X" (tapsbasert
        //                                   farge + tapsfri ALPH), 12056 byte, 29609/40000 endret
        //
        // Den siste er den viktigste: alfakanalen OVERLEVER, fargene gjør det ikke. En logo med
        // gjennomsiktighet ser altså ut til å ha klart seg hvis man bare sjekker alfa.
        //
        // Til sammenligning, samme bilde og samme kall med PNG: 0/40000 endret. Det er den grenen
        // over som derfor er trygg, og denne som ikke er det.
        //
        // Kvalitet 100 er altså IKKE en bakvei til tapsfri her, slik den er i Skias eldre
        // `SkEncodeImage`-sti. Og det finnes ingenting å overstyre det med: skiko 0.150.1 har ingen
        // WebP-koderklasse i det hele tatt, og `Image.encodeToData` tar bare
        // `(format, quality, pngCompressionLevel)` — MÅLT med `javap` på `skiko-awt-0.150.1.jar` og
        // lest i kildene til samme artefakt. Den tredje parameteren gjelder PNG, ikke WebP.
        //
        // Android har derimot `WEBP_LOSSLESS`. Å bruke den bare der ville gitt to materielt ulike
        // filer fra samme kilde, som var #873 punkt 1. Husregelen som avgjør hvilken vei den
        // asymmetrien løses står i KDoc-en på `encodeSameFormat` i `LogoNormalisation.kt`.
        "image/webp" -> return null
        else -> return null
    }
    // `Data`-en fra `encodeToData` arver skikos `Managed` og må lukkes, men IKKE med `use {}`:
    // `Managed` implementerer `AutoCloseable` bare på jvm. På wasmJs, iosArm64 og
    // iosSimulatorArm64 finnes ikke den konformansen — se `PhotoNormalisation.skia.kt` der `use`
    // brøt bygget på nettopp de tre målene. `close()` finnes derimot overalt, så try/finally er
    // den bærbare formen.
    //
    // `image.image` (kildebildet, eid av `DecodedImage`) skal IKKE lukkes her.
    return runCatching {
        val data = image.image.encodeToData(format, ImageJpegQuality)
        try {
            data?.bytes
        } finally {
            data?.close()
        }
    }.getOrNull()
}
