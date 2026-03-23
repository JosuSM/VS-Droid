package com.vsdroid.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a custom programming language created by the user.
 */
@Entity(tableName = "custom_languages")
data class CustomLanguage(
    @PrimaryKey
    val id: String,  // Unique identifier (UUID)
    val name: String,
    val displayName: String,
    val description: String,
    val fileExtension: String,
    val createdAt: Long,
    val isAiGenerated: Boolean = false,
    // Syntax definition
    val keywords: List<String> = emptyList(),
    val operators: List<String> = emptyList(),
    val builtInFunctions: List<String> = emptyList(),
    val commentPrefix: String = "//",
    val multilineCommentStart: String? = "/*",
    val multilineCommentEnd: String? = "*/",
    val stringDelimiters: List<String> = listOf("\"", "'"),
    val bracketPairs: Map<String, String> = mapOf("(" to ")", "[" to "]", "{" to "}"),
    // Language features
    val indentation: String = "    ",  // 4 spaces
    val caseSensitive: Boolean = true,
    val supportsVariables: Boolean = true,
    val supportsFunctions: Boolean = true,
    val supportsClasses: Boolean = false,
    // Execution
    val interpretCommand: String? = null,  // Command to run/interpret
    val compilationRequired: Boolean = false,
    val compileCommand: String? = null,
    // Sharing metadata
    val isPublic: Boolean = false,
    val firebaseId: String? = null,  // Ref to Firestore doc
    val ownerUid: String? = null,  // Firebase UID of owner
    val shareCount: Int = 0,
)

enum class AlgorithmLanguage(val displayName: String) {
    PT("Português - Pseudocódigo"),
    EN("English - Pseudocode"),
    CUSTOM_PYTHON("Custom Python"),
    CUSTOM_JAVASCRIPT("Custom JavaScript"),
}
