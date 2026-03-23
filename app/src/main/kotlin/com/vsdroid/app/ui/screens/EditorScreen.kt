package com.vsdroid.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.VisibleForTesting
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.data.model.EditorTab
import com.vsdroid.app.ui.components.AIChatPanel
import com.vsdroid.app.ui.components.AutocompleteBar
import com.vsdroid.app.ui.components.CodeEditorView
import com.vsdroid.app.ui.components.EditorToolbar
import com.vsdroid.app.ui.components.FileExplorerPanel
import com.vsdroid.app.ui.components.StatusBar
import com.vsdroid.app.ui.components.TabBar
import com.vsdroid.app.ui.components.TerminalPanel
import com.vsdroid.app.ui.util.Strings
import com.vsdroid.app.ui.util.TermuxRuntimeBridge
import com.vsdroid.app.ui.util.TermuxSetupNotifier
import com.vsdroid.app.viewmodel.ChatViewModel
import com.vsdroid.app.viewmodel.EditorViewModel
import com.vsdroid.app.viewmodel.FileExplorerViewModel
import com.vsdroid.app.viewmodel.SaveState
import com.vsdroid.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

enum class SidePanel { NONE, EXPLORER, SEARCH, AI }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
    onOpenSetupGuide: () -> Unit = {},
    initialExtension: String = "",
    editorVm: EditorViewModel       = hiltViewModel(),
    explorerVm: FileExplorerViewModel = hiltViewModel(),
    settingsVm: SettingsViewModel   = hiltViewModel(),
    chatVm: ChatViewModel           = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val tabs          by editorVm.tabs.collectAsStateWithLifecycle()
    val activeTabId   by editorVm.activeTabId.collectAsStateWithLifecycle()
    val saveState     by editorVm.saveState.collectAsStateWithLifecycle()
    val fileTree      by explorerVm.fileTree.collectAsStateWithLifecycle()
    val root          by explorerVm.root.collectAsStateWithLifecycle()
    val settings      by settingsVm.settings.collectAsStateWithLifecycle()
    val chatMessages  by chatVm.messages.collectAsStateWithLifecycle()
    val isChatLoading by chatVm.isLoading.collectAsStateWithLifecycle()
    val aiSuggestion  by chatVm.suggestion.collectAsStateWithLifecycle()
    val aiSuggestionOptions by chatVm.suggestionOptions.collectAsStateWithLifecycle()
    val hasFullStorageAccess by explorerVm.hasFullStorageAccess.collectAsStateWithLifecycle()

    val activeTab: EditorTab? = tabs.find { it.id == activeTabId }
    val snackbar = remember { SnackbarHostState() }
    val context  = LocalContext.current
    val scope    = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val compactLayout = configuration.screenWidthDp < 840
    val sidePanelWidth = if (compactLayout) 220.dp else 260.dp
    val aiPanelWidth = if (compactLayout) 260.dp else 300.dp
    val draftsDirPath = remember(context) { File(context.filesDir, "drafts").absolutePath }
    val terminalHomeDir = remember(context) {
        (context.getExternalFilesDir(null) ?: context.filesDir).absoluteFile
    }
    var pendingExportContent by remember { mutableStateOf("") }

    // Save to Folder — opens Android file picker
    val saveToFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri, "wt")?.use {
                it.write(pendingExportContent.toByteArray(Charsets.UTF_8))
                it.flush()
            }
        }
    }

    // Trigger debounced autocomplete whenever the active file content changes
    LaunchedEffect(activeTab?.content, activeTab?.languageId) {
        val tab = activeTab
        if (tab != null && settings.autocompleteEnabled && !settings.testModeEnabled) {
            chatVm.requestAutocomplete(tab.content, tab.languageId)
        } else {
            chatVm.clearSuggestion()
        }
    }

    var sidePanel     by remember { mutableStateOf(SidePanel.EXPLORER) }
    var showTerminal  by remember { mutableStateOf(false) }
    var terminalOutput by remember { mutableStateOf("") }
    var terminalCwd by remember { mutableStateOf(terminalHomeDir.absolutePath) }
    val terminalHistory = remember { mutableListOf<String>() }
    var showNewFileDialog   by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showHamburgerMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showTermuxDialog by remember { mutableStateOf(false) }
    var termuxDialogMessage by remember { mutableStateOf<String?>(null) }
    var autoRenameOnFirstTab by remember { mutableStateOf(false) }

    LaunchedEffect(settings.testModeEnabled) {
        if (settings.testModeEnabled && sidePanel == SidePanel.AI) {
            sidePanel = SidePanel.NONE
            snackbar.showSnackbar("AI is disabled in Test Mode")
        }
    }

    // If navigated here from the language picker, create a temp draft file then auto-rename
    LaunchedEffect(Unit) {
        if (initialExtension.isNotEmpty()) {
            editorVm.createAndOpenTempFile(initialExtension)
            autoRenameOnFirstTab = true
        }
    }
    // Show rename dialog as soon as the new tab is active
    LaunchedEffect(autoRenameOnFirstTab, activeTabId) {
        if (autoRenameOnFirstTab && activeTabId != null) {
            showRenameDialog = true
            autoRenameOnFirstTab = false
        }
    }

    // Show save feedback
    LaunchedEffect(saveState) {
        when (saveState) {
            is SaveState.Saved -> {
                snackbar.showSnackbar("Saved")
                editorVm.clearSaveState()
            }
            is SaveState.Error -> {
                val msg = (saveState as SaveState.Error).message
                snackbar.showSnackbar("Error: $msg")
                editorVm.clearSaveState()
            }
            else -> Unit
        }
    }

    BackHandler {
        if (showRenameDialog) {
            showRenameDialog = false
        } else if (showHamburgerMenu) {
            showHamburgerMenu = false
        } else if (showTerminal) {
            showTerminal = false
        } else if (sidePanel != SidePanel.NONE) {
            sidePanel = SidePanel.NONE
        } else {
            onBack()
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color    = MaterialTheme.colorScheme.background,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {

            // ── Side panel ────────────────────────────────────────────────────
            AnimatedVisibility(
                visible = sidePanel != SidePanel.NONE,
                enter   = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec  = spring(stiffness = Spring.StiffnessMediumLow),
                ),
                exit    = slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                ),
            ) {
                Row {
                    when (sidePanel) {
                        SidePanel.EXPLORER -> FileExplorerPanel(
                            fileTree               = fileTree,
                            rootName               = root.name,
                            isLoading              = false,
                            hasFullStorageAccess   = hasFullStorageAccess,
                            onFileOpen             = { node -> editorVm.openFile(node.file) },
                            onToggleDirectory      = { node -> explorerVm.toggleDirectory(node) },
                            onNavigateUp           = { explorerVm.navigateUp() },
                            onNewFile              = { showNewFileDialog = true },
                            onNewFolder            = { showNewFolderDialog = true },
                            onDeleteFile           = { node -> explorerVm.deleteFile(node) },
                            onRequestStorageAccess = {
                                runCatching {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        context.startActivity(
                                            Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                                data = Uri.parse("package:${context.packageName}")
                                            }
                                        )
                                    } else {
                                        context.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS))
                                    }
                                }
                            },
                            modifier               = Modifier.width(sidePanelWidth).fillMaxHeight(),
                        )
                        SidePanel.SEARCH -> SearchPanel(
                            tabs = tabs,
                            onOpenResult = { hit ->
                                editorVm.setActiveTab(hit.tabId)
                            },
                            modifier = Modifier.width(sidePanelWidth).fillMaxHeight(),
                        )
                        SidePanel.AI -> AIChatPanel(
                            messages           = chatMessages,
                            isLoading          = isChatLoading,
                            currentFileContent = activeTab?.content,
                            currentFileName    = activeTab?.title,
                            onSend             = { text, useFile ->
                                chatVm.sendMessage(
                                    userText    = text,
                                    codeContext = if (useFile) activeTab?.content else null,
                                )
                            },
                            onClearChat        = { chatVm.clearChat() },
                            onCancelStream     = { chatVm.cancelStream() },
                            modifier           = Modifier.width(aiPanelWidth).fillMaxHeight(),
                        )
                        SidePanel.NONE -> Unit
                    }
                    VerticalDivider()
                }
            }

            // ── Main editor area ──────────────────────────────────────────────
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {

                // Tab bar
                if (tabs.isNotEmpty()) {
                    TabBar(
                        tabs         = tabs,
                        activeTabId  = activeTabId,
                        onTabSelected = { editorVm.setActiveTab(it) },
                        onTabClosed   = { editorVm.closeTab(it) },
                        onTabPinned   = { editorVm.pinTab(it) },
                    )
                }

                // File action bar — quick operations on the active file
                if (activeTab != null) {
                    FileActionsBar(
                        onOpenMenu     = { showHamburgerMenu = true },
                        onQuickSave    = {
                            val tab = activeTab
                            if (tab.path.startsWith(draftsDirPath)) {
                                pendingExportContent = tab.content
                                val suggestedName = if (tab.title.contains('.')) tab.title else {
                                    if (tab.extension.isNotBlank()) "${tab.title}.${tab.extension}" else tab.title
                                }
                                saveToFolderLauncher.launch(suggestedName)
                            } else {
                                editorVm.saveActiveTab()
                            }
                        },
                        onRename       = { showRenameDialog = true },
                        onRunActiveFile = {
                            scope.launch {
                                val cmd = commandForTab(activeTab, settings.language)
                                if (cmd == null) {
                                    termuxDialogMessage = TermuxSetupNotifier.dialogMessageFor(
                                        extension = activeTab.extension,
                                        fallbackName = activeTab.languageId,
                                        appLanguage = settings.language,
                                    )
                                    showTermuxDialog = true
                                } else {
                                    showTerminal = true
                                    terminalOutput += "\n$ Running ${activeTab.title}...\n"
                                    val result = executeTerminalCommand(
                                        context = context,
                                        command = cmd,
                                        currentDirectory = terminalCwd,
                                        appHomeDirectory = terminalHomeDir.absolutePath,
                                        appLanguage = settings.language,
                                    )
                                    terminalCwd = result.workingDirectory
                                    terminalOutput += result.output.ifBlank { "(no output)" }
                                    terminalOutput += "\n"
                                    if (result.runtimeIssueMessage != null) {
                                        termuxDialogMessage = result.runtimeIssueMessage
                                        showTermuxDialog = true
                                    } else if (
                                        result.output.contains("toolchain not found", ignoreCase = true) ||
                                        result.output.contains("runtime not found", ignoreCase = true) ||
                                        result.output.contains("Exit code: 127")
                                    ) {
                                        termuxDialogMessage = TermuxSetupNotifier.dialogMessageFor(
                                            extension = activeTab.extension,
                                            fallbackName = activeTab.languageId,
                                            appLanguage = settings.language,
                                        )
                                        showTermuxDialog = true
                                    }
                                }
                            }
                        },
                    )

                    // Editor toolbar moved to top for a cleaner bottom area
                    EditorToolbar(
                        canUndo    = editorVm.canUndo(activeTab.id),
                        canRedo    = editorVm.canRedo(activeTab.id),
                        isModified = activeTab.isModified,
                        onSave        = { editorVm.saveActiveTab() },
                        onUndo        = { editorVm.undo(activeTab.id) },
                        onRedo        = { editorVm.redo(activeTab.id) },
                    )
                }

                // Code editor
                Box(modifier = Modifier.weight(1f)) {
                    if (activeTab != null) {
                        CodeEditorView(
                            content         = activeTab.content,
                            languageId      = activeTab.languageId,
                            onContentChange = { editorVm.updateContent(activeTab.id, it) },
                            onCursorChanged = { line, col -> editorVm.updateCursor(activeTab.id, line, col) },
                            showLineNumbers = settings.showLineNumbers,
                            wordWrap        = settings.wordWrap,
                            fontSize        = settings.fontSize.sp,
                            modifier        = Modifier.fillMaxSize(),
                        )
                    } else {
                        EmptyEditorHint()
                    }
                }

                // Terminal panel
                TerminalPanel(
                    visible = showTerminal,
                    output  = terminalOutput,
                    currentDirectory = terminalCwd,
                    history = terminalHistory,
                    onRunCommand = { command ->
                        scope.launch {
                            if (command.equals("clear", ignoreCase = true)) {
                                terminalOutput = ""
                                return@launch
                            }
                            // Store in history (deduplicate consecutive)
                            if (terminalHistory.lastOrNull() != command) terminalHistory.add(command)
                            if (terminalHistory.size > 200) terminalHistory.removeAt(0)
                            terminalOutput += "\n$ $command\n"
                            val result = executeTerminalCommand(
                                context = context,
                                command = command,
                                currentDirectory = terminalCwd,
                                appHomeDirectory = terminalHomeDir.absolutePath,
                                appLanguage = settings.language,
                                commandHistory = terminalHistory,
                            )
                            terminalCwd = result.workingDirectory
                            terminalOutput += result.output.ifBlank { "(no output)" }
                            terminalOutput += "\n"
                            if (result.runtimeIssueMessage != null) {
                                termuxDialogMessage = result.runtimeIssueMessage
                                showTermuxDialog = true
                            }
                        }
                    },
                    onClearOutput = { terminalOutput = "" },
                    onClose = { showTerminal = false },
                )

                // Keep recommendations/info visible above keyboard when IME is open
                Column(modifier = Modifier.imePadding()) {
                    AutocompleteBar(
                        suggestion = if (settings.autocompleteEnabled && !settings.testModeEnabled) aiSuggestion else null,
                        options    = if (settings.autocompleteEnabled && !settings.testModeEnabled) aiSuggestionOptions else emptyList(),
                        onAccept   = { suggestion ->
                            activeTab?.let { tab ->
                                val prefix = trailingIdentifier(tab.content)
                                val insertion = if (prefix.isNotEmpty() && suggestion.startsWith(prefix)) {
                                    suggestion.removePrefix(prefix)
                                } else {
                                    suggestion
                                }
                                if (insertion.isNotEmpty()) {
                                    editorVm.updateContent(tab.id, tab.content + insertion)
                                }
                            }
                            chatVm.clearSuggestion()
                        },
                        onDismiss  = { chatVm.clearSuggestion() },
                    )

                    StatusBar(
                        languageId   = activeTab?.languageId ?: "plaintext",
                        cursorLine   = (activeTab?.cursorLine ?: 0) + 1,
                        cursorColumn = (activeTab?.cursorColumn ?: 0) + 1,
                        isModified   = activeTab?.isModified == true,
                    )
                }
            }
        }

        // Snackbar for save feedback
        SnackbarHost(
            hostState = snackbar,
            modifier  = Modifier,
        )
    }

    if (showHamburgerMenu) {
        AlertDialog(
            onDismissRequest = { showHamburgerMenu = false },
            title = { Text("Menu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        sidePanel = if (sidePanel == SidePanel.EXPLORER) SidePanel.NONE else SidePanel.EXPLORER
                        showHamburgerMenu = false
                    }) { Text("Explorer") }
                    TextButton(onClick = {
                        sidePanel = if (sidePanel == SidePanel.SEARCH) SidePanel.NONE else SidePanel.SEARCH
                        showHamburgerMenu = false
                    }) { Text("Search") }
                    TextButton(onClick = {
                        if (settings.testModeEnabled) {
                            scope.launch { snackbar.showSnackbar("AI is disabled in Test Mode") }
                        } else {
                            sidePanel = if (sidePanel == SidePanel.AI) SidePanel.NONE else SidePanel.AI
                        }
                        showHamburgerMenu = false
                    }) { Text("AI Assistant") }
                    TextButton(onClick = {
                        showTerminal = !showTerminal
                        showHamburgerMenu = false
                    }) { Text(if (showTerminal) "Hide Terminal" else "Show Terminal") }
                    TextButton(onClick = {
                        showHamburgerMenu = false
                        onOpenSettings()
                    }) { Text("Settings") }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHamburgerMenu = false }) { Text("Close") }
            },
        )
    }

    if (showRenameDialog && activeTab != null) {
        var renameText by remember(activeTab.id) { mutableStateOf(activeTab.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename File") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("File name") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    editorVm.renameActiveTab(renameText)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewFileDialog) {
        var newFileName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text("New File") },
            text = {
                OutlinedTextField(
                    value = newFileName,
                    onValueChange = { newFileName = it },
                    singleLine = true,
                    label = { Text("File name (e.g. main.py)") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newFileName.isNotBlank(),
                    onClick = {
                        explorerVm.createFile(newFileName.trim())
                        showNewFileDialog = false
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewFolderDialog) {
        var newFolderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    singleLine = true,
                    label = { Text("Folder name") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newFolderName.isNotBlank(),
                    onClick = {
                        explorerVm.createDirectory(newFolderName.trim())
                        showNewFolderDialog = false
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showTermuxDialog) {
        val s = Strings.get(settings.language)
        AlertDialog(
            onDismissRequest = {
                showTermuxDialog = false
                termuxDialogMessage = null
            },
            title = { Text(s.runtimeNotFound) },
            text = {
                Text(termuxDialogMessage ?: s.runtimeNotFoundMsg)
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://f-droid.org/packages/com.termux/"))
                        )
                    }
                    showTermuxDialog = false
                    termuxDialogMessage = null
                }) { Text(s.getTermux) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showTermuxDialog = false
                        termuxDialogMessage = null
                        onOpenSetupGuide()
                    }) { Text(s.setupGuide) }
                    TextButton(onClick = {
                        showTermuxDialog = false
                        termuxDialogMessage = null
                    }) {
                        Text(s.dismiss)
                    }
                }
            },
        )
    }
}

