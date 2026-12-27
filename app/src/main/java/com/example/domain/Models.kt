package com.example.domain

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class Department(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val mandate: String
) {
    LEADERSHIP("1", "Leadership & Meetings", "CEO", "Leads the AI team, chairs meetings, and coordinates execution."),
    RESEARCH("2", "Web Research & Fact-Checking", "Research", "Web research, source synthesis, and rigorous fact-checking."),
    MATHEMATICS("3", "Mathematics & Unsolved Problems", "Math", "Mathematics research, conjectures, computation, and proof checks."),
    CODING("4", "Programming & App Development", "Coding", "Software architecture, Android/Kotlin, Python, APIs, and debugging."),
    EDUCATION("5", "Exams, Boards & PYQs", "Exams", "All boards, previous-year questions, answers, and AutoCheck."),
    ANALYTICS("6", "Analysis, Reasoning & Decisions", "Analyst", "Structured reasoning, risk trade-offs, and evidence-backed decisions."),
    CREATIVE("7", "Ideas, Writing & Creation", "Creative", "Brainstorming, clear writing, structure, and visual concepts."),
    SECURITY("8", "Privacy, Safety & Security", "Security", "Zero-trust audits, privacy protection, and permission controls."),
    COMPANION("9", "Companion & Coordination", "Assistant", "Your main personal companion, planner, and daily coordinator.")
}

data class AgentProfile(
    val id: String,
    val number: Int,
    val name: String,
    val department: Department,
    val role: String,
    val workStyle: String = "",
    val expertise: String,
    val systemInstruction: String,
    val tools: List<String>,
    val permissionLevel: String,
    val memoryScope: String,
    val capabilities: List<String> = emptyList(),
    val communicationRule: String = "Shares structured findings in the shared task workspace and escalates uncertainty.",
    val verificationRule: String = "Distinguishes verified facts from assumptions; never fabricates citations or tool runs.",
    val starterPrompt: String = "Outline how you approach a new problem in your specialty.",
    val canChairMeetings: Boolean = false,
    val canCritique: Boolean = false
)

enum class TaskStatus { PENDING, RUNNING, COMPLETED, FAILED }
enum class MeetingStatus { DRAFT, COMPLETED, PAUSED, CANCELLED }
enum class EpistemicStatus(val label: String) {
    OPEN_CONJECTURE("Open Conjecture"),
    EXPERIMENTAL("Experimental"),
    DRAFT_ANALYSIS("Draft Analysis"),
    COUNTEREXAMPLE_FOUND("Counterexample Candidate"),
    REFUTED("Refuted")
}
enum class ExamMode(val label: String) {
    ANSWER_GENERATOR("Answer Generator"),
    AUTO_CHECK("AutoCheck Evaluator"),
    PYQ_ANALYSIS("PYQ Analyzer")
}
enum class MemoryCategory(val label: String) {
    PREFERENCE("Preference"),
    PROJECT("Project"),
    DECISION("Decision"),
    STUDY("Study"),
    RESEARCH("Research")
}

fun parseTaskStatus(raw: String?): TaskStatus =
    TaskStatus.entries.firstOrNull { it.name == raw } ?: TaskStatus.PENDING

fun parseMeetingStatus(raw: String?): MeetingStatus =
    MeetingStatus.entries.firstOrNull { it.name == raw } ?: MeetingStatus.DRAFT

fun parseEpistemicStatus(raw: String?): EpistemicStatus =
    EpistemicStatus.entries.firstOrNull { it.name == raw } ?: EpistemicStatus.OPEN_CONJECTURE

fun parseExamMode(raw: String?): ExamMode =
    ExamMode.entries.firstOrNull { it.name == raw } ?: ExamMode.ANSWER_GENERATOR

fun parseMemoryCategory(raw: String?): MemoryCategory =
    MemoryCategory.entries.firstOrNull { it.name == raw } ?: MemoryCategory.PREFERENCE

@Keep
@IgnoreExtraProperties
data class AgentTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val prompt: String = "",
    val department: String = "",
    val status: String = TaskStatus.PENDING.name,
    val selectedAgentIds: List<String> = emptyList(),
    val planSummary: String = "",
    val agentContributions: String = "",
    val synthesis: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MeetingRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val meetingType: String = "",
    val agenda: String = "",
    val participantIds: List<String> = emptyList(),
    val chairpersonId: String = "",
    val status: String = MeetingStatus.DRAFT.name,
    val rounds: Int = 2,
    val transcriptText: String = "",
    val summary: String = "",
    val decisions: List<String> = emptyList(),
    val actionItems: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResearchProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val area: String = "",
    val problemStatement: String = "",
    val epistemicStatus: String = EpistemicStatus.OPEN_CONJECTURE.name,
    val findings: String = "",
    val failedApproaches: String = "",
    val lastExperimentSummary: String = "",
    val checkpointNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val board: String = "",
    val classLevel: String = "",
    val subject: String = "",
    val mode: String = ExamMode.ANSWER_GENERATOR.name,
    val answerStyle: String = "",
    val sourceQuestionText: String = "",
    val outputText: String = "",
    val disclaimer: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = MemoryCategory.PREFERENCE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eventType: String = "",
    val summary: String = "",
    val actor: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

