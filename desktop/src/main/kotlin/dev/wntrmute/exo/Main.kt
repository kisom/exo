package dev.wntrmute.exo

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.wntrmute.exo.model.AppState
import dev.wntrmute.exo.model.ViewMode
import dev.wntrmute.exo.ui.App

fun main() = application {
    val state = AppState()

    Window(
        onCloseRequest = ::exitApplication,
        title = "kExocortex",
    ) {
        MenuBar {
            Menu("File") {
                Item("Import Artifact...", shortcut = KeyShortcut(Key.I, ctrl = true)) {
                    state.viewMode = ViewMode.ARTIFACT_DETAIL
                }
                Separator()
                Item("Exit", shortcut = KeyShortcut(Key.Q, ctrl = true)) {
                    exitApplication()
                }
            }
            Menu("Edit") {
                Item("New Note", shortcut = KeyShortcut(Key.L, ctrl = true)) {
                    state.viewMode = ViewMode.NOTE_EDITOR
                    state.selectedId = ""
                }
            }
            Menu("View") {
                Item("Catalog") { state.viewMode = ViewMode.CATALOG }
                Item("Graph") { state.viewMode = ViewMode.GRAPH }
                Item("Search", shortcut = KeyShortcut(Key.F, ctrl = true)) {
                    state.viewMode = ViewMode.SEARCH_RESULTS
                }
            }
            Menu("Tools") {
                Item(
                    "Command Palette",
                    shortcut = KeyShortcut(Key.A, ctrl = true, shift = true),
                ) {
                    state.commandPaletteOpen = true
                }
            }
        }

        App(state)
    }
}
