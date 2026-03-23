package com.vsdroid.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vsdroid.app.data.model.FileIcon
import com.vsdroid.app.data.model.FileNode

@Composable
fun FileExplorerPanel(
    fileTree: List<FileNode>,
    rootName: String,
    isLoading: Boolean,
    hasFullStorageAccess: Boolean,
    onFileOpen: (FileNode) -> Unit,
    onToggleDirectory: (FileNode) -> Unit,
    onNavigateUp: () -> Unit,
    onNewFile: () -> Unit,
    onNewFolder: () -> Unit,
    onDeleteFile: (FileNode) -> Unit,
    onRequestStorageAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        // ── Storage-access banner (shown only when access is restricted) ──────
        if (!hasFullStorageAccess) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .clickable(onClick = onRequestStorageAccess)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Limited access — tap to grant full storage",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
        // ── Explorer header ───────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 8.dp),
        ) {
            Text(
                text  = "EXPLORER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onNavigateUp, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.ArrowUpward,
                    contentDescription = "Go up",
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = onNewFile, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New file",
                    modifier = Modifier.size(16.dp),
                )
            }
            IconButton(onClick = onNewFolder, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.CreateNewFolder,
                    contentDescription = "New folder",
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // ── Workspace root row ────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = rootName.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }

        // ── File tree ─────────────────────────────────────────────────────────
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items = fileTree, key = { it.path }) { node ->
                FileTreeRow(
                    node = node,
                    onTap = {
                        if (node.isDirectory) onToggleDirectory(node)
                        else onFileOpen(node)
                    },
                    onLongPress = { onDeleteFile(node) },
                )
            }
        }
    }
}

@Composable
private fun FileTreeRow(
    node: FileNode,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconTint by animateColorAsState(
        targetValue = fileIconColor(node),
        animationSpec = spring(),
        label = "fileIconTint",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .clickable(onClick = onTap)
            .padding(start = (16 + node.depth * 16).dp, end = 4.dp),
    ) {
        // Directory expand / collapse arrow
        if (node.isDirectory) {
            Icon(
                imageVector = if (node.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(2.dp))
        } else {
            Spacer(modifier = Modifier.width(14.dp))
        }

        // File / folder icon
        Icon(
            imageVector = when {
                node.isDirectory && node.isExpanded -> Icons.Default.FolderOpen
                node.isDirectory                    -> Icons.Default.Folder
                else                                -> Icons.AutoMirrored.Filled.InsertDriveFile
            },
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp),
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = node.name,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun fileIconColor(node: FileNode): Color = when (node.fileIcon) {
    FileIcon.FOLDER                          -> MaterialTheme.colorScheme.primary
    FileIcon.KOTLIN                          -> Color(0xFF7F52FF)
    FileIcon.JAVA                            -> Color(0xFFED8B00)
    FileIcon.PYTHON                          -> Color(0xFF3572A5)
    FileIcon.JAVASCRIPT                      -> Color(0xFFF7DF1E)
    FileIcon.TYPESCRIPT                      -> Color(0xFF3178C6)
    FileIcon.HTML                            -> Color(0xFFE34C26)
    FileIcon.CSS                             -> Color(0xFF1572B6)
    FileIcon.XML                             -> Color(0xFFEF8553)
    FileIcon.JSON                            -> Color(0xFFCBCB41)
    FileIcon.MARKDOWN                        -> Color(0xFF519ABA)
    FileIcon.C                               -> Color(0xFF555555)
    FileIcon.CPP                             -> Color(0xFF9C033A)
    FileIcon.SHELL                           -> Color(0xFF4EAA25)
    FileIcon.RUST                            -> Color(0xFFDEA584)
    FileIcon.GO                              -> Color(0xFF00ADD8)
    FileIcon.DART                            -> Color(0xFF00B4C8)
    FileIcon.SQL                             -> Color(0xFFE97040)
    FileIcon.YAML, FileIcon.TOML            -> Color(0xFFCBCB41)
    else                                     -> MaterialTheme.colorScheme.onSurfaceVariant
}
