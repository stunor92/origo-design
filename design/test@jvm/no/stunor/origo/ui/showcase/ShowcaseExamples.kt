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
import no.stunor.origo.ui.components.AccentCard
import no.stunor.origo.ui.components.AccentCardAction
import no.stunor.origo.ui.components.AccentCardIcon
import no.stunor.origo.ui.components.AccentCardStyle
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
import no.stunor.origo.ui.components.BackTextButton
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.components.ListSecondaryText
import no.stunor.origo.ui.components.MultiPickerList
import no.stunor.origo.ui.components.PlatformSearchBar
import no.stunor.origo.ui.components.form.searchState
import no.stunor.origo.ui.components.form.SearchSection
import no.stunor.origo.ui.components.form.TwoStepSearchContent
import no.stunor.origo.ui.components.form.FormChosenRow
import no.stunor.origo.ui.components.form.FormRow
import no.stunor.origo.ui.components.form.FormSearchField
import no.stunor.origo.ui.components.form.FormSearchHitRow
import no.stunor.origo.ui.components.form.FormSearchResults
import no.stunor.origo.ui.components.form.FormSelectRow
import no.stunor.origo.ui.components.form.SearchState
import no.stunor.origo.ui.components.form.FormActionRow
import no.stunor.origo.ui.components.form.FormDisclosureRow
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.form.FormToggleRow
import no.stunor.origo.ui.components.form.FormValueRow
import no.stunor.origo.ui.components.form.SectionedListItem
import no.stunor.origo.ui.components.rememberFilterCardState
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.illustration.EquipmentIllustration
import no.stunor.origo.ui.illustration.EquipmentScene
import no.stunor.origo.ui.illustration.Illustration
import no.stunor.origo.ui.illustration.OrigoIllustration
import no.stunor.origo.ui.theme.enturBackgroundColor
import no.stunor.origo.ui.theme.enturForegroundColor
import no.stunor.origo.ui.theme.entryColor
import no.stunor.origo.ui.theme.resultColor
import no.stunor.origo.ui.theme.startColor
import no.stunor.origo.ui.theme.weatherColor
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
    ShowcaseExample("FormSearchField", "Søk og treff i samme kort", width = 420) {
        var query by remember { mutableStateOf("nord") }
        var role by remember { mutableStateOf("Karttegner") }
        val people = listOf("Kari Nordmann" to "Ås IL", "Ola Nordmann" to "Ås IL", "Per Nordby" to "Fossum IF")
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Gi tilgang") {
                FormSearchField(query = query, onQueryChange = { query = it }, placeholder = "Søk på navn")
                FormSearchResults(SearchState.Found(people), dividerAfter = true) { (name, club), divider ->
                    FormSearchHitRow(onClick = {}, divider = divider, leading = { InitialsAvatar(name, size = 32.dp) }) {
                        Column {
                            ListPrimaryText(name)
                            ListSecondaryText(club)
                        }
                    }
                }
                FormSelectRow(
                    label = "Rolle",
                    options = listOf("Kartansvarlig", "Karttegner").map { SelectorOption(it, it) },
                    selected = role,
                    onSelect = { role = it },
                )
                FormActionRow(text = "Gi tilgang", divider = false, onClick = {})
            }
        }
    },
    ShowcaseExample("FormSearchField", "Tomt søk", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Gi tilgang", footer = "Bare medlemmer i klubben kan få en rolle for hele klubben.") {
                FormSearchField(query = "", onQueryChange = {}, placeholder = "Søk på navn", divider = true)
                FormValueRow(label = "Rolle", value = "Karttegner")
                FormActionRow(text = "Gi tilgang", divider = false, onClick = {})
            }
        }
    },
    ShowcaseExample("FormSearchResults", "Søker, ingen treff og kuttet liste", width = 420) {
        val clubs = listOf("Ås IL", "Asker SK", "Aurskog OL")
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Søker") {
                FormSearchResults<String>(SearchState.Searching) { _, _ -> }
            }
            FormSection(header = "Ingen treff") {
                FormSearchResults<String>(SearchState.Found(emptyList())) { _, _ -> }
            }
            FormSection(header = "Kuttet liste") {
                FormSearchResults(SearchState.Found(clubs, total = 41)) { club, divider ->
                    FormRow(onClick = {}, showChevron = true, divider = divider) { ListPrimaryText(club) }
                }
            }
        }
    },
    ShowcaseExample("FormSearchHitRow", "Valgbart og alt påmeldt", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection {
                FormSearchHitRow(onClick = {}, leading = { InitialsAvatar("Kari Nordmann", size = 32.dp) }) {
                    ListPrimaryText("Kari Nordmann")
                }
                FormSearchHitRow(
                    onClick = null,
                    divider = false,
                    leading = { InitialsAvatar("Ola Nordmann", size = 32.dp) },
                    trailing = { ListSecondaryText("Allerede påmeldt") },
                ) { ListPrimaryText("Ola Nordmann") }
            }
        }
    },
    ShowcaseExample("FormChosenRow", "Valgt klubb, søk blant medlemmene", width = 420) {
        val members = listOf("Kari Nordmann" to "1984", "Ola Nordmann" to "1979")
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Ny løper") {
                FormChosenRow(onClear = {}, leading = { InitialsAvatar("Ås IL", size = 28.dp) }) {
                    ListPrimaryText("Ås IL")
                }
                FormSearchField(query = "nord", onQueryChange = {}, placeholder = "Søk blant medlemmene")
                FormSearchResults(SearchState.Found(members)) { (name, born), divider ->
                    FormSearchHitRow(onClick = {}, divider = divider) {
                        Column {
                            ListPrimaryText(name)
                            ListSecondaryText(born)
                        }
                    }
                }
            }
        }
    },
    ShowcaseExample("TwoStepSearchSheet", "Første steg: klubben", width = 420) {
        ExampleTwoStepSearch(start = null)
    },
    ShowcaseExample("TwoStepSearchSheet", "Andre steg: personen i klubben", width = 420) {
        ExampleTwoStepSearch(start = "Ås IL")
    },
    ShowcaseExample("PlatformSearchBar", "Alene over en liste", width = 420) {
        val clubs = listOf("Ås IL", "Asker SK", "Aurskog OL")
        Column(Modifier.padding(16.dp)) {
            PlatformSearchBar(query = "", onQueryChange = {}, placeholder = "Hvilken klubb?")
            FormSection(header = "Samme region", horizontalPadding = 0.dp) {
                clubs.forEachIndexed { index, club ->
                    FormRow(onClick = {}, showChevron = true, divider = index < clubs.lastIndex) { ListPrimaryText(club) }
                }
            }
        }
    },
    ShowcaseExample("BackTextButton", width = 420) {
        Box(Modifier.padding(8.dp)) { BackTextButton("Tilbake til personsøk", onClick = {}) }
    },
    ShowcaseExample("ListPrimaryText", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection {
                FormRow(trailing = { ListSecondaryText("H21") }) {
                    Column {
                        ListPrimaryText("Kari Nordmann")
                        ListSecondaryText("Ås IL · #105")
                    }
                }
                FormRow(divider = false, trailing = { ListSecondaryText("Mangler løype", color = MaterialTheme.colorScheme.error) }) {
                    ListPrimaryText("D16")
                }
            }
        }
    },
    ShowcaseExample("MultiPickerList", width = 420) {
        val classes = listOf("D16", "D21", "H16", "H21", "H40")
        var chosen by remember { mutableStateOf(setOf("D21", "H21")) }
        MultiPickerList(
            options = classes,
            optionLabel = { it },
            isSelected = { it in chosen },
            onToggle = { chosen = if (it in chosen) chosen - it else chosen + it },
            searchPlaceholder = "Klasser",
            modifier = Modifier.padding(16.dp).height(300.dp),
            optionMatchesQuery = { option, query -> option.contains(query, ignoreCase = true) },
        )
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
    ShowcaseExample("AccentCard", "Stripe og full farge, ett eller flere ikoner", width = 420) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentCard(
                color = startColor(),
                title = "Start",
                icons = listOf(AccentCardIcon.Symbol(OrigoIcons.Clock)),
                actions = listOf(AccentCardAction("Startliste", OrigoIcons.BulletList, onClick = {})),
            )
            AccentCard(
                color = entryColor(),
                title = "Påmelding",
                icons = listOf(AccentCardIcon.Symbol(OrigoIcons.Check)),
                subtitle = "Stenger 6. des. kl. 23:59",
                actions = listOf(
                    AccentCardAction("Meld deg på", OrigoIcons.Registration, onClick = {}, prominent = true),
                    AccentCardAction("Påmeldingsliste", OrigoIcons.BulletList, onClick = {}),
                ),
            )
            AccentCard(
                color = resultColor(),
                title = "Resultater",
                icons = listOf(AccentCardIcon.Symbol(OrigoIcons.Results)),
                style = AccentCardStyle.Filled,
                actions = listOf(AccentCardAction("Resultatliste", OrigoIcons.NumberedList, onClick = {})),
            ) {
                Text("Kari Nordmann – 3. plass")
            }
            AccentCard(
                color = weatherColor(),
                title = "Løpsværet",
                icons = listOf(AccentCardIcon.Symbol(OrigoIcons.Sun)),
                subtitle = "8. des. kl. 18:00",
            ) {
                Text("-0,9 °C", style = MaterialTheme.typography.headlineSmall)
            }
            AccentCard(
                color = enturBackgroundColor(),
                title = "Reis kollektivt til løpet",
                icons = listOf(OrigoIcons.Bus, OrigoIcons.Tram, OrigoIcons.Boat).map { AccentCardIcon.Symbol(it) },
                style = AccentCardStyle.Filled,
                onColor = enturForegroundColor(),
                iconHalo = false,
                actions = listOf(AccentCardAction("Finn reise i Entur", OrigoIcons.Bus, onClick = {}, prominent = true)),
            )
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
    ShowcaseExample("Illustration", "Alle tegningene, på plakatbildet", width = 960) {
        FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OrigoIllustration.entries.forEach { Illustration(it, animated = false, modifier = Modifier.width(300.dp)) }
        }
    },
    ShowcaseExample("EquipmentIllustration", "Alle tegningene av utstyret", width = 960) {
        FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EquipmentScene.entries.forEach { EquipmentIllustration(it, contentDescription = null, modifier = Modifier.width(300.dp)) }
        }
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

