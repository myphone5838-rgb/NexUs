# llama.cpp NDK Entegrasyonu

Bu klasore gercek `llama.cpp` kaynak kodunu yerlestirdiginizde `CMakeLists.txt` otomatik olarak `NEXUS_HAS_LLAMA_CPP=1` ile derler:

```text
app/src/main/cpp/llama.cpp/
├── CMakeLists.txt
└── include/
    └── llama.h
```

Not: NDK/CMake desteklemeyen mobil derleyicilerde (ornegin bazi CodeAssist surumlerinde) `externalNativeBuild` bloklari gecici olarak kaldirilabilir; aksi halde `libnexus_llama.so` derlenir.
