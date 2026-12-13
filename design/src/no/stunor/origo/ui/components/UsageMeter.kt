package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.alertTextColor
import no.stunor.origo.ui.theme.errorRed
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.usage_meter_decimal_separator
import origo.design.generated.resources.usage_meter_of
import kotlin.math.roundToLong

const val USAGE_METER_TAG = "usage-meter"
const val USAGE_METER_NOTE_TAG = "usage-meter-note"

/** Hvor nær grensen forbruket er: farge på stolpen og på [UsageMeter]s merknad. */
enum class UsageLevel { Normal, Warning, Full }

/** [UsageLevel.Warning] fra 90 % av [limit], [UsageLevel.Full] når grensen er nådd. */
fun usageLevel(used: Long, limit: Long): UsageLevel = when {
    used >= limit && used > 0 -> UsageLevel.Full
    limit > 0 && used * 10 >= limit * 9 -> UsageLevel.Warning
    else -> UsageLevel.Normal
}

/** Andelen av [limit] som er brukt, fra 0 til 1. */
fun usageFraction(used: Long, limit: Long): Float =
    if (limit <= 0) 0f else (used.toDouble() / limit).coerceIn(0.0, 1.0).toFloat()

/**
 * En størrelse slik en person leser den: hele MB under én GB («500 MB»), ellers GB med én desimal («1,2 GB»).
 * Noe brukt viser aldri «0 MB».
 */
fun formatBytes(bytes: Long, decimalSeparator: Char): String {
    val mb = 1024L * 1024
    val gb = 1024 * mb
    if (bytes < gb) {
        val whole = bytes / mb
        return "${if (bytes > 0 && whole == 0L) 1 else whole} MB"
    }
    val tenths = (bytes * 10.0 / gb).roundToLong()
    val text = if (tenths % 10 == 0L) "${tenths / 10}" else "${tenths / 10}$decimalSeparator${tenths % 10}"
    return "$text GB"
}

/**
 * En tynn stripe som viser hvor mye av en grense som er brukt: [label] til venstre, stolpen i midten og
 * «1,2 GB av 10,5 GB» til høyre. Stolpen er nøytral til vanlig, gul fra 90 % og rød når grensen er nådd. [note] er en kort linje under, i samme farge som stolpen, for det appen har å si om det (at nye
 * opplastinger stoppes). Den står nederst i et vindu eller under en liste, med en skillelinje over.
 */
@Composable
fun UsageMeter(
    label: String,
    usedBytes: Long,
    limitBytes: Long,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    val level = usageLevel(usedBytes, limitBytes)
    val color = when (level) {
        // Nøytral til vanlig: merkefargen er rød i OriMap og ville lest som en advarsel.
        UsageLevel.Normal -> MaterialTheme.colorScheme.onSurfaceVariant
        UsageLevel.Warning -> alertTextColor()
        UsageLevel.Full -> errorRed()
    }
    val separator = stringResource(Res.string.usage_meter_decimal_separator).firstOrNull() ?: ','
    Column(modifier.fillMaxWidth().testTag(USAGE_METER_TAG)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            LinearProgressIndicator(
                progress = { usageFraction(usedBytes, limitBytes) },
                modifier = Modifier.weight(1f).widthIn(max = 320.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Text(
                text = stringResource(Res.string.usage_meter_of, formatBytes(usedBytes, separator), formatBytes(limitBytes, separator)),
                style = MaterialTheme.typography.bodySmall,
                color = if (level == UsageLevel.Normal) MaterialTheme.colorScheme.onSurfaceVariant else color,
            )
        }
        note?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = color,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp).testTag(USAGE_METER_NOTE_TAG),
            )
        }
    }
}
