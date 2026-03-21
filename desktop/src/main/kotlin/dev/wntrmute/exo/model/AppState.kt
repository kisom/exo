package dev.wntrmute.exo.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Represents which view is currently active in the main panel. */
enum class ViewMode {
    ARTIFACT_DETAIL,
    NOTE_EDITOR,
    SEARCH_RESULTS,
    CATALOG,
    GRAPH,
}

/** A sidebar tree entry (node or artifact). */
data class TreeEntry(
    val id: String,
    val name: String,
    val type: String, // "note", "artifact_link", "artifact_unlinked"
    val children: MutableList<TreeEntry> = mutableListOf(),
    val parentId: String = "",
    var expanded: Boolean = false,
)

/** Search result from the unified search. */
data class SearchResult(
    val id: String,
    val title: String,
    val type: String, // "artifact", "note", "cell"
    val snippet: String = "",
)

/** Observable application state driving the Compose UI. */
class AppState {
    /** Current view in the main panel. */
    var viewMode by mutableStateOf(ViewMode.CATALOG)

    /** ID of the currently selected artifact or node. */
    var selectedId by mutableStateOf("")

    /** Sidebar tree entries (knowledge graph hierarchy + unlinked artifacts). */
    val sidebarTree = mutableStateListOf<TreeEntry>()

    /** Tags in the shared pool. */
    val tags = mutableStateListOf<String>()

    /** Categories in the shared pool. */
    val categories = mutableStateListOf<String>()

    /** Current search query. */
    var searchQuery by mutableStateOf("")

    /** Search results. */
    val searchResults = mutableStateListOf<SearchResult>()

    /** Whether the command palette is open. */
    var commandPaletteOpen by mutableStateOf(false)

    /** Connection status. */
    var connected by mutableStateOf(false)

    /** Status message shown in the bottom bar. */
    var statusMessage by mutableStateOf("Disconnected")
}
