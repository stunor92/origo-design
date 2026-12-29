package no.stunor.origo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.alertTextColor
import no.stunor.origo.ui.theme.errorRed
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.usage_card_free
import origo.design.generated.resources.usage_card_full
import origo.design.generated.resources.usage_card_not_loaded
import origo.design.generated.resources.usage_card_retry
import origo.design.generated.resources.usage_meter_decimal_separator

const val USAGE_CARD_TAG = "usage-card"
const val USAGE_CARD_ACTION_TAG = "usage-card-action"
const val USAGE_CARD_NOTE_TAG = "usage-card-note"
const val USAGE_CARD_LOADING_TAG = "usage-card-loading"
const val USAGE_CARD_RETRY_TAG = "usage-card-retry"

/** En del av forbruket, med navnet som står i forklaringen under stolpen. */
data class UsagePart(val label: String, val bytes: Long)

/** Et stykke av stolpen, som andeler av hele bredden. */
internal data class UsageSegment(val start: Float, val end: Float)

/**
 * Stykkene i stolpen: hver del etter andelen av [limit], men aldri smalere enn [minimum], så en liten del også
 * synes. Går det over hele bredden, krympes alle like mye. En tom del får et stykke uten bredde.
 */
internal fun usageSegments(bytes: List<Long>, limit: Long, minimum: Float): List<UsageSegment> {
    val whole = maxOf(limit, bytes.sum()).toDouble()
    if (whole <= 0) return bytes.map { UsageSegment(0f, 0f) }
    val widths = bytes.map { if (it <= 0) 0f else maxOf((it / whole).toFloat(), minimum) }
    val scale = if (widths.sum() > 1f) 1f / widths.sum() else 1f
    var at = 0f
    return widths.map { width ->
        val start = at
        at = (at + width * scale).coerceAtMost(1f)
        UsageSegment(start, at)
    }
}

/** Fargen på del nummer [index]: gråtoner, så stolpen ikke leses som en status. */
@Composable
fun usagePartColor(index: Int): Color =
    MaterialTheme.colorScheme.onSurface.copy(alpha = when (index) { 0 -> 1f; 1 -> 0.6f; else -> 0.35f })

/** Stolpen i [UsageCard]: [parts] etter hverandre, av [limitBytes]. Tallene står i teksten ved siden av. */
@Composable
fun UsageBar(parts: List<UsagePart>, limitBytes: Long, modifier: Modifier = Modifier) {
    val colors = parts.indices.map { usagePartColor(it) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val shape = RoundedCornerShape(5.dp)
    Canvas(
        modifier.fillMaxWidth().height(10.dp).clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant).clearAndSetSemantics {},
    ) {
        val gap = 1.5.dp.toPx()
        usageSegments(parts.map { it.bytes }, limitBytes, minimum = 4.dp.toPx() / size.width).forEachIndexed { index, segment ->
            val width = (segment.end - segment.start) * size.width - gap
            if (width > 0) {
                val left = if (rtl) (1 - segment.end) * size.width + gap else segment.start * size.width
                drawRect(colors[index], Offset(left, 0f), Size(width, size.height))
            }
        }
    }
}

/** Fargeprøven ved navnet på en del, i forklaringen til [UsageBar]. */
@Composable
fun UsagePartSwatch(index: Int, modifier: Modifier = Modifier) =
    Box(modifier.size(10.dp).background(usagePartColor(index), RoundedCornerShape(2.dp)))

/**
 * Hvor mye av en grense som er igjen, som et stort tall: «474 MB ledig», gult med en trekant fra 90 % og «Fullt»
 * når grensen er nådd. Rødt er det bare når noe faktisk er [blocked].
 */
