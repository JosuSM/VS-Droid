package com.vsdroid.app.data.interpreter

import com.vsdroid.app.data.model.CustomLanguage

/**
 * Interpretador simples para executar código em linguagens customizadas
 */
class CustomLanguageInterpreter(private val language: CustomLanguage) {
    private val variables = mutableMapOf<String, Any?>()
    private val functions = mutableMapOf<String, CustomFunction>()

    data class CustomFunction(
        val name: String,
        val parameters: List<String>,
        val body: List<String>,
    )

    fun execute(code: String): String {
        return try {
            val lines = code.split("\n")
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.startsWith(language.commentPrefix) }

            val output = mutableListOf<String>()

            for (line in lines) {
                when {
                    line.startsWith("print") || line.startsWith("escrever") -> {
                        val result = executePrint(line)
                        output.add(result)
                    }
                    line.contains("=") && !line.startsWith("if") && !line.startsWith("se") -> {
                        executeAssignment(line)
                    }
                    line.startsWith("if") || line.startsWith("se") -> {
                        output.add(executeIf(line, lines.indexOf(line), lines))
                    }
                    line.startsWith("for") || line.startsWith("para") -> {
                        output.addAll(executeFor(line, lines.indexOf(line), lines))
                    }
                    line.startsWith("while") || line.startsWith("enquanto") -> {
                        output.addAll(executeWhile(line, lines.indexOf(line), lines))
                    }
                }
            }

            output.joinToString("\n").ifBlank { "Execução concluída sem output" }
        } catch (e: Exception) {
            "❌ Erro: ${e.message}"
        }
    }

    private fun executePrint(line: String): String {
        val printContent = line
            .replace(Regex("^print\\s*\\("), "")
            .replace(Regex("^escrever\\s*\\("), "")
            .replace(Regex("\\)\\s*$"), "")
            .trim()
            .removeSurrounding("\"")
            .removeSurrounding("'")

        return evaluateExpression(printContent).toString()
    }

    private fun executeAssignment(line: String) {
        val parts = line.split("=", limit = 2)
        if (parts.size == 2) {
            val varName = parts[0].trim()
            val value = evaluateExpression(parts[1].trim())
            variables[varName] = value
        }
    }

    private fun executeIf(
        line: String,
        startIndex: Int,
        allLines: List<String>,
    ): String {
        val condition = line
            .replace(Regex("^if\\s*\\("), "")
            .replace(Regex("^se\\s*\\("), "")
            .replace(Regex("\\)\\s*[:{]?\\s*$"), "")
            .trim()

        return if (evaluateCondition(condition)) {
            "Condição verdadeira"
        } else {
            "Condição falsa"
        }
    }

    private fun executeFor(
        line: String,
        startIndex: Int,
        allLines: List<String>,
    ): List<String> {
        val output = mutableListOf<String>()
        // Simplified for loop parsing
        val regex = Regex("""for\s+(\w+)\s+in\s+(\d+)\.\.(\d+)""")
        val match = regex.find(line) ?: return listOf("Sintaxe de for inválida")

        val varName = match.groupValues[1]
        val start = match.groupValues[2].toInt()
        val end = match.groupValues[3].toInt()

        for (i in start..end) {
            variables[varName] = i
            output.add("$varName = $i")
        }

        return output
    }

    private fun executeWhile(
        line: String,
        startIndex: Int,
        allLines: List<String>,
    ): List<String> {
        val output = mutableListOf<String>()
        val condition = line
            .replace(Regex("^while\\s*\\("), "")
            .replace(Regex("^enquanto\\s*\\("), "")
            .replace(Regex("\\)\\s*[:{]?\\s*$"), "")
            .trim()

        var iterations = 0
        while (evaluateCondition(condition) && iterations < 100) {
            output.add("Iteração $iterations")
            iterations++
        }

        return output
    }

    private fun evaluateExpression(expr: String): Any? {
        return when {
            expr.toIntOrNull() != null -> expr.toInt()
            expr.toDoubleOrNull() != null -> expr.toDouble()
            variables.containsKey(expr) -> variables[expr]
            expr == "true" || expr == "verdadeiro" -> true
            expr == "false" || expr == "falso" -> false
            expr.startsWith("\"") && expr.endsWith("\"") -> expr.substring(1, expr.length - 1)
            expr.startsWith("'") && expr.endsWith("'") -> expr.substring(1, expr.length - 1)
            expr.contains("+") -> evaluateArithmetic(expr)
            expr.contains("-") && !expr.startsWith("-") -> evaluateArithmetic(expr)
            expr.contains("*") -> evaluateArithmetic(expr)
            expr.contains("/") -> evaluateArithmetic(expr)
            else -> expr
        }
    }

    private fun evaluateCondition(condition: String): Boolean {
        return try {
            when {
                condition.contains("==") -> {
                    val parts = condition.split("==")
                    val left = evaluateExpression(parts[0].trim())
                    val right = evaluateExpression(parts[1].trim())
                    left == right
                }
                condition.contains("!=") -> {
                    val parts = condition.split("!=")
                    val left = evaluateExpression(parts[0].trim())
                    val right = evaluateExpression(parts[1].trim())
                    left != right
                }
                condition.contains(">") -> {
                    val parts = condition.split(">")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 0.0
                    left > right
                }
                condition.contains("<") -> {
                    val parts = condition.split("<")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 0.0
                    left < right
                }
                else -> false
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun evaluateArithmetic(expr: String): Any? {
        return try {
            val result = when {
                expr.contains("+") -> {
                    val parts = expr.split("+")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 0.0
                    left + right
                }
                expr.contains("-") && !expr.startsWith("-") -> {
                    val parts = expr.split("-")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 0.0
                    left - right
                }
                expr.contains("*") -> {
                    val parts = expr.split("*")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 0.0
                    left * right
                }
                expr.contains("/") -> {
                    val parts = expr.split("/")
                    val left = (evaluateExpression(parts[0].trim()) as? Number)?.toDouble() ?: 0.0
                    val right = (evaluateExpression(parts[1].trim()) as? Number)?.toDouble() ?: 1.0
                    left / right
                }
                else -> 0
            }
            if (result is Double && result == result.toLong().toDouble()) {
                result.toInt()
            } else {
                result
            }
        } catch (e: Exception) {
            0
        }
    }
}
