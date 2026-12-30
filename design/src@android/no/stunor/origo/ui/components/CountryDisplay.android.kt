package no.stunor.origo.ui.components

import java.util.Locale

internal actual fun platformCountryName(alpha2Code: String, language: String): String? =
    Locale.Builder().setRegion(alpha2Code).build()
        .getDisplayCountry(Locale.forLanguageTag(language))
        .takeIf { it.isNotBlank() && it != alpha2Code }
