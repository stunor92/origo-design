package no.stunor.origo.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.components.ActionBanner
import no.stunor.origo.ui.components.AppButton
import no.stunor.origo.ui.components.AppOutlinedButton
import no.stunor.origo.ui.components.BibBadge
import no.stunor.origo.ui.components.EmptyListMessage
import no.stunor.origo.ui.components.EnvironmentBanner
import no.stunor.origo.ui.components.ErrorActionBanner
import no.stunor.origo.ui.components.ExpandableFab
import no.stunor.origo.ui.components.FabAction
import no.stunor.origo.ui.components.FilterCard
import no.stunor.origo.ui.components.FilterCheckmarkRow
import no.stunor.origo.ui.components.FilterRow
import no.stunor.origo.ui.components.InitialsAvatar
import no.stunor.origo.ui.components.LabelBadge
import no.stunor.origo.ui.components.NoteAction
import no.stunor.origo.ui.components.NoteCard
import no.stunor.origo.ui.components.OptionSelector
import no.stunor.origo.ui.components.OptionSelectorStyle
import no.stunor.origo.ui.components.PlacementIcon
import no.stunor.origo.ui.components.SectionHeader
import no.stunor.origo.ui.components.SelectorOption
import no.stunor.origo.ui.components.TextField
import no.stunor.origo.ui.components.form.FormActionRow
import no.stunor.origo.ui.components.form.FormDisclosureRow
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.form.FormToggleRow
import no.stunor.origo.ui.components.form.FormValueRow
import no.stunor.origo.ui.components.form.SectionedListItem
import no.stunor.origo.ui.components.rememberFilterCardState
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.web.WebContextPill
import no.stunor.origo.ui.web.WebDestination
import no.stunor.origo.ui.web.WebLanguages
import no.stunor.origo.ui.web.WebPageHeader
import no.stunor.origo.ui.web.WebTopBar

/**
 * Ett eksempel på nettsiden: [component] er navnet på den offentlige funksjonen kortet på siden står
 * under, [title] skiller flere eksempler på samme komponent. [width] er bredden i dp eksemplet tegnes i.
 */
class ShowcaseExample(
    val component: String,
    val title: String? = null,
    val width: Int = 420,
    val content: @Composable () -> Unit,
)

/**
 * Eksemplene på komponentsiden, tegnet i alle merkevarene og begge temaene av [ShowcaseTest]. Teksten er
 * bare eksempeltekst. En ny komponent som apper deler, får et eksempel her.
 */
