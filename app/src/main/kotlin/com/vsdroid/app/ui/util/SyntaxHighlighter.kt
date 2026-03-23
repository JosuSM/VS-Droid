package com.vsdroid.app.ui.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.vsdroid.app.ui.theme.SyntaxColors
import kotlin.Pair
import kotlin.collections.emptyList
import kotlin.collections.listOf
import kotlin.text.Regex
import kotlin.text.RegexOption

/**
 * Lightweight regex-based syntax highlighter for the code editor.
 *
 * Applies coloured [SpanStyle]s to matched token ranges using
 * [buildAnnotatedString]. Tokens are applied in priority order so that
 * higher-priority patterns (strings, comments) are not re-coloured by
 * subsequent lower-priority passes.
 */
object SyntaxHighlighter {

    fun highlight(code: String, languageId: String): AnnotatedString {
        if (code.isEmpty()) return AnnotatedString(code)
        
        val patterns = patternsFor(languageId)
        if (patterns.isEmpty()) return AnnotatedString(code)

        // Track covered ranges to avoid overlapping spans
        val covered = BooleanArray(code.length)

        return buildAnnotatedString {
            append(code)
            for ((regex, color) in patterns) {
                try {
                    for (match in regex.findAll(code)) {
                        val start = match.range.first
                        val end   = match.range.last + 1
                        // Only apply if range is not already coloured and within bounds
                        if (start >= 0 && end <= code.length && (start until end).none { covered[it] }) {
                            addStyle(SpanStyle(color = color), start, end)
                            for (i in start until end) covered[i] = true
                        }
                    }
                } catch (e: Exception) {
                    // Skip this pattern if it fails
                    continue
                }
            }
        }
    }

    // Pattern tables

    private fun patternsFor(languageId: String): List<Pair<Regex, Color>> = when (languageId) {
        "kotlin", "kts"  -> kotlinPatterns
        "java"           -> javaPatterns
        "python"         -> pythonPatterns
        "javascript",
        "javascriptreact"-> jsPatterns
        "typescript",
        "typescriptreact"-> tsPatterns
        "html"           -> htmlPatterns
        "css", "scss"    -> cssPatterns
        "xml"            -> xmlPatterns
        "json"           -> jsonPatterns
        "shellscript"    -> shellPatterns
        "rust"           -> rustPatterns
        "dart"           -> dartPatterns
        "go"             -> goPatterns
        "c", "cpp"       -> cPatterns
        "alg", "algpt"   -> algoPtPatterns
        "algo", "algen"  -> algoEnPatterns
        else             -> emptyList()
    }

