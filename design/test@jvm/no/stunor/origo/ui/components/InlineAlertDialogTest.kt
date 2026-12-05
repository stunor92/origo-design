package no.stunor.origo.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class InlineAlertDialogTest {
    @Composable
    private fun Dialog(keepDismissInSheet: Boolean?, withDismiss: Boolean = true) {
        val dismiss: (@Composable () -> Unit)? =
            if (withDismiss) ({ Text("Avbryt", Modifier.testTag("dismiss")) }) else null
        if (keepDismissInSheet == null) {
            InlineAlertDialog(
                onDismissRequest = {},
                title = { Text("Tittel") },
                text = { Text("Tekst") },
                confirmButton = { Text("OK", Modifier.testTag("confirm")) },
                dismissButton = dismiss,
            )
        } else {
            InlineAlertDialog(
                onDismissRequest = {},
                title = { Text("Tittel") },
                text = { Text("Tekst") },
                confirmButton = { Text("OK", Modifier.testTag("confirm")) },
                dismissButton = dismiss,
                keepDismissInSheet = keepDismissInSheet,
            )
        }
    }

    @Test
    fun `in a sheet with keepDismissInSheet both choices show`() = runComposeUiTest {
        setContent { CompositionLocalProvider(LocalInlineFormContainer provides true) { Dialog(true) } }
        onNodeWithTag("dismiss").assertIsDisplayed()
        onNodeWithTag("confirm").assertIsDisplayed()
    }

    @Test
    fun `in a sheet by default only confirm shows`() = runComposeUiTest {
        setContent { CompositionLocalProvider(LocalInlineFormContainer provides true) { Dialog(null) } }
        onNodeWithTag("dismiss").assertDoesNotExist()
        onNodeWithTag("confirm").assertIsDisplayed()
    }

    @Test
    fun `in a sheet without a dismiss slot only confirm shows`() = runComposeUiTest {
        setContent { CompositionLocalProvider(LocalInlineFormContainer provides true) { Dialog(true, withDismiss = false) } }
        onNodeWithTag("dismiss").assertDoesNotExist()
        onNodeWithTag("confirm").assertIsDisplayed()
    }

    @Test
    fun `outside a sheet both show`() = runComposeUiTest {
        setContent { Dialog(null) }
        onNodeWithTag("dismiss").assertIsDisplayed()
        onNodeWithTag("confirm").assertIsDisplayed()
    }
}
