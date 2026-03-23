package com.vsdroid.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsdroid.app.data.model.ChatMessage
import com.vsdroid.app.data.model.ChatRole
import com.vsdroid.app.data.repository.LLMRepository
import com.vsdroid.app.data.repository.PreferencesRepository
import com.vsdroid.app.ui.util.LocalIntelliSense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val llmRepo: LLMRepository,
    private val prefs: PreferencesRepository,
) : ViewModel() {

    private val _messages    = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading   = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _suggestion  = MutableStateFlow<String?>(null)
    val suggestion: StateFlow<String?> = _suggestion

    private val _suggestionOptions = MutableStateFlow<List<String>>(emptyList())
    val suggestionOptions: StateFlow<List<String>> = _suggestionOptions

    // Internal trigger for debounced autocomplete
    private val _autocompleteInput = MutableStateFlow<Pair<String, String>?>(null)

    private var streamJob: Job? = null

    private val codingSystemPrompt = """
You are an expert AI programming assistant embedded in VS Droid, a mobile code editor.
Help the user write, understand, debug, and improve code. Be concise and precise.
When providing code snippets use fenced code blocks (```language ... ```).
Prioritize correctness, security, and idiomatic style. Avoid unnecessary filler text.
""".trimIndent()

    init {
        // Debounced autocomplete — fires 650 ms after the last keystroke
        _autocompleteInput
            .debounce(650)
            .distinctUntilChanged()
            .onEach { pair ->
                if (pair == null) {
                    _suggestion.value = null
                    _suggestionOptions.value = emptyList()
                    return@onEach
                }
                val (code, lang) = pair
                val settings = prefs.settings.first()
                if (settings.testModeEnabled) {
                    _suggestion.value = null
                    _suggestionOptions.value = emptyList()
                } else if (settings.autocompleteEnabled) {
                    val localOptions = LocalIntelliSense.suggestMany(code, lang)
                    val remoteSuggestion = if (settings.aiEnabled) {
                        llmRepo.complete(code, lang, settings)
                    } else {
                        null
                    }

                    val merged = buildList {
                        if (!remoteSuggestion.isNullOrBlank()) add(remoteSuggestion)
                        addAll(localOptions)
                    }.distinct().take(5)

                    _suggestionOptions.value = merged
                    _suggestion.value = merged.firstOrNull()
                } else {
                    _suggestion.value = null
                    _suggestionOptions.value = emptyList()
                }
            }
            .launchIn(viewModelScope)
    }

    /**
     * Send a user message. Optionally attach a code snippet as context.
     */
    fun sendMessage(userText: String, codeContext: String? = null) {
        if (userText.isBlank()) return
        streamJob?.cancel()

        viewModelScope.launch {
            val settings = prefs.settings.first()
            if (settings.testModeEnabled) {
                val blocked = ChatMessage(
                    role = ChatRole.ASSISTANT,
                    content = "AI is disabled in Test Mode.",
                )
                _messages.value = _messages.value + blocked
                _isLoading.value = false
                return@launch
            }

            // Prepend code context inline so the model has full context
            val finalContent = if (codeContext != null) {
                "```\n${codeContext.take(2500)}\n```\n\n$userText"
            } else {
                userText
            }

            val userMsg = ChatMessage(role = ChatRole.USER, content = finalContent)
            _messages.value = _messages.value + userMsg

            // Temporary streaming message entry
            val assistantId  = UUID.randomUUID().toString()
            val streamingEntry  = ChatMessage(id = assistantId, role = ChatRole.ASSISTANT, content = "", isStreaming = true)
            _messages.value  = _messages.value + streamingEntry
            _isLoading.value = true

            streamJob = viewModelScope.launch {
                val currentSettings = prefs.settings.first()

                // Build history without the active empty streaming entry
                val history = _messages.value.filter { !(it.id == assistantId && it.isStreaming) }

                llmRepo.streamChat(
                    messages     = history,
                    systemPrompt = codingSystemPrompt,
                    settings     = currentSettings,
                    onToken      = { token ->
                        _messages.value = _messages.value.map {
                            if (it.id == assistantId) it.copy(content = it.content + token) else it
                        }
                    },
                    onDone       = {
                        _messages.value = _messages.value.map {
                            if (it.id == assistantId) it.copy(isStreaming = false) else it
                        }
                        _isLoading.value = false
                    },
                    onError      = { err ->
                        _messages.value = _messages.value.map {
                            if (it.id == assistantId) it.copy(content = "⚠ $err", isStreaming = false) else it
                        }
                        _isLoading.value = false
                    },
                )
            }
        }
    }

    /** Trigger a debounced autocomplete request. Pass null to clear the suggestion. */
    fun requestAutocomplete(code: String?, language: String) {
        _autocompleteInput.value = if (code.isNullOrBlank()) null else (code to language)
    }

    /** Clear the current inline suggestion (e.g. after user accepted or dismissed). */
    fun clearSuggestion() {
        _suggestion.value = null
        _suggestionOptions.value = emptyList()
        _autocompleteInput.value = null
    }

    fun clearChat() {
        streamJob?.cancel()
        _messages.value  = emptyList()
        _isLoading.value = false
    }

    fun cancelStream() {
        streamJob?.cancel()
        _messages.value = _messages.value.map {
            if (it.isStreaming) it.copy(isStreaming = false) else it
        }
        _isLoading.value = false
    }
}
