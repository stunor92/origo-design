package no.stunor.origo.ui.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import no.stunor.origo.ui.components.AccentCard
import no.stunor.origo.ui.components.AccentCardAction
import no.stunor.origo.ui.components.AccentCardIcon
import no.stunor.origo.ui.components.AccentCardStyle
import no.stunor.origo.ui.components.ActionBanner
import no.stunor.origo.ui.components.AppButton
import no.stunor.origo.ui.components.AppOutlinedButton
import no.stunor.origo.ui.components.BackTextButton
import no.stunor.origo.ui.components.BibBadge
import no.stunor.origo.ui.components.BrandLogo
import no.stunor.origo.ui.components.BrandLogoKind
import no.stunor.origo.ui.components.BrandScope
import no.stunor.origo.ui.components.ControlMarkerShape
import no.stunor.origo.ui.components.CourseLevel
import no.stunor.origo.ui.components.CourseLevelBadge
import no.stunor.origo.ui.components.DateLeaf
import no.stunor.origo.ui.components.DayGroup
import no.stunor.origo.ui.components.EmptyListMessage
import no.stunor.origo.ui.components.EnvironmentBanner
import no.stunor.origo.ui.components.ErrorActionBanner
import no.stunor.origo.ui.components.ExpandableFab
import no.stunor.origo.ui.components.FabAction
import no.stunor.origo.ui.components.FilterCard
import no.stunor.origo.ui.components.FilterCheckmarkRow
import no.stunor.origo.ui.components.FilterRow
import no.stunor.origo.ui.components.FrontPage
import no.stunor.origo.ui.components.FrontPageAction
import no.stunor.origo.ui.components.FrontPageHighlight
import no.stunor.origo.ui.components.IconTag
import no.stunor.origo.ui.components.InitialsAvatar
import no.stunor.origo.ui.components.LabelBadge
import no.stunor.origo.ui.components.ListPrimaryText
import no.stunor.origo.ui.components.ListSecondaryText
import no.stunor.origo.ui.components.MultiPickerList
import no.stunor.origo.ui.components.NoteAction
import no.stunor.origo.ui.components.NoteCard
import no.stunor.origo.ui.components.OptionSelector
import no.stunor.origo.ui.components.OptionSelectorStyle
import no.stunor.origo.ui.components.PlacementIcon
import no.stunor.origo.ui.components.PlatformSearchBar
import no.stunor.origo.ui.components.ProfileLink
import no.stunor.origo.ui.components.ProfileOverview
import no.stunor.origo.ui.components.ProfilePerson
import no.stunor.origo.ui.components.ProfilePhotos
import no.stunor.origo.ui.components.PromptCard
import no.stunor.origo.ui.components.SectionHeader
import no.stunor.origo.ui.components.SectionStatus
import no.stunor.origo.ui.components.SelectorOption
import no.stunor.origo.ui.components.ShortcutTile
import no.stunor.origo.ui.components.ShortcutTiles
import no.stunor.origo.ui.components.TextField
import no.stunor.origo.ui.components.UsageCard
import no.stunor.origo.ui.components.UsageCardFailed
import no.stunor.origo.ui.components.UsageCardLoading
import no.stunor.origo.ui.components.UsageMeter
import no.stunor.origo.ui.components.UsagePart
import no.stunor.origo.ui.components.brandName
import no.stunor.origo.ui.components.form.FormActionRow
import no.stunor.origo.ui.components.form.FormAddRow
import no.stunor.origo.ui.components.form.FormDisclosureRow
import no.stunor.origo.ui.components.form.FormRow
import no.stunor.origo.ui.components.form.FormSearchPicker
import no.stunor.origo.ui.components.form.FormSection
import no.stunor.origo.ui.components.form.FormSelectRow
import no.stunor.origo.ui.components.form.FormToggleRow
import no.stunor.origo.ui.components.form.FormValueRow
import no.stunor.origo.ui.components.form.SearchResults
import no.stunor.origo.ui.components.form.SearchSection
import no.stunor.origo.ui.components.form.SearchState
import no.stunor.origo.ui.components.form.SectionedListItem
import no.stunor.origo.ui.components.form.TwoStepSearch
import no.stunor.origo.ui.components.form.searchState
import no.stunor.origo.ui.components.image.AvatarStack
import no.stunor.origo.ui.components.image.FlagLogo
import no.stunor.origo.ui.components.image.FlagLogoLabel
import no.stunor.origo.ui.components.image.ImageAvatar
import no.stunor.origo.ui.components.image.ImageAvatarShape
import no.stunor.origo.ui.components.image.StackedAvatar
import no.stunor.origo.ui.components.map.GeoBounds
import no.stunor.origo.ui.components.map.GeoLine
import no.stunor.origo.ui.components.map.GeoMap
import no.stunor.origo.ui.components.map.GeoMapState
import no.stunor.origo.ui.components.map.GeoMarker
import no.stunor.origo.ui.components.map.GeoPoint
import no.stunor.origo.ui.components.rememberFilterCardState
import no.stunor.origo.ui.components.timeline.Timeline
import no.stunor.origo.ui.components.timeline.TimelineBlock
import no.stunor.origo.ui.components.timeline.TimelineData
import no.stunor.origo.ui.components.timeline.TimelineDensity
import no.stunor.origo.ui.components.timeline.TimelineEditor
import no.stunor.origo.ui.components.timeline.TimelineEmphasis
import no.stunor.origo.ui.components.timeline.TimelineLane
import no.stunor.origo.ui.components.timeline.TimelineLegend
import no.stunor.origo.ui.components.timeline.TimelineTone
import no.stunor.origo.ui.components.timeline.find
import no.stunor.origo.ui.desktop.AppMenu
import no.stunor.origo.ui.desktop.DesktopMenuBar
import no.stunor.origo.ui.desktop.DesktopShell
import no.stunor.origo.ui.desktop.MenuBar
import no.stunor.origo.ui.desktop.MenuEntries
import no.stunor.origo.ui.desktop.MenuEntry
import no.stunor.origo.ui.desktop.MenuShortcut
import no.stunor.origo.ui.desktop.desktopAccountMenu
import no.stunor.origo.ui.desktop.desktopGoToMenu
import no.stunor.origo.ui.desktop.desktopHelpMenu
import no.stunor.origo.ui.desktop.desktopViewMenu
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.illustration.EquipmentIllustration
import no.stunor.origo.ui.illustration.EquipmentScene
import no.stunor.origo.ui.illustration.Illustration
import no.stunor.origo.ui.illustration.OrigoIllustration
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.entryColor
import no.stunor.origo.ui.theme.enturBackgroundColor
import no.stunor.origo.ui.theme.enturForegroundColor
import no.stunor.origo.ui.theme.primaryColor
import no.stunor.origo.ui.theme.resultColor
import no.stunor.origo.ui.theme.startColor
import no.stunor.origo.ui.theme.weatherColor
import no.stunor.origo.ui.web.LocalWebBeta
import no.stunor.origo.ui.web.PlatformLogo
import no.stunor.origo.ui.web.WebContextPill
import no.stunor.origo.ui.web.WebDestination
import no.stunor.origo.ui.web.WebLanding
import no.stunor.origo.ui.web.WebLandingFeature
import no.stunor.origo.ui.web.WebLandingLink
import no.stunor.origo.ui.web.WebLanguages
import no.stunor.origo.ui.web.WebPage
import no.stunor.origo.ui.web.WebPageColumn
import no.stunor.origo.ui.web.WebPageHeader
import no.stunor.origo.ui.web.WebProfile
import no.stunor.origo.ui.web.WebShell
import no.stunor.origo.ui.web.WebTopBar
import no.stunor.origo.ui.web.vector

