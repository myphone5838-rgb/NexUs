package com.nexus.ai.ai

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.nexus.ai.data.ChatMessageEntity
import com.nexus.ai.data.ProviderConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class LocalRuntimeProfile(
    val availableRamGb: Double,
    val batteryTempC: Float,
    val recommendedQuantization: String,
    val isModelFileReady: Boolean,
    val nativeBackendReady: Boolean,
    val loadedModelPath: String?,
    val bridgeError: String?
)

class LocalAI(private val context: Context) : AIProvider {

    @Volatile
    private var loadedModelPath: String? = null

    fun inspectProfile(modelPath: String? = loadedModelPath): LocalRuntimeProfile {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val availGb = mem.availMem / (1024.0 * 1024.0 * 1024.0)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tempC = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f

        val quant = when {
            availGb >= 8.0 -> "Q4_K_M (7B-14B GGUF)"
            availGb >= 4.0 -> "Q4_K_M (3B-7B GGUF)"
            else -> "Q4_0 (1B-3B GGUF)"
        }
        val activePath = modelPath ?: loadedModelPath
        val fileReady = !activePath.isNullOrBlank() && File(activePath).exists()
        val backendReady = LocalLlamaBridge.ensureLibraryLoaded() && LocalLlamaBridge.initBackend()

        return LocalRuntimeProfile(
            availableRamGb = availGb,
            batteryTempC = tempC,
            recommendedQuantization = quant,
            isModelFileReady = fileReady,
            nativeBackendReady = backendReady,
            loadedModelPath = loadedModelPath,
            bridgeError = LocalLlamaBridge.lastLoadError
        )
    }

    suspend fun loadGgufModel(
        modelPath: String,
        threads: Int = Runtime.getRuntime().availableProcessors().coerceIn(2, 8),
        contextSize: Int = 2048,
        gpuLayers: Int = 0
    ): Result<String> = withContext(Dispatchers.IO) {
        val file = File(modelPath)
        if (!file.exists() || !file.isFile) {
            return@withContext Result.failure(IllegalArgumentException("GGUF dosyasi bulunamadi: $modelPath"))
        }
        val ok = LocalLlamaBridge.loadModel(
            modelPath = file.absolutePath,
            threads = threads,
            contextSize = contextSize,
            gpuLayers = gpuLayers
        )
        if (ok) {
            loadedModelPath = file.absolutePath
            Result.success("Model yuklendi: ${file.name}")
        } else {
            Result.failure(
                IllegalStateException(
                    LocalLlamaBridge.lastLoadError
                        ?: "Model yuklenemedi. app/src/main/cpp/llama.cpp kaynaklari ve NDK derlemesi gerekli."
                )
            )
        }
    }

    fun unloadGgufModel() {
        LocalLlamaBridge.unloadModel()
        loadedModelPath = null
    }

    override suspend fun complete(
        config: ProviderConfig,
        systemPrompt: String,
        history: List<ChatMessageEntity>
    ): Result<String> = withContext(Dispatchers.IO) {
        val profile = inspectProfile()
        if (profile.batteryTempC >= 43f) {
            return@withContext Result.failure(
                IllegalStateException("Cihaz sicakligi yuksek (${profile.batteryTempC} C). Yerel inference durduruldu.")
            )
        }

        val targetPath = config.localModelPath.trim()
        if (targetPath.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Yerel GGUF model yolu bos. Ayarlar ekranindan .gguf dosyasini secin.")
            )
        }

        if (loadedModelPath != targetPath) {
            val loadRes = loadGgufModel(targetPath)
            if (loadRes.isFailure) {
                return@withContext Result.failure(loadRes.exceptionOrNull()!!)
            }
        }

        val prompt = buildString {
            appendLine("[SYSTEM] $systemPrompt")
            history.takeLast(12).forEach { msg ->
                appendLine("[${msg.role.uppercase()}] ${msg.content}")
            }
            append("[ASSISTANT] ")
        }

        LocalLlamaBridge.generate(prompt = prompt, maxTokens = 256)
    }
}
