package no.stunor.origo.ui.web

import kotlinx.browser.document
import kotlin.js.ExperimentalWasmJsInterop

/**
 * Viser webappen på [language], uansett hva nettleseren er stilt inn på. Compose henter tekstene etter
 * `navigator.language`, så den overstyres, og `<html lang>` settes for skjermlesere og søkemotorer.
 * Kalles før appen tegnes første gang, slik `startWebApp` i OriGo gjør.
 */
fun applyWebLanguage(language: WebLanguage) {
    forceNavigatorLocale(language.code)
    document.documentElement?.setAttribute("lang", language.code)
}

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    "(lang) => { try { Object.defineProperty(navigator, 'language', { get: function() { return lang; }, configurable: true }); " +
        "Object.defineProperty(navigator, 'languages', { get: function() { return [lang]; }, configurable: true }); } " +
        "catch (e) { console.warn('Could not override navigator locale', e); } }",
)
private external fun forceNavigatorLocale(lang: String)
