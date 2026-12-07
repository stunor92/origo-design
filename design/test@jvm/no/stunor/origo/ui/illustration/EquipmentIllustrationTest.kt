@file:OptIn(ExperimentalTestApi::class)

package no.stunor.origo.ui.illustration

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme

/** Hver tegning av utstyret finnes og tegnes for lys og mørk bunn, og temaet velger hvilken. */
class EquipmentIllustrationTest {

    @Test fun everySceneHasALightAndADarkDrawing() {
        EquipmentScene.entries.forEach { scene ->
            assertNotEquals(equipmentIllustrationResource(scene, dark = false), equipmentIllustrationResource(scene, dark = true), "$scene")
        }
        val all = EquipmentScene.entries.flatMap { listOf(equipmentIllustrationResource(it, false), equipmentIllustrationResource(it, true)) }
        assertTrue(all.toSet().size == all.size, "to scener deler en tegning")
    }

    @Test fun everySceneDrawsInLightAndDark() = runComposeUiTest {
        var dark by mutableStateOf(false)
        setContent {
            OriGoTheme(darkTheme = dark) {
                // Små nok til at alle får plass i testvinduet: en kolonne gir ikke resten høyde.
                Column {
                    EquipmentScene.entries.forEach {
                        EquipmentIllustration(it, contentDescription = null, modifier = Modifier.width(80.dp).testTag("equipment-$it"))
                    }
                }
            }
        }
        listOf(false, true).forEach { d ->
            dark = d
            waitForIdle()
            EquipmentScene.entries.forEach {
                assertTrue(onNodeWithTag("equipment-$it").fetchSemanticsNode().size.height > 0, "$it")
            }
        }
    }
}
