package no.stunor.origo.ui.web

import no.stunor.origo.ui.theme.OriBrand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebEnvironmentTest {
    @Test
    fun `a host that starts with test is the test environment`() {
        assertTrue(isTestHost("test.ori-go.app"))
        assertTrue(isTestHost("TEST.ori-go.app"))
        assertFalse(isTestHost("ori-go.app"))
        assertFalse(isTestHost("drive-app-staging.up.railway.app"))
        assertFalse(isTestHost("localhost"))
    }

    @Test
    fun `a tool in the test environment is in the test environment too`() {
        assertTrue(isTestHost("maps.test.ori-go.app"))
        assertFalse(isTestHost("maps.ori-go.app"))
        assertFalse(isTestHost("contest.ori-go.app"))
        assertFalse(isTestHost("drive-app-test.up.railway.app"))
        assertEquals("https://test.ori-go.app", inEnvironmentOf("https://ori-go.app", "organiser.test.ori-go.app"))
    }

    @Test
    fun `in the test environment the other apps get test in their address`() {
        assertEquals("https://maps.test.ori-go.app/maps/1", inEnvironmentOf("https://maps.ori-go.app/maps/1", "drive.test.ori-go.app"))
        assertEquals("https://course.test.ori-go.app/?fil=2", inEnvironmentOf("https://course.ori-go.app/?fil=2", "test.ori-go.app"))
    }

    @Test
    fun `in production and elsewhere the address stays as it is`() {
        assertEquals("https://maps.ori-go.app", inEnvironmentOf("https://maps.ori-go.app", "drive.ori-go.app"))
        assertEquals("https://maps.ori-go.app", inEnvironmentOf("https://maps.ori-go.app", "localhost"))
    }

    @Test
    fun `an address already in the test environment or not on the web is not changed`() {
        assertEquals("https://maps.test.ori-go.app", inEnvironmentOf("https://maps.test.ori-go.app", "drive.test.ori-go.app"))
        assertEquals("/help", inEnvironmentOf("/help", "drive.test.ori-go.app"))
    }

    @Test
    fun `the app switcher in the test environment opens the test apps`() {
        val apps = OriApps.forHost("maps.test.ori-go.app").associateBy { it.brand }
        assertEquals("https://test.ori-go.app", apps.getValue(OriBrand.OriGo).url)
        assertEquals("https://drive.test.ori-go.app", apps.getValue(OriBrand.Drive).url)
        assertEquals("https://organiser.test.ori-go.app", apps.getValue(OriBrand.Organiser).url)
        assertEquals(OriApps.all, OriApps.forHost("maps.ori-go.app"))
    }
}