val MEETING_TYPES = listOf(
    "Executive Board Meeting",
    "Daily Operations Meeting",
    "Weekly Strategy Meeting",
    "Monthly Performance Meeting",
    "Research Meeting",
    "Mathematics Meeting",
    "Scientific Research Meeting",
    "Coding Meeting",
    "Education Meeting",
    "Examination Review Meeting",
    "Security Meeting",
    "Innovation Meeting",
    "Emergency Meeting",
    "Project Review Meeting",
    "Quality Assurance Meeting"
)

val MATH_AREAS = listOf(
    "Number Theory",
    "Algebra",
    "Geometry",
    "Topology",
    "Calculus",
    "Real Analysis",
    "Complex Analysis",
    "Mathematical Logic",
    "Combinatorics",
    "Probability",
    "Statistics",
    "Differential Equations",
    "Mathematical Physics",
    "Computational Mathematics"
)

data class OpenProblemPreset(
    val title: String,
    val area: String,
    val statement: String
)

val OPEN_PROBLEM_PRESETS = listOf(
    OpenProblemPreset("Riemann Hypothesis", "Complex Analysis", "All non-trivial zeros of the Riemann zeta function lie on the critical line Re(s) = 1/2."),
    OpenProblemPreset("P versus NP", "Mathematical Logic", "Does every problem whose solution can be quickly verified also admit a polynomial-time algorithm to solve it?"),
    OpenProblemPreset("Goldbach Conjecture", "Number Theory", "Every even integer greater than 2 can be expressed as the sum of two prime numbers."),
    OpenProblemPreset("Twin Prime Conjecture", "Number Theory", "There are infinitely many prime numbers p such that p + 2 is also prime."),
    OpenProblemPreset("Collatz Conjecture", "Number Theory", "Starting with any positive integer n, iterating n/2 (even) or 3n+1 (odd) always eventually reaches 1."),
    OpenProblemPreset("Navier–Stokes Problem", "Differential Equations", "Do smooth, globally defined solutions always exist for the 3D incompressible Navier–Stokes equations?"),
    OpenProblemPreset("Hodge Conjecture", "Geometry", "For projective algebraic varieties, every Hodge class is a rational linear combination of algebraic cycle classes."),
    OpenProblemPreset("Birch and Swinnerton-Dyer", "Number Theory", "Relates the rank of an elliptic curve over Q to the order of vanishing of its L-function at s = 1."),
    OpenProblemPreset("Yang–Mills Problem", "Mathematical Physics", "Prove existence and a positive mass gap for 4D quantum Yang–Mills theory."),
    OpenProblemPreset("Odd Perfect Number Problem", "Number Theory", "Does there exist an odd positive integer equal to the sum of its proper positive divisors?")
)

val EXAM_BOARDS = listOf(
    "CBSE", "ICSE", "ISC", "NIOS", "Indian State Board",
    "Cambridge International", "Pearson Edexcel", "IB"
)

val ANSWER_STYLES = listOf(
    "Short", "Detailed", "Exam-ready", "Step-by-step",
    "Marking-scheme based", "Beginner-friendly"
)

enum class ExecutionStepStatus { PENDING, RUNNING, DONE, FAILED }

data class ExecutionStep(
    val id: String,
    val title: String,
    val agentNumber: Int = 1,
    val agentName: String = "CEO Agent",
    val detail: String = "",
    val status: ExecutionStepStatus = ExecutionStepStatus.PENDING
)

data class MeetingCallSummary(
    val meetingType: String,
    val agenda: String,
    val participantNumbers: List<Int>,
    val summary: String,
    val decisions: List<String>,
    val actionItems: List<String>,
    val transcriptText: String
)

data class CodeArtifact(
    val filename: String,
    val language: String,
    val code: String,
    val layer: String = "FULL-STACK"
)

data class CompanionMessage(
    val id: String,
    val isUser: Boolean,
    val agentNumber: Int = 9,
    val agentName: String = "DEEPFIND",
    val text: String,
    val rememberedNote: String? = null,
    val executionSteps: List<ExecutionStep> = emptyList(),
    val meetingSummary: MeetingCallSummary? = null,
    val codeArtifacts: List<CodeArtifact> = emptyList(),
    val workspaceAction: com.example.core.WorkspaceAction? = null,
    val timestampMs: Long = System.currentTimeMillis()
)