/**
 * Ett eksempel på nettsiden og i playgrounden: [component] er navnet på den offentlige funksjonen kortet
 * på siden står under, [title] skiller flere eksempler på samme komponent. [width] er bredden i dp
 * eksemplet tegnes i. Det [content] leser fra [ShowcaseScope], kan endres i playgrounden; bildene tegnes
 * med standardverdiene.
 */
class ShowcaseExample(
    val component: String,
    val title: String? = null,
    val width: Int = 420,
    val content: @Composable ShowcaseScope.() -> Unit,
)

/**
 * Eksemplene på komponentsiden, tegnet i alle merkevarene og begge temaene av `ShowcaseTest` og vist live
 * i playgrounden. Teksten er bare eksempeltekst. En ny komponent som apper deler, får et eksempel her, med
 * det som er verdt å prøve som parametere ([ShowcaseScope]).
 */
val showcaseExamples: List<ShowcaseExample> = listOf(
    ShowcaseExample("BrandLogo", width = 420) {
        val kind = choice("Del", BrandLogoKind.entries, BrandLogoKind.Wordmark) { if (it == BrandLogoKind.Wordmark) "Ordmerke" else "Merke" }
        val monochrome = toggle("Ensfarget", false)
        Box(Modifier.padding(24.dp)) {
            BrandLogo(Modifier.height(48.dp), kind = kind, monochrome = monochrome)
        }
    },
    ShowcaseExample("BrandScope", "Inngang til OriGo Arrangør", width = 420) {
        val brand = choice("Merkevare", OriBrand.entries.filter { it != OriBrand.OriGo }, OriBrand.Organiser) { it.displayName }
        Box(Modifier.padding(16.dp)) {
            BrandScope(brand) {
                AccentCard(
                    color = primaryColor(),
                    title = text("Tittel", "Gå til arrangørmodus"),
                    icons = listOf(AccentCardIcon.Custom { BrandLogo(Modifier.height(22.dp), kind = BrandLogoKind.Mark) }),
                    subtitle = text("Undertekst", "Du er arrangør i Gneist, IL og kan administrere løpet."),
                    actions = listOf(AccentCardAction("Åpne i ${brandName(brand)}", OrigoIcons.Stopwatch, onClick = {}, prominent = true)),
                )
            }
        }
    },
    ShowcaseExample("EnvironmentBanner", width = 480) {
        EnvironmentBanner(text("Miljø", "staging"))
    },
    ShowcaseExample("UsageMeter", width = 600) {
        val gb = 1024L * 1024 * 1024
        val used = choice("Brukt", listOf(1.2, 9.6, 10.5), 1.2) { "$it GB" }
        UsageMeter(
            label = text("Etikett", "Lagring"),
            usedBytes = (used * gb).toLong(),
            limitBytes = (10.5 * gb).toLong(),
            note = if (toggle("Merknad", false)) text("Merknaden", "Nye opplastinger stoppes.") else null,
        )
    },
    ShowcaseExample("UsageCard", width = 400) {
        val mb = 1024L * 1024
        val used = choice("Brukt", listOf(26, 462, 500), 26) { "$it MB" }
        val stopped = toggle("Stopper opplastinger", used == 500)
        Box(Modifier.padding(16.dp)) {
            ExampleUsageCard(used * mb, 500 * mb, stopped, toggle("Knapp", true))
        }
    },
    ShowcaseExample("UsageCard", "Nesten fullt", width = 400) {
        val mb = 1024L * 1024
        Box(Modifier.padding(16.dp)) { ExampleUsageCard(462 * mb, 500 * mb, stopped = false, action = true) }
    },
    ShowcaseExample("UsageCard", "Fullt", width = 400) {
        val mb = 1024L * 1024
        Box(Modifier.padding(16.dp)) { ExampleUsageCard(500 * mb, 500 * mb, stopped = true, action = true) }
    },
    ShowcaseExample("UsageCardLoading", width = 400) {
        Box(Modifier.padding(16.dp)) { UsageCardLoading(text("Etikett", "Lagring")) }
    },
    ShowcaseExample("UsageCardFailed", width = 400) {
        Box(Modifier.padding(16.dp)) { UsageCardFailed(text("Etikett", "Lagring"), onRetry = {}) }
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
    ShowcaseExample("WebLanding", "Bred skjerm", width = 1180) {
        Box(Modifier.height(980.dp)) { ExampleLanding(signedIn = false) }
    },
    ShowcaseExample("WebLanding", "Bred skjerm, innlogget", width = 1180) {
        Box(Modifier.height(640.dp)) { ExampleLanding(signedIn = true) }
    },
    ShowcaseExample("WebLanding", "Bred skjerm, kart bak", width = 1180) {
        Box(Modifier.height(980.dp)) { ExampleLanding(signedIn = false, map = true) }
    },
    ShowcaseExample("WebLanding", "Bred skjerm, innlogget, kart bak", width = 1180) {
        Box(Modifier.height(640.dp)) { ExampleLanding(signedIn = true, map = true) }
    },
    ShowcaseExample("WebLanding", "Innlogget, ingenting å vise ennå", width = 1180) {
        Box(Modifier.height(560.dp)) { WebLanding(title = "Følg løpene dine", prompt = { ExamplePrompt() }) }
    },
    ShowcaseExample("WebLanding", "Smal skjerm", width = 390) {
        Box(Modifier.height(1500.dp)) { ExampleLanding(signedIn = false) }
    },
    ShowcaseExample("WebLanding", "Smal skjerm, innlogget", width = 390) {
        Box(Modifier.height(900.dp)) { ExampleLanding(signedIn = true) }
    },
    ShowcaseExample("DesktopShell", width = 1180) {
        Box(Modifier.height(420.dp)) { ExampleDesktopShell() }
    },
    ShowcaseExample("DesktopMenuBar", width = 1180) { ExampleDesktopBar() },
    ShowcaseExample("MenuBar", width = 520) { MenuBar(listOf(exampleFileMenu())) },
    ShowcaseExample("MenuEntries", width = 320) {
        Surface { Column { MenuEntries(exampleFileMenu().groups, onDone = {}, mac = toggle("Mac", false)) } }
    },
    ShowcaseExample("FrontPage", "Telefon", width = 390) {
        Box(Modifier.height(820.dp)) { ExampleFrontPage(columns = 4) }
    },
    ShowcaseExample("FrontPage", "Telefon, ingenting å vise ennå", width = 390) {
        Box(Modifier.height(620.dp)) { FrontPage(highlight = { ExamplePrompt() }) {} }
    },
    ShowcaseExample("FrontPage", "Nettbrett på høykant", width = 800) {
        Box(Modifier.height(780.dp)) { ExampleFrontPage(columns = 5) }
    },
    ShowcaseExample("FrontPage", "Nettbrett på tvers", width = 1180) {
        Box(Modifier.height(640.dp)) { ExampleFrontPage(columns = 5) }
    },
    ShowcaseExample("FrontPageHighlight", width = 390) {
        Box(Modifier.padding(16.dp)) { ExampleHighlight() }
    },
    ShowcaseExample("FrontPageAction") {
        Box(Modifier.padding(16.dp)) { FrontPageAction(OrigoIcons.Account, "Profil", {}) }
    },
    ShowcaseExample("PromptCard", width = 390) {
        Box(Modifier.padding(16.dp)) { ExamplePrompt() }
    },
    ShowcaseExample("ShortcutTiles", width = 390) {
        Box(Modifier.padding(16.dp)) { ExampleTiles(columns = 4) }
    },
    ShowcaseExample("WebPageHeader", width = 520) {
        WebPageHeader(
            title = text("Tittel", "Kartarkiv"),
            parent = text("Forelder", "Klubbene dine").ifBlank { null },
            testEnvironment = toggle("Testmiljø", false),
        )
    },
    ShowcaseExample("WebShell", "Profilen, bred skjerm", width = 1180) {
        Box(Modifier.height(900.dp)) { ExampleShell(profile = true) }
    },
    ShowcaseExample("WebShell", "Profilen, smal skjerm", width = 390) {
        Box(Modifier.height(900.dp)) { ExampleShell(profile = true) }
    },
    ShowcaseExample("WebShell", "En side", width = 1180) {
        Box(Modifier.height(420.dp)) { ExampleShell(profile = false) }
    },
    ShowcaseExample("WebPageColumn", width = 900) {
        WebPageColumn { FormSection(header = "Kart") { FormValueRow("Navn", "Fløyen", divider = false) } }
    },
    ShowcaseExample("ProfileOverview", width = 420) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) { ExampleProfile() }
    },
    ShowcaseExample("ProfilePhotos", width = 420) {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
            ProfilePhotos(listOf(StackedAvatar(null, "Kari Nordmann"), StackedAvatar(null, "Ola Berg")), Modifier.padding(bottom = 16.dp))
        }
    },
    ShowcaseExample("FlagLogoLabel", "Uten logo: flagget", width = 300) {
        Box(Modifier.padding(16.dp)) { FlagLogoLabel(text("Tekst", "Norges Orienteringsforbund"), logoUrl = null, countryCode = "NOR") }
    },
    ShowcaseExample("OptionSelector", "Segmentert", width = 420) {
        var selected by remember { mutableStateOf("Kart") }
        Box(Modifier.padding(16.dp)) {
            OptionSelector(
                options = text("Valg (kommaseparert)", "Liste, Kart, Tabell")
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }.map { SelectorOption(it, it) },
                selected = selected,
                onSelect = { selected = it },
                style = choice("Stil", OptionSelectorStyle.entries, OptionSelectorStyle.Segmented) { it.name },
            )
        }
    },
    ShowcaseExample("OptionSelector", "Ikoner når det er trangt", width = 360) {
        val options = listOf(
            SelectorOption("distribute", "Fordel klasser", OrigoIcons.DistributeClasses),
            SelectorOption("classes", "Klasser", OrigoIcons.Classes),
            SelectorOption("courses", "Løyper", OrigoIcons.Courses),
            SelectorOption("upload", "Last opp løyper", OrigoIcons.CourseFile),
        )
        var selected by remember { mutableStateOf("classes") }
        Box(Modifier.padding(16.dp)) {
            OptionSelector(
                options = options,
                selected = selected,
                onSelect = { selected = it },
                compactWhenCramped = toggle("Bare ikoner når det er trangt", true),
            )
        }
    },
    ShowcaseExample("FormSection", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(
                header = text("Overskrift", "Løpet").ifBlank { null },
                footer = text("Fotnote", "Påmeldingen stenger dagen før løpet.").ifBlank { null },
            ) {
                var open by remember { mutableStateOf(true) }
                FormValueRow(label = "Dato", value = text("Dato", "12. juni 2027"))
                FormDisclosureRow(label = "Klasser", value = "14", onClick = {})
                FormToggleRow(label = "Påmelding åpen", checked = open, onCheckedChange = { open = it }, divider = false)
            }
            FormSection {
                FormActionRow(text = "Kopier fra et annet løp", divider = false, onClick = {})
            }
        }
    },
    ShowcaseExample("FormAddRow", "Nederst i lista den legger til i", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Kontakter") {
                FormRow(leading = { InitialsAvatar("Kari Nordmann") }) { ListPrimaryText("Kari Nordmann") }
                FormAddRow(text = text("Tekst", "Legg til kontakt"), leadingSize = 36.dp, onClick = {})
            }
        }
    },
    ShowcaseExample("FormSelectRow", "Med ikon og undertekst i menyen", width = 420) {
        val supporting = toggle("Undertekst", true)
        val icons = toggle("Ikoner", true)
        var selected by remember { mutableStateOf<String?>("forest") }
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Kartdata") {
                FormSelectRow(
                    label = text("Etikett", "Norm"),
                    options = listOf(
                        SelectorOption("forest", "Skogkart (2017)", OrigoIcons.Forest, supportingText = "ISOM 2017-2"),
                        SelectorOption("sprint", "Sprintkart (2019)", OrigoIcons.Sprint, supportingText = "ISSprOM 2019"),
                        SelectorOption("school", "Skolekart (2019)", OrigoIcons.Playground, supportingText = "ISSprOM 2019 skolegårdsnorm"),
                        SelectorOption("indoor", "Innendørskart (2025)", OrigoIcons.FloorPlan, supportingText = "ISInOM, utkast"),
                        SelectorOption("old", "Skogkart (2000, utgått)", OrigoIcons.Forest, supportingText = "ISOM 2000"),
                        SelectorOption("other", "Annen norm"),
                    ).map { option ->
                        option.copy(
                            icon = option.icon.takeIf { icons },
                            supportingText = option.supportingText.takeIf { supporting },
                        )
                    },
                    selected = selected,
                    onSelect = { selected = it },
                    placeholder = "Ikke valgt",
                    divider = false,
                )
            }
        }
    },
    ShowcaseExample("FormSelectRow", "Med logo og flagg i menyen", width = 420) {
        var selected by remember { mutableStateOf<String?>("no") }
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Kartdata") {
                FormSelectRow(
                    label = "Klubb",
                    options = listOf(Triple("no", "Norsk orientering", "NOR"), Triple("se", "Svensk orientering", "SWE")).map { (id, federation, country) ->
                        SelectorOption(
                            value = id,
                            label = "Granlia OK",
                            supportingText = federation,
                            leading = { ImageAvatar(null, "Granlia OK", size = 28.dp, shape = ImageAvatarShape.Logo) },
                            supportingLeading = { FlagLogo(null, country, size = 16.dp) },
                        )
                    },
                    selected = selected,
                    onSelect = { selected = it },
                    divider = false,
                )
            }
        }
    },
    ShowcaseExample("FormSearchPicker", "I skjemaet", width = 420) {
        ExamplePickerForm(open = false)
    },
    ShowcaseExample("FormSearchPicker", "Søker: treffene legger seg over skjemaet", width = 420) {
        ExamplePickerForm(open = true)
    },
    ShowcaseExample("FormSearchPicker", "Valgt", width = 420) {
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = "Gi tilgang") {
                FormSearchPicker(
                    chosen = "Kari Nordmann",
                    onChosenChange = {},
                    placeholder = "Søk på navn",
                    search = { SearchState.Idle },
                    leading = { InitialsAvatar(it, size = 32.dp) },
                ) { ListPrimaryText(it) }
                FormValueRow(label = "Rolle", value = "Karttegner")
                FormActionRow(text = "Gi tilgang", divider = false, onClick = {})
            }
        }
    },
    ShowcaseExample("TwoStepSearchSheet", "Første steg: klubben", width = 420) {
        ExampleTwoStepSearch(start = null)
    },
    ShowcaseExample("TwoStepSearchSheet", "Andre steg: personen i klubben", width = 420) {
        ExampleTwoStepSearch(start = "Ås IL")
    },
    ShowcaseExample("TwoStepSearch", "I et ark som står fra før: klubben, «Klubbløs» og så personen", width = 420) {
        ExampleTwoStepSearch(start = null, noClub = true)
    },
    ShowcaseExample("SearchResults", "Under søkefeltet, kuttet", width = 420) {
        val people = listOf("Kari Nordmann" to "1984", "Ola Nordmann" to "1979", "Per Nordby" to "2011")
        Column(Modifier.padding(vertical = 16.dp)) {
            PlatformSearchBar(
                query = "nord",
                onQueryChange = {},
                placeholder = "Søk etter person",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            SearchResults(
                state = SearchState.Found(people, total = 12),
                onPick = {},
                selectable = { it.first != "Per Nordby" },
            ) { (name, born) ->
                Column {
                    ListPrimaryText(name)
                    ListSecondaryText(if (name == "Per Nordby") "$born · Allerede påmeldt" else born)
                }
            }
        }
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
    ShowcaseExample("AccentCard", "Ett kort", width = 420) {
        val colors = listOf("Start", "Påmelding", "Resultater", "Været")
        val color = when (choice("Farge", colors, "Påmelding")) {
            "Start" -> startColor()
            "Resultater" -> resultColor()
            "Været" -> weatherColor()
            else -> entryColor()
        }
        val action = text("Handling", "Meld deg på")
        Box(Modifier.padding(16.dp)) {
            AccentCard(
                color = color,
                title = text("Tittel", "Påmelding"),
                icons = listOf(AccentCardIcon.Symbol(OrigoIcons.Check)),
                subtitle = text("Undertittel", "Stenger 6. des. kl. 23:59").ifBlank { null },
                style = choice("Stil", AccentCardStyle.entries, AccentCardStyle.Stripe) { it.name },
                actions = listOfNotNull(
                    action.ifBlank { null }?.let {
                        AccentCardAction(it, OrigoIcons.Registration, onClick = {}, prominent = toggle("Fremhevet handling", true))
                    },
                ),
            )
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
            val action = text("Handling", "Vis")
            ActionBanner(
                message = text("Melding", "2 brikker er ikke lest"),
                actionLabel = action.ifBlank { null },
                onAction = if (action.isBlank()) null else ({}),
            )
            ActionBanner(message = "Lista er oppdatert")
        }
    },
    ShowcaseExample("ErrorActionBanner", width = 420) {
        Box(Modifier.padding(vertical = 16.dp)) {
            ErrorActionBanner(message = text("Melding", "Fikk ikke lagret endringen"), actionLabel = text("Handling", "Prøv igjen"), onAction = {})
        }
    },
    ShowcaseExample("NoteCard", width = 420) {
        Box(Modifier.padding(16.dp)) {
            NoteCard(
                title = text("Tittel", "Lisensen går ut"),
                text = text("Tekst", "Klubben mister tilgangen til kartarkivet 1. januar."),
                actions = text("Handling", "Forny").ifBlank { null }?.let { listOf(NoteAction(it, onClick = {})) }.orEmpty(),
            )
        }
    },
    ShowcaseExample("EmptyListMessage", width = 420) {
        EmptyListMessage(text("Tekst", "Ingen løp denne uka"))
    },
    ShowcaseExample("SectionHeader", width = 420) {
        Box(Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp)) { SectionHeader(text("Tittel", "Påmeldte"), badge = text("Merke", "12").ifBlank { null }) }
    },
    ShowcaseExample("SectionHeader", "Med status: hvor delen under står", width = 420) {
        val status = choice("Status", SectionStatus.entries, SectionStatus.Attention) { it.name }
        Column(Modifier.padding(bottom = 16.dp)) {
            FormSection(header = text("Tittel", "Løpere uten resultat"), headerStatus = status) {
                FormValueRow(label = "Uten resultat", value = "4")
                FormActionRow(text = "Vis løperne", divider = false, onClick = {})
            }
            FormSection(header = "Resultatliste", headerStatus = SectionStatus.Done) {
                FormValueRow(label = "Eksportert", value = "21. des. 15:05", divider = false)
            }
        }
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
    ShowcaseExample("CourseLevelBadge", width = 420) {
        val showName = toggle("Med navn", false)
        FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CourseLevel.entries.forEach { CourseLevelBadge(it, showName = showName) }
        }
    },
    ShowcaseExample("IconTag", width = 420) {
        val selected = toggle("Valgt", true)
        FlowRow(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconTag(OrigoIcons.Tram, text = text("Tekst", "1 & 2"), selected = selected, contentDescription = "Trikk")
            IconTag(OrigoIcons.Bus, text = "51", selected = selected, contentDescription = "Buss")
            IconTag(OrigoIcons.Bus, text = "48", contentDescription = "Buss")
            IconTag(OrigoIcons.Train, text = "L1", contentDescription = "Tog")
            IconTag(OrigoIcons.Metro, text = "5", contentDescription = "T-bane")
            IconTag(OrigoIcons.Parking, text = "2", contentDescription = "Parkering")
            IconTag(OrigoIcons.Boat, contentDescription = "Båt")
        }
    },
    ShowcaseExample("BibBadge", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            BibBadge(text("Startnummer", "7"))
            BibBadge("142")
            BibBadge("1203", scale = 1.5f)
        }
    },
    ShowcaseExample("PlacementIcon", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            (1L..5L).forEach { PlacementIcon(it) }
        }
    },
    ShowcaseExample("DateLeaf", width = 300) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateLeaf(LocalDate(2026, 12, 9))
            DateLeaf(LocalDate(2026, 12, 12))
            DateLeaf(LocalDate(2027, 1, 3))
        }
    },
    ShowcaseExample("DayGroup", width = 420) {
        Column(Modifier.padding(16.dp)) {
            DayGroup(LocalDate(2026, 12, 9)) { ExampleDayRows(text("Første rad", "Kveldstrening") to "Skaret") }
            DayGroup(LocalDate(2026, 12, 12), Modifier.padding(top = 14.dp)) {
                ExampleDayRows("Julecup" to "Sentrum", "Nattcup" to "Skogen")
            }
        }
    },
    ShowcaseExample("InitialsAvatar", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(text("Navn", "Ola Nordmann"), "Kari Nordmann", "Bjørn Dæhlie", "Ås IL").forEach { InitialsAvatar(it) }
        }
    },
    ShowcaseExample("AvatarStack", width = 420) {
        val names = listOf("Kari Nordmann", "Ola Berg", "Ida Lund", "Per Vik", "Eva Dahl", "Nils Moe")
        val count = choice("Antall", listOf(1, 2, 4, 6), 6) { "$it" }
        Box(Modifier.padding(16.dp)) { AvatarStack(names.take(count).map { StackedAvatar(null, it) }, size = 64.dp) }
    },
    ShowcaseExample("FlagLogo", "Uten logo: flagget", width = 260) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("NOR", "SWE", "DNK").forEach { FlagLogo(logoUrl = null, countryCode = it, size = 32.dp) }
        }
    },
    ShowcaseExample("AppButton", width = 420) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton(onClick = {}, enabled = toggle("Aktiv", true)) { Text(text("Tekst", "Lagre")) }
        }
    },
    ShowcaseExample("AppOutlinedButton", width = 420) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppOutlinedButton(onClick = {}) { Text(text("Tekst", "Avbryt")) }
        }
    },
    ShowcaseExample("TextField", width = 420) {
        var value by remember { mutableStateOf("") }
        Box(Modifier.padding(16.dp)) {
            TextField(
                text = value,
                onTextChange = { value = it },
                label = text("Etikett", "Søk etter løp"),
                icon = if (toggle("Ikon", true)) OrigoIcons.Search else null,
            )
        }
    },
    ShowcaseExample("Illustration", "Én tegning", width = 340) {
        Box(Modifier.padding(20.dp)) {
            Illustration(
                choice("Tegning", OrigoIllustration.entries, OrigoIllustration.entries.first()) { it.name },
                animated = toggle("Animert", false),
                modifier = Modifier.width(300.dp),
            )
        }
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
    ShowcaseExample("GeoMap", "OpenStreetMap med en løype og poster", width = 640) {
        val state = remember { GeoMapState(ExampleCourse.first(), 14.0).apply { fit(GeoBounds.of(ExampleCourse)!!, padding = 48.dp) } }
        val primary = MaterialTheme.colorScheme.primary
        val symbols = toggle("O-symboler", true)
        GeoMap(
            state = state,
            lines = listOf(
                GeoLine(ExampleCourse, primary, dashed = toggle("Stiplet linje", false), gap = if (symbols) GeoLine.SymbolGap else 0.dp),
            ),
            markers = ExampleCourse.mapIndexed { i, point ->
                if (symbols) {
                    val symbol = when (i) {
                        0 -> ControlMarkerShape.Triangle
                        ExampleCourse.lastIndex -> ControlMarkerShape.DoubleRing
                        else -> ControlMarkerShape.Ring
                    }
                    GeoMarker("post-$i", point, symbol = symbol, label = if (symbol == ControlMarkerShape.Ring) "$i" else null)
                } else {
                    GeoMarker("post-$i", point)
                }
            },
            wheelZoom = toggle("Zoom med hjulet", true),
            zoomButtons = toggle("Zoomknapper", true),
            scaleBar = toggle("Målestokk", true),
            showTiles = toggle("Bakgrunnskart", true),
            modifier = Modifier.fillMaxWidth().height(360.dp),
        )
    },
    ShowcaseExample("Timeline", "Bred skjerm: navn og tid i blokkene", width = 900) {
        Box(Modifier.padding(16.dp)) {
            Timeline(exampleTimeline(collision = toggle("Kollisjon", true)), ::exampleClock, legend = ExampleTimelineLegend)
        }
    },
    ShowcaseExample("Timeline", "Telefon: navn og tid under hver bane", width = 390) {
        Box(Modifier.padding(16.dp)) {
            Timeline(exampleTimeline(collision = toggle("Kollisjon", true)), ::exampleClock, legend = ExampleTimelineLegend)
        }
    },
    ShowcaseExample("Timeline", "Kompakt, til en oversikt", width = 390) {
        val now = toggle("Nå-merke", true)
        Box(Modifier.padding(16.dp)) {
            Timeline(
                exampleTimeline(collision = false).copy(nowEpochSeconds = if (now) ExampleTimelineStart + 24 * 60 else null),
                ::exampleClock,
                density = TimelineDensity.Compact,
                nowLabel = text("Nå-teksten", "Nå 10:24"),
            )
        }
    },
    ShowcaseExample("Timeline", "Kompakt, med én blokk uthevet", width = 390) {
        val lane = exampleTimeline(collision = false).lanes[1]
        val shown = lane.copy(
            label = "",
            blocks = lane.blocks.map {
                it.copy(emphasis = if (it.id == "D21") TimelineEmphasis.Highlighted else TimelineEmphasis.Dimmed)
            },
        )
        Box(Modifier.padding(16.dp)) {
            Timeline(exampleTimeline(collision = false).copy(lanes = listOf(shown)), ::exampleClock, density = TimelineDensity.Compact)
        }
    },
    ShowcaseExample("TimelineEditor", "Bred skjerm: tida bortover", width = 900) {
        Box(Modifier.fillMaxWidth().height(500.dp)) { ExampleTimelineEditor() }
    },
    ShowcaseExample("TimelineEditor", "Telefon: tida nedover, banene som kolonner", width = 390) {
        Box(Modifier.fillMaxWidth().height(620.dp)) { ExampleTimelineEditor() }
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

/** 10:00 en vilkårlig dag, i UTC. */
private const val ExampleTimelineStart = 1_800_000_000L - 1_800_000_000L % 3600 + 2 * 3600

private val ExampleTimelineLegend = TimelineLegend(filled = "Påmeldte", tail = "Ledige plasser", attention = "Kolliderer", outside = null)

private fun exampleClock(epochSeconds: Long): String {
    val minutes = ((epochSeconds % 86_400) / 60).toInt()
    return "${(minutes / 60).toString().padStart(2, '0')}:${(minutes % 60).toString().padStart(2, '0')}"
}

/** Fem løyper med klassene sine i et startvindu på halvannen time; med [collision] står to klasser oppå hverandre på løype 3. */
private fun exampleTimeline(collision: Boolean, moved: Map<String, Long> = emptyMap()): TimelineData {
    fun block(id: String, startMinute: Int, runners: Int, vacant: Int): TimelineBlock {
        val start = moved[id] ?: (ExampleTimelineStart + startMinute * 60L)
        return TimelineBlock(
            id = id,
            label = id,
            startEpochSeconds = start,
            endEpochSeconds = start + (runners + vacant) * 120L,
            tailStartEpochSeconds = start + runners * 120L,
        )
    }
    val lanes = listOf(
        TimelineLane("1", "Løype 1", listOf(block("H17-20", 0, 7, 2), block("H35", 18, 8, 2), block("H21", 38, 20, 3))),
        TimelineLane("2", "Løype 2", listOf(block("D17-20", 0, 5, 2), block("D21", 14, 14, 3), block("H40", 48, 12, 2))),
        TimelineLane("3", "Løype 3", listOf(block("D35", 0, 6, 2), block("D45", 16, 9, 2), block("H45", if (collision) 30 else 38, 11, 2))),
        TimelineLane("4", "Løype 4", listOf(block("H50", 4, 10, 2), block("D50", 28, 8, 2), block("H60", 48, 9, 2))),
        TimelineLane("5", "Løype 5", listOf(block("D60", 2, 7, 2), block("H70", 20, 6, 2), block("D70", 36, 5, 2))),
    )
    // Blokker på samme bane som overlapper i tid, kolliderer.
    val marked = lanes.map { lane ->
        lane.copy(
            blocks = lane.blocks.map { block ->
                val colliding = lane.blocks.any {
                    it.id != block.id && it.startEpochSeconds < block.endEpochSeconds && block.startEpochSeconds < it.endEpochSeconds
                }
                if (colliding) block.copy(tone = TimelineTone.Attention) else block
            },
        )
    }
    return TimelineData(
        windowStartEpochSeconds = ExampleTimelineStart,
        windowEndEpochSeconds = ExampleTimelineStart + 90 * 60,
        lanes = marked,
        axisStartEpochSeconds = ExampleTimelineStart - 10 * 60,
        axisEndEpochSeconds = ExampleTimelineStart + 100 * 60,
    )
}

/** Redigeringen slik en app holder den: flyttingene ligger i appen, og dataene regnes ut på nytt for hver. */
@Composable
private fun ShowcaseScope.ExampleTimelineEditor() {
    var moved by remember { mutableStateOf(mapOf<String, Long>()) }
    var selected by remember { mutableStateOf<String?>("H45") }
    val data = exampleTimeline(collision = toggle("Kollisjon", true), moved = moved)
    val colliding = selected?.let(data::find)?.second?.tone == TimelineTone.Attention
    TimelineEditor(
        data = data,
        timeLabel = ::exampleClock,
        selectedId = selected,
        onSelect = { selected = it },
        onMove = { id, start -> moved = moved + (id to start) },
        selectedNote = if (colliding) text("Merknaden", "Kolliderer med D45") else null,
        legend = ExampleTimelineLegend.copy(outside = "Utenfor startvinduet"),
    )
}

@Composable
private fun ExampleDayRows(vararg rows: Pair<String, String>) {
    rows.forEachIndexed { index, (title, place) ->
        SectionedListItem(isFirst = index == 0, isLast = index == rows.lastIndex) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                ListPrimaryText(title)
                ListSecondaryText(place)
            }
        }
    }
}

