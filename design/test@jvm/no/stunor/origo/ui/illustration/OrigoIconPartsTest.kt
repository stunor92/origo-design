package no.stunor.origo.ui.illustration

import no.stunor.origo.ui.icons.OrigoIcons
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Leiebrikketegningen farger brikka del for del: kroppen i blekk og bølgene i oransje. Delene leses fra
 * `OrigoIcons.Chip` i den rekkefølgen ikonet bygges, så et ikon som får en sti til eller mister en, må
 * fanges her før tegningen farger feil del.
 *
 * Bare på JVM: testen lager ekte stier, og i Androids enhetstester er `android.graphics.Path` en tom
 * stubb («not mocked»). Koden er felles, så JVM-en dekker den.
 */
class OrigoIconPartsTest {
    @Test fun `brikka har kropp bolger og prikk`() {
        val parts = chipParts(OrigoIcons.Chip)
        assertEquals(3, parts.body.size)
        assertEquals(2, parts.waves.size)
        assertFalse(parts.dot.getBounds().isEmpty)
    }

    @Test fun `ikonene har like mange streker som tegningen farger`() {
        assertEquals(6, iconPaths(OrigoIcons.Chip).size)
        assertEquals(4, iconPaths(OrigoIcons.Fees).size)
    }
}
