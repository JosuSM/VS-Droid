package com.vsdroid.app.data.ai

import com.vsdroid.app.data.repository.AiModelPackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serviço para obter sugestões de IA para criar linguagens customizadas
 */
@Singleton
class AILanguageSuggestionService @Inject constructor(
    private val modelPackRepo: AiModelPackRepository,
) {
    suspend fun suggestKeywords(
        languageName: String,
        description: String,
        type: String = "general", // algoritmo, procedural, functional, etc
    ): List<String> = withContext(Dispatchers.IO) {
        val response = try {
            // Local deterministic suggestions grouped by language style.
            generateDefaultKeywords(type)
        } catch (e: Exception) {
            generateDefaultKeywords(type)
        }

        return@withContext response
    }

    suspend fun suggestBuiltInFunctions(
        languageName: String,
        description: String,
    ): List<String> = withContext(Dispatchers.IO) {
        val response = try {
            generateDefaultFunctions()
        } catch (e: Exception) {
            generateDefaultFunctions()
        }

        return@withContext response
    }

    suspend fun suggestSyntaxRules(
        languageName: String,
        description: String,
    ): SyntaxSuggestion = withContext(Dispatchers.IO) {
        return@withContext try {
            getDefaultSyntaxSuggestion()
        } catch (e: Exception) {
            getDefaultSyntaxSuggestion()
        }
    }

    private fun generateDefaultKeywords(type: String): List<String> {
        return when (type) {
            "algoritmo" -> listOf(
                "algoritmo", "início", "fim", "se", "senão", "while", "para", "em",
                "função", "retorna", "variável", "leia", "escreva", "verdadeiro", "falso"
            )
            "procedural" -> listOf(
                "procedure", "begin", "end", "if", "else", "while", "for", "function",
                "return", "var", "const", "print", "true", "false", "do", "break"
            )
            "functional" -> listOf(
                "fun", "let", "in", "match", "case", "lambda", "map", "filter",
                "reduce", "fold", "pipe", "compose", "curry", "apply", "bind"
            )
            else -> listOf(
                "function", "if", "else", "while", "for", "return", "var", "const",
                "true", "false", "print", "input", "class", "extends", "import"
            )
        }
    }

    private fun generateDefaultFunctions(): List<String> {
        return listOf(
            "print", "input", "len", "max", "min", "sum", "average",
            "abs", "sqrt", "pow", "round", "floor", "ceil", "type",
            "str", "int", "float", "list", "join", "split"
        )
    }

    private fun getDefaultSyntaxSuggestion(): SyntaxSuggestion {
        return SyntaxSuggestion(
            commentPrefix = "//",
            multilineCommentStart = "/*",
            multilineCommentEnd = "*/",
            indentation = "4 spaces",
            variableDeclaration = "var name = value",
            functionDeclaration = "function name(params) { }",
            caseSensitive = true,
            supportsOOP = false,
            supportsGenerics = false,
        )
    }

    data class SyntaxSuggestion(
        val commentPrefix: String,
        val multilineCommentStart: String,
        val multilineCommentEnd: String,
        val indentation: String,
        val variableDeclaration: String,
        val functionDeclaration: String,
        val caseSensitive: Boolean,
        val supportsOOP: Boolean,
        val supportsGenerics: Boolean,
    )
}
