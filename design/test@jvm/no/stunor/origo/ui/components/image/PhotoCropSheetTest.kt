package no.stunor.origo.ui.components.image

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.v2.runComposeUiTest
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PhotoCropSheetTest {

    /**
     * Ensfarget kilde til pikseltestene under: et bilde med kjent farge i HVER piksel er det som
     * gjør «midten er full styrke, hjørnet er dempet» til et utsagn om DEMPINGEN og ikke om hvilken
     * del av motivet som tilfeldigvis havnet under sirkelen. PNG og ikke JPEG, som `decoded` under
     * bruker: JPEG-ens kroma-undersampling flytter kantpiksler et par verdier, og terskelene her er
     * satt for å skille full styrke fra 45 % svart demping, ikke for å tåle kodeksstøy.
     */
    private fun filled(width: Int, height: Int, rgb: Int): DecodedImage {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.color = java.awt.Color(rgb)
        g.fillRect(0, 0, width, height)
        g.dispose()
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "png", out)
        return assertNotNull(decodeUpright(out.toByteArray()))
    }

    private fun decoded(width: Int, height: Int): DecodedImage {
        val img = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val out = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", out)
        return assertNotNull(decodeUpright(out.toByteArray()))
    }

    /**
     * Uten justering skal velgeren gi det midtstilte kvadratet. Den som er fornøyd med forslaget
     * trykker bare bruk, og skal få nøyaktig det hen så.
     */
    @Test
    fun `confirming without adjusting gives the centred square`() = runComposeUiTest {
        var chosen: CropRect? = null
        setContent {
            PhotoCropSheet(
                image = decoded(400, 300),
                wide = true,
                onConfirm = { chosen = it },
                onDismiss = {},
            )
        }

        onNodeWithTag("photo-crop-confirm").performClick()

        assertEquals(CropRect(50, 0, 300), chosen)
    }

    /**
     * Avbryt skal ikke laste opp noe. Det er den eneste veien tilbake for den som oppdaget at
     * hen valgte feil fil.
     */
    @Test
    fun `cancelling chooses nothing`() = runComposeUiTest {
        var chosen: CropRect? = null
        var dismissed = false
        setContent {
            PhotoCropSheet(
                image = decoded(400, 300),
                wide = true,
                onConfirm = { chosen = it },
                onDismiss = { dismissed = true },
            )
        }

        onNodeWithTag("photo-crop-cancel").performClick()

        assertNull(chosen)
        assertEquals(true, dismissed)
    }

    /**
     * «confirming without adjusting» over beviser ikke at Canvas-en faktisk ble målt: en stille
     * fallback som aldri setter `viewport`/`scale` gir det samme midtstilte kvadratet, siden begge
     * stiene lander på `CropRect(50, 0, 300)` for et 400×300-bilde. Denne testen panorerer et ekte
     * pekerdrag over flata og krever et ANNET resultat — det er den eneste måten å skille den ekte
     * målte stien fra fallbacken på i en Compose-test.
     *
     * Draget er 400 px mot høyre, langt forbi klemmegrensa (som uansett er under bredden på selve
     * flata), slik at forskyvningen alltid metter seg på klemmekanten `x=0` uansett hvor mye av
     * draget touch-slop-deteksjonen spiser først — resultatet blir dermed eksakt og
     * tetthetsuavhengig, ikke en verdi som avhenger av nøyaktig antall piksler som kom gjennom.
     */
    @Test
    fun `panning the canvas moves the crop away from the centred square`() = runComposeUiTest {
        var chosen: CropRect? = null
        setContent {
            PhotoCropSheet(
                image = decoded(400, 300),
                wide = true,
                onConfirm = { chosen = it },
                onDismiss = {},
            )
        }

        onNodeWithTag("photo-crop-canvas").performTouchInput {
            swipe(start = center, end = center + Offset(400f, 0f), durationMillis = 200)
        }
        onNodeWithTag("photo-crop-confirm").performClick()

        assertEquals(CropRect(x = 0, y = 0, side = 300), chosen)
    }

    /**
     * «panning the canvas» over drar 400 px — langt forbi klemmegrensa (~93 px ved denne flatens
     * tetthet og bilde) — nettopp for å garantere metning. Det gjør den testen svak på to vis: den
     * pinner ikke en midtre `recentredOffset`/`cropRectFrom`-verdi (en feil i selve
     * zoom/pan-formelen ville fremdeles kunne gi `x = 0` ved metning), og den kan IKKE skille en
     * riktig `clampOffset` fra en helt fjernet en for selve metningen — uklemt blir `offset.x ≈ 353`
     * for det draget, og `cropRectFrom`s EGEN `coerceIn(0, ...)` klemmer `x` til 0 uansett, samme
     * resultat som med `clampOffset` på plass.
     *
     * Denne testen retter det første: et kortere drag, godt innenfor klemmegrensa, krever et
     * resultat strengt MELLOM det midtstilte forslaget (`x = 50`, se «confirming without
     * adjusting») og den mettede klemmekanten (`x = 0`, se testen over). Verifisert med en
     * mutasjonstest (fjernet `+ centre`-ledd i `recentredOffset`): begge de nye testene i denne
     * runden slo rødt, se `sdd/task-5-report.md`.
     *
     * Den retter IKKE det andre. Et fullstendig fjernet `clampOffset` ble verifisert (mutasjonstest,
     * samme rapport) å slippe gjennom akkurat DENNE testen også, siden gesten her aldri forlater det
     * gyldige området i utgangspunktet — klemmingen er en no-op enten den er der eller ikke. Testen
     * under tetter det hullet.
     */
    @Test
    fun `panning less than the clamp limit lands strictly between the two extremes`() = runComposeUiTest {
        var chosen: CropRect? = null
        setContent {
            PhotoCropSheet(
                image = decoded(400, 300),
                wide = true,
                onConfirm = { chosen = it },
                onDismiss = {},
            )
        }

        onNodeWithTag("photo-crop-canvas").performTouchInput {
            swipe(start = center, end = center + Offset(50f, 0f), durationMillis = 200)
        }
        onNodeWithTag("photo-crop-confirm").performClick()

        val rect = assertNotNull(chosen)
        assertEquals(0, rect.y)
        assertEquals(300, rect.side)
        assertTrue(rect.x in 1..49, "x (${rect.x}) er ikke strengt mellom 0 og 50 — se testens KDoc")
    }

    /**
     * Verken testen over eller «panning the canvas» skiller en riktig `clampOffset` fra en helt
     * fjernet en (`offset = recentredOffset(...)` uten klemming) — MÅLT ved en mutasjonstest: å
     * fjerne klemmingen lot alle daværende tester i denne fila bestå (se `sdd/task-5-report.md`).
     * Begge lander på en verdi `cropRectFrom`s EGEN klemming ville gitt uansett — enten fordi gesten
     * aldri forlater det gyldige området (testen over), eller fordi `cropRectFrom` klemmer den samme
     * kanten et uklemt offset også ville landet på («panning the canvas»).
     *
     * Denne testen metter først kanten med et stort drag (som «panning the canvas»), så drar den
     * TILBAKE et lite stykke. Med `clampOffset` på plass sto offset pinnet nøyaktig på klemmekanten
     * før det andre draget, så en liten korreksjon flytter utsnittet synlig unna kanten (`x > 0`).
     * Uten `clampOffset` har offset i stedet drevet langt forbi kanten (`≈ 353`) — en liten
     * korreksjon endrer knapt på det enorme overhenget, og `cropRectFrom`s egen klemming holder
     * resultatet på `x = 0` likevel. MÅLT: med klemmingen fjernet slår denne testen rødt
     * (`x = 0`, ikke `> 0`); med klemmingen på plass, som i koden her, er den grønn.
     */
    @Test
    fun `a small correction after saturating an edge moves the crop off that edge`() = runComposeUiTest {
        var chosen: CropRect? = null
        setContent {
            PhotoCropSheet(
                image = decoded(400, 300),
                wide = true,
                onConfirm = { chosen = it },
                onDismiss = {},
            )
        }

        onNodeWithTag("photo-crop-canvas").performTouchInput {
            swipe(start = center, end = center + Offset(400f, 0f), durationMillis = 200)
        }
        onNodeWithTag("photo-crop-canvas").performTouchInput {
            swipe(start = center, end = center + Offset(-20f, 0f), durationMillis = 200)
        }
        onNodeWithTag("photo-crop-confirm").performClick()

        val rect = assertNotNull(chosen)
        assertEquals(0, rect.y)
        assertEquals(300, rect.side)
        assertTrue(rect.x > 0, "x (${rect.x}) er fremdeles 0 — korreksjonen etter metning hadde ingen effekt")
    }

    @Test
    fun `the help text is shown so the circle is explained before the choice`() = runComposeUiTest {
        setContent {
            PhotoCropSheet(image = decoded(400, 300), wide = true, onConfirm = {}, onDismiss = {})
        }

        onNodeWithTag("photo-crop-help").assertIsDisplayed()
    }

    /**
     * Alle andre tester i denne fila bruker `wide = true`. `AdaptiveFormContainer`s `wide = false`-
     * gren (`ModalBottomSheet`, se `sharedUiCore/AdaptiveFormContainer.kt`) komponeres dermed aldri
     * av noen test — en feil som bare rammer den grenen (f.eks. et krasj i `ModalBottomSheet`s egen
     * oppsett) ville vært usett. Bruker `photo-crop-sheet`-taggen på selve arket, som ingen annen
     * test her leser: den er det enkleste beviset på at INNHOLDET faktisk komponerte, uansett hvilken
     * av de to containerne det satt i.
     */
    @Test
    fun `wide false composes the bottom sheet variant`() = runComposeUiTest {
        setContent {
            PhotoCropSheet(image = decoded(400, 300), wide = false, onConfirm = {}, onDismiss = {})
        }

        onNodeWithTag("photo-crop-sheet").assertIsDisplayed()
        onNodeWithTag("photo-crop-confirm").assertIsDisplayed()
    }

    /**
     * Utsnittet — det som er INNI sirkelen — skal stå i full styrke. Dette er regresjonstesten for
     * feilen der det i stedet forsvant helt: scrim-en var et heldekkende rektangel etterfulgt av en
     * `BlendMode.Clear`-sirkel, og Clear visket ut alt som lå i laget under sirkelen, bildet selv
     * inkludert. Brukeren satt igjen med et tomt hull ned til arkets bakgrunn nøyaktig der hen
     * skulle se hva som ble med.
     *
     * Pinnes på pikselnivå, ikke på tegnekallene: en påstand om at «det tegnes en scrim» ville
     * bestått med Clear-varianten også — det var nettopp rekkefølgen og blandemodusen, ikke
     * tegnekallenes tilstedeværelse, som var feil. Grønn- og blåkanalen er med i påstanden fordi
     * arkets bakgrunn (lys) og full styrke rød (kilden her) begge har høy rødkanal; det er de to
     * andre kanalene som skiller dem.
     */
    @Test
    fun `the circle shows the image at full strength`() = runComposeUiTest {
        setContent {
            PhotoCropSheet(
                image = filled(400, 400, 0xFF0000),
                wide = true,
                onConfirm = {},
                onDismiss = {},
            )
        }

        val pixels = onNodeWithTag("photo-crop-canvas").captureToImage().toPixelMap()
        val centre = pixels[pixels.width / 2, pixels.height / 2]

        assertTrue(centre.red > 0.9f, "midten er ikke full styrke rød (red=${centre.red})")
        assertTrue(
            centre.green < 0.1f && centre.blue < 0.1f,
            "midten viser noe annet enn bildet – trolig arkets bakgrunn gjennom et hull " +
                "(green=${centre.green}, blue=${centre.blue})",
        )
    }

    /**
     * Motstykket: alt UTENFOR sirkelen skal være tonet ned, ikke borte og ikke i full styrke.
     * Dempingen er det som gjør sirkelen lesbar som «dette blir profilbildet ditt» mens hjørnene
     * fremdeles viser nok av motivet til å justere utsnittet etter.
     *
     * Hjørnepikselen leses noen piksler inn fra kanten: nøyaktig (0, 0) er den ene pikselen et
     * kantutjevnet klipp har mest å si for, og testen handler ikke om kantbehandling.
     */
    @Test
    fun `outside the circle is dimmed but still visible`() = runComposeUiTest {
        setContent {
            PhotoCropSheet(
                image = filled(400, 400, 0xFF0000),
                wide = true,
                onConfirm = {},
                onDismiss = {},
            )
        }

        val pixels = onNodeWithTag("photo-crop-canvas").captureToImage().toPixelMap()
        val corner = pixels[4, 4]
        val centre = pixels[pixels.width / 2, pixels.height / 2]

        assertTrue(
            corner.red < centre.red,
            "hjørnet (red=${corner.red}) er ikke dempet i forhold til midten (red=${centre.red})",
        )
        assertTrue(
            corner.red > 0.2f,
            "hjørnet er så mørkt at motivet ikke lenger er lesbart (red=${corner.red})",
        )
    }
}
