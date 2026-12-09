package no.stunor.origo.playground

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import no.stunor.origo.ui.theme.OriBrand

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    hideLoading()
    ComposeViewport {
        Playground(
            initial = locationHash().removePrefix("#").ifBlank { null },
            initialBrand = when (storedItem("origo-site-brand")) {
                "orimap" -> OriBrand.OriMap
                "drive" -> OriBrand.OriDrive
                "course" -> OriBrand.OriCourse
                else -> OriBrand.OriGo
            },
            initialDark = when (storedItem("origo-site-theme")) {
                "dark" -> true
                "light" -> false
                else -> prefersDark()
            },
            onSelect = { setLocationHash(it) },
        )
    }
}

// Nettsiden og playgrounden deler merkevare- og temavalget (site/site.js lagrer det), og adressen
// sier hvilket eksempel som vises.
private fun hideLoading() {
    js("document.getElementById('loading')?.remove()")
}

private fun locationHash(): String = js("window.location.hash")

private fun setLocationHash(id: String) {
    js("history.replaceState(null, '', '#' + id)")
}

private fun storedItem(key: String): String? = js("(function(k) { try { return localStorage.getItem(k); } catch (e) { return null; } })(key)")

private fun prefersDark(): Boolean = js("window.matchMedia('(prefers-color-scheme: dark)').matches")
