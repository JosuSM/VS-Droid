package com.vsdroid.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TerminalPanel(
    visible: Boolean,
    output: String,
    currentDirectory: String,
    history: List<String>,
    onRunCommand: (String) -> Unit,
    onClearOutput: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var panelHeightDp by remember { mutableFloatStateOf(220f) }
    val commandState = remember { mutableStateOf("") }
    // Index into history; -1 means "current input"
    var historyIndex by remember { mutableIntStateOf(-1) }
    // Preserve typed text when scrolling history
    var savedInput by remember { mutableStateOf("") }

    // Auto-scroll to bottom on new output
    val scrollState = rememberScrollState()
    val outputHScroll = rememberScrollState()
    LaunchedEffect(output) { scrollState.animateScrollTo(scrollState.maxValue) }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(expandFrom = androidx.compose.ui.Alignment.Bottom),
        exit  = shrinkVertically(shrinkTowards = androidx.compose.ui.Alignment.Bottom),
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .height(panelHeightDp.dp)
                .background(MaterialTheme.colorScheme.surface),
        ) {
            // ── Drag handle to resize ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .pointerInput(Unit) {
                        detectDragGestures { _, dragAmount ->
                            panelHeightDp = (panelHeightDp - dragAmount.y / density).coerceIn(100f, 600f)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(3.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            MaterialTheme.shapes.small,
                        ),
                )
            }

            // ── Terminal header ───────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text  = " ${currentDirectory.takeLast(42)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                IconButton(onClick = onClearOutput, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.ClearAll,
                        contentDescription = "Clear output",
                        modifier = Modifier.size(13.dp),
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close terminal",
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            // ── Output (scrollable horizontally + vertically) ─────────────────
            Text(
                text = output.ifEmpty { "Type 'help' to see built-in commands.\n$ _" },
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize   = 12.sp,
                    color      = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 17.sp,
                ),
                softWrap = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .horizontalScroll(outputHScroll)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )

            // ── Input row ─────────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text  = "$",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize   = 13.sp,
                        color      = MaterialTheme.colorScheme.primary,
                    ),
                )

                BasicTextField(
                    value = commandState.value,
                    onValueChange = {
                        commandState.value = it
                        historyIndex = -1
                        savedInput = it
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize   = 12.sp,
                        color      = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    decorationBox = { inner ->
                        if (commandState.value.isBlank()) {
                            Text(
                                text  = "command...",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                        }
                        inner()
                    },
                )

                // History up/down
                IconButton(
                    onClick = {
                        if (history.isEmpty()) return@IconButton
                        if (historyIndex == -1) savedInput = commandState.value
                        val newIndex = (historyIndex + 1).coerceAtMost(history.size - 1)
                        historyIndex = newIndex
                        commandState.value = history[history.size - 1 - newIndex]
                    },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(Icons.Default.ArrowDropUp, "Previous command", modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = {
                        if (historyIndex <= 0) {
                            historyIndex = -1
                            commandState.value = savedInput
                        } else {
                            historyIndex--
                            commandState.value = history[history.size - 1 - historyIndex]
                        }
                    },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(Icons.Default.ArrowDropDown, "Next command", modifier = Modifier.size(18.dp))
                }

                IconButton(
                    onClick = {
                        val cmd = commandState.value.trim()
                        if (cmd.isNotEmpty()) {
                            onRunCommand(cmd)
                            commandState.value = ""
                            historyIndex = -1
                            savedInput = ""
                        }
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Run command",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
