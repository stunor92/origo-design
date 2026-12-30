package no.stunor.origo.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Ett valg i en [OptionSelector]. [label] er ferdig lokalisert tekst, [testTag] settes når en test
 * skal kunne peke på nettopp dette valget (tekst duger ikke som velger — den er språkavhengig).
 * [markerColor] tegner en liten farget prikk foran teksten, for valg som bærer en egen farge —
 * gaflingfargen på en løypevariant er den ene brukeren i dag.
 *
 * [icon] står foran teksten. [iconTint] fargelegger det når ikonet betyr noe i seg selv — en
 * løpsdags oppsettstatus er den ene brukeren i dag — og uten den arver ikonet tekstfargen som før.
 * [iconDescription] er det ikonet SIER: velgeren merger valget til ett skjermleser-stopp, så
 * beskrivelsen leses sammen med etiketten («Etapp 2, Mangler») i stedet for som et eget stopp.
 *
 * [enabled] = false viser valget nedtonet og lar det ikke velges. [SelectMenu] og den segmenterte
 * pillen leser den: et valg som mangler grunnlag skal synes, så arrangøren ser at det finnes og hvorfor
 * det ikke kan brukes («Publisering av løyper» i menyen, metoden plattformen ikke kan i «Utstyr»). En
 * fane som ikke kan velges, er en fane som ikke skal vises.
 *
 * [shortLabel] er en kortform den segmenterte pillen bytter til når de fulle etikettene ikke får plass
 * side om side — «E1» for «Etappe 1». Skjermleseren leser fortsatt [label]. Kortformen brukes bare når
 * alle valgene har en, og bare når den faktisk får plass; ellers ruller raden som før.
 *
 * [anchorLabel] er det [SelectMenu] viser for det valgte valget, når menyens etikett er for lang til å
 * stå i raden — «21–49» for «21–49 · 29 nummer». Menyen viser fortsatt [label].
 *
 * [group] samler valg som hører sammen under en liten overskrift — «Etappe 2» over postene og
 * vekslingen på den etappen. Bare fanestilene tegner den: overskriften står på en linje over fanene,
 * over gruppens første valg, og blir stående i kanten når raden ruller; en tynn strek skiller
 * gruppene, og skjermleseren leser gruppen foran hvert valg i den. Valgene i en gruppe må stå etter
 * hverandre.
 *
 * [supportingText] er en linje med mindre tekst under etiketten i [SelectMenu] — navnet på normen under
 * «Skogkart (2017)», eller at et valg er utgått. Ankeret viser den ikke, og fanestilene tegner den ikke.
 */
data class SelectorOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector? = null,
    val testTag: String? = null,
    val markerColor: Color? = null,
    val iconTint: Color? = null,
    val iconDescription: String? = null,
    val enabled: Boolean = true,
    val shortLabel: String? = null,
    val anchorLabel: String? = null,
    val group: String? = null,
    val supportingText: String? = null,
    /** Tegnes foran etiketten i [SelectMenu] i stedet for [icon], som logoen til en klubb. */
    val leading: (@Composable () -> Unit)? = null,
    /** Tegnes foran [supportingText] i [SelectMenu], som et flagg. */
    val supportingLeading: (@Composable () -> Unit)? = null,
) {
    @Deprecated("Har fått leading og supportingLeading.", level = DeprecationLevel.HIDDEN)
    constructor(
        value: T,
        label: String,
        icon: ImageVector? = null,
        testTag: String? = null,
        markerColor: Color? = null,
        iconTint: Color? = null,
        iconDescription: String? = null,
        enabled: Boolean = true,
        shortLabel: String? = null,
        anchorLabel: String? = null,
        group: String? = null,
        supportingText: String? = null,
    ) : this(value, label, icon, testTag, markerColor, iconTint, iconDescription, enabled, shortLabel, anchorLabel, group, supportingText, null, null)

    @Deprecated("Har fått leading og supportingLeading.", level = DeprecationLevel.HIDDEN)
    fun copy(
        value: T = this.value,
        label: String = this.label,
        icon: ImageVector? = this.icon,
        testTag: String? = this.testTag,
        markerColor: Color? = this.markerColor,
        iconTint: Color? = this.iconTint,
        iconDescription: String? = this.iconDescription,
        enabled: Boolean = this.enabled,
        shortLabel: String? = this.shortLabel,
        anchorLabel: String? = this.anchorLabel,
        group: String? = this.group,
        supportingText: String? = this.supportingText,
    ): SelectorOption<T> =
        SelectorOption(value, label, icon, testTag, markerColor, iconTint, iconDescription, enabled, shortLabel, anchorLabel, group, supportingText, leading, supportingLeading)
}

