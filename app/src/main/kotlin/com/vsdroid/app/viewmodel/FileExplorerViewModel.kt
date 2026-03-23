package com.vsdroid.app.viewmodel

import android.content.Context
import android.os.Build
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsdroid.app.data.model.FileNode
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
class FileExplorerViewModel @Inject constructor(
    private val fileRepo: FileRepository,
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    /** True when the app has broad `/sdcard` access (MANAGE_EXTERNAL_STORAGE on API30+). */
    private val _hasFullStorageAccess = MutableStateFlow(hasFullStorage())
    val hasFullStorageAccess: StateFlow<Boolean> = _hasFullStorageAccess.asStateFlow()

    private fun hasFullStorage(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            true // READ/WRITE_EXTERNAL_STORAGE is enough on < Android 11
        }

    /**
     * Default root: the app's own external files directory — always accessible
     * without any permission.  Users can navigate up to reach /sdcard once they
     * have granted MANAGE_EXTERNAL_STORAGE.
     */
    private fun defaultRoot(): File =
        if (hasFullStorage()) {
            Environment.getExternalStorageDirectory()
        } else {
            appContext.getExternalFilesDir(null)
                ?: appContext.filesDir
        }

    private val _root = MutableStateFlow<File>(defaultRoot())
    val root: StateFlow<File> = _root.asStateFlow()

    /** Call this after the user grants MANAGE_EXTERNAL_STORAGE so the explorer refreshes. */
    fun onStoragePermissionGranted() {
        _hasFullStorageAccess.value = true
        openDirectory(Environment.getExternalStorageDirectory())
    }

    private val _fileTree = MutableStateFlow<List<FileNode>>(emptyList())
    val fileTree: StateFlow<List<FileNode>> = _fileTree.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Keep track of which paths are expanded
    private val expandedPaths = mutableSetOf<String>()

    init {
        openDirectory(_root.value)
    }

    fun openDirectory(dir: File) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _root.value = dir
            _fileTree.value = buildFileTree(dir, 0)
            _isLoading.value = false
        }
    }

    fun toggleDirectory(node: FileNode) {
        if (!node.isDirectory) return
        viewModelScope.launch(Dispatchers.IO) {
            if (node.isExpanded) {
                expandedPaths.remove(node.path)
            } else {
                expandedPaths.add(node.path)
            }
            _fileTree.value = buildFileTree(_root.value, 0)
        }
    }

    fun navigateUp() {
        val parent = _root.value.parentFile ?: return
        openDirectory(parent)
    }

    fun createFile(name: String) {
        viewModelScope.launch {
            fileRepo.createFile(_root.value, name)
                .onSuccess { openDirectory(_root.value) }
        }
    }

    fun createDirectory(name: String) {
        viewModelScope.launch {
            fileRepo.createDirectory(_root.value, name)
                .onSuccess { openDirectory(_root.value) }
        }
    }

    fun deleteFile(node: FileNode) {
        viewModelScope.launch {
            fileRepo.deleteFile(node.file)
                .onSuccess { openDirectory(_root.value) }
        }
    }

    private fun buildFileTree(dir: File, depth: Int): List<FileNode> {
        val children = fileRepo.listDirectory(dir)
        return buildList {
            for (file in children) {
                val expanded = expandedPaths.contains(file.absolutePath)
                add(FileNode(file, depth, expanded))
                if (file.isDirectory && expanded) {
                    addAll(buildFileTree(file, depth + 1))
                }
            }
        }
    }
}
