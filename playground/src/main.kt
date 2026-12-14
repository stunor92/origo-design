package no.stunor.origo.playground

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import no.stunor.origo.ui.theme.OriBrand

/**
 * Tre måter å vise playgrounden på, valgt i adressen:
 *
 * - `lekeplass/app/`: alene, med merkevare og tema øverst.
 * - `lekeplass/app/?innebygd`: hele playgrounden inne i nettsiden, som har temabryteren. Merkevaren er OriGo,
 *   som siden.
 * - `lekeplass/app/?komponent=AccentCard`: eksemplene på én komponent, på komponentsiden.
 *
 * Inne i nettsiden sender siden temaet når det endres, og playgrounden sender høyden sin
 * og eksemplet som er valgt tilbake (site/site.js).
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    hideLoading()
    val component = queryParameter("komponent")
    val embedded = component != null || queryParameter("innebygd") != null
    ComposeViewport {
        var brand by remember { mutableStateOf(OriBrand.OriGo) }
        var dark by remember { mutableStateOf(storedDark()) }
        remember {
            if (embedded) {
                listenToSite { dark = it }
            }
        }
        if (component != null) {
            ComponentExamples(component, brand, dark, onHeight = { postToSite("height", it.toString()) })
        } else {
            Playground(
                initial = locationHash().removePrefix("#").ifBlank { null },
                brand = brand,
                onBrand = { brand = it },
                dark = dark,
                onDark = { dark = it },
                onSelect = {
                    setLocationHash(it)
                    if (embedded) postToSite("select", it)
                },
                topBar = !embedded,
            )
        }
    }
}

// Nettsiden og playgrounden deler temavalget (site/site.js lagrer det).

private fun storedDark(): Boolean = when (storedItem("origo-site-theme")) {
    "dark" -> true
    "light" -> false
    else -> prefersDark()
}

private fun hideLoading() {
    js("document.getElementById('loading')?.remove()")
}

private fun queryParameter(name: String): String? = js("new URLSearchParams(window.location.search).get(name)")

private fun locationHash(): String = js("window.location.hash")

private fun setLocationHash(id: String) {
    js("history.replaceState(null, '', '#' + id)")
}

private fun storedItem(key: String): String? = js("(function(k) { try { return localStorage.getItem(k); } catch (e) { return null; } })(key)")

private fun prefersDark(): Boolean = js("window.matchMedia('(prefers-color-scheme: dark)').matches")

/** Meldingen `{origo: kind, value}` til nettsiden rundt, når playgrounden står i en ramme der. */
private fun postToSite(kind: String, value: String) {
    js("if (window.parent !== window) window.parent.postMessage({ origo: kind, value: value }, '*')")
}

/** Temaet nettsiden rundt sender (`{origo: 'theme', dark}`). */
private fun listenToSite(onDark: (Boolean) -> Unit) {
    js(
        """window.addEventListener('message', function (e) {
            if (e.source === window.parent && e.data && e.data.origo === 'theme') onDark(!!e.data.dark);
        })""",
    )
}
