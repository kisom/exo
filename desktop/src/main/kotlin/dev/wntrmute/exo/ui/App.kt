package dev.wntrmute.exo.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.wntrmute.exo.model.AppState
import dev.wntrmute.exo.model.TreeEntry
import dev.wntrmute.exo.model.ViewMode

/**
 * Root composable: Obsidian-style layout with sidebar, search bar,
 * contextual main panel, and status bar.
 */
@Composable
fun App(state: AppState) {
    val paletteActions = remember { buildPaletteActions(state) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            bottomBar = { StatusBar(state.statusMessage) }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                SearchBar(
                    query = state.searchQuery,
                    onQueryChange = { state.searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                )
                Row(modifier = Modifier.weight(1f)) {
                    Sidebar(
                        entries = state.sidebarTree,
                        onSelect = { id -> handleSidebarSelect(state, id) },
                        selectedId = state.selectedId,
                    )
                    MainPanel(state, modifier = Modifier.weight(1f))
                }
            }
            if (state.commandPaletteOpen) {
                CommandPalette(paletteActions) { state.commandPaletteOpen = false }
            }
        }
    }
}

@Composable
private fun StatusBar(message: String) {
    BottomAppBar {
        Text(
            message,
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun handleSidebarSelect(state: AppState, id: String) {
    state.selectedId = id
    val entry = state.sidebarTree.flattenTree().find { it.id == id }
    state.viewMode = when (entry?.type) {
        "note" -> ViewMode.NOTE_EDITOR
        "artifact_link", "artifact_unlinked" -> ViewMode.ARTIFACT_DETAIL
        else -> ViewMode.CATALOG
    }
}

private fun buildPaletteActions(state: AppState) = listOf(
    PaletteAction("Create Note", "Create a new knowledge graph note") {
        state.viewMode = ViewMode.NOTE_EDITOR
        state.selectedId = ""
    },
    PaletteAction("Import Artifact", "Import a document into the repository") {
        state.viewMode = ViewMode.ARTIFACT_DETAIL
    },
    PaletteAction("Search", "Open unified search") {
        state.viewMode = ViewMode.SEARCH_RESULTS
    },
    PaletteAction("Show Catalog", "View artifacts needing attention") {
        state.viewMode = ViewMode.CATALOG
    },
    PaletteAction("Show Graph", "Open the graph visualization") {
        state.viewMode = ViewMode.GRAPH
    },
)

private fun List<TreeEntry>.flattenTree(): List<TreeEntry> {
    val result = mutableListOf<TreeEntry>()
    for (entry in this) {
        result.add(entry)
        result.addAll(entry.children.flattenTree())
    }
    return result
}
