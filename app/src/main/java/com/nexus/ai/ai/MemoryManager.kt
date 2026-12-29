package com.nexus.ai.ai

import android.content.Context
import com.nexus.ai.data.MemoryEntryEntity
import com.nexus.ai.data.NexusDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MemoryManager(context: Context) {

    private val dao = NexusDatabase.get(context).memoryDao()

    fun observeMemories(): Flow<List<MemoryEntryEntity>> = dao.observeMemories()

    suspend fun remember(key: String, value: String) = withContext(Dispatchers.IO) {
        if (key.isNotBlank() && value.isNotBlank()) {
            dao.upsert(MemoryEntryEntity(key = key.trim(), value = value.trim()))
        }
    }

    suspend fun buildMemoryContext(): String = withContext(Dispatchers.IO) {
        val items = dao.getAllSync()
        if (items.isEmpty()) return@withContext ""
        items.joinToString(separator = "\n") { "- ${it.key}: ${it.value}" }
    }
}
