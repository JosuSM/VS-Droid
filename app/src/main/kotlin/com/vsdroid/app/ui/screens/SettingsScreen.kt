package com.vsdroid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.FilterChip
import com.vsdroid.app.ui.util.Strings
import com.vsdroid.app.data.model.ColorScheme
import com.vsdroid.app.viewmodel.SettingsViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
    onSetupGuide: () -> Unit = {},
    onCustomLanguageBuilder: () -> Unit = {},
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val modelPackStatus by vm.modelPackStatus.collectAsStateWithLifecycle()
    val modelPackProgress by vm.modelPackProgress.collectAsStateWithLifecycle()
    val compatibilityStatus by vm.compatibilityStatus.collectAsStateWithLifecycle()
    val modelPackSizeFlag by vm.modelPackSizeFlag.collectAsStateWithLifecycle()
    val s = Strings.get(settings.language)
    var unlockPin by remember { mutableStateOf("") }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var settingsUnlocked by remember(settings.testModeEnabled) { mutableStateOf(false) }
    var testModeWarning by remember { mutableStateOf<String?>(null) }
    val isSettingsLocked = settings.testModeEnabled && settings.testModeSecret.isNotBlank() && !settingsUnlocked
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val outerPadding = if (compact) 12.dp else 16.dp
    val contentHPad = if (compact) 12.dp else 16.dp
    val contentVPad = if (compact) 10.dp else 12.dp

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        LazyColumn(
            contentPadding = PaddingValues(
                start  = outerPadding,
                end    = outerPadding,
                top    = paddingValues.calculateTopPadding() + 8.dp,
                bottom = paddingValues.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // ── Appearance ────────────────────────────────────────────────────
            item { SettingsSectionHeader(title = "Appearance") }

            item {
                SettingsCard {
                    SettingsSwitchRow(
                        label    = "Dark Theme",
                        subtitle = "Use dark background for the editor",
                        checked  = settings.useDarkTheme,
                        onToggle = { vm.setDarkTheme(it) },
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Material You (Dynamic Color)",
                        subtitle = "Generate colors from your wallpaper (Android 12+)",
                        checked  = settings.useDynamicColor,
                        onToggle = { vm.setDynamicColor(it) },
                    )
                }
            }

            item {
                SettingsCard {
                    // Color scheme dropdown
                    SettingsColorSchemeRow(
                        selected = settings.colorScheme,
                        onSelect = { vm.setColorScheme(it) },
                    )
                }
            }

            // ── Algorithm Language ────────────────────────────────────────────
            item { SettingsSectionHeader(title = if (settings.language == "pt") "Linguagem de Algoritmo" else "Algorithm Language") }

            item {
                SettingsCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingsSwitchRow(
                            label    = if (settings.language == "pt") "Português" else "Portuguese",
                            subtitle = if (settings.language == "pt") "Usar pseudocódigo em português" else "Use Portuguese pseudocode",
                            checked  = settings.algorithmLanguage == "pt",
                            onToggle = { if (it) vm.setAlgorithmLanguage("pt") },
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            label    = "English",
                            subtitle = if (settings.language == "pt") "Usar pseudocódigo em inglês" else "Use English pseudocode",
                            checked  = settings.algorithmLanguage == "en",
                            onToggle = { if (it) vm.setAlgorithmLanguage("en") },
                        )
                        HorizontalDivider()
                        androidx.compose.material3.FilledTonalButton(
                            onClick = onCustomLanguageBuilder,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (settings.language == "pt") "Criar Linguagem Personalizada" else "Create Custom Language")
                        }
                    }
                }
            }

            // ── Editor ────────────────────────────────────────────────────────
            item { SettingsSectionHeader(title = "Editor") }

            item {
                SettingsCard {
                    SettingsSliderRow(
                        label    = "Font Size",
                        value    = settings.fontSize.toFloat(),
                        range    = 8f..32f,
                        steps    = 23,
                        format   = { "${it.roundToInt()} sp" },
                        onChange = { vm.setFontSize(it.roundToInt()) },
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Word Wrap",
                        subtitle = "Wrap long lines inside the editor",
                        checked  = settings.wordWrap,
                        onToggle = { vm.setWordWrap(it) },
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Show Line Numbers",
                        subtitle = "Display line numbers in the gutter",
                        checked  = settings.showLineNumbers,
                        onToggle = { vm.setLineNumbers(it) },
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Auto Save",
                        subtitle = "Automatically save files on change",
                        checked  = settings.autoSave,
                        onToggle = { vm.setAutoSave(it) },
                    )
                    HorizontalDivider()
                    SettingsSliderRow(
                        label    = "Tab Size",
                        value    = settings.tabSize.toFloat(),
                        range    = 1f..8f,
                        steps    = 6,
                        format   = { "${it.roundToInt()} spaces" },
                        onChange = { vm.setTabSize(it.roundToInt()) },
                    )
                }
            }

            // ── Test Mode (Schools / Training) ─────────────────────────────
            item { SettingsSectionHeader(title = if (settings.language == "pt") "Modo Teste" else "Test Mode") }
            item {
                SettingsCard {
                    SettingsSwitchRow(
                        label = if (settings.language == "pt") "Ativar Modo Teste (Escolas/Formações)" else "Enable Test Mode (Schools/Training)",
                        subtitle = if (settings.language == "pt") "Bloqueia definições com PIN e desativa IA + IntelliSense" else "Locks settings with PIN and disables AI + IntelliSense",
                        checked = settings.testModeEnabled,
                        onToggle = { enabled ->
                            if (enabled && settings.testModeSecret.isBlank()) {
                                testModeWarning = if (settings.language == "pt") "Define um PIN antes de ativar o modo teste." else "Set a PIN before enabling test mode."
                            } else {
                                testModeWarning = null
                                vm.setTestModeEnabled(enabled)
                                if (!enabled) settingsUnlocked = false
                            }
                        },
                    )
                    HorizontalDivider()
                    SettingsPasswordRow(
                        label = if (settings.language == "pt") "PIN / Palavra-passe do Modo Teste" else "Test Mode PIN / Password",
                        subtitle = if (settings.language == "pt") "Necessário para desbloquear as definições" else "Required to unlock settings",
                        value = settings.testModeSecret,
                        onCommit = { vm.setTestModeSecret(it.trim()) },
                    )
                    if (!testModeWarning.isNullOrBlank()) {
                        Text(
                            text = testModeWarning.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            // ── AI Assistant ──────────────────────────────────────────────────
            item { SettingsSectionHeader(title = s.sectionAi) }

            item {
                SettingsCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            if (settings.language == "pt") "Modo de IA" else "AI Runtime Mode",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = settings.aiRuntimeMode == "lite",
                                onClick = {
                                    vm.setAiRuntimeMode("lite")
                                    vm.setLlmBaseUrl("local://on-device")
                                    vm.setLlmModel("on-device-assistant")
                                },
                                label = { Text(if (settings.language == "pt") "Lite (Offline)" else "Lite (Offline)") },
                            )
                            FilterChip(
                                selected = settings.aiRuntimeMode == "model-pack",
                                onClick = {
                                    vm.setAiRuntimeMode("model-pack")
                                    vm.setLlmBaseUrl("local://model-pack")
                                },
                                label = { Text(if (settings.language == "pt") "Model Pack" else "Model Pack") },
                            )
                            FilterChip(
                                selected = settings.aiRuntimeMode == "api",
                                onClick = { vm.setAiRuntimeMode("api") },
                                label = { Text(if (settings.language == "pt") "API" else "API") },
                            )
                        }
                    }
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Enable AI Assistant",
                        subtitle = "Chat com modelo local/remoto (OpenAI-compatible)",
                        checked  = settings.aiEnabled,
                        onToggle = { vm.setAiEnabled(it) },
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        label    = "Autocomplete",
                        subtitle = "IntelliSense local + IA opcional",
                        checked  = settings.autocompleteEnabled,
                        onToggle = { vm.setAutocomplete(it) },
                    )
                }
            }

            item {
                SettingsCard {
                    SettingsTextRow(
                        label       = "API Base URL",
                        subtitle    = "Offline local: local://on-device ou local://model-pack  |  API remota: http://IP:11434/v1",
                        value       = settings.llmBaseUrl,
                        placeholder = "local://on-device",
                        onCommit    = { vm.setLlmBaseUrl(it) },
                    )
                    HorizontalDivider()
                    SettingsPasswordRow(
                        label    = "API Key",
                        subtitle = "Opcional (deixe vazio para providers locais sem token)",
                        value    = settings.llmApiKey,
                        onCommit = { vm.setLlmApiKey(it) },
                    )
                    HorizontalDivider()
                    SettingsTextRow(
                        label       = "Model",
                        subtitle    = "On-device: on-device-assistant  |  Remoto: deepseek-r1:1.5b, qwen2.5-coder:7b",
                        value       = settings.llmModel,
                        placeholder = "on-device-assistant",
                        onCommit    = { vm.setLlmModel(it) },
                    )
                }
            }
            item {
                SettingsCard {
                    SettingsTextRow(
                        label = if (settings.language == "pt") "URL do Model Pack (.gguf)" else "Model Pack URL (.gguf)",
                        subtitle = if (settings.language == "pt") "Link direto para descarregar o modelo offline" else "Direct link to download an offline model",
                        value = settings.modelPackUrl,
                        placeholder = "https://.../model.gguf",
                        onCommit = { vm.setModelPackUrl(it) },
                    )
                    HorizontalDivider()
                    SettingsTextRow(
                        label = if (settings.language == "pt") "Nome do ficheiro do pack" else "Pack file name",
                        subtitle = if (settings.language == "pt") "Nome guardado no dispositivo" else "Filename stored on device",
                        value = settings.modelPackFileName,
                        placeholder = "qwen2.5-coder-1_5b-q4_k_m.gguf",
                        onCommit = { vm.setModelPackFileName(it) },
                    )
                    HorizontalDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            (if (settings.language == "pt") "Compatibilidade do dispositivo: " else "Device compatibility: ") + compatibilityStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            (if (settings.language == "pt") "Estado do Model Pack: " else "Model Pack Status: ") + modelPackStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (!modelPackSizeFlag.isNullOrBlank()) {
                            val sizeFlagText = modelPackSizeFlag.orEmpty()
                            Text(
                                text = sizeFlagText,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                color = if (sizeFlagText.contains("⚠️")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        if (modelPackProgress != null) {
                            LinearProgressIndicator(
                                progress = { (modelPackProgress ?: 0).coerceIn(0, 100) / 100f },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = (if (settings.language == "pt") "Progresso: " else "Progress: ") + "${modelPackProgress ?: 0}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            androidx.compose.material3.FilledTonalButton(onClick = { vm.startModelPackDownload() }) {
                                Text(if (settings.language == "pt") "Download" else "Download")
                            }
                            androidx.compose.material3.FilledTonalButton(onClick = { vm.autoFetchModelPackUrl() }) {
                                Text(if (settings.language == "pt") "Auto URL" else "Auto URL")
                            }
                            androidx.compose.material3.FilledTonalButton(onClick = { vm.checkDeviceCompatibility() }) {
                                Text(if (settings.language == "pt") "Compatibilidade" else "Compatibility")
                            }
                            androidx.compose.material3.FilledTonalButton(onClick = { vm.refreshModelPackStatus() }) {
                                Text(if (settings.language == "pt") "Atualizar" else "Refresh")
                            }
                            androidx.compose.material3.FilledTonalButton(onClick = { vm.activateDownloadedModelPack() }) {
                                Text(if (settings.language == "pt") "Ativar" else "Activate")
                            }
                        }
                        HorizontalDivider()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (settings.language == "pt") "Limiar de aviso" else "Warning threshold",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                )
                                Text(
                                    if (settings.language == "pt") "Mostrar aviso acima de X GB" else "Warn above X GB",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                "%.1f GB".format(settings.modelPackDownloadSizeWarnThresholdGb),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = settings.modelPackDownloadSizeWarnThresholdGb.toFloat(),
                            onValueChange = { vm.setModelPackDownloadSizeWarnThreshold(it.toDouble()) },
                            valueRange = 0.1f..10f,
                            steps = 98,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            item {
                SettingsCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(s.sectionOpenSourceModels, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            s.aiPresetNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = settings.llmModel.equals("qwen2.5-coder:7b", ignoreCase = true),
                                onClick = {
                                    vm.selectAiPreset("qwen2.5-coder:7b")
                                },
                                label = { Text(s.aiModelQwenCoder) },
                            )
                            FilterChip(
                                selected = settings.llmModel.equals("deepseek-coder:6.7b", ignoreCase = true),
                                onClick = {
                                    vm.selectAiPreset("deepseek-coder:6.7b")
                                },
                                label = { Text(s.aiModelDeepSeekCoder) },
                            )
                            FilterChip(
                                selected = settings.llmModel.equals("deepseek-r1:1.5b", ignoreCase = true),
                                onClick = {
                                    vm.selectAiPreset("deepseek-r1:1.5b")
                                },
                                label = { Text(s.aiModelDeepSeekR1) },
                            )
                        }
                    }
                }
            }
            // ── Execution strategy (roadmap-aligned) ───────────────────────
            item { SettingsSectionHeader(title = s.sectionExecution) }
            item {
                SettingsCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.sectionExecution,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                s.executionStrategyNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = settings.executionStrategy == "termux",
                            onClick = { vm.setExecutionStrategy("termux") },
                            label = { Text(s.executionTermux) },
                        )
                        FilterChip(
                            selected = settings.executionStrategy == "wasm",
                            onClick = { vm.setExecutionStrategy("wasm") },
                            label = { Text(s.executionWasm) },
                        )
                        FilterChip(
                            selected = settings.executionStrategy == "cloud",
                            onClick = { vm.setExecutionStrategy("cloud") },
                            label = { Text(s.executionCloud) },
                        )
                    }
                }
            }
            // ── Language ──────────────────────────────────────────────────────
            item { SettingsSectionHeader(title = s.sectionLanguage) }
            item {
                SettingsCard {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.sectionLanguage, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "English / Português",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = settings.language == "en",
                                onClick  = { vm.setLanguage("en") },
                                label    = { Text("EN") },
                            )
                            FilterChip(
                                selected = settings.language == "pt",
                                onClick  = { vm.setLanguage("pt") },
                                label    = { Text("PT") },
                            )
                        }
                    }
                }
            }
            // ── Runtime & dependencies ────────────────────────────────────────
            item { SettingsSectionHeader(title = s.sectionRuntime) }
            item {
                SettingsCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = contentHPad, vertical = contentVPad),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Termux / Python / Node.js",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                "Install runtimes to execute code",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        androidx.compose.material3.FilledTonalButton(onClick = onSetupGuide) {
                            Text("Guide")
                        }
                    }
                }
            }
        }
    }

    if (isSettingsLocked) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (settings.language == "pt") "Definições Bloqueadas" else "Settings Locked") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (settings.language == "pt") "Insere o PIN para alterar as definições." else "Enter PIN to change settings.")
                    OutlinedTextField(
                        value = unlockPin,
                        onValueChange = { unlockPin = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(if (settings.language == "pt") "PIN / Palavra-passe" else "PIN / Password") },
                    )
                    if (!unlockError.isNullOrBlank()) {
                        Text(unlockError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (unlockPin == settings.testModeSecret) {
                        settingsUnlocked = true
                        unlockError = null
                        unlockPin = ""
                    } else {
                        unlockError = if (settings.language == "pt") "PIN inválido" else "Invalid PIN"
                    }
                }) {
                    Text(if (settings.language == "pt") "Desbloquear" else "Unlock")
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) { Text(if (settings.language == "pt") "Voltar" else "Back") }
            },
        )
    }
}

