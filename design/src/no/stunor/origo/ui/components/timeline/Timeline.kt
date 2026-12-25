package no.stunor.origo.ui.components.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.errorRed
import no.stunor.origo.ui.theme.primaryColor

const val TIMELINE_TAG = "timeline"
const val TIMELINE_NOW_TAG = "timeline-now"
const val TIMELINE_LEGEND_TAG = "timeline-legend"

fun timelineLaneTag(laneId: String) = "timeline-lane-$laneId"

/** Blokka slik [Timeline] tegner den. */
fun timelineBlockTag(blockId: String) = "timeline-block-$blockId"

/** Linja med navn og tider under en bane, når navnene ikke får plass i blokkene. */
fun timelineLaneTextTag(laneId: String) = "timeline-lane-text-$laneId"

/** Merket ved en bane der noe må ses på. */
fun timelineLaneMarkTag(laneId: String) = "timeline-lane-mark-$laneId"

/** Navnet under en uthevet blokk i den kompakte tidslinja. */
fun timelineCaptionTag(blockId: String) = "timeline-caption-$blockId"

/** Hvor mye plass tidslinja tar: [Full] med navn og tider, [Compact] som tynne striper til en oversikt. */
enum class TimelineDensity { Full, Compact }

private val LabelledRowHeight = 40.dp
private val BarHeight = 10.dp
private val CompactBarHeight = 8.dp
private val RowGap = 3.dp
private val LaneGap = 10.dp
private val MinBlockWidth = 3.dp
private val BlockPadding = 6.dp
private val TickSpacing = 64.dp
private val MarkSize = 16.dp
private val MaxLaneLabelWidth = 120.dp

/**
 * En tidslinje i lesemodus: én bane per [TimelineLane], med blokkene der de står i vinduet. Hele vinduet får
 * plass i bredden, så ingenting rulles sidelengs og ingenting kan dras; [TimelineEditor] er der blokkene flyttes.
 *
 * Får alle navnene plass i blokkene sine, står de der, med tida under. Ellers er banene tynne striper, og navn og
 * tid står som tekst under hver bane, i startrekkefølge, så et navn aldri kuttes. En blokk som må ses på
 * ([TimelineTone.Attention]) er rød og skravert, og banen får et merke: fargen alene sier det ikke.
 *
 * [TimelineDensity.Compact] er striper uten navn, med vinduets første og siste tid under, til en oversikt. En
 * [TimelineEmphasis.Highlighted] blokk får navnet sitt under stripa der. [timeLabel] gir klokkeslettet for et
 * tidspunkt i brukerens tidssone, og [zoneOffsetSeconds] er sonens avstand til UTC, for hvor klokkemerkene står.
 * [nowLabel] står ved «nå»-merket når [TimelineData.nowEpochSeconds] er i vinduet.
 */
@Composable
fun Timeline(
    data: TimelineData,
    timeLabel: (Long) -> String,
    modifier: Modifier = Modifier,
    density: TimelineDensity = TimelineDensity.Full,
    legend: TimelineLegend? = null,
    nowLabel: String? = null,
    zoneOffsetSeconds: Int = 0,
) {
    val span = TimelineSpan(data.spanStartEpochSeconds(), data.spanEndEpochSeconds())
    val measurer = rememberTextMeasurer()
    val screen = LocalDensity.current
    val laneStyle = MaterialTheme.typography.labelLarge
    val blockStyle = MaterialTheme.typography.labelMedium
    BoxWithConstraints(modifier.fillMaxWidth().testTag(TIMELINE_TAG)) {
        val width = maxWidth
        val laneLabelWidth = remember(data.lanes, laneStyle, screen) {
            val widest = data.lanes.maxOfOrNull { measurer.measure(it.label, laneStyle, maxLines = 1).size.width } ?: 0
            with(screen) { widest.toDp() }.coerceAtMost(MaxLaneLabelWidth)
        }
        Column(verticalArrangement = Arrangement.spacedBy(LaneGap)) {
            if (density == TimelineDensity.Compact) {
                val laneColumn = if (laneLabelWidth > 0.dp) laneLabelWidth + 12.dp else 0.dp
                CompactLanes(data, span, laneColumn, (width - laneColumn).coerceAtLeast(0.dp), timeLabel, nowLabel)
            } else {
                val laneColumn = laneLabelWidth + MarkSize + 16.dp
                val trackWidth = (width - laneColumn).coerceAtLeast(0.dp)
                val inside = remember(data, trackWidth, blockStyle, screen) {
                    trackWidth > 0.dp && data.lanes.all { lane ->
                        lane.blocks.all { block ->
                            val label = with(screen) { measurer.measure(block.label, blockStyle, maxLines = 1).size.width.toDp() }
                            label + BlockPadding * 2 <= trackWidth * span.width(block.startEpochSeconds, block.endEpochSeconds)
                        }
                    }
                }
                if (inside) {
                    LabelledLanes(data, span, laneColumn, trackWidth, timeLabel, nowLabel, zoneOffsetSeconds)
                } else {
                    TextLanes(data, span, width, timeLabel, nowLabel, zoneOffsetSeconds)
                }
            }
            legend?.let { TimelineLegendRow(it) }
        }
    }
}

