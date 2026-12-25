package no.stunor.origo.ui.components.timeline

import androidx.compose.runtime.Immutable
import kotlin.math.roundToLong

/** Hvordan en blokk skal leses: vanlig, eller noe brukeren må se på (to blokker som kolliderer). */
enum class TimelineTone { Plain, Attention }

/**
 * Hvor mye en blokk skal ses. Når én blokk er [Highlighted], er de andre gjerne [Dimmed]: de står der for
 * sammenhengen, uten navn.
 */
enum class TimelineEmphasis { Normal, Highlighted, Dimmed }

/**
 * Én blokk på en bane, fra [startEpochSeconds] til [endEpochSeconds]. Fra [tailStartEpochSeconds] tegnes den
 * lysere: plassen som er satt av, men ikke brukt. [movable] gjelder bare i [TimelineEditor].
 * [accessibilityLabel] er det skjermleseren sier; uten den leses [label] og starttida.
 */
@Immutable
data class TimelineBlock(
    val id: String,
    val label: String,
    val startEpochSeconds: Long,
    val endEpochSeconds: Long,
    val tailStartEpochSeconds: Long = endEpochSeconds,
    val tone: TimelineTone = TimelineTone.Plain,
    val emphasis: TimelineEmphasis = TimelineEmphasis.Normal,
    val movable: Boolean = true,
    val accessibilityLabel: String? = null,
)

/** En bane med navnet sitt og blokkene på den. Blokker som overlapper, legges på hver sin rad. */
@Immutable
data class TimelineLane(
    val id: String,
    val label: String,
    val blocks: List<TimelineBlock>,
)

/**
 * Det en tidslinje viser: vinduet ([windowStartEpochSeconds]–[windowEndEpochSeconds]) og banene. Aksen
 * ([axisStartEpochSeconds]–[axisEndEpochSeconds]) er det [TimelineEditor] lar en blokk flyttes innenfor;
 * utenfor vinduet er den skravert. [nowEpochSeconds] setter et «nå»-merke i den kompakte tidslinja.
 */
@Immutable
data class TimelineData(
    val windowStartEpochSeconds: Long,
    val windowEndEpochSeconds: Long,
    val lanes: List<TimelineLane>,
    val axisStartEpochSeconds: Long = windowStartEpochSeconds,
    val axisEndEpochSeconds: Long = windowEndEpochSeconds,
    val nowEpochSeconds: Long? = null,
)

/** Forklaringen under en tidslinje. En tekst som er null, står ikke. */
@Immutable
data class TimelineLegend(
    val filled: String,
    val tail: String? = null,
    val attention: String? = null,
    val outside: String? = null,
)

/** Første sekund tidslinja må vise: vinduet, eller en blokk som står foran det. */
fun TimelineData.spanStartEpochSeconds(): Long =
    minOf(windowStartEpochSeconds, lanes.minOfOrNull { lane -> lane.blocks.minOfOrNull { it.startEpochSeconds } ?: Long.MAX_VALUE } ?: Long.MAX_VALUE)

/** Siste sekund tidslinja må vise: vinduet, eller en blokk som slutter etter det. */
fun TimelineData.spanEndEpochSeconds(): Long =
    maxOf(windowEndEpochSeconds, lanes.maxOfOrNull { lane -> lane.blocks.maxOfOrNull { it.endEpochSeconds } ?: Long.MIN_VALUE } ?: Long.MIN_VALUE)

/**
 * Raden hver blokk får i banen, i samme rekkefølge som [blocks]: den første raden som er ledig når blokka
 * starter. Blokker som ikke overlapper, deler rad. [minDurationSeconds] er plassen den korteste blokka tar når
 * den tegnes: en blokk som tegnes bredere enn den varer, skyver også den neste til en ny rad.
 */
