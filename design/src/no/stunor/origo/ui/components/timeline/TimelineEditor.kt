package no.stunor.origo.ui.components.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.zIndex
import no.stunor.origo.ui.components.TwoPaneMinWidth
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.errorRed
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.timeline_earlier
import origo.design.generated.resources.timeline_later

const val TIMELINE_EDITOR_TAG = "timeline-editor"
const val TIMELINE_EDITOR_EARLIER_TAG = "timeline-editor-earlier"
const val TIMELINE_EDITOR_LATER_TAG = "timeline-editor-later"

/** Navnet på den valgte blokka, nederst i [TimelineEditor]. */
const val TIMELINE_EDITOR_SELECTED_TAG = "timeline-editor-selected"
const val TIMELINE_EDITOR_NOTE_TAG = "timeline-editor-note"

/** Linja og tidsmerket som følger en blokk mens den dras. */
const val TIMELINE_EDITOR_GUIDE_TAG = "timeline-editor-guide"

/** Blokka slik [TimelineEditor] tegner den. */
fun timelineEditorBlockTag(blockId: String) = "timeline-editor-block-$blockId"

/** Hvilken vei tida går i [TimelineEditor]: bortover med banene under hverandre, eller nedover med banene som kolonner. */
enum class TimelineOrientation { Horizontal, Vertical }

/** Tida tegnes aldri tettere enn dette: 6 dp per minutt. */
private const val MinDpPerMinute = 6f
private val HorizontalRowHeight = 44.dp
private val HorizontalMinBlock = 44.dp
private val VerticalMinBlock = 32.dp
private val MinColumnWidth = 68.dp
private val RulerHeight = 28.dp
private val ColumnHeaderHeight = 36.dp
private val GutterWidth = 48.dp
private val LaneLabelColumn = 120.dp
private val LanePadding = 6.dp
private val BlockGap = 3.dp
private val HorizontalTickSpacing = 64.dp
private val VerticalTickSpacing = 48.dp

/** Tidslinja åpner litt før vinduet, så den første blokka ikke står helt i kanten. */
private const val LeadInSeconds = 300L

/** En blokk som dras: hvor langt den er dratt fra der den sto. */
@Immutable
private data class TimelineDrag(val id: String, val deltaSeconds: Double)

/**
 * Tidslinja der blokkene flyttes: dra en blokk, eller velg den og flytt den ett steg ([snapSeconds]) med knappene
 * nederst. Under [TwoPaneMinWidth] går tida nedover med banene som kolonner, som en kalenderdag; ellers går den
 * bortover med banene under hverandre. [orientation] overstyrer det. Den fyller plassen den får, og skal ha en
 * avgrenset høyde: et eget vindu på bred skjerm, hele skjermen på telefon.
 *
 * Komponenten eier ingen endringer. [onMove] sier hvor en blokk ble sluppet, og appen gir [data] tilbake med
 * blokka der, så den kan holde på flyttingene til brukeren bekrefter dem. [selectedId] er blokka knappene
 * flytter; [selectedNote] står under navnet dens («Kolliderer med D45»). En blokk kan ikke flyttes utenfor aksen
 * ([TimelineData.axisStartEpochSeconds]–[TimelineData.axisEndEpochSeconds]), og det som ligger utenfor vinduet,
 * er skravert. På berøringsskjerm dras den valgte blokka med en gang, og en annen etter et langt trykk, så
 * tidslinja kan rulles med fingeren på en blokk.
 */
