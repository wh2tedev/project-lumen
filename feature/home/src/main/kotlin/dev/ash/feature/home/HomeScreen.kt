// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.ash.core.designsystem.AshIcons
import dev.ash.core.designsystem.GroupedItem
import dev.ash.core.designsystem.ShapedIcon
import dev.ash.core.designsystem.SmallShapedIcon
import dev.ash.core.designsystem.ToolButton
import java.io.File

private fun File.shortPath() = path.replaceFirst("/storage/emulated/0", "Internal storage")

/** Start page: continue the last project, pick another, or open a folder. */
@Composable
fun HomeScreen(recent: List<File>, onOpen: (File) -> Unit, onBrowse: () -> Unit, onSettings: () -> Unit) {
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val colors = MaterialTheme.colorScheme

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Ash") },
                subtitle = { Text("Code anywhere") },
                actions = { ToolButton(AshIcons.Settings, "Settings", onClick = onSettings) },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onBrowse) {
                Icon(AshIcons.Folder, null)
                Spacer(Modifier.width(12.dp))
                Text("Open folder")
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp),
        ) {
            if (recent.isEmpty()) {
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(top = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        ShapedIcon(AshIcons.Folder)
                        Text("No projects yet", style = MaterialTheme.typography.headlineSmallEmphasized)
                        Text("Open a folder to start coding", color = colors.onSurfaceVariant)
                    }
                }
                return@LazyColumn
            }
            item {
                val last = recent.first()
                Surface(
                    onClick = { onOpen(last) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = colors.primaryContainer,
                ) {
                    Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        SmallShapedIcon(AshIcons.Folder, container = colors.primary, content = colors.onPrimary)
                        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                            Text("Continue", style = MaterialTheme.typography.labelLarge, color = colors.onPrimaryContainer.copy(alpha = 0.7f))
                            Text(
                                last.name, style = MaterialTheme.typography.titleLargeEmphasized,
                                color = colors.onPrimaryContainer, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                last.shortPath(), style = MaterialTheme.typography.bodySmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(AshIcons.ChevronRight, null, tint = colors.onPrimaryContainer)
                    }
                }
            }
            val others = recent.drop(1)
            if (others.isNotEmpty()) {
                item {
                    Text(
                        "Recent", Modifier.padding(start = 8.dp, top = 20.dp, bottom = 8.dp),
                        style = MaterialTheme.typography.titleSmallEmphasized, color = colors.primary,
                    )
                }
                itemsIndexed(others, key = { _, file -> file.path }) { index, project ->
                    GroupedItem(
                        modifier = Modifier.animateItem(),
                        index = index,
                        count = others.size,
                        title = project.name,
                        subtitle = project.shortPath(),
                        onClick = { onOpen(project) },
                        leading = { SmallShapedIcon(AshIcons.Folder) },
                        trailing = { Icon(AshIcons.ChevronRight, null) },
                    )
                }
            }
        }
    }
}
