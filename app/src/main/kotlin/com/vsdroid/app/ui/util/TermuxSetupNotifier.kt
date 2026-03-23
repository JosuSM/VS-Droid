package com.vsdroid.app.ui.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.vsdroid.app.R

/**
 * Shows an accessible, language-specific setup notification with Termux
 * dependencies and IntelliSense activation steps.
 */
object TermuxSetupNotifier {

    private const val CHANNEL_ID = "termux_setup_guides"
    private const val REQUEST_COPY = 4101

    fun notifyLanguageGuide(
        context: Context,
        languageName: String,
        extension: String,
        appLanguage: String,
    ) {
        if (!canPostNotifications(context)) return

        val guide = guideFor(extension, languageName, appLanguage)
        createChannel(context, appLanguage)

        val title = if (appLanguage == "pt") {
            "Setup Termux: ${guide.displayName}"
        } else {
            "Termux Setup: ${guide.displayName}"
        }

        val summary = if (appLanguage == "pt") {
            "Dependências + IntelliSense para ${guide.extension}"
        } else {
            "Dependencies + IntelliSense for ${guide.extension}"
        }

        val notificationId = 1000 + extension.hashCode().ushr(1)

        val copyCommandsTitle = if (appLanguage == "pt") {
            "Comandos Termux (${guide.displayName})"
        } else {
            "Termux commands (${guide.displayName})"
        }

        val copyCommandsPayload = buildString {
            append(copyCommandsTitle)
            append("\n")
            append(guide.installCommands.joinToString("\n") { "$ $it" })
        }

        val copyIntent = Intent(context, TermuxSetupActionReceiver::class.java).apply {
            action = TermuxSetupActionReceiver.ACTION_COPY_COMMANDS
            putExtra(TermuxSetupActionReceiver.EXTRA_COPY_TEXT, copyCommandsPayload)
            putExtra(TermuxSetupActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            setPackage(context.packageName)
        }

        val copyPendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_COPY + notificationId,
            copyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val copyLabel = if (appLanguage == "pt") "Copiar comandos" else "Copy commands"

        val bigText = buildString {
            if (appLanguage == "pt") {
                append("Instalar no Termux:\n")
                append(guide.installCommands.joinToString("\n") { "$ $it" })
                append("\n\nAtivar IntelliSense:\n")
                append(guide.intelliSenseSteps.joinToString("\n") { "- $it" })
                append("\n\nNota: No VS Droid ativa Settings > AI Assistant > Autocomplete e mantém Test Mode desligado.")
            } else {
                append("Install in Termux:\n")
                append(guide.installCommands.joinToString("\n") { "$ $it" })
                append("\n\nEnable IntelliSense:\n")
                append(guide.intelliSenseSteps.joinToString("\n") { "- $it" })
                append("\n\nNote: In VS Droid enable Settings > AI Assistant > Autocomplete and keep Test Mode disabled.")
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setAutoCancel(true)
            .addAction(0, copyLabel, copyPendingIntent)
            .build()

        NotificationManagerCompat.from(context)
            .notify(notificationId, notification)
    }

    fun dialogMessageFor(
        extension: String,
        fallbackName: String,
        appLanguage: String,
    ): String {
        val guide = guideFor(normalizeExtension(extension), fallbackName, appLanguage)
        return if (appLanguage == "pt") {
            buildString {
                append("Dependências do Termux para ${guide.displayName}:\n\n")
                append(guide.installCommands.joinToString("\n") { "  $it" })
                append("\n\nIntelliSense sugerido:\n")
                append(guide.intelliSenseSteps.joinToString("\n") { "- $it" })
            }
        } else {
            buildString {
                append("Termux dependencies for ${guide.displayName}:\n\n")
                append(guide.installCommands.joinToString("\n") { "  $it" })
                append("\n\nSuggested IntelliSense:\n")
                append(guide.intelliSenseSteps.joinToString("\n") { "- $it" })
            }
        }
    }

    private fun createChannel(context: Context, appLanguage: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val name = if (appLanguage == "pt") "Guias Termux" else "Termux Guides"
        val description = if (appLanguage == "pt") {
            "Dependências e IntelliSense por linguagem"
        } else {
            "Per-language dependencies and IntelliSense setup"
        }

        val channel = NotificationChannel(
            CHANNEL_ID,
            name,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            this.description = description
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }

        manager.createNotificationChannel(channel)
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun normalizeExtension(extension: String): String {
        if (extension.isBlank()) return extension
        return if (extension.startsWith('.')) extension.lowercase() else ".${extension.lowercase()}"
    }

    private fun tr(appLanguage: String, pt: String, en: String): String =
        if (appLanguage == "pt") pt else en

    private fun guideFor(extension: String, fallbackName: String, appLanguage: String): TermuxGuide = when (normalizeExtension(extension)) {
        ".kt", ".kts" -> TermuxGuide(
            displayName = "Kotlin",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install openjdk-17 kotlin"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Instalar Kotlin Language Server (kotlin-language-server)", "Install Kotlin Language Server (kotlin-language-server)"),
                tr(appLanguage, "Iniciar o servidor: kotlin-language-server", "Start the server: kotlin-language-server"),
                tr(appLanguage, "No VS Droid, abrir ficheiro .kt e confirmar Autocomplete ativo", "In VS Droid, open a .kt file and confirm Autocomplete is enabled"),
            ),
        )
        ".java" -> TermuxGuide(
            displayName = "Java",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install openjdk-17"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Instalar Eclipse JDT Language Server (jdtls)", "Install Eclipse JDT Language Server (jdtls)"),
                tr(appLanguage, "Executar jdtls no projeto Java", "Run jdtls in your Java project"),
                tr(appLanguage, "No VS Droid, ativar Autocomplete em Settings > AI Assistant", "In VS Droid, enable Autocomplete in Settings > AI Assistant"),
            ),
        )
        ".py" -> TermuxGuide(
            displayName = "Python",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install python", "pip install python-lsp-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar LSP: pylsp", "Start LSP: pylsp"),
                tr(appLanguage, "Opcional: pip install rope pyflakes autopep8", "Optional: pip install rope pyflakes autopep8"),
                tr(appLanguage, "No VS Droid, abrir .py e manter Autocomplete ativo", "In VS Droid, open .py files and keep Autocomplete enabled"),
            ),
        )
        ".js", ".mjs", ".cjs" -> TermuxGuide(
            displayName = "JavaScript",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g typescript typescript-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar: typescript-language-server --stdio", "Start: typescript-language-server --stdio"),
                tr(appLanguage, "Opcional: npm i -g vscode-langservers-extracted", "Optional: npm i -g vscode-langservers-extracted"),
                tr(appLanguage, "No VS Droid, ativar Autocomplete", "In VS Droid, enable Autocomplete"),
            ),
        )
        ".ts" -> TermuxGuide(
            displayName = "TypeScript",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g typescript typescript-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar: typescript-language-server --stdio", "Start: typescript-language-server --stdio"),
                tr(appLanguage, "Garantir que o comando tsc funciona", "Ensure the tsc command works"),
                tr(appLanguage, "No VS Droid, abrir .ts e ativar Autocomplete", "In VS Droid, open .ts files and enable Autocomplete"),
            ),
        )
        ".tsx" -> TermuxGuide(
            displayName = "TypeScript React",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g typescript typescript-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar: typescript-language-server --stdio", "Start: typescript-language-server --stdio"),
                tr(appLanguage, "Instalar dependências do projeto com npm install quando aplicável", "Install project dependencies with npm install when applicable"),
                tr(appLanguage, "No VS Droid, abrir .tsx e ativar Autocomplete", "In VS Droid, open .tsx files and enable Autocomplete"),
            ),
        )
        ".jsx" -> TermuxGuide(
            displayName = "JavaScript React",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g typescript typescript-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar: typescript-language-server --stdio", "Start: typescript-language-server --stdio"),
                tr(appLanguage, "Instalar dependências do projeto com npm install quando aplicável", "Install project dependencies with npm install when applicable"),
                tr(appLanguage, "No VS Droid, abrir .jsx e ativar Autocomplete", "In VS Droid, open .jsx files and enable Autocomplete"),
            ),
        )
        ".dart" -> TermuxGuide(
            displayName = "Dart",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install dart"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar dart language-server (Dart Analysis Server)", "Use dart language-server (Dart Analysis Server)"),
                tr(appLanguage, "Se necessário, instalar SDK manualmente", "If needed, install the SDK manually"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".html", ".htm" -> TermuxGuide(
            displayName = "HTML",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g vscode-langservers-extracted"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar html-language-server", "Start html-language-server"),
                tr(appLanguage, "Confirmar snippets e sugestões de tags", "Confirm snippets and tag suggestions"),
                tr(appLanguage, "No VS Droid, Autocomplete ligado", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".css" -> TermuxGuide(
            displayName = "CSS",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g vscode-langservers-extracted"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar css-language-server", "Start css-language-server"),
                tr(appLanguage, "Para SCSS, usar css-languageserver igualmente", "For SCSS, use css-language-server as well"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".scss", ".sass" -> TermuxGuide(
            displayName = "SCSS",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g vscode-langservers-extracted sass"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar css-language-server", "Start css-language-server"),
                tr(appLanguage, "Usar sass para compilar quando necessário", "Use sass to compile when needed"),
                tr(appLanguage, "No VS Droid, abrir .scss/.sass com Autocomplete ativo", "In VS Droid, open .scss/.sass files with Autocomplete enabled"),
            ),
        )
        ".rs" -> TermuxGuide(
            displayName = "Rust",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install rust", "rustup component add rust-analyzer"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar rust-analyzer", "Start rust-analyzer"),
                tr(appLanguage, "No projeto, criar Cargo.toml", "In the project, create Cargo.toml"),
                tr(appLanguage, "No VS Droid, abrir .rs com Autocomplete ativo", "In VS Droid, open .rs files with Autocomplete enabled"),
            ),
        )
        ".go" -> TermuxGuide(
            displayName = "Go",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install golang", "go install golang.org/x/tools/gopls@latest"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Adicionar ~/go/bin ao PATH", "Add ~/go/bin to PATH"),
                tr(appLanguage, "Iniciar gopls", "Start gopls"),
                tr(appLanguage, "No VS Droid, ativar Autocomplete", "In VS Droid, enable Autocomplete"),
            ),
        )
        ".cpp", ".cc", ".cxx", ".h", ".hpp" -> TermuxGuide(
            displayName = "C++",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install clang", "pkg install clang-tools"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar clangd para sugestões e diagnósticos", "Use clangd for suggestions and diagnostics"),
                tr(appLanguage, "Gerar compile_commands.json quando possível", "Generate compile_commands.json when possible"),
                tr(appLanguage, "No VS Droid, abrir .cpp com Autocomplete ativo", "In VS Droid, open .cpp files with Autocomplete enabled"),
            ),
        )
        ".c" -> TermuxGuide(
            displayName = "C",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install clang", "pkg install clang-tools"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar clangd para C", "Start clangd for C"),
                tr(appLanguage, "Configurar includes/flags do projeto", "Configure include paths and project flags"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".sh", ".bash", ".zsh" -> TermuxGuide(
            displayName = "Shell",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install bash zsh", "pkg install shellcheck shfmt", "npm i -g bash-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar bash-language-server", "Use bash-language-server"),
                tr(appLanguage, "Executar shellcheck para lint", "Run shellcheck for linting"),
                tr(appLanguage, "No VS Droid, usar Autocomplete + snippets", "In VS Droid, use Autocomplete + snippets"),
            ),
        )
        ".json", ".jsonc" -> TermuxGuide(
            displayName = "JSON",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g vscode-langservers-extracted"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar json-language-server", "Start json-language-server"),
                tr(appLanguage, "Validar com json schemas", "Validate with JSON schemas"),
                tr(appLanguage, "No VS Droid, Autocomplete ligado", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".xml" -> TermuxGuide(
            displayName = "XML",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install libxml2"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar xmllint para validação", "Use xmllint for validation"),
                tr(appLanguage, "Opcional: instalar LemMinX para LSP XML", "Optional: install LemMinX for XML LSP"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".md", ".markdown" -> TermuxGuide(
            displayName = "Markdown",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g markdownlint-cli2"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Opcional: instalar marksman (LSP Markdown)", "Optional: install marksman (Markdown LSP)"),
                tr(appLanguage, "Usar lint para estrutura e links", "Use linting for structure and links"),
                tr(appLanguage, "No VS Droid, ativar Autocomplete", "In VS Droid, enable Autocomplete"),
            ),
        )
        ".sql" -> TermuxGuide(
            displayName = "SQL",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install sqlite", "npm i -g sql-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar sql-language-server up --method stdio", "Start sql-language-server up --method stdio"),
                tr(appLanguage, "Configurar conexão ao motor SQL", "Configure the SQL engine connection"),
                tr(appLanguage, "No VS Droid, abrir .sql com Autocomplete ativo", "In VS Droid, open .sql files with Autocomplete enabled"),
            ),
        )
        ".yml", ".yaml" -> TermuxGuide(
            displayName = "YAML",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g yaml-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar yaml-language-server --stdio", "Start yaml-language-server --stdio"),
                tr(appLanguage, "Associar schemas quando necessário", "Associate schemas when needed"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".gradle", ".groovy" -> TermuxGuide(
            displayName = "Groovy",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install groovy openjdk-17"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar Groovy Language Server quando disponível", "Use Groovy Language Server when available"),
                tr(appLanguage, "Executar groovy ou gradle conforme o projeto", "Run groovy or gradle according to your project"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".toml" -> TermuxGuide(
            displayName = "TOML",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install nodejs-lts", "npm i -g taplo-cli"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar taplo para validação e formatação", "Use taplo for validation and formatting"),
                tr(appLanguage, "Associar schemas TOML quando necessário", "Associate TOML schemas when needed"),
                tr(appLanguage, "No VS Droid, manter Autocomplete ativo", "In VS Droid, keep Autocomplete enabled"),
            ),
        )
        ".rb" -> TermuxGuide(
            displayName = "Ruby",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install ruby", "gem install solargraph rubocop"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar solargraph socket ou stdio", "Start solargraph in socket or stdio mode"),
                tr(appLanguage, "Usar rubocop para lint", "Use rubocop for linting"),
                tr(appLanguage, "No VS Droid, abrir .rb com Autocomplete ativo", "In VS Droid, open .rb files with Autocomplete enabled"),
            ),
        )
        ".php" -> TermuxGuide(
            displayName = "PHP",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install php composer", "composer global require felixfbecker/language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Iniciar o language server PHP quando configurado", "Start the PHP language server when configured"),
                tr(appLanguage, "Usar composer para dependências do projeto", "Use composer for project dependencies"),
                tr(appLanguage, "No VS Droid, abrir .php com Autocomplete ativo", "In VS Droid, open .php files with Autocomplete enabled"),
            ),
        )
        ".swift" -> TermuxGuide(
            displayName = "Swift",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install clang git cmake ninja"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Swift em Android/Termux requer toolchain manual", "Swift on Android/Termux requires manual toolchain setup"),
                tr(appLanguage, "Se usares sourcekit-lsp, instala a toolchain compatível manualmente", "If you use sourcekit-lsp, install a compatible toolchain manually"),
                tr(appLanguage, "No VS Droid, usa Autocomplete local como fallback", "In VS Droid, use local Autocomplete as fallback"),
            ),
        )
        ".cs" -> TermuxGuide(
            displayName = "C#",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install dotnet"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar OmniSharp ou C# Dev Kit quando disponível", "Use OmniSharp or C# Dev Kit when available"),
                tr(appLanguage, "Criar projeto com dotnet new quando aplicável", "Create a project with dotnet new when applicable"),
                tr(appLanguage, "No VS Droid, abrir .cs com Autocomplete ativo", "In VS Droid, open .cs files with Autocomplete enabled"),
            ),
        )
        ".lua" -> TermuxGuide(
            displayName = "Lua",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install lua luarocks", "luarocks install lua-language-server"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Instalar ou iniciar lua-language-server", "Install or start lua-language-server"),
                tr(appLanguage, "Usar luarocks para dependências do projeto", "Use luarocks for project dependencies"),
                tr(appLanguage, "No VS Droid, abrir .lua com Autocomplete ativo", "In VS Droid, open .lua files with Autocomplete enabled"),
            ),
        )
        ".r" -> TermuxGuide(
            displayName = "R",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade", "pkg install r-base"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Usar languageserver no R: install.packages('languageserver')", "Use languageserver in R: install.packages('languageserver')"),
                tr(appLanguage, "Executar R e instalar pacotes do projeto", "Run R and install project packages"),
                tr(appLanguage, "No VS Droid, abrir .r com Autocomplete ativo", "In VS Droid, open .r files with Autocomplete enabled"),
            ),
        )
        ".alg" -> TermuxGuide(
            displayName = tr(appLanguage, "Pseudocódigo PT", "Pseudocode PT"),
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Sem dependência obrigatória no Termux", "No mandatory Termux dependency"),
                tr(appLanguage, "Usar editor do VS Droid com syntax highlight .alg", "Use VS Droid editor with .alg syntax highlighting"),
                tr(appLanguage, "Ativar Autocomplete para sugestões locais", "Enable Autocomplete for local suggestions"),
            ),
        )
        ".algo" -> TermuxGuide(
            displayName = tr(appLanguage, "Pseudocódigo EN", "Pseudocode EN"),
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Sem dependência obrigatória no Termux", "No mandatory Termux dependency"),
                tr(appLanguage, "Usar syntax highlight .algo no VS Droid", "Use VS Droid syntax highlighting for .algo"),
                tr(appLanguage, "Ativar Autocomplete para sugestões locais", "Enable Autocomplete for local suggestions"),
            ),
        )
        ".txt" -> TermuxGuide(
            displayName = "Plain Text",
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Não requer compilador/runtime", "No compiler/runtime required"),
                tr(appLanguage, "Autocomplete oferece sugestões locais simples", "Autocomplete provides simple local suggestions"),
            ),
        )
        else -> TermuxGuide(
            displayName = fallbackName,
            extension = extension,
            installCommands = listOf("pkg update && pkg upgrade"),
            intelliSenseSteps = listOf(
                tr(appLanguage, "Ativar Autocomplete no VS Droid", "Enable VS Droid Autocomplete"),
                tr(appLanguage, "Usar language server no Termux quando disponível", "Use a language server in Termux when available"),
            ),
        )
    }

    private data class TermuxGuide(
        val displayName: String,
        val extension: String,
        val installCommands: List<String>,
        val intelliSenseSteps: List<String>,
    )
}
