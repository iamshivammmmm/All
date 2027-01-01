package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ChatTurn
import com.example.ai.PersonaAiService
import com.example.core.UiState
import com.example.data.model.AcademyType
import com.example.data.model.AccentComparisonItem
import com.example.data.model.AccentOption
import com.example.data.model.ConversationSummary
import com.example.data.model.DailyTask
import com.example.data.model.EnglishLevel
import com.example.data.model.HindiSupportLevel
import com.example.data.model.LessonContent
import com.example.data.model.LessonProgress
import com.example.data.model.LoveGuruContent
import com.example.data.model.PersonaCatalog
import com.example.data.model.PracticeCategory
import com.example.data.model.PracticeEntry
import com.example.data.model.SkillAssessment
import com.example.data.model.SocialSimScenario
import com.example.data.model.SpeechSpeed
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.repository.PersonaRepository
import com.example.voice.VoiceLanguageMode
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
import java.util.UUID

class PersonaViewModel(
    private val repository: PersonaRepository,
    private val aiService: PersonaAiService,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?
) : ViewModel() {

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).asUiState("profile")

    val lessonProgressState: StateFlow<UiState<List<LessonProgress>>> =
        repository.observeLessonProgress(currentUserId).asUiState("lesson progress")

    val practiceHistoryState: StateFlow<UiState<List<PracticeEntry>>> =
        repository.observePracticeHistory(currentUserId).asUiState("practice history")

    val conversationsState: StateFlow<UiState<List<ConversationSummary>>> =
        repository.observeConversations(currentUserId).asUiState("conversations")

    val assessmentsState: StateFlow<UiState<List<SkillAssessment>>> =
        repository.observeAssessments(currentUserId).asUiState("assessments")

    val dailyTasksState: StateFlow<UiState<List<DailyTask>>> =
        repository.observeDailyTasks(currentUserId).asUiState("daily planner")

    // Transient UI feedback
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Live AI conversation state
    private val _chatTurns = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatTurns: StateFlow<List<ChatTurn>> = _chatTurns.asStateFlow()

    private val _chatStreamingText = MutableStateFlow("")
    val chatStreamingText: StateFlow<String> = _chatStreamingText.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _sessionSummary = MutableStateFlow<String?>(null)
    val sessionSummary: StateFlow<String?> = _sessionSummary.asStateFlow()

    private val _activeChatTutorId = MutableStateFlow("sarah")
    private val _activeChatScenario = MutableStateFlow("Introducing yourself")

    // Lesson AI feedback state
    private val _lessonFeedbackState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val lessonFeedbackState: StateFlow<UiState<String>> = _lessonFeedbackState.asStateFlow()

    // Pronunciation AI feedback state
    private val _pronunciationFeedbackState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val pronunciationFeedbackState: StateFlow<UiState<String>> = _pronunciationFeedbackState.asStateFlow()

    // Learning Assistant state
    private val _assistantState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val assistantState: StateFlow<UiState<String>> = _assistantState.asStateFlow()

    // LoveGuru Relationship & Social Skills Simulator state
    private val _activeSocialScenarioId = MutableStateFlow(LoveGuruContent.simulatorScenarios.first().id)
    private val _socialSimTurns = MutableStateFlow<List<ChatTurn>>(emptyList())
    val socialSimTurns: StateFlow<List<ChatTurn>> = _socialSimTurns.asStateFlow()

    private val _socialSimStreamingText = MutableStateFlow("")
    val socialSimStreamingText: StateFlow<String> = _socialSimStreamingText.asStateFlow()

    private val _socialSimLoading = MutableStateFlow(false)
    val socialSimLoading: StateFlow<Boolean> = _socialSimLoading.asStateFlow()

    private val _socialSimError = MutableStateFlow<String?>(null)
    val socialSimError: StateFlow<String?> = _socialSimError.asStateFlow()

    private val _socialSimFeedbackState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val socialSimFeedbackState: StateFlow<UiState<String>> = _socialSimFeedbackState.asStateFlow()

    init {
        viewModelScope.launch {
            val result = repository.ensureUserProfileInitialized(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail
            )
            result.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Cloud sync unavailable right now."
            }
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    private fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    // Preference updates
    fun setPreferredTutor(tutorId: String) {
        updatePref(mapOf("preferredTutorId" to tutorId), "Tutor updated.")
    }

    fun setAccent(accent: AccentOption) {
        updatePref(mapOf("selectedAccent" to accent.key), "Default accent set to ${accent.label}.")
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        updatePref(mapOf("speechSpeed" to speed.key), "Speech speed set to ${speed.label}.")
    }

    fun setHindiSupport(level: HindiSupportLevel) {
        updatePref(mapOf("hindiSupportLevel" to level.key), "Language mode: ${level.label}.")
    }

    fun setThemeMode(mode: ThemeMode) {
        updatePref(mapOf("themeMode" to mode.key), "Theme updated to ${mode.label}.")
    }

    fun setEnglishLevel(level: EnglishLevel) {
        updatePref(mapOf("englishLevel" to level.key), "Level set to ${level.label}.")
    }

    fun setDailyGoal(minutes: Int) {
        updatePref(
            mapOf("dailyGoalMinutes" to minutes.coerceIn(5, 240).toLong()),
            "Daily goal set to ${minutes.coerceIn(5, 240)} min."
        )
    }

    fun updateDisplayName(newName: String) {
        val clean = newName.trim().take(80)
        if (clean.isEmpty()) {
            _toastMessage.value = "Display name cannot be empty."
            return
        }
        updatePref(mapOf("displayName" to clean), "Profile name updated.")
    }

    fun clearSessionSummary() {
        _sessionSummary.value = null
    }

    fun deleteAccountAndData(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.deleteAllUserData(currentUserId)
                .onSuccess {
                    onSuccess()
                }
                .onFailure { err ->
                    onError(err.localizedMessage ?: "Failed to delete cloud data.")
                }
        }
    }

    private fun updatePref(updates: Map<String, Any>, successMsg: String) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, updates)
                .onSuccess { _toastMessage.value = successMsg }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not save preference." }
        }
    }

    // Daily planner actions
    fun addDailyTask(title: String, academy: AcademyType, minutes: Int) {
        viewModelScope.launch {
            repository.addDailyTask(currentUserId, title, academy, minutes)
                .onSuccess { _toastMessage.value = "Added to today's plan." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add task." }
        }
    }

    fun toggleDailyTask(task: DailyTask) {
        viewModelScope.launch {
            repository.toggleDailyTask(currentUserId, task.docId, !task.completed)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not update task." }
        }
    }

    fun deleteDailyTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteDailyTask(currentUserId, taskId)
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not remove task." }
        }
    }

    // Live AI conversation
    fun startConversationSession(tutorId: String, scenarioTitle: String, forceReset: Boolean = false) {
        if (!forceReset && _activeChatTutorId.value == tutorId && _activeChatScenario.value == scenarioTitle && _chatTurns.value.isNotEmpty()) {
            return
        }
        _activeChatTutorId.value = tutorId
        _activeChatScenario.value = scenarioTitle
        _sessionSummary.value = null
        _chatError.value = null
        _chatStreamingText.value = ""

        val tutor = PersonaCatalog.tutorById(tutorId)
        val hindi = HindiSupportLevel.fromKey(currentProfileOrNull()?.hindiSupportLevel)
        val scenarioObj = PersonaCatalog.scenarios.firstOrNull { it.title == scenarioTitle }
        val greeting = buildString {
            append(if (hindi == HindiSupportLevel.HIGH) tutor.sampleHindiGreeting else tutor.sampleGreeting)
            if (scenarioObj != null) {
                append("\n\n")
                append(scenarioObj.starterPrompt)
            }
        }
        _chatTurns.value = listOf(
            ChatTurn(id = UUID.randomUUID().toString(), isUser = false, text = greeting)
        )
    }

    fun sendChatMessage(
        userText: String,
        voiceLanguageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH,
        onAssistantComplete: ((String) -> Unit)? = null
    ) {
        val clean = userText.trim()
        if (clean.isEmpty() || _chatLoading.value) return

        val profile = currentProfileOrNull()
        val tutor = PersonaCatalog.tutorById(_activeChatTutorId.value)
        val level = EnglishLevel.fromKey(profile?.englishLevel)
        val accent = AccentOption.fromKey(profile?.selectedAccent)
        val hindiMode = HindiSupportLevel.fromKey(profile?.hindiSupportLevel)

        val priorTurns = _chatTurns.value
        val userTurn = ChatTurn(id = UUID.randomUUID().toString(), isUser = true, text = clean)
        _chatTurns.value = priorTurns + userTurn
        _chatLoading.value = true
        _chatError.value = null
        _chatStreamingText.value = ""

        viewModelScope.launch {
            try {
                val reply = aiService.streamTutorReply(
                    tutor = tutor,
                    scenario = _activeChatScenario.value,
                    level = level,
                    accent = accent,
                    hindiMode = hindiMode,
                    historyTurns = priorTurns,
                    userMessage = clean,
                    voiceLanguageMode = voiceLanguageMode,
                    onPartialText = { partial -> _chatStreamingText.value = partial }
                )
                _chatStreamingText.value = ""
                if (reply.isNotBlank()) {
                    val botTurn = ChatTurn(id = UUID.randomUUID().toString(), isUser = false, text = reply)
                    _chatTurns.value = _chatTurns.value + botTurn
                    onAssistantComplete?.invoke(reply)
                } else {
                    _chatError.value = "The tutor returned an empty response. Please try again."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _chatStreamingText.value = ""
                _chatError.value = "Response timed out. Check your connection and retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                _chatStreamingText.value = ""
                _chatError.value = e.localizedMessage ?: "AI tutor request failed. Please retry."
            } finally {
                _chatLoading.value = false
            }
        }
    }

    fun endAndSummarizeSession(durationSeconds: Int = 0) {
        val turns = _chatTurns.value
        if (turns.size <= 1) {
            _toastMessage.value = "Send at least one message to generate a feedback report."
            return
        }
        val tutor = PersonaCatalog.tutorById(_activeChatTutorId.value)
        val hindiMode = HindiSupportLevel.fromKey(currentProfileOrNull()?.hindiSupportLevel)
        _chatLoading.value = true
        _chatError.value = null

        viewModelScope.launch {
            try {
                val summaryText = aiService.summarizeConversation(
                    tutorName = tutor.name,
                    scenario = _activeChatScenario.value,
                    turns = turns,
                    hindiMode = hindiMode,
                    durationSeconds = durationSeconds
                )
                if (summaryText.isNotBlank()) {
                    _sessionSummary.value = summaryText
                    val userCount = turns.count { it.isUser }
                    val correctionsEst = turns.count { !it.isUser && ("correct" in it.text.lowercase() || "better:" in it.text.lowercase()) }
                    val recordedSeconds = if (durationSeconds > 0) durationSeconds else (userCount * 45).coerceAtLeast(60)
                    repository.saveConversationSummary(
                        userId = currentUserId,
                        tutorId = tutor.id,
                        scenario = _activeChatScenario.value,
                        messageCount = turns.size,
                        correctionsCount = correctionsEst,
                        summary = summaryText.take(2400),
                        languageMode = hindiMode.key
                    )
                    repository.addPracticeEntry(
                        userId = currentUserId,
                        category = PracticeCategory.CONVERSATION_SAFE,
                        title = "${tutor.name}: ${_activeChatScenario.value}",
                        summary = summaryText.take(400),
                        score = (65 + userCount * 5).coerceAtMost(95),
                        durationSeconds = recordedSeconds,
                        accentUsed = currentProfileOrNull()?.selectedAccent,
                        tutorId = tutor.id
                    )
                    _toastMessage.value = "Speaking feedback report saved to your progress."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to summarize session", e)
                _chatError.value = e.localizedMessage ?: "Could not generate summary right now."
            } finally {
                _chatLoading.value = false
            }
        }
    }

    // Lesson practice & completion
    fun resetLessonFeedback() {
        _lessonFeedbackState.value = UiState.Idle
    }

    fun requestLessonFeedback(lesson: LessonContent, learnerText: String) {
        val clean = learnerText.trim()
        if (clean.isEmpty()) {
            _toastMessage.value = "Write or speak your practice answer first."
            return
        }
        val hindiMode = HindiSupportLevel.fromKey(currentProfileOrNull()?.hindiSupportLevel)
        _lessonFeedbackState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val result = aiService.reviewWritingOrPractice(
                    lessonTitle = lesson.title,
                    practicePrompt = lesson.practicePrompt,
                    learnerResponse = clean,
                    hindiMode = hindiMode,
                    onPartialText = { partial ->
                        if (partial.isNotBlank()) _lessonFeedbackState.value = UiState.Success(partial)
                    }
                )
                if (result.isNotBlank()) {
                    _lessonFeedbackState.value = UiState.Success(result)
                } else {
                    _lessonFeedbackState.value = UiState.Error("Received empty feedback. Please retry.")
                }
            } catch (e: TimeoutCancellationException) {
                _lessonFeedbackState.value = UiState.Error("Feedback timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lesson feedback failed", e)
                _lessonFeedbackState.value = UiState.Error(e.localizedMessage ?: "AI feedback failed.")
            }
        }
    }

    fun completeLesson(lesson: LessonContent, quizCorrect: Boolean, feedbackNote: String?) {
        val score = if (quizCorrect) 92 else 68
        viewModelScope.launch {
            repository.recordLessonCompletion(
                userId = currentUserId,
                lessonId = lesson.id,
                academy = lesson.academy,
                level = lesson.level,
                title = lesson.title,
                score = score,
                durationMinutes = lesson.durationMinutes,
                feedback = feedbackNote ?: if (quizCorrect) "Answered revision check accurately." else "Completed lesson — review recommended."
            ).onSuccess {
                _toastMessage.value = "Lesson completed! Score recorded: $score%."
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save lesson progress."
            }
        }
    }

    // Accent & Pronunciation Studio
    fun recordAccentDrill(item: AccentComparisonItem, accent: AccentOption) {
        viewModelScope.launch {
            repository.addPracticeEntry(
                userId = currentUserId,
                category = PracticeCategory.ACCENT,
                title = "Accent Drill: ${item.category}",
                summary = "Listened to ${accent.label} reference for: \"${item.text}\"",
                score = 80,
                durationSeconds = 60,
                accentUsed = accent.key,
                tutorId = "sarah"
            )
        }
    }

    fun analyzePronunciationTranscript(referenceSentence: String, spokenTranscript: String, accent: AccentOption) {
        val clean = spokenTranscript.trim()
        if (clean.isEmpty()) {
            _toastMessage.value = "Speak or type what you said to get pronunciation feedback."
            return
        }
        val hindiMode = HindiSupportLevel.fromKey(currentProfileOrNull()?.hindiSupportLevel)
        _pronunciationFeedbackState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val feedback = aiService.givePronunciationGuidance(
                    referenceSentence = referenceSentence,
                    spokenTranscript = clean,
                    targetAccent = accent,
                    hindiMode = hindiMode,
                    onPartialText = { partial ->
                        if (partial.isNotBlank()) _pronunciationFeedbackState.value = UiState.Success(partial)
                    }
                )
                if (feedback.isNotBlank()) {
                    _pronunciationFeedbackState.value = UiState.Success(feedback)
                    val refWords = referenceSentence.lowercase().split(Regex("\\W+")).filter { it.isNotBlank() }.toSet()
                    val spokenWords = clean.lowercase().split(Regex("\\W+")).filter { it.isNotBlank() }.toSet()
                    val matchPct = if (refWords.isEmpty()) 0 else ((refWords.intersect(spokenWords).size * 100) / refWords.size).coerceIn(0, 100)
                    repository.addPracticeEntry(
                        userId = currentUserId,
                        category = PracticeCategory.PRONUNCIATION,
                        title = "Pronunciation: ${accent.label}",
                        summary = "Transcript word overlap $matchPct% for: \"$referenceSentence\"",
                        score = matchPct,
                        durationSeconds = 90,
                        accentUsed = accent.key,
                        tutorId = "sarah"
                    )
                } else {
                    _pronunciationFeedbackState.value = UiState.Error("No guidance returned. Please retry.")
                }
            } catch (e: TimeoutCancellationException) {
                _pronunciationFeedbackState.value = UiState.Error("Analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Pronunciation feedback failed", e)
                _pronunciationFeedbackState.value = UiState.Error(e.localizedMessage ?: "Pronunciation check failed.")
            }
        }
    }

    // Personal Learning Assistant (strictly grounded in real user data)
    fun askLearningAssistant(question: String) {
        val clean = question.trim()
        if (clean.isEmpty()) return

        val profile = currentProfileOrNull()
        val level = EnglishLevel.fromKey(profile?.englishLevel)
        val hindiMode = HindiSupportLevel.fromKey(profile?.hindiSupportLevel)
        val completed = (lessonProgressState.value as? UiState.Success)?.data
            ?.filter { it.completed }
            ?.map { "${it.title} (${it.score}%)" }
            .orEmpty()
        val recent = (practiceHistoryState.value as? UiState.Success)?.data
            ?.map { "${it.title}: ${it.summary}" }
            .orEmpty()
        val latestAssessmentNote = (assessmentsState.value as? UiState.Success)?.data
            ?.firstOrNull()?.notes

        _assistantState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val reply = aiService.askLearningAssistant(
                    level = level,
                    completedLessonTitles = completed,
                    recentPracticeSummaries = recent,
                    latestAssessmentNote = latestAssessmentNote,
                    userQuestion = clean,
                    hindiMode = hindiMode,
                    onPartialText = { partial ->
                        if (partial.isNotBlank()) _assistantState.value = UiState.Success(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _assistantState.value = UiState.Success(reply)
                } else {
                    _assistantState.value = UiState.Error("Empty response. Please retry.")
                }
            } catch (e: TimeoutCancellationException) {
                _assistantState.value = UiState.Error("Assistant timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant failed", e)
                _assistantState.value = UiState.Error(e.localizedMessage ?: "Assistant failed. Please try again.")
            }
        }
    }

    // Submit 10-skill assessment (strictly calculated from actual quiz answers)
    fun submitAssessment(answers: Map<String, Int>, onSaved: (EnglishLevel, Int) -> Unit) {
        val questions = PersonaCatalog.assessmentQuestions
        val scoresBySkill = mutableMapOf<String, Int>()
        var correctCount = 0
        questions.forEach { q ->
            val picked = answers[q.id]
            val isCorrect = picked == q.correctIndex
            if (isCorrect) correctCount++
            scoresBySkill[q.skillName] = if (isCorrect) 100 else 0
        }
        val overallPct = (correctCount * 100) / questions.size.coerceAtLeast(1)
        val overallLevel = when {
            overallPct >= 80 -> EnglishLevel.ADVANCED
            overallPct >= 50 -> EnglishLevel.INTERMEDIATE
            else -> EnglishLevel.BEGINNER
        }
        val notes = "Scored $correctCount/${questions.size} ($overallPct%) on the 10-skill diagnostic quiz. Recommended track: ${overallLevel.label}."

        viewModelScope.launch {
            repository.saveAssessment(currentUserId, overallLevel, scoresBySkill, notes)
                .onSuccess {
                    _toastMessage.value = "Assessment saved! Recommended level: ${overallLevel.label}."
                    onSaved(overallLevel, overallPct)
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Failed to save assessment."
                }
        }
    }

    // LoveGuru Conversation Practice Simulator
    private fun findSocialScenario(scenarioId: String): SocialSimScenario =
        LoveGuruContent.simulatorScenarios.firstOrNull { it.id == scenarioId }
            ?: LoveGuruContent.simulatorScenarios.first()

    fun startSocialSim(scenarioId: String, forceReset: Boolean = false) {
        if (!forceReset && _activeSocialScenarioId.value == scenarioId && _socialSimTurns.value.isNotEmpty()) {
            return
        }
        val scenario = findSocialScenario(scenarioId)
        _activeSocialScenarioId.value = scenario.id
        _socialSimStreamingText.value = ""
        _socialSimError.value = null
        _socialSimFeedbackState.value = UiState.Idle
        _socialSimTurns.value = listOf(
            ChatTurn(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = scenario.openingLine
            )
        )
    }

    fun sendSocialSimTurn(
        userText: String,
        onAssistantComplete: ((String) -> Unit)? = null
    ) {
        val clean = userText.trim()
        if (clean.isEmpty() || _socialSimLoading.value) return

        val profile = currentProfileOrNull()
        val scenario = findSocialScenario(_activeSocialScenarioId.value)
        val level = EnglishLevel.fromKey(profile?.englishLevel)
        val accent = AccentOption.fromKey(profile?.selectedAccent)
        val hindiMode = HindiSupportLevel.fromKey(profile?.hindiSupportLevel)

        val priorTurns = _socialSimTurns.value
        _socialSimTurns.value = priorTurns + ChatTurn(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = clean
        )
        _socialSimLoading.value = true
        _socialSimError.value = null
        _socialSimStreamingText.value = ""

        viewModelScope.launch {
            try {
                val reply = aiService.streamSocialSimulatorReply(
                    scenario = scenario,
                    level = level,
                    accent = accent,
                    hindiMode = hindiMode,
                    historyTurns = priorTurns,
                    userMessage = clean,
                    onPartialText = { partial -> _socialSimStreamingText.value = partial }
                )
                _socialSimStreamingText.value = ""
                if (reply.isNotBlank()) {
                    _socialSimTurns.value = _socialSimTurns.value + ChatTurn(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = reply
                    )
                    onAssistantComplete?.invoke(reply)
                } else {
                    _socialSimError.value = "The practice partner returned an empty reply. Please retry."
                }
            } catch (e: TimeoutCancellationException) {
                _socialSimStreamingText.value = ""
                _socialSimError.value = "Response timed out. Check your connection and retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Social simulator reply failed", e)
                _socialSimStreamingText.value = ""
                _socialSimError.value = e.localizedMessage ?: "Could not generate a practice reply. Please retry."
            } finally {
                _socialSimLoading.value = false
            }
        }
    }

    fun requestSocialSimFeedback() {
        val turns = _socialSimTurns.value
        val userTurns = turns.count { it.isUser }
        if (userTurns == 0) {
            _toastMessage.value = "Send at least one practice reply before asking Anna for feedback."
            return
        }
        val scenario = findSocialScenario(_activeSocialScenarioId.value)
        val hindiMode = HindiSupportLevel.fromKey(currentProfileOrNull()?.hindiSupportLevel)
        _socialSimFeedbackState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val feedback = aiService.generateSocialPracticeFeedback(
                    scenario = scenario,
                    turns = turns,
                    hindiMode = hindiMode,
                    onPartialText = { partial ->
                        if (partial.isNotBlank()) {
                            _socialSimFeedbackState.value = UiState.Success(partial)
                        }
                    }
                )
                if (feedback.isNotBlank()) {
                    _socialSimFeedbackState.value = UiState.Success(feedback)
                    repository.saveConversationSummary(
                        userId = currentUserId,
                        tutorId = "loveguru",
                        scenario = "Simulator: ${scenario.title}",
                        messageCount = turns.size,
                        correctionsCount = 0,
                        summary = feedback.take(1500),
                        languageMode = hindiMode.key
                    )
                    repository.addPracticeEntry(
                        userId = currentUserId,
                        category = PracticeCategory.COMMUNICATION,
                        title = "Anna Practice: ${scenario.title}",
                        summary = feedback.take(400),
                        score = (70 + userTurns * 5).coerceAtMost(95),
                        durationSeconds = (userTurns * 45).coerceAtLeast(60),
                        accentUsed = currentProfileOrNull()?.selectedAccent,
                        tutorId = "loveguru"
                    )
                    _toastMessage.value = "Anna's feedback saved to your progress."
                } else {
                    _socialSimFeedbackState.value = UiState.Error("Received empty feedback. Please retry.")
                }
            } catch (e: TimeoutCancellationException) {
                _socialSimFeedbackState.value = UiState.Error("Feedback timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Anna feedback failed", e)
                _socialSimFeedbackState.value = UiState.Error(e.localizedMessage ?: "Could not generate feedback right now.")
            }
        }
    }

    companion object {
        private const val TAG = "PersonaVM"
    }
}

// Helper alias keeping Firestore enum string strictly aligned with firestore.rules
private val PracticeCategory.Companion.CONVERSATION_SAFE: PracticeCategory
    get() = PracticeCategory.SPEAKING