@Composable
fun TimelineEditor(
    data: TimelineData,
    timeLabel: (Long) -> String,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    onMove: (id: String, startEpochSeconds: Long) -> Unit,
    modifier: Modifier = Modifier,
    orientation: TimelineOrientation? = null,
    snapSeconds: Long = 60,
    selectedNote: String? = null,
    legend: TimelineLegend? = null,
    zoneOffsetSeconds: Int = 0,
) {
    var drag by remember { mutableStateOf<TimelineDrag?>(null) }

    fun moved(block: TimelineBlock, deltaSeconds: Double): Long = timelineMovedStart(
        originStartEpochSeconds = block.startEpochSeconds,
        deltaSeconds = deltaSeconds,
        durationSeconds = block.endEpochSeconds - block.startEpochSeconds,
        snapSeconds = snapSeconds,
        axisStartEpochSeconds = data.axisStartEpochSeconds,
        axisEndEpochSeconds = data.axisEndEpochSeconds,
    )

    fun shownStart(block: TimelineBlock): Long =
        drag?.takeIf { it.id == block.id }?.let { moved(block, it.deltaSeconds) } ?: block.startEpochSeconds

    fun step(block: TimelineBlock, direction: Int) {
        val start = moved(block, direction * snapSeconds.toDouble())
        if (block.movable && start != block.startEpochSeconds) onMove(block.id, start)
    }

    val actions = EditorActions(
        shownStart = ::shownStart,
        onSelect = onSelect,
        onStep = ::step,
        onDragStart = { block ->
            onSelect(block.id)
            drag = TimelineDrag(block.id, 0.0)
        },
        onDragBy = { seconds -> drag = drag?.let { it.copy(deltaSeconds = it.deltaSeconds + seconds) } },
        onDragEnd = { commit ->
            val dropped = drag
            drag = null
            val block = dropped?.let { data.find(it.id)?.second }
            if (commit && dropped != null && block != null) {
                val start = moved(block, dropped.deltaSeconds)
                if (start != block.startEpochSeconds) onMove(block.id, start)
            }
        },
    )
    val view = EditorView(data, timeLabel, selectedId, drag?.id, zoneOffsetSeconds)

    BoxWithConstraints(modifier.fillMaxSize().testTag(TIMELINE_EDITOR_TAG)) {
        val vertical = (orientation ?: if (maxWidth < TwoPaneMinWidth) TimelineOrientation.Vertical else TimelineOrientation.Horizontal) ==
            TimelineOrientation.Vertical
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (vertical) VerticalTracks(view, actions) else HorizontalTracks(view, actions)
            }
            val selected = selectedId?.let(data::find)
            if (selected != null || legend != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    selected?.let { (lane, block) ->
                        SelectedBar(
                            lane = lane,
                            block = block,
                            time = timeLabel(shownStart(block)),
                            note = selectedNote,
                            canEarlier = moved(block, -snapSeconds.toDouble()) != block.startEpochSeconds,
                            canLater = moved(block, snapSeconds.toDouble()) != block.startEpochSeconds,
                            onStep = { step(block, it) },
                        )
                    }
                    legend?.let { TimelineLegendRow(it) }
                }
            }
        }
    }
}

/** Det banene tegner av: dataene, hva som er valgt og hva som dras. */
@Immutable
private data class EditorView(
    val data: TimelineData,
    val timeLabel: (Long) -> String,
    val selectedId: String?,
    val draggedId: String?,
    val zoneOffsetSeconds: Int,
) {
    val axis get() = TimelineSpan(data.axisStartEpochSeconds, data.axisEndEpochSeconds)
    val spanSeconds get() = (data.axisEndEpochSeconds - data.axisStartEpochSeconds).coerceAtLeast(1)
    val dragged get() = draggedId?.let { data.find(it)?.second }
}

private class EditorActions(
    val shownStart: (TimelineBlock) -> Long,
    val onSelect: (String?) -> Unit,
    val onStep: (TimelineBlock, Int) -> Unit,
    val onDragStart: (TimelineBlock) -> Unit,
    val onDragBy: (Double) -> Unit,
    val onDragEnd: (commit: Boolean) -> Unit,
)

/** Den valgte blokka med banen sin, og knappene som flytter den ett steg. */
@Composable
private fun SelectedBar(
    lane: TimelineLane,
    block: TimelineBlock,
    time: String,
    note: String?,
    canEarlier: Boolean,
    canLater: Boolean,
    onStep: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(
                block.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(TIMELINE_EDITOR_SELECTED_TAG),
            )
            if (lane.label.isNotBlank()) {
                Text(lane.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            note?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = errorRed(), modifier = Modifier.testTag(TIMELINE_EDITOR_NOTE_TAG))
            }
        }
        if (block.movable) {
            StepButton(OrigoIcons.Minus, stringResource(Res.string.timeline_earlier), canEarlier, TIMELINE_EDITOR_EARLIER_TAG) { onStep(-1) }
            Text(
                time,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.widthIn(min = 56.dp),
            )
            StepButton(OrigoIcons.Plus, stringResource(Res.string.timeline_later), canLater, TIMELINE_EDITOR_LATER_TAG) { onStep(1) }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, description: String, enabled: Boolean, tag: String, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp).testTag(tag)) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(22.dp))
    }
}

