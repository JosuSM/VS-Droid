package com.vsdroid.app.data.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileRepository @Inject constructor() {

    suspend fun readFile(file: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching { file.readText() }
    }

    suspend fun writeFile(file: File, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { file.writeText(content) }
    }

    suspend fun createFile(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            File(parent, name).also { newFile ->
                check(!newFile.exists()) { "File already exists: ${newFile.absolutePath}" }
                newFile.createNewFile()
            }
        }
    }

    suspend fun createDirectory(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            File(parent, name).also { dir ->
                check(!dir.exists()) { "Directory already exists: ${dir.absolutePath}" }
                dir.mkdirs()
            }
        }
    }

    suspend fun deleteFile(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching { file.deleteRecursively(); Unit }
    }

    suspend fun renameFile(file: File, newName: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(file.parent, newName)
            check(!dest.exists()) { "A file named $newName already exists here" }
            check(file.renameTo(dest)) { "Rename failed" }
            dest
        }
    }

    fun listDirectory(dir: File): List<File> =
        dir.listFiles()
            ?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            ?: emptyList()
}
