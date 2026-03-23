package com.vsdroid.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vsdroid.app.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class OnboardingStep(
    val titlePt: String,
    val titleEn: String,
    val descPt: String,
    val descEn: String,
    val iconEmoji: String,
    val actionPt: String? = null,
    val actionEn: String? = null,
)

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf(0) }
    var autoAdvance by remember { mutableStateOf(true) }

    val isPt = settings.language == "pt"

    val steps = listOf(
        OnboardingStep(
            titlePt = "Bem-vindo ao VS Droid",
            titleEn = "Welcome to VS Droid",
            descPt = "Seu editor de código portátil com IA. Programe em qualquer lugar, a qualquer momento.",
            descEn = "Your portable code editor with AI. Code anywhere, anytime.",
            iconEmoji = "👋",
        ),
        OnboardingStep(
            titlePt = "Linguagem de Algoritmos",
            titleEn = "Algorithm Language",
            descPt = "Escolha entre Pseudocódigo em Português ou Inglês. Você pode criar sua própria linguagem depois!",
            descEn = "Choose between Pseudocode in Portuguese or English. You can create your own language later!",
            iconEmoji = "📝",
            actionPt = "Escolher Linguagem",
            actionEn = "Choose Language",
        ),
        OnboardingStep(
            titlePt = "Criar Linguagem Personalizada",
            titleEn = "Custom Language Builder",
            descPt = "Crie sua própria linguagem de programação com ajuda da IA. Define-a com a sintaxe que preferir.",
            descEn = "Create your own programming language with AI help. Define it with your preferred syntax.",
            iconEmoji = "⚙️",
            actionPt = "Criar Linguagem",
            actionEn = "Create Language",
        ),
        OnboardingStep(
            titlePt = "Assistente IA",
            titleEn = "AI Assistant",
            descPt = "Receba sugestões de código e autocomplete inteligente. Usando modelos locais para máxima privacidade.",
            descEn = "Get code suggestions and smart autocomplete. Using local models for maximum privacy.",
            iconEmoji = "🤖",
        ),
        OnboardingStep(
            titlePt = "Começar",
            titleEn = "Get Started",
            descPt = "Você está pronto para começar a codificar! Divirta-se explorando todas as funcionalidades.",
            descEn = "You're ready to start coding! Have fun exploring all the features.",
            iconEmoji = "🚀",
        ),
    )

    LaunchedEffect(Unit) {
        // Auto-advance a alguns passos
        delay(3500) // Step 0 (welcome)
        if (autoAdvance && currentStep == 0) currentStep = 1
        delay(3500) // Step 1 (algorithm language)
        if (autoAdvance && currentStep == 1) currentStep = 2
        delay(3500) // Step 2 (custom language)
        if (autoAdvance && currentStep == 2) currentStep = 3
        delay(3500) // Step 3 (AI assistant)
        if (autoAdvance && currentStep == 3) currentStep = 4
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Progress indicator no topo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(steps.size) { index ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentStep) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
                if (index < steps.size - 1) {
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        }

        // Conteúdo do step
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
            ) { step ->
                val stepData = steps[step]
                val isPtLocal = isPt

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Emoji/Icon
                    Text(
                        text = stepData.iconEmoji,
                        fontSize = 64.sp,
                    )

                    // Title
                    Text(
                        text = if (isPtLocal) stepData.titlePt else stepData.titleEn,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )

                    // Description
                    Text(
                        text = if (isPtLocal) stepData.descPt else stepData.descEn,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp,
                    )

                    // Action button se aplicável
                    if (stepData.actionPt != null && stepData.actionEn != null) {
                        when (step) {
                            1 -> {
                                // Language selection step
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 32.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                vm.setAlgorithmLanguage("pt")
                                            }
                                            currentStep = 2
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(if (isPtLocal) "Português" else "Portuguese")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                vm.setAlgorithmLanguage("en")
                                            }
                                            currentStep = 2
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("English")
                                    }
                                }
                            }
                            2 -> {
                                // Custom language builder step
                                Button(
                                    onClick = {
                                        autoAdvance = false
                                        currentStep = 3
                                    },
                                    modifier = Modifier.fillMaxWidth(0.7f),
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(if (isPtLocal) stepData.actionPt else stepData.actionEn)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Skip button
            if (currentStep < steps.size - 1) {
                OutlinedButton(
                    onClick = { currentStep = steps.size - 1 },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (isPt) "Pular" else "Skip")
                }
            }

            // Next/Finish button
            Button(
                onClick = {
                    if (currentStep < steps.size - 1) {
                        autoAdvance = false
                        currentStep += 1
                    } else {
                        scope.launch {
                            vm.setHasViewedOnboarding(true)
                            vm.setOnboardingCompletedAt(System.currentTimeMillis())
                            onComplete()
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = if (currentStep == steps.size - 1)
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    )
                else
                    ButtonDefaults.buttonColors(),
            ) {
                if (currentStep == steps.size - 1) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                }
                Text(if (currentStep == steps.size - 1) {
                    if (isPt) "Começar" else "Start"
                } else {
                    if (isPt) "Próximo" else "Next"
                })
            }
        }
    }
}
