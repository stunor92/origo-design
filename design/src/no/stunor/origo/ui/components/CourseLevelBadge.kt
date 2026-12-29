package no.stunor.origo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import no.stunor.origo.ui.theme.courseLevelBorderColor
import no.stunor.origo.ui.theme.courseLevelColor
import no.stunor.origo.ui.theme.onCourseLevelColor
import org.jetbrains.compose.resources.stringResource
import origo.design.generated.resources.Res
import origo.design.generated.resources.course_level_a
import origo.design.generated.resources.course_level_b
import origo.design.generated.resources.course_level_c
import origo.design.generated.resources.course_level_description
import origo.design.generated.resources.course_level_n

/**
 * Nivåene en orienteringsløype kan ha, fra lettest til vanskeligst, med fargen forbundet bruker: N grønn, C blå,
 * B rød og A svart. [colorHex] er den samme fargen for det som tegnes utenfor Compose (SwiftUI, dokumenter), og er
 * lik i lyst og mørkt tema: fargen er nivåets, ikke temaets.
 */
enum class CourseLevel(val colorHex: String) {
    N("#2E7D46"),
    C("#2B6CB5"),
    B("#C8372E"),
    A("#222222"),
}

/** Navnet på nivået på brukerens språk: «Nybegynner», «Nokså lett», «Middels vanskelig» eller «Vanskelig». */
@Composable
fun courseLevelName(level: CourseLevel): String = stringResource(
    when (level) {
        CourseLevel.N -> Res.string.course_level_n
        CourseLevel.C -> Res.string.course_level_c
        CourseLevel.B -> Res.string.course_level_b
        CourseLevel.A -> Res.string.course_level_a
    },
)

/**
 * Nivået på en løype som en liten pille i nivåets farge, så det kjennes igjen overalt en løype vises. Vanligvis bare
 * bokstaven; [showName] tar med navnet, «N Nybegynner», der noen skal velge løype og kanskje ikke kjenner bokstavene.
 * En skjermleser får alltid navnet.
 */
@Composable
fun CourseLevelBadge(level: CourseLevel, modifier: Modifier = Modifier, showName: Boolean = false) {
    val name = courseLevelName(level)
    val description = stringResource(Res.string.course_level_description, level.name, name)
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .clip(shape)
            .background(courseLevelColor(level))
            .border(1.dp, courseLevelBorderColor(level), shape)
            .widthIn(min = 28.dp)
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (showName) "${level.name}  $name" else level.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = onCourseLevelColor(),
            maxLines = 1,
        )
    }
}
