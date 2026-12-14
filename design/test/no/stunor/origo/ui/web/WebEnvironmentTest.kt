package no.stunor.origo.ui.web

import no.stunor.origo.ui.theme.OriBrand
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebEnvironmentTest {
    @Test
    fun `a host that starts with test is the test environment`() {
        assertTrue(isTestHost("test.ori-drive.app"))
        assertTrue(isTestHost("TEST.ori-map.app"))
        assertFalse(isTestHost("ori-drive.app"))
        assertFalse(isTestHost("drive-app-staging.up.railway.app"))
        assertFalse(isTestHost("localhost"))
    }

    @Test
    fun `a sub-app of a test host is in the test environment too`() {
        assertTrue(isTestHost("admin.test.ori-go.app"))
        assertFalse(isTestHost("admin.ori-go.app"))
        assertFalse(isTestHost("contest.ori-go.app"))
        assertFalse(isTestHost("drive-app-test.up.railway.app"))
        assertEquals("https://test.ori-map.app", inEnvironmentOf("https://ori-map.app", "admin.test.ori-go.app"))
    }

    @Test
    fun `in the test environment the other apps get test in front of their address`() {
        assertEquals("https://test.ori-map.app/maps/1", inEnvironmentOf("https://ori-map.app/maps/1", "test.ori-drive.app"))
        assertEquals("https://test.ori-course.app/?fil=2", inEnvironmentOf("https://ori-course.app/?fil=2", "test.ori-drive.app"))
    }

    @Test
    fun `in production and elsewhere the address stays as it is`() {
        assertEquals("https://ori-map.app", inEnvironmentOf("https://ori-map.app", "ori-drive.app"))
        assertEquals("https://ori-map.app", inEnvironmentOf("https://ori-map.app", "localhost"))
    }

    @Test
    fun `an address already in the test environment or not on the web is not changed`() {
        assertEquals("https://test.ori-map.app", inEnvironmentOf("https://test.ori-map.app", "test.ori-drive.app"))
        assertEquals("/help", inEnvironmentOf("/help", "test.ori-drive.app"))
    }

    @Test
    fun `the app switcher in the test environment opens the test apps`() {
        val apps = OriApps.forHost("test.ori-map.app").associateBy { it.brand }
        assertEquals("https://test.ori-go.app", apps.getValue(OriBrand.OriGo).url)
        assertEquals("https://test.ori-drive.app", apps.getValue(OriBrand.OriDrive).url)
        assertEquals("https://admin.test.ori-go.app", apps.getValue(OriBrand.OriOrganiser).url)
        assertEquals(OriApps.all, OriApps.forHost("ori-map.app"))
    }
}
