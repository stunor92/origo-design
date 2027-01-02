package no.stunor.origo.ui.illustration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class IllustrationModelTest {
    @Test fun `id-en gir samme tegning tilbake`() {
        OrigoIllustration.entries.forEach { assertEquals(it, OrigoIllustration.fromId(it.id)) }
        assertNull(OrigoIllustration.fromId("ukjent"))
        assertEquals("rental-cards", OrigoIllustration.RentalCards.id)
    }

    // Appene sender id-en videre (OriGos iOS-skall fra Swift til Kotlin), så den kan ikke endres.
    @Test fun `id-ene staar fast`() {
        assertEquals(
            listOf(
                "entries", "courses", "classes-and-courses", "forking", "start-times", "fees", "rental-cards",
                "officials", "publish", "overall", "relay-numbers", "mass-start", "free-start", "invitation",
                "files-and-maps", "start-numbers", "close-race", "settlement", "maps", "licence",
            ),
            OrigoIllustration.entries.map { it.id },
        )
    }

    @Test fun `plakatbildet viser alt`() {
        assertEquals(1f, appear(IllustrationPoster, start = LastEntrance))
        assertEquals(1f, popScale(IllustrationPoster, start = LastEntrance))
        assertEquals(1f, loopFade(IllustrationPoster))
    }

    @Test fun `plakatbildet viser klokka to - stille bjelle og byttede navnestreker`() {
        assertEquals(60f, clockHandDegrees(IllustrationPoster), 0.01f)
        assertEquals(0f, ringDegrees(IllustrationPoster))
        assertEquals(1f, rowSwap(IllustrationPoster))
    }

    @Test fun `bjella slaar ut og demper seg`() {
        assertEquals(14f, ringDegrees(0.65f), 0.01f)
        assertEquals(-14f, ringDegrees(0.7f), 0.01f)
        assertEquals(8f, ringDegrees(0.75f), 0.01f)
        assertEquals(0f, ringDegrees(0.9f))
        assertEquals(0f, rowSwap(0.1f))
        assertEquals(0f, rowSwap(1f), 0.0001f)
    }

    @Test fun `et element er skjult til det starter og falmer mot slutten`() {
        assertEquals(0f, appear(0.1f, start = 0.2f))
        assertEquals(0f, popScale(0.1f, start = 0.2f))
        assertTrue(popScale(0.2f + 0.1f, start = 0.2f) > 1f)
        assertTrue(loopFade(0.95f) < 1f)
        assertEquals(0f, loopFade(1f))
    }

    @Test fun `pengeregnet gaar i ett - slutten av loekka er starten`() {
        val start = moneyRain(0f)
        val end = moneyRain(1f)
        start.zip(end).forEach { (a, b) ->
            assertEquals(a.center.x, b.center.x, 0.01f)
            assertEquals(a.center.y, b.center.y, 0.01f)
            assertEquals(a.degrees, b.degrees, 0.01f)
            assertEquals(a.scaleX, b.scaleX, 0.01f)
        }
        assertTrue(OrigoIllustration.entries.filter { !fadesWithLoop(it) } == listOf(OrigoIllustration.Fees))
    }

    @Test fun `plakatbildet viser mynter og sedler i fall uten overlapp`() {
        val drops = moneyRain(IllustrationPoster)
        val inside = drops.filter { d ->
            d.center.x - d.reach >= 0f && d.center.x + d.reach <= 300f && d.center.y - d.reach >= 0f && d.center.y + d.reach <= 160f
        }
        assertTrue(inside.count { it.kind == MoneyKind.Note } >= 2, "for få hele sedler: $inside")
        assertTrue(inside.count { it.kind == MoneyKind.Coin } >= 4, "for få hele mynter: $inside")
        val seen = drops.filter { it.center.y + it.reach > 0f && it.center.y - it.reach < 160f }
        seen.forEachIndexed { i, a ->
            seen.drop(i + 1).forEach { b ->
                assertTrue((a.center - b.center).getDistance() > a.reach + b.reach, "$a ligger oppå $b")
            }
        }
    }

    // Jevnt fordelt over veien: bildet blir aldri tomt underveis i løkka.
    @Test fun `det regner like tett gjennom hele loekka`() {
        (0..20).map { it / 20f }.forEach { p ->
            val seen = moneyRain(p).count { it.center.y + it.reach > 0f && it.center.y - it.reach < 160f }
            assertTrue(seen >= 8, "bare $seen synlige ved p = $p")
        }
    }

    @Test fun `myntene og sedlene faller nedover`() {
        val before = moneyRain(IllustrationPoster)
        val after = moneyRain(IllustrationPoster + 0.05f)
        before.zip(after).forEach { (a, b) -> assertTrue(b.center.y > a.center.y, "$a faller ikke") }
        // Et halvt sekund senere står ikke alt likt, men alt er fortsatt der.
        assertEquals(before.size, after.size)
    }

    @Test fun `leiebrikka ligger i handa til loeperen paa plakatbildet`() {
        assertEquals(1f, rentalChipCarry(IllustrationPoster))
        assertEquals(RentalChipInHand, rentalChipPose(IllustrationPoster))
    }

    @Test fun `leiebrikka henger paa den tomme kroken naar loekka begynner`() {
        assertEquals(0f, rentalChipCarry(0f))
        assertEquals(RentalChipOnHook, rentalChipPose(0f))
        assertTrue(fadesWithLoop(OrigoIllustration.RentalCards))
    }

    @Test fun `leiebrikka gaar fra kroken til handa og blir liggende der`() {
        val path = (0..20).map { rentalChipPose(it / 20f) }
        path.zipWithNext().forEach { (a, b) -> assertTrue(b.center.x >= a.center.x, "$b går bakover") }
        assertTrue(path.any { it.center.y < RentalChipOnHook.center.y }, "brikka løftes ikke over kroken")
        assertEquals(RentalChipInHand, rentalChipPose(0.5f))
        assertEquals(RentalChipInHand, rentalChipPose(0.99f))
    }
}
