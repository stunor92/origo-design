package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Når et skall tegner lista selv i en egen kolonne (iOS-appens «Løpsdata»), tegner oppsettet bare
 * detaljen — eller tomdetaljen — uansett hvor bred ruta er, og aldri lista eller en egen tilbakerad.
 */
@OptIn(ExperimentalTestApi::class)
class ListDetailLayoutPaneOnlyTest {

    @Composable
    private fun layout(hasSelection: Boolean, width: Int) {
        OriGoTheme {
            CompositionLocalProvider(LocalListDetailPaneOnly provides true, LocalInlineBackNavigation provides true) {
                Box(modifier = Modifier.requiredWidth(width.dp)) {
                    ListDetailLayout(
                        hasSelection = hasSelection,
                        onClearSelection = {},
                        listContent = { Text("liste", modifier = Modifier.testTag("list")) },
                        detailContent = { Text("detalj", modifier = Modifier.testTag("detail")) },
                        emptyDetail = { Text("tom", modifier = Modifier.testTag("empty")) },
                    )
                }
            }
        }
    }

    @Test
    fun a_wide_pane_draws_only_the_detail() = runComposeUiTest {
        setContent { layout(hasSelection = true, width = 900) }

        onNodeWithTag("detail").assertExists()
        onNodeWithTag("list").assertDoesNotExist()
    }

    @Test
    fun without_a_selection_it_draws_the_empty_detail_and_not_the_list() = runComposeUiTest {
        setContent { layout(hasSelection = false, width = 400) }

        onNodeWithTag("empty").assertExists()
        onNodeWithTag("list").assertDoesNotExist()
    }

    @Test
    fun a_narrow_pane_gets_no_back_row_of_its_own() = runComposeUiTest {
        setContent { layout(hasSelection = true, width = 400) }

        onNodeWithTag("detail").assertExists()
        onNodeWithTag(LIST_DETAIL_BACK_TAG).assertDoesNotExist()
    }
}
