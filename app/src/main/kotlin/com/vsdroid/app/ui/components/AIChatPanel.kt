package com.vsdroid.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vsdroid.app.data.model.ChatMessage
import com.vsdroid.app.data.model.ChatRole

// Quick actions the user can trigger with one tap
private val QUICK_ACTIONS = listOf(
    "Explain this code",
    "Find bugs",
    "Add comments",
    "Refactor",
    "Write tests",
    "Optimize",
)

@Composable
fun AIChatPanel(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    currentFileContent: String?,
    currentFileName: String?,
    onSend: (text: String, useFile: Boolean) -> Unit,
    onClearChat: () -> Unit,
    onCancelStream: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText         by remember { mutableStateOf("") }
    var useFileContext    by remember { mutableStateOf(false) }
    val listState         = rememberLazyListState()

    // Auto-scroll to bottom when messages change
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            // Keep composer/input always above keyboard and gesture/nav area.
            .imePadding()
            .navigationBarsPadding(),
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Icon(
                imageVector        = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint               = MaterialTheme.colorScheme.primary,
                modifier           = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text  = "AI Assistant",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClearChat, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear chat", modifier = Modifier.size(16.dp))
                }
            }
        }
        HorizontalDivider()

        // ── Quick actions (only when chat is empty) ──────────────────────
        if (messages.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text     = "Quick actions",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                )
                QUICK_ACTIONS.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { action ->
                            SuggestionChip(
                                onClick  = { onSend(action, currentFileContent != null) },
                                label    = { Text(action, style = MaterialTheme.typography.labelSmall) },
                                colors   = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            HorizontalDivider()
        }

        // ── Message list ─────────────────────────────────────────────────
        LazyColumn(
            state            = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier         = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(message = msg)
            }
            if (isLoading && (messages.isEmpty() || !messages.last().isStreaming)) {
                item { ThinkingIndicator() }
            }
        }

        // ── Context toggle ───────────────────────────────────────────────
        if (currentFileName != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                androidx.compose.material3.Checkbox(
                    checked         = useFileContext,
                    onCheckedChange = { useFileContext = it },
                )
                Text(
                    text  = "Include $currentFileName",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // ── Input area ───────────────────────────────────────────────────
        HorizontalDivider()
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            OutlinedTextField(
                value         = inputText,
                onValueChange = { inputText = it },
                placeholder   = { Text("Ask anything about your code…", style = MaterialTheme.typography.bodySmall) },
                maxLines      = 4,
                textStyle     = MaterialTheme.typography.bodySmall,
                modifier      = Modifier.weight(1f),
                shape         = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.width(6.dp))
            if (isLoading) {
                IconButton(onClick = onCancelStream) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = MaterialTheme.colorScheme.error)
                }
            } else {
                IconButton(
                    onClick  = {
                        if (inputText.isNotBlank()) {
                            onSend(inputText.trim(), useFileContext)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank(),
                ) {
                    Icon(
                        imageVector        = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint               = if (inputText.isNotBlank())
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                }
            }
        }
    }
}

// ── Message bubble ─────────────────────────────────────────────────────────────

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == ChatRole.USER
    Row(
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        modifier              = Modifier.fillMaxWidth(),
    ) {
        if (isUser) {
            Spacer(Modifier.width(32.dp))
        }
        Card(
            shape  = RoundedCornerShape(
                topStart     = if (isUser) 12.dp else 4.dp,
                topEnd       = if (isUser) 4.dp else 12.dp,
                bottomStart  = 12.dp,
                bottomEnd    = 12.dp,
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.widthIn(max = 260.dp),
        ) {
            SelectionContainer {
                if (message.isStreaming && message.content.isEmpty()) {
                    ThinkingIndicator()
                } else {
                    MarkdownContent(
                        text     = message.content,
                        isUser   = isUser,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
        if (!isUser) {
            Spacer(Modifier.width(32.dp))
        }
    }
}

// ── Simple markdown renderer (code blocks + plain text) ───────────────────────

@Composable
private fun MarkdownContent(text: String, isUser: Boolean, modifier: Modifier = Modifier) {
    // Split on fenced code blocks  ```lang ... ```
    val parts = remember(text) { parseMarkdown(text) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        parts.forEach { part ->
            when (part) {
                is MarkdownPart.Prose -> Text(
                    text  = part.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                is MarkdownPart.Code -> {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (part.lang.isNotEmpty()) {
                                Text(
                                    text     = part.lang,
                                    style    = MaterialTheme.typography.labelSmall,
                                    color    = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 8.dp, top = 4.dp, end = 8.dp),
                                )
                            }
                            Text(
                                text  = part.code,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize   = 11.sp,
                                    color      = MaterialTheme.colorScheme.onSurface,
                                ),
                                modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private sealed class MarkdownPart {
    data class Prose(val text: String) : MarkdownPart()
    data class Code(val lang: String, val code: String) : MarkdownPart()
}

private fun parseMarkdown(text: String): List<MarkdownPart> {
    val parts = mutableListOf<MarkdownPart>()
    val regex = Regex("```(\\w*)\\n([\\s\\S]*?)```", RegexOption.MULTILINE)
    var lastEnd = 0
    regex.findAll(text).forEach { match ->
        if (match.range.first > lastEnd) {
            val prose = text.substring(lastEnd, match.range.first).trim()
            if (prose.isNotEmpty()) parts += MarkdownPart.Prose(prose)
        }
        parts += MarkdownPart.Code(lang = match.groupValues[1], code = match.groupValues[2].trimEnd())
        lastEnd = match.range.last + 1
    }
    if (lastEnd < text.length) {
        val rest = text.substring(lastEnd).trim()
        if (rest.isNotEmpty()) parts += MarkdownPart.Prose(rest)
    }
    return parts.ifEmpty { listOf(MarkdownPart.Prose(text)) }
}

// ── Thinking / streaming indicator ────────────────────────────────────────────

@Composable
private fun ThinkingIndicator() {
    val infinite  = rememberInfiniteTransition(label = "thinking")
    val alpha     by infinite.animateFloat(
        initialValue   = 0.3f,
        targetValue    = 1.0f,
        animationSpec  = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label          = "alpha",
    )
    Row(
        verticalAlignment   = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier            = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(if (i == 0) alpha else 1f - (alpha * 0.4f))
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(3.dp),
                    ),
            )
        }
    }
}
