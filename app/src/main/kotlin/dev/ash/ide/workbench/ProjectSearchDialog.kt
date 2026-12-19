// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.ide.workbench

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.ash.core.designsystem.AshIcons
import dev.ash.core.designsystem.FileBadge
import dev.ash.core.designsystem.ToolButton
import dev.ash.core.workspace.ProjectSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File

/** Search in every file of the project; tapping a result opens the file at that line. */
@Composable
fun ProjectSearchDialog(root: File, onOpen: (File, Int) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var regex by remember { mutableStateOf(false) }
    var matchCase by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf(ProjectSearch.Result(emptyList())) }

    LaunchedEffect(query, regex, matchCase) {
        loading = query.isNotEmpty()
        delay(300)
        result = withContext(Dispatchers.IO) {
            ProjectSearch.search(root, query, regex, matchCase, cancelled = { !isActive })
        }
        loading = false
    }

    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.systemBarsPadding().imePadding()) {
                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    ToolButton(AshIcons.Back, "Close search", onClick = onDismiss)
                    OutlinedTextField(
                        query, { query = it }, Modifier.weight(1f), singleLine = true,
                        placeholder = { Text("Search in ${root.name}") }, shape = MaterialTheme.shapes.extraLarge,
                    )
                }
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleButton(matchCase, { matchCase = it }) { Text("Aa") }
                    ToggleButton(regex, { regex = it }) { Text(".*") }
                    if (loading) LoadingIndicator(Modifier.size(40.dp))
                }
                val note = result.error ?: when {
                    query.isEmpty() -> null
                    result.matches.isEmpty() && !loading -> "No results"
                    else -> "${result.matches.size}${if (result.truncated) "+" else ""} results"
                }
                note?.let {
                    Text(it, Modifier.padding(16.dp, 8.dp), MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
                val groups = remember(result) { result.matches.groupBy { it.file }.entries.toList() }
                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    groups.forEach { (file, matches) ->
                        item(file.path) {
                            Row(Modifier.padding(top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                FileBadge(file.extension)
                                Text(
                                    file.relativeTo(root).path, Modifier.padding(start = 8.dp),
                                    MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        items(matches.size, key = { "${file.path}:${matches[it].line}" }) { i ->
                            val match = matches[i]
                            Surface(
                                { onOpen(file, match.line) }, Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer,
                            ) {
                                Row(Modifier.padding(12.dp, 10.dp)) {
                                    Text("${match.line}", Modifier.width(40.dp), MaterialTheme.colorScheme.outline, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                                    Text(match.text, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
