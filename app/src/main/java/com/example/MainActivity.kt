package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.PersonaAiService
import com.example.core.UiState
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.model.AccentOption
import com.example.data.model.SpeechSpeed
import com.example.data.model.ThemeMode
import com.example.data.repository.PersonaRepository
import com.example.ui.navigation.PersonaScreen
import com.example.ui.screens.AcademiesHubScreen
import com.example.ui.screens.AcademyDetailScreen
import com.example.ui.screens.AccentComparisonScreen
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DailyPlannerScreen
import com.example.ui.screens.HelpSupportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningAssistantScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LiveConversationScreen
import com.example.ui.screens.LoveGuruHubScreen
import com.example.ui.screens.LoveGuruProgressScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressDashboardScreen
import com.example.ui.screens.PronunciationPracticeScreen
import com.example.core.deleteFirebaseAuthAccount
import com.example.ui.screens.AudioDiagnosticsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialSimulatorScreen
import com.example.ui.screens.SocialSkillsCategoryScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TutorProfileScreen
import com.example.ui.screens.TutorsDirectoryScreen
import com.example.ui.screens.VoiceStudioScreen
import com.example.ui.screens.VoiceTestsScreen
import com.example.ui.theme.PersonaAITheme
import com.example.ui.viewmodel.PersonaViewModel
import com.example.voice.BilingualVoiceCatalog
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguageMode
import com.example.voice.VoicePreferencesStore
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase operations.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            PersonaAIAppRoot()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private data class NavTab(
    val screen: PersonaScreen,
    val label: String,
    val icon: ImageVector
)

private val primaryTabs = listOf(
    NavTab(PersonaScreen.Home, "Home", Icons.Outlined.Home),
    NavTab(PersonaScreen.Academies, "Learn", Icons.AutoMirrored.Outlined.MenuBook),
    NavTab(PersonaScreen.VoiceStudio, "Voice", Icons.Outlined.GraphicEq),
    NavTab(PersonaScreen.Tutors, "Tutors", Icons.Outlined.RecordVoiceOver),
    NavTab(PersonaScreen.Progress, "Progress", Icons.Outlined.BarChart)
)

@Composable
private fun PersonaAIAppRoot(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        PersonaAITheme(darkTheme = true) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                AuthScreen(onAuthSuccess = {})
            }
        }
    } else {
        key(user.uid) {
            AuthenticatedPersonaShell(user = user)
        }
    }
}

