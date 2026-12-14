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
 * - `lekeplass/app/?innebygd`: hele playgrounden inne i nettsiden, som har merkevare- og temabryteren.
 * - `lekeplass/app/?komponent=AccentCard`: eksemplene på én komponent, på komponentsiden.
 *
 * Inne i nettsiden sender siden merkevaren og temaet når de endres, og playgrounden sender høyden sin
 * og eksemplet som er valgt tilbake (site/site.js).
 */
@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    hideLoading()
    val component = queryParameter("komponent")
    val embedded = component != null || queryParameter("innebygd") != null
    ComposeViewport {
        var brand by remember { mutableStateOf(storedBrand()) }
        var dark by remember { mutableStateOf(storedDark()) }
        remember {
            if (embedded) {
                listenToSite { brandId, isDark ->
                    brand = brandOf(brandId)
                    dark = isDark
                }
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

private fun brandOf(id: String?): OriBrand = when (id) {
    "organiser" -> OriBrand.OriOrganiser
    "orimap" -> OriBrand.OriMap
    "drive" -> OriBrand.OriDrive
    "course" -> OriBrand.OriCourse
    else -> OriBrand.OriGo
}

// Nettsiden og playgrounden deler merkevare- og temavalget (site/site.js lagrer det).
private fun storedBrand(): OriBrand = brandOf(storedItem("origo-site-brand"))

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

/** Merkevaren og temaet nettsiden rundt sender (`{origo: 'theme', brand, dark}`). */
private fun listenToSite(onTheme: (String, Boolean) -> Unit) {
    js(
        """window.addEventListener('message', function (e) {
            if (e.source === window.parent && e.data && e.data.origo === 'theme') onTheme(String(e.data.brand), !!e.data.dark);
        })""",
    )
}
