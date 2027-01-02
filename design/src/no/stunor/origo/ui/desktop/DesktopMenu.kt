package no.stunor.origo.ui.desktop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons

/**
 * En tast som gjør det samme som et menyvalg. Med [ctrl] er det Ctrl, eller ⌘ på en Mac. [inBrowser] er tastene
 * en nettapp kan ta: resten (lagre, skrive ut, lukke fanen) er nettleserens egne.
 */
data class MenuShortcut(
    val key: Key,
    val name: String,
    val ctrl: Boolean = false,
    val shift: Boolean = false,
    val inBrowser: Boolean = false,
) {
    /** Slik den skrives etter valget: «Ctrl+Shift+S», eller «⇧⌘S» på en Mac. */
    fun label(mac: Boolean): String = when {
        mac -> (if (shift) "⇧" else "") + (if (ctrl) "⌘" else "") + name
        else -> listOfNotNull("Ctrl".takeIf { ctrl }, "Shift".takeIf { shift }, name).joinToString("+")
    }

    fun matches(key: Key, ctrl: Boolean, shift: Boolean): Boolean =
        key == this.key && ctrl == this.ctrl && shift == this.shift
}

/** Ett valg i en meny. [checked] settes for et valg som er av eller på. */
class MenuEntry(
    val label: String,
    val shortcut: MenuShortcut? = null,
    val enabled: Boolean = true,
    val checked: Boolean? = null,
    val danger: Boolean = false,
    val tag: String? = null,
    val onClick: () -> Unit,
)

/** En meny i menylinja, med en strek mellom gruppene ([groups]). */
class AppMenu(val label: String, val groups: List<List<MenuEntry>>)

/**
 * Tastene til menyene som er i bruk nå, for hele vinduet. Med [browser] tar den bare tastene nettleseren ikke
 * bruker selv ([MenuShortcut.inBrowser]).
 */
class MenuShortcuts(private val browser: Boolean = false) {
    var menus: List<AppMenu> = emptyList()

    /** Gjør det [event] er tasten til. False når den ikke hører til noe valg, eller valget ikke kan brukes nå. */
    fun handle(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.isAltPressed) return false
        return press(event.key, event.isCtrlPressed || event.isMetaPressed, event.isShiftPressed)
    }

    fun press(key: Key, ctrl: Boolean, shift: Boolean): Boolean {
        // Ctrl+Y er «gjør om» ved siden av Ctrl+Shift+Z, og slettetasten på en Mac er Backspace.
        val (k, s) = when {
            ctrl && key == Key.Y -> Key.Z to true
            !ctrl && key == Key.Backspace -> Key.Delete to shift
            ctrl && (key == Key.Equals || key == Key.Plus || key == Key.NumPadAdd) -> Key.Plus to false
            ctrl && key == Key.NumPadSubtract -> Key.Minus to false
            else -> key to shift
        }
        val entry = menus.asSequence().flatMap { it.groups }.flatten().firstOrNull { entry ->
            val shortcut = entry.shortcut
            entry.enabled && shortcut != null && (!browser || shortcut.inBrowser) && shortcut.matches(k, ctrl, s)
        } ?: return false
        entry.onClick()
        return true
    }
}

const val MENU_BAR_TAG = "menu-bar"

/** Testtag på knappen til meny nummer [index] i menylinja. */
fun menuTag(index: Int) = "menu-$index"

/** Menyene i et program på datamaskinen, på én linje. [mac] skriver tastene som på en Mac. */
@Composable
fun MenuBar(menus: List<AppMenu>, modifier: Modifier = Modifier, mac: Boolean = false, browser: Boolean = false) {
    // En menylinje brukes med mus: knappene er lavere enn det en finger trenger.
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        Row(
            modifier.padding(horizontal = 4.dp, vertical = 2.dp).testTag(MENU_BAR_TAG),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            menus.forEachIndexed { index, menu ->
                var open by remember { mutableStateOf(false) }
                Box {
                    TextButton(
                        onClick = { open = true },
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(28.dp).defaultMinSize(minWidth = 1.dp).testTag(menuTag(index)),
                    ) { Text(menu.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) }
                    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                        MenuEntries(menu.groups, onDone = { open = false }, mac = mac, browser = browser)
                    }
                }
            }
        }
    }
}

/**
 * Valgene i en meny, hvert med tasten sin til høyre på raden. Legg dem i en `DropdownMenu`, også i en
 * høyreklikkmeny, så den har de samme valgene og tastene som menylinja.
 */
@Composable
fun MenuEntries(groups: List<List<MenuEntry>>, onDone: () -> Unit, mac: Boolean = false, browser: Boolean = false) {
    groups.filter { it.isNotEmpty() }.forEachIndexed { index, group ->
        if (index > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
        // Plass til haken bare der noe kan ha en.
        val checks = group.any { it.checked != null }
        for (entry in group) {
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (checks) {
                            if (entry.checked == true) {
                                Icon(OrigoIcons.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            } else {
                                Spacer(Modifier.width(16.dp))
                            }
                        }
                        Text(
                            entry.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (entry.danger && entry.enabled) MaterialTheme.colorScheme.error else Color.Unspecified,
                        )
                    }
                },
                trailingIcon = entry.shortcut?.takeIf { !browser || it.inBrowser }?.let {
                    {
                        Text(
                            it.label(mac),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                enabled = entry.enabled,
                onClick = {
                    onDone()
                    entry.onClick()
                },
                modifier = Modifier.height(34.dp).then(entry.tag?.let { Modifier.testTag(it) } ?: Modifier),
            )
        }
    }
}
