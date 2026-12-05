package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

/**
 * Én rute om gangen regner med at noen andre har en tilbakepil: toppfeltet på en telefon. I en smal
 * rute uten toppfelt — arrangørskallet med fast sidemeny — finnes det ingen, og tilbake-handleren er
 * en no-op på iOS, web og desktop. Da tegner oppsettet sin egen tilbakerad over detaljen.
 */
@OptIn(ExperimentalTestApi::class)
class ListDetailLayoutBackTest {

    @Composable
    private fun layout(inlineBack: Boolean, onClear: () -> Unit = {}) {
        OriGoTheme {
            CompositionLocalProvider(LocalInlineBackNavigation provides inlineBack) {
                Box(modifier = Modifier.requiredWidth(500.dp)) {
                    ListDetailLayout(
                        hasSelection = true,
                        onClearSelection = onClear,
                        listContent = { Text("liste") },
                        detailContent = { Text("detalj") },
                    )
                }
            }
        }
    }

    @Test
    fun aCompactPaneWithoutATopBarDrawsItsOwnBackRow() = runComposeUiTest {
        var cleared = 0
        setContent { layout(inlineBack = true, onClear = { cleared++ }) }

        onNodeWithTag(LIST_DETAIL_BACK_TAG).performClick()

        assertEquals(1, cleared)
    }

    @Test
    fun aCompactPaneUnderATopBarLeavesBackToTheBar() = runComposeUiTest {
        setContent { layout(inlineBack = false) }

        onNodeWithTag(LIST_DETAIL_BACK_TAG).assertDoesNotExist()
    }
}
