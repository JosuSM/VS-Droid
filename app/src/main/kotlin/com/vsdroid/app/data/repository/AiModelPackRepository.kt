package com.vsdroid.app.data.repository

import android.app.DownloadManager
import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiModelPackRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    data class ModelPackResolution(
        val url: String,
        val fileName: String,
        val source: String,
        val estimatedBytes: Long?,
    )

    data class DeviceCompatibility(
        val compatible: Boolean,
        val ramGb: Double,
        val freeGb: Double,
        val requiredRamGb: Int,
        val requiredFreeGb: Int,
        val message: String,
    )

    data class DownloadSnapshot(
        val status: Int,
        val reason: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val percent: Int?,
    )

    private data class ModelCandidate(
        val repoId: String,
        val preferredTokens: List<String>,
        val fallbackFileName: String,
    )

    private val presetCandidates: Map<String, List<ModelCandidate>> = mapOf(
        "qwen2.5-coder:7b" to listOf(
            ModelCandidate(
                repoId = "Qwen/Qwen2.5-Coder-7B-Instruct-GGUF",
                preferredTokens = listOf("q4_k_m", "q5_k_m", "q4_0"),
                fallbackFileName = "qwen2.5-coder-7b-instruct-q4_k_m.gguf",
            ),
            ModelCandidate(
                repoId = "bartowski/Qwen2.5-Coder-7B-Instruct-GGUF",
                preferredTokens = listOf("q4_k_m", "q5_k_m", "q4_0"),
                fallbackFileName = "Qwen2.5-Coder-7B-Instruct-Q4_K_M.gguf",
            ),
        ),
        "deepseek-coder:6.7b" to listOf(
            ModelCandidate(
                repoId = "TheBloke/deepseek-coder-6.7B-instruct-GGUF",
                preferredTokens = listOf("q4_k_m", "q5_k_m", "q4_0"),
                fallbackFileName = "deepseek-coder-6.7b-instruct.Q4_K_M.gguf",
            ),
        ),
        "deepseek-r1:1.5b" to listOf(
            ModelCandidate(
                repoId = "unsloth/DeepSeek-R1-Distill-Qwen-1.5B-GGUF",
                preferredTokens = listOf("q4_k_m", "q5_k_m", "q4_0"),
                fallbackFileName = "DeepSeek-R1-Distill-Qwen-1.5B-Q4_K_M.gguf",
            ),
            ModelCandidate(
                repoId = "bartowski/DeepSeek-R1-Distill-Qwen-1.5B-GGUF",
                preferredTokens = listOf("q4_k_m", "q5_k_m", "q4_0"),
                fallbackFileName = "DeepSeek-R1-Distill-Qwen-1.5B-Q4_K_M.gguf",
            ),
        ),
    )

    fun enqueueDownload(url: String, fileName: String): Long {
        val req = DownloadManager.Request(Uri.parse(url))
            .setTitle("VS Droid AI Model Pack")
            .setDescription(fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        return dm.enqueue(req)
    }

    fun checkCompatibility(requiredRamGb: Int = 6, requiredFreeGb: Int = 4): DeviceCompatibility {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)

        val dataDir = context.filesDir
        val stat = StatFs(dataDir.absolutePath)
        val freeBytes = stat.availableBytes.toDouble()
        val freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0)

        val compatible = totalRamGb >= requiredRamGb && freeGb >= requiredFreeGb
        val message = if (compatible) {
            "Compatible: RAM %.1f GB, free %.1f GB".format(totalRamGb, freeGb)
        } else {
            "Insufficient resources: RAM %.1f/%.0f GB, free %.1f/%.0f GB".format(
                totalRamGb,
                requiredRamGb.toDouble(),
                freeGb,
                requiredFreeGb.toDouble(),
            )
        }

        return DeviceCompatibility(
            compatible = compatible,
            ramGb = totalRamGb,
            freeGb = freeGb,
            requiredRamGb = requiredRamGb,
            requiredFreeGb = requiredFreeGb,
            message = message,
        )
    }

    fun queryDownload(downloadId: Long): DownloadSnapshot? {
        if (downloadId <= 0L) return null
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = dm.query(DownloadManager.Query().setFilterById(downloadId))
        cursor.use {
            if (it == null || !it.moveToFirst()) return null
            val status = it.getInt(it.getColumnIndex(DownloadManager.COLUMN_STATUS))
            val reasonCol = it.getColumnIndex(DownloadManager.COLUMN_REASON)
            val downloadedCol = it.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val totalCol = it.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val reason = if (reasonCol >= 0) it.getInt(reasonCol) else 0
            val downloaded = if (downloadedCol >= 0) it.getLong(downloadedCol) else 0L
            val total = if (totalCol >= 0) it.getLong(totalCol) else -1L
            val percent = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else null
            return DownloadSnapshot(status, reason, downloaded, total, percent)
        }
    }

    fun describeStatus(downloadId: Long, fileName: String): String {
        if (hasActiveModelPack()) {
            return "Active model pack ready"
        }
        if (downloadId <= 0L) {
            return if (downloadedFile(fileName).exists()) "Downloaded (activate pending)" else "No download started"
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = dm.query(DownloadManager.Query().setFilterById(downloadId))
        cursor.use {
            if (it == null || !it.moveToFirst()) return "Download not found"
            val status = it.getInt(it.getColumnIndex(DownloadManager.COLUMN_STATUS))
            val reasonCol = it.getColumnIndex(DownloadManager.COLUMN_REASON)
            val downloadedCol = it.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val totalCol = it.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            val reason = if (reasonCol >= 0) it.getInt(reasonCol) else 0
            val downloaded = if (downloadedCol >= 0) it.getLong(downloadedCol) else 0L
            val total = if (totalCol >= 0) it.getLong(totalCol) else -1L
            val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else null
            return when (status) {
                DownloadManager.STATUS_PENDING -> "Pending"
                DownloadManager.STATUS_RUNNING -> if (pct != null) "Downloading $pct%" else "Downloading"
                DownloadManager.STATUS_PAUSED -> "Paused (reason $reason)"
                DownloadManager.STATUS_SUCCESSFUL -> "Downloaded (activate pending)"
                DownloadManager.STATUS_FAILED -> "Failed (reason $reason)"
                else -> "Unknown"
            }
        }
    }

    fun activateDownloadedPack(fileName: String): Boolean {
        return try {
            val src = downloadedFile(fileName)
            if (!src.exists()) return false
            val dst = activeModelFile()
            dst.parentFile?.mkdirs()
            src.copyTo(dst, overwrite = true)
            dst.exists() && dst.length() > 0L
        } catch (e: Exception) {
            android.util.Log.e("ModelPackRepo", "Error activating model pack: ${e.message}", e)
            false
        }
    }

    fun hasActiveModelPack(): Boolean {
        val active = activeModelFile()
        return active.exists() && active.length() > 0L
    }

    fun activeModelAbsolutePath(): String = activeModelFile().absolutePath

    suspend fun resolveModelPackFor(modelId: String): ModelPackResolution = withContext(Dispatchers.IO) {
        val normalized = modelId.trim().lowercase()
        val candidates = presetCandidates[normalized]
        if (candidates.isNullOrEmpty()) {
            return@withContext ModelPackResolution(
                url = "",
                fileName = "",
                source = "No auto source for model: $modelId",
                estimatedBytes = null,
            )
        }

        for (candidate in candidates) {
            val remote = fetchPreferredGgufFile(candidate.repoId, candidate.preferredTokens)
            if (remote != null) {
                return@withContext ModelPackResolution(
                    url = huggingFaceResolveUrl(candidate.repoId, remote.fileName),
                    fileName = remote.fileName,
                    source = "Auto-fetched from ${candidate.repoId}",
                    estimatedBytes = remote.sizeBytes,
                )
            }
        }

        val fallback = candidates.first()
        return@withContext ModelPackResolution(
            url = huggingFaceResolveUrl(fallback.repoId, fallback.fallbackFileName),
            fileName = fallback.fallbackFileName,
            source = "Fallback for ${fallback.repoId}",
            estimatedBytes = null,
        )
    }

    private fun downloadedFile(fileName: String): File {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        return File(dir, fileName)
    }

    private fun activeModelFile(): File {
        return File(File(context.filesDir, "models"), "active.gguf")
    }

    private fun huggingFaceResolveUrl(repoId: String, fileName: String): String {
        val encodedName = Uri.encode(fileName)
        return "https://huggingface.co/$repoId/resolve/main/$encodedName?download=true"
    }

    private data class RemoteGgufFile(
        val fileName: String,
        val sizeBytes: Long?,
    )

    private fun fetchPreferredGgufFile(repoId: String, preferredTokens: List<String>): RemoteGgufFile? {
        val endpoint = "https://huggingface.co/api/models/$repoId"
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 7000
            setRequestProperty("Accept", "application/json")
        }

        return try {
            val code = conn.responseCode
            if (code !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val siblings = json.optJSONArray("siblings") ?: return null

            val files = mutableListOf<RemoteGgufFile>()
            for (i in 0 until siblings.length()) {
                val item = siblings.optJSONObject(i) ?: continue
                val fileName = item.optString("rfilename")
                if (fileName.lowercase().endsWith(".gguf")) {
                    val size = if (item.has("size")) item.optLong("size", -1L).takeIf { it > 0L } else null
                    files += RemoteGgufFile(fileName = fileName, sizeBytes = size)
                }
            }
            if (files.isEmpty()) return null

            val lowerTokens = preferredTokens.map { it.lowercase() }
            files.firstOrNull { f ->
                val n = f.fileName.lowercase()
                lowerTokens.any { token -> n.contains(token) }
            } ?: files.first()
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }
}
