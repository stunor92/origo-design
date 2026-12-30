package no.stunor.origo.ui.components

import platform.Foundation.NSLocale
import platform.Foundation.localizedStringForCountryCode

internal actual fun platformCountryName(alpha2Code: String, language: String): String? =
    NSLocale(localeIdentifier = language).localizedStringForCountryCode(alpha2Code)