val showcaseExamples: List<ShowcaseExample> = listOf(
    ShowcaseExample("EnvironmentBanner", width = 480) {
        EnvironmentBanner("staging")
    },
    ShowcaseExample("WebTopBar", "Bred skjerm", width = 1180) {
        ExampleTopBar(context = false)
    },
    ShowcaseExample("WebTopBar", "Smal skjerm, med valgpille", width = 390) {
        ExampleTopBar(context = true)
    },
    ShowcaseExample("WebContextPill") {
        Box(Modifier.padding(16.dp)) { ExamplePill() }
    },
    ShowcaseExample("WebPageHeader", width = 520) {
        WebPageHeader(title = "Kartarkiv", parent = "Klubbene dine")
    },
    ShowcaseExample("OptionSelector", "Segmentert", width = 420) {
        var selected by remember { mutableStateOf("Kart") }
        Box(Modifier.padding(16.dp)) {
            OptionSelector(
                options = listOf("Liste", "Kart", "Tabell").map { SelectorOption(it, it) },
                selected = selected,
                onSelect = { selected = it },
                style = OptionSelectorStyle.Segmented,
            )
        }
    },
    ShowcaseExample("FormSection", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Løpet", footer = "Påmeldingen stenger dagen før løpet.") {
                FormValueRow(label = "Dato", value = "12. juni 2027")
                FormDisclosureRow(label = "Klasser", value = "14", onClick = {})
                FormToggleRow(label = "Påmelding åpen", checked = true, onCheckedChange = {}, divider = false)
            }
            FormSection {
                FormActionRow(text = "Kopier fra et annet løp", divider = false, onClick = {})
            }
        }
    },
    ShowcaseExample("SectionedListItem", width = 420) {
        Column(Modifier.padding(16.dp)) {
            val rows = listOf("Ola Nordmann" to "H21", "Kari Nordmann" to "D21", "Per Hansen" to "H40")
            rows.forEachIndexed { index, (name, klass) ->
                SectionedListItem(isFirst = index == 0, isLast = index == rows.lastIndex) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name, size = 32.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(klass, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    },
    ShowcaseExample("FilterCard", width = 420) {
        val state = rememberFilterCardState<String>(cardExpanded = true)
        Box(Modifier.padding(16.dp)) {
            FilterCard(state = state) {
                FilterRow(OrigoIcons.Club, "Klubb", isExpanded = state.expandedSection == "klubb", onToggle = { state.toggle("klubb") }, value = "Alle klubber") {}
                FilterRow(OrigoIcons.Calendar, "Periode", isExpanded = true, onToggle = {}, value = "juni 2027") {
                    FilterCheckmarkRow(label = "Denne måneden", checked = true, onClick = {})
                    FilterCheckmarkRow(label = "Neste måned", checked = false, onClick = {})
                }
            }
        }
    },
    ShowcaseExample("ActionBanner", width = 420) {
        Column(Modifier.padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ActionBanner(message = "2 brikker er ikke lest", actionLabel = "Vis", onAction = {})
            ActionBanner(message = "Lista er oppdatert")
        }
    },
    ShowcaseExample("ErrorActionBanner", width = 420) {
        Box(Modifier.padding(vertical = 16.dp)) {
            ErrorActionBanner(message = "Fikk ikke lagret endringen", actionLabel = "Prøv igjen", onAction = {})
        }
    },
    ShowcaseExample("NoteCard", width = 420) {
        Box(Modifier.padding(16.dp)) {
            NoteCard(
                title = "Lisensen går ut",
                text = "Klubben mister tilgangen til kartarkivet 1. januar.",
                actions = listOf(NoteAction("Forny", onClick = {})),
            )
        }
    },
    ShowcaseExample("EmptyListMessage", width = 420) {
        EmptyListMessage("Ingen løp denne uka")
    },
    ShowcaseExample("SectionHeader", width = 420) {
        Box(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) { SectionHeader("Påmeldte", badge = "12") }
    },
    ShowcaseExample("LabelBadge", width = 420) {
        FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LabelBadge("Vanlig")
            LabelBadge("Nedtonet", muted = true)
            LabelBadge("Fremhevet", emphasised = true)
            LabelBadge("Anbefalt", accent = true)
            LabelBadge("Betalt", success = true, icon = OrigoIcons.Check)
        }
    },
    ShowcaseExample("BibBadge", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            BibBadge("7")
            BibBadge("142")
            BibBadge("1203", scale = 1.5f)
        }
    },
    ShowcaseExample("PlacementIcon", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            (1L..5L).forEach { PlacementIcon(it) }
        }
    },
    ShowcaseExample("InitialsAvatar", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("Ola Nordmann", "Kari Nordmann", "Bjørn Dæhlie", "Ås IL").forEach { InitialsAvatar(it) }
        }
    },
    ShowcaseExample("AppButton", width = 420) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(onClick = {}) { Text("Lagre") }
        }
    },
    ShowcaseExample("AppOutlinedButton", width = 420) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppOutlinedButton(onClick = {}) { Text("Avbryt") }
        }
    },
    ShowcaseExample("TextField", width = 420) {
        Box(Modifier.padding(16.dp)) { TextField(text = "", label = "Søk etter løp", icon = OrigoIcons.Search) }
    },
    ShowcaseExample("ExpandableFab", width = 320) {
        Box(Modifier.fillMaxWidth().height(120.dp)) {
            ExpandableFab(
                actions = listOf(FabAction("Ny avgift", OrigoIcons.Fees) {}, FabAction("Ny tjeneste", OrigoIcons.Parking) {}),
                contentDescription = "Legg til",
            )
        }
    },
)

@Composable
private fun ExampleTopBar(context: Boolean) {
    WebTopBar(
        destinations = listOf(
            WebDestination("Hjem", OrigoIcons.Overview) {},
            WebDestination("Kalender", OrigoIcons.Calendar) {},
            WebDestination("Resultater", OrigoIcons.Results) {},
        ),
        languages = WebLanguages.all,
        language = WebLanguages.Bokmal,
        onLanguage = {},
        darkMode = null,
        onDarkMode = {},
        onOpenHelp = {},
        onOpenPrivacy = {},
        onOpenApp = {},
        context = if (context) {
            { ExamplePill() }
        } else {
            null
        },
        onOpenAccount = {},
    )
}

@Composable
private fun ExamplePill() {
    WebContextPill(onClick = {}) {
        Icon(OrigoIcons.Club, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text("Ås IL", style = MaterialTheme.typography.labelLarge)
            Text("Kari Nordmann", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
