package com.vsdroid.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.ui.util.Strings
import com.vsdroid.app.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupGuideScreen(
    onBack: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val isPt = settings.language == "pt"
    val s = Strings.get(settings.language)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(s.setupGuideTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = s.close)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                top    = padding.calculateTopPadding() + 16.dp,
                start  = 16.dp,
                end    = 16.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = if (isPt)
                        "Este guia mostra como instalar os runtimes necessários para executar ficheiros Python e JavaScript diretamente no teu dispositivo Android."
                    else
                        "This guide shows how to install the runtimes needed to run Python and JavaScript files directly on your Android device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Step 1 — Install Termux
            item {
                GuideStepCard(
                    number = "1",
                    title  = if (isPt) "Instalar o Termux" else "Install Termux",
                    body   = if (isPt)
                        "O Termux é um emulador de terminal Linux para Android. Descarrega-o pela F-Droid — a versão da Google Play está desatualizada e pode não funcionar corretamente.\n\n⚠ NÃO instales pela Google Play."
                    else
                        "Termux is a Linux terminal emulator for Android. Download it from F-Droid — the Google Play version is outdated and may not work correctly.\n\n⚠ Do NOT install from Google Play.",
                    actionLabel = if (isPt) "Abrir F-Droid" else "Open F-Droid",
                    actionUrl   = "https://f-droid.org/packages/com.termux/",
                    context     = context,
                )
            }

            // Step 2 — Allow VS Droid to use Termux integration
            item {
                GuideStepCard(
                    number  = "2",
                    title   = if (isPt) "Permitir Apps Externas" else "Allow External Apps",
                    body    = if (isPt)
                        "Para o VS Droid conseguir executar comandos no contexto do Termux:\n\n1. No Termux, edita ~/.termux/termux.properties e adiciona:\n\n  allow-external-apps=true\n\n2. Reinicia o Termux.\n3. Em Definições Android > Apps > VS Droid > Permissões adicionais, ativa \"Run commands in Termux environment\"."
                    else
                        "To let VS Droid execute commands inside Termux:\n\n1. In Termux, edit ~/.termux/termux.properties and add:\n\n  allow-external-apps=true\n\n2. Restart Termux.\n3. In Android Settings > Apps > VS Droid > Additional permissions, enable \"Run commands in Termux environment\".",
                )
            }

            // Step 3 — Storage permission
            item {
                GuideStepCard(
                    number  = "3",
                    title   = if (isPt) "Conceder Permissão de Armazenamento" else "Grant Storage Permission",
                    body    = if (isPt)
                        "Abre o Termux e executa o seguinte comando para permitir que o Termux aceda aos teus ficheiros:\n\n  termux-setup-storage\n\nAparece uma janela de permissão — toca em Permitir."
                    else
                        "Open Termux and run the following command to allow Termux to access your files:\n\n  termux-setup-storage\n\nA permission dialog will appear — tap Allow.",
                    command = "termux-setup-storage",
                )
            }

            // Step 4 — Update packages
            item {
                GuideStepCard(
                    number  = "4",
                    title   = if (isPt) "Atualizar pacotes do Termux" else "Update Termux packages",
                    body    = if (isPt)
                        "Antes de instalar qualquer coisa, atualiza a lista de pacotes:\n\n  pkg update && pkg upgrade\n\nIsso pode demorar alguns minutos na primeira vez."
                    else
                        "Before installing anything, update the package list:\n\n  pkg update && pkg upgrade\n\nThis may take a few minutes the first time.",
                    command = "pkg update && pkg upgrade",
                )
            }

            // Step 5 — Python
            item {
                GuideStepCard(
                    number  = "5",
                    title   = if (isPt) "Instalar o Python" else "Install Python",
                    body    = if (isPt)
                        "Para executar ficheiros .py, instala o Python no Termux:\n\n  pkg install python\n\nVerifica se foi instalado corretamente:\n\n  python3 --version"
                    else
                        "To run .py files, install Python in Termux:\n\n  pkg install python\n\nVerify it was installed:\n\n  python3 --version",
                    command = "pkg install python",
                )
            }

            // Step 6 — Node.js
            item {
                GuideStepCard(
                    number  = "6",
                    title   = if (isPt) "Instalar o Node.js" else "Install Node.js",
                    body    = if (isPt)
                        "Para executar ficheiros .js, instala o Node.js no Termux:\n\n  pkg install nodejs\n\nVerifica se foi instalado corretamente:\n\n  node --version"
                    else
                        "To run .js files, install Node.js in Termux:\n\n  pkg install nodejs\n\nVerify it was installed:\n\n  node --version",
                    command = "pkg install nodejs",
                )
            }

            // Step 7 — Run code
            item {
                GuideStepCard(
                    number = "7",
                    title  = if (isPt) "Executar o teu código" else "Run your code",
                    body   = if (isPt)
                        "Volta ao VS Droid, abre ou cria um ficheiro .py ou .js e toca no botão ▶ na barra de ferramentas. O resultado aparece no painel do terminal abaixo do editor."
                    else
                        "Go back to VS Droid, open or create a .py or .js file, and tap the ▶ button in the toolbar. The output will appear in the terminal panel below the editor.",
                )
            }

            // Tip — Termux:API
            item {
                Card(
                    colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text  = if (isPt) "💡 Dica: Termux:API" else "💡 Tip: Termux:API",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text  = if (isPt)
                                "O Termux:API dá acesso à câmara, sensores, notificações do Android e muito mais:\n\n  pkg install termux-api"
                            else
                                "Termux:API gives your scripts access to Android camera, sensors, notifications, and more:\n\n  pkg install termux-api",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW,
                                            Uri.parse("https://f-droid.org/packages/com.termux.api/"))
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                            ),
                        ) {
                            Text(if (isPt) "Instalar Termux:API" else "Install Termux:API")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    number: String,
    title: String,
    body: String,
    command: String? = null,
    actionLabel: String? = null,
    actionUrl: String? = null,
    context: android.content.Context = LocalContext.current,
) {
    Card(
        shape    = MaterialTheme.shapes.large,
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment    = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape    = MaterialTheme.shapes.small,
                    color    = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text  = number,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
                Text(title, style = MaterialTheme.typography.titleSmall)
            }

            Text(body, style = MaterialTheme.typography.bodySmall)

            if (actionLabel != null && actionUrl != null) {
                Button(onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(actionUrl)))
                    }
                }) { Text(actionLabel) }
            }
        }
    }
}
