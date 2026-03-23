package com.vsdroid.app.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vsdroid.app.ui.util.SyntaxHighlighter

/**
 * A scrollable code editor with:
 * - Line numbers column
 * - Syntax highlighting via [SyntaxHighlighter]
 * - Horizontal + vertical scroll
 * - Monospace font
 *
 * Content is managed externally via [content] / [onContentChange]; this
 * composable is purely presentational.
 */
@Composable
fun CodeEditorView(
    content: String,
    languageId: String,
    onContentChange: (String) -> Unit,
    onCursorChanged: (line: Int, column: Int) -> Unit,
    showLineNumbers: Boolean = true,
    wordWrap: Boolean = false,
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
) {
    val verticalScroll   = rememberScrollState()
    val horizontalScroll = rememberScrollState()

    val lineCount = remember(content) { content.lines().size }

    val lineNumberWidth = with(LocalDensity.current) {
        (fontSize.toPx() * (lineCount.toString().length + 1)).toDp() + 12.dp
    }

    val codeTextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize   = fontSize,
        color      = MaterialTheme.colorScheme.onSurface,
        lineHeight = (fontSize.value * 1.6f).sp,
    )

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        // ── Line numbers ──────────────────────────────────────────────────────
        if (showLineNumbers) {
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier
                    .width(lineNumberWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .verticalScroll(verticalScroll)
                    .padding(end = 8.dp, top = 8.dp),
            ) {
                repeat(lineCount) { index ->
                    Text(
                        text  = "${index + 1}",
                        style = codeTextStyle.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            fontSize = (fontSize.value * 0.9f).sp,
                        ),
                    )
                }
            }
        }

        // ── Editor area ───────────────────────────────────────────────────────
        val editorModifier = if (wordWrap) {
            Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .padding(8.dp)
        } else {
            Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .horizontalScroll(horizontalScroll)
                .padding(8.dp)
        }

        BasicTextField(
            value = content,
            onValueChange = { newText ->
                onContentChange(newText)
                // Derive cursor line/col from selection — simplified heuristic
                val lines = newText.lines()
                onCursorChanged(lines.size, lines.lastOrNull()?.length ?: 0)
            },
            textStyle = codeTextStyle,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            visualTransformation = SyntaxHighlightTransformation(languageId),
            modifier = editorModifier,
        )
    }
}

// ─── VisualTransformation ──────────────────────────────────────────────────────

private class SyntaxHighlightTransformation(
    private val languageId: String,
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val highlighted = SyntaxHighlighter.highlight(text.text, languageId)
        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}
