package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.mutableIntStateOf
import com.example.BuildConfig
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.model.AcademyType
import com.example.data.model.AccentOption
import com.example.data.model.ConversationSummary
import com.example.data.model.DailyTask
import com.example.data.model.EnglishLevel
import com.example.data.model.HindiSupportLevel
import com.example.data.model.LessonProgress
import com.example.data.model.PersonaCatalog
import com.example.data.model.PracticeEntry
import com.example.data.model.SkillAssessment
import com.example.data.model.SpeechSpeed
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.components.SkillBarChart
import com.example.ui.navigation.PersonaScreen

@Composable
fun ProgressDashboardScreen(
    profile: UserProfile?,
    lessonProgress: List<LessonProgress>,
    practiceHistory: List<PracticeEntry>,
    conversations: List<ConversationSummary>,
    assessments: List<SkillAssessment>,
    onNavigate: (PersonaScreen) -> Unit
) {
    val latestAssessment = assessments.firstOrNull()
    val completedCount = lessonProgress.count { it.completed }
    val avgLessonScore = lessonProgress.filter { it.completed }.map { it.score.toInt() }.average()
        .takeIf { !it.isNaN() }?.toInt() ?: 0

    val skillScores = if (latestAssessment != null) {
        listOf(
            "Grammar" to latestAssessment.grammarScore.toInt(),
            "Vocabulary" to latestAssessment.vocabularyScore.toInt(),
            "Reading" to latestAssessment.readingScore.toInt(),
            "Writing" to latestAssessment.writingScore.toInt(),
            "Listening" to latestAssessment.listeningScore.toInt(),
            "Pronunciation" to latestAssessment.pronunciationScore.toInt(),
            "Speaking" to latestAssessment.speakingScore.toInt(),
            "Conversation" to latestAssessment.conversationScore.toInt(),
            "Communication" to latestAssessment.communicationScore.toInt(),
            "Presentation" to latestAssessment.presentationScore.toInt()
        )
    } else emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Progress Dashboard", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Every score comes directly from your completed lessons, drills, and diagnostic quiz.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PersonaCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("$completedCount/${PersonaCatalog.lessons.size}", style = MaterialTheme.typography.headlineMedium)
                        Text("Lessons done", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                PersonaCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(if (avgLessonScore > 0) "$avgLessonScore%" else "—", style = MaterialTheme.typography.headlineMedium)
                        Text("Avg lesson score", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                PersonaCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${conversations.size}", style = MaterialTheme.typography.headlineMedium)
                        Text("AI sessions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onNavigate(PersonaScreen.Assessment) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Quiz, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Assessment")
                }
                OutlinedButton(
                    onClick = { onNavigate(PersonaScreen.DailyPlanner) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Today, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Planner")
                }
            }
        }

        item {
            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("10-Skill Competency Breakdown", style = MaterialTheme.typography.titleMedium)
                    if (skillScores.isEmpty()) {
                        Text(
                            "You haven't taken the initial 10-skill assessment yet. Tap 'Assessment' above to generate your honest baseline scores.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        SkillBarChart(scores = skillScores)
                        Text(
                            "How calculated: Each question in the 10-skill diagnostic maps directly to its corresponding skill (0% or 100%). Latest result: ${latestAssessment?.notes.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            PersonaCard(
                onClick = { onNavigate(PersonaScreen.LearningAssistant) },
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ask AI Learning Assistant", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Get revision tips & next steps grounded in your real progress.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (conversations.isNotEmpty()) {
            item {
                Text("Saved Conversation Summaries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            items(conversations.take(5), key = { it.docId }) { conv ->
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${PersonaCatalog.tutorById(conv.tutorId).name} • ${conv.scenario}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "${conv.messageCount} messages • ${conv.languageMode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            conv.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text("Practice History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        if (practiceHistory.isEmpty()) {
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No practice records yet. Complete a lesson or voice drill to begin tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(practiceHistory.take(10), key = { it.docId }) { entry ->
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleSmall)
                            Text(entry.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${entry.score}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
fun AssessmentScreen(
    onBack: () -> Unit,
    onSubmit: (Map<String, Int>, (EnglishLevel, Int) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)
    val questions = PersonaCatalog.assessmentQuestions
    val answers = remember { mutableStateMapOf<String, Int>() }
    var resultSummary by remember { mutableStateOf<Pair<EnglishLevel, Int>?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = "10-Skill Assessment",
            subtitle = "${answers.size}/${questions.size} answered",
            onBack = onBack
        )

        LinearProgressIndicator(
            progress = { answers.size.toFloat() / questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(6.dp).clip(RoundedCornerShape(3.dp))
        )

        if (resultSummary != null) {
            val (level, pct) = resultSummary!!
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Outlined.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text("Score: $pct%", style = MaterialTheme.typography.displayMedium)
                Text("Recommended Track: ${level.label}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Saved directly to your Progress Dashboard and applied to your learning track.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onBack, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("View Progress Dashboard")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(questions, key = { it.id }) { q ->
                    PersonaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(q.skillName.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(q.prompt, style = MaterialTheme.typography.titleSmall)
                            Text("Hint: ${q.hindiHint}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            q.options.forEachIndexed { idx, opt ->
                                val selected = answers[q.id] == idx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.fillMaxWidth().clickable { answers[q.id] = idx }
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            onSubmit(answers.toMap()) { level, pct ->
                                resultSummary = level to pct
                            }
                        },
                        enabled = answers.size == questions.size,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_assessment_button")
                    ) {
                        Text(
                            if (answers.size == questions.size) "Calculate & Save Assessment"
                            else "Answer all ${questions.size} questions (${answers.size}/${questions.size})"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyPlannerScreen(
    tasks: List<DailyTask>,
    dailyGoalMinutes: Int,
    onBack: () -> Unit,
    onAddTask: (String, AcademyType, Int) -> Unit,
    onToggleTask: (DailyTask) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newMinutes by remember { mutableStateOf("15") }
    var selectedAcademy by remember { mutableStateOf(AcademyType.ENGLISH) }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Learning Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Task title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newMinutes,
                        onValueChange = { newMinutes = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Minutes (1-240)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mins = newMinutes.toIntOrNull()?.coerceIn(1, 240) ?: 15
                        if (newTitle.isNotBlank()) {
                            onAddTask(newTitle, selectedAcademy, mins)
                            newTitle = ""
                            showAddDialog = false
                        }
                    }
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    val doneMins = tasks.filter { it.completed }.sumOf { it.targetMinutes.toInt() }
    val pct = (doneMins.toFloat() / dailyGoalMinutes.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = "Daily Planner",
            subtitle = "$doneMins / $dailyGoalMinutes min completed",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_planner_task_button")) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add task")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Today's Target: $dailyGoalMinutes minutes", style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text("${(pct * 100).toInt()}% of daily target done", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            items(tasks, key = { it.docId }) { task ->
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleTask(task) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            if (task.completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = "Toggle task",
                            tint = if (task.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${AcademyType.fromKey(task.academy).label} • ${task.targetMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteTask(task.docId) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningAssistantScreen(
    assistantState: UiState<String>,
    onBack: () -> Unit,
    onAsk: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var question by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Create a 7-day revision plan for me",
        "What should I practice next based on my history?",
        "Explain present perfect vs past simple in Hindi",
        "Give me 3 daily confidence habits"
    )

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = "AI Learning Assistant",
            subtitle = "Grounded in your real progress",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Quick Prompts", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickPrompts.forEach { q ->
                        AssistChip(onClick = { onAsk(q) }, label = { Text(q) })
                    }
                }
            }

            item {
                when (assistantState) {
                    UiState.Idle -> {
                        PersonaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Ask for a study plan, grammar explanation in Hindi, or your next recommended lesson. Recommendations use only your real saved activity.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    UiState.Loading -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Preparing your personalized advice...")
                        }
                    }
                    is UiState.Success -> {
                        PersonaCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                assistantState.data,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    is UiState.Error -> {
                        Text(assistantState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = { Text("Ask your assistant...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val q = question.trim()
                        if (q.isNotEmpty()) {
                            question = ""
                            onAsk(q)
                        }
                    },
                    enabled = question.isNotBlank() && assistantState !is UiState.Loading,
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Ask")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    profile: UserProfile?,
    onBack: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectHindiMode: (HindiSupportLevel) -> Unit,
    onSelectAccent: (AccentOption) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onSelectLevel: (EnglishLevel) -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSubscription: () -> Unit = {},
    onOpenVoiceTests: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBack)
    val themeMode = ThemeMode.fromKey(profile?.themeMode)
    val hindiMode = HindiSupportLevel.fromKey(profile?.hindiSupportLevel)
    val accent = AccentOption.fromKey(profile?.selectedAccent)
    val speed = SpeechSpeed.fromKey(profile?.speechSpeed)
    val level = EnglishLevel.fromKey(profile?.englishLevel)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var versionTaps by remember { mutableIntStateOf(0) }
    var devDiagnosticsUnlocked by remember { mutableStateOf(BuildConfig.DEBUG) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account & Data?") },
            text = {
                Text(
                    "This permanently deletes your Persona AI profile, lesson progress, practice history, conversation reports, assessments, and daily planner tasks from Cloud Firestore and removes your sign-in account. This cannot be undone.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(title = "Settings", subtitle = "Language, voice, plans & privacy", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PersonaCard(
                    onClick = onOpenSubscription,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth().testTag("settings_subscription_card")
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subscription & Plans", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Current: Free Starter • Compare Plus & Premium tiers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                PersonaCard(
                    onClick = onOpenVoiceTests,
                    modifier = Modifier.fillMaxWidth().testTag("settings_voice_tests_card")
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Microphone & Speaker Test", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Check tutor playback volume and live mic recognition",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { m ->
                                FilterChip(selected = m == themeMode, onClick = { onSelectTheme(m) }, label = { Text(m.label) })
                            }
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Teaching Language Mode", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HindiSupportLevel.entries.forEach { m ->
                                FilterChip(selected = m == hindiMode, onClick = { onSelectHindiMode(m) }, label = { Text(m.label) })
                            }
                        }
                        Text(hindiMode.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Default Voice Accent", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccentOption.entries.forEach { a ->
                                FilterChip(selected = a == accent, onClick = { onSelectAccent(a) }, label = { Text(a.shortLabel) })
                            }
                        }
                        Text("Speech Speed", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SpeechSpeed.entries.forEach { sp ->
                                FilterChip(selected = sp == speed, onClick = { onSelectSpeed(sp) }, label = { Text(sp.label) })
                            }
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("English Proficiency Track", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EnglishLevel.entries.forEach { l ->
                                FilterChip(selected = l == level, onClick = { onSelectLevel(l) }, label = { Text(l.label) })
                            }
                        }
                    }
                }
            }

            item {
                PersonaCard(onClick = onOpenHelp, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Outlined.HelpOutline, contentDescription = null)
                        Text("Help, Privacy & AI Disclosures", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            if (devDiagnosticsUnlocked) {
                item {
                    PersonaCard(
                        onClick = onOpenDiagnostics,
                        modifier = Modifier.fillMaxWidth().testTag("settings_dev_diagnostics_card")
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Outlined.BugReport, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column {
                                Text("Audio Diagnostics (Developer Only)", style = MaterialTheme.typography.titleSmall)
                                Text("Inspect TTS/STT engine, audio focus & error logs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }

            item {
                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("delete_account_button")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Account & Data")
                }
            }

            item {
                Text(
                    text = "Persona AI v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            versionTaps++
                            if (versionTaps >= 5) devDiagnosticsUnlocked = true
                        }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    lessonCount: Int,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateDisplayName: (String) -> Unit = {},
    onSelectLevel: (EnglishLevel) -> Unit = {},
    onSelectHindiMode: (HindiSupportLevel) -> Unit = {},
    onSelectAccent: (AccentOption) -> Unit = {},
    onSelectDailyGoal: (Int) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    var nameDraft by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "Learner") }
    var goalDraft by remember(profile?.dailyGoalMinutes) { mutableStateOf((profile?.dailyGoalMinutes ?: 20L).toString()) }

    val level = EnglishLevel.fromKey(profile?.englishLevel)
    val hindiMode = HindiSupportLevel.fromKey(profile?.hindiSupportLevel)
    val accent = AccentOption.fromKey(profile?.selectedAccent)

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(title = "User Profile", subtitle = "Edit your learning identity", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(profile?.displayName ?: "Learner", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            profile?.email ?: "Signed-in learner account",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Default Tutor: ${PersonaCatalog.tutorById(profile?.preferredTutorId ?: "sarah").name}", style = MaterialTheme.typography.bodyMedium)
                        Text("Lessons Completed: $lessonCount", style = MaterialTheme.typography.bodyMedium)
                        Text("Total Practice Time: ${profile?.totalMinutesPracticed ?: 0} min", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Edit Display Name", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { if (it.length <= 80) nameDraft = it },
                            label = { Text("Display name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )
                        Button(
                            onClick = { onUpdateDisplayName(nameDraft) },
                            enabled = nameDraft.isNotBlank() && nameDraft.trim() != profile?.displayName,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_name_button")
                        ) {
                            Text("Save Name")
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Learning Level", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EnglishLevel.entries.forEach { l ->
                                FilterChip(selected = l == level, onClick = { onSelectLevel(l) }, label = { Text(l.label) })
                            }
                        }
                        Text("Preferred Language Mode", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HindiSupportLevel.entries.forEach { h ->
                                FilterChip(selected = h == hindiMode, onClick = { onSelectHindiMode(h) }, label = { Text(h.label) })
                            }
                        }
                        Text("Preferred Accent", style = MaterialTheme.typography.titleSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccentOption.entries.forEach { a ->
                                FilterChip(selected = a == accent, onClick = { onSelectAccent(a) }, label = { Text(a.shortLabel) })
                            }
                        }
                        Text("Daily Learning Goal (minutes)", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = goalDraft,
                                onValueChange = { goalDraft = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text("5–240 min") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val mins = goalDraft.toIntOrNull()?.coerceIn(5, 240) ?: 20
                                    onSelectDailyGoal(mins)
                                },
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(onClick = onOpenSettings, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("More Settings & Privacy")
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(title = "Help & Disclosures", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("AI-Generated Tutors & Avatar", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Sarah, Alexia, Maya, Emma, and Anna are original fictional AI-generated personas designed strictly for education and communication coaching. They are not real humans or romantic partners. Live tutor sessions use audio-reactive lip-sync crossfading, gentle breathing motion, and real-time subtitles clearly marked as AI-generated.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Voice & Accent Availability", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "When online, Persona AI uses Gemini neural adult female voices tailored to each tutor and selected accent. When offline or unavailable, it automatically falls back to your Android device's locally installed female Text-to-Speech voice and clearly labels it. Speaking feedback analyzes your transcript honestly (including filler words & measured duration) without inventing fake acoustic pitch percentages.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Privacy, Audio & Data Deletion", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Your learning progress is isolated strictly under your signed-in account in Cloud Firestore. Raw microphone audio is processed strictly in memory for transcription and is never stored to disk or cloud by default. You can permanently delete your cloud data and account anytime from Settings → Delete Account & Data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
