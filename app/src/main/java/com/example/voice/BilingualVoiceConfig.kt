package com.example.voice

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccentOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.voicePrefsDataStore by preferencesDataStore(name = "persona_voice_prefs")

enum class VoiceLanguageMode(
    val key: String,
    val label: String,
    val shortLabel: String,
    val description: String
) {
    AUTO(
        key = "AUTO",
        label = "Auto Detect",
        shortLabel = "Auto",
        description = "Naturally mirrors Hindi, English, or Hinglish based on what you say."
    ),
    HINGLISH(
        key = "HINGLISH",
        label = "Natural Hinglish",
        shortLabel = "Hinglish",
        description = "Warm Indian conversational mix of Hindi and English without stiff translation."
    ),
    HINDI_ONLY(
        key = "HINDI_ONLY",
        label = "Hindi Only",
        shortLabel = "हिन्दी",
        description = "Clear, fluent spoken Hindi (Devanagari) with authentic hi-IN pronunciation."
    ),
    ENGLISH_ONLY(
        key = "ENGLISH_ONLY",
        label = "English Only",
        shortLabel = "English",
        description = "Full English immersion in your chosen accent (Indian English default)."
    );

    companion object {
        fun fromKey(raw: String?): VoiceLanguageMode =
            entries.firstOrNull { it.key == raw } ?: HINGLISH
    }
}

data class NeuralVoiceProfile(
    val voiceName: String,
    val displayName: String,
    val tone: String,
    val bestFor: String
)

object BilingualVoiceCatalog {
    const val PER_TUTOR_VOICE_MODE = "PER_TUTOR"
    const val DEFAULT_VOICE_NAME = "Kore"

    val tutorVoiceAssignments: List<Pair<String, String>> = listOf(
        "Sarah" to "Kore",
        "Alexia" to "Aoede",
        "Maya" to "Vindemiatrix",
        "Emma" to "Erinome",
        "Anna" to "Sulafat"
    )

    val tutorVoiceSummary: String
        get() = tutorVoiceAssignments.joinToString(" • ") { (name, voice) -> "$name: $voice" }

    // Exact test sentences required for bilingual voice evaluation
    const val SAMPLE_HINDI =
        "नमस्ते! आज हम आपकी अंग्रेज़ी बोलने की प्रैक्टिस करेंगे। आप आराम से बोलिए, मैं आपकी मदद करूँगी।"
    const val SAMPLE_ENGLISH =
        "Hello! Welcome to your English speaking practice. Let's improve your communication skills together."
    const val SAMPLE_HINGLISH =
        "Bilkul! Aaj hum English speaking practice karenge. Mistakes se ghabrana nahi, practice se confidence improve hota hai."

    /**
     * Verified prebuilt female studio voices supported by Gemini 3.1 Flash TTS (`gemini-3.1-flash-tts-preview`).
     * All voices support multilingual hi-IN and en-IN prosody guided by BCP-47 languageCode and natural-language style.
     */
    val femaleVoices: List<NeuralVoiceProfile> = listOf(
        NeuralVoiceProfile(
            voiceName = "Kore",
            displayName = "Kore (Default)",
            tone = "Warm, clear & firm",
            bestFor = "Balanced Hindi & Indian English teaching"
        ),
        NeuralVoiceProfile(
            voiceName = "Aoede",
            displayName = "Aoede",
            tone = "Bright, expressive & breezy",
            bestFor = "Friendly Hinglish & daily conversation"
        ),
        NeuralVoiceProfile(
            voiceName = "Callirrhoe",
            displayName = "Callirrhoe",
            tone = "Relaxed, easy-going & gentle",
            bestFor = "Calm speaking drills & beginner Hindi"
        ),
        NeuralVoiceProfile(
            voiceName = "Sulafat",
            displayName = "Sulafat",
            tone = "Warm, empathetic & approachable",
            bestFor = "Social coaching & supportive feedback"
        ),
        NeuralVoiceProfile(
            voiceName = "Vindemiatrix",
            displayName = "Vindemiatrix",
            tone = "Calm, steady & soothing",
            bestFor = "Slow pronunciation & confidence practice (Maya)"
        ),
        NeuralVoiceProfile(
            voiceName = "Erinome",
            displayName = "Erinome",
            tone = "Poised, crisp & articulate",
            bestFor = "Business English, interviews & presentations (Emma)"
        ),
        NeuralVoiceProfile(
            voiceName = "Leda",
            displayName = "Leda",
            tone = "Youthful, energetic & crisp",
            bestFor = "Lively role-play & fast fluency"
        )
    )

    private val devanagariRegex = Regex("[\\u0900-\\u097F]")

    // High-signal Romanized Hindi words to reliably identify Hinglish vs pure English
    private val hinglishMarkers = setOf(
        "aaj", "aap", "aapka", "aapki", "aapke", "ab", "abhi", "accha", "achha", "agar",
        "bahut", "baat", "bata", "batao", "bilkul", "bhi", "bolo", "bolna", "bolne",
        "chalo", "chahiye", "dheere", "ek", "ghabrana", "hai", "hain", "ham", "hum",
        "hoga", "hota", "hoti", "hoon", "hu", "isme", "kaise", "karenge", "karna", "karo",
        "karungi", "karunga", "kya", "kyun", "lekin", "madad", "main", "mein", "mera",
        "meri", "mujhe", "nahi", "namaste", "pehle", "phir", "raha", "rahi", "samajh",
        "seekhna", "seekhni", "seekhenge", "shuru", "sun", "suno", "theek", "thik",
        "thoda", "toh", "tum", "tumhari", "tumhara", "yeh", "ye", "zaroor", "zaruri"
    )

