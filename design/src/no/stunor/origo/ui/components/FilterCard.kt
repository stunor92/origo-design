package no.stunor.origo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.primaryColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.search_filer

/**
 * Open/closed state for a [FilterCard]: the card itself, plus which single row inside it is
 * expanded. [Section] is the caller's own enum of rows.
 */
@Stable
class FilterCardState<Section : Any>(cardExpanded: Boolean) {
    var isCardExpanded by mutableStateOf(cardExpanded)
        private set
    var expandedSection: Section? by mutableStateOf(null)
        private set

    /** Opens [section], or closes it if it is already open. Only one row is open at a time. */
    fun toggle(section: Section) {
        expandedSection = if (expandedSection == section) null else section
    }

    fun collapseSection() {
        expandedSection = null
    }

    fun toggleCard() {
        isCardExpanded = !isCardExpanded
        expandedSection = null
    }
}

@Composable
fun <Section : Any> rememberFilterCardState(cardExpanded: Boolean = false): FilterCardState<Section> =
    remember { FilterCardState(cardExpanded) }

/**
 * The "Search filter" card shared by the calendar, map and entry-list screens: a tappable title
 * row that collapses the whole panel, over a column of [FilterRow]s. When [alwaysExpanded] the
 * title row is inert and the panel never collapses — that is the wide-screen sidebar layout.
 *
 * [summary] is what the filter is set to, in words («Alle klubber · apr. 2030 – mars 2031»), shown
 * under the title while the card is collapsed — so a closed card still says what the list below it
 * is showing, without spending the rows an open one takes.
 */
@Composable
fun <Section : Any> FilterCard(
    state: FilterCardState<Section>,
    modifier: Modifier = Modifier,
    alwaysExpanded: Boolean = false,
    verticalPadding: Dp = 10.dp,
    summary: String? = null,
    titleTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.padding(vertical = verticalPadding).fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (alwaysExpanded) Modifier else Modifier.clickable { state.toggleCard() })
                .then(if (titleTag != null) Modifier.testTag(titleTag) else Modifier)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = OrigoIcons.Filter,
                contentDescription = stringResource(Res.string.search_filer),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.search_filer),
                    fontWeight = FontWeight.Bold,
                )
                if (summary != null && !alwaysExpanded && !state.isCardExpanded) {
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryColor(),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!alwaysExpanded) {
                Icon(
                    imageVector = OrigoIcons.CaretDown,
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = if (state.isCardExpanded) 180f else 0f },
                )
            }
        }
        AnimatedVisibility(visible = alwaysExpanded || state.isCardExpanded) {
            Column(content = content)
        }
    }
}

/**
 * One filter dimension inside a [FilterCard]: a header showing the current selection, and the
 * options it expands to. Give either [value] or, when the selection needs its own composable,
 * [valueContent].
 */
@Composable
fun FilterRow(
    icon: ImageVector,
    label: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    value: String = "",
    valueContent: (@Composable () -> Unit)? = null,
    optionsBackground: Color? = null,
    options: @Composable ColumnScope.() -> Unit,
) {
    val background = optionsBackground ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    Column(modifier = modifier) {
        HorizontalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = label, fontSize = 12.sp, modifier = Modifier.weight(1f))
            if (valueContent != null) valueContent() else Text(text = value, fontSize = 11.sp, color = primaryColor())
            Icon(
                imageVector = OrigoIcons.CaretDown,
                contentDescription = null,
                modifier = Modifier
                    .size(14.dp)
                    .padding(start = 4.dp)
                    .graphicsLayer { rotationZ = if (isExpanded) 180f else 0f },
            )
        }
        AnimatedVisibility(visible = isExpanded) {
            Column(modifier = Modifier.fillMaxWidth().background(background), content = options)
        }
    }
}

/** An option inside a [FilterRow], with a checkmark showing whether it is selected. */
@Composable
fun FilterCheckmarkRow(
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        label()
        CheckmarkCircle(checked = checked)
    }
    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
}

@Composable
fun FilterCheckmarkRow(
    label: String,
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterCheckmarkRow(checked = checked, onClick = onClick, modifier = modifier) {
        Text(text = label, fontSize = 13.sp, modifier = Modifier.weight(1f))
    }
}

/** Filled when [checked], outlined when not. */
@Composable
fun CheckmarkCircle(checked: Boolean, modifier: Modifier = Modifier) {
    val color = if (checked) primaryColor() else MaterialTheme.colorScheme.outline
    Box(
        modifier = modifier
            .size(22.dp)
            .background(if (checked) primaryColor() else Color.Transparent, CircleShape)
            .border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = OrigoIcons.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
