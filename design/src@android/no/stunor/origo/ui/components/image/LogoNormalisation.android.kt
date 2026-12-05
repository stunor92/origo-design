package no.stunor.origo.ui.components.image

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

internal actual fun encodeSameFormat(image: DecodedImage, contentType: String): ByteArray? {
    val format = when (contentType) {
        "image/png" -> Bitmap.CompressFormat.PNG
        "image/jpeg" -> Bitmap.CompressFormat.JPEG
        // WebP omkodes ikke her heller, selv om Android HAR en tapsfri koder (`WEBP_LOSSLESS`):
        // skia har ingen — MÅLT, se tallene i `LogoNormalisation.skia.kt` — og én semantikk på
        // tvers av plattformene var hele poenget med #873 punkt 1. Husregelen står i KDoc-en på
        // `encodeSameFormat` i `LogoNormalisation.kt`.
        //
        // Sidegevinst: dette fjerner en av de uetterprøvde Android-antakelsene #876 lister opp —
        // at `WEBP_LOSSLESS` ignorerer `quality` og gjør det navnet sier. Vi hviler ikke på den
        // lenger, for vi bruker den ikke.
        "image/webp" -> return null
        else -> return null
    }
    return runCatching {
        val stream = ByteArrayOutputStream()
        // `image.bitmap` er kildebildet og eies av `DecodedImage` — akkurat som `image.bitmap` i
        // `PhotoNormalisation.android.kt`, der `out` derimot er en EGEN, nyallokert bitmap som
        // skal resirkuleres etterpå (se kommentaren der). Her allokeres ingen ny bitmap i det hele
        // tatt: kildebildet kodes direkte, uten beskjæring eller nedskalering. `image.bitmap` skal
        // derfor verken lukkes eller resirkuleres her — det er `DecodedImage`s ansvar, ikke denne
        // funksjonens. En framtidig "opprydding" som legger til `image.bitmap.recycle()` her ville
        // ødelagt kildebildet for enhver annen bruker av samme `DecodedImage`.
        //
        // ANTATT, ikke MÅLT: `compress(PNG, ...)` ignorerer `quality` (PNG-koding er alltid
        // tapsfri på Android) og bevarer alfakanalen — en gjennomsiktig klubblogo skal fortsatt
        // være gjennomsiktig etter denne runden. Samme måleavgrensning som over.
        //
        // ANTATT, ikke MÅLT: `compress` svarer `false` på feil i stedet for å kaste. Koden under
        // stoler på det (et `if (!...) return null`, ikke en try/catch rundt selve kallet) —
        // `runCatching` rundt hele funksjonen fanger uansett opp om antakelsen skulle vise seg
        // gal og `compress` kaster likevel.
        if (!image.bitmap.compress(format, ImageJpegQuality, stream)) return null
        stream.toByteArray()
    }.getOrNull()
}
