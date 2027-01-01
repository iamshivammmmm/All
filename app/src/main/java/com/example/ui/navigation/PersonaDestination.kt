package com.example.ui.navigation

import com.example.data.model.AcademyType
import com.example.data.model.EnglishLevel
import com.example.data.model.SocialSkillCategory

sealed interface PersonaScreen {
    // Primary top-level destinations
    data object Home : PersonaScreen
    data object Academies : PersonaScreen
    data object VoiceStudio : PersonaScreen
    data object Tutors : PersonaScreen
    data object Progress : PersonaScreen

    // Secondary destinations (with BackHandler)
    data class TutorProfile(val tutorId: String) : PersonaScreen
    data class LiveConversation(val tutorId: String, val scenarioTitle: String) : PersonaScreen
    data class AcademyDetail(val academy: AcademyType, val initialLevel: EnglishLevel = EnglishLevel.BEGINNER) : PersonaScreen
    data class LessonDetail(val lessonId: String) : PersonaScreen
    data object AccentComparison : PersonaScreen
    data object PronunciationPractice : PersonaScreen
    data object Assessment : PersonaScreen
    data object DailyPlanner : PersonaScreen
    data object LearningAssistant : PersonaScreen
    data object Settings : PersonaScreen
    data object Profile : PersonaScreen
    data object HelpSupport : PersonaScreen

    // Anna — Relationship & Social Skills Academy
    data object LoveGuruHub : PersonaScreen
    data class SocialSkillsCategory(val category: SocialSkillCategory = SocialSkillCategory.ALL) : PersonaScreen
    data class SocialSimulator(val scenarioId: String) : PersonaScreen
    data object LoveGuruProgress : PersonaScreen

    // Plans, Audio Self-Test & Developer Diagnostics
    data object Subscription : PersonaScreen
    data object VoiceTests : PersonaScreen
    data object AudioDiagnostics : PersonaScreen
}
