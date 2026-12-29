package com.nexus.ai.files

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class ZipManager(private val context: Context) {

    suspend fun listEntries(uri: Uri): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val list = mutableListOf<String>()
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zis ->
                    var entry: ZipEntry? = zis.nextEntry
                    while (entry != null) {
                        list.add(entry.name)
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }
            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun packProject(name: String, files: Map<String, String>): Result<File> =
        withContext(Dispatchers.IO) {
            try {
                val outDir = File(context.getExternalFilesDir(null), "archives").apply { mkdirs() }
                val archive = File(outDir, "$name.zip")
                ZipOutputStream(FileOutputStream(archive)).use { zos ->
                    files.forEach { (path, content) ->
                        zos.putNextEntry(ZipEntry(path))
                        zos.write(content.toByteArray(Charsets.UTF_8))
                        zos.closeEntry()
                    }
                }
                Result.success(archive)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
