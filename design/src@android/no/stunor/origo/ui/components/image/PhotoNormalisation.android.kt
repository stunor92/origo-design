package no.stunor.origo.ui.components.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import java.io.ByteArrayOutputStream

internal actual fun encodeSquareJpeg(
    image: DecodedImage,
    crop: CropRect,
    targetPx: Int,
    quality: Int,
): ByteArray? = runCatching {
    // `out` er en egen 2048² ARGB_8888-bitmap (opptil 16 MB) som vi allokerer og eier alene —
    // `image.bitmap` er kildebildet og eies av `DecodedImage`, og skal verken lukkes eller
    // resirkuleres her. `try`/`finally` framfor Task 2s stil (en tidlig-return-vakt bevist trygg med
    // en kommentar): her finnes en reell tidlig-exit-sti (`compress` som svarer `false`), så
    // `finally` er det som faktisk garanterer at `out` blir resirkulert på begge stier.
    val out = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
    try {
        // ARGB_8888 starter gjennomsiktig, og JPEG har ingen alfakanal — `compress` under flater ut
        // det som står på flata, og alfa 0 blir svart uten dette. Samme funn som på Skia-siden (se
        // `PhotoNormalisation.skia.kt`), MÅLT der med en 400×400 PNG (venstre halvdel hvit, høyre
        // halvdel helt gjennomsiktig): venstre=(255,255,255) høyre=(0,0,0) SVART. NÅ OGSÅ MÅLT PÅ
        // ANDROID, med samme fikstur: `PhotoNormalisationAndroidTest.transparent pixels are
        // flattened onto white and not black` (Robolectric NATIVE, ekte android.graphics).
        // Mutasjonstestet — kommenteres linja under ut, kommer høyre halvdel ut `black`.
        out.eraseColor(Color.WHITE)
        // Bilineær filtrering (`FILTER_BITMAP_FLAG`), ett tegnepass. Androids `decodeUpright` (se
        // `DecodedImage.android.kt`) har INGEN øvre grense på bildestørrelse — 100-megapiksel-taket
        // finnes bare i `DecodedImage.skia.kt`, og begrunnelsen der er eksplisitt wasm-spesifikk
        // (vakt mot ikke-fangbar minnevekst i lineært minne), ikke en delt kontrakt (se
        // `DecodedImage.kt`). Et stort utsnitt kan derfor her i prinsippet nedskaleres enda mer enn
        // på Skia-siden, langt mer enn bilineær takler pent. En to-trinns nedskalering (halvere gjentatte
        // ganger med `createScaledBitmap` før siste tegning) ville dempet det, men er IKKE
        // implementert her: `android.graphics.Bitmap` er en ren kompileringsstub i dette prosjektets
        // jvm-testkildesett (se `DecodedImageTest.kt`), så en ny, mer innfløkt
        // nedskaleringsalgoritme her ville landet uten en flate å bedømme den mot: `test@android`
        // (#901) kan nå måle at pikslene havner rett, men ikke om en nedskalering SER pen ut. Ett enkelt bilineært tegnepass er en
        // kjent, forstått kvalitetsavveining; en to-trinns variant bør heller inn som en egen,
        // på-enhet-verifisert endring.
        Canvas(out).drawBitmap(
            image.bitmap,
            Rect(crop.x, crop.y, crop.x + crop.side, crop.y + crop.side),
            Rect(0, 0, targetPx, targetPx),
            Paint(Paint.FILTER_BITMAP_FLAG),
        )
        val stream = ByteArrayOutputStream()
        // MÅLT (#901): `Bitmap.compress(JPEG, ...)` skriver ingen EXIF/APP1-blokk til strømmen, så
        // fila blir enig med seg selv. `PhotoNormalisationAndroidTest.the encoded photo carries no
        // exif at all` koder et bilde hvis KILDE bærer en orienteringstag, og finner ingen APP1 i
        // resultatet. Det er det som gjør at rotasjonen kan bakes inn i pikslene uten at neste
        // forbruker roterer en gang til — forvrengningen fra #871, ett hakk senere i kjeden.
        if (out.compress(Bitmap.CompressFormat.JPEG, quality, stream)) stream.toByteArray() else null
    } finally {
        out.recycle()
    }
}.getOrNull()
