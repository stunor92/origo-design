package no.stunor.origo.ui.components.image

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import no.stunor.origo.ui.theme.OriGoTheme
import kotlin.test.Test

/** Bildet med initialene bak. Tag-påstander, aldri tekst — se AGENTS.md. */
@OptIn(ExperimentalTestApi::class)
class ImageAvatarTest {
    @Test
    fun withoutAnAddressOnlyTheInitialsAreDrawnAndNothingIsFetched() = runComposeUiTest {
        setContent { OriGoTheme { ImageAvatar(imageUrl = null, name = "Kari Nordmann") } }

        onNodeWithTag(IMAGE_AVATAR_INITIALS_TAG).assertIsDisplayed()
        onAllNodesWithTag(IMAGE_AVATAR_IMAGE_TAG).assertCountEquals(0)
    }

    @Test
    fun aBlankAddressIsNoAddress() = runComposeUiTest {
        setContent { OriGoTheme { ImageAvatar(imageUrl = "  ", name = "IL Tyrving", shape = ImageAvatarShape.Logo) } }

        onNodeWithTag(IMAGE_AVATAR_INITIALS_TAG).assertIsDisplayed()
        onAllNodesWithTag(IMAGE_AVATAR_IMAGE_TAG).assertCountEquals(0)
    }

    @Test
    fun theInitialsStandInWhileTheImageLoads() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { OriGoTheme { ImageAvatar(imageUrl = "https://example.invalid/bilde.png", name = "Kari Nordmann") } }

        onNodeWithTag(IMAGE_AVATAR_IMAGE_TAG).assertExists()
        onNodeWithTag(IMAGE_AVATAR_INITIALS_TAG).assertIsDisplayed()
    }

    @Test
    fun anImageThatCannotBeLoadedLeavesTheInitials() = runComposeUiTest {
        // Ingen henter kan lese adressen, så Coil feiler uten nettverk, som en 404 fra bøtta.
        setContent { OriGoTheme { ImageAvatar(imageUrl = "ukjent://bilde.png", name = "Kari Nordmann") } }

        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(IMAGE_AVATAR_IMAGE_TAG).fetchSemanticsNodes().isEmpty() }
        onNodeWithTag(IMAGE_AVATAR_INITIALS_TAG).assertIsDisplayed()
    }
}
