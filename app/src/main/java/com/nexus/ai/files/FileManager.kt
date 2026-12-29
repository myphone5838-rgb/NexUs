package com.nexus.ai.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class FileManager(private val context: Context) {

    private val workspaceDir: File
        get() = File(context.filesDir, "workspace").apply { mkdirs() }

    val modelsDir: File
        get() = File(context.filesDir, "models").apply { mkdirs() }

    suspend fun writeFile(relativePath: String, content: String): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val target = File(workspaceDir, relativePath)
                target.parentFile?.mkdirs()
                target.writeText(content, Charsets.UTF_8)
                Result.success(target)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun readFile(relativePath: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val target = File(workspaceDir, relativePath)
            if (!target.exists()) return@withContext Result.failure(IllegalArgumentException("Dosya bulunamadi."))
            Result.success(target.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importGgufFromUri(uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            val displayName = resolveDisplayName(uri) ?: "model_${System.currentTimeMillis()}.gguf"
            val safeName = if (displayName.lowercase().endsWith(".gguf")) displayName else "$displayName.gguf"
            val dest = File(modelsDir, safeName)

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(1024 * 64)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            } ?: return@withContext Result.failure(IllegalStateException("Secilen GGUF dosyasi acilamadi."))

            if (!dest.exists() || dest.length() == 0L) {
                return@withContext Result.failure(IllegalStateException("GGUF dosyasi bos veya kopyalanamadi."))
            }
            Result.success(dest)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun listImportedModels(): List<File> {
        return modelsDir.listFiles()
            ?.filter { it.isFile && it.name.lowercase().endsWith(".gguf") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    private fun resolveDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment
    }
}