@Composable
private fun ShowcaseScope.ExampleTopBar(context: Boolean) {
    CompositionLocalProvider(LocalWebBeta provides toggle("Beta", false)) { ExampleTopBarContent(context) }
}

/** Skjelettet, der kontoknappen åpner profilen og «Varsler» er en side under den. */
@Composable
private fun ShowcaseScope.ExampleShell(profile: Boolean) {
    var open by remember { mutableStateOf(profile) }
    var subpage by remember { mutableStateOf<String?>(null) }
    WebShell(
        page = WebPage(text("Tittel", "Kart"), parent = text("Forelder", "Hjem").ifBlank { null }),
        scrollKey = open to subpage,
        topBar = { ExampleTopBarContent(context = false, onHome = { open = false }, onOpenAccount = it) },
        testEnvironment = toggle("Testmiljø", false),
        profile = WebProfile(open = open, onOpen = { open = true; subpage = null }, subpageTitle = subpage) {
            if (subpage == null) {
                ExampleProfile(onOpenPage = { subpage = it })
            } else {
                FormSection { FormValueRow("Resultat", "Push", divider = false) }
            }
        },
    ) {
        WebPageColumn { FormSection(header = "Kart") { FormValueRow("Navn", "Fløyen", divider = false) } }
    }
}

