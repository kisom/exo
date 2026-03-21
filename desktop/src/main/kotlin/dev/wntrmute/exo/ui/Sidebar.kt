package dev.wntrmute.exo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.wntrmute.exo.model.TreeEntry

/**
 * Tree/outline sidebar showing the knowledge graph hierarchy and
 * an unlinked-artifacts section. Obsidian-style collapsible navigation.
 */
@Composable
fun Sidebar(
    entries: List<TreeEntry>,
    onSelect: (String) -> Unit,
    selectedId: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxHeight().width(280.dp),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .padding(8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Knowledge Graph",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            entries.filter { it.type != "artifact_unlinked" }.forEach { entry ->
                TreeNode(entry, onSelect, selectedId, depth = 0)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                "Unlinked Artifacts",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            entries.filter { it.type == "artifact_unlinked" }.forEach { entry ->
                TreeNode(entry, onSelect, selectedId, depth = 0)
            }
        }
    }
}

@Composable
private fun TreeNode(
    entry: TreeEntry,
    onSelect: (String) -> Unit,
    selectedId: String,
    depth: Int,
) {
    val isSelected = entry.id == selectedId
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Surface(color = bgColor, shape = MaterialTheme.shapes.small) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelect(entry.id) }
                .padding(start = (depth * 16 + 4).dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (entry.children.isNotEmpty()) {
                Icon(
                    if (entry.expanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = "toggle",
                    modifier = Modifier.clickable { entry.expanded = !entry.expanded },
                )
            } else {
                Spacer(modifier = Modifier.width(24.dp))
            }

            val icon = when (entry.type) {
                "note" -> Icons.Default.Description
                "artifact_link" -> Icons.Default.Link
                else -> Icons.AutoMirrored.Filled.Article
            }
            Icon(icon, contentDescription = entry.type)
            Spacer(modifier = Modifier.width(4.dp))
            Text(entry.name, style = MaterialTheme.typography.bodyMedium)
        }
    }

    if (entry.expanded) {
        entry.children.forEach { child ->
            TreeNode(child, onSelect, selectedId, depth + 1)
        }
    }
}
