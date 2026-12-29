package com.nexus.ai.coding

class ProjectBuilder {
    fun buildAndroidScaffold(appName: String, packageName: String): Map<String, String> {
        val pkgPath = packageName.replace('.', '/')
        return mapOf(
            "settings.gradle.kts" to "rootProject.name = \"$appName\"\ninclude(\":app\")\n",
            "app/build.gradle.kts" to """
                plugins {
                    id("com.android.application")
                    id("org.jetbrains.kotlin.android")
                }
                android {
                    namespace = "$packageName"
                    compileSdk = 34
                    defaultConfig {
                        applicationId = "$packageName"
                        minSdk = 26
                        targetSdk = 34
                        versionCode = 1
                        versionName = "1.0"
                    }
                }
            """.trimIndent(),
            "app/src/main/AndroidManifest.xml" to """
                <manifest xmlns:android="http://schemas.android.com/apk/res/android">
                    <application android:label="$appName">
                        <activity android:name=".MainActivity" android:exported="true" />
                    </application>
                </manifest>
            """.trimIndent(),
            "app/src/main/java/$pkgPath/MainActivity.kt" to """
                package $packageName
                import android.app.Activity
                import android.os.Bundle
                import android.widget.TextView
                class MainActivity : Activity() {
                    override fun onCreate(savedInstanceState: Bundle?) {
                        super.onCreate(savedInstanceState)
                        setContentView(TextView(this).apply { text = "$appName hazır" })
                    }
                }
            """.trimIndent()
        )
    }
}
