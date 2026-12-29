package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.width
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.theme.OriGoTheme
import no.stunor.origo.ui.theme.courseLevelColor
import no.stunor.origo.ui.theme.onCourseLevelColor

@OptIn(ExperimentalTestApi::class)
class CourseLevelBadgeTest {

    @Test
    fun theLetterIsReadableOnEveryLevel() {
        for (level in CourseLevel.entries) {
            val ratio = (onCourseLevelColor().luminance() + 0.05f) / (courseLevelColor(level).luminance() + 0.05f)
            assertTrue(ratio >= 4.5f, "$level: $ratio")
        }
    }

    @Test
    fun theLettersAreEquallyWideAndTheNameIsReadAloud() = runComposeUiTest {
        setContent {
            OriGoTheme { Column { CourseLevel.entries.forEach { CourseLevelBadge(it, Modifier.testTag(it.name)) } } }
        }
        val nodes = CourseLevel.entries.map { onNodeWithTag(it.name) }
        assertEquals(1, nodes.map { it.getUnclippedBoundsInRoot().width }.distinct().size)
        val descriptions = nodes.map { it.fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single() }
        assertEquals(4, descriptions.distinct().size)
        assertTrue(descriptions.all { it.length > "N".length }, descriptions.toString())
    }
}
