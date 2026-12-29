package com.nexus.ai

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import com.nexus.ai.ai.AIEngine
import com.nexus.ai.ai.LocalAI
import com.nexus.ai.ai.MemoryManager
import com.nexus.ai.coding.CodeAnalyzer
import com.nexus.ai.coding.CodeEngine
import com.nexus.ai.coding.ProjectBuilder
import com.nexus.ai.data.ChatRepository
import com.nexus.ai.files.FileManager
import com.nexus.ai.files.ZipManager
import com.nexus.ai.ui.*
import com.nexus.ai.voice.VoiceInput
import com.nexus.ai.voice.VoiceOutput
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: ChatRepository
    private lateinit var memoryManager: MemoryManager
    private lateinit var aiEngine: AIEngine
    private lateinit var localAI: LocalAI
    private lateinit var codeEngine: CodeEngine
    private lateinit var codeAnalyzer: CodeAnalyzer
    private lateinit var projectBuilder: ProjectBuilder
    private lateinit var voiceInput: VoiceInput
    private lateinit var voiceOutput: VoiceOutput
    private lateinit var fileManager: FileManager
    private lateinit var zipManager: ZipManager

    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    private var onGgufImportedCallback: ((String) -> Unit)? = null

    private val ggufPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            fileManager.importGgufFromUri(uri).onSuccess { file ->
                val current = repository.loadConfig()
                val updated = current.copy(useLocalModel = true, localModelPath = file.absolutePath)
                repository.saveConfig(updated)
                localAI.loadGgufModel(file.absolutePath)
                onGgufImportedCallback?.invoke("GGUF eklendi: ${file.name}")
            }.onFailure { err ->
                onGgufImportedCallback?.invoke("GGUF ekleme hatasi: ${err.message}")
            }
        }
    }

    private fun launchGgufPicker(onDone: (String) -> Unit) {
        onGgufImportedCallback = onDone
        ggufPicker.launch(arrayOf("*/*"))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        micPermission.launch(Manifest.permission.RECORD_AUDIO)

        repository = ChatRepository(this)
        memoryManager = MemoryManager(this)
        aiEngine = AIEngine(this, repository, memoryManager)
        localAI = LocalAI(this)
        codeEngine = CodeEngine()
        codeAnalyzer = CodeAnalyzer()
        projectBuilder = ProjectBuilder()
        voiceInput = VoiceInput(this)
        voiceOutput = VoiceOutput(this)
        fileManager = FileManager(this)
        zipManager = ZipManager(this)

        setContent {
            NexusAITheme {
                var tab by remember { mutableIntStateOf(0) }
                var busy by remember { mutableStateOf(false) }
                var statusNote by remember { mutableStateOf("") }
                var configState by remember { mutableStateOf(repository.loadConfig()) }
                val messages by repository.observeMessages().collectAsState(initial = emptyList())
                var profile by remember { mutableStateOf(localAI.inspectProfile(configState.localModelPath)) }

                val triggerGgufPick = {
                    launchGgufPicker { msg ->
                        statusNote = msg
                        configState = repository.loadConfig()
                        profile = localAI.inspectProfile(configState.localModelPath)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    NeonBackdrop()
                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = {
                            NavigationBar(containerColor = NexusCardBg.copy(alpha = 0.95f)) {
                                NavigationBarItem(
                                    selected = tab == 0,
                                    onClick = { tab = 0 },
                                    icon = { Icon(Icons.Default.Home, null) },
                                    label = { Text("Ana") }
                                )
                                NavigationBarItem(
                                    selected = tab == 1,
                                    onClick = { tab = 1 },
                                    icon = { Icon(Icons.Default.Chat, null) },
                                    label = { Text("Chat") }
                                )
                                NavigationBarItem(
                                    selected = tab == 2,
                                    onClick = { tab = 2 },
                                    icon = { Icon(Icons.Default.Code, null) },
                                    label = { Text("Kod") }
                                )
                                NavigationBarItem(
                                    selected = tab == 3,
                                    onClick = { tab = 3 },
                                    icon = { Icon(Icons.Default.Settings, null) },
                                    label = { Text("Ayar") }
                                )
                            }
                        }
                    ) { padding ->
                        Box(modifier = Modifier.padding(padding)) {
                            when (tab) {
                                0 -> HomeScreen(
                                    profile = profile,
                                    onNavigateChat = { tab = 1 },
                                    onNavigateCoding = { tab = 2 },
                                    onPickGguf = triggerGgufPick,
                                    onExportScaffold = {
                                        lifecycleScope.launch {
                                            val files = projectBuilder.buildAndroidScaffold("NexusSample", "com.example.nexus")
                                            files.forEach { (k, v) -> fileManager.writeFile(k, v) }
                                            val res = zipManager.packProject("NexusSample", files)
                                            statusNote = res.fold(
                                                onSuccess = { "ZIP hazir: ${it.absolutePath}" },
                                                onFailure = { "Hata: ${it.message}" }
                                            )
                                        }
                                    },
                                    statusNote = statusNote
                                )
                                1 -> ChatScreen(
                                    messages = messages,
                                    busy = busy,
                                    onSend = { prompt ->
                                        lifecycleScope.launch {
                                            busy = true
                                            aiEngine.ask(prompt)
                                            busy = false
                                        }
                                    },
                                    onVoiceInput = {
                                        voiceInput.startListening(
                                            onText = { heard ->
                                                lifecycleScope.launch {
                                                    busy = true
                                                    aiEngine.ask(heard).onSuccess { voiceOutput.speak(it) }
                                                    busy = false
                                                }
                                            },
                                            onError = { statusNote = it }
                                        )
                                    },
                                    onSpeakLast = { voiceOutput.speak(it) }
                                )
                                2 -> CodingScreen(
                                    codeEngine = codeEngine,
                                    codeAnalyzer = codeAnalyzer,
                                    onAskAi = { prompt ->
                                        tab = 1
                                        lifecycleScope.launch {
                                            busy = true
                                            aiEngine.ask(prompt)
                                            busy = false
                                        }
                                    }
                                )
                                3 -> SettingsScreen(
                                    initial = configState,
                                    importedModelCount = fileManager.listImportedModels().size,
                                    onPickGguf = triggerGgufPick,
                                    onSave = { newCfg ->
                                        repository.saveConfig(newCfg)
                                        configState = newCfg
                                        profile = localAI.inspectProfile(newCfg.localModelPath)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceInput.release()
        voiceOutput.release()
    }
}
