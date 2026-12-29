package com.nexus.ai.coding

enum class SupportedLanguage(val title: String, val ext: String) {
    KOTLIN("Kotlin", "kt"),
    JAVA("Java", "java"),
    PYTHON("Python", "py"),
    CPP("C++", "cpp"),
    JAVASCRIPT("JavaScript", "js"),
    HTML_CSS("HTML/CSS", "html")
}

class CodeEngine {
    fun composeGenerationPrompt(
        language: SupportedLanguage,
        instruction: String,
        existingCode: String
    ): String = buildString {
        appendLine("Dil: ${language.title} (.${language.ext})")
        appendLine("Talimat: $instruction")
        if (existingCode.isNotBlank()) {
            appendLine("Mevcut kod:")
            appendLine("```${language.ext}")
            appendLine(existingCode)
            appendLine("```")
        }
        appendLine("Eksiksiz, güvenli ve doğrudan derlenebilir çıktı ver.")
    }
}
