package no.stunor.origo.ui.components.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

actual class DecodedImage(internal val bitmap: Bitmap) {
    actual val width: Int get() = bitmap.width
    actual val height: Int get() = bitmap.height
    actual fun toImageBitmap(): ImageBitmap = bitmap.asImageBitmap()

    // `recycle()` og ikke bare «slipp referansen»: Androids egen dokumentasjon er at dette er en
    // avansert frigjøring man kan gjøre når man VET at bildet ikke skal tegnes mer, og at
    // søppelsamleren ellers tar det først når den kommer dit. For et 12-megapikslers ansikt er det
    // ~48 MB som ligger igjen til da. Kontrakten i `DecodedImage.kt` er nettopp «lukk når du er
    // ferdig», så her er det trygt.
    //
    // `toImageBitmap()` gir en `ImageBitmap` som DELER denne bitmappen (`asImageBitmap()` pakker
    // den inn, den kopierer ikke). Et tegnekall etter dette gir «Canvas: trying to use a recycled
    // bitmap» — derfor lukker `PersonScreen` først når arket er ute av komposisjonen.
    actual fun close() {
        bitmap.recycle()
    }
}

actual fun decodeUpright(bytes: ByteArray): DecodedImage? {
    if (bytes.isEmpty()) return null
    val decoded = runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
        ?: return null
    val orientation = exifOrientation(bytes)
    // `exifOrientation` klemmer til 1..8, så bare 1 skal treffe denne stien i dag. Sjekken er
    // likevel skrevet mot hele komplementet til 2..8, ikke bare `== 1`: skulle den klemmingen
    // noensinne brytes et annet sted, ville `matrix` under bli identitet for en ukjent
    // orientering, og `Bitmap.createBitmap(decoded, ..., matrix, true)` returnerer da `decoded`
    // selv — og `decoded.recycle()` lenger ned ville resirkulert nøyaktig det bildet vi svarer
    // tilbake, slik at første `width`-lesing kaster `IllegalStateException`. Denne early-returnen
    // er derfor den eneste vakten som trengs; ingen `else`-gren i `when`-et under.
    if (orientation !in 2..8) return DecodedImage(decoded)

    // Denne manuelle roteringen er MED VILJE asymmetrisk mot skia-siden, ikke en forglemmelse:
    // `BitmapFactory.decodeByteArray` anvender ikke EXIF-orienteringen selv, i motsetning til
    // Skias `Image.makeFromEncoded`. Derfor MÅ vi rotere manuelt her for at bildet skal stå rett
    // vei. Fjern ikke denne grenen for å «gjøre plattformene like» — det gjeninnfører
    // forvrengningen på Android.
    //
    // MÅLT (#901), ikke lest: `DecodedImageAndroidTest.BitmapFactory does not apply the exif
    // orientation` dekoder en 400×300 med orienteringstag 6 og får 400×300 tilbake — altså urørt.
    // `decodeUpright rotates exactly once` viser den andre halvdelen: 300×400 ut, med blå øverst
    // til venstre og rød øverst til høyre, samme to farger som Skia-siden måler for samme fil.
    // Var antakelsen feil, ville denne grenen rotert DOBBELT — nøyaktig feilen #871 rettet, bare
    // på motsatt plattform. Mutasjonstestet: fjernes rotasjonen, går den testen rød.
    //
    // Forbeholdet på Skia-siden står fortsatt i `DecodedImage.skia.kt`: MÅLT og fullstendig på jvm
    // med skiko-awt på macOS arm64, men bare et indisium for wasm og en ren antakelse for iOS.
    // `src@android` berøres ikke av den forskjellen — denne fila kompilerer kun for Android og
    // deler aldri kode med `src@skia`.
    //
    // Samme åtte tilfeller som Skia-siden pleide å uttrykke, nå med Matrix. Orienteringen leses av
    // vår egen parser og ikke av ExifInterface — skia-siden bruker derimot Skias egen EXIF-parser
    // (se `DecodedImage.skia.kt`), så der de to er uenige, viser plattformene samme fil ulikt.
    val matrix = Matrix().apply {
        when (orientation) {
            2 -> postScale(-1f, 1f)
            3 -> postRotate(180f)
            4 -> postScale(1f, -1f)
            5 -> { postRotate(90f); postScale(-1f, 1f) }
            6 -> postRotate(90f)
            7 -> { postRotate(270f); postScale(-1f, 1f) }
            8 -> postRotate(270f)
        }
    }
    val upright = runCatching {
        Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }.getOrNull()
    // `decoded` er alltid ferdig brukt herfra: enten er den erstattet av den roterte kopien, eller
    // roteringen feilet (f.eks. OutOfMemoryError på et 12-megapiksel bilde) og vi svarer null på
    // hele bildet framfor å levere det sideveis eller speilvendt tilbake som om det var rett vei.
    // De eneste stiene som beholder `decoded` er tidlig-returen over (orientering utenfor 2..8),
    // som aldri når hit — så det er trygt å resirkulere den her uansett utfall.
    decoded.recycle()
    return upright?.let { DecodedImage(it) }
}
