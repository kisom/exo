package dev.wntrmute.exo.model

import kotlin.test.Test
import kotlin.test.assertEquals

class SearchResultTest {
    @Test
    fun `search result data class works`() {
        val result = SearchResult(
            id = "abc-123",
            title = "A Paper",
            type = "artifact",
            snippet = "...relevant text...",
        )
        assertEquals("abc-123", result.id)
        assertEquals("A Paper", result.title)
        assertEquals("artifact", result.type)
        assertEquals("...relevant text...", result.snippet)
    }

    @Test
    fun `search result default snippet is empty`() {
        val result = SearchResult(id = "1", title = "T", type = "note")
        assertEquals("", result.snippet)
    }

    @Test
    fun `view mode enum covers all cases`() {
        val modes = ViewMode.entries
        assertEquals(5, modes.size)
    }
}
