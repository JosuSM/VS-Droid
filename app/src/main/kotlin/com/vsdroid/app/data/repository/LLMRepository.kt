package com.vsdroid.app.data.repository

import com.vsdroid.app.data.model.AppSettings
import com.vsdroid.app.data.model.ChatMessage
import com.vsdroid.app.data.model.ChatRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LLMRepository @Inject constructor(
    private val modelPackRepo: AiModelPackRepository,
    private val onDevicePackEngine: OnDevicePackEngine,
) {

    /**
     * Streams a chat completion from an OpenAI-compatible API.
     * Works with Groq, Ollama, OpenAI, DeepSeek hosted APIs, etc.
     */
    suspend fun streamChat(
        messages: List<ChatMessage>,
        systemPrompt: String,
        settings: AppSettings,
        onToken: suspend (String) -> Unit,
        onDone: suspend () -> Unit,
        onError: suspend (String) -> Unit,
    ) = withContext(Dispatchers.IO) {
        if (settings.aiRuntimeMode == "lite" || isOnDeviceMode(settings.llmBaseUrl)) {
            val response = OnDeviceAssistant.reply(systemPrompt, messages, settings.language)
            onToken(response)
            onDone()
            return@withContext
        }

        if (settings.aiRuntimeMode == "model-pack") {
            if (!modelPackRepo.hasActiveModelPack()) {
                onError("No active model pack found. Open Settings -> AI Assistant, download and activate a .gguf pack.")
                return@withContext
            }
            val response = onDevicePackEngine.reply(systemPrompt, messages, settings.language)
            onToken(response)
            onDone()
            return@withContext
        }

        if (settings.llmBaseUrl.isBlank()) {
            onError("No AI endpoint configured. Set one in Settings → AI Assistant.")
            return@withContext
        }
        runCatching {
            val conn = openConnection(settings, endpoint = "chat/completions")
            conn.setRequestProperty("Accept", "text/event-stream")

            val msgArray = buildMessageArray(systemPrompt, messages)
            val body = JSONObject().apply {
                put("model", settings.llmModel)
                put("messages", msgArray)
                put("stream", true)
                put("temperature", 0.35)
                put("max_tokens", 2048)
            }.toString()

            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

            if (conn.responseCode !in 200..299) {
                val err = conn.errorStream?.bufferedReader()?.readText() ?: "HTTP ${conn.responseCode}"
                onError("API error ${conn.responseCode}: ${parseApiError(err)}")
                return@withContext
            }

            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val raw = line!!.trim()
                    if (!raw.startsWith("data:")) continue
                    val data = raw.removePrefix("data:").trim()
                    if (data == "[DONE]") break
                    runCatching {
                        val delta = JSONObject(data)
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("delta")
                        val token = delta.optString("content", "")
                        if (token.isNotEmpty()) onToken(token)
                    }
                }
            }
            onDone()
        }.onFailure { e ->
            val loopbackHint = if (isLoopbackBaseUrl(settings.llmBaseUrl)) {
                " Endpoint ${settings.llmBaseUrl} is local to the phone; if your model runs on PC, use PC LAN IP (example: http://192.168.x.x:11434/v1)."
            } else {
                ""
            }
            onError((e.message ?: "Unexpected error") + loopbackHint)
        }
    }

    /**
     * Requests a short code completion (non-streaming). Returns a suggestion string.
     */
    suspend fun complete(
        codeContext: String,
        language: String,
        settings: AppSettings,
    ): String? = withContext(Dispatchers.IO) {
        if (settings.aiRuntimeMode != "api") return@withContext null
        if (isOnDeviceMode(settings.llmBaseUrl)) return@withContext null
        if (settings.llmBaseUrl.isBlank()) return@withContext null
        runCatching {
            val conn = openConnection(settings, endpoint = "chat/completions")

            val msgArray = JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", "You are a $language autocomplete engine. Output ONLY the next token or short code snippet (max 30 chars). No explanation, no markdown fences.")
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", codeContext.takeLast(400))
                })
            }
            val body = JSONObject().apply {
                put("model", settings.llmModel)
                put("messages", msgArray)
                put("stream", false)
                put("temperature", 0.05)
                put("max_tokens", 50)
            }.toString()

            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode !in 200..299) return@withContext null

            JSONObject(conn.inputStream.bufferedReader().readText())
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .optString("content")
                .trim()
                .takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun openConnection(settings: AppSettings, endpoint: String): HttpURLConnection {
        val baseUrl = settings.llmBaseUrl.trimEnd('/')
        val conn = URL("$baseUrl/$endpoint").openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        if (settings.llmApiKey.isNotBlank()) {
            conn.setRequestProperty("Authorization", "Bearer ${settings.llmApiKey}")
        }
        conn.doOutput = true
        conn.connectTimeout = 15_000
        conn.readTimeout    = 60_000
        return conn
    }

    private fun buildMessageArray(systemPrompt: String, messages: List<ChatMessage>): JSONArray {
        return JSONArray().apply {
            put(JSONObject().apply {
                put("role", "system")
                put("content", systemPrompt)
            })
            messages.forEach { msg ->
                put(JSONObject().apply {
                    put("role", if (msg.role == ChatRole.USER) "user" else "assistant")
                    // Strip streaming flag and include full content
                    put("content", msg.content)
                })
            }
        }
    }

    private fun parseApiError(body: String): String = runCatching {
        JSONObject(body).optJSONObject("error")?.optString("message") ?: body
    }.getOrDefault(body)

    private fun isLoopbackBaseUrl(baseUrl: String): Boolean {
        return runCatching {
            val host = URI(baseUrl).host?.lowercase() ?: return@runCatching false
            host == "127.0.0.1" || host == "localhost"
        }.getOrDefault(false)
    }

    private fun isOnDeviceMode(baseUrl: String): Boolean {
        return baseUrl.trim().equals("local://on-device", ignoreCase = true)
    }
}
