package com.vsdroid.app.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.ui.util.TermuxSetupNotifier
import com.vsdroid.app.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(
    onOpenEditor: () -> Unit,
    onOpenSettings: () -> Unit,
    onNewFile: (extension: String) -> Unit = {},
    modifier: Modifier = Modifier,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val outerPadding = if (compact) 12.dp else 16.dp
    val heroPadding = if (compact) 16.dp else 24.dp
    val cardMinWidth = if (compact) 132.dp else 156.dp

    var showLanguagePicker by remember { mutableStateOf(false) }
    if (showLanguagePicker) {
        LanguagePickerDialog(
            onSelect         = { lang ->
                showLanguagePicker = false
                TermuxSetupNotifier.notifyLanguageGuide(
                    context = context,
                    languageName = lang.name,
                    extension = lang.extension,
                    appLanguage = settings.language,
                )
                onNewFile(lang.extension)
            },
            onDismiss        = { showLanguagePicker = false },
            algorithmLanguage = settings.algorithmLanguage,
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "VS Droid",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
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
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // ── Hero banner ───────────────────────────────────────────────────
            item {
                HeroBanner(heroPadding = heroPadding)
            }

            // ── Quick actions ─────────────────────────────────────────────────
            item {
                Text(
                    text  = "Start",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QuickActionCard(
                        icon        = Icons.Default.Add,
                        label       = "New File",
                        description = "Create a new file",
                        onClick     = { showLanguagePicker = true },
                        modifier    = Modifier.widthIn(min = cardMinWidth),
                    )
                    QuickActionCard(
                        icon        = Icons.Default.FolderOpen,
                        label       = "Open Folder",
                        description = "Browse your storage",
                        onClick     = onOpenEditor,
                        modifier    = Modifier.widthIn(min = cardMinWidth),
                    )
                    QuickActionCard(
                        icon        = Icons.AutoMirrored.Filled.InsertDriveFile,
                        label       = "Open File",
                        description = "Pick a file to edit",
                        onClick     = onOpenEditor,
                        modifier    = Modifier.widthIn(min = cardMinWidth),
                    )
                }
            }

            // ── Feature highlights ────────────────────────────────────────────
            item {
                Text(
                    text  = "Features",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 24.sp,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FeatureRow("Syntax Highlighting", "Kotlin, Java, Python, JS, TS, Dart and 20+ languages")
                    FeatureRow("Multi-Tab Editor",    "Work on multiple files simultaneously")
                    FeatureRow("File Explorer",       "Full access to your device storage")
                    FeatureRow("Material 3 Expressive", "Dynamic color, spring animations and bold design")
                    FeatureRow("Editor Toolbar",      "Touch-friendly toolbar for editing without a keyboard")
                }
            }
        }
    }
}