/** Tida bortover, banene under hverandre med navnet foran. */
@Composable
private fun HorizontalTracks(view: EditorView, actions: EditorActions) {
    val screen = LocalDensity.current
    val data = view.data
    val axis = view.axis
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = (maxWidth - LaneLabelColumn).coerceAtLeast(1.dp)
        val dpPerSecond = maxOf(viewport.value / view.spanSeconds, MinDpPerMinute / 60f)
        val trackWidth = (view.spanSeconds * dpPerSecond).dp
        val pxPerSecond = with(screen) { dpPerSecond.dp.toPx() }
        val scroll = rememberScrollState(
            initial = with(screen) {
                if (trackWidth <= viewport) 0
                else ((data.windowStartEpochSeconds - LeadInSeconds - data.axisStartEpochSeconds).coerceAtLeast(0) * dpPerSecond).dp.roundToPx()
            },
        )
        val minDuration = (HorizontalMinBlock.value / dpPerSecond).toLong()
        val rows = remember(data.lanes, minDuration) { data.lanes.map { timelineRows(it.blocks, minDuration) } }
        val laneHeights = rows.map { laneRows ->
            val count = (laneRows.maxOrNull() ?: 0) + 1
            HorizontalRowHeight * count + BlockGap * (count - 1) + LanePadding * 2
        }
        val ticks = timelineTicks(
            data.axisStartEpochSeconds,
            data.axisEndEpochSeconds,
            maxCount = (trackWidth / HorizontalTickSpacing).toInt().coerceAtLeast(2),
            offsetSeconds = view.zoneOffsetSeconds,
        )
        val grid = MaterialTheme.colorScheme.outlineVariant
        val guide = MaterialTheme.colorScheme.onSurface
        fun x(epochSeconds: Long): Dp = ((epochSeconds - data.axisStartEpochSeconds) * dpPerSecond).dp

        Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(Modifier.width(LaneLabelColumn)) {
                Spacer(Modifier.height(RulerHeight))
                data.lanes.forEachIndexed { index, lane ->
                    Row(
                        Modifier.height(laneHeights[index]).fillMaxWidth().padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            lane.label,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (lane.needsAttention()) LaneMark(lane.id)
                    }
                }
            }
            Box(Modifier.weight(1f).horizontalScroll(scroll)) {
                Column(Modifier.width(trackWidth)) {
                    Box(Modifier.height(RulerHeight).fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                        val muted = MaterialTheme.colorScheme.onSurfaceVariant
                        PlacedLabels(ticks.map { axis.at(it) }, trackWidth) {
                            ticks.forEach { Text(view.timeLabel(it), style = MaterialTheme.typography.labelSmall, color = muted, maxLines = 1) }
                        }
                    }
                    data.lanes.forEachIndexed { index, lane ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(laneHeights[index])
                                .drawBehind {
                                    ticks.forEach { tick ->
                                        val at = axis.at(tick) * size.width
                                        drawLine(grid, Offset(at, 0f), Offset(at, size.height), 1.dp.toPx())
                                    }
                                    drawLine(grid, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                                }
                                .testTag(timelineLaneTag(lane.id)),
                        ) {
                            Outside(Modifier.width(x(data.windowStartEpochSeconds)).fillMaxHeight())
                            Outside(Modifier.offset(x = x(data.windowEndEpochSeconds)).width(trackWidth - x(data.windowEndEpochSeconds)).fillMaxHeight())
                            lane.blocks.forEachIndexed { blockIndex, block ->
                                val start = actions.shownStart(block)
                                val width = ((block.endEpochSeconds - block.startEpochSeconds) * dpPerSecond).dp.coerceAtLeast(HorizontalMinBlock)
                                EditorBlock(
                                    block = block,
                                    view = view,
                                    actions = actions,
                                    vertical = false,
                                    immediateDrag = true,
                                    pxPerSecond = pxPerSecond,
                                    modifier = Modifier
                                        .offset(x = x(start), y = LanePadding + (HorizontalRowHeight + BlockGap) * rows[index][blockIndex])
                                        .size(width, HorizontalRowHeight),
                                )
                            }
                        }
                    }
                }
                view.dragged?.let { block ->
                    val start = actions.shownStart(block)
                    Box(
                        Modifier
                            .offset(x = x(start))
                            .width(1.dp)
                            .height(RulerHeight + laneHeights.fold(0.dp) { sum, height -> sum + height })
                            .background(guide)
                            .zIndex(2f),
                    )
                    GuideFlag(view.timeLabel(start), Modifier.offset(x = x(start) + 3.dp, y = 4.dp).zIndex(2f))
                }
            }
        }
    }
}

