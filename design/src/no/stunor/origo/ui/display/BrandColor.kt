package no.stunor.origo.ui.display

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/**
 * `#rrggbb` → farge. Alt annet er null: en verdi som ikke er en farge skal gi OriGos farger, ikke
 * en svart skjerm. Basen håndhever formatet (se `organisation_brand_color_light_check`), men en
 * skjerm leser ikke nødvendigvis en base med den constrainten.
 */
fun parseBrandColor(hex: String?): Color? {
    val value = hex?.trim()?.removePrefix("#") ?: return null
    if (value.length != 6 || !value.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) return null
    val rgb = value.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}

/**
 * Farge → `#RRGGBB`, veien tilbake gjennom [parseBrandColor]. Fargevelgeren gir en farge og basen
 * tar en hex-kode, så runden gjennom denne er det som gjør at en valgt farge kommer tilbake som seg
 * selv. En merkefarge er alltid ugjennomsiktig, så alfa faller bort her.
 */
fun brandHex(color: Color): String =
    "#" + hexChannel(color.red) + hexChannel(color.green) + hexChannel(color.blue)

private fun hexChannel(value: Float): String =
    (value.coerceIn(0f, 1f) * 255f).roundToInt().toString(16).uppercase().padStart(2, '0')
