// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 wh2tedev

package dev.ash.core.designsystem

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun ToolButton(icon: ImageVector, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes(), enabled = enabled) {
        Icon(icon, contentDescription = description)
    }
}

/** Emphasized icon action with expressive press morphing. */
@Composable
fun TonalToolButton(icon: ImageVector, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    FilledTonalIconButton(onClick = onClick, shapes = IconButtonDefaults.shapes(), enabled = enabled) {
        Icon(icon, contentDescription = description)
    }
}

/** Connected button group for picking one of a few options. */
@Composable
fun <T> ChoiceGroup(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        options.forEachIndexed { index, option ->
            ToggleButton(
                checked = option == selected,
                onCheckedChange = { onSelect(option) },
                modifier = Modifier.weight(1f),
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
            ) { Text(label(option), maxLines = 1) }
        }
    }
}

/** Corner shape for item [index] of a segmented list: large outside, small between items. */
fun groupShape(index: Int, count: Int): Shape {
    val top = if (index == 0) 24.dp else 6.dp
    val bottom = if (index == count - 1) 24.dp else 6.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}

@Composable
fun GroupedItem(
    index: Int,
    count: Int,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    titleColor: Color = Color.Unspecified,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    // Expressive press feedback: every corner of the pressed item relaxes to the same radius.
    val top by animateDpAsState(if (pressed) 12.dp else if (index == 0) 24.dp else 6.dp, spec, label = "top")
    val bottom by animateDpAsState(if (pressed) 12.dp else if (index == count - 1) 24.dp else 6.dp, spec, label = "bottom")
    Surface(
        modifier = modifier.fillMaxWidth().padding(vertical = 1.dp),
        shape = RoundedCornerShape(top, top, bottom, bottom),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            (if (onClick != null) Modifier.clickable(interaction, ripple(), onClick = onClick) else Modifier)
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            trailing?.invoke()
        }
    }
}

/** Icon inside one of the Material expressive shapes. */
@Composable
fun ShapedIcon(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier.size(96.dp).clip(MaterialShapes.Cookie9Sided.toShape())
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, Modifier.size(40.dp), MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

/** Small cookie-shaped icon container used by list items, section headers and the settings hero. */
@Composable
fun SmallShapedIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Box(modifier.size(44.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(container), Alignment.Center) {
        Icon(icon, null, Modifier.size(22.dp), content)
    }
}

/** Single-color language logo when one is bundled, otherwise a text badge. Used by the tree, tabs and palette. */
@Composable
fun FileBadge(extension: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val logo = remember(extension) { FileIcons.resource(context, extension) }
    if (logo != 0) Icon(painterResource(logo), null, modifier.size(20.dp), MaterialTheme.colorScheme.onSurfaceVariant) else TextBadge(extension, modifier)
}

@Composable
private fun TextBadge(extension: String, modifier: Modifier = Modifier) {
    val text = when (extension.lowercase()) {
        "kt", "kts" -> "K"
        "java" -> "J"
        "xml", "html" -> "<>"
        "js", "mjs", "cjs", "jsx" -> "JS"
        "ts", "tsx" -> "TS"
        "c", "h" -> "C"
        "cpp", "hpp", "cc" -> "C+"
        "cs" -> "C#"
        "go" -> "Go"
        "rs" -> "Rs"
        "php" -> "P"
        "rb" -> "Rb"
        "swift" -> "Sw"
        "dart" -> "D"
        "css", "scss", "less" -> "#"
        "sh", "bash" -> "\$"
        "sql" -> "Q"
        "yml", "yaml", "ini", "properties" -> "≡"
        "gradle", "groovy" -> "G"
        "py" -> "Py"
        "md" -> "M"
        "json", "toml" -> "{}"
        else -> "·"
    }
    if (text == "·") {
        Icon(AshIcons.File, null, modifier.size(20.dp), MaterialTheme.colorScheme.outline)
        return
    }
    Box(
        modifier.size(20.dp).clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}

/** Pill shaped text field. */
@Composable
fun PillField(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    TextField(
        value,
        onValueChange,
        modifier,
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

/** Single-field dialog used for naming files and folders. */
@Composable
fun NameDialog(title: String, initial: String = "", onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value, { value = it }, singleLine = true) },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()) }, enabled = value.isNotBlank()) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