    // Pseudocódigo Português
    private val algoPtPatterns = listOf(
        Regex("//.*|//.*") to SyntaxColors.comment,
        Regex("\\{.*?\\}", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("\\b(Algoritmo|FimAlgoritmo|Inicio|Fim|Procedimento|FimProcedimento|Funcao|FimFuncao|Retorne|Se|Entao|FimSe|Senao|Escolha|Caso|OutroCaso|FimEscolha|Para|De|Ate|Passo|FimPara|Enquanto|FimEnquanto|Repita|FimRepita|Ate|Leia|Escreva|EscrevaL|Var|Tipo|Vetor|Matriz|Real|Inteiro|Logico|Caractere|Literal|Verdadeiro|Falso|E|Ou|Nao|Mod|Div|e|ou|nao|mod|div)\\b") to SyntaxColors.keyword,
        Regex("\\b\\d+(\\\\.\\d+)?\\b") to SyntaxColors.number,
        Regex("\\b([A-Z]\\w*)(?=\\s*\\()" ) to SyntaxColors.function,
    )

    // Pseudocode English
    private val algoEnPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("\\b(Algorithm|Begin|End|Procedure|Function|Return|If|Then|EndIf|Else|ElseIf|Case|Of|EndCase|Otherwise|For|To|By|Step|EndFor|While|EndWhile|Repeat|Until|Read|Write|Print|Display|Input|Output|Var|Type|Array|Real|Integer|Boolean|String|Char|True|False|And|Or|Not|Mod|Div|and|or|not|mod|div)\\b") to SyntaxColors.keyword,
        Regex("\\b\\d+(\\\\.\\d+)?\\b") to SyntaxColors.number,
        Regex("\\b([A-Z]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // Kotlin
    private val kotlinPatterns = listOf(
        // Line comments
        Regex("//.*") to SyntaxColors.comment,
        // Block comments
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        // String literals (triple-quoted)
        Regex("\"\"\".*?\"\"\"", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.string,
        // String literals (double-quoted)
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        // Char literals
        Regex("'(?:[^'\\\\]|\\\\.)'") to SyntaxColors.string,
        // Annotations
        Regex("@\\w+") to SyntaxColors.annotation,
        // Keywords
        Regex("\\b(fun|val|var|class|object|interface|enum|sealed|data|abstract|open|override|suspend|return|if|else|when|for|while|do|in|is|as|by|companion|constructor|init|import|package|typealias|inline|reified|crossinline|noinline|infix|operator|external|actual|expect|private|protected|internal|public|lateinit|const|throw|try|catch|finally|break|continue|null|true|false)\\b") to SyntaxColors.keyword,
        // Built-in types
        Regex("\\b(String|Int|Long|Float|Double|Boolean|Unit|Any|Nothing|List|Map|Set|Array|Pair|Triple|Char|Byte|Short)\\b") to SyntaxColors.type,
        // Numbers
        Regex("\\b\\d+(\\.\\d+)?([fLuU]*)\\b") to SyntaxColors.number,
        // Function calls
        Regex("\\b([a-z]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // Java
    private val javaPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)'") to SyntaxColors.string,
        Regex("@\\w+") to SyntaxColors.annotation,
        Regex("\\b(public|private|protected|static|final|abstract|class|interface|enum|extends|implements|new|return|void|if|else|for|while|do|switch|case|break|continue|throw|throws|try|catch|finally|import|package|this|super|instanceof|null|true|false|synchronized|volatile|transient|native|strictfp|default)\\b") to SyntaxColors.keyword,
        Regex("\\b(String|int|long|float|double|boolean|char|byte|short|Integer|Long|Float|Double|Boolean|Char|Byte|Short|Object|List|Map|Set|Array|void)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?[fLdD]?\\b") to SyntaxColors.number,
        Regex("\\b([A-Z]\\w*)\\b") to SyntaxColors.type,
        Regex("\\b([a-z]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // Python
    private val pythonPatterns = listOf(
        Regex("#.*") to SyntaxColors.comment,
        Regex("\"\"\".*?\"\"\"", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.string,
        Regex("'''.*?'''", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.string,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("@\\w+") to SyntaxColors.annotation,
        Regex("\\b(def|class|import|from|as|return|if|elif|else|for|while|in|not|and|or|is|None|True|False|pass|break|continue|raise|try|except|finally|with|yield|lambda|global|nonlocal|del|assert|async|await)\\b") to SyntaxColors.keyword,
        Regex("\\b(int|str|float|bool|list|dict|set|tuple|bytes|bytearray|complex|type|object|super|print|len|range|enumerate|zip|map|filter|sorted|reversed)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?([jJ]?)\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // JavaScript
    private val jsPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("`(?:[^`\\\\]|\\\\.)*`", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.string,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("\\b(const|let|var|function|class|extends|return|if|else|for|while|do|of|in|new|delete|typeof|instanceof|void|throw|try|catch|finally|import|export|default|async|await|yield|switch|case|break|continue|null|undefined|true|false|this|super|static|get|set)\\b") to SyntaxColors.keyword,
        Regex("\\b(String|Number|Boolean|Array|Object|Promise|Map|Set|Symbol|BigInt|Date|RegExp|Error|console|Math|JSON)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?([nN]?)\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // TypeScript
    private val tsPatterns = jsPatterns + listOf(
        Regex("\\b(interface|type|enum|namespace|declare|abstract|readonly|as|keyof|typeof|infer|never|any|unknown|void)\\b") to SyntaxColors.keyword,
    )

    // HTML
    private val htmlPatterns = listOf(
        Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("</?(\\w+)") to SyntaxColors.keyword,
        Regex("\\b([\\w\\-]+)(?=\\s*=)") to SyntaxColors.property,
        Regex("&\\w+;") to SyntaxColors.annotation,
    )

    // CSS
    private val cssPatterns = listOf(
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("#[\\da-fA-F]{3,8}\\b") to SyntaxColors.constant,
        Regex("\\b\\d+(\\.\\d+)?(px|em|rem|vh|vw|%|pt|pc|in|cm|mm|ex|ch|deg|rad|s|ms)?\\b") to SyntaxColors.number,
        Regex("@[\\w\\-]+") to SyntaxColors.annotation,
        Regex(":[\\w\\-]+") to SyntaxColors.keyword,
        Regex("\\.[\\w\\-]+|#[\\w\\-]+") to SyntaxColors.function,
        Regex("[\\w\\-]+(?=\\s*:)") to SyntaxColors.property,
    )

    // XML
    private val xmlPatterns = listOf(
        Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("</?(\\w[\\w.:\\-]*)") to SyntaxColors.keyword,
        Regex("\\b([\\w:]+)(?=\\s*=)") to SyntaxColors.property,
    )

    // JSON
    private val jsonPatterns = listOf(
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"(?=\\s*:)") to SyntaxColors.property,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("\\b(true|false|null)\\b") to SyntaxColors.keyword,
        Regex("-?\\b\\d+(\\.\\d+)?([eE][+-]?\\d+)?\\b") to SyntaxColors.number,
    )

    // Shell
    private val shellPatterns = listOf(
        Regex("#.*") to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("\\$(\\{[^}]*\\}|\\w+)") to SyntaxColors.variable,
        Regex("\\b(if|then|else|elif|fi|for|while|do|done|case|esac|function|return|exit|in|local|export|source|echo|cd|ls|mkdir|rm|cp|mv|grep|awk|sed|curl|wget)\\b") to SyntaxColors.keyword,
        Regex("\\b\\d+\\b") to SyntaxColors.number,
    )

    // Rust
    private val rustPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("#\\[.*?\\]") to SyntaxColors.annotation,
        Regex("\\b(fn|let|mut|const|struct|enum|impl|trait|mod|use|pub|priv|crate|super|self|Self|type|where|for|if|else|match|while|loop|return|break|continue|move|async|await|dyn|extern|unsafe|ref|in|as|and|or|not)\\b") to SyntaxColors.keyword,
        Regex("\\b(i8|i16|i32|i64|i128|isize|u8|u16|u32|u64|u128|usize|f32|f64|bool|char|str|String|Vec|Box|Option|Result|HashMap|HashSet)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?(_[a-z0-9]+)?\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // Dart
    private val dartPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"\"\".*?\"\"\"", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.string,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("@\\w+") to SyntaxColors.annotation,
        Regex("\\b(var|final|const|late|class|abstract|interface|mixin|enum|extends|implements|with|new|return|if|else|for|while|do|in|is|as|throw|try|catch|finally|rethrow|import|export|library|part|show|hide|async|await|sync|yield|null|true|false|this|super|static|get|set|factory|external|covariant)\\b") to SyntaxColors.keyword,
        Regex("\\b(String|int|double|bool|num|dynamic|Object|List|Map|Set|Iterable|Future|Stream|void|Never|Symbol)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // Go
    private val goPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("`[^`]*`") to SyntaxColors.string,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)*'") to SyntaxColors.string,
        Regex("\\b(func|var|const|type|struct|interface|package|import|return|if|else|for|range|switch|case|default|break|continue|goto|defer|go|select|chan|map|fallthrough|nil|true|false)\\b") to SyntaxColors.keyword,
        Regex("\\b(string|int|int8|int16|int32|int64|uint|uint8|uint16|uint32|uint64|float32|float64|complex64|complex128|bool|byte|rune|error|any)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )

    // C / C++
    private val cPatterns = listOf(
        Regex("//.*") to SyntaxColors.comment,
        Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL) to SyntaxColors.comment,
        Regex("\"(?:[^\"\\\\]|\\\\.)*\"") to SyntaxColors.string,
        Regex("'(?:[^'\\\\]|\\\\.)'") to SyntaxColors.string,
        Regex("#\\s*\\w+") to SyntaxColors.annotation,
        Regex("\\b(auto|break|case|char|const|continue|default|do|double|else|enum|extern|float|for|goto|if|int|long|register|return|short|signed|sizeof|static|struct|switch|typedef|union|unsigned|void|volatile|while|class|namespace|template|this|new|delete|public|private|protected|virtual|override|inline|nullptr|true|false)\\b") to SyntaxColors.keyword,
        Regex("\\b(int|long|short|char|float|double|bool|void|size_t|uint8_t|uint16_t|uint32_t|uint64_t|int8_t|int16_t|int32_t|int64_t|string|vector|map|set|unordered_map|unordered_set|pair|tuple)\\b") to SyntaxColors.type,
        Regex("\\b\\d+(\\.\\d+)?([uUlLfF]*)\\b") to SyntaxColors.number,
        Regex("\\b([a-z_]\\w*)(?=\\s*\\()") to SyntaxColors.function,
    )
}
