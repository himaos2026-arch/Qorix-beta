package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ComputationResult
import com.example.core.DeepfindErrorFormatter
import com.example.core.AssistantVoiceStyle
import com.example.core.McpClientManager
import com.example.core.McpServerConfig
import com.example.core.WorkspaceActionRouter
import com.example.core.FormattedDeepfindError
import com.example.core.DeepfindPreferences
import com.example.core.MathComputeEngine
import com.example.core.NetworkMonitor
import com.example.core.PreferencesStore
import com.example.data.DeepFindAiEngine
import com.example.data.DeepfindRepository
import com.example.domain.AgentCatalog
import com.example.domain.AgentProfile
import com.example.domain.AgentTask
import com.example.domain.CodeArtifact
import com.example.domain.CompanionMessage
import com.example.domain.ExecutionStep
import com.example.domain.ExecutionStepStatus
import com.example.domain.MeetingCallSummary
import com.example.domain.AuditLog
import com.example.domain.Department
import com.example.domain.EpistemicStatus
import com.example.domain.ExamMode
import com.example.domain.ExamReport
import com.example.domain.MeetingRecord
import com.example.domain.MeetingStatus
import com.example.domain.MemoryCategory
import com.example.domain.MemoryItem
import com.example.domain.ResearchProject
import com.example.domain.TaskStatus
import com.example.domain.UiState
import com.example.ui.theme.ThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "DeepfindViewModel"

sealed interface AiRunState {
    data object Idle : AiRunState
    data class Running(val label: String, val partialText: String = "") : AiRunState
    data class Success(val message: String, val output: String = "") : AiRunState
    data class Error(
        val message: String,
        val title: String = "Unable to Complete Action",
        val guidance: String? = null,
        val code: String? = null
    ) : AiRunState {
        companion object {
            fun from(err: FormattedDeepfindError) = Error(
                message = err.detail,
                title = err.title,
                guidance = err.guidance,
                code = err.code
            )
        }
    }
}

