package com.vsdroid.app.ui.util

/**
 * Lightweight offline IntelliSense.
 *
 * Provides contextual code completions, snippet templates, and keyword
 * suggestions without requiring network or API keys.
 */
object LocalIntelliSense {

    fun suggestMany(code: String, languageId: String): List<String> {
        if (code.isBlank()) return emptyList()

        val out = mutableListOf<String>()
        val trimmed = code.trimEnd()
        val lastLine = trimmed.lines().lastOrNull()?.trimEnd() ?: ""
        val lastLineT = lastLine.trim()

        // 1. Structural snippet templates (highest priority)
        snippetTemplate(lastLineT, languageId)?.let { out += it }

        // 2. Brace / paren pairing
        bracePair(trimmed)?.let { out += it }

        // 3. Dot-access member suggestions
        if (trimmed.endsWith(".")) out += dotMembers(code, languageId)

        // 4. Context-sensitive keyword completions
        out += contextKeywords(lastLineT, languageId)

        // 5. Prefix-based keyword table
        val prefix = extractIdentifierPrefix(trimmed)
        if (prefix.length >= 2) {
            keywordTable(languageId)
                .asSequence()
                .filter { it.startsWith(prefix, ignoreCase = true) && it.length > prefix.length }
                .take(4)
                .map { it.removePrefix(prefix) }
                .forEach { out += it }
        }

        // 6. After newline — suggest line starter indented appropriately
        if (code.endsWith("\n") || code.endsWith("\r\n")) {
            val starter = lineStarter(lastLineT, languageId)
            if (starter.isNotEmpty()) out += starter
        }

        return out
            .map { it.trimEnd() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(6)
    }

    fun suggest(code: String, languageId: String): String? =
        suggestMany(code, languageId).firstOrNull()

    // ── SNIPPET TEMPLATES ─────────────────────────────────────────────────────

    /**
     * Returns a full snippet when the last typed line matches a known pattern.
     */
    private fun snippetTemplate(lastLine: String, lang: String): String? {
        val l = lastLine.trim()
        return when (lang) {

            "python" -> when {
                l == "def" || l.endsWith(" def") -> " name(args):\n    "
                l.matches(Regex("def\\s+\\w+")) && !l.contains("(") -> "(args):\n    "
                l.matches(Regex("def\\s+\\w+\\([^)]*\\)")) && !l.contains(":") -> ":\n    "
                l == "class" -> " ClassName:\n    def __init__(self):\n        "
                l.matches(Regex("class\\s+\\w+")) && !l.contains(":") -> ":\n    def __init__(self):\n        "
                l == "if" -> " condition:\n    "
                l == "elif" -> " condition:\n    "
                l == "else" -> ":\n    "
                l == "for" -> " item in items:\n    "
                l == "while" -> " condition:\n    "
                l == "try" -> ":\n    \nexcept Exception as e:\n    print(e)"
                l == "with" -> " open('file.txt') as f:\n    "
                l == "import" -> " "
                l == "from" -> "  import "
                l == "print" -> "()"
                l == "return" -> " "
                l.endsWith("print") -> "()"
                l.endsWith("def") -> " name(args):\n    "
                else -> null
            }

            "javascript", "javascriptreact" -> when {
                l == "function" -> " name(params) {\n    \n}"
                l.matches(Regex("function\\s+\\w+")) && !l.contains("(") -> "(params) {\n    \n}"
                l == "const" -> " name = "
                l == "let" -> " name = "
                l == "var" -> " name = "
                l == "if" -> " (condition) {\n    \n}"
                l == "else" -> " {\n    \n}"
                l == "for" -> " (let i = 0; i < arr.length; i++) {\n    \n}"
                l == "while" -> " (condition) {\n    \n}"
                l == "class" -> " ClassName {\n    constructor() {\n        \n    }\n}"
                l == "try" -> " {\n    \n} catch (err) {\n    console.error(err);\n}"
                l == "async" -> " function name() {\n    \n}"
                l == "import" -> " { } from ''"
                l == "export" -> " default "
                l == "switch" -> " (value) {\n    case '': break;\n    default: break;\n}"
                l.endsWith("console") -> ".log()"
                l.endsWith("=>") -> " {\n    \n}"
                else -> null
            }

            "typescript", "typescriptreact" -> when {
                l == "interface" -> " Name {\n    \n}"
                l == "type" -> " Name = "
                l == "enum" -> " Name {\n    \n}"
                l == "function" -> " name(params: Type): ReturnType {\n    \n}"
                l == "const" -> " name: Type = "
                l == "let" -> " name: Type = "
                l == "class" -> " ClassName implements Interface {\n    constructor() {\n        \n    }\n}"
                l == "async" -> " function name(): Promise<void> {\n    \n}"
                l == "if" -> " (condition) {\n    \n}"
                l == "for" -> " (const item of items) {\n    \n}"
                l == "try" -> " {\n    \n} catch (err: unknown) {\n    console.error(err);\n}"
                l == "import" -> " { } from ''"
                l.endsWith("console") -> ".log()"
                else -> null
            }

            "kotlin" -> when {
                l == "fun" -> " name(): Unit {\n    \n}"
                l.matches(Regex("fun\\s+\\w+")) && !l.contains("(") -> "() {\n    \n}"
                l == "class" -> " ClassName {\n    \n}"
                l == "data class" -> " Name(val field: Type)"
                l == "object" -> " Name {\n    \n}"
                l == "interface" -> " Name {\n    \n}"
                l == "if" -> " (condition) {\n    \n}"
                l == "when" -> " (value) {\n    else -> \n}"
                l == "for" -> " (item in items) {\n    \n}"
                l == "while" -> " (condition) {\n    \n}"
                l == "viewModelScope.launch" || l == "viewModelScope" -> ".launch {\n    \n}"
                l == "LaunchedEffect" -> "(Unit) {\n    \n}"
                l.endsWith("println") -> "()"
                l.endsWith("Log.d") -> "(\"TAG\", \"\")"
                else -> null
            }

            "java" -> when {
                l == "public" -> " void name() {\n    \n}"
                l == "class" -> " ClassName {\n    \n}"
                l == "interface" -> " Name {\n    \n}"
                l == "if" -> " (condition) {\n    \n}"
                l == "for" -> " (Type item : collection) {\n    \n}"
                l == "while" -> " (condition) {\n    \n}"
                l == "try" -> " {\n    \n} catch (Exception e) {\n    e.printStackTrace();\n}"
                l == "switch" -> " (value) {\n    case X:\n        break;\n    default:\n        break;\n}"
                l.endsWith("System.out") -> ".println()"
                else -> null
            }

            "dart" -> when {
                l == "void" -> " name() {\n  \n}"
                l == "class" -> " ClassName {\n  \n}"
                l == "if" -> " (condition) {\n  \n}"
                l == "for" -> " (var item in items) {\n  \n}"
                l == "while" -> " (condition) {\n  \n}"
                l == "Future" -> "<void> name() async {\n  \n}"
                l == "Widget" -> " build(BuildContext context) {\n  return Container();\n}"
                l.endsWith("print") -> "()"
                else -> null
            }

            "c", "cpp" -> when {
                l == "int main" || l == "int main()" -> " {\n    \n    return 0;\n}"
                l == "if" -> " (condition) {\n    \n}"
                l == "for" -> " (int i = 0; i < n; i++) {\n    \n}"
                l == "while" -> " (condition) {\n    \n}"
                l == "void" -> " name() {\n    \n}"
                l == "struct" -> " Name {\n    \n};"
                l == "class" && lang == "cpp" -> " ClassName {\npublic:\n    \n};"
                l.endsWith("cout") -> " << \"\" << std::endl;"
                l.endsWith("printf") -> "(\"\");"
                else -> null
            }

            "go" -> when {
                l == "func" -> " name() {\n\t\n}"
                l == "if" -> " condition {\n\t\n}"
                l == "for" -> " i := 0; i < n; i++ {\n\t\n}"
                l == "struct" -> " Name struct {\n\t\n}"
                l == "type" -> " Name struct {\n\t\n}"
                l.endsWith("fmt.Println") || l.endsWith("fmt") -> ".Println()"
                else -> null
            }

            "rust" -> when {
                l == "fn" -> " name() {\n    \n}"
                l == "struct" -> " Name {\n    \n}"
                l == "impl" -> " Name {\n    \n}"
                l == "enum" -> " Name {\n    \n}"
                l == "if" -> " condition {\n    \n}"
                l == "match" -> " value {\n    _ => {},\n}"
                l == "for" -> " item in items {\n    \n}"
                l.endsWith("println!") || l.endsWith("println") -> "(\"{}\")"
                else -> null
            }

            else -> null
        }
    }

    // ── BRACE PAIRING ─────────────────────────────────────────────────────────

    private fun bracePair(code: String): String? = when {
        code.endsWith("(") -> ")"
        code.endsWith("[") -> "]"
        code.endsWith("{") -> "}"
        code.endsWith("\"\"") && !code.dropLast(2).endsWith("\"") -> null // already a string literal
        else -> null
    }

    // ── DOT MEMBERS ──────────────────────────────────────────────────────────

    private fun dotMembers(code: String, languageId: String): List<String> {
        val beforeDot = code.trimEnd().dropLast(1).trimEnd().let { s ->
            val lastDelim = s.lastIndexOfAny(charArrayOf(' ', '(', '\t'))
            if (lastDelim >= 0) s.substring(lastDelim + 1) else s
        }
        // Heuristic: check what the variable looks like
        val isString = beforeDot.lowercase().let { it.contains("str") || it.contains("name") || it.contains("text") || it.contains("msg") }
        val isList = beforeDot.lowercase().let { it.contains("list") || it.contains("arr") || it.contains("items") || it.contains("result") }
        val isMap = beforeDot.lowercase().let { it.contains("map") || it.contains("dict") || it.contains("hash") }

        return when (languageId) {
            "python" -> when {
                isString -> listOf("strip()", "split(' ')", "upper()", "lower()", "replace('', '')", "startswith('')", "endswith('')", "format()")
                isList -> listOf("append()", "extend([])", "pop()", "sort()", "reverse()", "len()", "copy()")
                isMap -> listOf("get('key')", "keys()", "values()", "items()", "update({})", "pop('key')")
                else -> listOf("__class__", "copy()", "__repr__", "__str__()")
            }
            "javascript", "typescript", "javascriptreact", "typescriptreact" -> when {
                isString -> listOf("trim()", "split('')", "toUpperCase()", "toLowerCase()", "replace('', '')", "includes('')", "startsWith('')", "endsWith('')", "substring(0)")
                isList -> listOf("length", "push()", "pop()", "map(x => x)", "filter(x => x)", "reduce((a,b) => a+b, 0)", "find(x => )", "some(x => )", "every(x => )", "flat()", "forEach(x => { })", "includes()")
                isMap -> listOf("get('key')", "set('key', val)", "has('key')", "delete('key')", "keys()", "values()", "entries()", "size")
                else -> listOf("toString()", "valueOf()")
            }
            "kotlin" -> when {
                isString -> listOf("trim()", "split(\" \")", "uppercase()", "lowercase()", "replace(\"\", \"\")", "startsWith(\"\")", "contains(\"\")", "isEmpty()", "isNotBlank()")
                isList -> listOf("size", "isEmpty()", "contains()", "map { }", "filter { }", "first()", "last()", "forEach { }", "any { }", "all { }", "count { }", "sortedBy { }", "flatMap { }")
                isMap -> listOf("keys", "values", "entries", "get(key)", "getOrDefault(key, default)", "containsKey(key)", "forEach { k, v -> }")
                else -> listOf("toString()", "hashCode()", "let { }", "apply { }", "also { }", "run { }")
            }
            "java" -> listOf("toString()", "equals()", "hashCode()", "getClass()", "length()", "isEmpty()", "contains()", "size()")
            "dart" -> listOf("toString()", "isEmpty", "isNotEmpty", "length", "map((e) => e)", "where((e) => e)", "toList()", "forEach((e) { })")
            else -> listOf("toString()")
        }
    }

    // ── CONTEXT KEYWORDS ──────────────────────────────────────────────────────

    private fun contextKeywords(lastLine: String, lang: String): List<String> {
        val l = lastLine.trim().lowercase()
        return when {
            // After import in Python/JS/TS, suggest common libs
            (l == "import" || l.startsWith("import ")) && lang == "python" ->
                listOf("os", "sys", "json", "re", "math", "datetime", "pathlib", "typing", "collections", "itertools", "functools", "requests", "numpy as np", "pandas as pd")
            (l == "import" || l.startsWith("import ")) && lang in listOf("javascript", "typescript", "javascriptreact", "typescriptreact") ->
                listOf("{ useState, useEffect } from 'react'", "{ useCallback } from 'react'", "axios from 'axios'")
            (l == "from") && lang == "python" ->
                listOf("typing import List, Optional", "pathlib import Path", "datetime import datetime", "collections import defaultdict", "functools import wraps")
            else -> emptyList()
        }
    }

    // ── LINE STARTER ─────────────────────────────────────────────────────────

    /**
     * After a newline, suggest the most likely continuation based on the *previous* line.
     */
    private fun lineStarter(prevLine: String, languageId: String): String {
        val p = prevLine.trim()
        return when (languageId) {
            "python" -> when {
                p.endsWith(":") -> "    "  // indent after block-opening line
                p.startsWith("import ") || p.startsWith("from ") -> "import "
                p.startsWith("def ") -> "def "
                else -> ""
            }
            "javascript", "javascriptreact", "typescript", "typescriptreact" -> when {
                p.endsWith("{") -> "    "
                p.startsWith("const ") -> "const "
                p.startsWith("let ") -> "let "
                else -> ""
            }
            "kotlin" -> when {
                p.endsWith("{") -> "    "
                p.startsWith("val ") -> "val "
                p.startsWith("var ") -> "var "
                p.startsWith("fun ") -> "fun "
                else -> ""
            }
            else -> ""
        }
    }

    // ── IDENTIFIER PREFIX ────────────────────────────────────────────────────

    private fun extractIdentifierPrefix(code: String): String =
        code.takeLast(64).takeLastWhile { it.isLetterOrDigit() || it == '_' }

    // ── KEYWORD TABLE ─────────────────────────────────────────────────────────

    private fun keywordTable(languageId: String): List<String> = when (languageId) {
        "kotlin" -> listOf(
            "fun", "val", "var", "class", "object", "interface", "when", "suspend",
            "override", "return", "println", "data class", "sealed", "companion",
            "abstract", "private", "public", "protected", "internal", "init",
            "constructor", "by", "lazy", "lateinit", "viewModelScope", "LaunchedEffect",
            "rememberCoroutineScope", "collectAsStateWithLifecycle", "StateFlow",
            "MutableStateFlow", "Flow", "emit", "collect", "launch", "withContext",
        )
        "java" -> listOf(
            "public", "private", "protected", "class", "interface", "extends",
            "implements", "return", "static", "void", "System", "new", "this",
            "super", "abstract", "final", "synchronized", "try", "catch", "finally",
            "throw", "throws", "instanceof", "import", "package",
        )
        "python" -> listOf(
            "print", "def", "class", "import", "from", "return", "lambda", "async",
            "await", "elif", "except", "finally", "with", "yield", "global", "nonlocal",
            "assert", "raise", "pass", "continue", "break", "True", "False", "None",
            "isinstance", "hasattr", "getattr", "setattr", "enumerate", "range", "len",
            "list", "dict", "set", "tuple", "sorted", "reversed", "zip", "map", "filter",
        )
        "javascript", "javascriptreact" -> listOf(
            "console", "const", "let", "var", "function", "class", "return", "import",
            "export", "async", "await", "extends", "typeof", "instanceof", "new", "this",
            "JSON", "Promise", "Object", "Array", "Math", "Date", "parseInt", "parseFloat",
            "fetch", "setTimeout", "setInterval", "clearTimeout",
        )
        "typescript", "typescriptreact" -> listOf(
            "interface", "type", "enum", "const", "let", "function", "implements",
            "extends", "readonly", "return", "async", "await", "from", "import", "export",
            "keyof", "typeof", "as", "satisfies", "Record", "Partial", "Required",
            "Pick", "Omit", "NonNullable", "Promise", "void", "never", "unknown", "any",
        )
        "dart" -> listOf(
            "class", "final", "const", "var", "late", "Future", "Stream", "async",
            "await", "return", "Widget", "StatelessWidget", "StatefulWidget", "BuildContext",
            "setState", "initState", "dispose", "override", "extends", "implements",
            "mixin", "required", "null", "true", "false",
        )
        "go" -> listOf(
            "func", "package", "import", "var", "const", "type", "struct", "interface",
            "return", "defer", "go", "chan", "goroutine", "map", "slice", "range",
            "nil", "true", "false", "make", "new", "len", "cap", "append", "copy", "close",
        )
        "rust" -> listOf(
            "fn", "let", "mut", "struct", "enum", "impl", "trait", "match", "return",
            "async", "use", "mod", "pub", "crate", "self", "super", "where", "for",
            "while", "loop", "continue", "break", "unwrap", "expect", "Ok", "Err",
            "Some", "None", "Vec", "String", "str", "bool", "i32", "u32", "f64",
        )
        "c", "cpp" -> listOf(
            "int", "char", "float", "double", "struct", "class", "namespace", "return",
            "static", "const", "void", "bool", "auto", "new", "delete", "nullptr",
            "template", "virtual", "override", "public", "private", "protected",
            "include", "define", "ifdef", "endif", "printf", "scanf", "cout", "cin",
        )
        "html" -> listOf(
            "div", "span", "script", "style", "section", "header", "main", "footer",
            "input", "button", "form", "label", "a", "img", "ul", "ol", "li", "table",
            "tr", "td", "th", "p", "h1", "h2", "h3", "nav", "article", "aside",
        )
        "css", "scss" -> listOf(
            "display", "position", "padding", "margin", "color", "background", "font-size",
            "border", "flex", "grid", "width", "height", "overflow", "opacity", "transition",
            "transform", "z-index", "box-shadow", "text-align", "cursor", "gap", "align-items",
            "justify-content", "flex-direction", "grid-template-columns",
        )
        "sql" -> listOf(
            "SELECT", "FROM", "WHERE", "ORDER BY", "GROUP BY", "HAVING", "LIMIT",
            "INSERT INTO", "UPDATE", "DELETE", "JOIN", "LEFT JOIN", "INNER JOIN",
            "CREATE TABLE", "DROP TABLE", "ALTER TABLE", "INDEX", "PRIMARY KEY",
            "FOREIGN KEY", "NOT NULL", "UNIQUE", "DEFAULT", "COUNT", "SUM", "AVG", "MAX", "MIN",
        )
        "json" -> listOf("true", "false", "null")
        else -> listOf("return", "if", "else", "for", "while", "class", "function", "import")
    }
}
