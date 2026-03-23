package com.vsdroid.app.data.repository

import com.vsdroid.app.data.model.ChatMessage
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local model-pack engine backed by JNI bridge.
 * Falls back to built-in assistant if native engine is unavailable.
 */
@Singleton
class OnDevicePackEngine @Inject constructor(
    private val modelPackRepo: AiModelPackRepository,
) {

    fun reply(systemPrompt: String, messages: List<ChatMessage>, lang: String = "en"): String {
        val prompt = buildString {
            append(systemPrompt)
            append("\n\n")
            messages.forEach {
                append(it.role.name)
                append(": ")
                append(it.content)
                append("\n")
            }
        }

        val modelPath = modelPackRepo.activeModelAbsolutePath()
        val nativeOutput = OnDevicePackNativeBridge.generate(
            modelPath = modelPath,
            prompt = prompt,
            maxTokens = 384,
            temperature = 0.35f,
        )

        val cleanedOutput = nativeOutput?.let { sanitizeNativeOutput(it, prompt, systemPrompt) }

        return if (!cleanedOutput.isNullOrBlank()) {
            cleanedOutput
        } else {
            val intro = if (lang == "pt") {
                "[Modo Model Pack ativo] Motor JNI indisponivel; a usar fallback local.\n"
            } else {
                "[Model Pack mode active] JNI engine unavailable; using local fallback.\n"
            }
            intro + OnDeviceAssistant.reply(systemPrompt, messages, lang)
        }
    }

    private fun sanitizeNativeOutput(raw: String, prompt: String, systemPrompt: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return ""

        val isLegacyDebugResponse = trimmed.startsWith("[JNI model-pack]") ||
            trimmed.contains("Loaded GGUF model and generated a local response")
        val echoesPrompt = trimmed.contains(systemPrompt.take(40)) ||
            trimmed.contains("USER:") ||
            trimmed.contains("ASSISTANT:") ||
            trimmed.contains(prompt.take(80))

        if (isLegacyDebugResponse || echoesPrompt) return ""

        return trimmed
    }
}
