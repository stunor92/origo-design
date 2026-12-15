package no.stunor.origo.ui.web

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

/** Forsiden: bildet, punktene og kortet, før og etter innlogging, på bred og smal skjerm. Tag-påstander, aldri tekst. */
@OptIn(ExperimentalTestApi::class)
class WebLandingTest {

    private fun ComposeUiTest.show(width: Dp, testEnvironment: Boolean = false, signedIn: Boolean = false) = setContent {
        OriGoTheme(darkTheme = false, brand = OriBrand.Maps) {
            // requiredWidth: testvinduet (1024 px) ville ellers strukket en vanlig width. Høyden er vinduets.
            Box(Modifier.requiredWidth(width)) {
                WebLanding(
                    title = "Kartarkivet for o-klubben",
                    intro = "Last opp kartene og hold styr på versjonene.",
                    features = listOf(
                        WebLandingFeature(OrigoIcons.ChangeLog, "Alle versjoner", "Ingen fil overskrives."),
                        WebLandingFeature(OrigoIcons.Lock, "Sjekk ut og inn", "Ingen tegner over hverandre."),
                        WebLandingFeature(OrigoIcons.Shield, "Daglig backup", "En kopi hos en annen leverandør."),
                    ),
                    panelTitle = "Logg inn",
                    panel = { Text("Innlogging") },
                    testEnvironment = testEnvironment,
                    signedIn = signedIn,
                    links = listOf(WebLandingLink("App Store", {})),
                )
            }
        }
    }

    @Test
    fun bredSkjermViserBildetLogoenOgInnloggingen() = runComposeUiTest {
        show(width = 1000.dp)
        onNodeWithTag(WEB_LANDING_HERO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_LOGO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).assertIsDisplayed()
        onAllNodesWithTag(WEB_LANDING_FEATURE_TAG).assertCountEquals(3)
    }

    @Test
    fun smalSkjermHarLogoenBareIToppmenyen() = runComposeUiTest {
        show(width = 390.dp)
        onNodeWithTag(WEB_LANDING_HERO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_LOGO_TAG).assertDoesNotExist()
        onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).assertIsDisplayed()
    }

    @Test
    fun foerInnloggingViserIntroenOgPunktene() = runComposeUiTest {
        show(width = 1000.dp)
        onNodeWithTag(WEB_LANDING_INTRO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_LINK_TAG).assertIsDisplayed()
    }

    @Test
    fun innloggetErBildetLavtUtenIntroOgPunkter() = runComposeUiTest {
        show(width = 1000.dp, signedIn = true)
        onNodeWithTag(WEB_LANDING_HERO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_LOGO_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_INTRO_TAG).assertDoesNotExist()
        onAllNodesWithTag(WEB_LANDING_FEATURE_TAG).assertCountEquals(0)
        onNodeWithTag(WEB_LANDING_LINK_TAG).assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).assertIsDisplayed()
    }

    @Test
    fun allePlattformmerkeneKanTegnes() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false) {
                WebLanding(
                    title = "Tittel",
                    intro = "Intro",
                    features = emptyList(),
                    panelTitle = "Kort",
                    panel = {},
                    links = PlatformLogo.entries.map { WebLandingLink(it.name, {}, it.vector) },
                )
            }
        }
        onAllNodesWithTag(WEB_LANDING_LINK_TAG).assertCountEquals(PlatformLogo.entries.size)
    }

    @Test
    fun testmiljoeViserStripa() = runComposeUiTest {
        show(width = 1000.dp, testEnvironment = true)
        onNodeWithTag(WEB_TEST_ENVIRONMENT_TAG).assertIsDisplayed()
    }

    @Test
    fun produksjonHarIngenStripe() = runComposeUiTest {
        show(width = 1000.dp)
        onNodeWithTag(WEB_TEST_ENVIRONMENT_TAG).assertDoesNotExist()
    }

    /** Bildene i biblioteket er kopier av dem i `brand/bilder/`; et nytt bilde der skal også hit. */
    @Test
    fun bildeneErDeSammeSomIBrand() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "brand/bilder").isDirectory }
        val photos = mapOf("skog" to "origo", "arrangor" to "organiser", "kart" to "maps", "loype" to "course", "arkiv" to "drive")
        photos.forEach { (source, brand) ->
            assertContentEquals(
                File(root, "brand/bilder/$source.jpg").readBytes(),
                File(root, "design/composeResources/drawable/brand_photo_$brand.jpg").readBytes(),
                "brand_photo_$brand.jpg er ikke lik brand/bilder/$source.jpg",
            )
        }
    }
}