class DeepfindViewModel(
    private val repository: DeepfindRepository,
    private val aiEngine: DeepFindAiEngine,
    private val preferencesStore: PreferencesStore,
    private val networkMonitor: NetworkMonitor? = null
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = (networkMonitor?.isOnlineFlow ?: kotlinx.coroutines.flow.flowOf(true))
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = networkMonitor?.isCurrentlyOnline() ?: true
        )

    init {
        viewModelScope.launch {
            repository.observeCompanionMessages().collect { persisted ->
                if (persisted.isNotEmpty() && _companionMessages.value.isEmpty()) {
                    _companionMessages.value = persisted
                }
            }
        }
    }

    private fun <T> Flow<List<T>>.asUiState(label: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(DeepfindErrorFormatter.format(rootError, "sync of $label").asInlineNotice()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val preferences: StateFlow<DeepfindPreferences> = preferencesStore.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DeepfindPreferences()
        )

    val tasksState: StateFlow<UiState<List<AgentTask>>> = repository.observeTasks().asUiState("tasks")
    val meetingsState: StateFlow<UiState<List<MeetingRecord>>> = repository.observeMeetings().asUiState("meetings")
    val researchState: StateFlow<UiState<List<ResearchProject>>> = repository.observeResearch().asUiState("research")
    val examsState: StateFlow<UiState<List<ExamReport>>> = repository.observeExams().asUiState("exam reports")
    val memoriesState: StateFlow<UiState<List<MemoryItem>>> = repository.observeMemories().asUiState("memories")
    val auditLogsState: StateFlow<UiState<List<AuditLog>>> = repository.observeAuditLogs().asUiState("audit logs")

    private val _missionAiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val missionAiState: StateFlow<AiRunState> = _missionAiState.asStateFlow()

    private val _consultAiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val consultAiState: StateFlow<AiRunState> = _consultAiState.asStateFlow()

    private val _meetingAiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val meetingAiState: StateFlow<AiRunState> = _meetingAiState.asStateFlow()

    private val _researchAiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val researchAiState: StateFlow<AiRunState> = _researchAiState.asStateFlow()

    private val _examAiState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val examAiState: StateFlow<AiRunState> = _examAiState.asStateFlow()

    private val _lastComputation = MutableStateFlow<ComputationResult?>(null)
    val lastComputation: StateFlow<ComputationResult?> = _lastComputation.asStateFlow()

    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    fun clearNotice() { _notice.value = null }
    fun resetMissionState() { _missionAiState.value = AiRunState.Idle }
    fun resetConsultState() { _consultAiState.value = AiRunState.Idle }
    fun resetMeetingState() { _meetingAiState.value = AiRunState.Idle }
    fun resetResearchState() { _researchAiState.value = AiRunState.Idle }
    fun resetExamState() { _examAiState.value = AiRunState.Idle }


    // --- Real MCP (Model Context Protocol) Hub State ---
    val mcpServers: StateFlow<List<McpServerConfig>> = preferencesStore.mcpServersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), McpClientManager.defaultBlueprints())

    private val _mcpStatusMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val mcpStatusMap: StateFlow<Map<String, String>> = _mcpStatusMap.asStateFlow()

    fun updateMcpServer(serverId: String, endpointUrl: String, authToken: String, enabled: Boolean) {
        viewModelScope.launch {
            val updated = mcpServers.value.map { s ->
                if (s.id == serverId) s.copy(endpointUrl = endpointUrl.trim(), authToken = authToken.trim(), enabled = enabled) else s
            }
            preferencesStore.saveMcpServers(updated)
            _notice.value = "MCP configuration saved."
        }
    }

    fun toggleMcpServer(serverId: String, enabled: Boolean) {
        viewModelScope.launch {
            val updated = mcpServers.value.map { s ->
                if (s.id == serverId) s.copy(enabled = enabled) else s
            }
            preferencesStore.saveMcpServers(updated)
        }
    }

    fun testMcpConnection(serverId: String, endpointUrl: String, authToken: String) {
        viewModelScope.launch {
            val current = mcpServers.value.firstOrNull { it.id == serverId } ?: return@launch
            val candidate = current.copy(endpointUrl = endpointUrl.trim(), authToken = authToken.trim())
            _mcpStatusMap.value = _mcpStatusMap.value + (serverId to "Connecting via MCP JSON-RPC 2.0...")
            val result = McpClientManager.testAndDiscover(candidate)
            _mcpStatusMap.value = _mcpStatusMap.value + (serverId to result.message)
            val updated = mcpServers.value.map { s ->
                if (s.id == serverId) {
                    candidate.copy(
                        enabled = if (result.ok) true else s.enabled,
                        discoveredTools = if (result.ok) result.tools else s.discoveredTools
                    )
                } else s
            }
            preferencesStore.saveMcpServers(updated)
            if (result.ok) {
                repository.logAuditEvent("MCP_SYNC", "Connected ${result.serverName} (${result.tools.size} tools)", "Security Agent")
            }
            _notice.value = result.message
        }
    }

    private fun memoryContextString(): String {
        val items = (memoriesState.value as? UiState.Success)?.data.orEmpty().take(8)
        val memLines = items.joinToString("\n") { "- [${it.category}] ${it.title}: ${it.content}" }
        val activeMcp = mcpServers.value.filter { it.enabled && it.endpointUrl.isNotBlank() }
        if (activeMcp.isEmpty()) return memLines
        val mcpLines = activeMcp.joinToString("\n") { srv ->
            val tools = srv.discoveredTools.take(6).joinToString(", ") { it.name }.ifBlank { "ready" }
            "- [MCP:${srv.name}] (${srv.category}) tools: $tools"
        }
        return listOf(memLines, "Connected MCP Tools:\n$mcpLines").filter { it.isNotBlank() }.joinToString("\n\n")
    }

    private fun checkAiAllowed(target: MutableStateFlow<AiRunState>): Boolean {
        if (preferences.value.emergencyAiHalt) {
            target.value = AiRunState.Error.from(DeepfindErrorFormatter.halted())
            return false
        }
        return true
    }

    // --- 1. Multi-Agent Collaboration Mission ---
    fun launchMission(prompt: String, preferredDept: Department? = null) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) {
            _missionAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.validation("Mission Brief Needed", "Add a short goal or question before launching your specialist team.", "Describe what you want accomplished and tap Run Mission."))
            return
        }
        if (!checkAiAllowed(_missionAiState)) return

        val team = AgentCatalog.autoSelectTeam(trimmed, preferredDept)
        val deptName = preferredDept?.displayName ?: team.getOrNull(1)?.department?.displayName ?: Department.LEADERSHIP.displayName
        val title = trimmed.take(64).let { if (trimmed.length > 64) "$it..." else it }

        viewModelScope.launch {
            _missionAiState.value = AiRunState.Running("Orchestrating ${team.size} specialists...")
            val createdId = repository.createTask(
                title = title,
                prompt = trimmed,
                department = deptName,
                selectedAgentIds = team.map { it.id },
                status = TaskStatus.RUNNING,
                planSummary = "Dispatching to: ${team.joinToString { it.name }}"
            ).getOrNull()

            try {
                preferencesStore.incrementAiCalls()
                val result = aiEngine.runCollaborationMission(
                    userPrompt = trimmed,
                    team = team,
                    memoryContext = memoryContextString(),
                    preferFast = preferences.value.preferFastModel
                )
                if (createdId != null) {
                    repository.updateTaskResult(
                        taskId = createdId,
                        status = TaskStatus.COMPLETED,
                        planSummary = result.planSummary,
                        agentContributions = result.agentContributions,
                        synthesis = result.synthesis
                    )
                }
                _missionAiState.value = AiRunState.Success("Mission completed by ${team.size} specialists.", result.synthesis)
                _notice.value = "Mission saved to Command Center."
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Mission timed out", e)
                if (createdId != null) {
                    repository.updateTaskResult(createdId, TaskStatus.FAILED, "Timed out", "", "Request timed out.")
                }
                _missionAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "multi-agent mission"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Mission failed", e)
                if (createdId != null) {
                    repository.updateTaskResult(createdId, TaskStatus.FAILED, "Execution error", "", e.localizedMessage.orEmpty())
                }
                _missionAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "multi-agent mission"))
            }
        }
    }

    // --- 2. Direct Specialist Consultation ---
    fun consultAgent(agent: AgentProfile, message: String) {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        if (!checkAiAllowed(_consultAiState)) return

        viewModelScope.launch {
            _consultAiState.value = AiRunState.Running("${agent.name} is thinking...")
            try {
                preferencesStore.incrementAiCalls()
                val output = aiEngine.consultSingleAgent(
                    agent = agent,
                    userMessage = trimmed,
                    memoryContext = memoryContextString(),
                    preferFast = preferences.value.preferFastModel,
                    onStreamUpdate = { partial ->
                        _consultAiState.value = AiRunState.Running("${agent.name} is responding...", partial)
                    }
                )
                repository.logAuditEvent("AGENT_CONSULT", "Consulted ${agent.name} (#${agent.number})", agent.name)
                _consultAiState.value = AiRunState.Success(agent.name, output)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Consult timed out", e)
                _consultAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "specialist consultation"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Consult failed", e)
                _consultAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "specialist consultation"))
            }
        }
    }

    // --- 3. AI Boardroom Meeting ---
    fun runMeeting(
        meetingType: String,
        agenda: String,
        rounds: Int
    ) {
        val trimmed = agenda.trim()
        if (trimmed.isEmpty()) {
            _meetingAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.validation("Agenda Required", "Provide a topic or decision question so the boardroom panel can deliberate.", "Type a brief agenda above and start the meeting."))
            return
        }
        if (!checkAiAllowed(_meetingAiState)) return

        val (chair, participants) = AgentCatalog.defaultMeetingTeam(meetingType)
        viewModelScope.launch {
            _meetingAiState.value = AiRunState.Running("Convening ${participants.size} agents in boardroom...")
            try {
                preferencesStore.incrementAiCalls()
                val output = aiEngine.runBoardroomMeeting(
                    meetingType = meetingType,
                    agenda = trimmed,
                    chair = chair,
                    participants = participants,
                    rounds = rounds.coerceIn(1, 5),
                    memoryContext = memoryContextString(),
                    preferFast = preferences.value.preferFastModel
                )
                repository.saveMeeting(
                    title = "$meetingType: ${trimmed.take(48)}",
                    meetingType = meetingType,
                    agenda = trimmed,
                    participantIds = participants.map { it.id },
                    chairpersonId = chair.id,
                    status = MeetingStatus.COMPLETED,
                    rounds = rounds.coerceIn(1, 5),
                    transcriptText = output.transcriptText,
                    summary = output.summary,
                    decisions = output.decisions,
                    actionItems = output.actionItems
                )
                _meetingAiState.value = AiRunState.Success("Meeting minutes recorded.", output.summary)
                _notice.value = "Boardroom meeting saved."
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Meeting timed out", e)
                _meetingAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "boardroom meeting"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Meeting failed", e)
                _meetingAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "boardroom meeting"))
            }
        }
    }

    // --- 4. Mathematics & Scientific Research Lab ---
    fun createResearchProject(title: String, area: String, statement: String) {
        if (title.isBlank()) {
            _notice.value = "Enter a project title."
            return
        }
        viewModelScope.launch {
            repository.createResearchProject(title, area, statement)
                .onSuccess { _notice.value = "Research project created." }
                .onFailure { _notice.value = DeepfindErrorFormatter.format(it, "research project").asInlineNotice() }
        }
    }

    fun runDeterministicComputation(toolIndex: Int, rawInput: String) {
        val number = rawInput.trim().toLongOrNull()
        if (number == null || number <= 0L) {
            _notice.value = "Enter a positive integer for computation."
            return
        }
        val result = when (toolIndex) {
            0 -> MathComputeEngine.analyzeCollatz(number)
            1 -> MathComputeEngine.checkGoldbach(number)
            2 -> MathComputeEngine.scanTwinPrimes(number)
            else -> MathComputeEngine.checkPrimeFactorsAndAbundance(number)
        }
        _lastComputation.value = result
        _notice.value = "${result.toolName} complete (experimental)."
    }

    fun investigateProject(project: ResearchProject) {
        if (!checkAiAllowed(_researchAiState)) return
        viewModelScope.launch {
            _researchAiState.value = AiRunState.Running("Investigating ${project.title}...")
            try {
                preferencesStore.incrementAiCalls()
                val expSummary = _lastComputation.value?.let { "${it.toolName} (${it.inputLabel}): ${it.summary}\n${it.details}" }
                    ?: project.lastExperimentSummary
                val analysis = aiEngine.runResearchInvestigation(
                    title = project.title,
                    area = project.area,
                    problemStatement = project.problemStatement,
                    experimentContext = expSummary,
                    preferFast = preferences.value.preferFastModel
                )
                repository.updateResearchProject(
                    projectId = project.id,
                    epistemicStatus = analysis.epistemicStatus,
                    findings = analysis.findings,
                    failedApproaches = analysis.failedApproaches,
                    lastExperimentSummary = expSummary,
                    checkpointNote = analysis.checkpointNote
                )
                repository.logAuditEvent("RESEARCH_RUN", "Analyzed ${project.title} (${analysis.epistemicStatus.label})", "Math Agent")
                _researchAiState.value = AiRunState.Success("Research checkpoint saved (${analysis.epistemicStatus.label}).", analysis.checkpointNote)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Research timed out", e)
                _researchAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "research investigation"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Research failed", e)
                _researchAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "research investigation"))
            }
        }
    }

    // --- 5. Exam Intelligence Center ---
    fun runExamTool(
        mode: ExamMode,
        board: String,
        classLevel: String,
        subject: String,
        answerStyle: String,
        inputText: String,
        attachedBitmap: Bitmap?
    ) {
        if (inputText.isBlank() && attachedBitmap == null) {
            _examAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.validation("Input Required", "Paste a question or answer, or attach a clear photo of your sheet.", "Use the Photo Picker or text box above to begin."))
            return
        }
        if (!checkAiAllowed(_examAiState)) return

        viewModelScope.launch {
            _examAiState.value = AiRunState.Running("Running ${mode.label} ($board)...")
            try {
                preferencesStore.incrementAiCalls()
                val output = aiEngine.runExamIntelligence(
                    mode = mode,
                    board = board,
                    classLevel = classLevel,
                    subject = subject,
                    answerStyle = answerStyle,
                    questionOrAnswerText = inputText,
                    attachedImage = attachedBitmap,
                    preferFast = preferences.value.preferFastModel,
                    onStreamUpdate = { partial ->
                        _examAiState.value = AiRunState.Running("Streaming ${mode.label}...", partial)
                    }
                )
                val disclaimer = "AI-generated estimate (${mode.label}), not an official $board marking scheme or grade."
                repository.saveExamReport(
                    title = "${mode.label} · $board $subject",
                    board = board,
                    classLevel = classLevel,
                    subject = subject,
                    mode = mode,
                    answerStyle = answerStyle,
                    sourceQuestionText = inputText.ifBlank { "[Image attached via Photo Picker]" },
                    outputText = output,
                    disclaimer = disclaimer
                )
                _examAiState.value = AiRunState.Success("Saved to Exam Reports.", output)
                _notice.value = "Exam report saved."
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Exam tool timed out", e)
                _examAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "exam evaluation"))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Exam tool failed", e)
                _examAiState.value = AiRunState.Error.from(DeepfindErrorFormatter.format(e, "exam evaluation"))
            }
        }
    }

    // --- 6. Memories & Cleanup ---
    fun addMemory(title: String, content: String, category: MemoryCategory) {
        if (title.isBlank() || content.isBlank()) {
            _notice.value = "Both title and content are required."
            return
        }
        viewModelScope.launch {
            repository.addMemory(title, content, category)
                .onSuccess { _notice.value = "Memory saved." }
                .onFailure { _notice.value = DeepfindErrorFormatter.format(it, "memory save").asInlineNotice() }
        }
    }

    fun deleteItem(subcollection: String, id: String, label: String) {
        viewModelScope.launch {
            repository.deleteDocument(subcollection, id)
                .onSuccess { _notice.value = "$label deleted." }
                .onFailure { _notice.value = DeepfindErrorFormatter.format(it, "delete action").asInlineNotice() }
        }
    }

    // --- 7. Preferences ---
    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { preferencesStore.setThemeMode(mode) } }
    fun setPreferFastModel(enabled: Boolean) { viewModelScope.launch { preferencesStore.setPreferFastModel(enabled) } }
    fun setEmergencyAiHalt(halted: Boolean) {
        viewModelScope.launch {
            preferencesStore.setEmergencyAiHalt(halted)
            repository.logAuditEvent(
                eventType = if (halted) "EMERGENCY_HALT_ON" else "EMERGENCY_HALT_OFF",
                summary = if (halted) "Owner activated Emergency AI Halt." else "Owner resumed AI execution.",
                actor = "Security Agent"
            )
            _notice.value = if (halted) "Emergency AI Halt enabled." else "AI agents resumed."
        }
    }
    fun setTtsEnabled(enabled: Boolean) { viewModelScope.launch { preferencesStore.setTtsEnabled(enabled) } }
    fun setTtsSpeechRate(rate: Float) { viewModelScope.launch { preferencesStore.setTtsSpeechRate(rate) } }
    fun setAssistantVoiceStyle(style: AssistantVoiceStyle) {
        viewModelScope.launch {
            preferencesStore.setAssistantVoiceStyle(style)
            _notice.value = "Agent #9 voice set to ${style.label}."
        }
    }
    fun setOnboardingCompleted(completed: Boolean) {
        viewModelScope.launch { preferencesStore.setOnboardingCompleted(completed) }
    }
    fun completeOnboarding(name: String, language: String) {
        val cleanName = name.trim().ifBlank { "Member" }
        viewModelScope.launch {
            preferencesStore.setUserProfileOnboarding(cleanName, true)
            preferencesStore.setLanguage(language)
            preferencesStore.setOnboardingCompleted(true)
            repository.addMemory("User Full Name", cleanName, MemoryCategory.PREFERENCE)
            repository.addMemory("Preferred Language", language, MemoryCategory.PREFERENCE)
            _notice.value = "Welcome, $cleanName."
        }
    }

    private val _companionMessages = MutableStateFlow<List<CompanionMessage>>(emptyList())
    val companionMessages: StateFlow<List<CompanionMessage>> = _companionMessages.asStateFlow()

    // null = Auto-route to best specialist (defaulting to Personal Assistant #9)
    private val _pinnedCompanionAgent = MutableStateFlow<AgentProfile?>(null)
    val pinnedCompanionAgent: StateFlow<AgentProfile?> = _pinnedCompanionAgent.asStateFlow()

    private val _companionStreamingText = MutableStateFlow("")
    val companionStreamingText: StateFlow<String> = _companionStreamingText.asStateFlow()

    private val _isCompanionThinking = MutableStateFlow(false)
    val isCompanionThinking: StateFlow<Boolean> = _isCompanionThinking.asStateFlow()

    private val _activeSpeakingAgent = MutableStateFlow(AgentCatalog.byId("agent_09") ?: AgentCatalog.allAgents.last())
    val activeSpeakingAgent: StateFlow<AgentProfile> = _activeSpeakingAgent.asStateFlow()

    private val _liveExecutionSteps = MutableStateFlow<List<ExecutionStep>>(emptyList())
    val liveExecutionSteps: StateFlow<List<ExecutionStep>> = _liveExecutionSteps.asStateFlow()

    private val _companionFollowUps = MutableStateFlow(
        listOf(
            "Call a board meeting on my next project",
            "Plan my day step by step",
            "Help me study for an exam"
        )
    )
    val companionFollowUps: StateFlow<List<String>> = _companionFollowUps.asStateFlow()

    fun selectCompanionAgent(agent: AgentProfile?) {
        _pinnedCompanionAgent.value = agent
        _activeSpeakingAgent.value = agent ?: (AgentCatalog.byId("agent_09") ?: AgentCatalog.allAgents.last())
    }

    fun clearCompanionThread() {
        _companionMessages.value = emptyList()
        _companionStreamingText.value = ""
        _liveExecutionSteps.value = emptyList()
        viewModelScope.launch { repository.clearCompanionMessages() }
        _companionFollowUps.value = listOf(
            "Call a board meeting on my next project",
            "Plan my day step by step",
            "Help me study for an exam"
        )
    }


    private fun isCodingIntent(text: String): Boolean {
        val lower = text.lowercase()
        val keywords = listOf(
            "code", "coding", "full stack", "fullstack", "full-stack",
            "frontend", "backend", "database", "schema", "devops", "docker", "ci/cd",
            "react", "next.js", "nextjs", "vue", "svelte", "angular", "tailwind",
            "node", "express", "fastapi", "django", "flask", "spring", "laravel",
            "kotlin", "python", "java", "javascript", "typescript", "golang", "rust", "php", "flutter", "swift",
            "html", "css", "sql", "postgres", "postgresql", "mongodb", "mysql", "redis", "prisma", "supabase",
            "jetpack compose", "compose", "android", "gradle", "graphql", "rest api",
            "function", "script", "api", "debug", "fix bug", "fix error", "refactor",
            "algorithm", "regex", "json", "firebase", "firestore", "implement", "build an app", "deploy"
        )
        return keywords.any { it in lower }
    }

    private fun extractCodeArtifacts(raw: String): Pair<String, List<CodeArtifact>> {
        val regex = Regex("""```([a-zA-Z0-9+#._-]*)\s*\n([\s\S]*?)```""")
        val fileHintRegex = Regex("""^(?://|#|--|/\*)\s*([\w./-]+\.[a-zA-Z0-9]+|Dockerfile|docker-compose\.ya?ml)""")
        val artifacts = mutableListOf<CodeArtifact>()
        var index = 1
        val prose = regex.replace(raw) { match ->
            val lang = match.groupValues[1].trim().ifBlank { "code" }
            val body = match.groupValues[2].trimEnd()
            val firstLine = body.lineSequence().firstOrNull()?.trim().orEmpty()
            val hintedPath = fileHintRegex.find(firstLine)?.groupValues?.getOrNull(1)
            val ext = when (lang.lowercase()) {
                "tsx" -> "tsx"
                "jsx" -> "jsx"
                "typescript", "ts" -> "ts"
                "javascript", "js" -> "js"
                "kotlin", "kt" -> "kt"
                "python", "py" -> "py"
                "go", "golang" -> "go"
                "java" -> "java"
                "html" -> "html"
                "css", "scss" -> "css"
                "json" -> "json"
                "yaml", "yml" -> "yml"
                "sql" -> "sql"
                "dockerfile" -> "Dockerfile"
                "bash", "sh" -> "sh"
                else -> "txt"
            }
            val filename = hintedPath ?: if (ext == "Dockerfile") "Dockerfile" else if (artifacts.isEmpty()) "App.$ext" else "Module_${index}.$ext"
            val lowerFile = filename.lowercase()
            val layer = when {
                "docker" in lowerFile || ext in listOf("yml", "sh") -> "DEVOPS"
                ext == "sql" || "schema" in lowerFile || "migration" in lowerFile || "rules" in lowerFile -> "DATABASE"
                ext == "kt" || ext == "swift" || "android" in lowerFile || "screen" in lowerFile -> "MOBILE"
                ext in listOf("tsx", "jsx", "html", "css", "scss") || "frontend" in lowerFile || "client" in lowerFile -> "FRONTEND"
                ext in listOf("py", "go", "java") || "server" in lowerFile || "api" in lowerFile || "backend" in lowerFile -> "BACKEND"
                else -> "FULL-STACK"
            }
            artifacts.add(CodeArtifact(filename = filename, language = lang.uppercase(), code = body, layer = layer))
            index++
            ""
        }.replace(Regex("\\n{3,}"), "\n\n").trim()
        return prose to artifacts
    }

    private fun isBoardMeetingIntent(text: String): Boolean {
        val lower = text.lowercase()
        val keywords = listOf(
            "board meeting", "boardroom", "call a meeting", "call meeting",
            "convene meeting", "convene a meeting", "hold a meeting",
            "start a meeting", "executive meeting", "strategy meeting",
            "team meeting", "call the board", "summon the board"
        )
        return keywords.any { it in lower }
    }

    private fun inferMeetingType(text: String): String {
        val lower = text.lowercase()
        return when {
            "security" in lower || "privacy" in lower || "audit" in lower -> "Security Meeting"
            "code" in lower || "coding" in lower || "app" in lower || "architecture" in lower -> "Coding Meeting"
            "math" in lower || "conjecture" in lower || "proof" in lower -> "Mathematics Meeting"
            "exam" in lower || "cbse" in lower || "study" in lower -> "Examination Review Meeting"
            "research" in lower || "science" in lower -> "Research Meeting"
            "emergency" in lower || "urgent" in lower -> "Emergency Meeting"
            "strategy" in lower || "roadmap" in lower -> "Weekly Strategy Meeting"
            else -> "Executive Board Meeting"
        }
    }

    fun callBoardMeetingFromChat(agendaInput: String) {
        val cleanAgenda = agendaInput.trim().ifBlank {
            "Review current priorities, key decisions, and next action steps"
        }
        if (_isCompanionThinking.value) return
        if (preferences.value.emergencyAiHalt) {
            _notice.value = DeepfindErrorFormatter.halted().asInlineNotice()
            return
        }

        val meetingType = inferMeetingType(cleanAgenda)
        val (chair, participants) = AgentCatalog.defaultMeetingTeam(meetingType)
        val leadSpecialist = participants.getOrNull(1) ?: chair
        val reviewer = participants.getOrNull(2) ?: participants.last()

        _activeSpeakingAgent.value = chair
        val userMsg = CompanionMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = "Call $meetingType: $cleanAgenda"
        )
        _companionMessages.value = _companionMessages.value + userMsg
        viewModelScope.launch { repository.saveCompanionMessage(userMsg) }
        _companionStreamingText.value = ""
        _isCompanionThinking.value = true
        _companionFollowUps.value = emptyList()

        val initialSteps = listOf(
            ExecutionStep("s1", "Summon $meetingType (${participants.size} specialists)", chair.number, chair.name, "Chairing agenda & setting debate rounds", ExecutionStepStatus.DONE),
            ExecutionStep("s2", "Run multi-round specialist deliberation", leadSpecialist.number, leadSpecialist.name, "Gathering domain proposals & evidence", ExecutionStepStatus.RUNNING),
            ExecutionStep("s3", "Challenge assumptions & verify risks", reviewer.number, reviewer.name, "Critiquing trade-offs before synthesis", ExecutionStepStatus.PENDING),
            ExecutionStep("s4", "Record decisions & save to Meeting Ledger", chair.number, chair.name, "Writing minutes & assigning action items", ExecutionStepStatus.PENDING)
        )
        _liveExecutionSteps.value = initialSteps

        viewModelScope.launch {
            try {
                preferencesStore.incrementAiCalls()
                val output = aiEngine.runBoardroomMeeting(
                    meetingType = meetingType,
                    agenda = cleanAgenda,
                    chair = chair,
                    participants = participants,
                    rounds = 2,
                    memoryContext = memoryContextString(),
                    preferFast = preferences.value.preferFastModel
                )

                val step3Done = initialSteps.mapIndexed { i, step ->
                    when (i) {
                        0, 1, 2 -> step.copy(status = ExecutionStepStatus.DONE)
                        else -> step.copy(status = ExecutionStepStatus.RUNNING)
                    }
                }
                _liveExecutionSteps.value = step3Done

                repository.saveMeeting(
                    title = "$meetingType: ${cleanAgenda.take(48)}",
                    meetingType = meetingType,
                    agenda = cleanAgenda,
                    participantIds = participants.map { it.id },
                    chairpersonId = chair.id,
                    status = MeetingStatus.COMPLETED,
                    rounds = 2,
                    transcriptText = output.transcriptText,
                    summary = output.summary,
                    decisions = output.decisions,
                    actionItems = output.actionItems
                )

                val completedSteps = initialSteps.map { it.copy(status = ExecutionStepStatus.DONE) }
                val summaryCard = MeetingCallSummary(
                    meetingType = meetingType,
                    agenda = cleanAgenda,
                    participantNumbers = participants.map { it.number },
                    summary = output.summary,
                    decisions = output.decisions,
                    actionItems = output.actionItems,
                    transcriptText = output.transcriptText
                )

                val assistantMsg = CompanionMessage(
                    id = "m_${System.currentTimeMillis()}",
                    isUser = false,
                    agentNumber = chair.number,
                    agentName = chair.name,
                    text = output.summary.ifBlank { "Board meeting completed and recorded in your Meeting Ledger." },
                    executionSteps = completedSteps,
                    meetingSummary = summaryCard
                )
                _companionMessages.value = _companionMessages.value + assistantMsg
                repository.saveCompanionMessage(assistantMsg)
                _liveExecutionSteps.value = emptyList()
                _isCompanionThinking.value = false
                _companionFollowUps.value = listOf(
                    "Turn action items into a plan",
                    "Stress-test the top decision",
                    "Call a follow-up Security Meeting"
                )
                _notice.value = "$meetingType recorded in Meetings."
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat board meeting timed out", e)
                _liveExecutionSteps.value = emptyList()
                _isCompanionThinking.value = false
                _notice.value = DeepfindErrorFormatter.format(e, "boardroom meeting").asInlineNotice()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat board meeting failed", e)
                _liveExecutionSteps.value = emptyList()
                _isCompanionThinking.value = false
                _notice.value = DeepfindErrorFormatter.format(e, "boardroom meeting").asInlineNotice()
            }
        }
    }

    fun sendCompanionMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isCompanionThinking.value) return
        if (preferences.value.emergencyAiHalt) {
            _notice.value = DeepfindErrorFormatter.halted().asInlineNotice()
            return
        }

        // Automatically convene a live Board Meeting when the user asks to call one!
        if (isBoardMeetingIntent(text)) {
            callBoardMeetingFromChat(text)
            return
        }

        val codingMode = _pinnedCompanionAgent.value?.number == 4 || isCodingIntent(text)
        val chosenAgent = _pinnedCompanionAgent.value ?: if (codingMode) {
            AgentCatalog.byId("agent_04") ?: AgentCatalog.allAgents[3]
        } else {
            val team = AgentCatalog.autoSelectTeam(text)
            team.firstOrNull { it.number != 1 } ?: (AgentCatalog.byId("agent_09") ?: AgentCatalog.allAgents.last())
        }
        _activeSpeakingAgent.value = chosenAgent

        val historySnapshot = _companionMessages.value
        val userMsg = CompanionMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = text
        )
        _companionMessages.value = historySnapshot + userMsg
        viewModelScope.launch { repository.saveCompanionMessage(userMsg) }
        _companionStreamingText.value = ""
        _isCompanionThinking.value = true
        _companionFollowUps.value = emptyList()

        val taskSteps = if (codingMode) {
            listOf(
                ExecutionStep("c1", "Design full-stack architecture (UI · API · DB)", 4, "Coding Agent", "Planning Frontend, Backend, DB & DevOps layers", ExecutionStepStatus.DONE),
                ExecutionStep("c2", "Build Frontend UI & Backend API", 4, "Coding Agent", "Writing modular client & server endpoints", ExecutionStepStatus.RUNNING),
                ExecutionStep("c3", "Generate DB schema & deployment config", 4, "Coding Agent", "Defining tables/rules, env & container setup", ExecutionStepStatus.PENDING),
                ExecutionStep("c4", "Audit auth, CORS & input validation", 8, "Security Agent", "Checking trust boundaries & safe defaults", ExecutionStepStatus.PENDING),
                ExecutionStep("c5", "Verify end-to-end flow & package files", 6, "Analyst Agent", "Organizing copyable full-stack artifacts", ExecutionStepStatus.PENDING)
            )
        } else {
            listOf(
                ExecutionStep("t1", "Read context & living memories", 9, "Personal Assistant", "Loaded active user context", ExecutionStepStatus.DONE),
                ExecutionStep("t2", "Execute with ${chosenAgent.name}", chosenAgent.number, chosenAgent.name, chosenAgent.workStyle, ExecutionStepStatus.RUNNING),
                ExecutionStep("t3", "Verify & distill key takeaways", 6, "Analyst Agent", "Checking clarity & follow-up actions", ExecutionStepStatus.PENDING)
            )
        }
        _liveExecutionSteps.value = taskSteps

        viewModelScope.launch {
            try {
                preferencesStore.incrementAiCalls()
                val memContext = memoryContextString()
                val reply = aiEngine.streamCompanionReply(
                    agent = chosenAgent,
                    history = historySnapshot,
                    userMessage = text,
                    memoryContext = memContext,
                    preferFast = preferences.value.preferFastModel,
                    onStreamUpdate = { partial ->
                        _companionStreamingText.value = partial
                        if (codingMode && partial.contains("```") && _liveExecutionSteps.value.getOrNull(2)?.status == ExecutionStepStatus.PENDING) {
                            _liveExecutionSteps.value = taskSteps.mapIndexed { idx, s ->
                                when (idx) {
                                    0, 1 -> s.copy(status = ExecutionStepStatus.DONE)
                                    2 -> s.copy(status = ExecutionStepStatus.RUNNING)
                                    else -> s
                                }
                            }
                        }
                    }
                )
                val (cleanedText, extractedArtifacts) = extractCodeArtifacts(reply)
                val finalReplyText = cleanedText.ifBlank { reply }
                val detectedAction = WorkspaceActionRouter.detectAction(text, finalReplyText)
                val completedSteps = taskSteps.map { it.copy(status = ExecutionStepStatus.DONE) }
                val msgId = "a_${System.currentTimeMillis()}"
                val assistantMsg = CompanionMessage(
                    id = msgId,
                    isUser = false,
                    agentNumber = chosenAgent.number,
                    agentName = chosenAgent.name,
                    text = finalReplyText,
                    executionSteps = completedSteps,
                    codeArtifacts = extractedArtifacts,
                    workspaceAction = detectedAction
                )
                _companionMessages.value = _companionMessages.value + assistantMsg
                repository.saveCompanionMessage(assistantMsg)
                repository.logAuditEvent("COMPANION_TURN", "Handled by ${chosenAgent.name}", chosenAgent.name)
                _companionStreamingText.value = ""
                _liveExecutionSteps.value = emptyList()
                _isCompanionThinking.value = false

                // Living memory extraction + natural follow-up suggestions in background
                val meta = aiEngine.extractCompanionMeta(
                    userMessage = text,
                    assistantReply = reply,
                    existingMemories = memContext
                )
                if (meta.followUps.isNotEmpty()) {
                    _companionFollowUps.value = meta.followUps
                }
                meta.memory?.let { mem ->
                    val saved = repository.addMemory(mem.title, mem.content, mem.category)
                    if (saved.isSuccess) {
                        val noteText = "Remembered: ${mem.title}"
                        _companionMessages.value = _companionMessages.value.map { m ->
                            if (m.id == msgId) m.copy(rememberedNote = noteText) else m
                        }
                        repository.updateCompanionRememberedNote(msgId, noteText)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Companion reply timed out", e)
                _isCompanionThinking.value = false
                _companionStreamingText.value = ""
                _liveExecutionSteps.value = emptyList()
                _notice.value = DeepfindErrorFormatter.format(e, "companion reply").asInlineNotice()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Companion reply failed", e)
                _isCompanionThinking.value = false
                _companionStreamingText.value = ""
                _liveExecutionSteps.value = emptyList()
                _notice.value = DeepfindErrorFormatter.format(e, "companion reply").asInlineNotice()
            }
        }
    }

}