@Composable
private fun ShowcaseScope.ExampleProfile(onOpenPage: (String) -> Unit = {}) {
    val name = text("Navn", "Kari Nordmann")
    ProfileOverview(
        persons = if (toggle("Henter", false)) null else listOf(
            ProfilePerson(name, label = "Norges Orienteringsforbund", labelCountry = "NOR") { onOpenPage(name) },
            ProfilePerson(name, label = "Svensk Orientering", labelCountry = "SWE") { onOpenPage(name) },
            ProfilePerson("Ida Nordmann", label = "Norges Orienteringsforbund", labelCountry = "NOR", badge = "Familie") { onOpenPage("Ida Nordmann") },
        ),
        onAddPerson = { onOpenPage("Legg til person") },
        settings = listOf(
            ProfileLink("Varsler", OrigoIcons.Notice) { onOpenPage("Varsler") },
            ProfileLink("Klokke og GPS-spor", OrigoIcons.Stopwatch, value = "Garmin") { onOpenPage("Klokke og GPS-spor") },
        ),
        account = listOf(
            ProfileLink("Endre e-post", OrigoIcons.Envelope) {},
            ProfileLink("Personvern", OrigoIcons.Shield) {},
        ),
        onLogOut = {},
        onDelete = {},
        photos = listOf(StackedAvatar(null, name)),
        administration = if (toggle("Administrator", false)) listOf(ProfileLink("Driftsvarsler", OrigoIcons.StatusInfo) {}) else emptyList(),
    )
}

