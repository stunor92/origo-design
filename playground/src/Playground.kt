package no.stunor.origo.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.OptionSelector
import no.stunor.origo.ui.components.SelectorOption
import no.stunor.origo.ui.components.form.FormActionRow
import no.stunor.origo.ui.components.form.FormIntRow
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.form.FormSelectRow
import no.stunor.origo.ui.components.form.FormTextRow
import no.stunor.origo.ui.components.form.FormToggleRow
import no.stunor.origo.ui.showcase.ShowcaseControl
import no.stunor.origo.ui.showcase.ShowcaseControls
import no.stunor.origo.ui.showcase.ShowcaseExample
import no.stunor.origo.ui.showcase.showcaseExamples
import no.stunor.origo.ui.components.brandProductName
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

/** Et eksempel med id-en nettsiden og bildene bruker: komponenten og nummeret blant eksemplene på den. */
internal class Entry(val id: String, val example: ShowcaseExample)

internal val entries: List<Entry> = run {
    val counters = mutableMapOf<String, Int>()
    showcaseExamples.map { example ->
        val index = (counters[example.component] ?: 0) + 1
        counters[example.component] = index
        Entry("${example.component}-$index", example)
    }
}

/** Fra adressen: `AccentCard-2` er det andre eksemplet på AccentCard, `AccentCard` det første. */
private fun find(id: String?): Int {
    if (id == null) return 0
    return entries.indexOfFirst { it.id == id }.takeIf { it >= 0 }
        ?: entries.indexOfFirst { it.example.component == id }.takeIf { it >= 0 }
        ?: 0
}

private val WideMinWidth = 900.dp

/**
 * Hele playgrounden: lista over eksemplene, eksemplet og parameterne. [topBar]: med merkevare og tema
 * øverst; uten når nettsiden rundt har dem (`?innebygd`).
 */
@Composable
fun Playground(
    initial: String?,
    brand: OriBrand,
    onBrand: (OriBrand) -> Unit,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    topBar: Boolean = true,
) {
    var selected by remember { mutableStateOf(find(initial)) }
    val entry = entries[selected]
    // Nye parametere og standardbredden for hvert eksempel.
    val controls = remember(selected) { ShowcaseControls() }
    var width by remember(selected) { mutableStateOf(entry.example.width) }
    val select = { index: Int ->
        selected = index
        onSelect(entries[index].id)
    }

    OriGoTheme(darkTheme = dark, brand = brand) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints {
                val wide = maxWidth >= WideMinWidth
                Column(Modifier.fillMaxSize()) {
                    if (topBar) {
                        TopBar(wide, brand, onBrand, dark, onDark)
                        HorizontalDivider()
                    }
                    if (wide) {
                        Row(Modifier.fillMaxSize()) {
                            ExampleList(selected, select, Modifier.width(260.dp).fillMaxHeight())
                            Preview(entry, controls, width, Modifier.weight(1f).fillMaxHeight())
                            Column(
                                Modifier.width(340.dp).fillMaxHeight()
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                Controls(entry, controls, width, { width = it })
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            FormSection(header = "Eksempel") {
                                FormSelectRow(
                                    label = "Komponent",
                                    options = entries.mapIndexed { index, e -> SelectorOption(index, e.label()) },
                                    selected = selected,
                                    onSelect = select,
                                    divider = false,
                                )
                            }
                            Preview(entry, controls, width, Modifier.fillMaxWidth(), scrolls = false)
                            Controls(entry, controls, width, { width = it })
                        }
                    }
                }
            }
        }
    }
}

private fun Entry.label() = example.title?.let { "${example.component}: $it" } ?: example.component

/** Merkevare og tema; på smal skjerm under tittelen, over hele bredden. */
@Composable
private fun TopBar(wide: Boolean, brand: OriBrand, onBrand: (OriBrand) -> Unit, dark: Boolean, onDark: (Boolean) -> Unit) {
    val title = @Composable { modifier: Modifier ->
        Text("Playground", style = MaterialTheme.typography.titleLarge, modifier = modifier)
    }
    val brands = @Composable { modifier: Modifier ->
        OptionSelector(
            // Produktnavnet alene («Kart»), så de fem får plass.
            options = OriBrand.entries.map { SelectorOption(it, brandProductName(it) ?: it.displayName) },
            selected = brand,
            onSelect = onBrand,
            modifier = modifier,
        )
    }
    val themes = @Composable { modifier: Modifier ->
        OptionSelector(
            options = listOf(SelectorOption(false, "Lys"), SelectorOption(true, "Mørk")),
            selected = dark,
            onSelect = onDark,
            modifier = modifier,
        )
    }
    if (wide) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            title(Modifier.weight(1f))
            brands(Modifier.width(560.dp))
            themes(Modifier.width(200.dp))
        }
    } else {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            title(Modifier)
            brands(Modifier.fillMaxWidth())
            themes(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ExampleList(selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val state = rememberLazyListState()
    LaunchedEffect(Unit) { state.scrollToItem((selected - 3).coerceAtLeast(0)) }
    LazyColumn(modifier.background(MaterialTheme.colorScheme.surfaceContainerLow), state = state) {
        itemsIndexed(entries) { index, entry ->
            val chosen = index == selected
            Column(
                Modifier.fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (chosen) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                val color = if (chosen) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                Text(entry.example.component, style = MaterialTheme.typography.bodyLarge, color = color)
                entry.example.title?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = if (chosen) color else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Eksemplet i bredden [width]. [scrolls]: ruller selv loddrett; ikke når flaten rundt ruller. */
@Composable
private fun Preview(entry: Entry, controls: ShowcaseControls, width: Int, modifier: Modifier = Modifier, scrolls: Boolean = true) {
    Box(
        modifier.then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .horizontalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Column {
            Text(entry.label(), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.width(width.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            ) {
                key(entry.id) { entry.example.content(controls) }
            }
        }
    }
}

@Composable
internal fun Controls(entry: Entry, controls: ShowcaseControls, width: Int, onWidth: (Int) -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        FormSection(header = "Visning") {
            FormIntRow(
                label = "Bredde (dp)",
                value = width,
                onValueChange = { it?.let(onWidth) },
                range = 200..1600,
                maxDigits = 4,
                showClearButton = false,
                divider = false,
            )
        }
        if (controls.controls.isEmpty()) {
            FormSection(header = "Parametere", footer = "Dette eksemplet har ingen parametere ennå.") {}
        } else {
            FormSection(header = "Parametere") {
                controls.controls.forEach { control ->
                    when (control) {
                        is ShowcaseControl.Text -> FormTextRow(
                            label = control.label,
                            value = controls.value(control) as String,
                            onValueChange = { controls.set(control.label, it) },
                        )
                        is ShowcaseControl.Toggle -> FormToggleRow(
                            label = control.label,
                            checked = controls.value(control) as Boolean,
                            onCheckedChange = { controls.set(control.label, it) },
                        )
                        is ShowcaseControl.Choice -> FormSelectRow(
                            label = control.label,
                            options = control.names.mapIndexed { index, name -> SelectorOption(index, name) },
                            selected = controls.value(control) as Int,
                            onSelect = { controls.set(control.label, it) },
                        )
                    }
                }
                FormActionRow(text = "Tilbakestill", divider = false, onClick = {
                    controls.reset()
                    onWidth(entry.example.width)
                })
            }
        }
    }
}