/**
 * En handling helt til høyre i faneraden — typisk «legg til enda et valg». Den er ikke et valg:
 * den bytter ikke visning, og den blir aldri markert som valgt.
 */
data class SelectorAction(
    val icon: ImageVector,
    val contentDescription: String,
    val onClick: () -> Unit,
    val testTag: String? = null,
)

/** Utseendet en [OptionSelector] får. */
enum class OptionSelectorStyle {
    /**
     * Segmenterte knapper i en avrundet pille. Pillen bytter det skjermen under viser: løpsdagen,
     * en visning, en modus øverst i et skjema eller hvordan en enhet er koblet til. En skjerm har
     * høyst én dagpille, og et valg arrangøren SETTER hører hjemme i en nedtrekksmeny ([SelectMenu])
     * eller en bryter i stedet (se AGENTS.md). Segmentene deler bredden likt så lenge alle får
     * plass, og raden ruller først når de ikke gjør det.
     */
    Segmented,

    /**
     * Faner for valg som kommer fra data, der antallet og lengden varierer: de deler bredden likt
     * så lenge alle får plass, og raden begynner å rulle først når de ikke gjør det.
     */
    Tabs,

    /**
     * En rullende rad med brikker for valg som kommer fra data og bytter det en del av en liste viser —
     * postvelgeren og stafettvelgeren i livesenteret, etappene i en stafetts resultatliste. Raden kan
     * gjentas for hver klasse på samme skjerm, så den låner ikke dagvelgerens pille, og den har plass
     * til mange valg: den ruller, og det valgte valget rulles fram når det ligger utenfor. Det valgte
     * fylles med temaets oransje. Med [SelectorOption.group] står gruppen som en liten overskrift over
     * sin første brikke, og blir stående i kanten mens gruppen er i syne; det er litt ekstra luft
     * mellom gruppene. Raden tegner ikke [SelectorAction].
     */
    Chips,
}

/**
 * Én velger for «hvilken av disse visningene ser jeg på nå» — registreringsmodus, løpsdager,
 * løypevarianter. Alle valgene bytter innholdet under velgeren, unntatt [action], som er en handling og
 * aldri blir valgt. Velgeren rendrer ingenting ved ett enkelt valg eller når [selected] ikke er blant
 * [options], med mindre det finnes en [action] — da må raden fram, ellers forsvinner den eneste veien
 * til å legge til flere valg. [action] tegnes bare av fanestilene; de andre stilene overser den.
 *
 * Med [compactWhenCramped] viser en segmentert rad som ikke får plass, ikoner i stedet for å rulle: de
 * ikke-valgte segmentene viser bare ikonet sitt (etiketten blir skjermlesertekst) og det valgte bare
 * etiketten. Det valgte segmentet får bredden navnet trenger, og ikonene deler resten. Raden ruller
 * først når ikke engang det får plass. For modus- og fanevelgere der hvert valg har et ikon — et
 * avkuttet siste segment på en telefon skjulte en hel modus.
 */
