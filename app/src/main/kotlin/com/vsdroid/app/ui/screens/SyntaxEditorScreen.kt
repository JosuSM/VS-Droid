package com.vsdroid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.data.model.CustomLanguage
import com.vsdroid.app.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyntaxEditorScreen(
    language: CustomLanguage,
    onBack: () -> Unit,
    onSave: (CustomLanguage) -> Unit = {},
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isPt = settings.language == "pt"

    var keywordColor by remember { mutableStateOf(Color.Red) }
    var stringColor by remember { mutableStateOf(Color.Green) }
    var commentColor by remember { mutableStateOf(Color.Gray) }
    var functionColor by remember { mutableStateOf(Color.Blue) }
    var backgroundColor by remember { mutableStateOf(Color.Black) }

    var previewCode by remember {
        mutableStateOf(
            """função contar(n) {
    para i em 1..n {
        escrever i
    }
}
// Este é um comentário
var resultado = contar(5)"""
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isPt) "Editor de Sintaxe" else "Syntax Editor") },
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
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = if (isPt) "Esquema de Cores" else "Color Scheme",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Fundo
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (isPt) "Cor de Fundo" else "Background Color",
                            fontWeight = FontWeight.SemiBold,
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(backgroundColor),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            listOf(Color.Black, Color.DarkGray, Color(0xFF1e1e1e)).forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(color),
                                )
                            }
                        }
                    }
                }
            }

            // Cores de tokens
            item {
                Text(
                    text = if (isPt) "Cores de Tokens" else "Token Colors",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            item {
                ColorPickerCard(
                    label = if (isPt) "Palavras-chave" else "Keywords",
                    color = keywordColor,
                    onColorChange = { keywordColor = it },
                )
            }

            item {
                ColorPickerCard(
                    label = if (isPt) "Strings" else "Strings",
                    color = stringColor,
                    onColorChange = { stringColor = it },
                )
            }

            item {
                ColorPickerCard(
                    label = if (isPt) "Comentários" else "Comments",
                    color = commentColor,
                    onColorChange = { commentColor = it },
                )
            }

            item {
                ColorPickerCard(
                    label = if (isPt) "Funções" else "Functions",
                    color = functionColor,
                    onColorChange = { functionColor = it },
                )
            }

            // Preview
            item {
                Text(
                    text = if (isPt) "Visualização" else "Preview",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(backgroundColor)
                            .padding(12.dp),
                    ) {
                        // Simulação do preview com cores aplicadas
                        Text(
                            text = "função contar(n) {",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = functionColor,
                        )
                        Text(
                            text = """    para i em 1..n {""",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = keywordColor,
                        )
                        Text(
                            text = """        escrever "Iteração"
                        escrever i
                    }
                }""",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color.White,
                        )
                        Text(
                            text = "// Este é um comentário",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = commentColor,
                        )
                    }
                }
            }

            item {
                Text("") // Spacer
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isPt) "Cancelar" else "Cancel")
                    }

                    Button(
                        onClick = {
                            onSave(language)
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (isPt) "Guardar" else "Save")
                    }
                }
            }

            item {
                Text("") // Spacer
            }
        }
    }
}

@Composable
private fun ColorPickerCard(
    label: String,
    color: Color,
    onColorChange: (Color) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(label, fontWeight = FontWeight.SemiBold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color),
                )

                // Quick color selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val colors = listOf(
                        Color.Red, Color.Green, Color.Blue, Color.Yellow,
                        Color.Cyan, Color.Magenta, Color.White, Color.Gray,
                    )
                    colors.forEach { quickColor ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(quickColor),
                        )
                    }
                }
            }
        }
    }
}
