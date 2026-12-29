package com.nexus.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.nexus.ai.coding.CodeAnalyzer
import com.nexus.ai.coding.CodeEngine
import com.nexus.ai.coding.SupportedLanguage

@Composable
fun CodingScreen(
    codeEngine: CodeEngine,
    codeAnalyzer: CodeAnalyzer,
    onAskAi: (String) -> Unit
) {
    var lang by remember { mutableStateOf(SupportedLanguage.KOTLIN) }
    var prompt by remember { mutableStateOf("") }
    var editor by remember { mutableStateOf("// Kaynak kod") }
    var report by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(SupportedLanguage.entries) { item ->
                FilterChip(
                    selected = lang == item,
                    onClick = { lang = item },
                    label = { Text(item.title) }
                )
            }
        }
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Kod görevi") }
        )
        OutlinedTextField(
            value = editor,
            onValueChange = { editor = it },
            modifier = Modifier.fillMaxWidth().weight(1f),
            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
            label = { Text("Editör (.${lang.ext})") }
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = {
                    report = codeAnalyzer.analyze(editor).joinToString("\n") { "[${it.severity}] ${it.message}" }
                }
            ) { Text("Analiz Et") }
            Button(
                modifier = Modifier.weight(1f),
                onClick = { onAskAi(codeEngine.composeGenerationPrompt(lang, prompt, editor)) }
            ) { Text("AI'a Gönder") }
        }
        if (report.isNotBlank()) {
            Text(report, style = MaterialTheme.typography.bodySmall)
        }
    }
}
