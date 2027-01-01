package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

enum class AccentOption(
    val key: String,
    val label: String,
    val shortLabel: String,
    val locale: Locale,
    val languageTag: String,
    val regionNote: String
) {
    INDIAN("INDIAN", "Indian English", "IN", Locale("en", "IN"), "en-IN", "Clear syllable-timed rhythm, widely understood across South Asia & global teams."),
    BRITISH("BRITISH", "British English", "UK", Locale.UK, "en-GB", "Non-rhotic 'r', crisp 't' articulation, RP-inspired intonation curves."),
    AMERICAN("AMERICAN", "American English", "US", Locale.US, "en-US", "Rhotic 'r', flapped medial 't' (water -> wah-der), relaxed open vowels."),
    AUSTRALIAN("AUSTRALIAN", "Australian English", "AU", Locale("en", "AU"), "en-AU", "Upward inflection patterns, shifted diphthongs, smooth linked speech."),
    NEUTRAL("NEUTRAL", "Neutral International", "INT", Locale("en", "IE"), "en", "Balanced global clarity with minimal regional idiom or heavy vowel shift.");

    companion object {
        fun fromKey(raw: String?): AccentOption =
            entries.firstOrNull { it.key == raw } ?: INDIAN
    }
}

enum class SpeechSpeed(val key: String, val label: String, val ttsRate: Float) {
    SLOW("SLOW", "Slow (0.72x)", 0.72f),
    NORMAL("NORMAL", "Normal (0.95x)", 0.95f),
    FAST("FAST", "Fast (1.22x)", 1.22f);

    companion object {
        fun fromKey(raw: String?): SpeechSpeed =
            entries.firstOrNull { it.key == raw } ?: NORMAL
    }
}

enum class HindiSupportLevel(val key: String, val label: String, val description: String) {
    HIGH("HIGH", "Hindi + English", "Detailed Hindi explanations with simple Indian English examples."),
    BALANCED("BALANCED", "Balanced Bilingual", "Mostly English with Hindi hints for tricky words or grammar."),
    ENGLISH_ONLY("ENGLISH_ONLY", "English Only", "Full immersion mode for confident intermediate & advanced learners.");

    companion object {
        fun fromKey(raw: String?): HindiSupportLevel =
            entries.firstOrNull { it.key == raw } ?: HIGH
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("SYSTEM", "System"),
    LIGHT("LIGHT", "Light"),
    DARK("DARK", "Dark");

    companion object {
        fun fromKey(raw: String?): ThemeMode =
            entries.firstOrNull { it.key == raw } ?: DARK
    }
}

enum class EnglishLevel(val key: String, val label: String, val subtitle: String) {
    BEGINNER("BEGINNER", "Beginner", "Sounds, core words, simple sentences"),
    INTERMEDIATE("INTERMEDIATE", "Intermediate", "Tenses, fluency, paragraphs, listening"),
    ADVANCED("ADVANCED", "Advanced", "Public speaking, debates, executive English");

    companion object {
        fun fromKey(raw: String?): EnglishLevel =
            entries.firstOrNull { it.key == raw } ?: BEGINNER
    }
}

enum class AcademyType(val key: String, val label: String) {
    ENGLISH("ENGLISH", "English Academy"),
    COMMUNICATION("COMMUNICATION", "Communication"),
    PERSONAL_DEV("PERSONAL_DEV", "Personal Growth"),
    BUSINESS("BUSINESS", "Business Skills"),
    RELATIONSHIPS("RELATIONSHIPS", "Relationship & Social"),
    VOICE_STUDIO("VOICE_STUDIO", "Voice Studio");

    companion object {
        fun fromKey(raw: String?): AcademyType =
            entries.firstOrNull { it.key == raw } ?: ENGLISH
    }
}

enum class PracticeCategory(val key: String, val label: String) {
    SPEAKING("SPEAKING", "Speaking"),
    PRONUNCIATION("PRONUNCIATION", "Pronunciation"),
    GRAMMAR("GRAMMAR", "Grammar"),
    VOCABULARY("VOCABULARY", "Vocabulary"),
    READING("READING", "Reading"),
    WRITING("WRITING", "Writing"),
    LISTENING("LISTENING", "Listening"),
    COMMUNICATION("COMMUNICATION", "Communication"),
    PRESENTATION("PRESENTATION", "Presentation"),
    ACCENT("ACCENT", "Accent Studio");

    companion object {
        fun fromKey(raw: String?): PracticeCategory =
            entries.firstOrNull { it.key == raw } ?: SPEAKING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "Learner",
    val email: String? = null,
    val preferredTutorId: String = "sarah",
    val selectedAccent: String = "INDIAN",
    val speechSpeed: String = "NORMAL",
    val hindiSupportLevel: String = "HIGH",
    val themeMode: String = "DARK",
    val englishLevel: String = "BEGINNER",
    val dailyGoalMinutes: Long = 20L,
    val streakDays: Long = 1L,
    val totalMinutesPracticed: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonProgress(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val lessonId: String = "",
    val academy: String = "ENGLISH",
    val level: String = "BEGINNER",
    val title: String = "",
    val completed: Boolean = false,
    val score: Long = 0L,
    val attempts: Long = 1L,
    val lastFeedback: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PracticeEntry(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val category: String = "SPEAKING",
    val title: String = "",
    val accentUsed: String? = null,
    val tutorId: String? = null,
    val summary: String = "",
    val score: Long = 0L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ConversationSummary(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val tutorId: String = "sarah",
    val scenario: String = "",
    val messageCount: Long = 0L,
    val correctionsCount: Long = 0L,
    val summary: String = "",
    val languageMode: String = "HIGH",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SkillAssessment(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val overallLevel: String = "BEGINNER",
    val grammarScore: Long = 0L,
    val vocabularyScore: Long = 0L,
    val readingScore: Long = 0L,
    val writingScore: Long = 0L,
    val listeningScore: Long = 0L,
    val pronunciationScore: Long = 0L,
    val speakingScore: Long = 0L,
    val conversationScore: Long = 0L,
    val communicationScore: Long = 0L,
    val presentationScore: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyTask(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val title: String = "",
    val academy: String = "ENGLISH",
    val targetMinutes: Long = 15L,
    val completed: Boolean = false,
    val scheduledDate: String = "2026-12-30",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