/** Innholdet i [TwoStepSearchSheet] uten arket, som det står i arket: klubben først, så personen. */
@Composable
private fun ExampleTwoStepSearch(start: String?) {
    val region = listOf("Ås IL", "Asker SK", "Aurskog OL")
    val all = listOf("Bergens TF", "Fana IL", "Gneist, IL")
    val members = mapOf("Ås IL" to listOf("Kari Nordmann" to "1984", "Ola Nordmann" to "1979", "Per Nordby" to "2011"))
    Column(Modifier.padding(top = 8.dp)) {
        TwoStepSearchContent<String, Pair<String, String>>(
            groupPlaceholder = "Hvilken klubb?",
            groupSections = { query ->
                listOf(
                    SearchSection("Samme region", searchState(query, region.filter { it.contains(query, ignoreCase = true) }, minLength = 0)),
                    SearchSection("Alle klubber", searchState(query, all.filter { it.contains(query, ignoreCase = true) }, minLength = 0)),
                )
            },
            groupRow = { club, divider, select ->
                FormSearchHitRow(onClick = select, divider = divider, leading = { InitialsAvatar(club, size = 28.dp, maxInitials = 1) }) {
                    ListPrimaryText(club)
                }
            },
            chosenGroup = { club -> ListPrimaryText(club) },
            chosenGroupLeading = { club -> InitialsAvatar(club, size = 28.dp, maxInitials = 1) },
            itemPlaceholder = { club -> "Søk blant medlemmene i $club" },
            itemState = { club, query ->
                searchState(query, members[club].orEmpty().filter { it.first.contains(query, ignoreCase = true) }, minLength = 0)
            },
            itemRow = { (name, born), divider, select ->
                FormSearchHitRow(onClick = select, divider = divider) {
                    Column {
                        ListPrimaryText(name)
                        ListSecondaryText(born)
                    }
                }
            },
            onSelect = { _, _ -> },
            clearGroupLabel = "Velg en annen klubb",
            initialGroup = start,
            initialQuery = "",
            groupExtra = null,
            itemExtra = {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    AppOutlinedButton(onClick = {}) { Text("Ikke i lista? Registrer manuelt") }
                }
            },
            autoFocus = false,
        )
    }
}
