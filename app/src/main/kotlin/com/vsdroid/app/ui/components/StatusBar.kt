package com.vsdroid.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bottom status bar — mirrors VS Code's iconic blue status bar.
 * Displays the current language, cursor position, encoding and
 * whether the active file is modified.
 */
@Composable
fun StatusBar(
    languageId: String,
    cursorLine: Int,
    cursorColumn: Int,
    isModified: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 8.dp),
    ) {
        // Left side: app/project identity
        StatusBarText("VS Droid")

        // Right side: language, cursor position
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isModified) StatusBarText("●")
            StatusBarText("Ln $cursorLine, Col $cursorColumn")
            StatusBarText(languageIdToDisplay(languageId))
            StatusBarText("UTF-8")
        }
    }
}

@Composable
private fun StatusBarText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        color = MaterialTheme.colorScheme.onPrimary,
    )
}

private fun languageIdToDisplay(id: String): String = when (id) {
    "kotlin"            -> "Kotlin"
    "java"              -> "Java"
    "python"            -> "Python"
    "javascript"        -> "JavaScript"
    "javascriptreact"   -> "JSX"
    "typescript"        -> "TypeScript"
    "typescriptreact"   -> "TSX"
    "html"              -> "HTML"
    "css"               -> "CSS"
    "scss"              -> "SCSS"
    "xml"               -> "XML"
    "json"              -> "JSON"
    "markdown"          -> "Markdown"
    "c"                 -> "C"
    "cpp"               -> "C++"
    "shellscript"       -> "Shell"
    "rust"              -> "Rust"
    "go"                -> "Go"
    "dart"              -> "Dart"
    "sql"               -> "SQL"
    "yaml"              -> "YAML"
    "toml"              -> "TOML"
    "ruby"              -> "Ruby"
    "php"               -> "PHP"
    "swift"             -> "Swift"
    "csharp"            -> "C#"
    "lua"               -> "Lua"
    else                -> "Plain Text"
}
