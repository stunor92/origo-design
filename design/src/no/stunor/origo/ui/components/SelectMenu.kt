package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.form.FormRowMinHeight
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.primaryColor

/**
 * Testtaggen på menyens anker — knappen som åpner den. En skjerm kan holde mange, så en test
 * peker ut sin egen ved å kombinere den med raden menyen bor i (se `openSelectMenu` i testene):
 * etiketten på ankeret er lokalisert tekst og duger ikke som velger.
 */
const val SELECT_MENU_TAG: String = "select-menu"

/** Testtaggen på undertekstlinjen ([SelectorOption.supportingText]) til et valg i menyen. */
const val SELECT_MENU_SUPPORTING_TAG: String = "select-menu-supporting"

/**
 * Én verdi valgt fra en meny — det arrangøren *setter*, ikke hvilken visning hun ser på.
 * Skillet mot [OptionSelector] er med vilje: den avrundede segmentpillen er dagvelgeren vår og
 * skal bety «bytt dag», så et hvilket som helst annet valg med to eller flere svar hører hjemme
 * her i stedet (se AGENTS.md, «Modus- og fanevelgere»).
 *
 * Ankeret viser etiketten til [selected], eller [placeholder] når ingen av [options] er valgt —
 * en blandet tilstand har en meny å gå ut av, i motsetning til [OptionSelector], som skjuler seg
 * selv nettopp da. Valgene gjenbruker [SelectorOption], så en rad som bytter fra segmenter til
 * meny beholder både etikettene og testtaggene sine.
 *
 * I menyen står [SelectorOption.icon] eller [SelectorOption.leading] foran og [SelectorOption.supportingText] under
 * etiketten. Har noen av valgene et ikon, holdes plassen av også for dem uten, så etikettene står på linje. Ankeret
 * viser ingen av dem.
 */
@Composable
fun <T> SelectMenu(
    options: List<SelectorOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.value == selected }
    val tint = if (enabled) primaryColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .testTag(SELECT_MENU_TAG)
                .heightIn(min = FormRowMinHeight)
                .then(if (enabled) Modifier.clickable { expanded = true } else Modifier),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            current?.markerColor?.let { Box(Modifier.size(10.dp).clip(CircleShape).background(it)) }
            Text(
                text = current?.let { it.anchorLabel ?: it.label } ?: placeholder.orEmpty(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (current == null) MaterialTheme.colorScheme.onSurfaceVariant else tint,
                // Vektet uten å fylle: en lang verdi bryter på ordgrenser og lar pila stå.
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                imageVector = OrigoIcons.CaretDown,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            val anyIcon = options.any { it.icon != null || it.leading != null }
            options.forEach { option ->
                val iconSlot: (@Composable () -> Unit)? = when {
                    option.leading != null -> option.leading
                    option.icon != null -> {
                        { Icon(imageVector = option.icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    }
                    anyIcon -> {
                        { Spacer(Modifier.size(18.dp)) }
                    }
                    else -> null
                }
                DropdownMenuItem(
                    text = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                option.markerColor?.let {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(it))
                                }
                                Text(option.label)
                            }
                            option.supportingText?.let {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    option.supportingLeading?.invoke()
                                    Text(
                                        it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.testTag(SELECT_MENU_SUPPORTING_TAG),
                                    )
                                }
                            }
                        }
                    },
                    leadingIcon = iconSlot,
                    // Haken står til høyre slik iOS setter den, og plassen holdes av også for de
                    // uvalgte: ellers hopper etikettene sidelengs idet valget flytter seg.
                    trailingIcon = {
                        Icon(
                            imageVector = OrigoIcons.Check,
                            contentDescription = null,
                            tint = if (option.value == selected) primaryColor() else Color.Transparent,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(option.value)
                    },
                    enabled = option.enabled,
                    modifier = option.testTag?.let { Modifier.testTag(it) } ?: Modifier,
                )
            }
        }
    }
}
