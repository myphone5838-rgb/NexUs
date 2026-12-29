package com.nexus.ai.coding

data class CodeFinding(val severity: String, val message: String)

class CodeAnalyzer {
    fun analyze(source: String): List<CodeFinding> {
        val findings = mutableListOf<CodeFinding>()
        if (source.contains("GlobalScope")) {
            findings.add(CodeFinding("WARN", "GlobalScope kullanımı tespit edildi; lifecycleScope veya viewModelScope tercih edin."))
        }
        if (source.contains("TODO")) {
            findings.add(CodeFinding("INFO", "Tamamlanmamış TODO satırı mevcut."))
        }
        if (source.contains("Thread.sleep")) {
            findings.add(CodeFinding("WARN", "Thread.sleep yerine Coroutine delay kullanın."))
        }
        if (findings.isEmpty()) {
            findings.add(CodeFinding("OK", "Temel statik kontrolde kritik uyarı bulunmadı."))
        }
        return findings
    }
}