@Composable
fun UsageStatus(usedBytes: Long, limitBytes: Long, blocked: Boolean, modifier: Modifier = Modifier) {
    val level = usageLevel(usedBytes, limitBytes)
    val color = when {
        level == UsageLevel.Normal -> MaterialTheme.colorScheme.onSurface
        level == UsageLevel.Full && blocked -> errorRed()
        else -> alertTextColor()
    }
    val separator = stringResource(Res.string.usage_meter_decimal_separator).firstOrNull() ?: ','
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = if (level == UsageLevel.Full) {
                stringResource(Res.string.usage_card_full)
            } else {
                stringResource(Res.string.usage_card_free, formatBytes((limitBytes - usedBytes).coerceAtLeast(0), separator))
            },
            style = MaterialTheme.typography.titleLarge,
            color = color,
        )
        if (level != UsageLevel.Normal) {
            Icon(
                if (level == UsageLevel.Full && blocked) OrigoIcons.StatusError else OrigoIcons.StatusWarning,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Kortet som viser hvor mye plass som er igjen, og hva som bruker den: [label], [UsageStatus], stolpen
 * ([UsageBar]) og [parts] med størrelsen. Kortet er rolig til det nærmer seg fullt. [blocked] er at grensen
 * stopper noe, og [note] sier hva. [actionLabel] er knappen under, for eksempel for å kjøpe mer: fylt når kortet
 * er [blocked], ellers med kant. [onClick] åpner detaljene.
 */
@Composable
fun UsageCard(
    label: String,
    parts: List<UsagePart>,
    limitBytes: Long,
    modifier: Modifier = Modifier,
    icon: ImageVector = OrigoIcons.Storage,
    blocked: Boolean = false,
    note: String? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    onClick: (() -> Unit)? = null,
) {
    val separator = stringResource(Res.string.usage_meter_decimal_separator).firstOrNull() ?: ','
    UsageCardSurface(modifier.testTag(USAGE_CARD_TAG)) {
        Column(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(icon, contentDescription = null, tint = primaryColor(), modifier = Modifier.size(24.dp))
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        UsageStatus(parts.sumOf { it.bytes }, limitBytes, blocked)
                    }
                    if (onClick != null) {
                        Icon(
                            OrigoIcons.CaretRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                UsageBar(parts, limitBytes)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    parts.forEachIndexed { index, part ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            UsagePartSwatch(index)
                            Text(
                                "${part.label} ${formatBytes(part.bytes, separator)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                note?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.testTag(USAGE_CARD_NOTE_TAG))
                }
            }
        }
        actionLabel?.let {
            val action = Modifier.testTag(USAGE_CARD_ACTION_TAG)
            Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                if (blocked) {
                    AppButton(onClick = onAction, modifier = action) { Text(it) }
                } else {
                    AppOutlinedButton(onClick = onAction, modifier = action) { Text(it) }
                }
            }
        }
    }
}

/** [UsageCard] mens tallene hentes. */
@Composable
fun UsageCardLoading(label: String, modifier: Modifier = Modifier, icon: ImageVector = OrigoIcons.Storage) {
    UsageCardSurface(modifier.testTag(USAGE_CARD_LOADING_TAG)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(icon, contentDescription = null, tint = primaryColor(), modifier = Modifier.size(24.dp))
                Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Box(Modifier.width(80.dp).height(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(5.dp)))
            }
            Box(Modifier.fillMaxWidth().height(10.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(5.dp)))
        }
    }
}

/** [UsageCard] når tallene ikke kom: det står at de mangler, i stedet for at kortet er borte. */
@Composable
fun UsageCardFailed(label: String, onRetry: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector = OrigoIcons.Storage) {
    UsageCardSurface(modifier) {
        Row(
            Modifier.heightIn(min = 64.dp).padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(Res.string.usage_card_not_loaded),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onRetry, modifier = Modifier.testTag(USAGE_CARD_RETRY_TAG)) {
                Text(stringResource(Res.string.usage_card_retry))
            }
        }
    }
}

@Composable
private fun UsageCardSurface(modifier: Modifier, content: @Composable () -> Unit) {
    Surface(modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp)) {
        Column { content() }
    }
}
