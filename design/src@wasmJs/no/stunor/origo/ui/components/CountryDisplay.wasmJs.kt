package no.stunor.origo.ui.components

import kotlin.js.ExperimentalWasmJsInterop

internal actual fun platformCountryName(alpha2Code: String, language: String): String? =
    intlCountryName(alpha2Code, language)

/** Nettleseren svarer på sitt eget språk når den mangler et, så nynorsk får bokmål som neste valg. */
@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """
(region, language) => {
    try {
        const wanted = language === 'nn' ? ['nn', 'nb', 'no'] : language === 'nb' ? ['nb', 'no'] : [language];
        const supported = Intl.DisplayNames.supportedLocalesOf(wanted);
        if (supported.length === 0) return null;
        return new Intl.DisplayNames(supported, { type: 'region', fallback: 'none' }).of(region) ?? null;
    } catch (e) {
        return null;
    }
}
""",
)
private external fun intlCountryName(region: String, language: String): String?
