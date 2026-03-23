package com.vsdroid.app.ui.util

/**
 * Bilingual string resources for the entire VS Droid UI.
 * Usage:  val s = Strings.get(settings.language)
 */
data class AppStrings(
    val ok: String,
    val cancel: String,
    val save: String,
    val dismiss: String,
    val close: String,
    val create: String,
    // Editor / tabs
    val openFileHint: String,
    val runtimeNotFound: String,
    val runtimeNotFoundMsg: String,
    val getTermux: String,
    val setupGuide: String,
    // Explorer
    val explorer: String,
    val search: String,
    val aiAssistant: String,
    val newFile: String,
    val newFolder: String,
    val renameFile: String,
    val fileNameLabel: String,
    val folderNameLabel: String,
    val fileNameHint: String,
    // Terminal
    val terminalHint: String,
    val commandHintText: String,
    // Menu
    val menu: String,
    val showTerminal: String,
    val hideTerminal: String,
    val settings: String,
    // Settings sections
    val sectionAppearance: String,
    val sectionEditor: String,
    val sectionAi: String,
    val sectionOpenSourceModels: String,
    val sectionLanguage: String,
    val sectionRuntime: String,
    val sectionExecution: String,
    val executionStrategyNote: String,
    val executionTermux: String,
    val executionWasm: String,
    val executionCloud: String,
    val aiPresetNote: String,
    val aiModelDeepSeekCoder: String,
    val aiModelQwenCoder: String,
    val aiModelDeepSeekR1: String,
    // Feedback
    val saved: String,
    val errorPrefix: String,
    // Storage
    val limitedAccess: String,
    // Setup guide
    val setupGuideTitle: String,
    val setupGuideSubtitle: String,
)

object Strings {

    val en = AppStrings(
        ok                   = "OK",
        cancel               = "Cancel",
        save                 = "Save",
        dismiss              = "Dismiss",
        close                = "Close",
        create               = "Create",
        openFileHint         = "Open a file to start editing",
        runtimeNotFound      = "Runtime Not Found",
        runtimeNotFoundMsg   = "VS Droid could not run the requested command with Termux.\n\n" +
                       "Check in Termux:\n" +
                       "  pkg install python\n  pkg install nodejs\n\n" +
                       "Also ensure ~/.termux/termux.properties contains:\n" +
                       "  allow-external-apps=true\n\n" +
                       "Then grant VS Droid the additional permission \"Run commands in Termux environment\" and restart Termux.\n\n" +
                               "Tap \"Setup Guide\" for step-by-step instructions.",
        getTermux            = "Get Termux",
        setupGuide           = "Setup Guide",
        explorer             = "Explorer",
        search               = "Search",
        aiAssistant          = "AI Assistant",
        newFile              = "New File",
        newFolder            = "New Folder",
        renameFile           = "Rename File",
        fileNameLabel        = "File name",
        folderNameLabel      = "Folder name",
        fileNameHint         = "e.g. main.py",
        terminalHint         = "Type 'help' to see built-in commands.\n$ _",
        commandHintText      = "command...",
        menu                 = "Menu",
        showTerminal         = "Show Terminal",
        hideTerminal         = "Hide Terminal",
        settings             = "Settings",
        sectionAppearance    = "Appearance",
        sectionEditor        = "Editor",
        sectionAi            = "AI Assistant",
        sectionOpenSourceModels = "Open-Source Model Presets",
        sectionLanguage      = "Language",
        sectionRuntime       = "Runtime & Dependencies",
        sectionExecution     = "Execution Strategy",
        executionStrategyNote= "Termux works now. WASM sandbox and Cloud runners are the recommended long-range path.",
        executionTermux      = "Termux (Local)",
        executionWasm        = "WASM Sandbox",
        executionCloud       = "Cloud Runner",
        aiPresetNote         = "Recommended by Gemini for coding AI. Requires an OpenAI-compatible endpoint (Ollama/vLLM).",
        aiModelDeepSeekCoder = "DeepSeek Coder",
        aiModelQwenCoder     = "Qwen 2.5 Coder",
        aiModelDeepSeekR1    = "DeepSeek R1 1.5B",
        saved                = "Saved",
        errorPrefix          = "Error",
        limitedAccess        = "Limited access — tap to grant full storage",
        setupGuideTitle      = "Setup Guide",
        setupGuideSubtitle   = "Install runtimes to run code on this device",
    )

    val pt = AppStrings(
        ok                   = "OK",
        cancel               = "Cancelar",
        save                 = "Guardar",
        dismiss              = "Fechar",
        close                = "Fechar",
        create               = "Criar",
        openFileHint         = "Abre um ficheiro para começar a editar",
        runtimeNotFound      = "Runtime Não Encontrado",
        runtimeNotFoundMsg   = "O VS Droid não conseguiu executar o comando pedido com o Termux.\n\n" +
                       "Confirma no Termux:\n" +
                       "  pkg install python\n  pkg install nodejs\n\n" +
                       "E garante que ~/.termux/termux.properties contém:\n" +
                       "  allow-external-apps=true\n\n" +
                       "Depois dá ao VS Droid a permissão adicional \"Run commands in Termux environment\" e reinicia o Termux.\n\n" +
                               "Toca em \"Guia de Instalação\" para instruções passo a passo.",
        getTermux            = "Obter Termux",
        setupGuide           = "Guia de Instalação",
        explorer             = "Explorador",
        search               = "Pesquisar",
        aiAssistant          = "Assistente IA",
        newFile              = "Novo Ficheiro",
        newFolder            = "Nova Pasta",
        renameFile           = "Renomear Ficheiro",
        fileNameLabel        = "Nome do ficheiro",
        folderNameLabel      = "Nome da pasta",
        fileNameHint         = "ex: main.py",
        terminalHint         = "Escreve 'help' para ver os comandos disponíveis.\n$ _",
        commandHintText      = "comando...",
        menu                 = "Menu",
        showTerminal         = "Mostrar Terminal",
        hideTerminal         = "Ocultar Terminal",
        settings             = "Definições",
        sectionAppearance    = "Aparência",
        sectionEditor        = "Editor",
        sectionAi            = "Assistente IA",
        sectionOpenSourceModels = "Presets de Modelos Open Source",
        sectionLanguage      = "Idioma",
        sectionRuntime       = "Runtime e Dependências",
        sectionExecution     = "Estratégia de Execução",
        executionStrategyNote= "Termux funciona agora. Sandbox WASM e execução na cloud são o caminho de longo alcance.",
        executionTermux      = "Termux (Local)",
        executionWasm        = "Sandbox WASM (Planeado)",
        executionCloud       = "Cloud Runner (Planeado)",
        aiPresetNote         = "Recomendado pelo Gemini para IA de programação. Requer endpoint compatível com OpenAI (Ollama/vLLM).",
        aiModelDeepSeekCoder = "DeepSeek Coder",
        aiModelQwenCoder     = "Qwen 2.5 Coder",
        aiModelDeepSeekR1    = "DeepSeek R1 1.5B",
        saved                = "Guardado",
        errorPrefix          = "Erro",
        limitedAccess        = "Acesso limitado — toca para dar acesso total ao armazenamento",
        setupGuideTitle      = "Guia de Instalação",
        setupGuideSubtitle   = "Instala os runtimes para executar código neste dispositivo",
    )

    fun get(lang: String): AppStrings = if (lang == "pt") pt else en
}
