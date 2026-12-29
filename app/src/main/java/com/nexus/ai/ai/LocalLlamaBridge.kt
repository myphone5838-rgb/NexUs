package com.nexus.ai.ai

import java.util.concurrent.atomic.AtomicBoolean

object LocalLlamaBridge {

    private val libraryLoaded = AtomicBoolean(false)
    @Volatile
    var lastLoadError: String? = null
        private set

    fun ensureLibraryLoaded(): Boolean {
        if (libraryLoaded.get()) return true
        return synchronized(this) {
            if (libraryLoaded.get()) return@synchronized true
            try {
                try {
                    System.loadLibrary("c++_shared")
                } catch (_: UnsatisfiedLinkError) {
                }
                System.loadLibrary("nexus_llama")
                libraryLoaded.set(true)
                lastLoadError = null
                true
            } catch (t: Throwable) {
                lastLoadError = "libnexus_llama.so yuklenemedi (arm64-v8a NDK derlemesi gerekli): ${t.message}"
                false
            }
        }
    }

    fun initBackend(): Boolean {
        if (!ensureLibraryLoaded()) return false
        return try {
            nativeInitBackend()
        } catch (t: Throwable) {
            lastLoadError = t.message
            false
        }
    }

    fun loadModel(
        modelPath: String,
        threads: Int = 4,
        contextSize: Int = 2048,
        gpuLayers: Int = 0
    ): Boolean {
        if (!ensureLibraryLoaded()) return false
        return try {
            val ok = nativeLoadModel(modelPath, threads, contextSize, gpuLayers)
            if (!ok) {
                lastLoadError = "JNI nativeLoadModel false dondu (llama.cpp kaynaklari veya GGUF dosyasi eksik olabilir)."
            } else {
                lastLoadError = null
            }
            ok
        } catch (t: Throwable) {
            lastLoadError = t.message
            false
        }
    }

    fun generate(prompt: String, maxTokens: Int = 256): Result<String> {
        if (!ensureLibraryLoaded()) {
            return Result.failure(
                IllegalStateException(lastLoadError ?: "libnexus_llama.so yuklenemedi.")
            )
        }
        return try {
            val out = nativeGenerate(prompt, maxTokens)
            if (out.startsWith("ERROR:")) {
                Result.failure(IllegalStateException(out.removePrefix("ERROR:").trim()))
            } else {
                Result.success(out)
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun unloadModel() {
        if (!libraryLoaded.get()) return
        try {
            nativeUnloadModel()
        } catch (_: Throwable) {
        }
    }

    private external fun nativeInitBackend(): Boolean
    private external fun nativeLoadModel(
        modelPath: String,
        threads: Int,
        contextSize: Int,
        gpuLayers: Int
    ): Boolean
    private external fun nativeGenerate(prompt: String, maxTokens: Int): String
    private external fun nativeUnloadModel()
}
