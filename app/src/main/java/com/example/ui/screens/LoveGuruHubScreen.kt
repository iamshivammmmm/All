package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AcademyType
import com.example.data.model.AccentOption
import com.example.data.model.ConversationSummary
import com.example.data.model.LessonProgress
import com.example.data.model.LoveGuruContent
import com.example.data.model.PracticeEntry
import com.example.data.model.SocialSkillCategory
import com.example.data.model.SpeechSpeed
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.TutorPortraitAvatar
import com.example.ui.navigation.PersonaScreen
import com.example.ui.theme.LoveGuruAccent
import com.example.voice.VoiceEngine

@Composable
fun LoveGuruEducationalBanner(
    text: String = "Educational AI coach only — Anna and simulated peers are fictional characters, not real girlfriends or romantic partners.",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = LoveGuruAccent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, LoveGuruAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = "Educational simulation notice",
                tint = LoveGuruAccent,
                modifier = Modifier.size(18.dp).padding(top = 1.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun LoveGuruHubScreen(
    lessonProgress: List<LessonProgress>,
    conversations: List<ConversationSummary>,
    accent: AccentOption,
    speed: SpeechSpeed,
    voiceEngine: VoiceEngine,
    onBack: () -> Unit,
    onNavigate: (PersonaScreen) -> Unit
) {
    BackHandler(onBack = onBack)
    val tutor = LoveGuruContent.tutor
    val allLessons = LoveGuruContent.lessons
    val completedSet = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val completedCount = allLessons.count { it.id in completedSet }
    val progressFraction = if (allLessons.isEmpty()) 0f else completedCount.toFloat() / allLessons.size.toFloat()
    val loveguruSessions = conversations.count { it.tutorId == "loveguru" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = "Relationship & Social Skills",
            subtitle = "Academy with Anna",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { onNavigate(PersonaScreen.LoveGuruProgress) },
                    modifier = Modifier.testTag("loveguru_progress_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BarChart,
                        contentDescription = "View Anna progress",
                        tint = LoveGuruAccent
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LoveGuruAccent.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        LoveGuruAccent.copy(alpha = 0.18f),
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TutorPortraitAvatar(
                                    portraitRes = tutor.portraitRes,
                                    tutorId = tutor.id,
                                    contentDescription = "Anna portrait",
                                    size = 64.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "ANNA • AI COACH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LoveGuruAccent
                                    )
                                    Text(
                                        text = "Respectful Social Confidence",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$completedCount / ${allLessons.size} lessons • $loveguruSessions practice sessions",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progressFraction.coerceIn(0.02f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = LoveGuruAccent,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        onNavigate(
                                            PersonaScreen.LiveConversation(
                                                tutor.id,
                                                tutor.defaultScenario
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = LoveGuruAccent),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("loveguru_ask_coach_button")
                                ) {
                                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Face-to-Face Talk")
                                }
                                OutlinedButton(
                                    onClick = {
                                        voiceEngine.speakTutorVoice(
                                            text = tutor.sampleGreeting,
                                            voiceName = tutor.geminiVoiceName,
                                            stylePrompt = tutor.voiceStylePrompt,
                                            accent = accent,
                                            speed = speed
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(48.dp).testTag("loveguru_hear_intro_button")
                                ) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Hear Anna voice", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Voice")
                                }
                            }
                        }
                    }
                }
            }

            item { LoveGuruEducationalBanner() }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Skill Tracks",
                        actionLabel = "All 15 lessons",
                        onAction = { onNavigate(PersonaScreen.SocialSkillsCategory(SocialSkillCategory.ALL)) }
                    )
                    SkillCategoryCard(
                        icon = Icons.Outlined.Diversity3,
                        title = "Friendship Skills",
                        subtitle = "Natural openers, interesting questions, active listening & lasting trust",
                        countLabel = "${allLessons.count { it.skillTag == "Friendship Skills" }} lessons",
                        onClick = { onNavigate(PersonaScreen.SocialSkillsCategory(SocialSkillCategory.FRIENDSHIP)) },
                        testTag = "loveguru_track_friendship"
                    )
                    SkillCategoryCard(
                        icon = Icons.Outlined.SelfImprovement,
                        title = "Confidence Training",
                        subtitle = "Respectful self-expression, easy introductions & calm social presence",
                        countLabel = "${allLessons.count { it.skillTag == "Confidence Training" }} lessons",
                        onClick = { onNavigate(PersonaScreen.SocialSkillsCategory(SocialSkillCategory.CONFIDENCE)) },
                        testTag = "loveguru_track_confidence"
                    )
                    SkillCategoryCard(
                        icon = Icons.Outlined.Shield,
                        title = "Boundaries & Consent",
                        subtitle = "Approaching safely, reading cues, honesty & graceful rejection",
                        countLabel = "${allLessons.count { it.skillTag == "Boundaries & Consent" }} lessons",
                        onClick = { onNavigate(PersonaScreen.SocialSkillsCategory(SocialSkillCategory.BOUNDARIES)) },
                        testTag = "loveguru_track_boundaries"
                    )
                }
            }

            item {
                SectionHeader(
                    title = "Conversation Practice Simulator",
                    actionLabel = "Progress",
                    onAction = { onNavigate(PersonaScreen.LoveGuruProgress) }
                )
            }

            items(LoveGuruContent.simulatorScenarios, key = { it.id }) { scenario ->
                PersonaCard(
                    onClick = { onNavigate(PersonaScreen.SocialSimulator(scenario.id)) },
                    modifier = Modifier.fillMaxWidth().testTag("social_sim_card_${scenario.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LoveGuruAccent.copy(alpha = 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Forum, contentDescription = null, tint = LoveGuruAccent, modifier = Modifier.size(22.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(scenario.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "${scenario.peerName} • ${scenario.peerContext}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LoveGuruAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = scenario.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = "Start practice", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate(PersonaScreen.TutorProfile("loveguru")) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Anna Profile")
                    }
                    OutlinedButton(
                        onClick = { onNavigate(PersonaScreen.SocialSkillsCategory(SocialSkillCategory.ALL)) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("15 Lessons")
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillCategoryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    countLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    PersonaCard(onClick = onClick, modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LoveGuruAccent.copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = LoveGuruAccent, modifier = Modifier.size(22.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(countLabel, style = MaterialTheme.typography.labelSmall, color = LoveGuruAccent)
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SocialSkillsCategoryScreen(
    initialCategory: SocialSkillCategory,
    lessonProgress: List<LessonProgress>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val progressByLesson = remember(lessonProgress) { lessonProgress.associateBy { it.lessonId } }

    val filteredLessons = remember(selectedCategory) {
        when (selectedCategory) {
            SocialSkillCategory.ALL -> LoveGuruContent.lessons
            SocialSkillCategory.FRIENDSHIP -> LoveGuruContent.lessons.filter { it.skillTag == "Friendship Skills" }
            SocialSkillCategory.CONFIDENCE -> LoveGuruContent.lessons.filter { it.skillTag == "Confidence Training" }
            SocialSkillCategory.BOUNDARIES -> LoveGuruContent.lessons.filter { it.skillTag == "Boundaries & Consent" }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = selectedCategory.label,
            subtitle = selectedCategory.subtitle,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SocialSkillCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    text = when (cat) {
                                        SocialSkillCategory.ALL -> "All"
                                        SocialSkillCategory.FRIENDSHIP -> "Friends"
                                        SocialSkillCategory.CONFIDENCE -> "Confidence"
                                        SocialSkillCategory.BOUNDARIES -> "Boundaries"
                                    },
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            items(filteredLessons, key = { it.id }) { lesson ->
                val done = progressByLesson[lesson.id]
                PersonaCard(
                    onClick = { onOpenLesson(lesson.id) },
                    modifier = Modifier.fillMaxWidth().testTag("loveguru_lesson_${lesson.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (done?.completed == true) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                                    else LoveGuruAccent.copy(alpha = 0.14f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (done?.completed == true) Icons.Outlined.CheckCircle else Icons.Outlined.HealthAndSafety,
                                contentDescription = if (done?.completed == true) "Completed" else "Lesson",
                                tint = if (done?.completed == true) MaterialTheme.colorScheme.tertiary else LoveGuruAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "${lesson.skillTag} • ${lesson.level.label} • ${lesson.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (done?.completed == true) {
                                Text(
                                    text = "Completed • Score ${done.score}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun LoveGuruProgressScreen(
    lessonProgress: List<LessonProgress>,
    conversations: List<ConversationSummary>,
    practiceHistory: List<PracticeEntry>,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val relLessons = lessonProgress.filter { it.academy == AcademyType.RELATIONSHIPS.key }
    val completedLessons = relLessons.filter { it.completed }
    val loveGuruConvos = conversations.filter { it.tutorId == "loveguru" }
    val loveGuruPractice = practiceHistory.filter { it.tutorId == "loveguru" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = "Anna Learning Progress",
            subtitle = "Real lessons, feedback & practice summaries",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LoveGuruStatCard("Lessons Done", "${completedLessons.size}/${LoveGuruContent.lessons.size}", Modifier.weight(1f))
                    LoveGuruStatCard("Simulations", "${loveGuruConvos.size}", Modifier.weight(1f))
                    LoveGuruStatCard("Exercises", "${loveGuruPractice.size}", Modifier.weight(1f))
                }
            }

            item {
                LoveGuruEducationalBanner(
                    text = "Only genuine completed lessons and AI-generated feedback saved to your account appear below."
                )
            }

            item {
                Text("Completed Lessons", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            if (completedLessons.isEmpty()) {
                item {
                    PersonaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No Relationship & Social Skills lessons completed yet. Start Lesson 1 to track real progress here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(completedLessons, key = { it.lessonId }) { prog ->
                    PersonaCard(onClick = { onOpenLesson(prog.lessonId) }, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(prog.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text("${prog.score}%", style = MaterialTheme.typography.labelLarge, color = LoveGuruAccent)
                            }
                            prog.lastFeedback?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text("Saved Practice Feedback & Summaries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            if (loveGuruConvos.isEmpty()) {
                item {
                    PersonaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Complete a Conversation Practice Simulator session and request Anna's feedback to save summaries here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(loveGuruConvos, key = { it.docId }) { convo ->
                    PersonaCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(convo.scenario, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text("${convo.messageCount} msgs", style = MaterialTheme.typography.labelSmall, color = LoveGuruAccent)
                            }
                            Text(convo.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoveGuruStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    PersonaCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = LoveGuruAccent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