// ─── Reusable setting widgets ──────────────────────────────────────────────────

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text     = title.uppercase(),
        style    = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp),
        color    = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    Card(
        shape  = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(vertical = if (compact) 2.dp else 4.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    subtitle: String? = null,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val hPad = if (compact) 12.dp else 16.dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp))
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun SettingsSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    format: (Float) -> String,
    onChange: (Float) -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val hPad = if (compact) 12.dp else 16.dp
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = hPad, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                modifier = Modifier.weight(1f),
            )
            Text(format(value), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value         = value,
            onValueChange = onChange,
            valueRange    = range,
            steps         = steps,
        )
    }
}

@Composable
private fun SettingsTextRow(
    label: String,
    subtitle: String? = null,
    value: String,
    placeholder: String = "",
    onCommit: (String) -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val hPad = if (compact) 12.dp else 16.dp
    var text by remember(value) { mutableStateOf(value) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp))
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedTextField(
            value         = text,
            onValueChange = { text = it },
            placeholder   = { Text(placeholder, style = MaterialTheme.typography.bodySmall) },
            singleLine    = true,
            textStyle     = MaterialTheme.typography.bodySmall,
            modifier      = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )
        androidx.compose.material3.TextButton(
            onClick  = { onCommit(text) },
            modifier = Modifier.align(androidx.compose.ui.Alignment.End),
        ) { Text("Save") }
    }
}