    enum class DetectedUtteranceScript { HINDI, HINGLISH, ENGLISH }

    fun detectScript(text: String): DetectedUtteranceScript {
        if (devanagariRegex.containsMatchIn(text)) {
            val latinWords = Regex("[A-Za-z]{2,}").findAll(text).count()
            val devanagariChars = devanagariRegex.findAll(text).count()
            return if (latinWords >= 4 && devanagariChars < latinWords * 4) {
                DetectedUtteranceScript.HINGLISH
            } else {
                DetectedUtteranceScript.HINDI
            }
        }
        val words = text.lowercase()
            .split(Regex("[^a-z]+"))
            .filter { it.length >= 2 }
        val markerHits = words.count { it in hinglishMarkers }
        return if (markerHits >= 2 || (words.size in 1..4 && markerHits >= 1)) {
            DetectedUtteranceScript.HINGLISH
        } else {
            DetectedUtteranceScript.ENGLISH
        }
    }

    /**
     * Resolves the optimal BCP-47 language code for BOTH Gemini Neural TTS and Android local TTS fallback.
     * Feeding Devanagari or Hinglish with an en-US/en-GB tag causes unnatural or broken Hindi pronunciation.
     */
    fun resolveTtsLanguageCode(
        text: String,
        preferredAccent: AccentOption,
        languageMode: VoiceLanguageMode
    ): Pair<String, DetectedUtteranceScript> {
        val detected = detectScript(text)
        return when (languageMode) {
            VoiceLanguageMode.HINDI_ONLY -> "hi-IN" to DetectedUtteranceScript.HINDI
            VoiceLanguageMode.ENGLISH_ONLY -> {
                if (detected == DetectedUtteranceScript.HINDI) {
                    "hi-IN" to DetectedUtteranceScript.HINDI
                } else {
                    preferredAccent.languageTag to DetectedUtteranceScript.ENGLISH
                }
            }
            VoiceLanguageMode.HINGLISH, VoiceLanguageMode.AUTO -> when (detected) {
                DetectedUtteranceScript.HINDI -> "hi-IN" to DetectedUtteranceScript.HINDI
                DetectedUtteranceScript.HINGLISH -> "hi-IN" to DetectedUtteranceScript.HINGLISH
                DetectedUtteranceScript.ENGLISH -> preferredAccent.languageTag to DetectedUtteranceScript.ENGLISH
            }
        }
    }

    /**
     * Extracts 3–6 helpful practice words from a tutor sentence so learners can tap any difficult word
     * and hear it pronounced slowly and separately.
     */
    fun extractDifficultWords(text: String): List<String> {
        val cleaned = text.replace(Regex("[*_`#\"'“”‘’()\\[\\]{}:;,.!?।]+"), " ")
        val stopWords = setOf(
            "the", "and", "for", "that", "this", "with", "you", "your", "are", "was", "were",
            "have", "has", "had", "will", "would", "can", "could", "should", "from", "into",
            "about", "very", "just", "also", "then", "than", "when", "what", "which", "who",
            "how", "why", "here", "there", "they", "them", "their", "our", "out", "now", "one",
            "two", "all", "but", "not", "yes", "let", "lets", "hey", "hello", "good", "great",
            "aaj", "hum", "hai", "hain", "nahi", "kya", "main", "aap", "tum", "bhi", "toh",
            "mein", "mera", "meri", "yeh", "aur", "par", "se", "ki", "ka", "ke", "ko", "ek",
            "है", "हैं", "मैं", "आप", "हम", "की", "के", "का", "को", "में", "से", "और", "भी", "एक", "आज"
        )
        return cleaned.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { w ->
                val lower = w.lowercase()
                (w.length >= 6 && lower !in stopWords) ||
                    (devanagariRegex.containsMatchIn(w) && w.length >= 4 && w !in stopWords)
            }
            .distinctBy { it.lowercase() }
            .take(6)
    }
}

class VoicePreferencesStore(private val context: Context) {
    private object Keys {
        val VOICE_LANGUAGE_MODE = stringPreferencesKey("voice_language_mode")
        val PREFERRED_NEURAL_VOICE = stringPreferencesKey("preferred_neural_voice")
    }

    val voiceLanguageModeFlow: Flow<VoiceLanguageMode> =
        context.voicePrefsDataStore.data.map { prefs ->
            VoiceLanguageMode.fromKey(prefs[Keys.VOICE_LANGUAGE_MODE])
        }

    val preferredNeuralVoiceFlow: Flow<String> =
        context.voicePrefsDataStore.data.map { prefs ->
            val saved = prefs[Keys.PREFERRED_NEURAL_VOICE]
            when {
                saved == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE -> BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE
                BilingualVoiceCatalog.femaleVoices.any { it.voiceName == saved } -> saved!!
                else -> BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE
            }
        }

    suspend fun setVoiceLanguageMode(mode: VoiceLanguageMode) {
        context.voicePrefsDataStore.edit { prefs ->
            prefs[Keys.VOICE_LANGUAGE_MODE] = mode.key
        }
    }

    suspend fun setPreferredNeuralVoice(voiceName: String) {
        context.voicePrefsDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_NEURAL_VOICE] = voiceName
        }
    }
}
