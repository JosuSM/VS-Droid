package com.vsdroid.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsdroid.app.data.model.AppSettings
import com.vsdroid.app.data.model.ColorScheme
import com.vsdroid.app.data.model.CustomLanguage
import com.vsdroid.app.data.repository.AiModelPackRepository
import com.vsdroid.app.data.repository.CustomLanguageLocalRepository
import com.vsdroid.app.data.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefsRepo: PreferencesRepository,
    private val modelPackRepo: AiModelPackRepository,
    private val customLanguageRepo: CustomLanguageLocalRepository,
) : ViewModel() {

    private val _modelPackStatus = MutableStateFlow("Idle")
    val modelPackStatus: StateFlow<String> = _modelPackStatus
    private val _modelPackProgress = MutableStateFlow<Int?>(null)
    val modelPackProgress: StateFlow<Int?> = _modelPackProgress
    private val _compatibilityStatus = MutableStateFlow("Not checked")
    val compatibilityStatus: StateFlow<String> = _compatibilityStatus
    private val _modelPackSizeFlag = MutableStateFlow<String?>(null)
    val modelPackSizeFlag: StateFlow<String?> = _modelPackSizeFlag
    private var progressJob: Job? = null

    val settings: StateFlow<AppSettings> = prefsRepo.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings(),
    )

    fun setDarkTheme(value: Boolean)       = viewModelScope.launch { prefsRepo.setDarkTheme(value) }
    fun setDynamicColor(value: Boolean)    = viewModelScope.launch { prefsRepo.setDynamicColor(value) }
    fun setFontSize(value: Int)            = viewModelScope.launch { prefsRepo.setFontSize(value) }
    fun setWordWrap(value: Boolean)        = viewModelScope.launch { prefsRepo.setWordWrap(value) }
    fun setLineNumbers(value: Boolean)     = viewModelScope.launch { prefsRepo.setLineNumbers(value) }
    fun setMinimap(value: Boolean)         = viewModelScope.launch { prefsRepo.setMinimap(value) }
    fun setTabSize(value: Int)             = viewModelScope.launch { prefsRepo.setTabSize(value) }
    fun setAutoSave(value: Boolean)        = viewModelScope.launch { prefsRepo.setAutoSave(value) }
    fun setColorScheme(value: ColorScheme) = viewModelScope.launch { prefsRepo.setColorScheme(value) }
    fun setAiEnabled(value: Boolean)       = viewModelScope.launch { prefsRepo.setAiEnabled(value) }
    fun setLlmBaseUrl(value: String)       = viewModelScope.launch { prefsRepo.setLlmBaseUrl(value) }
    fun setLlmApiKey(value: String)        = viewModelScope.launch { prefsRepo.setLlmApiKey(value) }
    fun setLlmModel(value: String)         = viewModelScope.launch { prefsRepo.setLlmModel(value) }
    fun setAutocomplete(value: Boolean)    = viewModelScope.launch { prefsRepo.setAutocomplete(value) }
    fun setAiRuntimeMode(value: String)    = viewModelScope.launch { prefsRepo.setAiRuntimeMode(value) }
    fun setModelPackUrl(value: String)     = viewModelScope.launch { prefsRepo.setModelPackUrl(value) }
    fun setModelPackFileName(value: String)= viewModelScope.launch { prefsRepo.setModelPackFileName(value) }
    fun setTestModeSecret(value: String)   = viewModelScope.launch { prefsRepo.setTestModeSecret(value) }
    fun setLanguage(value: String)         = viewModelScope.launch { prefsRepo.setLanguage(value) }
    fun setAlgorithmLanguage(value: String) = viewModelScope.launch { prefsRepo.setAlgorithmLanguage(value) }
    fun setExecutionStrategy(value: String)= viewModelScope.launch { prefsRepo.setExecutionStrategy(value) }
    fun setHasViewedOnboarding(value: Boolean) = viewModelScope.launch { prefsRepo.setHasViewedOnboarding(value) }
    fun setOnboardingCompletedAt(timestamp: Long) = viewModelScope.launch { prefsRepo.setOnboardingCompletedAt(timestamp) }

    fun selectAiPreset(modelId: String) = viewModelScope.launch {
        prefsRepo.setLlmModel(modelId)
        val resolution = modelPackRepo.resolveModelPackFor(modelId)
        updateSizeFlag(resolution.estimatedBytes)
        if (resolution.url.isNotBlank()) {
            prefsRepo.setModelPackUrl(resolution.url)
            prefsRepo.setModelPackFileName(resolution.fileName)
            _modelPackStatus.value = resolution.source
        } else {
            _modelPackStatus.value = resolution.source
        }
    }

    fun autoFetchModelPackUrl() = viewModelScope.launch {
        val model = settings.value.llmModel
        val resolution = modelPackRepo.resolveModelPackFor(model)
        updateSizeFlag(resolution.estimatedBytes)
        if (resolution.url.isNotBlank()) {
            prefsRepo.setModelPackUrl(resolution.url)
            prefsRepo.setModelPackFileName(resolution.fileName)
            _modelPackStatus.value = resolution.source
        } else {
            _modelPackStatus.value = resolution.source
        }
    }

    fun setTestModeEnabled(value: Boolean) = viewModelScope.launch {
        prefsRepo.setTestModeEnabled(value)
        if (value) {
            // Hard enforce for exams/schools.
            prefsRepo.setAiEnabled(false)
            prefsRepo.setAutocomplete(false)
            prefsRepo.setAiRuntimeMode("lite")
            prefsRepo.setLlmBaseUrl("local://on-device")
            prefsRepo.setLlmModel("on-device-assistant")
        }
    }

    fun startModelPackDownload() = viewModelScope.launch {
        var s = settings.value
        if (s.modelPackUrl.isBlank() && s.llmModel.isNotBlank()) {
            val resolution = modelPackRepo.resolveModelPackFor(s.llmModel)
            updateSizeFlag(resolution.estimatedBytes)
            if (resolution.url.isNotBlank()) {
                prefsRepo.setModelPackUrl(resolution.url)
                prefsRepo.setModelPackFileName(resolution.fileName)
                _modelPackStatus.value = resolution.source
                s = s.copy(modelPackUrl = resolution.url, modelPackFileName = resolution.fileName)
            }
        }
        val compatibility = modelPackRepo.checkCompatibility()
        _compatibilityStatus.value = compatibility.message
        if (!compatibility.compatible) {
            _modelPackStatus.value = "Device not compatible for large GGUF pack"
            return@launch
        }
        if (s.modelPackUrl.isBlank()) {
            _modelPackStatus.value = "Set Model Pack URL first"
            return@launch
        }
        val id = modelPackRepo.enqueueDownload(s.modelPackUrl, s.modelPackFileName)
        prefsRepo.setModelPackDownloadId(id)
        _modelPackStatus.value = "Download started (#$id)"
        startProgressPolling(id, s.modelPackFileName)
    }

    fun refreshModelPackStatus() = viewModelScope.launch {
        val s = settings.value
        _compatibilityStatus.value = modelPackRepo.checkCompatibility().message
        _modelPackProgress.value = modelPackRepo.queryDownload(s.modelPackDownloadId)?.percent
        _modelPackStatus.value = modelPackRepo.describeStatus(s.modelPackDownloadId, s.modelPackFileName)
    }

    fun activateDownloadedModelPack() = viewModelScope.launch {
        val s = settings.value
        _modelPackStatus.value = if (s.language == "pt") "A ativar modelo…" else "Activating model…"
        try {
            val ok = withContext(Dispatchers.IO) {
                modelPackRepo.activateDownloadedPack(s.modelPackFileName)
            }
            _modelPackStatus.value = if (ok) {
                if (s.language == "pt") "Modelo ativado com sucesso" else "Model pack activated"
            } else {
                if (s.language == "pt") "Ficheiro não encontrado em Downloads" else "Model pack not found in Downloads"
            }
        } catch (e: Exception) {
            val errorMsg = if (s.language == "pt") "Erro ao ativar modelo: ${e.message}" else "Error activating model: ${e.message}"
            _modelPackStatus.value = errorMsg
        }
    }

    fun checkDeviceCompatibility() = viewModelScope.launch {
        _compatibilityStatus.value = modelPackRepo.checkCompatibility().message
    }

    fun setModelPackDownloadSizeWarnThreshold(valueGb: Double) = viewModelScope.launch {
        prefsRepo.setModelPackDownloadSizeWarnThreshold(valueGb.coerceIn(0.1, 10.0))
    }

    suspend fun saveCustomLanguage(language: CustomLanguage) {
        withContext(Dispatchers.IO) {
            customLanguageRepo.saveLanguage(language)
        }
    }

    private fun startProgressPolling(downloadId: Long, fileName: String) {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                val snapshot = modelPackRepo.queryDownload(downloadId)
                _modelPackProgress.value = snapshot?.percent
                _modelPackStatus.value = modelPackRepo.describeStatus(downloadId, fileName)
                val terminal = snapshot == null || snapshot.status == android.app.DownloadManager.STATUS_SUCCESSFUL || snapshot.status == android.app.DownloadManager.STATUS_FAILED
                if (terminal) break
                delay(1000)
            }
        }
    }

    private fun updateSizeFlag(estimatedBytes: Long?) {
        if (estimatedBytes == null || estimatedBytes <= 0L) {
            _modelPackSizeFlag.value = null
            return
        }
        val gb = estimatedBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
        val rounded = "%.2f".format(gb)
        val threshold = settings.value.modelPackDownloadSizeWarnThresholdGb
        val isWarning = gb >= threshold
        val lang = settings.value.language
        _modelPackSizeFlag.value = if (isWarning) {
            if (lang == "pt") "⚠️ Download estimado: $rounded GB" else "⚠️ Estimated download: $rounded GB"
        } else {
            if (lang == "pt") "📦 Download: $rounded GB" else "📦 Download: $rounded GB"
        }
    }
}
