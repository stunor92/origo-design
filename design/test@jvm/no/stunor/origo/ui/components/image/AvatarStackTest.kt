package no.stunor.origo.ui.components.image

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import no.stunor.origo.ui.theme.OriGoTheme
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AvatarStackTest {
    private fun avatars(count: Int) = List(count) { StackedAvatar(null, "Person $it") }

    @Test
    fun upToTheMaximumEveryoneIsShown() = runComposeUiTest {
        setContent { OriGoTheme { AvatarStack(avatars(4)) } }

        onAllNodesWithTag(AVATAR_STACK_ITEM_TAG).assertCountEquals(4)
        onAllNodesWithTag(AVATAR_STACK_MORE_TAG).assertCountEquals(0)
    }

    @Test
    fun theRestAreCounted() = runComposeUiTest {
        setContent { OriGoTheme { AvatarStack(avatars(6)) } }

        onAllNodesWithTag(AVATAR_STACK_ITEM_TAG).assertCountEquals(4)
        onNodeWithTag(AVATAR_STACK_MORE_TAG).assertIsDisplayed()
    }

    @Test
    fun aLogoThatIsMissingLeavesTheFlag() = runComposeUiTest {
        setContent { OriGoTheme { FlagLogo(logoUrl = null, countryCode = "NOR") } }

        onNodeWithTag(FLAG_LOGO_FLAG_TAG).assertIsDisplayed()
        onAllNodesWithTag(FLAG_LOGO_IMAGE_TAG).assertCountEquals(0)
    }

    @Test
    fun aLogoThatCannotBeLoadedLeavesTheFlag() = runComposeUiTest {
        setContent { OriGoTheme { FlagLogo(logoUrl = "ukjent://logo.png", countryCode = "NOR") } }

        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(FLAG_LOGO_IMAGE_TAG).fetchSemanticsNodes().isEmpty() }
        onNodeWithTag(FLAG_LOGO_FLAG_TAG).assertIsDisplayed()
    }
}
