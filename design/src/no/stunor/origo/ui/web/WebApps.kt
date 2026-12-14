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
 * flere apper, er [section] navnet på den andre, allerede oversatt. Appvelgeren viser den i en pille ved
 * logoen og etter logoen i menyen. Hovedappen har ingen.
 */
data class OriApp(val brand: OriBrand, val url: String, val section: String? = null)

/**
 * Appene appvelgeren tilbyr, med adressene i produksjon. I testmiljøet har hver app den samme adressen med
 * «test.» foran ([forHost]).
 */
object OriApps {
    val OriGo = OriApp(OriBrand.OriGo, "https://ori-go.app")
    val OriOrganiser = OriApp(OriBrand.OriOrganiser, "https://admin.ori-go.app")
    val OriMap = OriApp(OriBrand.OriMap, "https://ori-map.app")
    val OriDrive = OriApp(OriBrand.OriDrive, "https://ori-drive.app")
    val OriCourse = OriApp(OriBrand.OriCourse, "https://ori-course.app")

    /** Alle appene, én per merkevare. */
    val all = listOf(OriGo, OriOrganiser, OriMap, OriDrive, OriCourse)

    /**
     * Appene sett fra en app som kjører på [host] (`window.location.hostname`): i testmiljøet, der vertsnavnet
     * begynner med «test.», lenker de til testmiljøet til de andre appene ([inEnvironmentOf]).
     */
    fun forHost(host: String): List<OriApp> = all.map { it.copy(url = inEnvironmentOf(it.url, host)) }
}

private const val TEST = "test"

/**
 * Om [host] er et testmiljø: ett av leddene i vertsnavnet er «test», som test.ori-map.app, eller
 * admin.test.ori-go.app for en underapp i testmiljøet.
 */
fun isTestHost(host: String): Boolean = "test" in host.trim().lowercase().split('.')

/**
 * Adressen til en annen app i samme miljø som appen på [host]. [url] er adressen i produksjon; i testmiljøet
 * ([isTestHost]) får domenet «test.» foran: https://ori-map.app/maps/1 → https://test.ori-map.app/maps/1, og en
 * underapp får det mellom underdomenet og domenet: https://admin.ori-go.app → https://admin.test.ori-go.app.
 * En adresse som alt er i testmiljøet, eller som ikke er en http(s)-adresse, blir som den er.
 */
fun inEnvironmentOf(url: String, host: String): String {
    if (!isTestHost(host)) return url
    val scheme = url.substringBefore("://", missingDelimiterValue = "")
    if (scheme != "https" && scheme != "http") return url
    val rest = url.substringAfter("://")
    val urlHost = rest.substringBefore('/').substringBefore(':')
    if (isTestHost(urlHost)) return url
    val labels = urlHost.split('.')
    val testHost = if (labels.size > 2) (listOf(labels.first(), TEST) + labels.drop(1)).joinToString(".") else "$TEST.$urlHost"
    return "$scheme://$testHost${rest.removePrefix(urlHost)}"
}
