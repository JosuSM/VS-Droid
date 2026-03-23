package com.vsdroid.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.vsdroid.app.data.firebase.FirebaseLanguageSharingService
import com.vsdroid.app.data.model.CustomLanguage
import com.vsdroid.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageGalleryScreen(
    onBack: () -> Unit,
    onImportLanguage: (CustomLanguage) -> Unit = {},
    firebaseService: FirebaseLanguageSharingService? = null,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isPt = settings.language == "pt"
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var languages by remember { mutableStateOf<List<CustomLanguage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (firebaseService != null) {
            scope.launch {
                try {
                    firebaseService.getPublicLanguages(50).onSuccess { langs ->
                        languages = langs
                    }.onFailure { e ->
                        error = e.message
                    }
                } finally {
                    isLoading = false
                }
            }
        } else {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isPt) "Galeria de Linguagens" else "Language Gallery") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(if (isPt) "Pesquisar linguagens..." else "Search languages...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
            )

            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = if (isPt) "Carregando linguagens..." else "Loading languages...",
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
            } else if (error != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = error ?: (if (isPt) "Erro ao carregar" else "Error loading"),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            } else if (languages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = if (isPt) "Nenhuma linguagem disponível" else "No languages available",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val filtered = languages.filter {
                        it.displayName.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
                    }

                    items(filtered) { language ->
                        LanguageGalleryCard(
                            language = language,
                            onImport = {
                                scope.launch {
                                    try {
                                        if (firebaseService != null) {
                                            firebaseService.incrementShareCount(language.firebaseId ?: return@launch)
                                        }
                                        onImportLanguage(language)
                                    } catch (e: Exception) {
                                        // Handle error
                                    }
                                }
                            },
                            isPt = isPt,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageGalleryCard(
    language: CustomLanguage,
    onImport: () -> Unit,
    isPt: Boolean,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = false) { },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = language.displayName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = language.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "👤",
                        fontSize = 20.sp,
                    )
                    Text(
                        text = language.shareCount.toString(),
                        fontSize = 11.sp,
                    )
                }
            }

            // Características
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (language.supportsVariables) {
                    Text("📦 Vars", fontSize = 10.sp)
                }
                if (language.supportsFunctions) {
                    Text("🔧 Funcs", fontSize = 10.sp)
                }
                if (language.supportsClasses) {
                    Text("🏗️ Classes", fontSize = 10.sp)
                }
                if (language.isAiGenerated) {
                    Text("🤖 IA", fontSize = 10.sp)
                }
            }

            // Botão de importar
            androidx.compose.material3.Button(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    Icons.Default.CloudDownload,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(if (isPt) "Importar" else "Import")
            }
        }
    }
}
