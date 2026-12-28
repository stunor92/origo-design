package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class IconTagTest {

    private fun contrast(a: Color, b: Color): Float {
        val l1 = maxOf(a.luminance(), b.luminance())
        val l2 = minOf(a.luminance(), b.luminance())
        return (l1 + 0.05f) / (l2 + 0.05f)
    }

    @Test
    fun choosingATagDoesNotChangeItsSize() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                Column {
                    IconTag(OrigoIcons.Tram, Modifier.testTag("plain"), text = "1 & 2")
                    IconTag(OrigoIcons.Tram, Modifier.testTag("selected"), text = "1 & 2", selected = true)
                }
            }
        }
        onNodeWithTag("plain").assertHeightIsEqualTo(24.dp)
        onNodeWithTag("selected").assertHeightIsEqualTo(24.dp)
        assertEquals(
            onNodeWithTag("plain").getUnclippedBoundsInRoot().width,
            onNodeWithTag("selected").getUnclippedBoundsInRoot().width,
        )
    }

    @Test
    fun withoutTextTheTagIsASquareAroundTheIcon() = runComposeUiTest {
        // Kolonnen slipper vinduets minstestørrelse, som roten ellers gir skiltet.
        setContent { OriGoTheme(darkTheme = false) { Column { IconTag(OrigoIcons.Parking, Modifier.testTag("tag")) } } }
        onNodeWithTag("tag").assertWidthIsEqualTo(24.dp).assertHeightIsEqualTo(24.dp)
    }

    @Test
    fun theIconIsReadWithTheText() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                IconTag(OrigoIcons.Bus, Modifier.testTag("tag"), text = "48", contentDescription = "Buss")
            }
        }
        onNodeWithTag("tag").assertContentDescriptionEquals("Buss")
    }

    @Test
    fun theSelectedTagIsFilledAndReadableInEveryBrandAndTheme() {
        for (brand in OriBrand.entries) {
            for (dark in listOf(false, true)) {
                runComposeUiTest {
                    var fill = Color.Unspecified
                    var content = Color.Unspecified
                    var surface = Color.Unspecified
                    setContent {
                        OriGoTheme(darkTheme = dark, brand = brand) {
                            fill = MaterialTheme.colorScheme.secondaryContainer
                            content = MaterialTheme.colorScheme.onSecondaryContainer
                            surface = MaterialTheme.colorScheme.surface
                            Column {
                                IconTag(OrigoIcons.Bus, Modifier.testTag("plain"), text = "48")
                                IconTag(OrigoIcons.Bus, Modifier.testTag("selected"), text = "48", selected = true)
                            }
                        }
                    }
                    // Et punkt midt i venstre marg, innenfor omrisset og utenfor symbolet.
                    fun background(tag: String): Color {
                        val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
                        return pixels[3, pixels.height / 2]
                    }
                    assertEquals(surface, background("plain"), "$brand dark=$dark")
                    assertEquals(fill, background("selected"), "$brand dark=$dark")
                    assertTrue(contrast(fill, content) >= 4.5f, "$brand dark=$dark text: ${contrast(fill, content)}")
                    assertTrue(contrast(fill, surface) >= 4.5f, "$brand dark=$dark fill: ${contrast(fill, surface)}")
                }
            }
        }
    }
}
