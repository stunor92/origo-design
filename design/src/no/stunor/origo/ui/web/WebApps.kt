package no.stunor.origo.ui.web

import no.stunor.origo.ui.theme.OriBrand

/** Et språk webappen kan vises på, med flagget språkvelgeren viser. Navnet står på språket selv. */
data class WebLanguage(val code: String, val label: String, val flagCountry: String)

/** Språkene designsystemet har tekster på. En app velger dem den selv er oversatt til. */
object WebLanguages {
    val English = WebLanguage("en", "English", "GBR")
    val Bokmal = WebLanguage("nb", "Bokmål", "NOR")
    val Nynorsk = WebLanguage("nn", "Nynorsk", "NOR")
    val Swedish = WebLanguage("sv", "Svenska", "SWE")

    val all = listOf(English, Bokmal, Nynorsk, Swedish)
}

/**
 * Språket appen skal vises på: det [requested] ber om (fra `?lang=`, lagret valg eller nettleseren), med
 * eller uten region, hvis appen har det; ellers det første i [supported]. `no` er bokmål.
 */
fun resolveWebLanguage(requested: String?, supported: List<WebLanguage>): WebLanguage {
    require(supported.isNotEmpty()) { "An app supports at least one language" }
    val code = requested?.trim()?.lowercase()?.substringBefore('-')?.let { if (it == "no") "nb" else it }
    return supported.firstOrNull { it.code == code } ?: supported.first()
}

/**
 * En av appene i appvelgeren: merkevaren, som gir logo og navn, og adressen den åpnes på. Har én merkevare
 * flere apper, er [section] navnet på den andre (i OriGo: «Arrangør»), allerede oversatt. Appvelgeren
 * viser den i en pille ved logoen og som «OriGo Arrangør» i menyen. Hovedappen har ingen.
 */
data class OriApp(val brand: OriBrand, val url: String, val section: String? = null)

/**
 * Appene appvelgeren tilbyr. OriDrive kommer med når den har en egen adresse; til da ligger den i OriGo.
 */
object OriApps {
    val OriGo = OriApp(OriBrand.OriGo, "https://ori-go.app")
    val OriMap = OriApp(OriBrand.OriMap, "https://ori-map.app")

    val all = listOf(OriGo, OriMap)
}
