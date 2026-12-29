package com.nexus.ai.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexus.ai.data.ChatMessageEntity

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    busy: Boolean,
    onSend: (String) -> Unit,
    onVoiceInput: () -> Unit,
    onSpeakLast: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        color = if (isUser) NexusNeonPurple.copy(alpha = 0.25f) else NexusCardBg,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(msg.content, modifier = Modifier.weight(1f, fill = false))
                            if (!isUser) {
                                IconButton(onClick = { onSpeakLast(msg.content) }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Seslendir")
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoiceInput) {
                Icon(Icons.Default.Mic, contentDescription = "Sesli komut", tint = NexusNeonBlue)
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Mesaj yazın...") }
            )
            IconButton(
                enabled = !busy && text.isNotBlank(),
                onClick = {
                    val payload = text
                    text = ""
                    onSend(payload)
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = "Gönder", tint = NexusNeonBlue)
            }
        }
    }
}
