package no.stunor.origo.ui.components.image

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ImageTypeTest {
    private fun bytes(vararg head: Int, size: Int = 64) = ByteArray(size) { head.getOrElse(it) { 0 }.toByte() }

    @Test
    fun `png jpeg and webp are recognised by their first bytes`() {
        assertEquals("image/png", imageMimeType(bytes(0x89, 0x50, 0x4E, 0x47)))
        assertEquals("image/jpeg", imageMimeType(bytes(0xFF, 0xD8, 0xFF, 0xE0)))
        assertEquals("image/webp", imageMimeType(bytes(0x52, 0x49, 0x46, 0x46, 0, 0, 0, 0, 0x57, 0x45, 0x42, 0x50)))
    }

    @Test
    fun `other files and files that are too short are not images`() {
        assertNull(imageMimeType(bytes(0x47, 0x49, 0x46, 0x38)))
        assertNull(imageMimeType(bytes(0x52, 0x49, 0x46, 0x46, 0, 0, 0, 0, 0x57, 0x41, 0x56, 0x45)))
        assertNull(imageMimeType(bytes(0x52, 0x49, 0x46, 0x46, size = 8)))
        assertNull(imageMimeType(ByteArray(0)))
        assertNull(imageOrNull(null))
    }
}
