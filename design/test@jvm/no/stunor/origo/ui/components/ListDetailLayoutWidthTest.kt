package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import no.stunor.origo.ui.theme.OriGoTheme

/** Side om side tar lista 40 % av bredden, og aldri mer enn listMaxWidth. */
@OptIn(ExperimentalTestApi::class)
class ListDetailLayoutWidthTest {

    @Composable
    private fun layout(width: Int, listMaxWidth: Dp = Dp.Infinity) {
        OriGoTheme {
            Box(modifier = Modifier.requiredWidth(width.dp)) {
                ListDetailLayout(
                    hasSelection = true,
                    onClearSelection = {},
                    listContent = { Text("liste") },
                    detailContent = { Text("detalj") },
                    listMaxWidth = listMaxWidth,
                )
            }
        }
    }

    @Test
    fun the_list_takes_forty_percent_by_default() = runComposeUiTest {
        setContent { layout(width = 1000) }

        onNodeWithTag(LIST_DETAIL_LIST_TAG).assertWidthIsEqualTo(400.dp)
    }

    @Test
    fun the_list_is_never_wider_than_its_maximum() = runComposeUiTest {
        setContent { layout(width = 1000, listMaxWidth = 320.dp) }

        onNodeWithTag(LIST_DETAIL_LIST_TAG).assertWidthIsEqualTo(320.dp)
    }

    @Test
    fun a_maximum_wider_than_forty_percent_changes_nothing() = runComposeUiTest {
        setContent { layout(width = 700, listMaxWidth = 320.dp) }

        onNodeWithTag(LIST_DETAIL_LIST_TAG).assertWidthIsEqualTo(280.dp)
    }
}
