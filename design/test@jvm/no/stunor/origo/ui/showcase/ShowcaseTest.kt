package no.stunor.origo.ui.showcase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Tegner eksemplene i [showcaseExamples] til komponentsiden på nettsiden.
 *
 * Uten systemegenskapen `origo.showcase.dir` tegnes hvert eksempel én gang, i OriGo og lyst tema, så en
 * vanlig testkjøring fanger et eksempel som ikke lenger kan tegnes. Med den tegnes alle i hver merkevare
 * og begge temaene, og bildene og `examples.json` skrives dit. `scripts/build-site.py --examples` leser dem:
 *
 *     ./kotlin test -p jvm --include-classes 'no.stunor.origo.ui.showcase.*' --jvm-args=-Dorigo.showcase.dir=/tmp/eksempler
 */
@OptIn(ExperimentalTestApi::class)
class ShowcaseTest {

    @Test
    fun rendersEveryExample() {
        val out = System.getProperty("origo.showcase.dir")?.takeIf { it.isNotBlank() }?.let(::File)
        out?.mkdirs()
        val brands = if (out == null) listOf(OriBrand.OriGo) else OriBrand.entries
        val themes = if (out == null) listOf(false) else listOf(false, true)
        // Komponentenes egne tekster på bokmål, som resten av nettsiden. Compose-ressursene slår opp etter JVM-ens språk.
        val locale = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("nb-NO"))
        try {
            renderAll(out, brands, themes)
        } finally {
            Locale.setDefault(locale)
        }
    }

    private fun renderAll(out: File?, brands: List<OriBrand>, themes: List<Boolean>) {
        val manifest = mutableListOf<String>()
        val counters = mutableMapOf<String, Int>()

        for (example in showcaseExamples) {
            val index = counters.merge(example.component, 1, Int::plus)!!
            val base = "${example.component}-$index"
            for (brand in brands) {
                for (dark in themes) {
                    val image = render(example, brand, dark)
                    assertTrue(image.width > 0 && image.height > 0, "$base is empty in $brand")
                    out?.let { ImageIO.write(image, "png", File(it, "$base-${brand.name.lowercase()}-${if (dark) "dark" else "light"}.png")) }
                }
            }
            manifest += """{"component":${json(example.component)},"title":${example.title?.let(::json) ?: "null"},""" +
                """"file":${json(base)},"width":${example.width}}"""
        }
        out?.let { File(it, "examples.json").writeText(manifest.joinToString(",\n", "[\n", "\n]\n")) }
    }

    private fun render(example: ShowcaseExample, brand: OriBrand, dark: Boolean): java.awt.image.BufferedImage {
        var image: java.awt.image.BufferedImage? = null
        runSkikoComposeUiTest(size = Size(example.width * SCALE, MAX_HEIGHT * SCALE), density = Density(SCALE)) {
            // Live-prikken og andre uendelige animasjoner ville holdt testen fra å bli ferdig.
            mainClock.autoAdvance = false
            setContent {
                OriGoTheme(darkTheme = dark, brand = brand) {
                    // Roten gir hele vinduets høyde som minstehøyde; Boksen rundt slipper den, så bildet
                    // blir så høyt som eksemplet.
                    Box {
                        Box(
                            Modifier.width(example.width.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .testTag(EXAMPLE_TAG),
                        ) { example.content() }
                    }
                }
            }
            mainClock.advanceTimeBy(1000)
            image = onNodeWithTag(EXAMPLE_TAG).captureToImage().toAwtImage()
        }
        return image!!
    }

    private fun json(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    private companion object {
        const val SCALE = 2f
        const val MAX_HEIGHT = 900
        const val EXAMPLE_TAG = "showcase-example"
    }
}