@Composable
private fun ExampleTopBarContent(context: Boolean, onHome: () -> Unit = {}, onOpenAccount: (() -> Unit)? = {}) {
    WebTopBar(
        destinations = listOf(
            WebDestination("Hjem", OrigoIcons.Overview, onHome),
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
        onOpenAccount = onOpenAccount,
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

/** En liten løype i Bergen: start, tre poster og mål. */
private val ExampleCourse = listOf(
    GeoPoint(60.3829, 5.3361),
    GeoPoint(60.3862, 5.3302),
    GeoPoint(60.3901, 5.3349),
    GeoPoint(60.3878, 5.3418),
    GeoPoint(60.3839, 5.3392),
)

/**
 * [TwoStepSearch], som det står i [TwoStepSearchSheet]: klubben først, så personen. Med [noClub] står
 * «Klubbløs» som egen seksjon mellom regionen og resten.
 */
@Composable
private fun ExampleTwoStepSearch(start: String?, noClub: Boolean = false) {
    val region = listOf("Ås IL", "Asker SK", "Aurskog OL")
    val all = listOf("Bergens TF", "Fana IL", "Gneist, IL")
    val members = mapOf("Ås IL" to listOf("Kari Nordmann" to "1984", "Ola Nordmann" to "1979", "Per Nordby" to "2011"))
    Column(Modifier.padding(top = 8.dp)) {
        TwoStepSearch<String, Pair<String, String>>(
            groupPlaceholder = "Hvilken klubb?",
            groupSections = { query ->
                listOfNotNull(
                    SearchSection("Samme region", searchState(query, region.filter { it.contains(query, ignoreCase = true) }, minLength = 0)),
                    if (noClub) SearchSection(null, SearchState.Found(listOf("Klubbløs"))) else null,
                    SearchSection("Alle klubber", searchState(query, all.filter { it.contains(query, ignoreCase = true) }, minLength = 0)),
                )
            },
            groupContent = { club -> ListPrimaryText(club) },
            itemPlaceholder = { club -> "Søk blant medlemmene i $club" },
            itemState = { club, query ->
                searchState(query, members[club].orEmpty().filter { it.first.contains(query, ignoreCase = true) }, minLength = 0)
            },
            itemContent = { (name, born) ->
                Column {
                    ListPrimaryText(name)
                    ListSecondaryText(born)
                }
            },
            onSelect = { _, _ -> },
            groupLeading = { club -> InitialsAvatar(club, size = 28.dp, maxInitials = 1) },
            clearGroupLabel = "Velg en annen klubb",
            initialGroup = start,
            itemExtra = {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    AppOutlinedButton(onClick = {}) { Text("Ikke i lista? Registrer manuelt") }
                }
            },
            autoFocus = false,
        )
    }
}

/**
 * «Gi tilgang» med [FormSearchPicker]. [open] tegner laget som legger seg over skjemaet når man søker,
 * uten det egne vinduet appen får, så eksemplet kan fotograferes.
 */
@Composable
private fun ExamplePickerForm(open: Boolean) {
    val people = listOf("Kari Nordmann" to "Ås IL", "Ola Nordmann" to "Ås IL", "Per Nordby" to "Fossum IF")
    var anchor by remember { mutableStateOf(Rect.Zero) }
    Box {
        Column(Modifier.padding(bottom = if (open) 120.dp else 16.dp)) {
            FormSection(header = "Gi tilgang", footer = "Bare medlemmer i klubben kan få en rolle for hele klubben.") {
                FormSearchPicker<Pair<String, String>>(
                    chosen = null,
                    onChosenChange = {},
                    placeholder = "Søk på navn",
                    // Søket virker, så playgrounden kan åpne det ekte laget.
                    search = { query -> searchState(query, people.filter { it.first.contains(query, ignoreCase = true) }) },
                    leading = { (name, _) -> InitialsAvatar(name, size = 32.dp) },
                    modifier = Modifier.onGloballyPositioned { anchor = it.boundsInWindow() },
                ) { (name, club) ->
                    Column {
                        ListPrimaryText(name)
                        ListSecondaryText(club)
                    }
                }
                FormValueRow(label = "Rolle", value = "Karttegner")
                FormActionRow(text = "Gi tilgang", divider = false, onClick = {})
            }
        }
        if (open && anchor != Rect.Zero) {
            ExamplePickerOverlay(anchor, people, Modifier.matchParentSize())
        }
    }
}

/**
 * Laget [FormSearchPicker] legger over skjemaet mens det søker, tegnet uten det egne vinduet appen får,
 * over [anchor]. På JVM, der bildene tegnes, er det det ekte laget; i playgrounden tegnes ingenting, for
 * der kan man trykke på søkeraden og få det ekte.
 */
@Composable
internal expect fun ExamplePickerOverlay(anchor: Rect, people: List<Pair<String, String>>, modifier: Modifier)

/**
 * Forsiden med eksempeltekst, før og etter innlogging; bildet følger merkevaren som er valgt. Kortet holder
 * innloggingen eller det som er brukerens eget, og lista under står der i begge.
 */
@Composable
private fun ShowcaseScope.ExampleLanding(signedIn: Boolean, map: Boolean = false) {
    val loggedIn = toggle("Innlogget", signedIn)
    val backdrop = toggle("Kart bak", map)
    CompositionLocalProvider(LocalWebBeta provides toggle("Beta", false)) { ExampleLandingContent(loggedIn, backdrop) }
}

@Composable
private fun ShowcaseScope.ExampleLandingContent(loggedIn: Boolean, backdrop: Boolean) {
    WebLanding(
        title = text("Tittel", "Følg løpene dine"),
        intro = text("Intro", "Startlister og resultater fra alle Eventor-systemene."),
        features = if (toggle("Punkter", true)) {
            listOf(
                WebLandingFeature(OrigoIcons.Event, "Løpet fra Eventor", "Klasser og startlister hentes fra Eventor."),
                WebLandingFeature(OrigoIcons.Results, "Resultatene live", "Rett fra brikkelesingen i mål."),
            )
        } else {
            emptyList()
        },
        panelTitle = text("Kort", "Mine løp"),
        panel = {
            if (loggedIn) {
                ExampleLandingRows(listOf("Nattcup E1" to "I dag", "Kretsløp" to "Lørdag", "KM sprint" to "12. jan."))
            } else {
                AppButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Logg inn") }
            }
        },
        testEnvironment = toggle("Testmiljø", false),
        signedIn = loggedIn,
        links = if (toggle("Lenker", true)) {
            listOf(
                WebLandingLink("App Store", {}, PlatformLogo.AppStore.vector),
                WebLandingLink("Google Play", {}, PlatformLogo.GooglePlay.vector),
            )
        } else {
            emptyList()
        },
        extra = if (backdrop) {
            null
        } else {
            {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text("Liste", "Alle løp i dag"), style = MaterialTheme.typography.titleLarge)
                    ExampleLandingRows(listOf("Tiomilacupen #12" to "OK Eken", "Nattcup i samarbeid" to "Gamleby OK", "SAIK nattcup E1" to "Sävedalens AIK"))
                }
            }
        },
        backdrop = if (backdrop) ({ padding -> ExampleLandingMap(padding) }) else null,
        aside = if (toggle("Under kortet", loggedIn && !backdrop)) {
            { ExampleUsageCard(26L * 1024 * 1024, 500L * 1024 * 1024, stopped = false, action = false) }
        } else {
            null
        },
    )
}

