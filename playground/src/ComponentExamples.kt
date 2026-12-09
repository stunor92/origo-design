package no.stunor.origo.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.showcase.ShowcaseControls
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

private val ControlsWidth = 300.dp

/**
 * Eksemplene på én komponent, slik komponentsiden på nettsiden viser dem (`?komponent=AccentCard`):
 * hvert eksempel live, med parameterne ved siden av når det er plass og under når det ikke er det.
 * [onHeight] får høyden på innholdet i CSS-piksler, så siden kan gi rammen rundt samme høyde.
 */
@Composable
fun ComponentExamples(component: String, brand: OriBrand, dark: Boolean, onHeight: (Int) -> Unit) {
    val shown = entries.filter { it.example.component == component }
    val density = LocalDensity.current.density
    OriGoTheme(darkTheme = dark, brand = brand) {
        // Appens egen bakgrunn; siden setter en ramme rundt.
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxWidth()
                    .wrapContentHeight(Alignment.Top, unbounded = true)
                    .onSizeChanged { onHeight((it.height / density).toInt() + 1) }
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                if (shown.isEmpty()) {
                    Text("Ingen eksempler på $component ennå.", Modifier.padding(16.dp))
                }
                shown.forEach { entry -> key(entry.id) { LiveExample(entry, titled = shown.size > 1 || entry.example.title != null) } }
            }
        }
    }
}

@Composable
private fun LiveExample(entry: Entry, titled: Boolean) {
    val controls = remember { ShowcaseControls() }
    var width by remember { mutableStateOf(entry.example.width) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (titled) {
            Text(entry.example.title ?: entry.example.component, style = MaterialTheme.typography.titleMedium)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            // Parameterne ved siden av når eksemplet og dem får plass i full bredde, ellers under.
            val beside = maxWidth >= width.dp + ControlsWidth + 64.dp
            val stage = @Composable { modifier: Modifier ->
                // Midt på flaten når eksemplet er smalere enn den, og rullbart sidelengs når det er bredere.
                Box(
                    modifier.clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.horizontalScroll(rememberScrollState()).padding(24.dp)) {
                        Box(
                            Modifier.width(width.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            entry.example.content(controls)
                        }
                    }
                }
            }
            if (beside) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    stage(Modifier.weight(1f))
                    Box(Modifier.width(ControlsWidth)) { Controls(entry, controls, width, { width = it }) }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stage(Modifier.fillMaxWidth())
                    Controls(entry, controls, width, { width = it })
                }
            }
        }
    }
}
