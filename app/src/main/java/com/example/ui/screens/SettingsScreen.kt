package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.platform.LocalContext
import com.example.core.WorkspaceActionRouter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.material.icons.rounded.RecordVoiceOver
import com.example.core.AssistantVoiceStyle
import com.example.core.McpServerConfig
import com.example.core.DeepfindPreferences
import com.example.domain.AuditLog
import com.example.domain.MemoryCategory
import com.example.domain.MemoryItem
import com.example.domain.UiState
import com.example.ui.components.DeepfindCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userEmail: String,
    prefs: DeepfindPreferences,
    memoriesState: UiState<List<MemoryItem>>,
    auditLogsState: UiState<List<AuditLog>>,
    mcpServers: List<McpServerConfig>,
    mcpStatusMap: Map<String, String>,
    onSaveMcpServer: (String, String, String, Boolean) -> Unit,
    onToggleMcpServer: (String, Boolean) -> Unit,
    onTestMcpServer: (String, String, String) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onFastModelToggle: (Boolean) -> Unit,
    onEmergencyHaltToggle: (Boolean) -> Unit,
    onTtsToggle: (Boolean) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onVoiceStyleChange: (AssistantVoiceStyle) -> Unit,
    onPreviewVoice: (AssistantVoiceStyle) -> Unit,
    onRerunOnboarding: () -> Unit,
    onAddMemory: (String, String, MemoryCategory) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var memTitle by remember { mutableStateOf("") }
    var memContent by remember { mutableStateOf("") }
    var memCategory by remember { mutableStateOf(MemoryCategory.PREFERENCE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Governance & Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Command Center")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Security & Account
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Security & Privacy Center", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Guest account on this device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Emergency AI Halt", style = MaterialTheme.typography.titleSmall, color = CrimsonAccent)
                            Text("Blocks all agent execution outside the model.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = prefs.emergencyAiHalt,
                            onCheckedChange = onEmergencyHaltToggle,
                            modifier = Modifier.testTag("emergency_halt_switch")
                        )
                    }
                }
            }

            // System Digital Assistant (Power Button & Workspace Apps)
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Power-Button System Assistant", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Set QORIX as your Android Default Digital Assistant so long-pressing the power button opens a floating overlay asking \"How can I assist you?\" with live voice, AI answers, and one-tap actions for Email/Gmail, Slack, WhatsApp, SMS, Calendar, and Phone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { WorkspaceActionRouter.openDefaultAssistantSettings(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("set_default_assistant_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enable Power-Button Assistant")
                    }
                }
            }

            // Real MCP (Model Context Protocol) Server Hub
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Hub, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("MCP Server Hub (JSON-RPC 2.0)", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Connect live Streamable HTTP / SSE MCP servers (Slack, Gmail, GitHub, Notion, PostgreSQL, or Custom). QORIX runs real initialize + tools/list handshakes and exposes active tools to all 9 agents.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        mcpServers.forEach { server ->
                            var expanded by remember(server.id) { mutableStateOf(false) }
                            var urlInput by remember(server.id, server.endpointUrl) { mutableStateOf(server.endpointUrl) }
                            var tokenInput by remember(server.id, server.authToken) { mutableStateOf(server.authToken) }
                            val statusMsg = mcpStatusMap[server.id]

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { expanded = !expanded },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(server.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${server.category} · ${if (server.discoveredTools.isNotEmpty()) "${server.discoveredTools.size} tools synced" else "Tap to configure"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (server.enabled) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = server.enabled,
                                            onCheckedChange = { onToggleMcpServer(server.id, it) }
                                        )
                                        Icon(
                                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    AnimatedVisibility(visible = expanded) {
                                        Column(
                                            modifier = Modifier.padding(top = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(server.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            OutlinedTextField(
                                                value = urlInput,
                                                onValueChange = { urlInput = it },
                                                label = { Text("MCP HTTPS Endpoint URL") },
                                                placeholder = { Text("https://mcp.yourdomain.com/mcp") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            OutlinedTextField(
                                                value = tokenInput,
                                                onValueChange = { tokenInput = it },
                                                label = { Text("Bearer Token / API Key (optional)") },
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { onSaveMcpServer(server.id, urlInput, tokenInput, server.enabled) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Save")
                                                }
                                                Button(
                                                    onClick = { onTestMcpServer(server.id, urlInput, tokenInput) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Test & Sync")
                                                }
                                            }
                                            if (!statusMsg.isNullOrBlank()) {
                                                Text(
                                                    text = statusMsg,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            if (server.discoveredTools.isNotEmpty()) {
                                                Text(
                                                    text = "Tools: " + server.discoveredTools.joinToString(" · ") { it.name },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Agent #9 Voice Studio (Selectable Voice Styles)
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agent #9 · Voice Style Studio", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Personal Assistant (#9) supports 5 distinct voice profiles (pitch & pacing). Agents #1–#8 also carry their own calibrated character voices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistantVoiceStyle.entries.forEach { style ->
                            val selected = prefs.assistantVoiceStyle == style
                            Surface(
                                onClick = { onVoiceStyleChange(style) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(style.label, style = MaterialTheme.typography.titleSmall)
                                        Text(style.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {
                                        onVoiceStyleChange(style)
                                        onPreviewVoice(style)
                                    }) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Test ${style.label}", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Executive 5-Stage Playbook: How to Use QORIX & MCP
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("QORIX Executive Playbook", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Follow this 5-step operational checklist to unlock full real-system capability.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val steps = listOf(
                        "01 · Real Firebase Identity" to "Sign in with Google or Email & Password. Every thread, memory, and MCP token stays isolated to your verified Firebase UID.",
                        "02 · Post-Login Calibration" to "Set your role, daily tool stack, and Agent #9 voice profile so specialists match your exact executive or engineering depth.",
                        "03 · Power-Button Overlay" to "Tap 'Enable Power-Button Assistant' above → select QORIX as Default Digital Assistant. Hold Power anywhere to summon 'How can I assist you?'.",
                        "04 · Live MCP JSON-RPC 2.0" to "Open any server in MCP Server Hub (Slack, Gmail, GitHub, Notion, PostgreSQL, Custom), paste your HTTPS endpoint + Bearer token, and tap 'Test & Sync'.",
                        "05 · Multi-Agent & App Execution" to "Chat naturally for Auto routing, invoke #4 Coding Agent for full-stack code, call a Board Meeting, or tap one-click Email, Slack, WhatsApp & Calendar cards."
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        steps.forEach { (heading, body) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(heading, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRerunOnboarding,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Re-run Post-Login Calibration Quiz")
                    }
                }
            }

            // Theme & Model Provider Router
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Router, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Model Router & Theme", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Primary: gemini-4-hydrogen (LOW) · Fallback: gemini-3.5-flash-lite (MINIMAL)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Recorded AI calls on this device: ${prefs.aiCallsThisDevice}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Prefer Fast Model", style = MaterialTheme.typography.titleSmall)
                            Text("Route directly to gemini-3.5-flash-lite for lower latency.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = prefs.preferFastModel, onCheckedChange = onFastModelToggle)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Appearance", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            // Voice Settings
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Voice Center (TTS)", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Allow Read-Aloud Output", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = prefs.ttsEnabled, onCheckedChange = onTtsToggle)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Speech rate: ${"%.1f".format(prefs.ttsSpeechRate)}x", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = prefs.ttsSpeechRate,
                        onValueChange = onTtsRateChange,
                        valueRange = 0.6f..1.8f
                    )
                }
            }

            // Personal Memory System
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Memory, contentDescription = null, tint = EmeraldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Personal Memory System", style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Never store passwords, API keys, or authentication credentials in AI memory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SignalAmber
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = memTitle,
                        onValueChange = { memTitle = it },
                        label = { Text("Memory label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = memContent,
                        onValueChange = { memContent = it },
                        label = { Text("Approved preference or project note") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MemoryCategory.entries) { cat ->
                            FilterChip(
                                selected = memCategory == cat,
                                onClick = { memCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onAddMemory(memTitle, memContent, memCategory)
                            if (memTitle.isNotBlank() && memContent.isNotBlank()) {
                                memTitle = ""
                                memContent = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve & Save Memory")
                    }
                }
            }

            when (memoriesState) {
                is UiState.Success -> items(memoriesState.data, key = { it.id }) { mem ->
                    DeepfindCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(text = mem.category, color = EmeraldAccent)
                            IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete memory", modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(mem.title, style = MaterialTheme.typography.titleSmall)
                        Text(mem.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                else -> Unit
            }

            // Honest Architecture & Integration Disclosure
            item {
                DeepfindCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("System Capabilities & Scope", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Active natively today: 9 specialist agents (CEO, Research, Math, Coding, Exam, Analyst, Creative, Security, Personal Assistant), Firebase AI Logic orchestration & boardroom meetings, multimodal Exam Center (Photo Picker), deterministic Kotlin math sandbox, Voice STT/TTS, per-user Firestore persistence & zero-trust rules.\n\nRequires dedicated external backend workers (not simulated locally): FastAPI/PostgreSQL overnight workers, Lean 4 / Mathlib kernel verification, SymPy/SageMath containers, runtime image generation (Firebase Blaze), PDF export & cellular call screening/recording.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Append-only Audit Logs
            item {
                Text("Recent Security Audit Log", style = MaterialTheme.typography.titleMedium)
            }
            when (auditLogsState) {
                is UiState.Success -> {
                    if (auditLogsState.data.isEmpty()) {
                        item { EmptyStateCard(title = "No audit events yet", tip = "Actions taken by agents and the owner appear here.") }
                    } else {
                        items(auditLogsState.data.take(12), key = { it.id }) { log ->
                            DeepfindCard {
                                Text(log.eventType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(log.summary, style = MaterialTheme.typography.bodySmall)
                                Text("Actor: ${log.actor}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}
