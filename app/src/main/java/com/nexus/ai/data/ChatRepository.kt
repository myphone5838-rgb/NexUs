package com.nexus.ai.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class ProviderConfig(
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val useLocalModel: Boolean,
    val localModelPath: String = ""
)

class ChatRepository(context: Context) {

    private val db = NexusDatabase.get(context)
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val vault = EncryptedSharedPreferences.create(
        context,
        "nexus_key_vault",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun observeMessages(sessionId: String = "main"): Flow<List<ChatMessageEntity>> =
        db.messageDao().observeMessages(sessionId)

    suspend fun getHistory(sessionId: String = "main"): List<ChatMessageEntity> =
        withContext(Dispatchers.IO) {
            db.messageDao().getMessagesSync(sessionId)
        }

    suspend fun appendMessage(role: String, content: String, sessionId: String = "main") =
        withContext(Dispatchers.IO) {
            db.messageDao().insert(
                ChatMessageEntity(sessionId = sessionId, role = role, content = content)
            )
        }

    suspend fun clearSession(sessionId: String = "main") =
        withContext(Dispatchers.IO) {
            db.messageDao().clearSession(sessionId)
        }

    fun saveConfig(config: ProviderConfig) {
        vault.edit()
            .putString("base_url", config.baseUrl.trim().ifEmpty { "https://api.openai.com/v1" })
            .putString("api_key", config.apiKey.trim())
            .putString("model", config.model.trim().ifEmpty { "gpt-4o-mini" })
            .putBoolean("use_local", config.useLocalModel)
            .putString("local_model_path", config.localModelPath.trim())
            .apply()
    }

    fun loadConfig(): ProviderConfig = ProviderConfig(
        baseUrl = vault.getString("base_url", "https://api.openai.com/v1") ?: "https://api.openai.com/v1",
        apiKey = vault.getString("api_key", "") ?: "",
        model = vault.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini",
        useLocalModel = vault.getBoolean("use_local", false),
        localModelPath = vault.getString("local_model_path", "") ?: ""
    )
}
