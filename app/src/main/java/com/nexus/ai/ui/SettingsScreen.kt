package com.nexus.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.nexus.ai.data.ProviderConfig

@Composable
fun SettingsScreen(
    initial: ProviderConfig,
    importedModelCount: Int,
    onPickGguf: () -> Unit,
    onSave: (ProviderConfig) -> Unit
) {
    var baseUrl by remember(initial.baseUrl) { mutableStateOf(initial.baseUrl) }
    var apiKey by remember(initial.apiKey) { mutableStateOf(initial.apiKey) }
    var model by remember(initial.model) { mutableStateOf(initial.model) }
    var localModelPath by remember(initial.localModelPath) { mutableStateOf(initial.localModelPath) }
    var useLocal by remember(initial.useLocalModel) { mutableStateOf(initial.useLocalModel) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "NEXUS AYARLARI & GGUF MERKEZI",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = NexusNeonBlue
        )

        Box(modifier = Modifier.fillMaxWidth().neonGlassCard(borderColor = NexusNeonPurple.copy(alpha = 0.7f))) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Memory, contentDescription = null, tint = NexusNeonPink)
                    Text("Yerel .GGUF Model Ekleme", style = MaterialTheme.typography.titleMedium, color = NexusNeonPink)
                }
                Text(
                    "Kayitli GGUF modeli: $importedModelCount adet",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB7C7E6)
                )
                OutlinedTextField(
                    value = localModelPath,
                    onValueChange = { localModelPath = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Secili .gguf Dosya Yolu") },
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    onClick = onPickGguf,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NexusNeonPurple.copy(alpha = 0.35f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("GGUF Dosyasi Ekle / Sec", fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Yerel GGUF Modunu Aktif Et", fontWeight = FontWeight.Medium)
                        Text("API anahtari olmadan cihaz ici model kullan", style = MaterialTheme.typography.bodySmall, color = Color(0xFF98A9C9))
                    }
                    Switch(
                        checked = useLocal,
                        onCheckedChange = { useLocal = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = NexusNeonBlue
                        )
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().neonGlassCard(borderColor = NexusNeonBlue.copy(alpha = 0.55f))) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Bulut API (Opsiyonel)", style = MaterialTheme.typography.titleMedium, color = NexusNeonBlue)
                OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Base URL") }, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    label = { Text("API Key (Android Keystore)") },
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(value = model, onValueChange = { model = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Model") }, shape = RoundedCornerShape(14.dp))
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth().height(54.dp),
            onClick = {
                onSave(ProviderConfig(baseUrl, apiKey, model, useLocal, localModelPath))
                saved = true
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = NexusNeonBlue,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Ayarlari Kaydet", fontWeight = FontWeight.Bold)
        }

        if (saved) {
            Text("Ayarlar ve GGUF yolu kaydedildi.", style = MaterialTheme.typography.bodyMedium, color = NexusNeonCyan)
        }
    }
}
