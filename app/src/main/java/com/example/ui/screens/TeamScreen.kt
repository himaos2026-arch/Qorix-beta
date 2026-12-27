package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AgentCatalog
import com.example.domain.AgentProfile
import com.example.domain.AgentTask
import com.example.domain.Department
import com.example.domain.MeetingRecord
import com.example.domain.UiState
import com.example.ui.AiRunState
import com.example.ui.components.AgentAvatar
import com.example.ui.components.AiRunBanner
import com.example.ui.components.DeepfindCard
import com.example.ui.components.DetailBlock
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.accentColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeamScreen(
    tasksState: UiState<List<AgentTask>>,
    meetingsState: UiState<List<MeetingRecord>>,
    consultAiState: AiRunState,
    onConsultAgent: (AgentProfile, String) -> Unit,
    onResetConsult: () -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf<Department?>(null) }
    var activeAgent by remember { mutableStateOf<AgentProfile?>(null) }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val meetings = (meetingsState as? UiState.Success)?.data.orEmpty()

    val filteredAgents = remember(searchQuery, selectedDept) {
        val q = searchQuery.trim().lowercase()
        AgentCatalog.allAgents.filter { agent ->
            val matchesDept = selectedDept == null || agent.department == selectedDept
            val matchesQuery = q.isEmpty() ||
                agent.name.lowercase().contains(q) ||
                agent.role.lowercase().contains(q) ||
                agent.expertise.lowercase().contains(q) ||
                agent.capabilities.any { it.lowercase().contains(q) } ||
                agent.tools.any { it.lowercase().contains(q) }
            matchesDept && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "QORIX · 9-Agent AI Team",
                    subtitle = "${filteredAgents.size} of 9 specialists · tap any agent for profile & direct chat"
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search agent, responsibility, or skill...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agent_search_input")
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedDept == null,
                        onClick = { selectedDept = null },
                        label = { Text("All (9)") },
                        modifier = Modifier.testTag("dept_filter_all")
                    )
                }
                items(Department.entries) { dept ->
                    FilterChip(
                        selected = selectedDept == dept,
                        onClick = { selectedDept = if (selectedDept == dept) null else dept },
                        label = { Text(dept.shortLabel) },
                        modifier = Modifier.testTag("dept_filter_${dept.code}")
                    )
                }
            }
        }

        if (filteredAgents.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching agents",
                    tip = "Try a different keyword or clear the filter.",
                    icon = Icons.Rounded.Search
                )
            }
        } else {
            items(filteredAgents, key = { it.id }) { agent ->
                val accent = agent.department.accentColor()
                val missionCount = tasks.count { agent.id in it.selectedAgentIds }
                val meetingCount = meetings.count { agent.id in it.participantIds || agent.id == it.chairpersonId }
                AgentDirectoryCard(
                    agent = agent,
                    accent = accent,
                    missionCount = missionCount,
                    meetingCount = meetingCount,
                    onClick = {
                        onResetConsult()
                        activeAgent = agent
                    }
                )
            }
        }
    }

    activeAgent?.let { agent ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val missionCount = remember(tasks, agent.id) { tasks.count { agent.id in it.selectedAgentIds } }
        val meetingCount = remember(meetings, agent.id) { meetings.count { agent.id in it.participantIds || agent.id == it.chairpersonId } }
        var inquiry by remember(agent.id) { mutableStateOf("") }
        val accent = agent.department.accentColor()

        ModalBottomSheet(
            onDismissRequest = {
                onResetConsult()
                activeAgent = null
            },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AgentAvatar(number = agent.number, color = accent, sizeDp = 52)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = agent.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = agent.role,
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusPill(text = "#${agent.number}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (agent.canChairMeetings) StatusPill(text = "CHAIR", color = MaterialTheme.colorScheme.primary)
                            if (agent.canCritique) StatusPill(text = "CRITIC", color = MaterialTheme.colorScheme.tertiary)
                            StatusPill(text = agent.permissionLevel, color = accent)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileMetricTile(
                        icon = Icons.Rounded.RocketLaunch,
                        label = "Missions",
                        value = missionCount.toString(),
                        accent = accent,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileMetricTile(
                        icon = Icons.Rounded.Groups,
                        label = "Meetings",
                        value = meetingCount.toString(),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                DetailBlock("Expertise Profile", agent.expertise)

                if (agent.capabilities.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "CORE CAPABILITIES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            agent.capabilities.forEach { cap ->
                                StatusPill(text = cap, color = accent)
                            }
                        }
                    }
                }

                DetailBlock("System Instruction", agent.systemInstruction)
                DetailBlock("Team Coordination", agent.communicationRule)
                DetailBlock("Verification Rule", agent.verificationRule)
                DetailBlock(
                    "Tools & Memory Scope",
                    "Tools: ${agent.tools.joinToString(", ")}\nPermissions: ${agent.permissionLevel}\nMemory Scope: ${agent.memoryScope}"
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Direct Consultation", style = MaterialTheme.typography.titleMedium)
                }

                SuggestionChip(
                    onClick = { inquiry = agent.starterPrompt },
                    label = {
                        Text(
                            text = "Try: ${agent.starterPrompt}",
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("agent_starter_prompt_chip")
                )

                OutlinedTextField(
                    value = inquiry,
                    onValueChange = { inquiry = it },
                    label = { Text("Ask ${agent.name}") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("agent_consult_input")
                )
                Button(
                    onClick = { onConsultAgent(agent, inquiry) },
                    enabled = inquiry.isNotBlank() && consultAiState !is AiRunState.Running,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("agent_consult_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send to ${agent.name}")
                }

                if (consultAiState !is AiRunState.Idle) {
                    AiRunBanner(state = consultAiState)
                    if (consultAiState is AiRunState.Success && consultAiState.output.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(onClick = { onSpeakText(consultAiState.output) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "Read answer aloud")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgentDirectoryCard(
    agent: AgentProfile,
    accent: Color,
    missionCount: Int,
    meetingCount: Int,
    onClick: () -> Unit
) {
    DeepfindCard(
        onClick = onClick,
        modifier = Modifier.testTag("agent_card_${agent.id}")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            AgentAvatar(number = agent.number, color = accent, sizeDp = 46)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = agent.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (missionCount + meetingCount > 0) {
                        StatusPill(text = "${missionCount + meetingCount} RUNS", color = accent)
                    } else {
                        StatusPill(text = "#${agent.number}", color = accent)
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = agent.role,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = agent.expertise,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    agent.capabilities.take(2).forEach { cap ->
                        StatusPill(text = cap, color = accent)
                    }
                    if (agent.canChairMeetings) {
                        StatusPill(text = "CHAIR", color = MaterialTheme.colorScheme.primary)
                    }
                    if (agent.canCritique) {
                        StatusPill(text = "CRITIC", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = accent.copy(alpha = 0.08f),
        border = null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
