package no.stunor.origo.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The corner radius shared by [FormSection] and [SectionedListItem]. */
val SectionCornerRadius = 10.dp

/**
 * One row of the same inset-grouped section [FormSection] draws, but emitted a row at a time so it
 * can be used from a `LazyColumn` where the section's rows are separate list items. [isFirst] and
 * [isLast] round the outer corners; every row but the last gets an inset divider.
 */
@Composable
fun SectionedListItem(
    isFirst: Boolean,
    isLast: Boolean,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    val shape = when {
        isFirst && isLast -> RoundedCornerShape(SectionCornerRadius)
        isFirst -> RoundedCornerShape(topStart = SectionCornerRadius, topEnd = SectionCornerRadius)
        isLast -> RoundedCornerShape(bottomStart = SectionCornerRadius, bottomEnd = SectionCornerRadius)
        else -> RoundedCornerShape(0.dp)
    }
    Column(modifier = modifier.clip(shape).background(containerColor)) {
        content()
        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 13.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}
