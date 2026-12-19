package no.stunor.origo.ui.web

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebBetaTest {
    @Test
    fun aVersionBeforeOneIsBeta() {
        assertTrue(isBetaVersion("0.15.0"))
        assertTrue(isBetaVersion("0.1.0"))
        assertTrue(isBetaVersion(" 0.8.0 "))
    }

    @Test
    fun aVersionFromOneIsNotBeta() {
        assertFalse(isBetaVersion("1.0.0"))
        assertFalse(isBetaVersion("2.3.1"))
        assertFalse(isBetaVersion("10.0.0"))
    }

    @Test
    fun anUnreadableVersionIsNotBeta() {
        assertFalse(isBetaVersion(""))
        assertFalse(isBetaVersion("dev"))
    }
}
