package no.stunor.origo.ui.components.image

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * [recentredOffset] er den vanskeligste matematikken i `PhotoCropSheet.kt`, og var i fiksrunde 1
 * helt udekket av tester: `PhotoCropSheetTest` bruker bare pan-gester (`transformable`-lukningens
 * `zoomChange` er alltid `1f` i en swipe), aldri en pinch, så zoom-grenen ble aldri utøvd av noen
 * test.
 *
 * Den er også en dårlig kandidat for en Compose-test: `TransformableState`s pinch-gestdetektor har
 * sin egen touch-slop-oppførsel før zoom «låses inn», så hvor mye av en simulert
 * pinch-pekerbevegelse som faktisk blir til `zoomChange` er en implementasjonsdetalj i
 * gest-biblioteket, ikke noe denne testen bør avhenge av. Som ren funksjon er den derimot billig å
 * pinne eksakt, uten noen av de usikkerhetene.
 *
 * Hver test er regnet ut for hånd: `offset' = centre + ratio · (offset − centre) + panChange`.
 */
class RecentredOffsetTest {

    /** Vanlig zoom-inn (`ratio = 2`) rundt et senter som ikke er origo, pluss samtidig panorering. */
    @Test
    fun `zooming in around a non origin centre recentres and pans in one step`() {
        val result = recentredOffset(
            offset = Offset(-40f, -20f),
            centre = Offset(100f, 100f),
            ratio = 2f,
            panChange = Offset(5f, 5f),
        )

        assertEquals(Offset(-175f, -135f), result)
    }

    /**
     * Punktet som ligger nøyaktig i senteret skal stå i ro under zoom uansett `ratio`
     * (`(offset - centre) == Offset.Zero`, så zoomleddet forsvinner) — bare `panChange` skal
     * flytte det.
     */
    @Test
    fun `a point already at the centre is untouched by zoom - only by pan`() {
        val result = recentredOffset(
            offset = Offset(50f, 50f),
            centre = Offset(50f, 50f),
            ratio = 3f,
            panChange = Offset(10f, -4f),
        )

        assertEquals(Offset(60f, 46f), result)
    }

    /** `ratio = 1` (ingen skalaendring i dette gest-steget) skal gi ren panorering. */
    @Test
    fun `ratio of one is a pure pan`() {
        val result = recentredOffset(
            offset = Offset(30f, -20f),
            centre = Offset.Zero,
            ratio = 1f,
            panChange = Offset(5f, 5f),
        )

        assertEquals(Offset(35f, -15f), result)
    }

    /** Zoom-ut (`ratio < 1`) trekker et offset som ligger utenfor senteret nærmere det. */
    @Test
    fun `zooming out around the centre pulls the offset toward it`() {
        val result = recentredOffset(
            offset = Offset(-200f, 0f),
            centre = Offset(0f, 0f),
            ratio = 0.5f,
            panChange = Offset.Zero,
        )

        assertEquals(Offset(-100f, 0f), result)
    }
}