fun timelineRows(blocks: List<TimelineBlock>, minDurationSeconds: Long = 0): List<Int> {
    val rowEnds = mutableListOf<Long>()
    val rows = IntArray(blocks.size)
    blocks.indices.sortedWith(compareBy({ blocks[it].startEpochSeconds }, { it })).forEach { index ->
        val block = blocks[index]
        val end = maxOf(block.endEpochSeconds, block.startEpochSeconds + minDurationSeconds)
        val free = rowEnds.indexOfFirst { it <= block.startEpochSeconds }
        val row = if (free >= 0) free else rowEnds.size
        if (row == rowEnds.size) rowEnds += end else rowEnds[row] = end
        rows[index] = row
    }
    return rows.toList()
}

/** Stegene mellom klokkemerkene, i minutter, fra tettest til glisnest. */
private val TickStepsMinutes = listOf(1, 2, 5, 10, 15, 30, 60, 120, 240, 480)

/**
 * Klokkemerkene mellom [startEpochSeconds] og [endEpochSeconds]: det tetteste steget som gir høyst [maxCount]
 * merker, på hele steg av klokka. [offsetSeconds] er tidssonens avstand til UTC, så merkene står på hele timer
 * også der sonen ligger en halv time unna.
 */
fun timelineTicks(startEpochSeconds: Long, endEpochSeconds: Long, maxCount: Int, offsetSeconds: Int = 0): List<Long> {
    if (endEpochSeconds <= startEpochSeconds || maxCount < 1) return emptyList()
    val step = timelineTickStepSeconds(startEpochSeconds, endEpochSeconds, maxCount)
    val local = startEpochSeconds + offsetSeconds
    val first = startEpochSeconds + ((step - local.mod(step)) % step)
    return generateSequence(first) { it + step }.takeWhile { it <= endEpochSeconds }.toList()
}

/** Steget [timelineTicks] velger, i sekunder. */
fun timelineTickStepSeconds(startEpochSeconds: Long, endEpochSeconds: Long, maxCount: Int): Long {
    val span = endEpochSeconds - startEpochSeconds
    val minutes = TickStepsMinutes.firstOrNull { span / (it * 60L) + 1 <= maxCount } ?: TickStepsMinutes.last()
    return minutes * 60L
}

/** Hvor langt [epochSeconds] står mellom [startEpochSeconds] og [endEpochSeconds], fra 0 til 1. */
fun timelineFraction(epochSeconds: Long, startEpochSeconds: Long, endEpochSeconds: Long): Float {
    if (endEpochSeconds <= startEpochSeconds) return 0f
    return ((epochSeconds - startEpochSeconds).toDouble() / (endEpochSeconds - startEpochSeconds)).coerceIn(0.0, 1.0).toFloat()
}

/**
 * Starten en blokk får når den er flyttet [deltaSeconds] fra [originStartEpochSeconds]: rundet til nærmeste
 * [snapSeconds] på klokka, og holdt innenfor aksen så hele blokka ([durationSeconds]) står på den.
 */
fun timelineMovedStart(
    originStartEpochSeconds: Long,
    deltaSeconds: Double,
    durationSeconds: Long,
    snapSeconds: Long,
    axisStartEpochSeconds: Long,
    axisEndEpochSeconds: Long,
): Long {
    val snap = snapSeconds.coerceAtLeast(1)
    val raw = originStartEpochSeconds + deltaSeconds
    val snapped = (raw / snap).roundToLong() * snap
    val last = (axisEndEpochSeconds - durationSeconds).coerceAtLeast(axisStartEpochSeconds)
    // Grensene rundes innover, så en blokk ved kanten også står på et helt steg.
    val low = ((axisStartEpochSeconds + snap - 1).floorDiv(snap)) * snap
    val high = last.floorDiv(snap) * snap
    return if (high < low) snapped.coerceIn(axisStartEpochSeconds, last) else snapped.coerceIn(low, high)
}

/** Blokka med [id], og banen den står på. */
fun TimelineData.find(id: String): Pair<TimelineLane, TimelineBlock>? {
    lanes.forEach { lane -> lane.blocks.firstOrNull { it.id == id }?.let { return lane to it } }
    return null
}