@Composable
fun <T> OptionSelector(
    options: List<SelectorOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    style: OptionSelectorStyle = OptionSelectorStyle.Segmented,
    hideWhenSingle: Boolean = true,
    action: SelectorAction? = null,
    compactWhenCramped: Boolean = false,
    /**
     * Materials hake på det valgte segmentet, når valget ikke har et eget ikon. Slås av der ikonet
     * betyr noe annet enn «valgt» — etappefanene i «Nytt lag» haker av etapper som har en løper, og der
     * ville haken på en tom, valgt etappe sagt det motsatte av det den står for.
     */
    selectedCheckmark: Boolean = true,
) {
    val hasAction = action != null && style.drawsAction
    if (!hasAction) {
        if (options.isEmpty()) return
        if (hideWhenSingle && options.size < 2) return
        if (options.none { it.value == selected }) return
    }
    val selectedIndex = options.indexOfFirst { it.value == selected }.coerceAtLeast(0)

    when (style) {
        OptionSelectorStyle.Segmented ->
            SegmentedOptions(options, selectedIndex, onSelect, modifier, compactWhenCramped, selectedCheckmark)
        OptionSelectorStyle.Tabs ->
            TabOptions(options, selectedIndex, onSelect, modifier, action)
        OptionSelectorStyle.Chips ->
            ChipOptions(options, selectedIndex, onSelect, modifier)
    }
}

/** Bare fanene tegner [SelectorAction]. */
private val OptionSelectorStyle.drawsAction: Boolean
    get() = this == OptionSelectorStyle.Tabs

