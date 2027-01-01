package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.model.AcademyType
import com.example.data.model.AccentOption
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonContent
import com.example.data.model.LessonProgress
import com.example.data.model.PersonaCatalog
import com.example.data.model.SpeechSpeed
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.navigation.PersonaScreen
import com.example.voice.VoiceEngine

@Composable
fun AcademiesHubScreen(
    lessonProgress: List<LessonProgress>,
    onNavigate: (PersonaScreen) -> Unit
) {
    val completedSet = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Learning Academies", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Structured bilingual lessons from beginner foundations to advanced fluency and workplace leadership.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val tracks = listOf(
            Triple(AcademyType.ENGLISH, "English Academy", Icons.AutoMirrored.Outlined.MenuBook),
            Triple(AcademyType.COMMUNICATION, "Communication & Social", Icons.Outlined.Forum),
            Triple(AcademyType.PERSONAL_DEV, "Personal Development", Icons.Outlined.Psychology),
            Triple(AcademyType.BUSINESS, "Business & Professional", Icons.Outlined.BusinessCenter),
            Triple(AcademyType.RELATIONSHIPS, "Relationship & Social Skills", Icons.Outlined.Diversity3)
        )

        items(tracks) { (academy, title, icon) ->
            val lessons = PersonaCatalog.lessons.filter { it.academy == academy }
            val done = lessons.count { it.id in completedSet }
            val subtitle = when (academy) {
                AcademyType.ENGLISH -> "Alphabet, grammar, spelling, reading, writing & debates"
                AcademyType.COMMUNICATION -> "Conversation starters, active listening, empathy & boundaries"
                AcademyType.PERSONAL_DEV -> "Confidence, emotional intelligence, habits & time control"
                AcademyType.BUSINESS -> "Customer care, retail, interviews, sales & crisp emails"
                AcademyType.RELATIONSHIPS -> "Anna: 15 lessons, friendships, consent & face-to-face simulator"
                AcademyType.VOICE_STUDIO -> ""
            }
            AcademyRowCard(
                icon = icon,
                title = title,
                subtitle = subtitle,
                progressLabel = "$done / ${lessons.size} completed",
                onClick = {
                    if (academy == AcademyType.RELATIONSHIPS) {
                        onNavigate(PersonaScreen.LoveGuruHub)
                    } else {
                        onNavigate(PersonaScreen.AcademyDetail(academy))
                    }
                }
            )
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Quick Skill Tracks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    QuickLevelChip("Beginner English") {
                        onNavigate(PersonaScreen.AcademyDetail(AcademyType.ENGLISH, EnglishLevel.BEGINNER))
                    }
                }
                item {
                    QuickLevelChip("Intermediate English") {
                        onNavigate(PersonaScreen.AcademyDetail(AcademyType.ENGLISH, EnglishLevel.INTERMEDIATE))
                    }
                }
                item {
                    QuickLevelChip("Advanced English") {
                        onNavigate(PersonaScreen.AcademyDetail(AcademyType.ENGLISH, EnglishLevel.ADVANCED))
                    }
                }
                item {
                    QuickLevelChip("Pronunciation Lab") {
                        onNavigate(PersonaScreen.PronunciationPractice)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLevelChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .height(48.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
private fun AcademyRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    progressLabel: String,
    onClick: () -> Unit
) {
    PersonaCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("academy_card_${title.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(progressLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = "Open academy", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AcademyDetailScreen(
    academy: AcademyType,
    initialLevel: EnglishLevel,
    lessonProgress: List<LessonProgress>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedLevel by remember { mutableStateOf<EnglishLevel?>(if (academy == AcademyType.ENGLISH) initialLevel else null) }
    val progressMap = lessonProgress.associateBy { it.lessonId }
    val filtered = PersonaCatalog.lessons.filter {
        it.academy == academy && (selectedLevel == null || it.level == selectedLevel)
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = academy.label,
            subtitle = "${filtered.size} structured bilingual lessons",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    label = { Text("All") }
                )
            }
            items(EnglishLevel.entries) { lvl ->
                FilterChip(
                    selected = selectedLevel == lvl,
                    onClick = { selectedLevel = lvl },
                    label = { Text(lvl.label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered, key = { it.id }) { lesson ->
                val prog = progressMap[lesson.id]
                PersonaCard(
                    onClick = { onOpenLesson(lesson.id) },
                    modifier = Modifier.fillMaxWidth().testTag("lesson_item_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "${lesson.level.label} • ${lesson.skillTag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${lesson.durationMinutes} min • Tutor: ${PersonaCatalog.tutorById(lesson.tutorId).name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (prog?.completed == true) {
                            Column(horizontalAlignment = Alignment.End) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.tertiary)
                                Text("${prog.score}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            }
                        } else {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Start lesson", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonDetailScreen(
    lessonId: String,
    accent: AccentOption,
    speed: SpeechSpeed,
    voiceEngine: VoiceEngine,
    feedbackState: UiState<String>,
    onBack: () -> Unit,
    onAskAiFeedback: (LessonContent, String) -> Unit,
    onCompleteLesson: (LessonContent, Boolean, String?) -> Unit
) {
    BackHandler(onBack = onBack)
    val lesson = PersonaCatalog.lessons.firstOrNull { it.id == lessonId } ?: PersonaCatalog.lessons.first()

    var showHindi by remember { mutableStateOf(true) }
    var learnerAnswer by remember { mutableStateOf("") }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var quizSubmitted by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = lesson.title,
            subtitle = "${lesson.level.label} • ${lesson.skillTag}",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showHindi = !showHindi }) {
                    Icon(
                        Icons.Outlined.Translate,
                        contentDescription = "Toggle Hindi explanation",
                        tint = if (showHindi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Explanation + Hindi
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. Concept Explanation", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            IconButton(onClick = { voiceEngine.speak(lesson.explanation, accent, speed) }) {
                                Icon(Icons.Outlined.VolumeUp, contentDescription = "Listen to explanation", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium)
                        if (showHindi) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "हिंदी में: ${lesson.hindiExplanation}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Examples
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Clear Examples", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        lesson.examples.forEach { (phrase, note) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(phrase, style = MaterialTheme.typography.titleSmall)
                                    Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { voiceEngine.speak(phrase, accent, speed) }) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Listen to example", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Common Mistake & Correction
            item {
                PersonaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("3. Common Mistake Spotlight", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                        Text("Avoid: \"${lesson.commonMistake}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        Text("Why & Better: ${lesson.correctionExplanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // 4. Interactive Practice + Gemini AI Correction
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("4. Your Practice & AI Correction", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(lesson.practicePrompt, style = MaterialTheme.typography.bodyMedium)
                        Text("Example guide: \"${lesson.sampleAnswer}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = learnerAnswer,
                            onValueChange = { learnerAnswer = it },
                            label = { Text("Write your answer here") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("lesson_practice_input")
                        )
                        Button(
                            onClick = { onAskAiFeedback(lesson, learnerAnswer) },
                            enabled = learnerAnswer.isNotBlank() && feedbackState !is UiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("lesson_ai_check_button")
                        ) {
                            if (feedbackState is UiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("Checking with AI Tutor...")
                            } else {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Check & Correct My Answer")
                            }
                        }

                        when (feedbackState) {
                            is UiState.Success -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        feedbackState.data,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    feedbackState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // 5. Revision Quiz & Completion
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("5. Revision Exercise & Complete", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(lesson.revisionQuestion, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)

                        lesson.revisionOptions.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrect = quizSubmitted && idx == lesson.correctOptionIndex
                            val isWrong = quizSubmitted && isSelected && idx != lesson.correctOptionIndex
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    isWrong -> MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { if (!quizSubmitted) selectedOption = idx }
                            ) {
                                Text(
                                    opt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    quizSubmitted = true
                                    val correct = selectedOption == lesson.correctOptionIndex
                                    val fb = (feedbackState as? UiState.Success)?.data
                                    onCompleteLesson(lesson, correct, fb?.take(400))
                                },
                                enabled = selectedOption != null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("complete_lesson_button")
                            ) {
                                Text(if (quizSubmitted) "Completed & Saved" else "Complete Lesson")
                            }
                            if (quizSubmitted) {
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Next")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
