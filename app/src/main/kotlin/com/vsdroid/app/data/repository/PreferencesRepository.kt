package com.vsdroid.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vsdroid.app.data.model.AppSettings
import com.vsdroid.app.data.model.ColorScheme
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vsdroid_settings")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val DARK_THEME    = booleanPreferencesKey("dark_theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val FONT_SIZE     = intPreferencesKey("font_size")
        val WORD_WRAP     = booleanPreferencesKey("word_wrap")
        val LINE_NUMBERS  = booleanPreferencesKey("line_numbers")
        val MINIMAP       = booleanPreferencesKey("minimap")
        val TAB_SIZE      = intPreferencesKey("tab_size")
        val AUTO_SAVE     = booleanPreferencesKey("auto_save")
        val COLOR_SCHEME  = stringPreferencesKey("color_scheme")
        // AI
        val AI_ENABLED      = booleanPreferencesKey("ai_enabled")
        val LLM_BASE_URL    = stringPreferencesKey("llm_base_url")
        val LLM_API_KEY     = stringPreferencesKey("llm_api_key")
        val LLM_MODEL       = stringPreferencesKey("llm_model")
        val AUTOCOMPLETE    = booleanPreferencesKey("autocomplete_enabled")
        val AI_RUNTIME_MODE = stringPreferencesKey("ai_runtime_mode")
        val MODEL_PACK_URL  = stringPreferencesKey("model_pack_url")
        val MODEL_PACK_FILE = stringPreferencesKey("model_pack_file")
        val MODEL_PACK_DOWNLOAD_ID = longPreferencesKey("model_pack_download_id")
        val MODEL_PACK_SIZE_WARN_THRESHOLD = stringPreferencesKey("model_pack_size_warn_threshold_gb")
        val TEST_MODE_ENABLED = booleanPreferencesKey("test_mode_enabled")
        val TEST_MODE_SECRET = stringPreferencesKey("test_mode_secret")
        val LANGUAGE        = stringPreferencesKey("language")
        val ALGORITHM_LANGUAGE = stringPreferencesKey("algorithm_language")
        val EXECUTION_STRATEGY = stringPreferencesKey("execution_strategy")
        val HAS_VIEWED_ONBOARDING = booleanPreferencesKey("has_viewed_onboarding")
        val ONBOARDING_COMPLETED_AT = longPreferencesKey("onboarding_completed_at")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            useDarkTheme    = prefs[Keys.DARK_THEME]    ?: true,
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            fontSize        = prefs[Keys.FONT_SIZE]     ?: 14,
            wordWrap        = prefs[Keys.WORD_WRAP]     ?: true,
            showLineNumbers = prefs[Keys.LINE_NUMBERS]  ?: true,
            showMinimap     = prefs[Keys.MINIMAP]       ?: false,
            tabSize         = prefs[Keys.TAB_SIZE]      ?: 4,
            autoSave        = prefs[Keys.AUTO_SAVE]     ?: false,
            colorScheme     = prefs[Keys.COLOR_SCHEME]
                ?.let { runCatching { ColorScheme.valueOf(it) }.getOrNull() }
                ?: ColorScheme.VS_DARK,
            aiEnabled           = prefs[Keys.AI_ENABLED]   ?: true,
            llmBaseUrl          = prefs[Keys.LLM_BASE_URL] ?: "local://on-device",
            llmApiKey           = prefs[Keys.LLM_API_KEY]  ?: "",
            llmModel            = prefs[Keys.LLM_MODEL]    ?: "on-device-assistant",
            autocompleteEnabled = prefs[Keys.AUTOCOMPLETE] ?: true,
            aiRuntimeMode       = prefs[Keys.AI_RUNTIME_MODE] ?: "lite",
            modelPackUrl        = prefs[Keys.MODEL_PACK_URL] ?: "",
            modelPackFileName   = prefs[Keys.MODEL_PACK_FILE] ?: "qwen2.5-coder-1_5b-q4_k_m.gguf",
            modelPackDownloadId = prefs[Keys.MODEL_PACK_DOWNLOAD_ID] ?: -1L,
            modelPackDownloadSizeWarnThresholdGb = prefs[Keys.MODEL_PACK_SIZE_WARN_THRESHOLD]?.toDoubleOrNull() ?: 2.0,
            testModeEnabled     = prefs[Keys.TEST_MODE_ENABLED] ?: false,
            testModeSecret      = prefs[Keys.TEST_MODE_SECRET] ?: "",
            language            = prefs[Keys.LANGUAGE]      ?: "en",
            algorithmLanguage   = prefs[Keys.ALGORITHM_LANGUAGE] ?: "en",
            executionStrategy   = prefs[Keys.EXECUTION_STRATEGY] ?: "termux",
            hasViewedOnboarding = prefs[Keys.HAS_VIEWED_ONBOARDING] ?: false,
            onboardingCompletedAt = prefs[Keys.ONBOARDING_COMPLETED_AT] ?: 0L,
        )
    }

    suspend fun setDarkTheme(value: Boolean) =
        context.dataStore.edit { it[Keys.DARK_THEME] = value }

    suspend fun setDynamicColor(value: Boolean) =
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = value }

    suspend fun setFontSize(value: Int) =
        context.dataStore.edit { it[Keys.FONT_SIZE] = value.coerceIn(8, 32) }

    suspend fun setWordWrap(value: Boolean) =
        context.dataStore.edit { it[Keys.WORD_WRAP] = value }

    suspend fun setLineNumbers(value: Boolean) =
        context.dataStore.edit { it[Keys.LINE_NUMBERS] = value }

    suspend fun setMinimap(value: Boolean) =
        context.dataStore.edit { it[Keys.MINIMAP] = value }

    suspend fun setTabSize(value: Int) =
        context.dataStore.edit { it[Keys.TAB_SIZE] = value.coerceIn(1, 8) }

    suspend fun setAutoSave(value: Boolean) =
        context.dataStore.edit { it[Keys.AUTO_SAVE] = value }

    suspend fun setColorScheme(value: ColorScheme) =
        context.dataStore.edit { it[Keys.COLOR_SCHEME] = value.name }

    suspend fun setAiEnabled(value: Boolean)    = context.dataStore.edit { it[Keys.AI_ENABLED]   = value }
    suspend fun setLlmBaseUrl(value: String)    = context.dataStore.edit { it[Keys.LLM_BASE_URL] = value }
    suspend fun setLlmApiKey(value: String)     = context.dataStore.edit { it[Keys.LLM_API_KEY]  = value }
    suspend fun setLlmModel(value: String)      = context.dataStore.edit { it[Keys.LLM_MODEL]    = value }
    suspend fun setAutocomplete(value: Boolean) = context.dataStore.edit { it[Keys.AUTOCOMPLETE] = value }
    suspend fun setAiRuntimeMode(value: String) = context.dataStore.edit { it[Keys.AI_RUNTIME_MODE] = value }
    suspend fun setModelPackUrl(value: String) = context.dataStore.edit { it[Keys.MODEL_PACK_URL] = value }
    suspend fun setModelPackFileName(value: String) = context.dataStore.edit { it[Keys.MODEL_PACK_FILE] = value }
    suspend fun setModelPackDownloadId(value: Long) = context.dataStore.edit { it[Keys.MODEL_PACK_DOWNLOAD_ID] = value }
    suspend fun setTestModeEnabled(value: Boolean) = context.dataStore.edit { it[Keys.TEST_MODE_ENABLED] = value }
    suspend fun setTestModeSecret(value: String) = context.dataStore.edit { it[Keys.TEST_MODE_SECRET] = value }
    suspend fun setLanguage(value: String)       = context.dataStore.edit { it[Keys.LANGUAGE] = value }
    suspend fun setAlgorithmLanguage(value: String) = context.dataStore.edit { it[Keys.ALGORITHM_LANGUAGE] = value }
    suspend fun setExecutionStrategy(value: String) = context.dataStore.edit {
        it[Keys.EXECUTION_STRATEGY] = value
    }
    suspend fun setModelPackDownloadSizeWarnThreshold(valueGb: Double) = context.dataStore.edit {
        it[Keys.MODEL_PACK_SIZE_WARN_THRESHOLD] = valueGb.toString()
    }
    suspend fun setHasViewedOnboarding(value: Boolean) = context.dataStore.edit {
        it[Keys.HAS_VIEWED_ONBOARDING] = value
    }
    suspend fun setOnboardingCompletedAt(timestamp: Long) = context.dataStore.edit {
        it[Keys.ONBOARDING_COMPLETED_AT] = timestamp
    }
}