@Composable
private fun <T> SegmentedOptions(
    options: List<SelectorOption<T>>,
    selectedIndex: Int,
    onSelect: (T) -> Unit,
    modifier: Modifier,
    compactWhenCramped: Boolean = false,
    selectedCheckmark: Boolean = true,
) {
    // [compact] er breddene når raden bare viser ikoner for de ikke-valgte, ellers null.
    val segments: @Composable (Modifier, CompactSegments?, Boolean) -> Unit = { rowModifier, compact, short ->
        SingleChoiceSegmentedButtonRow(modifier = rowModifier) {
            options.forEachIndexed { index, option ->
                val vector = option.icon
                val isSelected = index == selectedIndex
                SegmentedButton(
                    selected = isSelected,
                    onClick = { onSelect(option.value) },
                    enabled = option.enabled,
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    icon = {
                        when {
                            // Kompakt: ikonet står i innholdet (under), ikke her — Material tegner
                            // ikke ikonsloten når segmentet ikke har noen etikett ved siden av.
                            compact != null -> Unit
                            // Uten eget ikon beholder vi Material sin hake for det valgte segmentet.
                            vector == null -> if (selectedCheckmark) SegmentedButtonDefaults.Icon(active = isSelected)
                            else -> Icon(
                                imageVector = vector,
                                contentDescription = option.iconDescription,
                                tint = option.iconTint ?: LocalContentColor.current,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    modifier = (option.testTag?.let { Modifier.testTag(it) } ?: Modifier)
                        // Vekten her går foran den like vekten Material gir hvert segment.
                        .then(if (compact != null) Modifier.weight(compact.widthOf(isSelected).value) else Modifier),
                ) {
                    // Kompakt: det valgte segmentet bærer navnet, de andre bare ikonet, med navnet
                    // som skjermlesertekst.
                    if (compact != null && !isSelected && vector != null) {
                        Icon(
                            imageVector = vector,
                            contentDescription = option.label,
                            tint = option.iconTint ?: LocalContentColor.current,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        OptionLabel(option, short = short)
                    }
                }
            }
        }
    }
    // Løpsdagene i et ukesløp får ikke plass side om side på en telefon, så raden må måle seg selv
    // slik fanene gjør: får alle segmentene plass, deler de bredden likt, ellers ruller pillen.
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widest = widestLabelWidth(options, MaterialTheme.typography.labelLarge)
        val fits = !constraints.hasBoundedWidth ||
            optionsFitInRow(widest, options.size, SegmentChrome, maxWidth)
        val hasShort = options.all { it.shortLabel != null }
        val widestShort = if (hasShort) {
            widestLabelWidth(options, MaterialTheme.typography.labelLarge, short = true)
        } else {
            0.dp
        }
        val shortFits = hasShort && optionsFitInRow(widestShort, options.size, SegmentChrome, maxWidth)
        val canCompact = compactWhenCramped && options.all { it.icon != null }
        if (fits) {
            segments(Modifier.fillMaxWidth(), null, false)
        } else if (shortFits) {
            segments(Modifier.fillMaxWidth(), null, true)
        } else if (canCompact) {
            val compact = compactSegments(
                selectedLabel = widestLabelWidth(listOf(options[selectedIndex]), MaterialTheme.typography.labelLarge),
                widestLabel = widest,
                optionCount = options.size,
                available = maxWidth,
            )
            if (compact.rowWidth <= maxWidth) {
                segments(Modifier.fillMaxWidth(), compact, false)
            } else {
                val scrollState = rememberScrollState()
                val density = LocalDensity.current
                val viewportWidth = maxWidth
                LaunchedEffect(selectedIndex, compact, viewportWidth) {
                    val target = with(density) {
                        (compact.icon * selectedIndex - (viewportWidth - compact.selected) / 2).roundToPx()
                    }
                    scrollState.animateScrollTo(target.coerceAtLeast(0))
                }
                Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
                    segments(Modifier.width(compact.rowWidth), compact, false)
                }
            }
        } else {
            val rowWidth = rowWidthForOptions(widest, options.size, SegmentChrome)
            val segmentWidth = rowWidth / options.size
            val viewportWidth = maxWidth
            val scrollState = rememberScrollState()
            val density = LocalDensity.current
            // Det valgte segmentet kan ligge langt ute i raden, og en pille som starter på løpsdag
            // 1 ser ut som om den viser løpsdag 1. Rull det fram, slik en rullende fanerad gjør.
            LaunchedEffect(selectedIndex, segmentWidth, viewportWidth) {
                val target = with(density) {
                    (segmentWidth * selectedIndex - (viewportWidth - segmentWidth) / 2).roundToPx()
                }
                scrollState.animateScrollTo(target.coerceAtLeast(0))
            }
            Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
                segments(Modifier.width(rowWidth), null, false)
            }
        }
    }
}

@Composable
private fun <T> TabOptions(
    options: List<SelectorOption<T>>,
    selectedIndex: Int,
    onSelect: (T) -> Unit,
    modifier: Modifier,
    action: SelectorAction?,
) {
    val grouped = options.any { it.group != null }
    val separatorColor = MaterialTheme.colorScheme.outlineVariant
    // Hvor hver fane begynner i raden (urullet), så gruppeoverskriftene kan stå over sin gruppe.
    val tabLefts = remember { mutableStateMapOf<Int, Int>() }
    val tabs: @Composable () -> Unit = {
        options.forEachIndexed { index, option ->
            val startsGroup = grouped && option.group != options.getOrNull(index - 1)?.group
            val iconSlot: (@Composable () -> Unit)? = option.icon?.let { vector ->
                {
                    Icon(
                        imageVector = vector,
                        contentDescription = option.iconDescription,
                        tint = option.iconTint ?: LocalContentColor.current,
                    )
                }
            }
            Tab(
                selected = index == selectedIndex,
                onClick = { onSelect(option.value) },
                text = { OptionLabel(option, group = option.group) },
                icon = iconSlot,
                modifier = (option.testTag?.let { Modifier.testTag(it) } ?: Modifier)
                    .then(if (startsGroup && index > 0) Modifier.groupSeparator(separatorColor) else Modifier)
                    .then(if (grouped) Modifier.onPlaced { tabLefts[index] = it.positionInParent().x.roundToInt() } else Modifier),
            )
        }
        if (action != null) {
            Tab(
                selected = false,
                onClick = action.onClick,
                text = {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.contentDescription,
                    )
                },
                modifier = action.testTag?.let { Modifier.testTag(it) } ?: Modifier,
            )
        }
    }
    val withHeadings: @Composable (scroll: () -> Int, row: @Composable () -> Unit) -> Unit = { scroll, row ->
        if (grouped) {
            Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                GroupHeadings(options, tabLefts, scroll, inset = GroupHeadingInset)
                row()
            }
        } else {
            row()
        }
    }
    // Antallet løpsdager og løypevarianter kommer fra data, så raden må måle seg selv: får alle
    // fanene plass, deler de bredden likt slik en fast rad gjør, ellers ruller den.
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widestTab = widestLabelWidth(options, MaterialTheme.typography.titleSmall)
        // En rad med handling er ment å vokse, og skal ikke sprette mellom fast og rullende for
        // hvert valg som legges til — den ruller fra første stund.
        val fits = action == null &&
            constraints.hasBoundedWidth &&
            optionsFitInRow(widestTab, options.size, TabChrome, maxWidth)
        if (fits) {
            withHeadings({ 0 }) {
                PrimaryTabRow(
                    selectedTabIndex = selectedIndex,
                    modifier = Modifier.fillMaxWidth(),
                    tabs = tabs,
                )
            }
        } else {
            val scrollState = rememberScrollState()
            withHeadings({ scrollState.value }) {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedIndex,
                    modifier = Modifier
                        .fillMaxWidth()
                        .scrollEdgeFade(scrollState, MaterialTheme.colorScheme.surface),
                    scrollState = scrollState,
                    // Material sin standard rykker den første fanen 52 dp inn fra kanten. Vi bruker
                    // heller plassen på faner, og lar raden begynne der alt annet på skjermen gjør.
                    edgePadding = 0.dp,
                    tabs = tabs,
                )
            }
        }
    }
}

