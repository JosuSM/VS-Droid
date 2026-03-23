package com.vsdroid.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsdroid.app.data.model.EditorTab
import com.vsdroid.app.data.repository.FileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val fileRepo: FileRepository,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    companion object {
        private const val MAX_HISTORY = 100
    }

    private val _tabs = MutableStateFlow<List<EditorTab>>(emptyList())
    val tabs: StateFlow<List<EditorTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    private val _undoStacks = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    private val _redoStacks = MutableStateFlow<Map<String, List<String>>>(emptyMap())

    val activeTab: EditorTab?
        get() = _tabs.value.find { it.id == _activeTabId.value }

    // ─── File operations ─────────────────────────────────────────────────────

    fun openFile(file: File) {
        val existing = _tabs.value.find { it.file.absolutePath == file.absolutePath }
        if (existing != null) {
            _activeTabId.value = existing.id
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val content = fileRepo.readFile(file).getOrElse { "" }
            val tab = EditorTab(file = file, content = content)
            _tabs.value = _tabs.value + tab
            _activeTabId.value = tab.id
            _undoStacks.value = _undoStacks.value + (tab.id to emptyList())
            _redoStacks.value = _redoStacks.value + (tab.id to emptyList())
        }
    }

    fun closeTab(tabId: String) {
        val current = _tabs.value
        val idx = current.indexOfFirst { it.id == tabId }
        val updated = current.filter { it.id != tabId }
        _tabs.value = updated
        _undoStacks.value = _undoStacks.value - tabId
        _redoStacks.value = _redoStacks.value - tabId
        if (_activeTabId.value == tabId) {
            _activeTabId.value = when {
                updated.isEmpty() -> null
                idx > 0           -> updated[idx - 1].id
                else              -> updated[0].id
            }
        }
    }

    fun setActiveTab(tabId: String) {
        _activeTabId.value = tabId
    }

    // ─── Content mutations ────────────────────────────────────────────────────

    fun updateContent(tabId: String, content: String, trackHistory: Boolean = true) {
        val currentTab = _tabs.value.find { it.id == tabId } ?: return
        if (currentTab.content == content) return

        if (trackHistory) {
            val currentUndo = _undoStacks.value[tabId].orEmpty()
            val nextUndo = (currentUndo + currentTab.content).takeLast(MAX_HISTORY)
            _undoStacks.value = _undoStacks.value + (tabId to nextUndo)
            _redoStacks.value = _redoStacks.value + (tabId to emptyList())
        }

        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == tabId) tab.copy(content = content, isModified = true) else tab
        }
    }

    fun canUndo(tabId: String): Boolean = _undoStacks.value[tabId].orEmpty().isNotEmpty()

    fun canRedo(tabId: String): Boolean = _redoStacks.value[tabId].orEmpty().isNotEmpty()

    fun undo(tabId: String) {
        val currentTab = _tabs.value.find { it.id == tabId } ?: return
        val undoStack = _undoStacks.value[tabId].orEmpty()
        if (undoStack.isEmpty()) return

        val previousContent = undoStack.last()
        val nextUndo = undoStack.dropLast(1)
        val redoStack = _redoStacks.value[tabId].orEmpty()
        val nextRedo = (redoStack + currentTab.content).takeLast(MAX_HISTORY)

        _undoStacks.value = _undoStacks.value + (tabId to nextUndo)
        _redoStacks.value = _redoStacks.value + (tabId to nextRedo)
        updateContent(tabId, previousContent, trackHistory = false)
    }

    fun redo(tabId: String) {
        val currentTab = _tabs.value.find { it.id == tabId } ?: return
        val redoStack = _redoStacks.value[tabId].orEmpty()
        if (redoStack.isEmpty()) return

        val nextContent = redoStack.last()
        val nextRedo = redoStack.dropLast(1)
        val undoStack = _undoStacks.value[tabId].orEmpty()
        val nextUndo = (undoStack + currentTab.content).takeLast(MAX_HISTORY)

        _redoStacks.value = _redoStacks.value + (tabId to nextRedo)
        _undoStacks.value = _undoStacks.value + (tabId to nextUndo)
        updateContent(tabId, nextContent, trackHistory = false)
    }

    fun updateCursor(tabId: String, line: Int, column: Int) {
        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == tabId) tab.copy(cursorLine = line, cursorColumn = column) else tab
        }
    }

    fun saveActiveTab() {
        val tab = activeTab ?: return
        saveTab(tab.id)
    }

    fun saveTab(tabId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val tab = _tabs.value.find { it.id == tabId } ?: return@launch
            _saveState.value = SaveState.Saving
            fileRepo.writeFile(tab.file, tab.content)
                .onSuccess {
                    _tabs.value = _tabs.value.map {
                        if (it.id == tabId) it.copy(isModified = false) else it
                    }
                    _saveState.value = SaveState.Saved
                }
                .onFailure { _saveState.value = SaveState.Error(it.message ?: "Save failed") }
        }
    }

    /** Creates a new untitled file in internal storage with [extension] and opens it. */
    fun createAndOpenTempFile(extension: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = File(appContext.filesDir, "drafts").also { it.mkdirs() }
            var index = 1
            var file: File
            do {
                val name = if (index == 1) "untitled$extension" else "untitled$index$extension"
                file = File(dir, name)
                index++
            } while (file.exists())
            file.createNewFile()
            val tab = EditorTab(file = file, content = "")
            _tabs.value = _tabs.value + tab
            _activeTabId.value = tab.id
            _undoStacks.value = _undoStacks.value + (tab.id to emptyList())
            _redoStacks.value = _redoStacks.value + (tab.id to emptyList())
        }
    }

    fun saveAllTabs() {
        _tabs.value.filter { it.isModified }.forEach { saveTab(it.id) }
    }

    fun renameActiveTab(newNameRaw: String) {
        val tab = activeTab ?: return
        val trimmed = newNameRaw.trim()
        if (trimmed.isBlank()) {
            _saveState.value = SaveState.Error("Name cannot be empty")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val finalName = if (trimmed.contains('.')) {
                trimmed
            } else {
                val ext = tab.file.extension
                if (ext.isBlank()) trimmed else "$trimmed.$ext"
            }

            fileRepo.renameFile(tab.file, finalName)
                .onSuccess { renamed ->
                    _tabs.value = _tabs.value.map {
                        if (it.id == tab.id) it.copy(file = renamed, isModified = true) else it
                    }
                    _saveState.value = SaveState.Saved
                }
                .onFailure { _saveState.value = SaveState.Error(it.message ?: "Rename failed") }
        }
    }

    fun pinTab(tabId: String) {
        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == tabId) tab.copy(isPinned = !tab.isPinned) else tab
        }
    }

    fun clearSaveState() {
        _saveState.value = SaveState.Idle
    }
}

sealed interface SaveState {
    data object Idle   : SaveState
    data object Saving : SaveState
    data object Saved  : SaveState
    data class Error(val message: String) : SaveState
}
