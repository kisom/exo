package dev.wntrmute.exo.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppStateTest {
    @Test
    fun `initial state has sensible defaults`() {
        val state = AppState()
        assertEquals(ViewMode.CATALOG, state.viewMode)
        assertEquals("", state.selectedId)
        assertTrue(state.sidebarTree.isEmpty())
        assertTrue(state.tags.isEmpty())
        assertTrue(state.categories.isEmpty())
        assertEquals("", state.searchQuery)
        assertTrue(state.searchResults.isEmpty())
        assertFalse(state.commandPaletteOpen)
        assertFalse(state.connected)
        assertEquals("Disconnected", state.statusMessage)
    }

    @Test
    fun `view mode can be changed`() {
        val state = AppState()
        state.viewMode = ViewMode.NOTE_EDITOR
        assertEquals(ViewMode.NOTE_EDITOR, state.viewMode)
    }

    @Test
    fun `sidebar tree entries can be added`() {
        val state = AppState()
        state.sidebarTree.add(
            TreeEntry(id = "1", name = "Root", type = "note")
        )
        assertEquals(1, state.sidebarTree.size)
        assertEquals("Root", state.sidebarTree[0].name)
    }

    @Test
    fun `tree entry children work`() {
        val parent = TreeEntry(id = "p1", name = "Parent", type = "note")
        val child = TreeEntry(id = "c1", name = "Child", type = "note", parentId = "p1")
        parent.children.add(child)

        assertEquals(1, parent.children.size)
        assertEquals("p1", parent.children[0].parentId)
    }

    @Test
    fun `search results can be populated`() {
        val state = AppState()
        state.searchResults.add(
            SearchResult(id = "a1", title = "Test Article", type = "artifact")
        )
        assertEquals(1, state.searchResults.size)
        assertEquals("artifact", state.searchResults[0].type)
    }

    @Test
    fun `command palette toggle works`() {
        val state = AppState()
        assertFalse(state.commandPaletteOpen)
        state.commandPaletteOpen = true
        assertTrue(state.commandPaletteOpen)
    }
}
