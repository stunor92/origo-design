package no.stunor.origo.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import no.stunor.origo.ui.theme.LocalOriBrand
import no.stunor.origo.ui.theme.LocalOriGoDarkTheme
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme
import no.stunor.origo.ui.theme.palette
import no.stunor.origo.ui.theme.primaryColor
import kotlin.test.Test
import kotlin.test.assertEquals

/** Delen av skjermen i [BrandScope] får fargene til den andre merkevaren; resten beholder appens. */
@OptIn(ExperimentalTestApi::class)
class BrandScopeTest {
    @Test
    fun theScopeDrawsWithTheOtherBrandAndKeepsTheTheme() {
        for (dark in listOf(false, true)) {
            var outside = Color.Unspecified
            var inside = Color.Unspecified
            var insidePrimary = Color.Unspecified
            var insideBrand: OriBrand? = null
            var insideDark: Boolean? = null
            runComposeUiTest {
                setContent {
                    OriGoTheme(darkTheme = dark) {
                        outside = MaterialTheme.colorScheme.primary
                        BrandScope(OriBrand.Organiser) {
                            inside = MaterialTheme.colorScheme.primary
                            insidePrimary = primaryColor()
                            insideBrand = LocalOriBrand.current
                            insideDark = LocalOriGoDarkTheme.current
                        }
                    }
                }
                waitForIdle()
            }
            val organiser = OriBrand.Organiser.palette.primary(dark)
            assertEquals(organiser, inside)
            assertEquals(organiser, insidePrimary)
            assertEquals(OriBrand.Organiser, insideBrand)
            assertEquals(dark, insideDark)
            assert(outside != organiser) { "OriGo's own primary colour should stay outside the scope" }
        }
    }
}
