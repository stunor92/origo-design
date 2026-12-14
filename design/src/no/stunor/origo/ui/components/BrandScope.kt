package no.stunor.origo.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.LocalOriGoDarkTheme
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.origoColorScheme

/**
 * En del av skjermen i fargene til en annen merkevare: en inngang til et annet verktøy, som knappen i
 * OriGo som åpner løpet i OriGo Arrangør. Alt i [content] tegner med [brand]: `MaterialTheme.colorScheme`,
 * `primaryColor()`, `brandSurfaceColor()` og `BrandLogo()`, så kort og knapper trenger ingen egne farger.
 * Temaet (lyst eller mørkt) og typografien er de samme som rundt.
 *
 * Bare til innganger til et annet verktøy; resten av skjermen har appens egen merkevare (se «Én farge om
 * gangen» i profilen).
 */
@Composable
fun BrandScope(brand: OriBrand, content: @Composable () -> Unit) {
    val darkTheme = LocalOriGoDarkTheme.current
    CompositionLocalProvider(LocalOriBrand provides brand) {
        MaterialTheme(
            colorScheme = origoColorScheme(darkTheme, brand = brand),
            typography = MaterialTheme.typography,
            content = content,
        )
    }
}