/** Tre deler av plassen, som kart, filer og papirkurv i OriGo Kart og OriGo Filer. */
@Composable
private fun ShowcaseScope.ExampleUsageCard(used: Long, limit: Long, stopped: Boolean, action: Boolean) = UsageCard(
    label = text("Etikett", "Lagring"),
    parts = listOf(
        UsagePart("Kart", used * 8 / 10),
        UsagePart("Filer", used * 12 / 100),
        UsagePart("Papirkurv", used - used * 8 / 10 - used * 12 / 100),
    ),
    limitBytes = limit,
    blocked = stopped,
    note = if (stopped) text("Merknad", "Nye opplastinger er stoppet.") else null,
    actionLabel = if (action && used * 10 >= limit * 9) text("Knappen", "Kjøp mer plass") else null,
    onClick = {},
)

/** Kartet bak, som de offentlige kartene i OriGo Kart: løypa midt i det som ikke ligger under noe. */
@Composable
private fun ExampleLandingMap(contentPadding: PaddingValues) {
    val state = remember { GeoMapState(ExampleCourse.first(), 14.0) }
    LaunchedEffect(contentPadding) { state.fit(GeoBounds.of(ExampleCourse)!!, padding = 32.dp) }
    GeoMap(
        state = state,
        markers = ExampleCourse.mapIndexed { i, point -> GeoMarker("post-$i", point) },
        lines = listOf(GeoLine(ExampleCourse, MaterialTheme.colorScheme.primary)),
        wheelZoom = false,
        contentPadding = contentPadding,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun ExampleLandingRows(rows: List<Pair<String, String>>) {
    Column {
        rows.forEachIndexed { index, (title, detail) ->
            SectionedListItem(isFirst = index == 0, isLast = index == rows.lastIndex) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(title, style = MaterialTheme.typography.bodyLarge)
                    Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun exampleFileMenu() = AppMenu(
    "Fil",
    listOf(
        listOf(MenuEntry("Åpne …", MenuShortcut(Key.O, "O", ctrl = true)) {}),
        listOf(MenuEntry("Nattløpet") {}, MenuEntry("Vårsprinten") {}),
        listOf(MenuEntry("Lukk", MenuShortcut(Key.W, "W", ctrl = true), enabled = false) {}, MenuEntry("Avslutt") {}),
    ),
)

@Composable
private fun exampleMenus(): List<AppMenu> = listOf(
    exampleFileMenu(),
    desktopViewMenu(null, {}, WebLanguages.all, WebLanguages.Bokmal, {}),
    desktopGoToMenu({}),
    desktopAccountMenu({}),
    desktopHelpMenu(listOf(MenuEntry("Hjelpesider") {}), {}),
)

@Composable
private fun ShowcaseScope.ExampleDesktopBar() {
    val status = text("Status", "Frakoblet")
    DesktopMenuBar(
        menus = exampleMenus(),
        onOpenAccount = {},
        status = if (status.isBlank()) null else ({ LabelBadge(status) }),
    )
}

@Composable
private fun ShowcaseScope.ExampleDesktopShell() = DesktopShell(menus = exampleMenus(), onOpenAccount = {}) {
    ExampleLandingContent(loggedIn = true, backdrop = false)
}

@Composable
private fun ShowcaseScope.ExampleHighlight() = FrontPageHighlight(
    label = text("Når", "I morgen"),
    title = text("Tittel", "Skogsprinten"),
    text = text("Tekst", "28. sep., 11:00"),
    actionLabel = text("Knappen", "Åpne løpet"),
    onAction = {},
)

@Composable
private fun ShowcaseScope.ExamplePrompt() = PromptCard(
    icon = OrigoIcons.Account,
    title = text("Tittel", "Hvem er du?"),
    text = text("Tekst", "Legg til deg selv, så kommer løpene dine hit."),
    actionLabel = text("Knappen", "Legg til deg selv").ifBlank { null },
    note = text("Under", "Er du ny, oppretter du bruker underveis.").ifBlank { null },
)

@Composable
private fun ExampleTiles(columns: Int) = ShortcutTiles(
    tiles = listOf(
        ShortcutTile(OrigoIcons.Settlement, "Fakturaer", {}, attention = "2 ubetalte"),
        ShortcutTile(OrigoIcons.Fees, "Betaling", {}),
        ShortcutTile(OrigoIcons.Event, "Kalender", {}),
        ShortcutTile(OrigoIcons.Results, "Resultater", {}),
        ShortcutTile(OrigoIcons.Club, "Klubbinfo", {}),
    ),
    columns = columns,
    onMore = {},
)

@Composable
private fun ShowcaseScope.ExampleFrontPage(columns: Int) = FrontPage(
    actions = { FrontPageAction(OrigoIcons.Account, "Profil", {}) },
    highlight = { ExampleHighlight() },
    side = {
        FormSection(header = "Sist åpnet") {
            FormValueRow("Nattløpet", "22. aug.")
            FormValueRow("Vårsprinten", "14. mai", divider = false)
        }
    },
) {
    Box(Modifier.padding(16.dp)) { ExampleTiles(columns) }
    FormSection(header = "Oktober") {
        FormValueRow("Tirsdagstrening", "1. okt.")
        FormValueRow("Tredagers", "11. okt.", divider = false)
    }
}
