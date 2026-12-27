package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.AgentCatalog
import com.example.domain.MEETING_TYPES
import com.example.domain.MeetingRecord
import com.example.domain.UiState
import com.example.ui.AiRunState
import com.example.ui.components.AgentAvatar
import com.example.ui.components.AiRunBanner
import com.example.ui.components.accentColor
import com.example.ui.components.DeepfindCard
import com.example.ui.components.DetailBlock
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PrecisionBlue

@Composable
fun MeetingsScreen(
    meetingsState: UiState<List<MeetingRecord>>,
    meetingAiState: AiRunState,
    onRunMeeting: (String, String, Int) -> Unit,
    onDeleteMeeting: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(MEETING_TYPES.first()) }
    var agenda by remember { mutableStateOf("") }
    var rounds by remember { mutableIntStateOf(2) }
    val (chair, participants) = remember(selectedType) { AgentCatalog.defaultMeetingTeam(selectedType) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(ObsidianVoid)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_boardroom_banner),
                    contentDescription = "AI Boardroom visual banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to ObsidianVoid.copy(alpha = 0.9f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill(text = "AI-ONLY BOARDROOM", color = PrecisionBlue)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Executive & Research Meetings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }
        }

        item {
            DeepfindCard {
                Text("Convene Meeting", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MEETING_TYPES) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.removeSuffix(" Meeting")) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(participants, key = { it.id }) { agent ->
                        AgentAvatar(
                            number = agent.number,
                            color = agent.department.accentColor(),
                            sizeDp = 34
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Chair: ${chair.name} · Panel: ${participants.drop(1).joinToString { it.name }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = agenda,
                    onValueChange = { agenda = it },
                    label = { Text("Meeting agenda / question") },
                    placeholder = { Text("e.g., Evaluate risks in Collatz modular heuristics") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("meeting_agenda_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Rounds:", style = MaterialTheme.typography.labelLarge)
                    listOf(1, 2, 3, 4).forEach { r ->
                        FilterChip(
                            selected = rounds == r,
                            onClick = { rounds = r },
                            label = { Text("$r") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        onRunMeeting(selectedType, agenda, rounds)
                        if (agenda.isNotBlank()) agenda = ""
                    },
                    enabled = meetingAiState !is AiRunState.Running,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("start_meeting_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (meetingAiState is AiRunState.Running) "Meeting In Session..." else "Start AI Boardroom Meeting")
                }
            }
        }

        if (meetingAiState !is AiRunState.Idle) {
            item { AiRunBanner(state = meetingAiState) }
        }

        item {
            SectionHeader(
                title = "Meeting Ledger",
                subtitle = "Transcripts, recorded decisions, and follow-up assignments"
            )
        }

        when (meetingsState) {
            UiState.Loading -> item {
                DeepfindCard { Text("Loading meeting history...", style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Error -> item {
                EmptyStateCard(title = "Unable to load meetings", tip = meetingsState.message)
            }
            is UiState.Success -> {
                if (meetingsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No boardroom transcripts yet",
                            tip = "Select a meeting type and agenda above to convene your specialist panel.",
                            icon = Icons.Rounded.Groups
                        )
                    }
                } else {
                    items(meetingsState.data, key = { it.id }) { meeting ->
                        MeetingHistoryCard(meeting = meeting, onDelete = { onDeleteMeeting(meeting.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun MeetingHistoryCard(
    meeting: MeetingRecord,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    DeepfindCard(onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(text = "${meeting.rounds} ROUNDS · ${meeting.status}", color = EmeraldAccent)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete meeting record",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse transcript" else "Expand transcript",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = meeting.title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = "${meeting.participantIds.size} participants · Agenda: ${meeting.agenda}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (meeting.summary.isNotBlank()) DetailBlock("Executive Summary", meeting.summary)
                if (meeting.decisions.isNotEmpty()) {
                    DetailBlock("Decisions Recorded", meeting.decisions.joinToString("\n") { "• $it" })
                }
                if (meeting.actionItems.isNotEmpty()) {
                    DetailBlock("Follow-up Action Items", meeting.actionItems.joinToString("\n") { "• $it" })
                }
                if (meeting.transcriptText.isNotBlank()) {
                    DetailBlock("Full Meeting Transcript", meeting.transcriptText)
                }
            }
        }
    }
}
