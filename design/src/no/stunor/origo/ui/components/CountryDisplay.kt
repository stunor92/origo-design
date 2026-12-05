package no.stunor.origo.ui.components

import org.kimplify.countries.extensions.getDisplayName
import org.kimplify.countries.i18n.CountryTranslations
import org.kimplify.countries.i18n.extensions.getLocalizedName
import org.kimplify.countries.model.Country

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
        country.getDisplayName()
    }
}
