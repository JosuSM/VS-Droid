package com.vsdroid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.data.model.CustomLanguage
import com.vsdroid.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Screen para criar linguagens de programação customizadas
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomLanguageBuilderScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val isPt = settings.language == "pt"

    // Form state
    var languageName by remember { mutableStateOf("") }
    var fileExtension by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var commentPrefix by remember { mutableStateOf("//") }
    var caseSensitive by remember { mutableStateOf(true) }
    var supportsVariables by remember { mutableStateOf(true) }
    var supportsFunctions by remember { mutableStateOf(true) }
    var supportsClasses by remember { mutableStateOf(false) }
    var keywords by remember { mutableStateOf("") }
    var builtInFunctions by remember { mutableStateOf("") }
    var useAiSuggestions by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isPt) "Criar Linguagem" else "Create Language") },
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
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Basic info
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isPt) "Informação Básica" else "Basic Information",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        HorizontalDivider()

                        OutlinedTextField(
                            value = languageName,
                            onValueChange = { languageName = it },
                            label = { Text(if (isPt) "Nome da Linguagem" else "Language Name") },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Python, JavaScript, etc.") },
                        )

                        OutlinedTextField(
                            value = fileExtension,
                            onValueChange = { fileExtension = it.lowercase() },
                            label = { Text(if (isPt) "Extensão de Arquivo" else "File Extension") },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(".py, .js, .mylang") },
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(if (isPt) "Descrição" else "Description") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                        )
                    }
                }
            }

            // Syntax rules
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isPt) "Regras de Sintaxe" else "Syntax Rules",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        HorizontalDivider()

                        OutlinedTextField(
                            value = commentPrefix,
                            onValueChange = { commentPrefix = it },
                            label = { Text(if (isPt) "Prefixo de Comentário" else "Comment Prefix") },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("// ou #") },
                        )

                        OutlinedTextField(
                            value = keywords,
                            onValueChange = { keywords = it },
                            label = { Text(if (isPt) "Palavras-chave" else "Keywords") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            placeholder = { Text(if (isPt) "Separar com vírgula: se, senão, enquanto" else "Comma-separated: if, else, while") },
                        )

                        OutlinedTextField(
                            value = builtInFunctions,
                            onValueChange = { builtInFunctions = it },
                            label = { Text(if (isPt) "Funções Nativas" else "Built-in Functions") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            placeholder = { Text(if (isPt) "print, len, max, min" else "print, len, max, min") },
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (isPt) "Case Sensitive" else "Case Sensitive")
                            Switch(checked = caseSensitive, onCheckedChange = { caseSensitive = it })
                        }
                    }
                }
            }

            // Features
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isPt) "Funcionalidades" else "Features",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (isPt) "Suporta Variáveis" else "Supports Variables")
                            Switch(checked = supportsVariables, onCheckedChange = { supportsVariables = it })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (isPt) "Suporta Funções" else "Supports Functions")
                            Switch(checked = supportsFunctions, onCheckedChange = { supportsFunctions = it })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (isPt) "Suporta Classes" else "Supports Classes")
                            Switch(checked = supportsClasses, onCheckedChange = { supportsClasses = it })
                        }
                    }
                }
            }

            // AI Suggestions
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (isPt) "Sugestões de IA" else "AI Suggestions",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Switch(checked = useAiSuggestions, onCheckedChange = { useAiSuggestions = it })
                        }
                        if (useAiSuggestions) {
                            Text(
                                text = if (isPt)
                                    "A IA irá completar sua linguagem com templates e boas práticas"
                                else
                                    "AI will complete your language with templates and best practices",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            // Action buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TextButton(
                        onClick = { showPreview = !showPreview },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isPt) "Visualizar" else "Preview")
                    }

                    Button(
                        onClick = {
                            // Validation
                            if (languageName.isBlank() || fileExtension.isBlank()) {
                                return@Button
                            }

                            val newLanguage = CustomLanguage(
                                id = UUID.randomUUID().toString(),
                                name = languageName.lowercase().replace(" ", "_"),
                                displayName = languageName,
                                description = description,
                                fileExtension = if (fileExtension.startsWith(".")) fileExtension else ".$fileExtension",
                                createdAt = System.currentTimeMillis(),
                                isAiGenerated = useAiSuggestions,
                                keywords = keywords.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                builtInFunctions = builtInFunctions.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                commentPrefix = commentPrefix,
                                caseSensitive = caseSensitive,
                                supportsVariables = supportsVariables,
                                supportsFunctions = supportsFunctions,
                                supportsClasses = supportsClasses,
                            )

                            scope.launch {
                                vm.saveCustomLanguage(newLanguage)
                                onBack()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isPt) "Criar Linguagem" else "Create Language")
                    }
                }
            }

            // Preview section
            if (showPreview) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (isPt) "Visualização" else "Preview",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            HorizontalDivider()
                            Text(
                                text = if (isPt) "Nome:" else "Name: ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(text = languageName.ifBlank { "-" }, fontSize = 12.sp)
                            Text(
                                text = if (isPt) "Extensão:" else "Extension: ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(text = fileExtension.ifBlank { "-" }, fontSize = 12.sp)
                            Text(
                                text = if (isPt) "Comentário:" else "Comment: ",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(text = commentPrefix, fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Text("") // Spacer
            }
        }
    }
}