private fun trailingIdentifier(text: String): String {
    return text.takeLast(64).takeLastWhile { it.isLetterOrDigit() || it == '_' }
}

private fun commandForTab(tab: EditorTab, appLanguage: String): String? {
    val isPt = appLanguage == "pt"
    fun tr(pt: String, en: String): String = if (isPt) pt else en

    val path = tab.file.absolutePath
    val fileDir = tab.file.parentFile?.absolutePath ?: tab.file.absolutePath.substringBeforeLast('/', "")
    val baseName = tab.file.nameWithoutExtension
    val nativeOutput = tab.file.absolutePath.substringBeforeLast('.', tab.file.absolutePath) + ".out"
    val kotlinJar = tab.file.absolutePath.substringBeforeLast('.', tab.file.absolutePath) + ".jar"
    val nonExecutableNote = "echo '${tr("Este tipo de ficheiro nao e executavel diretamente no terminal do VS Droid. Usa preview/lint ou um workflow do projeto.", "This file type is not directly executable in VS Droid terminal. Use preview/lint tools or run it from a project-specific workflow.")}'"
    return when (tab.extension.lowercase()) {
        "sh", "bash", "zsh" -> "if command -v bash >/dev/null 2>&1; then bash \"$path\"; elif command -v sh >/dev/null 2>&1; then sh \"$path\"; else echo '${tr("Runtime de Shell nao encontrado. Instala no Termux: pkg install bash", "Shell runtime not found. Install in Termux: pkg install bash")}'; exit 127; fi"
        "py" -> "if command -v python3 >/dev/null 2>&1; then python3 \"$path\"; elif command -v python >/dev/null 2>&1; then python \"$path\"; else echo '${tr("Runtime de Python nao encontrado. Instala no Termux: pkg install python", "Python runtime not found. Install in Termux: pkg install python")}'; exit 127; fi"
        "js", "mjs", "cjs", "jsx" -> "if command -v node >/dev/null 2>&1; then node \"$path\"; else echo '${tr("Runtime de Node.js nao encontrado. Instala no Termux: pkg install nodejs", "Node.js runtime not found. Install in Termux: pkg install nodejs")}'; exit 127; fi"
        "ts", "tsx" -> "if command -v tsx >/dev/null 2>&1; then tsx \"$path\"; elif command -v deno >/dev/null 2>&1; then deno run \"$path\"; else echo '${tr("Runtime de TypeScript nao encontrado. Instala no Termux: pkg install nodejs-lts ; npm i -g typescript tsx", "TypeScript runtime not found. Install in Termux: pkg install nodejs-lts ; npm i -g typescript tsx")}'; exit 127; fi"
        "c" -> "if command -v clang >/dev/null 2>&1; then clang \"$path\" -o \"$nativeOutput\" && \"$nativeOutput\"; else echo '${tr("Toolchain de C nao encontrada. Instala no Termux: pkg install clang clang-tools", "C toolchain not found. Install in Termux: pkg install clang clang-tools")}'; exit 127; fi"
        "cpp", "cc", "cxx" -> "if command -v clang++ >/dev/null 2>&1; then clang++ \"$path\" -o \"$nativeOutput\" && \"$nativeOutput\"; else echo '${tr("Toolchain de C++ nao encontrada. Instala no Termux: pkg install clang clang-tools", "C++ toolchain not found. Install in Termux: pkg install clang clang-tools")}'; exit 127; fi"
        "java" -> "if command -v javac >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then javac \"$path\" && java -cp \"$fileDir\" \"$baseName\"; else echo '${tr("Toolchain de Java nao encontrada. Instala no Termux: pkg install openjdk-17", "Java toolchain not found. Install in Termux: pkg install openjdk-17")}'; exit 127; fi"
        "kt" -> "if command -v kotlinc >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then kotlinc \"$path\" -include-runtime -d \"$kotlinJar\" && java -jar \"$kotlinJar\"; else echo '${tr("Toolchain de Kotlin nao encontrada. Instala no Termux: pkg install openjdk-17 kotlin", "Kotlin toolchain not found. Install in Termux: pkg install openjdk-17 kotlin")}'; exit 127; fi"
        "kts" -> "if command -v kotlinc >/dev/null 2>&1; then kotlinc -script \"$path\"; else echo '${tr("Runtime de Kotlin Script nao encontrado. Instala no Termux: pkg install openjdk-17 kotlin", "Kotlin Script runtime not found. Install in Termux: pkg install openjdk-17 kotlin")}'; exit 127; fi"
        "dart" -> "if command -v dart >/dev/null 2>&1; then dart \"$path\"; else echo '${tr("Runtime de Dart nao encontrado. Instala no Termux: pkg install dart", "Dart runtime not found. Install in Termux: pkg install dart")}'; exit 127; fi"
        "rs" -> "if command -v rustc >/dev/null 2>&1; then rustc \"$path\" -o \"$nativeOutput\" && \"$nativeOutput\"; else echo '${tr("Toolchain de Rust nao encontrada. Instala no Termux: pkg install rust", "Rust toolchain not found. Install in Termux: pkg install rust")}'; exit 127; fi"
        "go" -> "if command -v go >/dev/null 2>&1; then go run \"$path\"; else echo '${tr("Toolchain de Go nao encontrada. Instala no Termux: pkg install golang", "Go toolchain not found. Install in Termux: pkg install golang")}'; exit 127; fi"
        "rb" -> "if command -v ruby >/dev/null 2>&1; then ruby \"$path\"; else echo '${tr("Runtime de Ruby nao encontrado. Instala no Termux: pkg install ruby", "Ruby runtime not found. Install in Termux: pkg install ruby")}'; exit 127; fi"
        "php" -> "if command -v php >/dev/null 2>&1; then php \"$path\"; else echo '${tr("Runtime de PHP nao encontrado. Instala no Termux: pkg install php", "PHP runtime not found. Install in Termux: pkg install php")}'; exit 127; fi"
        "lua" -> "if command -v lua >/dev/null 2>&1; then lua \"$path\"; else echo '${tr("Runtime de Lua nao encontrado. Instala no Termux: pkg install lua", "Lua runtime not found. Install in Termux: pkg install lua")}'; exit 127; fi"
        "r" -> "if command -v Rscript >/dev/null 2>&1; then Rscript \"$path\"; else echo '${tr("Runtime de R nao encontrado. Instala no Termux: pkg install r-base", "R runtime not found. Install in Termux: pkg install r-base")}'; exit 127; fi"
        "swift" -> "if command -v swift >/dev/null 2>&1; then swift \"$path\"; else echo '${tr("Runtime de Swift nao encontrado no Termux. Instala uma toolchain compativel manualmente.", "Swift runtime not found in Termux. Install a compatible Swift toolchain manually.")}'; exit 127; fi"
        "cs" -> "if command -v dotnet >/dev/null 2>&1 && command -v dotnet-script >/dev/null 2>&1; then dotnet script \"$path\"; else echo '${tr("Runtime de C# nao encontrado. Instala dotnet e dotnet-script no Termux.", "C# runtime not found. Install dotnet and dotnet-script in Termux.")}'; exit 127; fi"
        "sql" -> "if command -v sqlite3 >/dev/null 2>&1; then sqlite3 < \"$path\"; else echo '${tr("Executor SQL nao encontrado. Instala no Termux: pkg install sqlite", "SQL runner not found. Install in Termux: pkg install sqlite")}'; exit 127; fi"
        "json", "jsonc", "yaml", "yml", "toml", "xml", "html", "htm", "css", "scss", "sass", "md", "markdown", "gradle", "groovy", "txt", "alg", "algo", "h", "hpp" -> nonExecutableNote
        else -> null
    }
}

