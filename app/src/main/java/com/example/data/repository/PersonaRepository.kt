package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AcademyType
import com.example.data.model.ConversationSummary
import com.example.data.model.DailyTask
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonProgress
import com.example.data.model.PracticeCategory
import com.example.data.model.PracticeEntry
import com.example.data.model.SkillAssessment
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PersonaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun userDoc(userId: String) = db.collection("users").document(userId)

    private fun requireMatchingUid(expectedUserId: String): String {
        val currentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your progress.")
        check(currentUid == expectedUserId) {
            "Signed-in account changed; refusing cross-user operation."
        }
        return currentUid
    }

    private fun <T> Flow<T>.logFirestoreErrors(
        userId: String,
        op: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val toLog = fsError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(toLog, op, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        userDoc(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.GET, "users/$userId")

    fun observeLessonProgress(userId: String): Flow<List<LessonProgress>> =
        userDoc(userId).collection("lessonProgress")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    LessonProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/lessonProgress")

    fun observePracticeHistory(userId: String): Flow<List<PracticeEntry>> =
        userDoc(userId).collection("practiceHistory")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    PracticeEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/practiceHistory")

    fun observeConversations(userId: String): Flow<List<ConversationSummary>> =
        userDoc(userId).collection("conversations")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(30)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ConversationSummary::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/conversations")

    fun observeAssessments(userId: String): Flow<List<SkillAssessment>> =
        userDoc(userId).collection("assessments")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(10)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    SkillAssessment::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/assessments")

    fun observeDailyTasks(userId: String): Flow<List<DailyTask>> =
        userDoc(userId).collection("dailyTasks")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    DailyTask::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .logFirestoreErrors(userId, OperationType.LIST, "users/$userId/dailyTasks")

    suspend fun ensureUserProfileInitialized(
        userId: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().ifBlank { "Learner" }.take(80)
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", cleanName)
                    email?.trim()?.takeIf { it.isNotBlank() }?.let {
                        put("email", it.take(160))
                    }
                    put("preferredTutorId", "sarah")
                    put("selectedAccent", "INDIAN")
                    put("speechSpeed", "NORMAL")
                    put("hindiSupportLevel", "HIGH")
                    put("themeMode", "DARK")
                    put("englishLevel", "BEGINNER")
                    put("dailyGoalMinutes", 20L)
                    put("streakDays", 1L)
                    put("totalMinutesPracticed", 0L)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
                seedDefaultDailyTasks(uid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultDailyTasks(userId: String) {
        val today = todayDateKey()
        val defaults = listOf(
            Triple("Alphabet & Vowel Sounds lesson", "ENGLISH", 10L),
            Triple("5-accent comparison drill", "VOICE_STUDIO", 8L),
            Triple("Speak 5 lines with Sarah AI", "COMMUNICATION", 10L)
        )
        val tasksCol = userDoc(userId).collection("dailyTasks")
        defaults.forEachIndexed { idx, (title, academy, mins) ->
            val docRef = tasksCol.document("seed_${today}_$idx")
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "title" to title,
                        "academy" to academy,
                        "targetMinutes" to mins,
                        "completed" to false,
                        "scheduledDate" to today,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUid(userId)
            val filtered = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userDoc(uid).update(filtered).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        userId: String,
        lessonId: String,
        academy: AcademyType,
        level: EnglishLevel,
        title: String,
        score: Int,
        durationMinutes: Int,
        feedback: String?
    ): Result<Unit> {
        val path = "users/$userId/lessonProgress/$lessonId"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = userDoc(uid).collection("lessonProgress").document(lessonId)
            val existingSnap = docRef.get().await()
            val clampedScore = score.coerceIn(0, 100).toLong()
            val trimmedFeedback = feedback?.trim()?.take(1500)?.takeIf { it.isNotBlank() }

            if (!existingSnap.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("lessonId", lessonId)
                    put("academy", academy.key)
                    put("level", level.key)
                    put("title", title.take(160))
                    put("completed", true)
                    put("score", clampedScore)
                    put("attempts", 1L)
                    trimmedFeedback?.let { put("lastFeedback", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val prevAttempts = existingSnap.getLong("attempts") ?: 1L
                val prevBest = existingSnap.getLong("score") ?: 0L
                val updateMap = buildMap<String, Any> {
                    put("completed", true)
                    put("score", maxOf(prevBest, clampedScore))
                    put("attempts", (prevAttempts + 1L).coerceAtMost(10000L))
                    trimmedFeedback?.let { put("lastFeedback", it) }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updateMap).await()
            }

            userDoc(uid).update(
                mapOf(
                    "totalMinutesPracticed" to FieldValue.increment(durationMinutes.coerceAtLeast(1).toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            addPracticeEntry(
                userId = uid,
                category = PracticeCategory.GRAMMAR,
                title = title,
                summary = trimmedFeedback ?: "Completed lesson in ${academy.label}.",
                score = clampedScore.toInt(),
                durationSeconds = durationMinutes.coerceAtLeast(1) * 60,
                accentUsed = null,
                tutorId = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addPracticeEntry(
        userId: String,
        category: PracticeCategory,
        title: String,
        summary: String,
        score: Int,
        durationSeconds: Int,
        accentUsed: String? = null,
        tutorId: String? = null
    ): Result<Unit> {
        val path = "users/$userId/practiceHistory"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = userDoc(uid).collection("practiceHistory").document()
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("category", category.key)
                put("title", title.trim().ifBlank { "Practice Session" }.take(160))
                accentUsed?.trim()?.takeIf { it.isNotBlank() }?.let { put("accentUsed", it.take(40)) }
                tutorId?.trim()?.takeIf { it.isNotBlank() }?.let { put("tutorId", it.take(40)) }
                put("summary", summary.trim().ifBlank { "Completed practice exercise." }.take(1500))
                put("score", score.coerceIn(0, 100).toLong())
                put("durationSeconds", durationSeconds.coerceIn(0, 86400).toLong())
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveConversationSummary(
        userId: String,
        tutorId: String,
        scenario: String,
        messageCount: Int,
        correctionsCount: Int,
        summary: String,
        languageMode: String
    ): Result<Unit> {
        val path = "users/$userId/conversations"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = userDoc(uid).collection("conversations").document()
            val safeTutor = tutorId.takeIf { it in setOf("sarah", "alexia", "maya", "emma", "loveguru") } ?: "sarah"
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "tutorId" to safeTutor,
                    "scenario" to scenario.trim().ifBlank { "Open Conversation" }.take(160),
                    "messageCount" to messageCount.coerceIn(0, 5000).toLong(),
                    "correctionsCount" to correctionsCount.coerceIn(0, 5000).toLong(),
                    "summary" to summary.trim().ifBlank { "Practiced spoken English with AI tutor." }.take(2500),
                    "languageMode" to languageMode.take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun saveAssessment(
        userId: String,
        overallLevel: EnglishLevel,
        scoresBySkill: Map<String, Int>,
        notes: String
    ): Result<Unit> {
        val path = "users/$userId/assessments"
        return try {
            val uid = requireMatchingUid(userId)
            val docRef = userDoc(uid).collection("assessments").document()
            fun s(key: String) = (scoresBySkill[key] ?: 0).coerceIn(0, 100).toLong()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "overallLevel" to overallLevel.key,
                    "grammarScore" to s("Grammar"),
                    "vocabularyScore" to s("Vocabulary"),
                    "readingScore" to s("Reading"),
                    "writingScore" to s("Writing"),
                    "listeningScore" to s("Listening"),
                    "pronunciationScore" to s("Pronunciation"),
                    "speakingScore" to s("Speaking"),
                    "conversationScore" to s("Conversation"),
                    "communicationScore" to s("Communication"),
                    "presentationScore" to s("Presentation"),
                    "notes" to notes.trim().take(1500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            userDoc(uid).update(
                mapOf(
                    "englishLevel" to overallLevel.key,
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun addDailyTask(
        userId: String,
        title: String,
        academy: AcademyType,
        targetMinutes: Int,
        scheduledDate: String = todayDateKey()
    ): Result<Unit> {
        val path = "users/$userId/dailyTasks"
        return try {
            val uid = requireMatchingUid(userId)
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty()) { "Task title cannot be empty." }
            val safeDate = if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(scheduledDate)) {
                scheduledDate
            } else {
                todayDateKey()
            }
            val docRef = userDoc(uid).collection("dailyTasks").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle.take(160),
                    "academy" to academy.key,
                    "targetMinutes" to targetMinutes.coerceIn(1, 240).toLong(),
                    "completed" to false,
                    "scheduledDate" to safeDate,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun toggleDailyTask(
        userId: String,
        taskId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/dailyTasks/$taskId"
        return try {
            val uid = requireMatchingUid(userId)
            userDoc(uid).collection("dailyTasks").document(taskId).update(
                mapOf(
                    "completed" to completed,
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

    suspend fun deleteDailyTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/dailyTasks/$taskId"
        return try {
            val uid = requireMatchingUid(userId)
            userDoc(uid).collection("dailyTasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUid(userId)
            val subcollections = listOf(
                "lessonProgress",
                "practiceHistory",
                "conversations",
                "assessments",
                "dailyTasks"
            )
            val root = userDoc(uid)
            for (name in subcollections) {
                val snap = root.collection(name).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            root.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun todayDateKey(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date())
        }
    }
}
