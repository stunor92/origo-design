package no.stunor.origo.ui.components.image

/**
 * Klubblogoen med orienteringen rettet — og ellers urørt.
 *
 * Ingen beskjæring: en logo er ikke rund, og `OrganisationLogo` tegner den med fri bredde.
 *
 * Er det ingenting å rette, går bytene rett gjennom. Det er ikke latskap: klubblogoer er ofte PNG
 * med gjennomsiktig bakgrunn, og hver omkoding er en sjanse til å miste den. Returnerer vi
 * originalen, kan det ikke skje.
 *
 * Bytes som ikke lar seg dekode returneres også uendret. De har alt bestått `imageMimeType`, og
 * en dekoder som ikke kjenner igjen en variant skal ikke være det som stopper en logo som ellers
 * ville vist seg fint.
 *
 * Ikke-nullbar med vilje (fiksrunde 2, M2): kroppen under returnerer allerede aldri `null` — hver
 * gren ender i enten `bytes` eller `encodeSameFormat(...) ?: bytes`. En nullbar returtype hadde
 * bare invitert en framtidig kaller til `?: return` og dermed mistet logoen, nøyaktig det denne
 * funksjonen finnes for å forby. Ingen produksjonskall bruker funksjonen ennå (kun testfila), så
 * signaturendringen har ingen andre kallsteder å oppdatere.
 */
fun normaliseOrganisationLogo(bytes: ByteArray, contentType: String): ByteArray {
    if (exifOrientation(bytes) == 1) return bytes
    val image = decodeUpright(bytes) ?: return bytes
    // Denne funksjonen dekodet selv, og eier derfor bildet: `finally` og ikke bare en lukking på
    // slutten, fordi `encodeSameFormat` har en fallback-sti (null → `bytes`) som ellers ville
    // forkastet et fullt raster uten å frigjøre det (#872).
    return try {
        encodeSameFormat(image, contentType) ?: bytes
    } finally {
        image.close()
    }
}

/**
 * Koder [image] tilbake i formatet [contentType] navngir, eller null når vi ikke kan gjøre det uten
 * å miste noe.
 *
 * ## Husregelen: en logo omkodes aldri med tap
 *
 * `normaliseOrganisationLogo` finnes for å rette orienteringen, ikke for å komprimere. En logo er
 * flate farger, skarpe kanter og ofte tekst — nettopp innholdet en tapsbasert koder er dårligst på.
 * Regelen er derfor: lar formatet seg skrive tapsfritt, skriver vi det; lar det ikke det, svarer vi
 * null og kalleren beholder originalbytene urørt. En logo som står feil vei er et lite problem, en
 * logo som er blitt utflytende er et permanent et.
 *
 * Det gir tre svar, og de er like på alle plattformer:
 *
 * * **PNG** kodes tapsfritt. MÅLT på skia (jvm, skiko 0.150.1) med et 200×200 rutemønster i flate
 *   farger og en helt gjennomsiktig kvadrant — altså logo-likt innhold, ikke et fotografi: 0 av
 *   40000 piksler endret, alfakanalen i behold.
 * * **JPEG** kodes med [ImageJpegQuality]. Det er det ene bevisste unntaket fra regelen: JPEG ER
 *   tapsbasert fra før og har ingen alfa å miste, så «behold originalen» ville her bare betydd en
 *   logo som blir stående feil vei for alltid.
 * * **WebP** svarer null, og logoen går urørt gjennom. Måletallene står i `.skia.kt`; kort sagt kan
 *   skia ikke kode tapsfri WebP i det hele tatt gjennom API-et vi har.
 *
 * ## Hvorfor WebP ikke bruker den tapsfrie koderen der den finnes (#873 punkt 1)
 *
 * Android har en (`WEBP_LOSSLESS`), skia har ingen. Å bruke den bare på Android ville gitt to
 * materielt ulike filer fra samme kildefil — nøyaktig spriket #873 ba om å bli avklart. Av de to
 * semantikkene som lar seg ha likt overalt — tapsbasert overalt, eller «ikke omkod» overalt — er
 * det bare den siste som er forenlig med regelen over. Derfor den.
 *
 * ## Alfa
 *
 * Denne funksjonen trenger ikke det hvite bunnfyllet `encodeSquareJpeg` fikk (se
 * `PhotoNormalisation.skia.kt`/`.android.kt`, F1 i sluttreviewen): JPEG-grenen er den eneste
 * tapsbaserte som er igjen, og en JPEG-kilde har ingen alfa å miste.
 *
 * ## Hva som faktisk når hit i dag
 *
 * `"image/jpeg"` og `"image/png"`. Fram til #902 var det bare JPEG: `exifOrientation` ga 1 for alt
 * som ikke startet med `FFD8`, så en PNG ble tatt av tidlig-returen i `normaliseOrganisationLogo`
 * med originalbytene urørt, og PNG-grenen under var et forsvar for en dag som ikke hadde kommet.
 * Nå leser parseren `eXIf`-chunken, og grenen er i bruk: en rotert PNG-logo rettes opp, tapsfritt,
 * med alfakanalen i behold.
 *
 * WebP når hit, men går ut igjen som null — skia kan ikke kode tapsfri WebP i det hele tatt (se
 * over), så bytene beholdes urørt med orienteringstaggen i behold. Fila VISES likevel rett vei:
 * `decodeUpright` retter opp orienteringen ved dekoding på begge plattformer. Det er lagringen som
 * beholder taggen, ikke visningen som ignorerer den.
 */
internal expect fun encodeSameFormat(image: DecodedImage, contentType: String): ByteArray?
