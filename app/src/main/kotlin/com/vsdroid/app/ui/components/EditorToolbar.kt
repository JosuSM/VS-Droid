package com.vsdroid.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditorToolbar(
    canUndo: Boolean,
    canRedo: Boolean,
    isModified: Boolean,
    onSave: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 4.dp),
    ) {
        // ── File actions ────────────────────────────────────────────────────
        ToolbarIconButton(
            icon = Icons.Default.Save,
            description = "Save",
            highlight = isModified,
            onClick = onSave,
        )

        ToolbarDivider()

        // ── Edit actions ────────────────────────────────────────────────────
        ToolbarIconButton(
            icon = Icons.AutoMirrored.Filled.Undo,
            description = "Undo",
            enabled = canUndo,
            onClick = onUndo,
        )
        ToolbarIconButton(
            icon = Icons.AutoMirrored.Filled.Redo,
            description = "Redo",
            enabled = canRedo,
            onClick = onRedo,
        )

    }
}

@Composable
private fun ToolbarIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean = true,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    if (highlight) {
        FilledTonalIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(imageVector = icon, contentDescription = description, modifier = Modifier.size(18.dp))
        }
    } else {
        OutlinedIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(36.dp),
        ) {
            Icon(imageVector = icon, contentDescription = description, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ToolbarDivider() {
    androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(4.dp))
}
