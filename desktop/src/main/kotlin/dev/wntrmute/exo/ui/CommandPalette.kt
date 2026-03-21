package dev.wntrmute.exo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/** Action available in the command palette. */
data class PaletteAction(
    val name: String,
    val description: String,
    val action: () -> Unit,
)

/**
 * IntelliJ-style command palette (Ctrl+Shift+A) for quick actions:
 * create note, import artifact, search, switch views, manage tags.
 */
@Composable
fun CommandPalette(
    actions: List<PaletteAction>,
    onDismiss: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    val filtered = actions.filter {
        it.name.contains(filter, ignoreCase = true) ||
            it.description.contains(filter, ignoreCase = true)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = filter,
                    onValueChange = { filter = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Type a command...") },
                    singleLine = true,
                )

                filtered.forEach { action ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                action.action()
                                onDismiss()
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        Text(action.name, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            action.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