@Composable
private fun SettingsPasswordRow(
    label: String,
    subtitle: String? = null,
    value: String,
    onCommit: (String) -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val hPad = if (compact) 12.dp else 16.dp
    var text    by remember(value) { mutableStateOf(value) }
    var visible by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp))
        if (subtitle != null) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        OutlinedTextField(
            value               = text,
            onValueChange       = { text = it },
            placeholder         = { Text("sk-…", style = MaterialTheme.typography.bodySmall) },
            singleLine          = true,
            textStyle           = MaterialTheme.typography.bodySmall,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon        = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        imageVector        = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (visible) "Hide" else "Show",
                    )
                }
            },
            keyboardOptions     = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier            = Modifier.fillMaxWidth(),
        )
        androidx.compose.material3.TextButton(
            onClick  = { onCommit(text) },
            modifier = Modifier.align(androidx.compose.ui.Alignment.End),
        ) { Text("Save") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsColorSchemeRow(
    selected: ColorScheme,
    onSelect: (ColorScheme) -> Unit,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val hPad = if (compact) 12.dp else 16.dp
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column {
            Text("Color Scheme", style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp))
            Text(
                "Syntax highlight theme",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextField(
                value         = selected.displayName,
                onValueChange = {},
                readOnly      = true,
                trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                colors        = ExposedDropdownMenuDefaults.textFieldColors(),
                modifier      = Modifier
                    .fillMaxWidth()
                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                ColorScheme.entries.forEach { scheme ->
                    DropdownMenuItem(
                        text    = { Text(scheme.displayName) },
                        onClick = { onSelect(scheme); expanded = false },
                    )
                }
            }
        }
    }
}