private data class TerminalExecutionResult(
    val output: String,
    val workingDirectory: String,
    val runtimeIssueMessage: String? = null,
)

private suspend fun executeTerminalCommand(
    context: android.content.Context,
    command: String,
    currentDirectory: String,
    appHomeDirectory: String,
    appLanguage: String,
    commandHistory: List<String> = emptyList(),
): TerminalExecutionResult = withContext(Dispatchers.IO) {
    val args = splitTerminalArgs(command)
    if (args.isEmpty()) {
        return@withContext TerminalExecutionResult("", currentDirectory)
    }

    val verb = args.first().lowercase()
    val result = when (verb) {
        "help" -> TerminalExecutionResult(
            output = buildString {
                appendLine("Built-in commands:")
                appendLine("  help                       Show this help")
                appendLine("  pwd                        Print working directory")
                appendLine("  cd [path]                  Change directory")
                appendLine("  ls / ll / la [path]        List files (-l / -a variants)")
                appendLine("  cat <file>                 Read file contents")
                appendLine("  head [-n N] <file>         First N lines (default 10)")
                appendLine("  tail [-n N] <file>         Last N lines (default 10)")
                appendLine("  wc [-l|-w|-c] <file>       Line/word/char count")
                appendLine("  echo <text>                Print text")
                appendLine("  cp <src> <dst>             Copy file")
                appendLine("  mv <src> <dst>             Move/rename file")
                appendLine("  mkdir <dir>                Create directory")
                appendLine("  touch <file>               Create/update file")
                appendLine("  rm <path>                  Remove file or folder")
                appendLine("  stat <path>                File info")
                appendLine("  find <dir> [-name <pat>]   Find files")
                appendLine("  grep <pattern> <file>      Search in file")
                appendLine("  diff <file1> <file2>       Compare two files")
                appendLine("  date                       Current date/time")
                appendLine("  env                        List environment variables")
                appendLine("  history                    Show command history")
                appendLine("  clear                      Clear terminal output")
                append("Other commands are executed via /system/bin/sh.")
            },
            workingDirectory = currentDirectory,
        )

        "pwd" -> TerminalExecutionResult(currentDirectory, currentDirectory)

        "cd" -> {
            val target = args.getOrNull(1) ?: appHomeDirectory
            val resolved = resolveTerminalPath(target, currentDirectory)
            when {
                !resolved.exists() -> TerminalExecutionResult("cd: no such file or directory: $target", currentDirectory)
                !resolved.isDirectory -> TerminalExecutionResult("cd: not a directory: $target", currentDirectory)
                else -> TerminalExecutionResult(resolved.absolutePath, resolved.absolutePath)
            }
        }

        "ls", "ll", "la" -> {
            // Find path arg (skip flags)
            val target = args.drop(1).firstOrNull { !it.startsWith("-") } ?: "."
            val longFormat = verb == "ll" || args.contains("-l")
            val showHidden = verb == "la" || args.contains("-a")
            builtInListDirectory(target, currentDirectory, longFormat = longFormat, showHidden = showHidden)
        }

        "cat" -> {
            val target = args.getOrNull(1)
            if (target.isNullOrBlank()) {
                TerminalExecutionResult("cat: missing file operand", currentDirectory)
            } else {
                val resolved = resolveTerminalPath(target, currentDirectory)
                when {
                    !resolved.exists() -> TerminalExecutionResult("cat: $target: No such file or directory", currentDirectory)
                    resolved.isDirectory -> TerminalExecutionResult("cat: $target: Is a directory", currentDirectory)
                    else -> runCatching {
                        TerminalExecutionResult(resolved.readText(), currentDirectory)
                    }.getOrElse { e ->
                        TerminalExecutionResult("cat: $target: ${e.message ?: "Permission denied"}", currentDirectory)
                    }
                }
            }
        }

        "mkdir" -> {
            val target = args.getOrNull(1)
            if (target.isNullOrBlank()) {
                TerminalExecutionResult("mkdir: missing operand", currentDirectory)
            } else {
                val resolved = resolveTerminalPath(target, currentDirectory)
                if (resolved.exists()) {
                    TerminalExecutionResult("mkdir: cannot create directory '$target': File exists", currentDirectory)
                } else if (resolved.mkdirs()) {
                    TerminalExecutionResult("", currentDirectory)
                } else {
                    TerminalExecutionResult("mkdir: cannot create directory '$target': Permission denied", currentDirectory)
                }
            }
        }

        "touch" -> {
            val target = args.getOrNull(1)
            if (target.isNullOrBlank()) {
                TerminalExecutionResult("touch: missing file operand", currentDirectory)
            } else {
                val resolved = resolveTerminalPath(target, currentDirectory)
                val parent = resolved.parentFile
                val created = runCatching {
                    if (parent != null && !parent.exists()) parent.mkdirs()
                    if (!resolved.exists()) resolved.createNewFile() else resolved.setLastModified(System.currentTimeMillis())
                }.getOrDefault(false)
                if (created) TerminalExecutionResult("", currentDirectory)
                else TerminalExecutionResult("touch: cannot touch '$target': Permission denied", currentDirectory)
            }
        }

        "rm" -> {
            val target = args.getOrNull(1)
            if (target.isNullOrBlank()) {
                TerminalExecutionResult("rm: missing operand", currentDirectory)
            } else {
                val resolved = resolveTerminalPath(target, currentDirectory)
                if (!resolved.exists()) {
                    TerminalExecutionResult("rm: cannot remove '$target': No such file or directory", currentDirectory)
                } else {
                    val ok = runCatching {
                        if (resolved.isDirectory) resolved.deleteRecursively() else resolved.delete()
                    }.getOrDefault(false)
                    if (ok) TerminalExecutionResult("", currentDirectory)
                    else TerminalExecutionResult("rm: cannot remove '$target': Permission denied", currentDirectory)
                }
            }
        }

        "head" -> {
            val n = args.indexOf("-n").takeIf { it >= 0 }?.let { args.getOrNull(it + 1)?.toIntOrNull() } ?: 10
            val file = args.drop(1).firstOrNull { !it.startsWith("-") }
            if (file == null) TerminalExecutionResult("head: missing file operand", currentDirectory)
            else {
                val resolved = resolveTerminalPath(file, currentDirectory)
                runCatching {
                    val lines = resolved.readLines().take(n).joinToString("\n")
                    TerminalExecutionResult(lines, currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("head: ${e.message}", currentDirectory) }
            }
        }

        "tail" -> {
            val n = args.indexOf("-n").takeIf { it >= 0 }?.let { args.getOrNull(it + 1)?.toIntOrNull() } ?: 10
            val file = args.drop(1).firstOrNull { !it.startsWith("-") }
            if (file == null) TerminalExecutionResult("tail: missing file operand", currentDirectory)
            else {
                val resolved = resolveTerminalPath(file, currentDirectory)
                runCatching {
                    val lines = resolved.readLines().takeLast(n).joinToString("\n")
                    TerminalExecutionResult(lines, currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("tail: ${e.message}", currentDirectory) }
            }
        }

        "wc" -> {
            val file = args.drop(1).firstOrNull { !it.startsWith("-") }
            if (file == null) TerminalExecutionResult("wc: missing file operand", currentDirectory)
            else {
                val resolved = resolveTerminalPath(file, currentDirectory)
                runCatching {
                    val text = resolved.readText()
                    val lines = text.lines().size
                    val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
                    val chars = text.length
                    val onlyLines  = args.contains("-l")
                    val onlyWords  = args.contains("-w")
                    val onlyChars  = args.contains("-c")
                    val out = when {
                        onlyLines -> "$lines"
                        onlyWords -> "$words"
                        onlyChars -> "$chars"
                        else -> "$lines\t$words\t$chars\t${resolved.name}"
                    }
                    TerminalExecutionResult(out, currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("wc: ${e.message}", currentDirectory) }
            }
        }

        "echo" -> TerminalExecutionResult(args.drop(1).joinToString(" "), currentDirectory)

        "cp" -> {
            val src = args.getOrNull(1)
            val dst = args.getOrNull(2)
            if (src == null || dst == null) TerminalExecutionResult("cp: usage: cp <src> <dst>", currentDirectory)
            else {
                val srcFile = resolveTerminalPath(src, currentDirectory)
                val dstFile = resolveTerminalPath(dst, currentDirectory)
                runCatching {
                    val target = if (dstFile.isDirectory) File(dstFile, srcFile.name) else dstFile
                    srcFile.copyTo(target, overwrite = true)
                    TerminalExecutionResult("", currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("cp: ${e.message}", currentDirectory) }
            }
        }

        "mv" -> {
            val src = args.getOrNull(1)
            val dst = args.getOrNull(2)
            if (src == null || dst == null) TerminalExecutionResult("mv: usage: mv <src> <dst>", currentDirectory)
            else {
                val srcFile = resolveTerminalPath(src, currentDirectory)
                val dstFile = resolveTerminalPath(dst, currentDirectory)
                runCatching {
                    val target = if (dstFile.isDirectory) File(dstFile, srcFile.name) else dstFile
                    val ok = srcFile.renameTo(target)
                    if (ok) TerminalExecutionResult("", currentDirectory)
                    else {
                        srcFile.copyTo(target, overwrite = true)
                        srcFile.delete()
                        TerminalExecutionResult("", currentDirectory)
                    }
                }.getOrElse { e -> TerminalExecutionResult("mv: ${e.message}", currentDirectory) }
            }
        }

        "stat" -> {
            val target = args.getOrNull(1)
            if (target == null) TerminalExecutionResult("stat: missing operand", currentDirectory)
            else {
                val resolved = resolveTerminalPath(target, currentDirectory)
                if (!resolved.exists()) TerminalExecutionResult("stat: $target: No such file or directory", currentDirectory)
                else TerminalExecutionResult(
                    buildString {
                        appendLine("  File: ${resolved.absolutePath}")
                        appendLine("  Size: ${resolved.length()} bytes")
                        appendLine("  Type: ${if (resolved.isDirectory) "directory" else "regular file"}")
                        appendLine("  Read: ${resolved.canRead()}  Write: ${resolved.canWrite()}  Exec: ${resolved.canExecute()}")
                        append("Modify: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date(resolved.lastModified()))}")
                    },
                    currentDirectory,
                )
            }
        }

        "find" -> {
            val baseArg = args.getOrNull(1) ?: "."
            val nameIdx = args.indexOf("-name")
            val namePattern = if (nameIdx >= 0) args.getOrNull(nameIdx + 1) else null
            val base = resolveTerminalPath(baseArg, currentDirectory)
            if (!base.exists()) {
                TerminalExecutionResult("find: '$baseArg': No such file or directory", currentDirectory)
            } else {
                val results = mutableListOf<String>()
                fun walk(f: File) {
                    if (namePattern == null || f.name.matches(Regex(namePattern.replace("*", ".*").replace("?", ".")))) {
                        results.add(f.absolutePath)
                    }
                    if (f.isDirectory) f.listFiles()?.forEach { walk(it) }
                }
                walk(base)
                TerminalExecutionResult(results.joinToString("\n").ifBlank { "(no results)" }, currentDirectory)
            }
        }

        "grep" -> {
            val pattern = args.getOrNull(1)
            val file = args.getOrNull(2)
            val ignoreCase = args.contains("-i")
            if (pattern == null || file == null) TerminalExecutionResult("grep: usage: grep [-i] <pattern> <file>", currentDirectory)
            else {
                val resolved = resolveTerminalPath(file, currentDirectory)
                runCatching {
                    val regex = Regex(pattern, if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet())
                    val lines = resolved.readLines().mapIndexedNotNull { i, line ->
                        if (regex.containsMatchIn(line)) "${i + 1}: $line" else null
                    }
                    TerminalExecutionResult(lines.joinToString("\n").ifBlank { "(no matches)" }, currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("grep: ${e.message}", currentDirectory) }
            }
        }

        "diff" -> {
            val f1 = args.getOrNull(1)
            val f2 = args.getOrNull(2)
            if (f1 == null || f2 == null) TerminalExecutionResult("diff: usage: diff <file1> <file2>", currentDirectory)
            else {
                val r1 = resolveTerminalPath(f1, currentDirectory)
                val r2 = resolveTerminalPath(f2, currentDirectory)
                runCatching {
                    val lines1 = r1.readLines()
                    val lines2 = r2.readLines()
                    val out = buildString {
                        val maxLen = maxOf(lines1.size, lines2.size)
                        var diffs = 0
                        for (i in 0 until maxLen) {
                            val a = lines1.getOrNull(i)
                            val b = lines2.getOrNull(i)
                            if (a != b) {
                                diffs++
                                if (a != null) appendLine("< ${i + 1}: $a")
                                if (b != null) appendLine("> ${i + 1}: $b")
                            }
                        }
                        if (diffs == 0) append("Files are identical.")
                        else append("$diffs difference(s) found.")
                    }
                    TerminalExecutionResult(out, currentDirectory)
                }.getOrElse { e -> TerminalExecutionResult("diff: ${e.message}", currentDirectory) }
            }
        }

        "date" -> TerminalExecutionResult(
            java.text.SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
            currentDirectory,
        )

        "env" -> TerminalExecutionResult(
            System.getenv().entries.sortedBy { it.key }.joinToString("\n") { "${it.key}=${it.value}" }.ifBlank { "(empty environment)" },
            currentDirectory,
        )

        "history" -> TerminalExecutionResult(
            commandHistory.reversed().take(50).reversed().mapIndexed { i, cmd -> "  ${i + 1}  $cmd" }.joinToString("\n").ifBlank { "(no history)" },
            currentDirectory,
        )

        else -> executeSystemShellCommand(
            context = context,
            command = command,
            currentDirectory = currentDirectory,
            appHomeDirectory = appHomeDirectory,
            appLanguage = appLanguage,
        )
    }

    result
}

private suspend fun executeSystemShellCommand(
    context: android.content.Context,
    command: String,
    currentDirectory: String,
    appHomeDirectory: String,
    appLanguage: String,
): TerminalExecutionResult {
    if (TermuxRuntimeBridge.isTermuxInstalled(context)) {
        val result = TermuxRuntimeBridge.runCommand(
            context = context,
            command = command,
            workingDirectory = currentDirectory,
            label = "VS Droid Terminal",
        )
        val segments = listOf(result.stdout.trimEnd(), result.stderr.trimEnd(), result.errMsg.trimEnd())
            .filter { it.isNotBlank() }
            .distinct()
        val output = buildString {
            if (segments.isNotEmpty()) {
                append(segments.joinToString("\n"))
                append('\n')
            }
            append("Exit code: ${result.exitCode}")
        }

        return TerminalExecutionResult(
            output = output,
            workingDirectory = currentDirectory,
            runtimeIssueMessage = TermuxRuntimeBridge.buildRuntimeHelpMessage(appLanguage, command, output),
        )
    }

    return runCatching {
        val workingDir = resolveTerminalPath(currentDirectory, appHomeDirectory).takeIf { it.exists() && it.isDirectory }
            ?: File(appHomeDirectory)
        val process = ProcessBuilder("/system/bin/sh", "-c", command)
            .directory(workingDir)
            .apply {
                val env = environment()
                env["HOME"] = appHomeDirectory
                env["TMPDIR"] = File(appHomeDirectory, "tmp").apply { mkdirs() }.absolutePath
            }
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        val code = process.waitFor()

        // Android scoped storage can break `ls` in some folders; fallback to built-in list.
        if (code != 0 && command.trim().startsWith("ls") && output.contains("Permission denied", ignoreCase = true)) {
            val fallback = builtInListDirectory(".", currentDirectory)
            return fallback.copy(output = fallback.output + "\n(shell fallback used)")
        }

        val finalOutput = if (output.isBlank()) {
            "Exit code: $code"
        } else {
            output.trimEnd() + "\nExit code: $code"
        }

        TerminalExecutionResult(
            output = finalOutput,
            workingDirectory = workingDir.absolutePath,
            runtimeIssueMessage = TermuxRuntimeBridge.buildRuntimeHelpMessage(appLanguage, command, finalOutput),
        )
    }.getOrElse { e ->
        val message = when (e) {
            is IOException -> "Execution failed: ${e.message ?: "I/O error"}"
            else -> "Execution failed: ${e.message ?: "unknown error"}"
        }
        TerminalExecutionResult(
            output = message,
            workingDirectory = currentDirectory,
            runtimeIssueMessage = TermuxRuntimeBridge.buildRuntimeHelpMessage(appLanguage, command, message),
        )
    }
}

@VisibleForTesting
internal fun splitTerminalArgs(command: String): List<String> {
    val out = mutableListOf<String>()
    val current = StringBuilder()
    var quote: Char? = null

    command.forEach { ch ->
        when {
            quote != null && ch == quote -> quote = null
            quote == null && (ch == '"' || ch == '\'') -> quote = ch
            quote == null && ch.isWhitespace() -> {
                if (current.isNotEmpty()) {
                    out += current.toString()
                    current.clear()
                }
            }
            else -> current.append(ch)
        }
    }

    if (current.isNotEmpty()) out += current.toString()
    return out
}

private fun resolveTerminalPath(input: String, currentDirectory: String): File {
    val raw = if (input == "~") currentDirectory else input
    val base = if (raw.startsWith("/")) File(raw) else File(currentDirectory, raw)
    return runCatching { base.canonicalFile }.getOrElse { base.absoluteFile }
}

private fun builtInListDirectory(
    target: String,
    currentDirectory: String,
    longFormat: Boolean = false,
    showHidden: Boolean = false,
): TerminalExecutionResult {
    val resolved = resolveTerminalPath(target, currentDirectory)
    return when {
        !resolved.exists() -> TerminalExecutionResult("ls: cannot access '$target': No such file or directory", currentDirectory)
        resolved.isFile -> if (longFormat) TerminalExecutionResult(formatLongEntry(resolved), currentDirectory)
                          else TerminalExecutionResult(resolved.name, currentDirectory)
        else -> {
            val children = resolved.listFiles()
            if (children == null) {
                TerminalExecutionResult("ls: cannot open directory '$target': Permission denied", currentDirectory)
            } else {
                val filtered = children.filter { showHidden || !it.name.startsWith(".") }
                    .sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
                val listing = if (longFormat) {
                    filtered.joinToString("\n") { formatLongEntry(it) }
                } else {
                    filtered.joinToString(separator = "\n") { if (it.isDirectory) "${it.name}/" else it.name }
                }
                TerminalExecutionResult(listing.ifBlank { "(empty)" }, currentDirectory)
            }
        }
    }
}

private fun formatLongEntry(f: File): String {
    val sdf = java.text.SimpleDateFormat("MMM dd HH:mm", java.util.Locale.getDefault())
    val date = sdf.format(java.util.Date(f.lastModified()))
    val perm = buildString {
        append(if (f.isDirectory) "d" else "-")
        append(if (f.canRead()) "r" else "-")
        append(if (f.canWrite()) "w" else "-")
        append(if (f.canExecute()) "x" else "-")
    }
    val size = if (f.isDirectory) "-" else f.length().toString()
    val name = if (f.isDirectory) "${f.name}/" else f.name
    return "$perm  ${size.padStart(8)}  $date  $name"
}

@Composable
private fun EmptyEditorHint() {
    Box(
        contentAlignment = androidx.compose.ui.Alignment.Center,
        modifier         = Modifier.fillMaxSize(),
    ) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Code,
                contentDescription = null,
                tint     = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f),
                modifier = Modifier.width(64.dp),
            )
            Text(
                text  = "Open a file to start editing",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            )
        }
    }
}

@Composable
private fun FileActionsBar(
    onOpenMenu: () -> Unit,
    onQuickSave: () -> Unit,
    onRename: () -> Unit,
    onRunActiveFile: () -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val buttonSize = if (compact) 36.dp else 40.dp
    val iconSize = if (compact) 16.dp else 18.dp
    val hPad = if (compact) 6.dp else 10.dp
    val itemSpacing = if (compact) 6.dp else 8.dp
    val vPad = if (compact) 3.dp else 4.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(itemSpacing, Alignment.End),
        verticalAlignment     = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = hPad, vertical = vPad),
    ) {
        FilledTonalIconButton(onClick = onOpenMenu,     modifier = Modifier.size(buttonSize)) {
            Icon(Icons.Default.Menu,       contentDescription = "Menu",           modifier = Modifier.size(iconSize))
        }
        FilledTonalIconButton(onClick = onQuickSave,    modifier = Modifier.size(buttonSize)) {
            Icon(Icons.Default.Save,       contentDescription = "Quick Save",     modifier = Modifier.size(iconSize))
        }
        FilledTonalIconButton(onClick = onRename,       modifier = Modifier.size(buttonSize)) {
            Icon(Icons.Default.DriveFileRenameOutline, contentDescription = "Rename File", modifier = Modifier.size(iconSize))
        }
        FilledTonalIconButton(onClick = onRunActiveFile, modifier = Modifier.size(buttonSize)) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Run File", modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun SearchPanel(
    tabs: List<EditorTab>,
    onOpenResult: (SearchHit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val hits = remember(query, tabs) {
        searchInTabs(query = query, tabs = tabs)
    }

    Column(modifier = modifier) {
        Text(
            text     = "SEARCH",
            style    = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp),
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Pattern") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        )

        Text(
            text = when {
                query.isBlank() -> "Type to search in open files"
                hits.isEmpty() -> "No matches found"
                else -> "${hits.size} result(s)"
            },
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(hits) { hit ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(8.dp)
                        .clickable { onOpenResult(hit) },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Column {
                        Text(
                            text = "${hit.fileName}:${hit.lineNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = hit.preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                        )
                    }
                }
            }
        }
    }
}

private data class SearchHit(
    val tabId: String,
    val fileName: String,
    val lineNumber: Int,
    val preview: String,
)

private fun searchInTabs(query: String, tabs: List<EditorTab>): List<SearchHit> {
    val needle = query.trim()
    if (needle.isBlank()) return emptyList()

    return buildList {
        tabs.forEach { tab ->
            tab.content.lines().forEachIndexed { index, line ->
                if (line.contains(needle, ignoreCase = true)) {
                    add(
                        SearchHit(
                            tabId = tab.id,
                            fileName = tab.title,
                            lineNumber = index + 1,
                            preview = line.trim().ifEmpty { "(blank line)" },
                        )
                    )
                }
            }
        }
    }.take(200)
}