/** Tidsrommet en tidslinje viser, og hvor i det et tidspunkt står. */
@Immutable
internal data class TimelineSpan(val start: Long, val end: Long) {
    fun at(epochSeconds: Long): Float = timelineFraction(epochSeconds, start, end)
    fun width(from: Long, to: Long): Float = (at(to) - at(from)).coerceAtLeast(0f)
    operator fun contains(epochSeconds: Long) = epochSeconds in start..end
}

/** Banene med navnet foran og navn og tid i blokkene: bred skjerm. */
@Composable
private fun LabelledLanes(
    data: TimelineData,
    span: TimelineSpan,
    laneColumn: Dp,
    trackWidth: Dp,
    timeLabel: (Long) -> String,
    nowLabel: String?,
    zoneOffsetSeconds: Int,
) {
    val ticks = ticks(span, trackWidth, zoneOffsetSeconds)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Spacer(Modifier.width(laneColumn))
            TickLabels(ticks, span, trackWidth, timeLabel)
        }
        data.lanes.forEach { lane ->
            Row(Modifier.testTag(timelineLaneTag(lane.id)), verticalAlignment = Alignment.Top) {
                Row(
                    Modifier.width(laneColumn).height(LabelledRowHeight).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LaneLabel(lane.label, Modifier.weight(1f, fill = false))
                    if (lane.needsAttention()) LaneMark(lane.id)
                }
                LaneTrack(lane, span, trackWidth, LabelledRowHeight, ticks, data.nowEpochSeconds, labels = true, timeLabel = timeLabel)
            }
        }
        NowLabel(data, span, laneColumn, trackWidth, nowLabel)
    }
}

/** Banene som tynne striper med navn og tid som tekst under: smal skjerm, eller navn som ikke får plass. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TextLanes(
    data: TimelineData,
    span: TimelineSpan,
    width: Dp,
    timeLabel: (Long) -> String,
    nowLabel: String?,
    zoneOffsetSeconds: Int,
) {
    val ticks = ticks(span, width, zoneOffsetSeconds)
    val attention = errorRed()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val plain = MaterialTheme.colorScheme.onSurface
    Column(verticalArrangement = Arrangement.spacedBy(LaneGap)) {
        TickLabels(ticks, span, width, timeLabel)
        data.lanes.forEach { lane ->
            Column(Modifier.testTag(timelineLaneTag(lane.id)), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    LaneLabel(lane.label, Modifier.weight(1f))
                    if (lane.needsAttention()) LaneMark(lane.id)
                }
                LaneTrack(lane, span, width, BarHeight, ticks, data.nowEpochSeconds, labels = false, timeLabel = timeLabel)
                FlowRow(
                    Modifier.testTag(timelineLaneTextTag(lane.id)),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    lane.blocks.sortedBy { it.startEpochSeconds }.forEach { block ->
                        val colliding = block.tone == TimelineTone.Attention
                        val spoken = block.spoken(timeLabel)
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = if (colliding) attention else plain, fontWeight = FontWeight.SemiBold)) {
                                    append(block.label)
                                }
                                append(" ")
                                withStyle(SpanStyle(color = if (colliding) attention else muted)) {
                                    append(timeLabel(block.startEpochSeconds))
                                }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
                        )
                    }
                }
            }
        }
        NowLabel(data, span, 0.dp, width, nowLabel)
    }
}

/** Striper uten navn, med vinduets første og siste tid under: en oversikt. */
@Composable
private fun CompactLanes(
    data: TimelineData,
    span: TimelineSpan,
    laneColumn: Dp,
    trackWidth: Dp,
    timeLabel: (Long) -> String,
    nowLabel: String?,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        NowLabel(data, span, laneColumn, trackWidth, nowLabel)
        data.lanes.forEach { lane ->
            Column(Modifier.testTag(timelineLaneTag(lane.id)), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (laneColumn > 0.dp) LaneLabel(lane.label, Modifier.width(laneColumn).padding(end = 8.dp), muted = true)
                    LaneTrack(lane, span, trackWidth, CompactBarHeight, emptyList(), data.nowEpochSeconds, labels = false, timeLabel = timeLabel)
                }
                val named = lane.blocks.filter { it.emphasis == TimelineEmphasis.Highlighted }
                if (named.isNotEmpty()) {
                    PlacedLabels(
                        fractions = named.map { (span.at(it.startEpochSeconds) + span.at(it.endEpochSeconds)) / 2 },
                        width = trackWidth,
                        modifier = Modifier.padding(start = laneColumn),
                    ) {
                        named.forEach { block ->
                            Text(
                                text = "${block.label} ${timeLabel(block.startEpochSeconds)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.testTag(timelineCaptionTag(block.id)),
                            )
                        }
                    }
                }
            }
        }
        Row(Modifier.padding(start = laneColumn).width(trackWidth), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(timeLabel(data.windowStartEpochSeconds), style = MaterialTheme.typography.labelSmall, color = muted)
            Text(timeLabel(data.windowEndEpochSeconds), style = MaterialTheme.typography.labelSmall, color = muted)
        }
    }
}

