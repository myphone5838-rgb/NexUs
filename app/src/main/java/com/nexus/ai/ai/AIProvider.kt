package com.nexus.ai.ai

import com.nexus.ai.data.ChatMessageEntity
import com.nexus.ai.data.ProviderConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

interface AIProvider {
    suspend fun complete(
        config: ProviderConfig,
        systemPrompt: String,
        history: List<ChatMessageEntity>
    ): Result<String>
}

class OpenAiCompatibleProvider : AIProvider {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun complete(
        config: ProviderConfig,
        systemPrompt: String,
        history: List<ChatMessageEntity>
    ): Result<String> = withContext(Dispatchers.IO) {
        if (config.apiKey.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("API anahtarı boş. Ayarlar ekranından Keystore'a kaydedin.")
            )
        }
        try {
            val messages = JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
                history.takeLast(20).forEach { item ->
                    put(JSONObject().put("role", item.role).put("content", item.content))
                }
            }
            val payload = JSONObject()
                .put("model", config.model)
                .put("messages", messages)
                .put("temperature", 0.3)

            val url = config.baseUrl.trimEnd('/') + "/chat/completions"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer ${config.apiKey}")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(RuntimeException("API Hatası ${resp.code}: $raw"))
                }
                val reply = JSONObject(raw)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                Result.success(reply)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
