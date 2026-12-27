package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ANSWER_STYLES
import com.example.domain.EXAM_BOARDS
import com.example.domain.ExamMode
import com.example.domain.ExamReport
import com.example.domain.UiState
import com.example.ui.AiRunState
import com.example.ui.components.AiRunBanner
import com.example.ui.components.DeepfindCard
import com.example.ui.components.DetailBlock
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeptExam
import com.example.ui.theme.SignalAmber

@Composable
fun ExamsScreen(
    examsState: UiState<List<ExamReport>>,
    examAiState: AiRunState,
    onRunExamTool: (ExamMode, String, String, String, String, String, Bitmap?) -> Unit,
    onDeleteExam: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(ExamMode.ANSWER_GENERATOR) }
    var board by remember { mutableStateOf(EXAM_BOARDS.first()) }
    var classLevel by remember { mutableStateOf("Class 12") }
    var subject by remember { mutableStateOf("Mathematics") }
    var style by remember { mutableStateOf(ANSWER_STYLES[2]) }
    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedBitmap = loadScaledBitmap(context.contentResolver, uri, maxDim = 1280)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Exam Intelligence Center",
                subtitle = "Answers, AutoCheck evaluation & PYQ patterns"
            )
        }

        item {
            DeepfindCard {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ExamMode.entries) { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Board / Curriculum", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EXAM_BOARDS) { b ->
                        FilterChip(
                            selected = board == b,
                            onClick = { board = b },
                            label = { Text(b) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = classLevel,
                        onValueChange = { classLevel = it },
                        label = { Text("Class / Level") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (mode == ExamMode.ANSWER_GENERATOR) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ANSWER_STYLES) { s ->
                            FilterChip(
                                selected = style == s,
                                onClick = { style = s },
                                label = { Text(s) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = {
                        Text(
                            when (mode) {
                                ExamMode.ANSWER_GENERATOR -> "Paste question(s) or marks"
                                ExamMode.AUTO_CHECK -> "Paste student answer to evaluate"
                                ExamMode.PYQ_ANALYSIS -> "Paste previous-year questions"
                            }
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exam_input_field")
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("exam_attach_photo_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (attachedBitmap == null) "Attach Sheet Photo" else "Change Photo")
                    }
                    if (attachedBitmap != null) {
                        IconButton(onClick = { attachedBitmap = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove attached photo")
                        }
                    }
                }

                attachedBitmap?.let { bmp ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Attached question paper or answer sheet",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Notice: Marks and rubrics generated by QORIX are estimates only — never official $board results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SignalAmber
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onRunExamTool(mode, board, classLevel, subject, style, inputText, attachedBitmap)
                    },
                    enabled = examAiState !is AiRunState.Running,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("exam_run_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (examAiState is AiRunState.Running) "Analyzing..." else "Run ${mode.label}")
                }
            }
        }

        if (examAiState !is AiRunState.Idle) {
            item { AiRunBanner(state = examAiState) }
        }

        item {
            SectionHeader(
                title = "Saved Exam Reports",
                subtitle = "Review past generated answers, AutoCheck reports & PYQ scans"
            )
        }

        when (examsState) {
            UiState.Loading -> item {
                DeepfindCard { Text("Loading exam reports...", style = MaterialTheme.typography.bodyMedium) }
            }
            is UiState.Error -> item {
                EmptyStateCard(title = "Unable to load exam reports", tip = examsState.message)
            }
            is UiState.Success -> {
                if (examsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No exam reports yet",
                            tip = "Paste a question or pick a photo of a handwritten sheet using the Photo Picker.",
                            icon = Icons.Rounded.School
                        )
                    }
                } else {
                    items(examsState.data, key = { it.id }) { report ->
                        ExamReportCard(report = report, onDelete = { onDeleteExam(report.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamReportCard(
    report: ExamReport,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    DeepfindCard(onClick = { expanded = !expanded }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusPill(text = "${report.board} · ${report.mode.replace('_', ' ')}", color = DeptExam)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete exam report",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse report" else "Expand report",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = report.title, style = MaterialTheme.typography.titleMedium)
        Text(
            text = "${report.classLevel} · ${report.subject} · ${report.answerStyle}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = report.disclaimer,
                    style = MaterialTheme.typography.labelSmall,
                    color = SignalAmber
                )
                DetailBlock("Input", report.sourceQuestionText)
                DetailBlock("Output", report.outputText)
            }
        }
    }
}

private fun loadScaledBitmap(
    resolver: android.content.ContentResolver,
    uri: Uri,
    maxDim: Int
): Bitmap? {
    return try {
        val raw = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return null
        val width = raw.width
        val height = raw.height
        val largest = maxOf(width, height)
        if (largest <= maxDim) return raw
        val ratio = maxDim.toFloat() / largest.toFloat()
        Bitmap.createScaledBitmap(raw, (width * ratio).toInt().coerceAtLeast(1), (height * ratio).toInt().coerceAtLeast(1), true)
    } catch (_: Exception) {
        null
    }
}
