package no.stunor.origo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class PlacementIconTest {
    @Test fun `first three positions are medals`() {
        assertEquals(PlacementDisplay.Medal(1), placementDisplay(1))
        assertEquals(PlacementDisplay.Medal(2), placementDisplay(2))
        assertEquals(PlacementDisplay.Medal(3), placementDisplay(3))
    }

    @Test fun `fourth and beyond are plain numbers`() {
        assertEquals(PlacementDisplay.Number(4), placementDisplay(4))
        assertEquals(PlacementDisplay.Number(37), placementDisplay(37))
    }

    @Test fun `null position is none`() =
        assertEquals(PlacementDisplay.None, placementDisplay(null))

    @Test fun `zero or negative is none`() {
        assertEquals(PlacementDisplay.None, placementDisplay(0))
        assertEquals(PlacementDisplay.None, placementDisplay(-1))
    }
}
