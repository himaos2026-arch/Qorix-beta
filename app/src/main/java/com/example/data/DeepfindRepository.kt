package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.domain.AgentTask
import com.example.domain.AuditLog
import com.example.domain.CompanionMessage
import com.example.domain.EpistemicStatus
import com.example.domain.ExamMode
import com.example.domain.ExamReport
import com.example.domain.MeetingRecord
import com.example.domain.MeetingStatus
import com.example.domain.MemoryCategory
import com.example.domain.MemoryItem
import com.example.domain.ResearchProject
import com.example.domain.TaskStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DeepfindRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("QORIX is still starting. Please try again.")

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> observeSubcollection(
        subcollection: String,
        clazz: Class<T>,
        orderByField: String = "createdAt"
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$subcollection"
        emitAll(
            userRoot(uid).collection(subcollection)
                .orderBy(orderByField, Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTasks(): Flow<List<AgentTask>> = observeSubcollection("tasks", AgentTask::class.java)
    fun observeMeetings(): Flow<List<MeetingRecord>> = observeSubcollection("meetings", MeetingRecord::class.java)
    fun observeResearch(): Flow<List<ResearchProject>> = observeSubcollection("research", ResearchProject::class.java)
    fun observeExams(): Flow<List<ExamReport>> = observeSubcollection("exams", ExamReport::class.java)
    fun observeMemories(): Flow<List<MemoryItem>> = observeSubcollection("memories", MemoryItem::class.java)
    fun observeAuditLogs(): Flow<List<AuditLog>> = observeSubcollection("auditLogs", AuditLog::class.java)

    // --- TASKS ---
    suspend fun createTask(
        title: String,
        prompt: String,
        department: String,
        selectedAgentIds: List<String>,
        status: TaskStatus = TaskStatus.RUNNING,
        planSummary: String = "",
        agentContributions: String = "",
        synthesis: String = ""
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("tasks").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(200).ifEmpty { "Untitled Mission" },
                "prompt" to prompt.trim().take(4000).ifEmpty { "General mission" },
                "department" to department.trim().take(60).ifEmpty { "Leadership & Meetings" },
                "status" to status.name,
                "selectedAgentIds" to selectedAgentIds.take(10),
                "planSummary" to planSummary.take(2000),
                "agentContributions" to agentContributions.take(16000),
                "synthesis" to synthesis.take(12000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAuditInternal(uid, "TASK_CREATED", "Mission created: ${title.take(80)}", "CEO Agent")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskResult(
        taskId: String,
        status: TaskStatus,
        planSummary: String,
        agentContributions: String,
        synthesis: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tasks/$taskId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("tasks").document(taskId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.name,
                    "planSummary" to planSummary.take(2000),
                    "agentContributions" to agentContributions.take(16000),
                    "synthesis" to synthesis.take(12000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(subcollection: String, id: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$subcollection/$id"
        return try {
            val uid = requireUserId()
            require(id.isNotBlank())
            val docRef = userRoot(uid).collection(subcollection).document(id)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MEETINGS ---
    suspend fun saveMeeting(
        title: String,
        meetingType: String,
        agenda: String,
        participantIds: List<String>,
        chairpersonId: String,
        status: MeetingStatus,
        rounds: Int,
        transcriptText: String,
        summary: String,
        decisions: List<String>,
        actionItems: List<String>
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/meetings"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("meetings").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(200).ifEmpty { meetingType.take(200) },
                "meetingType" to meetingType.trim().take(80).ifEmpty { "Executive Board Meeting" },
                "agenda" to agenda.trim().take(2000).ifEmpty { "General agenda" },
                "participantIds" to participantIds.take(10),
                "chairpersonId" to chairpersonId.take(64).ifEmpty { "agent_01" },
                "status" to status.name,
                "rounds" to rounds.coerceIn(1, 5),
                "transcriptText" to transcriptText.take(24000),
                "summary" to summary.take(4000),
                "decisions" to decisions.map { it.take(300) }.take(20),
                "actionItems" to actionItems.map { it.take(300) }.take(20),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAuditInternal(uid, "MEETING_SAVED", "$meetingType recorded (${participantIds.size} agents)", "CEO Agent")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- RESEARCH ---
    suspend fun createResearchProject(
        title: String,
        area: String,
        problemStatement: String,
        epistemicStatus: EpistemicStatus = EpistemicStatus.OPEN_CONJECTURE
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/research"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("research").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(200).ifEmpty { "Untitled Research" },
                "area" to area.trim().take(80).ifEmpty { "Number Theory" },
                "problemStatement" to problemStatement.trim().take(4000).ifEmpty { title.take(4000) },
                "epistemicStatus" to epistemicStatus.name,
                "findings" to "",
                "failedApproaches" to "",
                "lastExperimentSummary" to "",
                "checkpointNote" to "Project initialized.",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAuditInternal(uid, "RESEARCH_CREATED", "Research opened: ${title.take(80)}", "Math Agent")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateResearchProject(
        projectId: String,
        epistemicStatus: EpistemicStatus,
        findings: String,
        failedApproaches: String,
        lastExperimentSummary: String,
        checkpointNote: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/research/$projectId"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("research").document(projectId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "epistemicStatus" to epistemicStatus.name,
                    "findings" to findings.take(20000),
                    "failedApproaches" to failedApproaches.take(6000),
                    "lastExperimentSummary" to lastExperimentSummary.take(4000),
                    "checkpointNote" to checkpointNote.take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- EXAMS ---
    suspend fun saveExamReport(
        title: String,
        board: String,
        classLevel: String,
        subject: String,
        mode: ExamMode,
        answerStyle: String,
        sourceQuestionText: String,
        outputText: String,
        disclaimer: String
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/exams"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("exams").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(200).ifEmpty { "$board $subject Report" },
                "board" to board.trim().take(60).ifEmpty { "CBSE" },
                "classLevel" to classLevel.trim().take(40).ifEmpty { "Class 12" },
                "subject" to subject.trim().take(80).ifEmpty { "Mathematics" },
                "mode" to mode.name,
                "answerStyle" to answerStyle.trim().take(60).ifEmpty { "Exam-ready" },
                "sourceQuestionText" to sourceQuestionText.take(6000),
                "outputText" to outputText.take(24000),
                "disclaimer" to disclaimer.take(400).ifEmpty { "AI-generated estimate, not an official marking scheme." },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAuditInternal(uid, "EXAM_REPORT_SAVED", "${mode.label}: $board $subject", "Exam Agent")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- MEMORIES ---
    suspend fun addMemory(title: String, content: String, category: MemoryCategory): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/memories"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("memories").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(120).ifEmpty { "Saved Note" },
                "content" to content.trim().take(2000).ifEmpty { title.take(2000) },
                "category" to category.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            logAuditInternal(uid, "MEMORY_ADDED", "Memory approved: ${title.take(60)}", "Personal Assistant")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logAuditEvent(eventType: String, summary: String, actor: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/auditLogs"
        return try {
            val uid = requireUserId()
            logAuditInternal(uid, eventType, summary, actor)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun logAuditInternal(uid: String, eventType: String, summary: String, actor: String) {
        val docRef = userRoot(uid).collection("auditLogs").document()
        docRef.set(
            mapOf(
                "userId" to uid,
                "eventType" to eventType.take(80),
                "summary" to summary.take(500),
                "actor" to actor.take(100),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    // --- COMPANION MESSAGES (PERSISTENT CLOUD THREAD) ---
    fun observeCompanionMessages(): Flow<List<CompanionMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/companionMessages"
        emitAll(
            userRoot(uid).collection("companionMessages")
                .orderBy("timestampMs", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        val text = doc.getString("text") ?: return@mapNotNull null
                        CompanionMessage(
                            id = doc.id,
                            isUser = doc.getBoolean("isUser") ?: false,
                            agentNumber = (doc.getLong("agentNumber") ?: 9L).toInt(),
                            agentName = doc.getString("agentName") ?: "DEEPFIND",
                            text = text,
                            rememberedNote = doc.getString("rememberedNote")?.takeIf { it.isNotBlank() },
                            timestampMs = doc.getLong("timestampMs") ?: System.currentTimeMillis()
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveCompanionMessage(message: CompanionMessage): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/companionMessages/${message.id}"
        return try {
            val uid = requireUserId()
            val docRef = userRoot(uid).collection("companionMessages").document(message.id)
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "isUser" to message.isUser,
                    "agentNumber" to message.agentNumber.coerceIn(1, 9),
                    "agentName" to message.agentName.take(80).ifBlank { "DEEPFIND" },
                    "text" to message.text.take(24000).ifBlank { " " },
                    "rememberedNote" to (message.rememberedNote ?: "").take(300),
                    "timestampMs" to message.timestampMs,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCompanionRememberedNote(msgId: String, note: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            userRoot(uid).collection("companionMessages").document(msgId)
                .update("rememberedNote", note.take(300))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCompanionMessages(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val docs = userRoot(uid).collection("companionMessages").get().await()
            for (doc in docs.documents) {
                doc.reference.delete().await()
            }
            logAuditInternal(uid, "COMPANION_CLEARED", "Cleared companion conversation history", "Owner")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
