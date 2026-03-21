package dev.wntrmute.exo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wntrmute.exo.model.AppState
import dev.wntrmute.exo.model.SearchResult
import dev.wntrmute.exo.model.ViewMode

/**
 * Contextual main panel that changes based on the current view mode:
 * artifact detail, note editor, search results, catalog, or graph.
 */
@Composable
fun MainPanel(state: AppState, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(16.dp)) {
        when (state.viewMode) {
            ViewMode.ARTIFACT_DETAIL -> ArtifactDetailView(state.selectedId)
            ViewMode.NOTE_EDITOR -> NoteEditorView(state.selectedId)
            ViewMode.SEARCH_RESULTS -> SearchResultsView(state.searchResults)
            ViewMode.CATALOG -> CatalogView()
            ViewMode.GRAPH -> GraphView()
        }
    }
}

@Composable
fun ArtifactDetailView(artifactId: String) {
    Column {
        Text("Artifact Detail", style = MaterialTheme.typography.headlineSmall)
        if (artifactId.isNotEmpty()) {
            Text("ID: $artifactId", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Citation, snapshot history, and blob preview will appear here.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            Text("Select an artifact from the sidebar.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun NoteEditorView(nodeId: String) {
    Column {
        Text("Note Editor", style = MaterialTheme.typography.headlineSmall)
        if (nodeId.isNotEmpty()) {
            Text("Node: $nodeId", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Cell-based editor (markdown, code blocks) will appear here.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            Text(
                "Select a note from the sidebar or press Ctrl+L to create one.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
fun SearchResultsView(results: List<SearchResult>) {
    Column {
        Text("Search Results", style = MaterialTheme.typography.headlineSmall)
        if (results.isEmpty()) {
            Text("No results.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn {
                items(results) { result ->
                    SearchResultCard(result)
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(result: SearchResult) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(result.title, fontWeight = FontWeight.Bold)
            Text("${result.type} — ${result.id}", style = MaterialTheme.typography.bodySmall)
            if (result.snippet.isNotEmpty()) {
                Text(result.snippet, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun CatalogView() {
    Column {
        Text("Catalog", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Artifacts needing tags, categories, or node attachment will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
fun GraphView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Graph View", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Visual node graph (Obsidian-style) will render here.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
