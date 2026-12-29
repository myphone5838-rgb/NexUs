# APK İçine libnexus_llama.so Gömmek (Kalıcı Yerel Mod)

Bu paket **`NEXUS-AI-project-v6-ndk-ready.zip`** olarak hazırlandı.
Not: Bu sandbox ortamda Android NDK / `arm64-v8a` çapraz derleyicisi bulunmadığı için `.so` ikili dosyası bu ZIP içinde hazır derlenmiş gelmez; ancak **GitHub Actions** veya **Android Studio** ile tek seferde `lib/arm64-v8a/libnexus_llama.so` gömülü APK üretebilirsin.

## 1. GitHub Actions ile Otomatik APK (En Kolay)
1. `.github/workflows/build-ndk-apk.yml` dosyasını içeren bu projeyi GitHub reposuna yükle.
2. **Actions** sekmesinden **Build NEXUS-AI NDK APK** iş akışını çalıştır.
3. Workflow, `llama.cpp` kaynaklarını `app/src/main/cpp/llama.cpp` içine çekip `arm64-v8a` için derler ve `nexus-ai-arm64-apk` artifact'ı içinde APK ve `.so` dosyalarını verir.

## 2. Android Studio ile Yerel Derleme
1. `git clone --depth 1 https://github.com/ggml-org/llama.cpp.git app/src/main/cpp/llama.cpp`
2. Android Studio'da **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Çıkan APK'yı ZIP olarak açıp `lib/arm64-v8a/libnexus_llama.so` bulunduğunu doğrula.

## 3. Hazır .so Varsa Manuel Ekleme
Elinizde derlenmiş `libnexus_llama.so` varsa `app/src/main/jniLibs/arm64-v8a/libnexus_llama.so` konumuna koyup yeniden paketleyebilirsin.
