package no.stunor.origo.ui.web

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import no.stunor.origo.ui.icons.OrigoIcons
import no.stunor.origo.ui.theme.OriBrand
import no.stunor.origo.ui.theme.OriGoTheme

/** Forsiden: bildet, punktene og kortet, før og etter innlogging, på bred og smal skjerm. Tag-påstander, aldri tekst. */
@OptIn(ExperimentalTestApi::class)
class WebLandingTest {

    private fun ComposeUiTest.show(
        width: Dp,
        testEnvironment: Boolean = false,
        signedIn: Boolean = false,
        beta: Boolean = false,
        aside: Boolean = false,
    ) = setContent {
        OriGoTheme(darkTheme = false, brand = OriBrand.Maps) {
            CompositionLocalProvider(LocalWebBeta provides beta) {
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
                        extra = if (aside) ({ Text("Lista", Modifier.testTag("extra")) }) else null,
                        aside = if (aside) ({ Text("Lagring", Modifier.testTag("aside")) }) else null,
                    )
                }
            }
        }
    }

    @Test
    fun kortetUtenInnholdStårPåPlassenTilKortetVedSidenAv() = runComposeUiTest {
        setContent {
            OriGoTheme(darkTheme = false, brand = OriBrand.Maps) {
                Box(Modifier.requiredWidth(1000.dp)) {
                    WebLanding(title = "Kartarkivet", prompt = { Text("Hvem er du?", Modifier.testTag("prompt")) })
                }
            }
        }
        onNodeWithTag("prompt").assertIsDisplayed()
        onAllNodesWithTag(WEB_LANDING_SIGN_IN_TAG).assertCountEquals(0)
    }

    @Test
    fun detUnderKortetStårIHøyreSpaltePåBredSkjerm() = runComposeUiTest {
        show(width = 1000.dp, signedIn = true, aside = true)
        val panel = onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).getBoundsInRoot()
        val aside = onNodeWithTag("aside").getBoundsInRoot()
        assertEquals(panel.left, aside.left)
        assertEquals(24f, (aside.top - panel.bottom).value, 1f)
    }

    @Test
    fun detUnderKortetStårSistPåSmalSkjerm() = runComposeUiTest {
        show(width = 390.dp, signedIn = true, aside = true)
        val extra = onNodeWithTag("extra").getBoundsInRoot()
        assertTrue(onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).getBoundsInRoot().bottom < extra.top)
        assertTrue(onNodeWithTag("aside").getBoundsInRoot().top > extra.bottom)
    }

    @Test
    fun betaStårVedLogoenIBildet() = runComposeUiTest {
        show(width = 1000.dp, beta = true)
        onNodeWithTag(WEB_BETA_TAG, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun ingenBetaUtenforBeta() = runComposeUiTest {
        show(width = 1000.dp)
        onAllNodesWithTag(WEB_BETA_TAG).assertCountEquals(0)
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

    private fun ComposeUiTest.showWithBackdrop(width: Dp, seen: (PaddingValues) -> Unit) = setContent {
        OriGoTheme(darkTheme = false, brand = OriBrand.Maps) {
            Box(Modifier.requiredWidth(width)) {
                WebLanding(
                    title = "Kartarkivet for o-klubben",
                    intro = "",
                    features = emptyList(),
                    panelTitle = "Klubbene dine",
                    panel = { Text("Klubbene") },
                    signedIn = true,
                    extra = { Box(Modifier.size(width = 100.dp, height = 60.dp).testTag("extra")) },
                    backdrop = { padding ->
                        seen(padding)
                        Box(Modifier.fillMaxSize().testTag("backdrop"))
                    },
                )
            }
        }
    }

    @Test
    fun bakteppetFyllerFlatenOgKortetDekkerHoeyreDel() = runComposeUiTest {
        var padding: PaddingValues? = null
        showWithBackdrop(width = 1200.dp) { padding = it }
        onNodeWithTag("backdrop").assertIsDisplayed()
        onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).assertIsDisplayed()
        // 100 dp på hver side av innholdet (1000 dp), og 16 dp innrykk; kortet (400 dp) og luft til høyre.
        val seen = padding!!
        assertEquals(116.dp, seen.calculateLeftPadding(LayoutDirection.Ltr))
        assertEquals(116.dp + 448.dp, seen.calculateRightPadding(LayoutDirection.Ltr))
        // Flaten når ned til bunnen av vinduet.
        val window = onRoot().getBoundsInRoot().bottom
        val bottom = onNodeWithTag("backdrop").getBoundsInRoot().bottom
        assertTrue((window - bottom).value in -1f..1f, "vinduet $window, flaten $bottom")
    }

    @Test
    fun detSomLiggerOverBakteppetTilVenstreRykkerUtsnittetNed() = runComposeUiTest {
        var padding: PaddingValues? = null
        showWithBackdrop(width = 1200.dp) { padding = it }
        onNodeWithTag("extra").assertIsDisplayed()
        // 24 dp luft over, de 60 dp, og 24 dp under.
        assertEquals(108.dp, padding!!.calculateTopPadding())
        // Og minst 360 dp fritt under, også der vinduet er lavere.
        val backdrop = onNodeWithTag("backdrop").getBoundsInRoot()
        val height = backdrop.bottom - backdrop.top
        assertTrue(height - 108.dp >= 359.dp, "flaten $height")
    }

    @Test
    fun paaSmalSkjermStaarBakteppetUnderKortet() = runComposeUiTest {
        showWithBackdrop(width = 390.dp) {}
        val panel = onNodeWithTag(WEB_LANDING_SIGN_IN_TAG).getBoundsInRoot()
        val backdrop = onNodeWithTag("backdrop").getBoundsInRoot()
        assertTrue(backdrop.top >= panel.bottom, "kortet ${panel.bottom}, flaten ${backdrop.top}")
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