/** Tida nedover med klokka i en marg til venstre, banene som kolonner. Flere kolonner enn det er plass til, rulles sidelengs. */
@Composable
private fun VerticalTracks(view: EditorView, actions: EditorActions) {
    val screen = LocalDensity.current
    val data = view.data
    val axis = view.axis
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val laneCount = data.lanes.size.coerceAtLeast(1)
        val share = (maxWidth - GutterWidth) / laneCount
        val viewport = (maxHeight - ColumnHeaderHeight).coerceAtLeast(1.dp)
        val dpPerSecond = maxOf(viewport.value / view.spanSeconds, MinDpPerMinute / 60f)
        val trackHeight = (view.spanSeconds * dpPerSecond).dp
        val pxPerSecond = with(screen) { dpPerSecond.dp.toPx() }
        val vertical = rememberScrollState(
            initial = with(screen) {
                if (trackHeight <= viewport) 0
                else ((data.windowStartEpochSeconds - LeadInSeconds - data.axisStartEpochSeconds).coerceAtLeast(0) * dpPerSecond).dp.roundToPx()
            },
        )
        val minDuration = (VerticalMinBlock.value / dpPerSecond).toLong()
        val rows = remember(data.lanes, minDuration) { data.lanes.map { timelineRows(it.blocks, minDuration) } }
        // En bane der blokker står oppå hverandre, får en kolonne per rad, så navnene fortsatt kan leses.
        val columnWidths = rows.map { laneRows -> max(share, MinColumnWidth * ((laneRows.maxOrNull() ?: 0) + 1)) }
        val ticks = timelineTicks(
            data.axisStartEpochSeconds,
            data.axisEndEpochSeconds,
            maxCount = (trackHeight / VerticalTickSpacing).toInt().coerceAtLeast(2),
            offsetSeconds = view.zoneOffsetSeconds,
        )
        val grid = MaterialTheme.colorScheme.outlineVariant
        val guide = MaterialTheme.colorScheme.onSurface
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        fun y(epochSeconds: Long): Dp = ((epochSeconds - data.axisStartEpochSeconds) * dpPerSecond).dp
        val dragged = view.dragged

        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(GutterWidth).fillMaxHeight()) {
                Spacer(Modifier.height(ColumnHeaderHeight))
                Box(Modifier.weight(1f).verticalScroll(vertical)) {
                    Box(Modifier.height(trackHeight).fillMaxWidth()) {
                        ticks.forEach { tick ->
                            Text(
                                view.timeLabel(tick),
                                style = MaterialTheme.typography.labelSmall,
                                color = muted,
                                maxLines = 1,
                                modifier = Modifier.offset(x = 8.dp, y = y(tick) - 7.dp),
                            )
                        }
                        dragged?.let { block ->
                            val start = actions.shownStart(block)
                            GuideFlag(view.timeLabel(start), Modifier.offset(x = 2.dp, y = y(start) - 9.dp).zIndex(2f))
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState())) {
                Row(Modifier.height(ColumnHeaderHeight)) {
                    data.lanes.forEachIndexed { index, lane ->
                        Row(
                            Modifier.width(columnWidths[index]).fillMaxHeight().padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
                        ) {
                            Text(
                                lane.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (lane.needsAttention()) LaneMark(lane.id, Modifier.size(14.dp))
                        }
                    }
                }
                Box(Modifier.weight(1f).verticalScroll(vertical)) {
                    Row(Modifier.height(trackHeight)) {
                        data.lanes.forEachIndexed { index, lane ->
                            val rowCount = (rows[index].maxOrNull() ?: 0) + 1
                            val slot = (columnWidths[index] - BlockGap * 2) / rowCount
                            Box(
                                Modifier
                                    .width(columnWidths[index])
                                    .fillMaxHeight()
                                    .drawBehind {
                                        ticks.forEach { tick ->
                                            val at = axis.at(tick) * size.height
                                            drawLine(grid, Offset(0f, at), Offset(size.width, at), 1.dp.toPx())
                                        }
                                        drawLine(grid, Offset(0f, 0f), Offset(0f, size.height), 1.dp.toPx())
                                    }
                                    .testTag(timelineLaneTag(lane.id)),
                            ) {
                                Outside(Modifier.fillMaxWidth().height(y(data.windowStartEpochSeconds)))
                                Outside(Modifier.offset(y = y(data.windowEndEpochSeconds)).fillMaxWidth().height(trackHeight - y(data.windowEndEpochSeconds)))
                                lane.blocks.forEachIndexed { blockIndex, block ->
                                    val start = actions.shownStart(block)
                                    val height = ((block.endEpochSeconds - block.startEpochSeconds) * dpPerSecond).dp.coerceAtLeast(VerticalMinBlock)
                                    EditorBlock(
                                        block = block,
                                        view = view,
                                        actions = actions,
                                        vertical = true,
                                        immediateDrag = view.selectedId == block.id,
                                        pxPerSecond = pxPerSecond,
                                        modifier = Modifier
                                            .offset(x = BlockGap + slot * rows[index][blockIndex], y = y(start))
                                            .size((slot - if (rowCount > 1) 2.dp else 0.dp).coerceAtLeast(8.dp), height),
                                    )
                                }
                            }
                        }
                    }
                    dragged?.let { block ->
                        Box(
                            Modifier
                                .offset(y = y(actions.shownStart(block)))
                                .width(columnWidths.fold(0.dp) { sum, width -> sum + width })
                                .height(1.dp)
                                .background(guide)
                                .zIndex(2f),
                        )
                    }
                }
            }
        }
    }
}