@Composable
private fun <T> ChipOptions(
    options: List<SelectorOption<T>>,
    selectedIndex: Int,
    onSelect: (T) -> Unit,
    modifier: Modifier,
) {
    val grouped = options.any { it.group != null }
    // Hvor hver brikke begynner og hvor bred den er i den urullede raden: overskriftene står over
    // sin gruppe, og det valgte valget rulles fram.
    val chipLefts = remember { mutableStateMapOf<Int, Int>() }
    val chipWidths = remember { mutableStateMapOf<Int, Int>() }
    val scrollState = rememberScrollState()
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val viewport = constraints.maxWidth
        val bounded = constraints.hasBoundedWidth
        val selectedLeft = chipLefts[selectedIndex]
        val selectedWidth = chipWidths[selectedIndex]
        var scrolledOnce by remember { mutableStateOf(false) }
        // Det valgte valget kan ligge langt ute i raden — «Mål» på siste etappe. Ligger det utenfor,
        // rulles det fram til midten; ligger det synlig, står raden stille, så et trykk ikke flytter den.
        LaunchedEffect(selectedIndex, selectedLeft, selectedWidth, viewport) {
            if (selectedLeft == null || selectedWidth == null || !bounded) return@LaunchedEffect
            val target = chipScrollTarget(selectedLeft, selectedWidth, viewport, scrollState.value, scrollState.maxValue)
            if (target != null) {
                if (scrolledOnce) scrollState.animateScrollTo(target) else scrollState.scrollTo(target)
            }
            scrolledOnce = true
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (grouped) {
                GroupHeadings(
                    options = options,
                    tabLefts = chipLefts,
                    scroll = { scrollState.value },
                    inset = ChipGroupHeadingInset,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                options.forEachIndexed { index, option ->
                    if (index > 0) {
                        val startsGroup = grouped && option.group != options[index - 1].group
                        Spacer(Modifier.width(if (startsGroup) ChipGroupGap else ChipGap))
                    }
                    OptionChip(
                        option = option,
                        selected = index == selectedIndex,
                        onClick = { onSelect(option.value) },
                        modifier = Modifier.onPlaced {
                            chipLefts[index] = it.positionInParent().x.roundToInt()
                            chipWidths[index] = it.size.width
                        },
                    )
                }
            }
        }
    }
}

