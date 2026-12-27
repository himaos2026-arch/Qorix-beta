package com.example

import android.os.Bundle
import androidx.compose.ui.draw.rotate
import com.example.ui.screens.AuthScreen
import androidx.compose.ui.Alignment
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.NetworkMonitor
import com.example.core.PreferencesStore
import com.example.core.VoiceHelper
import com.example.core.configureAppCheck
import com.example.data.DeepFindAiEngine
import com.example.data.DeepfindRepository
import com.example.ui.DeepfindViewModel
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MeetingsScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.theme.DeepfindTheme
import com.example.ui.theme.ThemeMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private data class NavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_DESTINATIONS = listOf(
    NavDestination("Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
    NavDestination("AI Team", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_team"),
    NavDestination("Meetings", Icons.Rounded.MeetingRoom, Icons.Outlined.MeetingRoom, "nav_meetings"),
    NavDestination("Research", Icons.Rounded.Science, Icons.Outlined.Science, "nav_research"),
    NavDestination("Exams", Icons.Rounded.School, Icons.Outlined.School, "nav_exams"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Enable full edge-to-edge rendering
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val prefsStore = remember(context) { PreferencesStore(context.applicationContext) }
            val prefs by prefsStore.preferencesFlow.collectAsState(
                initial = com.example.core.DeepfindPreferences(themeMode = ThemeMode.LIGHT)
            )

            DeepfindTheme(themeMode = prefs.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    DeepfindAppRoot(prefsStore = prefsStore)
                    DemoWatermark(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

/** Drawn over every screen. Plain text does not block touches. */
@Composable
private fun DemoWatermark(modifier: Modifier = Modifier) {
    Text(
        text = "DEMO by Athokpam Labs\nPreview, not a real launch",
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.12f),
        style = MaterialTheme.typography.headlineMedium,
        maxLines = 2,
        modifier = modifier.rotate(-30f)
    )
}

@Composable
private fun DeepfindAppRoot(prefsStore: PreferencesStore) {
    val context = LocalContext.current

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            val vm: DeepfindViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        DeepfindViewModel(
                            repository = DeepfindRepository(context.applicationContext),
                            aiEngine = DeepFindAiEngine(),
                            preferencesStore = prefsStore,
                            networkMonitor = NetworkMonitor(context.applicationContext)
                        )
                    }
                }
            )
            DeepfindAuthenticatedShell(
                userEmail = "Guest",
                viewModel = vm
            )
        }
    }
}