/** Det som ligger utenfor vinduet på aksen: skravert. */
@Composable
private fun Outside(modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Box(modifier.background(scheme.surfaceVariant.copy(alpha = 0.5f)).hatched(scheme.outline.copy(alpha = 0.3f), spacing = 8.dp, stroke = 1.dp))
}

/** Tidsmerket som følger blokka som dras. */
@Composable
private fun GuideFlag(time: String, modifier: Modifier) {
    Text(
        time,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.inverseOnSurface,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.inverseSurface)
            .padding(horizontal = 4.dp, vertical = 1.dp)
            .testTag(TIMELINE_EDITOR_GUIDE_TAG),
    )
}

/**
 * En blokk som kan velges og dras. [modifier] setter plassen og størrelsen. Med [immediateDrag] dras den med en
 * gang pekeren har flyttet seg; ellers etter et langt trykk.
 */
@Composable
private fun EditorBlock(
    block: TimelineBlock,
    view: EditorView,
    actions: EditorActions,
    vertical: Boolean,
    immediateDrag: Boolean,
    pxPerSecond: Float,
    modifier: Modifier,
) {
    val selected = view.selectedId == block.id
    val lifted = view.draggedId == block.id
    val colors = labelledBlockColors(block)
    val shape = RoundedCornerShape(6.dp)
    val filled = filledFraction(block)
    val start = actions.shownStart(block)
    val spoken = block.spoken(view.timeLabel)
    val earlier = stringResource(Res.string.timeline_earlier)
    val later = stringResource(Res.string.timeline_later)
    val currentActions by rememberUpdatedState(actions)
    val currentBlock by rememberUpdatedState(block)
    val currentImmediate by rememberUpdatedState(immediateDrag)
    val currentScale by rememberUpdatedState(pxPerSecond)
    val outline = when {
        // Nøytral: merkefargen er blokkas egen, og rødt betyr at noe må ses på.
        selected -> MaterialTheme.colorScheme.onSurface
        block.tone == TimelineTone.Attention -> errorRed()
        else -> null
    }
    Box(
        modifier
            .zIndex(if (lifted) 1f else 0f)
            .then(if (lifted) Modifier.shadow(6.dp, shape) else Modifier)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .background(colors.tail)
            .then(outline?.let { Modifier.border(if (selected) 2.dp else 1.dp, it, shape) } ?: Modifier)
            .testTag(timelineEditorBlockTag(block.id))
            .clickable { actions.onSelect(block.id) }
            .pointerInput(block.id, block.movable, vertical) {
                if (!block.movable) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val begin = if (currentImmediate) {
                        awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    } else {
                        awaitLongPressOrCancellation(down.id)
                    }
                    if (begin != null) {
                        currentActions.onDragStart(currentBlock)
                        val dropped = drag(begin.id) { change ->
                            val moved = change.positionChange()
                            currentActions.onDragBy(((if (vertical) moved.y else moved.x) / currentScale).toDouble())
                            change.consume()
                        }
                        currentActions.onDragEnd(dropped)
                    }
                }
            }
            .semantics {
                contentDescription = spoken
                this.selected = selected
                if (block.movable) {
                    customActions = listOf(
                        CustomAccessibilityAction(earlier) {
                            currentActions.onStep(currentBlock, -1)
                            true
                        },
                        CustomAccessibilityAction(later) {
                            currentActions.onStep(currentBlock, 1)
                            true
                        },
                    )
                }
            },
    ) {
        Box(
            (if (vertical) Modifier.fillMaxWidth().fillMaxHeight(filled) else Modifier.fillMaxHeight().fillMaxWidth(filled))
                .background(colors.fill)
                .then(colors.hatch?.let { Modifier.hatched(it) } ?: Modifier),
        )
        Column(
            Modifier.padding(horizontal = 6.dp, vertical = 2.dp).fillMaxHeight().clearAndSetSemantics {},
            verticalArrangement = if (vertical) Arrangement.Top else Arrangement.Center,
        ) {
            BlockText(block.label, MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), colors.content)
            BlockText(view.timeLabel(start), MaterialTheme.typography.labelSmall, colors.content.copy(alpha = 0.8f))
        }
    }
}