/** Én brikke: det valgte valget fylt med temaets oransje, de andre på kortflaten med en tynn kant. */
@Composable
private fun <T> OptionChip(
    option: SelectorOption<T>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { OptionLabel(option, group = option.group) },
        leadingIcon = option.icon?.let { vector ->
            {
                Icon(
                    imageVector = vector,
                    contentDescription = option.iconDescription,
                    tint = option.iconTint ?: LocalContentColor.current,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            }
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surface,
            labelColor = colors.onSurface,
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
            selectedLeadingIconColor = colors.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.outlineVariant,
            selectedBorderWidth = 0.dp,
        ),
        modifier = (option.testTag?.let { Modifier.testTag(it) } ?: Modifier).then(modifier),
    )
}

/**
 * Hvor brikkeraden skal rulles for å vise brikken som begynner ved [left] og er [width] bred, når
 * [viewport] er synlig og raden står rullet [scroll] (høyst [maxScroll]): `null` når brikken
 * allerede er synlig i sin helhet, ellers så brikken står midt i raden. Skilt ut for å kunne testes
 * uten et skjermbilde.
 */
internal fun chipScrollTarget(left: Int, width: Int, viewport: Int, scroll: Int, maxScroll: Int): Int? {
    if (left >= scroll && left + width <= scroll + viewport) return null
    return (left + width / 2 - viewport / 2).coerceIn(0, maxOf(maxScroll, 0))
}

/** Luften mellom to brikker i samme gruppe. */
private val ChipGap = 8.dp

/** Luften mellom to grupper av brikker — litt mer enn mellom brikkene, så gruppene skiller seg. */
private val ChipGroupGap = 20.dp

/** Gruppeoverskriften står litt inn fra brikkens kant. */
private val ChipGroupHeadingInset = 4.dp

/**
 * Overskriftene over gruppene i en fanerad, på en egen linje over fanene. Hver står over den første
 * fanen i sin gruppe og følger raden når den ruller, men blir stående i venstre kant så lenge noe av
 * gruppen er synlig — til neste gruppes overskrift skyver den ut. Da vet man alltid hvilken gruppe
 * fanene lengst til venstre hører til, også når den valgte fanen er rullet langt ut i raden.
 *
 * [tabLefts] er der hver fane begynner i den urullede raden, og [scroll] hvor langt raden er rullet;
 * [inset] er luften mellom fanens venstre kant og overskriften. Brikkeraden ([ChipOptions]) bruker den samme.
 * begge leses først når overskriftene plasseres, så en rulling flytter dem uten å tegne alt på nytt.
 * Skjermleseren får gruppen på hver fane i stedet ([OptionLabel]), så overskriftene er bare for øyet.
 */
@Composable
private fun <T> GroupHeadings(
    options: List<SelectorOption<T>>,
    tabLefts: Map<Int, Int>,
    scroll: () -> Int,
    inset: Dp,
    modifier: Modifier = Modifier.padding(top = 6.dp),
) {
    val starts = options.indices.filter { index ->
        options[index].group != null && options[index].group != options.getOrNull(index - 1)?.group
    }
    val insetPx = with(LocalDensity.current) { inset.roundToPx() }
    Layout(
        content = {
            starts.forEach { index ->
                val option = options[index]
                val tag = option.testTag?.let(::selectorGroupHeadingTag)
                Text(
                    text = option.group.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.clearAndSetSemantics { tag?.let { testTag = it } },
                )
            }
        },
        modifier = Modifier.fillMaxWidth().clipToBounds().then(modifier),
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val height = placeables.maxOfOrNull { it.height } ?: 0
        layout(constraints.maxWidth, height) {
            val scrolled = scroll()
            placeables.forEachIndexed { i, placeable ->
                val left = tabLefts[starts[i]] ?: return@forEachIndexed
                var x = maxOf(left - scrolled, 0) + insetPx
                starts.getOrNull(i + 1)?.let { tabLefts[it] }?.let { next ->
                    x = minOf(x, next - scrolled - placeable.width - insetPx)
                }
                placeable.place(x, 0)
            }
        }
    }
}