@Composable
private fun AuthenticatedPersonaShell(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: PersonaViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                PersonaViewModel(
                    repository = PersonaRepository(db),
                    aiService = PersonaAiService(),
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: "Learner",
                    initialEmail = user.email
                )
            }
        }
    )

    val aiService = remember { PersonaAiService() }
    val voicePrefs = remember(context) { VoicePreferencesStore(context.applicationContext) }
    val voiceLanguageMode by voicePrefs.voiceLanguageModeFlow.collectAsStateWithLifecycle(initialValue = VoiceLanguageMode.HINGLISH)
    val preferredNeuralVoice by voicePrefs.preferredNeuralVoiceFlow.collectAsStateWithLifecycle(initialValue = BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE)
    val voiceEngine = remember(context, aiService) { VoiceEngine(context.applicationContext, aiService) }
    LaunchedEffect(voiceLanguageMode, preferredNeuralVoice) {
        voiceEngine.currentLanguageMode = voiceLanguageMode
        voiceEngine.preferredVoiceOverride = preferredNeuralVoice.takeIf { it != BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE }
    }
    DisposableEffect(voiceEngine) {
        onDispose { voiceEngine.release() }
    }

    val voiceState by voiceEngine.state.collectAsStateWithLifecycle()
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val progressUi by viewModel.lessonProgressState.collectAsStateWithLifecycle()
    val practiceUi by viewModel.practiceHistoryState.collectAsStateWithLifecycle()
    val convUi by viewModel.conversationsState.collectAsStateWithLifecycle()
    val assessUi by viewModel.assessmentsState.collectAsStateWithLifecycle()
    val tasksUi by viewModel.dailyTasksState.collectAsStateWithLifecycle()

    val chatTurns by viewModel.chatTurns.collectAsStateWithLifecycle()
    val chatStreaming by viewModel.chatStreamingText.collectAsStateWithLifecycle()
    val chatLoading by viewModel.chatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val sessionSummary by viewModel.sessionSummary.collectAsStateWithLifecycle()
    val lessonFeedback by viewModel.lessonFeedbackState.collectAsStateWithLifecycle()
    val pronFeedback by viewModel.pronunciationFeedbackState.collectAsStateWithLifecycle()
    val assistantState by viewModel.assistantState.collectAsStateWithLifecycle()
    val socialSimTurns by viewModel.socialSimTurns.collectAsStateWithLifecycle()
    val socialSimStreaming by viewModel.socialSimStreamingText.collectAsStateWithLifecycle()
    val socialSimLoading by viewModel.socialSimLoading.collectAsStateWithLifecycle()
    val socialSimError by viewModel.socialSimError.collectAsStateWithLifecycle()
    val socialSimFeedback by viewModel.socialSimFeedbackState.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastMessage.collectAsStateWithLifecycle()

    val profile = (profileUi as? UiState.Success)?.data
    val lessonProgress = (progressUi as? UiState.Success)?.data.orEmpty()
    val practiceHistory = (practiceUi as? UiState.Success)?.data.orEmpty()
    val conversations = (convUi as? UiState.Success)?.data.orEmpty()
    val assessments = (assessUi as? UiState.Success)?.data.orEmpty()
    val dailyTasks = (tasksUi as? UiState.Success)?.data.orEmpty()

    val themeMode = ThemeMode.fromKey(profile?.themeMode)
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val activeAccent = AccentOption.fromKey(profile?.selectedAccent)
    val activeSpeed = SpeechSpeed.fromKey(profile?.speechSpeed)

    val backStack = remember { mutableStateListOf<PersonaScreen>(PersonaScreen.Home) }
    val currentScreen = backStack.lastOrNull() ?: PersonaScreen.Home

    fun navigate(dest: PersonaScreen) {
        val isPrimary = primaryTabs.any { it.screen == dest }
        if (isPrimary) {
            backStack.clear()
            backStack.add(dest)
        } else {
            if (dest is PersonaScreen.LessonDetail) viewModel.resetLessonFeedback()
            if (dest is PersonaScreen.LiveConversation) {
                viewModel.startConversationSession(dest.tutorId, dest.scenarioTitle)
            }
            if (dest is PersonaScreen.SocialSimulator) {
                viewModel.startSocialSim(dest.scenarioId)
            }
            backStack.add(dest)
        }
    }

    fun popBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            backStack[0] = PersonaScreen.Home
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val msg = toastMsg
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    val isTopLevel = primaryTabs.any { it.screen == currentScreen }

    PersonaAITheme(darkTheme = useDark) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail && isTopLevel) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            primaryTabs.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentScreen == tab.screen,
                                    onClick = { navigate(tab.screen) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                ) {
                    if (useRail && isTopLevel) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            primaryTabs.forEach { tab ->
                                NavigationRailItem(
                                    selected = currentScreen == tab.screen,
                                    onClick = { navigate(tab.screen) },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                            when (val screen = currentScreen) {
                                PersonaScreen.Home -> HomeScreen(
                                    profile = profile,
                                    lessonProgress = lessonProgress,
                                    practiceHistory = practiceHistory,
                                    dailyTasks = dailyTasks,
                                    onNavigate = ::navigate,
                                    onToggleTask = viewModel::toggleDailyTask
                                )
                                PersonaScreen.Academies -> AcademiesHubScreen(
                                    lessonProgress = lessonProgress,
                                    onNavigate = ::navigate
                                )
                                PersonaScreen.VoiceStudio -> VoiceStudioScreen(
                                    selectedAccent = activeAccent,
                                    selectedSpeed = activeSpeed,
                                    selectedLanguageMode = voiceLanguageMode,
                                    selectedNeuralVoice = preferredNeuralVoice,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    onSelectAccent = viewModel::setAccent,
                                    onSelectSpeed = viewModel::setSpeechSpeed,
                                    onSelectLanguageMode = { mode ->
                                        voiceEngine.currentLanguageMode = mode
                                        scope.launch { voicePrefs.setVoiceLanguageMode(mode) }
                                        viewModel.showMessage("Voice language: ${mode.label}")
                                    },
                                    onSelectNeuralVoice = { voiceName ->
                                        voiceEngine.preferredVoiceOverride = voiceName.takeIf { it != BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE }
                                        scope.launch { voicePrefs.setPreferredNeuralVoice(voiceName) }
                                        viewModel.showMessage(
                                            if (voiceName == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
                                                "Each tutor will use her own unique female voice."
                                            } else {
                                                "All tutors set to $voiceName."
                                            }
                                        )
                                    },
                                    onOpenComparison = { navigate(PersonaScreen.AccentComparison) },
                                    onOpenPronunciation = { navigate(PersonaScreen.PronunciationPractice) },
                                    onOpenVoiceLab = { navigate(PersonaScreen.VoiceTests) }
                                )
                                PersonaScreen.Tutors -> TutorsDirectoryScreen(
                                    preferredTutorId = profile?.preferredTutorId ?: "sarah",
                                    onSelectTutorProfile = { id -> navigate(PersonaScreen.TutorProfile(id)) },
                                    onStartChat = { id, sc -> navigate(PersonaScreen.LiveConversation(id, sc)) }
                                )
                                PersonaScreen.Progress -> ProgressDashboardScreen(
                                    profile = profile,
                                    lessonProgress = lessonProgress,
                                    practiceHistory = practiceHistory,
                                    conversations = conversations,
                                    assessments = assessments,
                                    onNavigate = ::navigate
                                )
                                is PersonaScreen.TutorProfile -> TutorProfileScreen(
                                    tutorId = screen.tutorId,
                                    isDefault = profile?.preferredTutorId == screen.tutorId,
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    voiceEngine = voiceEngine,
                                    onBack = ::popBack,
                                    onSetDefault = { viewModel.setPreferredTutor(screen.tutorId) },
                                    onStartChat = { id, sc -> navigate(PersonaScreen.LiveConversation(id, sc)) },
                                    onOpenLoveGuruAcademy = if (screen.tutorId == "loveguru") {
                                        { navigate(PersonaScreen.LoveGuruHub) }
                                    } else null
                                )
                                is PersonaScreen.LiveConversation -> LiveConversationScreen(
                                    tutorId = screen.tutorId,
                                    scenarioTitle = screen.scenarioTitle,
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    languageMode = voiceLanguageMode,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    turns = chatTurns,
                                    streamingText = chatStreaming,
                                    isLoading = chatLoading,
                                    errorMessage = chatError,
                                    sessionSummary = sessionSummary,
                                    onBack = ::popBack,
                                    onSendMessage = viewModel::sendChatMessage,
                                    onEndSession = viewModel::endAndSummarizeSession,
                                    onSelectAccent = viewModel::setAccent,
                                    onSelectSpeed = viewModel::setSpeechSpeed,
                                    onSelectLanguageMode = { mode ->
                                        voiceEngine.currentLanguageMode = mode
                                        scope.launch { voicePrefs.setVoiceLanguageMode(mode) }
                                        viewModel.showMessage("Switched to ${mode.label}")
                                    },
                                    onClearSummary = viewModel::clearSessionSummary,
                                    onNotify = viewModel::showMessage
                                )
                                is PersonaScreen.AcademyDetail -> AcademyDetailScreen(
                                    academy = screen.academy,
                                    initialLevel = screen.initialLevel,
                                    lessonProgress = lessonProgress,
                                    onBack = ::popBack,
                                    onOpenLesson = { id -> navigate(PersonaScreen.LessonDetail(id)) }
                                )
                                is PersonaScreen.LessonDetail -> LessonDetailScreen(
                                    lessonId = screen.lessonId,
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    voiceEngine = voiceEngine,
                                    feedbackState = lessonFeedback,
                                    onBack = ::popBack,
                                    onAskAiFeedback = viewModel::requestLessonFeedback,
                                    onCompleteLesson = viewModel::completeLesson
                                )
                                PersonaScreen.AccentComparison -> AccentComparisonScreen(
                                    speed = activeSpeed,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    onBack = ::popBack,
                                    onRecordDrill = viewModel::recordAccentDrill
                                )
                                PersonaScreen.PronunciationPractice -> PronunciationPracticeScreen(
                                    selectedAccent = activeAccent,
                                    speed = activeSpeed,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    feedbackState = pronFeedback,
                                    onBack = ::popBack,
                                    onAnalyzeTranscript = viewModel::analyzePronunciationTranscript,
                                    onNotify = viewModel::showMessage
                                )
                                PersonaScreen.Assessment -> AssessmentScreen(
                                    onBack = ::popBack,
                                    onSubmit = viewModel::submitAssessment
                                )
                                PersonaScreen.DailyPlanner -> DailyPlannerScreen(
                                    tasks = dailyTasks,
                                    dailyGoalMinutes = (profile?.dailyGoalMinutes ?: 20L).toInt(),
                                    onBack = ::popBack,
                                    onAddTask = viewModel::addDailyTask,
                                    onToggleTask = viewModel::toggleDailyTask,
                                    onDeleteTask = viewModel::deleteDailyTask
                                )
                                PersonaScreen.LearningAssistant -> LearningAssistantScreen(
                                    assistantState = assistantState,
                                    onBack = ::popBack,
                                    onAsk = viewModel::askLearningAssistant
                                )
                                PersonaScreen.Settings -> SettingsScreen(
                                    profile = profile,
                                    onBack = ::popBack,
                                    onSelectTheme = viewModel::setThemeMode,
                                    onSelectHindiMode = viewModel::setHindiSupport,
                                    onSelectAccent = viewModel::setAccent,
                                    onSelectSpeed = viewModel::setSpeechSpeed,
                                    onSelectLevel = viewModel::setEnglishLevel,
                                    onOpenHelp = { navigate(PersonaScreen.HelpSupport) },
                                    onOpenSubscription = { navigate(PersonaScreen.Subscription) },
                                    onOpenVoiceTests = { navigate(PersonaScreen.VoiceTests) },
                                    onOpenDiagnostics = { navigate(PersonaScreen.AudioDiagnostics) },
                                    onDeleteAccount = {
                                        voiceEngine.stopSpeaking()
                                        voiceEngine.stopListening(discardAiMic = true)
                                        viewModel.deleteAccountAndData(
                                            onSuccess = {
                                                deleteFirebaseAuthAccount(
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onDeleted = {},
                                                    onRecentLoginRequired = {
                                                        viewModel.showMessage("Cloud data deleted. Please sign out and sign back in once to permanently remove your auth login.")
                                                    },
                                                    onError = { msg -> viewModel.showMessage(msg) }
                                                )
                                            },
                                            onError = { msg -> viewModel.showMessage(msg) }
                                        )
                                    },
                                    onSignOut = {
                                        voiceEngine.stopSpeaking()
                                        voiceEngine.stopListening()
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                                PersonaScreen.Profile -> ProfileScreen(
                                    profile = profile,
                                    lessonCount = lessonProgress.count { it.completed },
                                    onBack = ::popBack,
                                    onOpenSettings = { navigate(PersonaScreen.Settings) },
                                    onUpdateDisplayName = viewModel::updateDisplayName,
                                    onSelectLevel = viewModel::setEnglishLevel,
                                    onSelectHindiMode = viewModel::setHindiSupport,
                                    onSelectAccent = viewModel::setAccent,
                                    onSelectDailyGoal = viewModel::setDailyGoal
                                )
                                PersonaScreen.HelpSupport -> HelpSupportScreen(onBack = ::popBack)
                                PersonaScreen.Subscription -> SubscriptionScreen(
                                    onBack = ::popBack,
                                    onNotify = viewModel::showMessage
                                )
                                PersonaScreen.VoiceTests -> VoiceTestsScreen(
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    selectedNeuralVoice = preferredNeuralVoice,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    onSelectSpeed = viewModel::setSpeechSpeed,
                                    onSelectDefaultVoice = { voiceName ->
                                        voiceEngine.preferredVoiceOverride = voiceName.takeIf { it != BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE }
                                        scope.launch { voicePrefs.setPreferredNeuralVoice(voiceName) }
                                    },
                                    onBack = ::popBack,
                                    onNotify = viewModel::showMessage
                                )
                                PersonaScreen.AudioDiagnostics -> AudioDiagnosticsScreen(
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    onBack = ::popBack,
                                    onNotify = viewModel::showMessage
                                )
                                PersonaScreen.LoveGuruHub -> LoveGuruHubScreen(
                                    lessonProgress = lessonProgress,
                                    conversations = conversations,
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    voiceEngine = voiceEngine,
                                    onBack = ::popBack,
                                    onNavigate = ::navigate
                                )
                                is PersonaScreen.SocialSkillsCategory -> SocialSkillsCategoryScreen(
                                    initialCategory = screen.category,
                                    lessonProgress = lessonProgress,
                                    onBack = ::popBack,
                                    onOpenLesson = { id -> navigate(PersonaScreen.LessonDetail(id)) }
                                )
                                is PersonaScreen.SocialSimulator -> SocialSimulatorScreen(
                                    scenarioId = screen.scenarioId,
                                    accent = activeAccent,
                                    speed = activeSpeed,
                                    voiceState = voiceState,
                                    voiceEngine = voiceEngine,
                                    turns = socialSimTurns,
                                    streamingText = socialSimStreaming,
                                    isLoading = socialSimLoading,
                                    errorMessage = socialSimError,
                                    feedbackState = socialSimFeedback,
                                    onBack = ::popBack,
                                    onReset = { viewModel.startSocialSim(screen.scenarioId, forceReset = true) },
                                    onSelectSpeed = viewModel::setSpeechSpeed,
                                    onSendMessage = viewModel::sendSocialSimTurn,
                                    onRequestFeedback = viewModel::requestSocialSimFeedback,
                                    onNotify = viewModel::showMessage
                                )
                                PersonaScreen.LoveGuruProgress -> LoveGuruProgressScreen(
                                    lessonProgress = lessonProgress,
                                    conversations = conversations,
                                    practiceHistory = practiceHistory,
                                    onBack = ::popBack,
                                    onOpenLesson = { id -> navigate(PersonaScreen.LessonDetail(id)) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
