# NEXUS AI (`com.nexus.ai`)

POCO F7 Ultra ve CodeAssist (TyronCode) uyumlu, KSP / Room bağımlılığı olmadan doğrudan **SQLiteOpenHelper** ile çalışan Kotlin + Jetpack Compose + Material 3 yapay zekâ uygulaması.

## v2 Değişiklikleri (CodeAssist Uyumlu)
- `Database.kt`: Room / KSP kaldırıldı, yerleşik Android `SQLiteOpenHelper` + `StateFlow` tabanlı `NexusDatabase` eklendi.
- `ChatRepository.kt`: `SQLiteOpenHelper` metotlarına uyarlandı; Android Keystore (`EncryptedSharedPreferences`) korundu.
- `MemoryManager.kt`: `getAllSync()` ve doğrudan `upsert(...)` ile güncellendi.
- `build.gradle.kts` & `app/build.gradle.kts`: `ksp` ve `androidx.room:*` satırları kaldırıldı.
