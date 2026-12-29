#include <jni.h>
#include <android/log.h>
#include <mutex>
#include <string>
#include <cstring>

#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
#include "llama.h"
#endif

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "NEXUS_LLAMA", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "NEXUS_LLAMA", __VA_ARGS__)

namespace {
std::mutex g_mutex;

#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
llama_model* g_model = nullptr;
llama_context* g_ctx = nullptr;
#endif

std::string g_loaded_path;
bool g_backend_initialized = false;
}

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_nexus_ai_ai_LocalLlamaBridge_nativeInitBackend(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
    if (!g_backend_initialized) {
        llama_backend_init();
        g_backend_initialized = true;
    }
    LOGI("llama.cpp backend initialized");
    return JNI_TRUE;
#else
    LOGE("llama.cpp kaynaklari app/src/main/cpp/llama.cpp altinda bulunamadi");
    return JNI_FALSE;
#endif
}

JNIEXPORT jboolean JNICALL
Java_com_nexus_ai_ai_LocalLlamaBridge_nativeLoadModel(
        JNIEnv* env,
        jobject,
        jstring modelPath,
        jint threads,
        jint contextSize,
        jint gpuLayers) {
    std::lock_guard<std::mutex> lock(g_mutex);
    const char* cPath = env->GetStringUTFChars(modelPath, nullptr);
    if (!cPath) return JNI_FALSE;
    std::string pathStr(cPath);
    env->ReleaseStringUTFChars(modelPath, cPath);

#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
    if (!g_backend_initialized) {
        llama_backend_init();
        g_backend_initialized = true;
    }
    if (g_ctx) {
        llama_free(g_ctx);
        g_ctx = nullptr;
    }
    if (g_model) {
        llama_model_free(g_model);
        g_model = nullptr;
    }

    llama_model_params model_params = llama_model_default_params();
    model_params.n_gpu_layers = gpuLayers;

    g_model = llama_model_load_from_file(pathStr.c_str(), model_params);
    if (!g_model) {
        LOGE("GGUF modeli yuklenemedi: %s", pathStr.c_str());
        return JNI_FALSE;
    }

    llama_context_params ctx_params = llama_context_default_params();
    ctx_params.n_ctx = contextSize > 0 ? contextSize : 2048;
    ctx_params.n_threads = threads > 0 ? threads : 4;
    ctx_params.n_threads_batch = ctx_params.n_threads;

    g_ctx = llama_init_from_model(g_model, ctx_params);
    if (!g_ctx) {
        LOGE("llama_context olusturulamadi");
        llama_model_free(g_model);
        g_model = nullptr;
        return JNI_FALSE;
    }

    g_loaded_path = pathStr;
    LOGI("GGUF model yuklendi: %s", g_loaded_path.c_str());
    return JNI_TRUE;
#else
    (void)threads;
    (void)contextSize;
    (void)gpuLayers;
    LOGE("Native llama.cpp devre disi; model yuklenmedi: %s", pathStr.c_str());
    return JNI_FALSE;
#endif
}

JNIEXPORT jstring JNICALL
Java_com_nexus_ai_ai_LocalLlamaBridge_nativeGenerate(
        JNIEnv* env,
        jobject,
        jstring prompt,
        jint maxTokens) {
    std::lock_guard<std::mutex> lock(g_mutex);
    const char* cPrompt = env->GetStringUTFChars(prompt, nullptr);
    std::string promptStr = cPrompt ? cPrompt : "";
    if (cPrompt) env->ReleaseStringUTFChars(prompt, cPrompt);

#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
    if (!g_model || !g_ctx) {
        return env->NewStringUTF("ERROR: Model yuklu degil.");
    }

    const llama_vocab* vocab = llama_model_get_vocab(g_model);
    int n_prompt = -llama_tokenize(vocab, promptStr.c_str(), (int32_t)promptStr.size(), nullptr, 0, true, true);
    if (n_prompt <= 0) {
        return env->NewStringUTF("ERROR: Prompt tokenize edilemedi.");
    }

    std::vector<llama_token> tokens(n_prompt);
    if (llama_tokenize(vocab, promptStr.c_str(), (int32_t)promptStr.size(), tokens.data(), (int32_t)tokens.size(), true, true) < 0) {
        return env->NewStringUTF("ERROR: Tokenize basarisiz.");
    }

    llama_batch batch = llama_batch_init((int32_t)tokens.size(), 0, 1);
    for (int i = 0; i < (int)tokens.size(); i++) {
        batch.token[i] = tokens[i];
        batch.pos[i] = i;
        batch.n_seq_id[i] = 1;
        batch.seq_id[i][0] = 0;
        batch.logits[i] = (i == (int)tokens.size() - 1);
    }
    batch.n_tokens = (int32_t)tokens.size();

    if (llama_decode(g_ctx, batch) != 0) {
        llama_batch_free(batch);
        return env->NewStringUTF("ERROR: llama_decode basarisiz.");
    }
    llama_batch_free(batch);

    std::string output;
    int limit = maxTokens > 0 ? maxTokens : 256;
    llama_token curr_token = 0;

    for (int step = 0; step < limit; step++) {
        float* logits = llama_get_logits_ith(g_ctx, -1);
        if (!logits) break;

        int n_vocab = llama_vocab_n_tokens(vocab);
        int best_id = 0;
        float best_val = logits[0];
        for (int i = 1; i < n_vocab; i++) {
            if (logits[i] > best_val) {
                best_val = logits[i];
                best_id = i;
            }
        }
        curr_token = best_id;

        if (llama_vocab_is_eog(vocab, curr_token)) {
            break;
        }

        char buf[256];
        int len = llama_token_to_piece(vocab, curr_token, buf, sizeof(buf), 0, true);
        if (len > 0) {
            output.append(buf, len);
        }

        llama_batch next_batch = llama_batch_init(1, 0, 1);
        next_batch.token[0] = curr_token;
        next_batch.pos[0] = n_prompt + step;
        next_batch.n_seq_id[0] = 1;
        next_batch.seq_id[0][0] = 0;
        next_batch.logits[0] = true;
        next_batch.n_tokens = 1;

        int dec = llama_decode(g_ctx, next_batch);
        llama_batch_free(next_batch);
        if (dec != 0) break;
    }

    return env->NewStringUTF(output.c_str());
#else
    (void)promptStr;
    (void)maxTokens;
    return env->NewStringUTF("ERROR: NEXUS_HAS_LLAMA_CPP aktif degil. app/src/main/cpp/llama.cpp ekleyip NDK ile derleyin.");
#endif
}

JNIEXPORT void JNICALL
Java_com_nexus_ai_ai_LocalLlamaBridge_nativeUnloadModel(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(g_mutex);
#if defined(NEXUS_HAS_LLAMA_CPP) && NEXUS_HAS_LLAMA_CPP == 1
    if (g_ctx) {
        llama_free(g_ctx);
        g_ctx = nullptr;
    }
    if (g_model) {
        llama_model_free(g_model);
        g_model = nullptr;
    }
    g_loaded_path.clear();
#endif
}

} // extern "C"
