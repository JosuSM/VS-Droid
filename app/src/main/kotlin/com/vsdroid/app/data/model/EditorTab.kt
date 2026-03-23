package com.vsdroid.app.data.model

import java.io.File
import java.util.UUID

data class EditorTab(
    val id: String = UUID.randomUUID().toString(),
    val file: File,
    val content: String = "",
    val isModified: Boolean = false,
    val cursorLine: Int = 0,
    val cursorColumn: Int = 0,
    val scrollOffset: Float = 0f,
    val isPinned: Boolean = false,
) {
    val title: String      get() = file.name
    val path: String       get() = file.absolutePath
    val extension: String  get() = file.extension.lowercase()
    val languageId: String get() = extensionToLanguageId(extension)

    /** Display title shown in the tab bar — adds a dot prefix when modified. */
    val displayTitle: String get() = if (isModified) "● $title" else title
}