@Composable
private fun DeepfindAuthenticatedShell(
    userEmail: String,
    viewModel: DeepfindViewModel
) {
    val context = LocalContext.current
    val voiceHelper = remember(context) { VoiceHelper(context) }
    DisposableEffect(voiceHelper) {
        onDispose { voiceHelper.shutdown() }
    }

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val meetingsState by viewModel.meetingsState.collectAsStateWithLifecycle()
    val researchState by viewModel.researchState.collectAsStateWithLifecycle()
    val examsState by viewModel.examsState.collectAsStateWithLifecycle()
    val memoriesState by viewModel.memoriesState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()

    val missionAiState by viewModel.missionAiState.collectAsStateWithLifecycle()
    val consultAiState by viewModel.consultAiState.collectAsStateWithLifecycle()
    val meetingAiState by viewModel.meetingAiState.collectAsStateWithLifecycle()
    val researchAiState by viewModel.researchAiState.collectAsStateWithLifecycle()
    val examAiState by viewModel.examAiState.collectAsStateWithLifecycle()
    val lastComputation by viewModel.lastComputation.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val companionMessages by viewModel.companionMessages.collectAsStateWithLifecycle()
    val pinnedCompanionAgent by viewModel.pinnedCompanionAgent.collectAsStateWithLifecycle()
    val activeSpeakingAgent by viewModel.activeSpeakingAgent.collectAsStateWithLifecycle()
    val companionStreamingText by viewModel.companionStreamingText.collectAsStateWithLifecycle()
    val isCompanionThinking by viewModel.isCompanionThinking.collectAsStateWithLifecycle()
    val companionFollowUps by viewModel.companionFollowUps.collectAsStateWithLifecycle()
    val liveExecutionSteps by viewModel.liveExecutionSteps.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val mcpServers by viewModel.mcpServers.collectAsStateWithLifecycle()
    val mcpStatusMap by viewModel.mcpStatusMap.collectAsStateWithLifecycle()

    LaunchedEffect(prefs.language) {
        com.example.core.AppLanguages.current = prefs.language
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(notice) {
        notice?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotice()
        }
    }

    val speakIfAllowed: (String) -> Unit = { text ->
        if (prefs.ttsEnabled) {
            voiceHelper.speak(
                text = text,
                rate = prefs.ttsSpeechRate,
                voiceStyle = prefs.assistantVoiceStyle,
                agentNumber = activeSpeakingAgent.number
            )
        }
    }

    if (!prefs.onboardingCompleted || !prefs.termsAccepted) {
        OnboardingScreen(
            initialName = prefs.userDisplayName,
            initialLanguage = prefs.language,
            onComplete = viewModel::completeOnboarding
        )
        return
    }

    // Offer voice autopilot once, right after sign-up. It can be reopened from Home.
    val autopilotStore = remember { context.getSharedPreferences("autopilot", android.content.Context.MODE_PRIVATE) }
    var showAutopilot by remember { mutableStateOf(!autopilotStore.getBoolean("seen", false)) }
    if (showAutopilot) {
        val close = {
            autopilotStore.edit().putBoolean("seen", true).apply()
            showAutopilot = false
        }
        BackHandler { close() }
        com.example.autopilot.AutopilotScreen(onClose = close)
        return
    }

    if (showSettings) {
        SettingsScreen(
            userEmail = userEmail,
            prefs = prefs,
            memoriesState = memoriesState,
            auditLogsState = auditLogsState,
            mcpServers = mcpServers,
            mcpStatusMap = mcpStatusMap,
            onSaveMcpServer = viewModel::updateMcpServer,
            onToggleMcpServer = viewModel::toggleMcpServer,
            onTestMcpServer = viewModel::testMcpConnection,
            onThemeChange = viewModel::setThemeMode,
            onFastModelToggle = viewModel::setPreferFastModel,
            onEmergencyHaltToggle = viewModel::setEmergencyAiHalt,
            onTtsToggle = viewModel::setTtsEnabled,
            onTtsRateChange = viewModel::setTtsSpeechRate,
            onVoiceStyleChange = viewModel::setAssistantVoiceStyle,
            onPreviewVoice = { style ->
                voiceHelper.speak(
                    text = "Hello, I am QORIX Personal Assistant speaking in ${style.label} style.",
                    rate = prefs.ttsSpeechRate,
                    voiceStyle = style,
                    agentNumber = 9
                )
            },
            onRerunOnboarding = {
                showSettings = false
                viewModel.setOnboardingCompleted(false)
            },
            onAddMemory = viewModel::addMemory,
            onDeleteMemory = { id -> viewModel.deleteItem("memories", id, "Memory") },
            onBack = { showSettings = false }
        )
        return
    }

    if (selectedTab != 0) {
        BackHandler { selectedTab = 0 }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NAV_DESTINATIONS.forEachIndexed { index, dest ->
                    val selected = selectedTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label
                            )
                        },
                        label = { Text(dest.label, maxLines = 1) },
                        modifier = Modifier.testTag(dest.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    tasksState = tasksState,
                    meetingsState = meetingsState,
                    researchState = researchState,
                    examsState = examsState,
                    memoriesState = memoriesState,
                    missionAiState = missionAiState,
                    emergencyHalt = prefs.emergencyAiHalt,
                    companionMessages = companionMessages,
                    pinnedCompanionAgent = pinnedCompanionAgent,
                    activeSpeakingAgent = activeSpeakingAgent,
                    companionStreamingText = companionStreamingText,
                    isCompanionThinking = isCompanionThinking,
                    companionFollowUps = companionFollowUps,
                    liveExecutionSteps = liveExecutionSteps,
                    isOnline = isOnline,
                    onSendCompanionMessage = viewModel::sendCompanionMessage,
                    onCallBoardMeeting = viewModel::callBoardMeetingFromChat,
                    onSelectCompanionAgent = viewModel::selectCompanionAgent,
                    onClearCompanionThread = viewModel::clearCompanionThread,
                    onLaunchMission = viewModel::launchMission,
                    onDeleteTask = { id -> viewModel.deleteItem("tasks", id, "Mission") },
                    onOpenTab = { if (it == 6) showAutopilot = true else selectedTab = it },
                    onOpenSettings = { showSettings = true },
                    onSpeakText = speakIfAllowed
                )
                1 -> TeamScreen(
                    tasksState = tasksState,
                    meetingsState = meetingsState,
                    consultAiState = consultAiState,
                    onConsultAgent = viewModel::consultAgent,
                    onResetConsult = viewModel::resetConsultState,
                    onSpeakText = speakIfAllowed
                )
                2 -> MeetingsScreen(
                    meetingsState = meetingsState,
                    meetingAiState = meetingAiState,
                    onRunMeeting = viewModel::runMeeting,
                    onDeleteMeeting = { id -> viewModel.deleteItem("meetings", id, "Meeting") }
                )
                3 -> ResearchScreen(
                    researchState = researchState,
                    researchAiState = researchAiState,
                    lastComputation = lastComputation,
                    onCreateProject = viewModel::createResearchProject,
                    onRunComputation = viewModel::runDeterministicComputation,
                    onInvestigateProject = viewModel::investigateProject,
                    onDeleteProject = { id -> viewModel.deleteItem("research", id, "Research project") }
                )
                5 -> com.example.study.StudyScreen(emergencyHalt = prefs.emergencyAiHalt)
                4 -> ExamsScreen(
                    examsState = examsState,
                    examAiState = examAiState,
                    onRunExamTool = viewModel::runExamTool,
                    onDeleteExam = { id -> viewModel.deleteItem("exams", id, "Exam report") }
                )
            }
        }
    }
}
