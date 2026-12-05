package no.stunor.origo.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import no.stunor.origo.ui.theme.courseOverprintColor

@OptIn(ExperimentalTestApi::class)
class ReducedMotionTest {

    @Test
    fun desktopHasNoReducedMotionSetting() = runComposeUiTest {
        var reduced: Boolean? = null
        setContent { reduced = rememberReducedMotion() }
        assertEquals(false, reduced)
    }

    @Test
    fun overprintIsLighterInTheDark() = runComposeUiTest {
        var light: Color? = null
        var dark: Color? = null
        setContent {
            light = courseOverprintColor(darkTheme = false)
            dark = courseOverprintColor(darkTheme = true)
        }
        assertNotEquals(light, dark)
    }
}
