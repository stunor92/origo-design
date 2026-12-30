package no.stunor.origo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import no.stunor.origo.ui.theme.OriGoTheme

@OptIn(ExperimentalTestApi::class)
class ProfileOverviewTest {
    private val calls = mutableListOf<String>()

    private fun ComposeUiTest.show(persons: List<ProfilePerson>?) = setContent {
        OriGoTheme {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                ProfileOverview(
                    persons = persons,
                    onAddPerson = { calls += "add" },
                    settings = emptyList(),
                    account = emptyList(),
                    onLogOut = { calls += "out" },
                    onDelete = { calls += "delete" },
                    loading = false,
                )
            }
        }
    }

    @Test
    fun radeneKallerDetDeSkal() = runComposeUiTest {
        show(listOf(ProfilePerson("Kari", modifier = Modifier.testTag("kari")) { calls += "kari" }))
        onNodeWithTag("kari").performClick()
        onNodeWithTag(PROFILE_ADD_PERSON_TAG).performScrollTo().performClick()
        onNodeWithTag(PROFILE_LOG_OUT_TAG).performScrollTo().performClick()
        assertEquals(listOf("kari", "add", "out"), calls)
    }

    @Test
    fun slettingSpoerFoerst() = runComposeUiTest {
        show(emptyList())
        onNodeWithTag(PROFILE_DELETE_TAG).performScrollTo().performClick()
        assertEquals(emptyList(), calls)
        onNodeWithTag(PROFILE_DELETE_CONFIRM_TAG).performClick()
        assertEquals(listOf("delete"), calls)
    }

    @Test
    fun utenPersonerKanManIkkeLeggeTil() = runComposeUiTest {
        show(null)
        onNodeWithTag(PROFILE_ADD_PERSON_TAG).assertDoesNotExist()
        onNodeWithTag(PROFILE_LOG_OUT_TAG).assertExists()
    }
}