@Composable
private fun LaneLabel(text: String, modifier: Modifier = Modifier, muted: Boolean = false) {
    Text(
        text = text,
        style = if (muted) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
        color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
internal fun LaneMark(laneId: String, modifier: Modifier = Modifier) {
    Icon(
        OrigoIcons.StatusWarning,
        contentDescription = null,
        tint = errorRed(),
        modifier = modifier.size(MarkSize).testTag(timelineLaneMarkTag(laneId)),
    )
}

internal fun TimelineLane.needsAttention() = blocks.any { it.tone == TimelineTone.Attention }

internal fun TimelineBlock.spoken(timeLabel: (Long) -> String): String =
    accessibilityLabel ?: "$label, ${timeLabel(startEpochSeconds)}"

/** Klokkemerkene som får plass på [width], med omtrent [TickSpacing] mellom dem. */
private fun ticks(span: TimelineSpan, width: Dp, zoneOffsetSeconds: Int): List<Long> =
    timelineTicks(span.start, span.end, maxCount = (width / TickSpacing).toInt().coerceAtLeast(2), offsetSeconds = zoneOffsetSeconds)

@Composable
private fun TickLabels(ticks: List<Long>, span: TimelineSpan, width: Dp, timeLabel: (Long) -> String) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    PlacedLabels(ticks.map { span.at(it) }, width) {
        ticks.forEach { Text(timeLabel(it), style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1) }
    }
}

/** «Nå»-teksten, over der merket står i banene. */
@Composable
private fun NowLabel(data: TimelineData, span: TimelineSpan, laneColumn: Dp, trackWidth: Dp, nowLabel: String?) {
    val now = data.nowEpochSeconds ?: return
    if (nowLabel == null || now !in span) return
    PlacedLabels(listOf(span.at(now)), trackWidth, Modifier.padding(start = laneColumn)) {
        Text(
            nowLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

/**
 * Tekster midt over hver sin plass ([fractions] av [width]), holdt innenfor kantene. En tekst som ville stått
 * oppå den forrige, faller bort.
 */
@Composable
internal fun PlacedLabels(
    fractions: List<Float>,
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content, modifier.width(width)) { measurables, constraints ->
        val loose = Constraints(maxWidth = constraints.maxWidth)
        val placeables = measurables.map { it.measure(loose) }
        val total = constraints.maxWidth
        val gap = 4.dp.roundToPx()
        var previousEnd = Int.MIN_VALUE
        val positions = placeables.mapIndexed { index, placeable ->
            val centre = ((fractions.getOrNull(index) ?: 0f) * total).toInt()
            val x = (centre - placeable.width / 2).coerceIn(0, (total - placeable.width).coerceAtLeast(0))
            if (x < previousEnd + gap) {
                null
            } else {
                previousEnd = x + placeable.width
                x
            }
        }
        layout(total, placeables.maxOfOrNull { it.height } ?: 0) {
            placeables.forEachIndexed { index, placeable -> positions[index]?.let { placeable.place(it, 0) } }
        }
    }
}

/**
 * Én bane: blokkene der de står, på hver sin rad når de overlapper. Med [labels] har hver blokk navn og tid;
 * uten er banen en stripe på en grå bunn.
 */
@Composable
private fun LaneTrack(
    lane: TimelineLane,
    span: TimelineSpan,
    width: Dp,
    rowHeight: Dp,
    ticks: List<Long>,
    now: Long?,
    labels: Boolean,
    timeLabel: (Long) -> String,
) {
    val rows = remember(lane.blocks) { timelineRows(lane.blocks) }
    val rowCount = (rows.maxOrNull() ?: 0) + 1
    val height = rowHeight * rowCount + RowGap * (rowCount - 1)
    val grid = MaterialTheme.colorScheme.outlineVariant
    val ground = MaterialTheme.colorScheme.surfaceVariant
    val nowColor = MaterialTheme.colorScheme.onSurface
    val shape = RoundedCornerShape(if (labels) 6.dp else rowHeight / 2)
    Box(
        Modifier
            .width(width)
            .height(height)
            .then(if (labels) Modifier else Modifier.clip(shape).background(ground))
            .drawBehind {
                if (labels) {
                    ticks.forEach { tick ->
                        val x = span.at(tick) * size.width
                        drawLine(grid, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                    }
                }
            },
    ) {
        lane.blocks.forEachIndexed { index, block ->
            val x = width * span.at(block.startEpochSeconds)
            val blockWidth = (width * span.width(block.startEpochSeconds, block.endEpochSeconds)).coerceAtLeast(MinBlockWidth)
            val filled = filledFraction(block)
            val past = now != null && block.endEpochSeconds <= now
            Box(Modifier.offset(x = x, y = (rowHeight + RowGap) * rows[index])) {
                if (labels) {
                    LabelledBlock(block, blockWidth, rowHeight, filled, shape, past, timeLabel)
                } else {
                    BarBlock(block, blockWidth, rowHeight, filled, past)
                }
            }
        }
        if (now != null && now in span) {
            Box(
                Modifier
                    .offset(x = width * span.at(now) - 1.dp)
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(nowColor)
                    .testTag(TIMELINE_NOW_TAG),
            )
        }
    }
}

/** Hvor stor del av blokka som er brukt, før den lysere halen. */
internal fun filledFraction(block: TimelineBlock): Float {
    val length = block.endEpochSeconds - block.startEpochSeconds
    if (length <= 0) return 1f
    return ((block.tailStartEpochSeconds - block.startEpochSeconds).toFloat() / length).coerceIn(0f, 1f)
}

/** Fargene en blokk tegnes i: [fill] for det som er brukt, [tail] for halen, [content] for teksten i den. */
@Immutable
internal data class BlockColors(val fill: Color, val tail: Color, val content: Color, val hatch: Color?)

/** Farger til en blokk med tekst i: dempet bunn, så navnet leses både på det brukte og på halen. */
@Composable
internal fun labelledBlockColors(block: TimelineBlock): BlockColors {
    val scheme = MaterialTheme.colorScheme
    val error = errorRed()
    return when {
        block.tone == TimelineTone.Attention ->
            BlockColors(scheme.errorContainer, scheme.errorContainer.copy(alpha = 0.55f), scheme.onErrorContainer, error.copy(alpha = 0.35f))
        block.emphasis == TimelineEmphasis.Dimmed ->
            BlockColors(scheme.onSurface.copy(alpha = 0.10f), scheme.onSurface.copy(alpha = 0.05f), scheme.onSurfaceVariant, null)
        block.emphasis == TimelineEmphasis.Highlighted ->
            BlockColors(scheme.primary, scheme.primary.copy(alpha = 0.45f), scheme.onPrimary, null)
        else ->
            BlockColors(scheme.primaryContainer, scheme.primaryContainer.copy(alpha = 0.45f), scheme.onPrimaryContainer, null)
    }
}

/** Farger til en stripe uten tekst: merkefargen, så den synes mot bunnen. */
@Composable
internal fun barBlockColors(block: TimelineBlock): BlockColors {
    val scheme = MaterialTheme.colorScheme
    val primary = primaryColor()
    val error = errorRed()
    return when {
        block.tone == TimelineTone.Attention -> BlockColors(error, error.copy(alpha = 0.4f), scheme.onError, scheme.surface.copy(alpha = 0.6f))
        block.emphasis == TimelineEmphasis.Dimmed ->
            BlockColors(scheme.onSurfaceVariant.copy(alpha = 0.35f), scheme.onSurfaceVariant.copy(alpha = 0.15f), scheme.onSurface, null)
        else -> BlockColors(primary, primary.copy(alpha = 0.35f), scheme.onPrimary, null)
    }
}

@Composable
private fun LabelledBlock(
    block: TimelineBlock,
    width: Dp,
    height: Dp,
    filled: Float,
    shape: RoundedCornerShape,
    past: Boolean,
    timeLabel: (Long) -> String,
) {
    val colors = labelledBlockColors(block)
    val spoken = block.spoken(timeLabel)
    val fade = if (past) 0.45f else 1f
    Box(
        Modifier
            .size(width, height)
            .clip(shape)
            .background(colors.tail.copy(alpha = colors.tail.alpha * fade))
            .then(if (block.tone == TimelineTone.Attention) Modifier.border(1.dp, errorRed(), shape) else Modifier)
            .testTag(timelineBlockTag(block.id))
            .clearAndSetSemantics { contentDescription = spoken },
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(filled)
                .background(colors.fill.copy(alpha = colors.fill.alpha * fade))
                .then(colors.hatch?.let { Modifier.hatched(it) } ?: Modifier),
        )
        Column(Modifier.padding(horizontal = BlockPadding).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
            BlockText(block.label, MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), colors.content)
            BlockText(timeLabel(block.startEpochSeconds), MaterialTheme.typography.labelSmall, colors.content.copy(alpha = 0.8f))
        }
    }
}

@Composable
internal fun BlockText(text: String, style: TextStyle, color: Color) {
    Text(text, style = style, color = color, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
}

@Composable
private fun BarBlock(block: TimelineBlock, width: Dp, height: Dp, filled: Float, past: Boolean) {
    val colors = barBlockColors(block)
    val fade = if (past) 0.4f else 1f
    Box(
        Modifier
            .size(width, height)
            .clip(RoundedCornerShape(height / 2))
            .background(colors.tail.copy(alpha = colors.tail.alpha * fade))
            .testTag(timelineBlockTag(block.id)),
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(filled)
                .background(colors.fill.copy(alpha = colors.fill.alpha * fade))
                .then(colors.hatch?.let { Modifier.hatched(it, spacing = 4.dp) } ?: Modifier),
        )
    }
}

/** Skrå striper over det som er tegnet: det som kolliderer, eller det som ligger utenfor vinduet. */
internal fun Modifier.hatched(color: Color, spacing: Dp = 6.dp, stroke: Dp = 1.5.dp): Modifier = drawWithContent {
    drawContent()
    val step = spacing.toPx()
    val height = size.height
    clipRect {
        var x = -height
        while (x < size.width) {
            drawLine(color, Offset(x, height), Offset(x + height, 0f), stroke.toPx())
            x += step
        }
    }
}

/** Forklaringen: en rute per farge med teksten ved. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TimelineLegendRow(legend: TimelineLegend, modifier: Modifier = Modifier) {
    val primary = primaryColor()
    val error = errorRed()
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier.testTag(TIMELINE_LEGEND_TAG),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LegendItem(legend.filled, Modifier.background(primary))
        legend.tail?.let { LegendItem(it, Modifier.background(primary.copy(alpha = 0.35f))) }
        legend.attention?.let { LegendItem(it, Modifier.background(error).hatched(scheme.surface.copy(alpha = 0.6f), spacing = 4.dp)) }
        legend.outside?.let {
            LegendItem(it, Modifier.background(scheme.surfaceVariant).hatched(scheme.outline.copy(alpha = 0.6f), spacing = 4.dp))
        }
    }
}

@Composable
private fun LegendItem(text: String, swatch: Modifier) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(width = 16.dp, height = 10.dp).clip(RoundedCornerShape(3.dp)).then(swatch))
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
