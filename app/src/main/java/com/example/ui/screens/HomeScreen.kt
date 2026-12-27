package com.example.ui.screens

import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Sms
import com.example.core.WorkspaceAction
import com.example.core.WorkspaceActionRouter
import com.example.core.WorkspaceActionType
import com.example.domain.AgentCatalog
import com.example.domain.AgentProfile
import com.example.domain.AgentTask
import com.example.domain.CodeArtifact
import com.example.domain.CompanionMessage
import com.example.domain.ExecutionStep
import com.example.domain.ExecutionStepStatus
import com.example.domain.MeetingCallSummary
import com.example.domain.Department
import com.example.domain.ExamReport
import com.example.domain.MeetingRecord
import com.example.domain.MemoryItem
import com.example.domain.ResearchProject
import com.example.domain.TaskStatus
import com.example.domain.UiState
import com.example.domain.parseTaskStatus
import com.example.ui.AiRunState
import com.example.ui.components.AgentAvatar
import com.example.ui.components.AiRunBanner
import com.example.ui.components.DeepfindCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.accentColor
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.PrecisionBlue
import com.example.ui.theme.SignalAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    tasksState: UiState<List<AgentTask>>,
    meetingsState: UiState<List<MeetingRecord>>,
    researchState: UiState<List<ResearchProject>>,
    examsState: UiState<List<ExamReport>>,
    memoriesState: UiState<List<MemoryItem>>,
    missionAiState: AiRunState,
    emergencyHalt: Boolean,
    companionMessages: List<CompanionMessage>,
    pinnedCompanionAgent: AgentProfile?,
    activeSpeakingAgent: AgentProfile,
    companionStreamingText: String,
    isCompanionThinking: Boolean,
    companionFollowUps: List<String>,
    liveExecutionSteps: List<ExecutionStep>,
    isOnline: Boolean = true,
    onSendCompanionMessage: (String) -> Unit,
    onCallBoardMeeting: (String) -> Unit,
    onSelectCompanionAgent: (AgentProfile?) -> Unit,
    onClearCompanionThread: () -> Unit,
    onLaunchMission: (String, Department?) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenTab: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // 0 = Companion (continuous conversational flow), 1 = Missions (multi-agent tasks)
    var homeMode by remember { mutableIntStateOf(0) }
    var inputText by remember { mutableStateOf("") }
    var missionPrompt by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf<Department?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                if (homeMode == 0) {
                    inputText = if (inputText.isBlank()) spoken else "$inputText $spoken"
                } else {
                    missionPrompt = if (missionPrompt.isBlank()) spoken else "$missionPrompt $spoken"
                }
            }
        }
    }

    val startVoiceInput = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, com.example.core.AppLanguages.tag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to QORIX")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: Exception) {
            // Device may lack a speech recognizer activity
        }
    }

    val memoryCount = (memoriesState as? UiState.Success)?.data?.size ?: 0
    val listState = rememberLazyListState()

    LaunchedEffect(companionMessages.size, companionStreamingText.length) {
        if (homeMode == 0 && (companionMessages.isNotEmpty() || companionStreamingText.isNotBlank())) {
            val target = (companionMessages.size + if (isCompanionThinking) 1 else 0).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Minimalist Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "QORIX BETA",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (homeMode == 0) {
                        val who = pinnedCompanionAgent?.name ?: "Auto-routing across 9 specialists"
                        "$who · $memoryCount memories"
                    } else {
                        "Multi-agent workspace"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (homeMode == 0 && companionMessages.isNotEmpty()) {
                    IconButton(onClick = onClearCompanionThread) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "New conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { onOpenTab(6) }, modifier = Modifier.testTag("open_autopilot_button")) {
                    Icon(androidx.compose.material.icons.Icons.Rounded.RecordVoiceOver, contentDescription = "Voice Autopilot")
                }
                IconButton(onClick = { onOpenTab(5) }, modifier = Modifier.testTag("open_study_button")) {
                    Icon(androidx.compose.material.icons.Icons.Rounded.School, contentDescription = "Study tools")
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("open_settings_button")) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Clean Mode Switcher: Companion vs Missions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = homeMode == 0,
                onClick = { homeMode = 0 },
                label = { Text("Companion") },
                modifier = Modifier.testTag("home_mode_companion")
            )
            FilterChip(
                selected = homeMode == 1,
                onClick = { homeMode = 1 },
                label = { Text("Missions") },
                modifier = Modifier.testTag("home_mode_missions")
            )
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                onClick = {
                    homeMode = 0
                    val agenda = inputText.trim()
                    if (agenda.isNotEmpty()) inputText = ""
                    onCallBoardMeeting(agenda)
                },
                enabled = !isCompanionThinking && !emergencyHalt,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Board Meeting",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (!isOnline) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SignalAmber.copy(alpha = 0.14f),
                border = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Offline · Cached workspace data stays available. Reconnect to run AI specialists.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        if (homeMode == 0) {
            // --- COMPANION MODE (Continuous Multi-Turn Chat + Living Memory) ---
            val pulseTransition = rememberInfiniteTransition(label = "avatarPulse")
            val pulseScale by pulseTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.08f,
                animationSpec = infiniteRepeatable(
                    animation = tween(900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseScale"
            )

            // Clean minimalist specialist selector (tap to choose specialist — zero clutter on Home)
            var showAgentPicker by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { showAgentPicker = true },
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        val currentLabel = pinnedCompanionAgent?.name ?: "Auto"
                        Text(
                            text = "$currentLabel ▾",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = "India · IST",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (showAgentPicker) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showAgentPicker = false },
                    title = { Text("Select Specialist") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                onClick = {
                                    onSelectCompanionAgent(null)
                                    showAgentPicker = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (pinnedCompanionAgent == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    "Auto (Smart Routing)",
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            AgentCatalog.allAgents.forEach { agent ->
                                val isPinned = pinnedCompanionAgent?.id == agent.id
                                Surface(
                                    onClick = {
                                        onSelectCompanionAgent(agent)
                                        showAgentPicker = false
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isPinned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        "${agent.name} — ${agent.workStyle}",
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = { showAgentPicker = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            // Conversation Feed
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (companionMessages.isEmpty() && !isCompanionThinking) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AgentAvatar(
                                number = activeSpeakingAgent.number,
                                color = activeSpeakingAgent.department.accentColor(),
                                sizeDp = 76
                            )
                            Text(
                                text = "What's on your mind?",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Talk naturally. QORIX remembers what matters to you and brings in the right specialist automatically.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }

                items(companionMessages, key = { it.id }) { msg ->
                    CompanionMessageBubble(
                        message = msg,
                        onSpeak = onSpeakText,
                        onOpenMeetings = { onOpenTab(2) }
                    )
                }

                if (isCompanionThinking) {
                    item {
                        CompanionStreamingBubble(
                            agent = activeSpeakingAgent,
                            partialText = companionStreamingText,
                            liveSteps = liveExecutionSteps
                        )
                    }
                }
            }

            // Contextual Follow-Up Chips
            if (companionFollowUps.isNotEmpty() && !isCompanionThinking) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(companionFollowUps) { suggestion ->
                        SuggestionChip(
                            onClick = { onSendCompanionMessage(suggestion) },
                            label = { Text(suggestion, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }

            // Bottom Composer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            if (emergencyHalt) "AI paused in Settings"
                            else "Message ${pinnedCompanionAgent?.name ?: "QORIX"}..."
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    trailingIcon = {
                        IconButton(onClick = startVoiceInput) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Voice input")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("companion_chat_input")
                )
                Surface(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotEmpty() && !isCompanionThinking && !emergencyHalt) {
                            inputText = ""
                            onSendCompanionMessage(toSend)
                        }
                    },
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isCompanionThinking && !emergencyHalt) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("companion_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank() && !isCompanionThinking && !emergencyHalt) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            // --- MISSIONS MODE (Structured Multi-Agent Missions) ---
            val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
            val meetingCount = (meetingsState as? UiState.Success)?.data?.size ?: 0
            val researchCount = (researchState as? UiState.Success)?.data?.size ?: 0
            val examCount = (examsState as? UiState.Success)?.data?.size ?: 0

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    DeepfindCard {
                        Text("New Multi-Agent Mission", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = missionPrompt,
                            onValueChange = { missionPrompt = it },
                            placeholder = { Text("Describe a complex goal for multiple specialists...") },
                            minLines = 2,
                            maxLines = 4,
                            trailingIcon = {
                                IconButton(onClick = startVoiceInput) {
                                    Icon(Icons.Rounded.Mic, contentDescription = "Voice input")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mission_prompt_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedDept == null,
                                    onClick = { selectedDept = null },
                                    label = { Text("Auto Team") }
                                )
                            }
                            items(Department.entries) { dept ->
                                FilterChip(
                                    selected = selectedDept == dept,
                                    onClick = { selectedDept = if (selectedDept == dept) null else dept },
                                    label = { Text(dept.shortLabel) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val p = missionPrompt.trim()
                                if (p.isNotEmpty()) {
                                    onLaunchMission(p, selectedDept)
                                    missionPrompt = ""
                                }
                            },
                            enabled = !emergencyHalt && missionAiState !is AiRunState.Running,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("launch_mission_button")
                        ) {
                            Text("Run Mission")
                        }
                    }
                }

                item { AiRunBanner(state = missionAiState) }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatChip("Missions", tasks.size.toString(), PrecisionBlue, Modifier.weight(1f)) {}
                        QuickStatChip("Meetings", meetingCount.toString(), EmeraldAccent, Modifier.weight(1f)) { onOpenTab(2) }
                        QuickStatChip("Research", researchCount.toString(), SignalAmber, Modifier.weight(1f)) { onOpenTab(3) }
                        QuickStatChip("Exams", examCount.toString(), CrimsonAccent, Modifier.weight(1f)) { onOpenTab(4) }
                    }
                }

                if (tasks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No missions yet",
                            tip = "Launch a multi-agent mission above or chat in Companion mode."
                        )
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
                        MissionItemCard(
                            task = task,
                            onDelete = { onDeleteTask(task.id) },
                            onSpeak = onSpeakText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutionTraceCard(
    steps: List<ExecutionStep>,
    isLive: Boolean
) {
    if (steps.isEmpty()) return
    var expanded by remember(isLive) { mutableStateOf(isLive) }
    val doneCount = steps.count { it.status == ExecutionStepStatus.DONE }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isLive) PrecisionBlue else EmeraldAccent)
                    )
                    Text(
                        text = if (isLive) "QORIX Working · $doneCount/${steps.size} steps"
                        else "Task Plan · $doneCount/${steps.size} steps completed",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    steps.forEach { step ->
                        val stepAgent = AgentCatalog.allAgents.firstOrNull { it.number == step.agentNumber }
                        val stepAccent = stepAgent?.department?.accentColor() ?: PrecisionBlue
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            when (step.status) {
                                ExecutionStepStatus.DONE -> Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                ExecutionStepStatus.RUNNING -> Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(stepAccent)
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            AgentAvatar(number = step.agentNumber, color = stepAccent, sizeDp = 22)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (step.status == ExecutionStepStatus.PENDING)
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                if (step.detail.isNotBlank()) {
                                    Text(
                                        text = "${step.agentName} · ${step.detail}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
private fun CodeArtifactCard(artifact: CodeArtifact) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(artifact.code) { mutableStateOf(false) }
    var expanded by remember(artifact.code) { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF1C1917),
        border = null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF292524))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.clickable { expanded = !expanded }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = artifact.filename,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFAF8F5)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF38BDF8).copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${artifact.layer} · ${artifact.language}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF38BDF8),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = {
                            clipboard.setText(AnnotatedString(artifact.code))
                            copied = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1C1917)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy code",
                                tint = if (copied) EmeraldAccent else Color(0xFFD6CEC2),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (copied) "Copied" else "Copy",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (copied) EmeraldAccent else Color(0xFFD6CEC2)
                            )
                        }
                    }
                }
            }
            AnimatedVisibility(visible = expanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = artifact.code,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.SansSerif),
                        color = Color(0xFFF5F5F4)
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardMeetingDeliverableCard(
    summary: MeetingCallSummary,
    onOpenMeetings: () -> Unit
) {
    var showTranscript by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = summary.meetingType,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldAccent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "RECORDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(summary.participantNumbers) { num ->
                    val a = AgentCatalog.allAgents.firstOrNull { it.number == num }
                    AgentAvatar(
                        number = num,
                        color = a?.department?.accentColor() ?: PrecisionBlue,
                        sizeDp = 28
                    )
                }
            }

            if (summary.decisions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Decisions",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    summary.decisions.take(4).forEach { dec ->
                        Text(
                            text = "• $dec",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (summary.actionItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Action Items",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    summary.actionItems.take(4).forEach { item ->
                        Text(
                            text = "→ $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (summary.transcriptText.isNotBlank()) {
                    FilterChip(
                        selected = showTranscript,
                        onClick = { showTranscript = !showTranscript },
                        label = { Text(if (showTranscript) "Hide Transcript" else "View Transcript") }
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = onOpenMeetings,
                    label = { Text("Open Meetings Tab") }
                )
            }

            AnimatedVisibility(visible = showTranscript) {
                Text(
                    text = summary.transcriptText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompanionMessageBubble(
    message: CompanionMessage,
    onSpeak: (String) -> Unit,
    onOpenMeetings: () -> Unit
) {
    if (message.isUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = null,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    } else {
        val agent = AgentCatalog.allAgents.firstOrNull { it.number == message.agentNumber }
        val accent = agent?.department?.accentColor() ?: PrecisionBlue
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AgentAvatar(
                number = message.agentNumber,
                color = accent,
                sizeDp = 34
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.agentName,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    IconButton(
                        onClick = { onSpeak(message.text) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = "Read aloud",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (message.executionSteps.isNotEmpty()) {
                    ExecutionTraceCard(steps = message.executionSteps, isLive = false)
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                message.codeArtifacts.forEach { artifact ->
                    CodeArtifactCard(artifact = artifact)
                }
                message.meetingSummary?.let { summary ->
                    BoardMeetingDeliverableCard(summary = summary, onOpenMeetings = onOpenMeetings)
                }
                message.workspaceAction?.let { action ->
                    WorkspaceActionCard(action = action)
                }
                message.rememberedNote?.let { note ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanionStreamingBubble(
    agent: AgentProfile,
    partialText: String,
    liveSteps: List<ExecutionStep>
) {
    val accent = agent.department.accentColor()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AgentAvatar(number = agent.number, color = accent, sizeDp = 34)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = agent.name,
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            if (liveSteps.isNotEmpty()) {
                ExecutionTraceCard(steps = liveSteps, isLive = true)
            }
            if (partialText.isNotBlank()) {
                Text(
                    text = partialText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun QuickStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = null,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MissionItemCard(
    task: AgentTask,
    onDelete: () -> Unit,
    onSpeak: (String) -> Unit
) {
    var expanded by remember(task.id) { mutableStateOf(false) }
    val status = parseTaskStatus(task.status)
    val statusColor = when (status) {
        TaskStatus.COMPLETED -> EmeraldAccent
        TaskStatus.RUNNING -> PrecisionBlue
        TaskStatus.FAILED -> CrimsonAccent
        TaskStatus.PENDING -> SignalAmber
    }

    DeepfindCard(onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${task.department} · ${status.name.lowercase().replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (task.synthesis.isNotBlank()) {
                    Text(text = task.synthesis, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    if (task.synthesis.isNotBlank()) {
                        IconButton(onClick = { onSpeak(task.synthesis) }) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Speak synthesis")
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete mission")
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkspaceActionCard(action: WorkspaceAction) {
    val context = LocalContext.current
    val icon = when (action.type) {
        WorkspaceActionType.EMAIL -> Icons.Rounded.Email
        WorkspaceActionType.SLACK -> Icons.Rounded.Forum
        WorkspaceActionType.WHATSAPP -> Icons.Rounded.Forum
        WorkspaceActionType.SMS -> Icons.Rounded.Sms
        WorkspaceActionType.CALENDAR -> Icons.Rounded.CalendarMonth
        WorkspaceActionType.DIAL -> Icons.Rounded.Call
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.type.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                onClick = { WorkspaceActionRouter.execute(context, action) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = action.type.ctaLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
