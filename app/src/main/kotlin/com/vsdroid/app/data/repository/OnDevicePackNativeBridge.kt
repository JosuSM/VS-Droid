package com.vsdroid.app.data.repository

object OnDevicePackNativeBridge {

    private val loaded: Boolean by lazy {
        runCatching {
            System.loadLibrary("vsdroid_llama")
            true
        }.getOrDefault(false)
    }

    @Volatile
    private var sessionHandle: Long = 0L

    fun generate(
        modelPath: String,
        prompt: String,
        maxTokens: Int,
        temperature: Float,
    ): String? {
        if (!loaded) return null
        return runCatching {
            if (sessionHandle == 0L) {
                sessionHandle = nativeInit(modelPath)
            }
            if (sessionHandle == 0L) return null
            nativeGenerate(sessionHandle, prompt, maxTokens, temperature)
        }.getOrNull()
    }

    fun release() {
        if (!loaded) return
        val h = sessionHandle
        if (h != 0L) {
            runCatching { nativeRelease(h) }
            sessionHandle = 0L
        }
    }

    private external fun nativeInit(modelPath: String): Long
    private external fun nativeGenerate(session: Long, prompt: String, maxTokens: Int, temperature: Float): String
    private external fun nativeRelease(session: Long)
}
