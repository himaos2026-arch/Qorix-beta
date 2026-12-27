package com.example.assistant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.MainActivity
import com.example.core.DeepfindErrorFormatter
import com.example.core.WorkspaceAction
import com.example.core.WorkspaceActionRouter
import com.example.data.DeepFindAiEngine
import com.example.domain.AgentCatalog
import com.example.ui.components.AgentAvatar
import com.example.ui.components.accentColor
import com.example.ui.theme.DeepfindTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.launch

/**
 * Translucent floating assistant sheet launched automatically on Power-Button long press (ACTION_ASSIST).
 */
class DeepfindAssistantActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val aiEngine = DeepFindAiEngine()
        setContent {
            DeepfindTheme(themeMode = ThemeMode.LIGHT) {
                DeepfindAssistantOverlay(
                    aiEngine = aiEngine,
                    onOpenFullApp = {
                        startActivity(
                            Intent(this, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            }
                        )
                        finish()
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }
}

@Composable
private fun DeepfindAssistantOverlay(
    aiEngine: DeepFindAiEngine,
    onOpenFullApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }
    var activeAgent by remember { mutableStateOf(AgentCatalog.byId("agent_09") ?: AgentCatalog.allAgents.last()) }
    var pendingAction by remember { mutableStateOf<WorkspaceAction?>(null) }

    val quickPrompts = listOf(
        "Draft an email to my team about today's update",
        "Write a Slack update on our launch progress",
        "Schedule a calendar event for tomorrow at 10 AM",
        "Build a full-stack API endpoint in FastAPI"
    )

    fun submit(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || isThinking) return
        query = ""
        isThinking = true
        replyText = ""
        pendingAction = null

        val routed = AgentCatalog.autoSelectTeam(text).firstOrNull { it.number != 1 }
            ?: (AgentCatalog.byId("agent_09") ?: AgentCatalog.allAgents.last())
        activeAgent = routed

        scope.launch {
            try {
                val out = aiEngine.streamCompanionReply(
                    agent = routed,
                    history = emptyList(),
                    userMessage = text,
                    memoryContext = "",
                    preferFast = true,
                    onStreamUpdate = { partial -> replyText = partial }
                )
                replyText = out
                pendingAction = WorkspaceActionRouter.detectAction(text, out)
            } catch (e: Exception) {
                replyText = DeepfindErrorFormatter.format(e, "assistant request").asInlineNotice()
            } finally {
                isThinking = false
            }
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) submit(spoken)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: QORIX Living Mascot + "How can I assist you?"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AgentAvatar(
                            number = activeAgent.number,
                            color = activeAgent.department.accentColor(),
                            sizeDp = 40
                        )
                        Column {
                            Text(
                                text = "How can I assist you?",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "QORIX · ${activeAgent.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = onOpenFullApp) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open full QORIX",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close assistant",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live reply & Workspace Action Card (Email / Slack / WhatsApp / Calendar)
                if (isThinking || replyText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(14.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = replyText.ifBlank { "${activeAgent.name} is thinking..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            pendingAction?.let { action ->
                                Button(
                                    onClick = { WorkspaceActionRouter.execute(context, action) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(action.type.ctaLabel)
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { prompt ->
                            SuggestionChip(
                                onClick = { submit(prompt) },
                                label = { Text(prompt.take(30) + if (prompt.length > 30) "…" else "") }
                            )
                        }
                    }
                }

                // Voice + Text Composer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Ask QORIX, draft email, Slack, calendar...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        trailingIcon = {
                            IconButton(onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, com.example.core.AppLanguages.tag)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "How can I assist you?")
                                }
                                runCatching { voiceLauncher.launch(intent) }
                            }) {
                                Icon(Icons.Rounded.Mic, contentDescription = "Voice assist")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = { submit(query) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