/** Luften mellom gruppestreken og overskriften. */
private val GroupHeadingInset = 12.dp

/** Bredden fargemerket legger til foran teksten. */
private val TabMarkerWidth = 16.dp

/** Alt Material tegner rundt teksten i én fane: vannrett luft på begge sider. */
private val TabChrome = 32.dp

/**
 * Alt Material tegner rundt teksten i ett segment: vannrett luft på begge sider, pluss plassen
 * ikonet tar — haken det valgte segmentet får når valget ikke har sitt eget ikon. Anslag, og bare
 * brukt til å avgjøre om raden får plass.
 */
private val SegmentChrome = 50.dp

/** Det Material tegner rundt etiketten i et segment uten ikon: vannrett luft, med litt å gå på. */
private val CompactLabelChrome = 32.dp

/** Det smaleste et segment med bare ikon blir: en trykkflate. */
private val CompactIconWidth = 48.dp

/** Breddene i en kompakt pille: [selected] for segmentet med navnet, [icon] for hvert av de andre. */
internal data class CompactSegments(val selected: Dp, val icon: Dp, val rowWidth: Dp) {
    fun widthOf(isSelected: Boolean): Dp = if (isSelected) selected else icon
}

/**
 * Fordeler [available] i en kompakt pille. Får navnene plass i en lik andel, er segmentene like brede.
 * Ellers får det valgte plass til det bredeste navnet ([widestLabel]) så langt det går, så ikonene
 * ikke flytter seg mer enn nødvendig når valget byttes, og ikonene deler resten. Får ikke
 * [selectedLabel] plass ved siden av ikonene, blir raden bredere enn [available] og må rulle. Skilt ut
 * for å kunne testes uten et skjermbilde.
 */
internal fun compactSegments(selectedLabel: Dp, widestLabel: Dp, optionCount: Int, available: Dp): CompactSegments {
    val others = optionCount - 1
    val share = available / optionCount
    val beside = available - CompactIconWidth * others
    val needed = selectedLabel + CompactLabelChrome
    if (others == 0 || needed > beside) {
        return CompactSegments(needed, CompactIconWidth, needed + CompactIconWidth * others)
    }
    val selected = maxOf(share, minOf(widestLabel + CompactLabelChrome, beside))
    return CompactSegments(selected, (available - selected) / others, available)
}

/** Hvor bred uttoningen i hver kant av en rullende fanerad er. */
private val ScrollFadeWidth = 24.dp

/**
 * Bredden en rad trenger når alle valgene får like stor del av den: det bredeste valget avgjør for
 * alle. [chrome] er det velgeren tegner rundt teksten i hvert valg.
 */
internal fun rowWidthForOptions(widestLabel: Dp, optionCount: Int, chrome: Dp): Dp =
    (widestLabel + chrome) * optionCount

/**
 * Om en rad med like brede valg får plass på [available]. Skilt ut fra composablen for å kunne
 * testes uten et skjermbilde.
 */
internal fun optionsFitInRow(
    widestLabel: Dp,
    optionCount: Int,
    chrome: Dp,
    available: Dp,
): Boolean =
    optionCount > 0 && rowWidthForOptions(widestLabel, optionCount, chrome) <= available

