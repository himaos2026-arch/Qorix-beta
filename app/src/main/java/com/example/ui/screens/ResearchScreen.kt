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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ComputationResult
import com.example.domain.EpistemicStatus
import com.example.domain.MATH_AREAS
import com.example.domain.OPEN_PROBLEM_PRESETS
import com.example.domain.ResearchProject
import com.example.domain.UiState
import com.example.domain.parseEpistemicStatus
import com.example.ui.AiRunState
import com.example.ui.components.AiRunBanner
import com.example.ui.components.DeepfindCard
import com.example.ui.components.DetailBlock
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DeptMath
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SignalAmber

@Composable
fun ResearchScreen(
    researchState: UiState<List<ResearchProject>>,
    researchAiState: AiRunState,
    lastComputation: ComputationResult?,
    onCreateProject: (String, String, String) -> Unit,
    onRunComputation: (Int, String) -> Unit,
    onInvestigateProject: (ResearchProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTool by remember { mutableIntStateOf(0) }
    var computeInput by remember { mutableStateOf("27") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val toolLabels = listOf("Collatz", "Goldbach", "Twin Primes", "Factors / Odd Perfect")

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
                    painter = painterResource(id = R.drawable.img_math_lab_banner),
                    contentDescription = "Mathematics Research Laboratory banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to ObsidianVoid.copy(alpha = 0.92f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill(text = "EPISTEMIC STRICT MODE", color = DeptMath)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mathematics Research Lab",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                }
            }
        }

        // Honest epistemic rule banner
        item {
            DeepfindCard(
                containerColor = SignalAmber.copy(alpha = 0.08f),
                borderColor = SignalAmber.copy(alpha = 0.35f)
            ) {
                Text(
                    text = "Experimental evidence is strictly separated from formal proof. Open problems are never marked solved without a complete, independently verified proof (e.g., Lean 4 kernel check on a dedicated worker).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Deterministic On-Device Computation Sandbox
        item {
            DeepfindCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = DeptMath, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("On-Device Compute Sandbox", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Real deterministic arithmetic running locally in Kotlin. Results attach directly to your next AI investigation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(toolLabels.indices.toList()) { idx ->
                        FilterChip(
                            selected = selectedTool == idx,
                            onClick = { selectedTool = idx },
                            label = { Text(toolLabels[idx]) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = computeInput,
                        onValueChange = { computeInput = it.filter { ch -> ch.isDigit() }.take(9) },
                        label = { Text("Positive integer") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("math_compute_input")
                    )
                    Button(
                        onClick = { onRunComputation(selectedTool, computeInput) },
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("math_compute_run_button")
                    ) {
                        Text("Run")
                    }
                }
                lastComputation?.let { res ->
                    Spacer(modifier = Modifier.height(12.dp))
                    StatusPill(text = res.classification, color = DeptMath)
                    Spacer(modifier = Modifier.height(6.dp))
                    DetailBlock("${res.toolName} (${res.inputLabel})", "${res.summary}\n\n${res.details}")
                }
            }
        }

        // Open Problem Quick Presets
        item {
            SectionHeader(
                title = "Research Projects",
                subtitle = "Track conjectures, dead ends, and checkpoints",
                trailing = {
                    OutlinedButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("new_research_project_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New")
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(OPEN_PROBLEM_PRESETS) { preset ->
                    FilterChip(
                        selected = false,
                        onClick = { onCreateProject(preset.title, preset.area, preset.statement) },
                        label = { Text("+ ${preset.title}") }
                    )
                }
            }
        }

        if (researchAiState !is AiRunState.Idle) {
            item { AiRunBanner(state = researchAiState) }
        }

        when (researchState) {
            UiState.Loading -> item {
                DeepfindCard { Text("Loading research projects...", style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Error -> item {
                EmptyStateCard(title = "Unable to load research", tip = researchState.message)
            }
            is UiState.Success -> {
                if (researchState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No research projects yet",
                            tip = "Tap an open problem preset above or create your own investigation.",
                            icon = Icons.Rounded.Science
                        )
                    }
                } else {
                    items(researchState.data, key = { it.id }) { project ->
                        ResearchProjectCard(
                            project = project,
                            isRunning = researchAiState is AiRunState.Running,
                            onInvestigate = { onInvestigateProject(project) },
                            onDelete = { onDeleteProject(project.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateResearchDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, area, stmt ->
                onCreateProject(title, area, stmt)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun ResearchProjectCard(
    project: ResearchProject,
    isRunning: Boolean,
    onInvestigate: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val status = parseEpistemicStatus(project.epistemicStatus)
    val badgeColor = when (status) {
        EpistemicStatus.OPEN_CONJECTURE -> SignalAmber
        EpistemicStatus.EXPERIMENTAL -> DeptMath
        EpistemicStatus.DRAFT_ANALYSIS -> MaterialTheme.colorScheme.primary
        EpistemicStatus.COUNTEREXAMPLE_FOUND, EpistemicStatus.REFUTED -> CrimsonAccent
    }

    DeepfindCard(onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(text = status.label.uppercase(), color = badgeColor)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete research project",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse project" else "Expand project",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = project.title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = project.area,
            style = MaterialTheme.typography.labelMedium,
            color = DeptMath
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = project.problemStatement,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onInvestigate,
            enabled = !isRunning,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Investigation Checkpoint")
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (project.checkpointNote.isNotBlank()) DetailBlock("Latest Checkpoint", project.checkpointNote)
                if (project.lastExperimentSummary.isNotBlank()) DetailBlock("Deterministic Experiment", project.lastExperimentSummary)
                if (project.findings.isNotBlank()) DetailBlock("Findings & Approaches", project.findings)
                if (project.failedApproaches.isNotBlank()) DetailBlock("Dead Ends & Obstructions", project.failedApproaches)
            }
        }
    }
}

@Composable
private fun CreateResearchDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(MATH_AREAS.first()) }
    var statement by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Research Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Project title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MATH_AREAS.take(6)) { a ->
                        FilterChip(
                            selected = area == a,
                            onClick = { area = a },
                            label = { Text(a) }
                        )
                    }
                }
                OutlinedTextField(
                    value = statement,
                    onValueChange = { statement = it },
                    label = { Text("Problem statement") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(title, area, statement.ifBlank { title }) }, enabled = title.isNotBlank()) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
