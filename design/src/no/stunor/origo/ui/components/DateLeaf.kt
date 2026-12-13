package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.time.Instant
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.month_short_1
import origo.design.generated.resources.month_short_10
import origo.design.generated.resources.month_short_11
import origo.design.generated.resources.month_short_12
import origo.design.generated.resources.month_short_2
import origo.design.generated.resources.month_short_3
import origo.design.generated.resources.month_short_4
import origo.design.generated.resources.month_short_5
import origo.design.generated.resources.month_short_6
import origo.design.generated.resources.month_short_7
import origo.design.generated.resources.month_short_8
import origo.design.generated.resources.month_short_9
import origo.design.generated.resources.weekday_short_1
import origo.design.generated.resources.weekday_short_2
import origo.design.generated.resources.weekday_short_3
import origo.design.generated.resources.weekday_short_4
import origo.design.generated.resources.weekday_short_5
import origo.design.generated.resources.weekday_short_6
import origo.design.generated.resources.weekday_short_7

const val DATE_LEAF_TAG = "date-leaf"

/** Bredden på kalenderbladet foran en dag i en liste ordnet etter dato ([DayGroup]). */
val DayLeafWidth = 52.dp

/**
 * Datoen som et lite kalenderblad: måneden i et farget bånd, dagen stort under og ukedagen nederst.
 * Tidspunktet vises som datoen det er i enhetens tidssone.
 */
@Composable
fun DateLeaf(instant: Instant, modifier: Modifier = Modifier, width: Dp = 56.dp) {
    DateLeaf(instant.toLocalDateTime(TimeZone.currentSystemDefault()).date, modifier, width)
}

/** Datoen som et lite kalenderblad: måneden i et farget bånd, dagen stort under og ukedagen nederst. */
@Composable
fun DateLeaf(date: LocalDate, modifier: Modifier = Modifier, width: Dp = 56.dp) {
    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(12.dp))
            .background(primaryColor().copy(alpha = 0.10f))
            .testTag(DATE_LEAF_TAG),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(monthShort(date.month.number)).uppercase(),
            modifier = Modifier.fillMaxWidth().background(primaryColor()).padding(vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = date.day.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(weekdayShort(date.dayOfWeek)),
            modifier = Modifier.padding(bottom = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * En dag i en liste ordnet etter dato: kalenderbladet til venstre og dagens rader i [content] til høyre.
 * Uten [date] står det tom luft der bladet ellers står, så radene står i samme spalte som dagene over.
 */
@Composable
fun DayGroup(date: LocalDate?, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        if (date != null) DateLeaf(date, width = DayLeafWidth) else Spacer(Modifier.width(DayLeafWidth))
        Column(modifier = Modifier.padding(start = 10.dp).weight(1f), content = content)
    }
}

/** «des» — månedens forkortelse, som på kalenderbladet. [month] er 1–12. */
fun monthShort(month: Int): StringResource = when (month) {
    1 -> Res.string.month_short_1
    2 -> Res.string.month_short_2
    3 -> Res.string.month_short_3
    4 -> Res.string.month_short_4
    5 -> Res.string.month_short_5
    6 -> Res.string.month_short_6
    7 -> Res.string.month_short_7
    8 -> Res.string.month_short_8
    9 -> Res.string.month_short_9
    10 -> Res.string.month_short_10
    11 -> Res.string.month_short_11
    else -> Res.string.month_short_12
}

/** «ons» — ukedagens forkortelse, som på kalenderbladet. */
fun weekdayShort(day: DayOfWeek): StringResource = when (day) {
    DayOfWeek.MONDAY -> Res.string.weekday_short_1
    DayOfWeek.TUESDAY -> Res.string.weekday_short_2
    DayOfWeek.WEDNESDAY -> Res.string.weekday_short_3
    DayOfWeek.THURSDAY -> Res.string.weekday_short_4
    DayOfWeek.FRIDAY -> Res.string.weekday_short_5
    DayOfWeek.SATURDAY -> Res.string.weekday_short_6
    DayOfWeek.SUNDAY -> Res.string.weekday_short_7
}
