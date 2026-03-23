package com.vsdroid.app.data.model

/**
 * Editor and appearance preferences persisted via DataStore.
 */
data class AppSettings(
    val useDarkTheme: Boolean    = true,
    val useDynamicColor: Boolean = true,
    val fontSize: Int            = 14,
    val wordWrap: Boolean        = true,
    val showLineNumbers: Boolean = true,
    val showMinimap: Boolean     = false,
    val tabSize: Int             = 4,
    val autoSave: Boolean        = false,
    val colorScheme: ColorScheme = ColorScheme.VS_DARK,
    // AI Assistant
    val aiEnabled: Boolean            = true,
    val llmBaseUrl: String            = "local://on-device",
    val llmApiKey: String             = "",
    val llmModel: String              = "on-device-assistant",
    val autocompleteEnabled: Boolean  = true,
    val aiRuntimeMode: String         = "lite", // "lite" | "model-pack" | "api"
    val modelPackUrl: String          = "",
    val modelPackFileName: String     = "qwen2.5-coder-1_5b-q4_k_m.gguf",
    val modelPackDownloadId: Long     = -1L,
    val modelPackDownloadSizeWarnThresholdGb: Double = 2.0,
    val testModeEnabled: Boolean      = false,
    val testModeSecret: String        = "",
    // UI Language
    val language: String              = "en",  // "en" | "pt"
    // Algorithm Language
    val algorithmLanguage: String     = "en",  // "pt" | "en"
    // Execution architecture strategy
    val executionStrategy: String     = "termux", // "termux" | "wasm" | "cloud"
    // First launch
    val hasViewedOnboarding: Boolean   = false,
    val onboardingCompletedAt: Long   = 0L,
)

enum class ColorScheme(val displayName: String) {
    VS_DARK("Dark+ (VS Code)"),
    VS_LIGHT("Light+ (VS Code)"),
    MONOKAI("Monokai"),
    ONE_DARK("One Dark Pro"),
    DRACULA("Dracula"),
    SOLARIZED_DARK("Solarized Dark"),
    SOLARIZED_LIGHT("Solarized Light"),
    GITHUB_DARK("GitHub Dark"),
}
