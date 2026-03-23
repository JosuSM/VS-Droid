package com.vsdroid.app.data.model

import java.io.File

data class FileNode(
    val file: File,
    val depth: Int = 0,
    val isExpanded: Boolean = false,
) {
    val name: String        get() = file.name
    val path: String        get() = file.absolutePath
    val isDirectory: Boolean get() = file.isDirectory
    val extension: String   get() = file.extension.lowercase()
    val languageId: String  get() = extensionToLanguageId(extension)

    val fileIcon: FileIcon get() = when {
        isDirectory    -> FileIcon.FOLDER
        else           -> extensionToIcon(extension)
    }
}

/** Maps a lowercase file extension to an editor language identifier. */
fun extensionToLanguageId(ext: String): String = when (ext) {
    "kt", "kts"           -> "kotlin"
    "java"                -> "java"
    "py"                  -> "python"
    "js", "mjs", "cjs"   -> "javascript"
    "ts"                  -> "typescript"
    "tsx"                 -> "typescriptreact"
    "jsx"                 -> "javascriptreact"
    "html", "htm"         -> "html"
    "css"                 -> "css"
    "scss", "sass"        -> "scss"
    "xml"                 -> "xml"
    "json", "jsonc"       -> "json"
    "md", "markdown"      -> "markdown"
    "c"                   -> "c"
    "cpp", "cc", "cxx"   -> "cpp"
    "h", "hpp"            -> "cpp"
    "sh", "bash", "zsh"  -> "shellscript"
    "gradle", "groovy"   -> "groovy"
    "yaml", "yml"        -> "yaml"
    "toml"               -> "toml"
    "rs"                 -> "rust"
    "go"                 -> "go"
    "dart"               -> "dart"
    "sql"                -> "sql"
    "rb"                 -> "ruby"
    "php"                -> "php"
    "swift"              -> "swift"
    "cs"                 -> "csharp"
    "lua"                -> "lua"
    "r"                  -> "r"
    else                 -> "plaintext"
}

enum class FileIcon {
    FOLDER, KOTLIN, JAVA, PYTHON, JAVASCRIPT, TYPESCRIPT,
    HTML, CSS, XML, JSON, MARKDOWN, C, CPP, SHELL,
    RUST, GO, DART, SQL, YAML, TOML, GENERIC,
}

private fun extensionToIcon(ext: String): FileIcon = when (ext) {
    "kt", "kts"          -> FileIcon.KOTLIN
    "java"               -> FileIcon.JAVA
    "py"                 -> FileIcon.PYTHON
    "js", "mjs", "jsx"  -> FileIcon.JAVASCRIPT
    "ts", "tsx"          -> FileIcon.TYPESCRIPT
    "html", "htm"        -> FileIcon.HTML
    "css", "scss", "sass" -> FileIcon.CSS
    "xml"                -> FileIcon.XML
    "json", "jsonc"      -> FileIcon.JSON
    "md", "markdown"     -> FileIcon.MARKDOWN
    "c"                  -> FileIcon.C
    "cpp", "cc", "h", "hpp" -> FileIcon.CPP
    "sh", "bash", "zsh" -> FileIcon.SHELL
    "rs"                 -> FileIcon.RUST
    "go"                 -> FileIcon.GO
    "dart"               -> FileIcon.DART
    "sql"                -> FileIcon.SQL
    "yaml", "yml"        -> FileIcon.YAML
    "toml"               -> FileIcon.TOML
    else                 -> FileIcon.GENERIC
}
