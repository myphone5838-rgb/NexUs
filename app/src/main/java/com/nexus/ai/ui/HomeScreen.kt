package com.nexus.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexus.ai.ai.LocalRuntimeProfile

@Composable
fun HomeScreen(
    profile: LocalRuntimeProfile,
    onNavigateChat: () -> Unit,
    onNavigateCoding: () -> Unit,
    onPickGguf: () -> Unit,
    onExportScaffold: () -> Unit,
    statusNote: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(6.dp))
        AnimatedCoreOrb(size = 148.dp, active = true)
        Text(
            "NEXUS AI",
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = NexusNeonBlue
        )
        Text(
            "POCO F7 Ultra • Neon Core v1.3",
            style = MaterialTheme.typography.bodyMedium,
            color = NexusNeonPurple
        )

        Box(modifier = Modifier.fillMaxWidth().neonGlassCard(borderColor = NexusNeonBlue.copy(alpha = 0.65f))) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bos RAM: ${"%.2f".format(profile.availableRamGb)} GB", color = Color(0xFFF0F7FF))
                Text("Batarya Sicakligi: ${profile.batteryTempC} C", color = Color(0xFFF0F7FF))
                Text("Onerilen GGUF: ${profile.recommendedQuantization}", color = NexusNeonCyan)
                Text(
                    "Native llama.cpp: ${if (profile.nativeBackendReady) "Aktif" else "Kaynak / NDK Bekliyor"}",
                    color = if (profile.nativeBackendReady) NexusNeonCyan else NexusNeonPink
                )
                Text(
                    "Aktif Model: ${profile.loadedModelPath ?: "Secilmedi"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF9FB2D6)
                )
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth().height(54.dp),
            onClick = onPickGguf,
            colors = ButtonDefaults.buttonColors(containerColor = NexusNeonPurple, contentColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("GGUF Model Ekle", fontWeight = FontWeight.Bold)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                modifier = Modifier.weight(1f).height(50.dp),
                onClick = onNavigateChat,
                colors = ButtonDefaults.buttonColors(containerColor = NexusNeonBlue, contentColor = Color.Black),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("AI Chat", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                modifier = Modifier.weight(1f).height(50.dp),
                onClick = onNavigateCoding,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Code, contentDescription = null, tint = NexusNeonCyan)
                Spacer(Modifier.width(6.dp))
                Text("Coding", color = NexusNeonCyan)
            }
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            onClick = onExportScaffold,
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Archive, contentDescription = null, tint = NexusNeonPink)
            Spacer(Modifier.width(8.dp))
            Text("Android Proje ZIP Olustur", color = NexusNeonPink)
        }

        if (statusNote.isNotBlank()) {
            Box(modifier = Modifier.fillMaxWidth().neonGlassCard(borderColor = NexusNeonPink.copy(alpha = 0.7f))) {
                Text(statusNote, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = NexusNeonCyan)
            }
        }
    }
}