/**
 * Om den segmenterte pillen får de fulle etikettene til [options] side om side på [available], målt
 * slik pillen selv måler. For den som vil vise noe mer når pillen går over til kortformene
 * ([SelectorOption.shortLabel]), som dagfanene i oppsettet, som da skriver hele dagnavnet under.
 */
@Composable
fun <T> segmentedLabelsFit(options: List<SelectorOption<T>>, available: Dp): Boolean =
    optionsFitInRow(widestLabelWidth(options, MaterialTheme.typography.labelLarge), options.size, SegmentChrome, available)

/** Bredden på den bredeste etiketten, målt på den typografien velgeren tegner den med. */
@Composable
private fun <T> widestLabelWidth(
    options: List<SelectorOption<T>>,
    textStyle: TextStyle,
    short: Boolean = false,
): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val labels = options.map { it.shownLabel(short) }
    val markers = options.count { it.markerColor != null }
    return remember(labels, markers, textStyle, density) {
        options.maxOfOrNull { option ->
            val text = with(density) { measurer.measure(option.shownLabel(short), textStyle).size.width.toDp() }
            text + if (option.markerColor != null) TabMarkerWidth else 0.dp
        } ?: 0.dp
    }
}

/** Den tynne streken foran det første valget i en gruppe, som skiller den fra gruppen før. */
private fun Modifier.groupSeparator(color: Color): Modifier = drawBehind {
    val inset = size.height * 0.2f
    drawLine(
        color = color,
        start = Offset(0f, inset),
        end = Offset(0f, size.height - inset),
        strokeWidth = 1.dp.toPx(),
    )
}

/**
 * Testtag på gruppeoverskriften over valget med testtaggen [optionTestTag] — det første i gruppen.
 * Nøklet på valget og ikke på overskriften, som er lokalisert tekst.
 */
fun selectorGroupHeadingTag(optionTestTag: String): String = "$optionTestTag-group-heading"

/**
 * Toner ut fanene i den kanten det ligger flere faner utenfor — ellers ser en rullende rad ut som
 * en rad som tilfeldigvis er avkuttet, og ingen leter etter fanene som mangler. Skillelinjen
 * nederst holdes utenfor, slik at den fortsatt går ubrutt fra kant til kant.
 */
private fun Modifier.scrollEdgeFade(state: ScrollState, color: Color): Modifier = drawWithContent {
    drawContent()
    val fade = ScrollFadeWidth.toPx()
    val height = size.height - DividerDefaults.Thickness.toPx()
    if (state.value > 0) {
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(color, Color.Transparent),
                startX = 0f,
                endX = fade,
            ),
            size = Size(fade, height),
        )
    }
    if (state.value < state.maxValue && state.maxValue != Int.MAX_VALUE) {
        val start = size.width - fade
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color),
                startX = start,
                endX = size.width,
            ),
            topLeft = Offset(start, 0f),
            size = Size(fade, height),
        )
    }
}

/** Etiketten som tegnes: kortformen når [short] og valget har en, ellers den fulle. */
private fun <T> SelectorOption<T>.shownLabel(short: Boolean): String =
    if (short) shortLabel ?: label else label

/**
 * Teksten, med et eventuelt fargemerke foran den. Står kortformen, får skjermleseren den fulle
 * etiketten — «E1» er ment for øyet, ikke for øret — og i en gruppe får den gruppen foran.
 */
@Composable
private fun <T> OptionLabel(option: SelectorOption<T>, short: Boolean = false, group: String? = null) {
    val text = option.shownLabel(short)
    val textModifier = when {
        // Samme etikett kan stå i flere grupper («Post 31» på to etapper): gruppen leses foran.
        group != null -> Modifier.semantics { contentDescription = "$group, ${option.label}" }
        text != option.label -> Modifier.semantics { contentDescription = option.label }
        else -> Modifier
    }
    val marker = option.markerColor
    if (marker == null) {
        Text(text, modifier = textModifier)
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(marker))
        Text(text, modifier = textModifier)
    }
}
