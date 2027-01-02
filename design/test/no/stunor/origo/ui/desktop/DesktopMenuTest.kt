package no.stunor.origo.ui.desktop

import androidx.compose.ui.input.key.Key
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopMenuTest {
    private val done = mutableListOf<String>()

    private fun entry(name: String, shortcut: MenuShortcut, enabled: Boolean = true) =
        MenuEntry(name, shortcut, enabled = enabled) { done += name }

    private val shortcuts = MenuShortcuts().apply {
        menus = listOf(
            AppMenu(
                "Edit",
                listOf(
                    listOf(
                        entry("undo", MenuShortcut(Key.Z, "Z", ctrl = true, inBrowser = true)),
                        entry("redo", MenuShortcut(Key.Z, "Z", ctrl = true, shift = true, inBrowser = true)),
                    ),
                    listOf(
                        entry("remove", MenuShortcut(Key.Delete, "Delete", inBrowser = true)),
                        entry("delete", MenuShortcut(Key.Delete, "Delete", shift = true, inBrowser = true), enabled = false),
                        entry("save", MenuShortcut(Key.S, "S", ctrl = true)),
                    ),
                ),
            ),
        )
    }

    @Test
    fun aKeyDoesWhatItsEntryDoes() {
        assertTrue(shortcuts.press(Key.Z, ctrl = true, shift = false))
        assertTrue(shortcuts.press(Key.Z, ctrl = true, shift = true))
        assertTrue(shortcuts.press(Key.Y, ctrl = true, shift = false))
        assertTrue(shortcuts.press(Key.Backspace, ctrl = false, shift = false))
        assertEquals(listOf("undo", "redo", "redo", "remove"), done)
    }

    @Test
    fun aKeyOfNothingOrOfWhatCannotBeDoneIsLeft() {
        assertFalse(shortcuts.press(Key.Z, ctrl = false, shift = false))
        assertFalse(shortcuts.press(Key.Delete, ctrl = false, shift = true))
        assertEquals(emptyList(), done)
    }

    @Test
    fun theBrowserKeepsItsOwnKeys() {
        assertTrue(shortcuts.press(Key.S, ctrl = true, shift = false))
        val inBrowser = MenuShortcuts(browser = true).apply { menus = shortcuts.menus }
        assertFalse(inBrowser.press(Key.S, ctrl = true, shift = false))
        assertTrue(inBrowser.press(Key.Z, ctrl = true, shift = false))
    }

    @Test
    fun keysAreWrittenAsOnTheMachine() {
        val saveAs = MenuShortcut(Key.S, "S", ctrl = true, shift = true)
        assertEquals("Ctrl+Shift+S", saveAs.label(mac = false))
        assertEquals("⇧⌘S", saveAs.label(mac = true))
    }
}
