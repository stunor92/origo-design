package no.stunor.origo.ui.components

import org.kimplify.countries.extensions.getDisplayName
import org.kimplify.countries.i18n.CountryTranslations
import org.kimplify.countries.i18n.extensions.getLocalizedName
import org.kimplify.countries.model.Country

/**
 * Navnet på landet i språket [localeLanguage] (`nb`, `sv-SE`). Biblioteket landene kommer fra kan ikke nordiske språk,
 * så de hentes fra plattformen; engelsk er reserven når heller ikke den kan språket.
 */
fun localizedCountryName(country: Country, localeLanguage: String): String {
    val language = localeLanguage.substringBefore('-').substringBefore('_').lowercase()
    if (country.alpha3.value == "NOR") {
        return when (language) {
            "nb", "no", "sv" -> "Norge"
            "nn" -> "Noreg"
            else -> country.getLocalizedName(language)
        }
    }

    return if (CountryTranslations.getTranslation(country.alpha2.value, language) != null || language == "en") {
        country.getLocalizedName(language)
    } else {
        platformCountryName(country.alpha2.value, if (language == "no") "nb" else language) ?: country.getDisplayName()
    }
}

/** Navnet på landet med IOF-/ISO-koden [alpha3Code], eller null når koden ikke er et land. */
fun countryName(alpha3Code: String, localeLanguage: String): String? =
    getCountryFromAlpha3(alpha3Code)?.let { localizedCountryName(it, localeLanguage) }

/** Landnavnet fra systemet, eller null når det ikke har språket. */
internal expect fun platformCountryName(alpha2Code: String, language: String): String?