@Composable
private fun HeroBanner(heroPadding: androidx.compose.ui.unit.Dp) {
    Card(
        shape  = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(heroPadding),
        ) {
            Text(
                text  = "Welcome to",
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 24.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            )
            Text(
                text       = "VS Droid",
                style      = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color      = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = "v1.0-Alperce brings a faster startup, improved runtime setup, and open-source AI presets.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
            )
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(
                onClick = {},
                shape   = MaterialTheme.shapes.large,
            ) {
                Text("Version v1.0-Alperce")
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val cardPadding = if (compact) 12.dp else 16.dp
    val iconSize = if (compact) 28.dp else 32.dp

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue    = if (pressed) 0.93f else 1f,
        animationSpec  = spring(stiffness = Spring.StiffnessMediumLow),
        label          = "cardScale",
    )

    Card(
        shape   = MaterialTheme.shapes.large,
        colors  = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        modifier = modifier
            .scale(scale)
            .clickable(
                onClick = onClick,
            ),
    ) {
        Column(modifier = Modifier.padding(cardPadding)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(iconSize),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text  = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 20.sp,
                ),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text  = description,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun FeatureRow(title: String, subtitle: String) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .background(
                    color  = MaterialTheme.colorScheme.primary,
                    shape  = MaterialTheme.shapes.small,
                ),
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text  = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 20.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text  = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── Language picker ────────────────────────────────────────────────────────────

private data class LanguageDef(val name: String, val extension: String, val color: Color)

private val LANGUAGES = listOf(
    LanguageDef("Kotlin",     ".kt",   Color(0xFF7F52FF)),
    LanguageDef("Java",       ".java", Color(0xFFED8B00)),
    LanguageDef("Python",     ".py",   Color(0xFF3572A5)),
    LanguageDef("JavaScript", ".js",   Color(0xFFF1C21B)),
    LanguageDef("TypeScript", ".ts",   Color(0xFF3178C6)),
    LanguageDef("Dart",       ".dart", Color(0xFF00B4AB)),
    LanguageDef("HTML",       ".html", Color(0xFFE34F26)),
    LanguageDef("CSS",        ".css",  Color(0xFF1572B6)),
    LanguageDef("Rust",       ".rs",   Color(0xFFDEA584)),
    LanguageDef("Go",         ".go",   Color(0xFF00ADD8)),
    LanguageDef("C++",        ".cpp",  Color(0xFF00599C)),
    LanguageDef("C",          ".c",    Color(0xFF6B8E23)),
    LanguageDef("Shell",      ".sh",   Color(0xFF89E051)),
    LanguageDef("JSON",       ".json", Color(0xFF999999)),
    LanguageDef("XML",        ".xml",  Color(0xFF0060AC)),
    LanguageDef("Markdown",   ".md",   Color(0xFF083FA1)),
    LanguageDef("SQL",        ".sql",  Color(0xFFE38C00)),
    LanguageDef("YAML",       ".yml",  Color(0xFFCB171E)),
    LanguageDef("Plain Text", ".txt",  Color(0xFF888888)),
)

private val PSEUDOCODE_LANGS = listOf(
    LanguageDef("Pseudocódigo PT", ".alg",  Color(0xFF00897B)),
    LanguageDef("Pseudocode EN",   ".algo", Color(0xFF1565C0)),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePickerDialog(
    onSelect: (LanguageDef) -> Unit,
    onDismiss: () -> Unit,
    algorithmLanguage: String = "en",
) {
    // Determine which pseudocode entry to highlight (the one matching the current setting)
    val highlightedPseudo = if (algorithmLanguage == "pt") ".alg" else ".algo"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New File — Choose Language") },
        text = {
            androidx.compose.foundation.lazy.LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.heightIn(max = 480.dp),
            ) {
                // ── Pseudocode section (always at top) ──────────────────
                item {
                    Text(
                        text = if (algorithmLanguage == "pt") "Pseudocódigo" else "Pseudocode",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = androidx.compose.ui.Modifier.padding(bottom = 4.dp),
                    )
                }
                item {
                    LazyVerticalGrid(
                        columns               = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                        modifier              = Modifier.heightIn(max = 120.dp),
                        userScrollEnabled     = false,
                    ) {
                        PSEUDOCODE_LANGS.forEach { lang ->
                            item {
                                val isActive = lang.extension == highlightedPseudo
                                Card(
                                    onClick = { onSelect(lang) },
                                    shape   = MaterialTheme.shapes.medium,
                                    colors  = CardDefaults.cardColors(
                                        containerColor = if (isActive)
                                            lang.color.copy(alpha = 0.30f)
                                        else
                                            lang.color.copy(alpha = 0.12f),
                                    ),
                                    border = if (isActive)
                                        androidx.compose.foundation.BorderStroke(1.5.dp, lang.color)
                                    else null,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                    ) {
                                        Text(
                                            text       = lang.extension,
                                            style      = MaterialTheme.typography.labelSmall,
                                            color      = lang.color,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text      = lang.name,
                                            style     = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            maxLines  = 2,
                                        )
                                        if (isActive) {
                                            Text(
                                                text  = "★",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = lang.color,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // ── Divider ──────────────────────────────────────────────
                item {
                    androidx.compose.material3.HorizontalDivider()
                }
                item {
                    Text(
                        text = if (algorithmLanguage == "pt") "Linguagens de Programação" else "Programming Languages",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = androidx.compose.ui.Modifier.padding(bottom = 4.dp),
                    )
                }
                // ── All other languages ───────────────────────────────────
                item {
                    LazyVerticalGrid(
                        columns               = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement   = Arrangement.spacedBy(8.dp),
                        modifier              = Modifier.heightIn(max = 600.dp),
                        userScrollEnabled     = false,
                    ) {
                        LANGUAGES.forEach { lang ->
                            item {
                                Card(
                                    onClick = { onSelect(lang) },
                                    shape   = MaterialTheme.shapes.medium,
                                    colors  = CardDefaults.cardColors(
                                        containerColor = lang.color.copy(alpha = 0.15f),
                                    ),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                    ) {
                                        Text(
                                            text       = lang.extension,
                                            style      = MaterialTheme.typography.labelSmall,
                                            color      = lang.color,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text      = lang.name,
                                            style     = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center,
                                            maxLines  = 1,
                                            overflow  = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        shape         = MaterialTheme.shapes.extraLarge,
    )
}
