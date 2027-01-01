package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.DailyTask
import com.example.data.model.EnglishLevel
import com.example.data.model.LessonProgress
import com.example.data.model.PersonaCatalog
import com.example.data.model.PracticeEntry
import com.example.data.model.UserProfile
import com.example.ui.components.PersonaBrandLogo
import com.example.ui.components.PersonaCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TutorPortraitAvatar
import com.example.ui.components.tutorAccentColor
import com.example.ui.navigation.PersonaScreen
import com.example.ui.theme.LoveGuruAccent

@Composable
fun HomeScreen(
    profile: UserProfile?,
    lessonProgress: List<LessonProgress>,
    practiceHistory: List<PracticeEntry>,
    dailyTasks: List<DailyTask>,
    onNavigate: (PersonaScreen) -> Unit,
    onToggleTask: (DailyTask) -> Unit
) {
    val activeTutor = PersonaCatalog.tutorById(profile?.preferredTutorId ?: "sarah")
    val level = EnglishLevel.fromKey(profile?.englishLevel)
    val completedIds = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val nextLesson = PersonaCatalog.lessons.firstOrNull { it.id !in completedIds && it.level == level }
        ?: PersonaCatalog.lessons.firstOrNull { it.id !in completedIds }
        ?: PersonaCatalog.lessons.first()

    val completedCount = completedIds.size
    val totalLessons = PersonaCatalog.lessons.size
    val overallProgress = if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons.toFloat()
    val firstName = profile?.displayName?.substringBefore(" ") ?: "Learner"
    val todayTasks = dailyTasks.take(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PersonaBrandLogo(size = 40.dp)
                    Column {
                        Text(
                            text = "Welcome back, $firstName",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${level.label} Track • ${profile?.selectedAccent ?: "INDIAN"} English",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = { onNavigate(PersonaScreen.Profile) },
                        modifier = Modifier.testTag("home_profile_button")
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = "User profile")
                    }
                    IconButton(
                        onClick = { onNavigate(PersonaScreen.Settings) },
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        // Hero Continue Card & Live Tutor CTA
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TutorPortraitAvatar(
                                portraitRes = activeTutor.portraitRes,
                                tutorId = activeTutor.id,
                                contentDescription = "${activeTutor.name} portrait",
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LIVE AI CONVERSATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Practice with ${activeTutor.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = activeTutor.roleTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onNavigate(
                                        PersonaScreen.LiveConversation(
                                            activeTutor.id,
                                            activeTutor.defaultScenario
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("start_ai_conversation_button")
                            ) {
                                Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Start Speaking")
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onNavigate(PersonaScreen.AccentComparison) }
                                    .testTag("home_accent_compare_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.GraphicEq,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "5 Accents",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Streak & Progress Snapshot Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.LocalFireDepartment,
                    value = "${profile?.streakDays ?: 1}d",
                    label = "Streak",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.Schedule,
                    value = "${profile?.totalMinutesPracticed ?: 0}m",
                    label = "Practiced",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.CheckCircle,
                    value = "$completedCount/$totalLessons",
                    label = "Lessons",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Continue Learning Card
        item {
            PersonaCard(
                onClick = { onNavigate(PersonaScreen.LessonDetail(nextLesson.id)) },
                modifier = Modifier.fillMaxWidth().testTag("continue_lesson_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CONTINUE LEARNING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${(overallProgress * 100).toInt()}% academy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = nextLesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${nextLesson.level.label} • ${nextLesson.skillTag} • ${nextLesson.durationMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { overallProgress.coerceIn(0.03f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                }
            }
        }

        // Quick Actions Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolCard(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "AI Assistant",
                        subtitle = "Smart study plan",
                        onClick = { onNavigate(PersonaScreen.LearningAssistant) },
                        modifier = Modifier.weight(1f).testTag("home_assistant_card")
                    )
                    QuickToolCard(
                        icon = Icons.Outlined.Quiz,
                        title = "Assessment",
                        subtitle = "10-skill check",
                        onClick = { onNavigate(PersonaScreen.Assessment) },
                        modifier = Modifier.weight(1f).testTag("home_assessment_card")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolCard(
                        icon = Icons.Outlined.Mic,
                        title = "Mic & Speaker",
                        subtitle = "Audio self-test",
                        onClick = { onNavigate(PersonaScreen.VoiceTests) },
                        modifier = Modifier.weight(1f).testTag("home_voice_test_card")
                    )
                    QuickToolCard(
                        icon = Icons.Outlined.GraphicEq,
                        title = "Free Plan",
                        subtitle = "Compare plans",
                        onClick = { onNavigate(PersonaScreen.Subscription) },
                        modifier = Modifier.weight(1f).testTag("home_plans_card")
                    )
                }
            }
        }

        // Today's Learning Plan
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Today's Learning Plan",
                    actionLabel = "Full planner",
                    onAction = { onNavigate(PersonaScreen.DailyPlanner) }
                )
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    if (todayTasks.isEmpty()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "No tasks scheduled yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Tap 'Full planner' to add today's goal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            todayTasks.forEach { task ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleTask(task) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (task.completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = if (task.completed) "Completed" else "Mark complete",
                                        tint = if (task.completed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${AcademyType.fromKey(task.academy).label} • ${task.targetMinutes} min",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Five Specialist AI Tutors
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Your AI Tutors",
                    actionLabel = "View all",
                    onAction = { onNavigate(PersonaScreen.Tutors) }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(PersonaCatalog.tutors, key = { it.id }) { tutor ->
                        val accent = tutorAccentColor(tutor.id)
                        PersonaCard(
                            onClick = { onNavigate(PersonaScreen.TutorProfile(tutor.id)) },
                            modifier = Modifier.width(156.dp).testTag("home_tutor_${tutor.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                TutorPortraitAvatar(
                                    portraitRes = tutor.portraitRes,
                                    tutorId = tutor.id,
                                    contentDescription = tutor.name,
                                    size = 64.dp
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = tutor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = tutor.roleTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Academies Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Learning Academies",
                    actionLabel = "Explore",
                    onAction = { onNavigate(PersonaScreen.Academies) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AcademyMiniCard(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = "English",
                        subtitle = "3 proficiency tiers",
                        onClick = { onNavigate(PersonaScreen.AcademyDetail(AcademyType.ENGLISH, level)) },
                        modifier = Modifier.weight(1f)
                    )
                    AcademyMiniCard(
                        icon = Icons.Outlined.Forum,
                        title = "Communication",
                        subtitle = "Social & empathy",
                        onClick = { onNavigate(PersonaScreen.AcademyDetail(AcademyType.COMMUNICATION)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AcademyMiniCard(
                        icon = Icons.Outlined.Psychology,
                        title = "Personal Growth",
                        subtitle = "Confidence & EQ",
                        onClick = { onNavigate(PersonaScreen.AcademyDetail(AcademyType.PERSONAL_DEV)) },
                        modifier = Modifier.weight(1f)
                    )
                    AcademyMiniCard(
                        icon = Icons.Outlined.BusinessCenter,
                        title = "Business Skills",
                        subtitle = "Career & sales",
                        onClick = { onNavigate(PersonaScreen.AcademyDetail(AcademyType.BUSINESS)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                PersonaCard(
                    onClick = { onNavigate(PersonaScreen.LoveGuruHub) },
                    containerColor = LoveGuruAccent.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth().testTag("home_loveguru_academy_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Diversity3,
                            contentDescription = null,
                            tint = LoveGuruAccent,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Relationship & Social Skills",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "15 lessons, friendships, boundaries & face-to-face simulator with Anna",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Recent Activity
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Recent Activity",
                    actionLabel = "Progress",
                    onAction = { onNavigate(PersonaScreen.Progress) }
                )
                if (practiceHistory.isEmpty()) {
                    PersonaCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Complete a lesson, accent drill, or AI conversation to see your real learning history here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        practiceHistory.take(3).forEach { entry ->
                            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${entry.score}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = entry.summary,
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
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    PersonaCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PersonaCard(onClick = onClick, modifier = modifier) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun AcademyMiniCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PersonaCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
