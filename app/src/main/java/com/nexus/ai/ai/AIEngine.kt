package com.nexus.ai.ai

import android.content.Context
import com.nexus.ai.data.ChatRepository

class AIEngine(
    context: Context,
    private val repository: ChatRepository,
    private val memoryManager: MemoryManager
) {
    private val remoteProvider = OpenAiCompatibleProvider()
    private val localProvider = LocalAI(context)

    suspend fun ask(userPrompt: String, sessionId: String = "main"): Result<String> {
        if (userPrompt.isBlank()) {
            return Result.failure(IllegalArgumentException("Boş komut gönderilemez."))
        }
        repository.appendMessage("user", userPrompt.trim(), sessionId)
        val history = repository.getHistory(sessionId)
        val config = repository.loadConfig()
        val memories = memoryManager.buildMemoryContext()

        val systemPrompt = buildString {
            append("Sen NEXUS AI çekirdeğisin. Kıdemli Android ve sistem mühendisi gibi yanıt ver. ")
            append("Yapılmamış hiçbir işlemi yapılmış gibi gösterme.")
            if (memories.isNotBlank()) {
                append("\nUzun süreli hafıza:\n$memories")
            }
        }

        val provider: AIProvider = if (config.useLocalModel) localProvider else remoteProvider
        val result = provider.complete(config, systemPrompt, history)

        result.onSuccess { reply ->
            repository.appendMessage("assistant", reply, sessionId)
        }.onFailure { err ->
            repository.appendMessage("assistant", "Hata: ${err.message}", sessionId)
        }
        return result
    }
}
