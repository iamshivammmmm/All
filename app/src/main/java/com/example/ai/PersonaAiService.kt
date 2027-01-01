package com.example.ai

import android.util.Log
import com.example.data.model.AccentOption
import com.example.data.model.AiTutor
import com.example.data.model.EnglishLevel
import com.example.data.model.HindiSupportLevel
import com.example.data.model.SocialSimScenario
import com.example.data.model.SpeechSpeed
import com.example.voice.BilingualVoiceCatalog
import com.example.voice.VoiceLanguageMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "PersonaAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class ChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class SynthesizedSpeech(
    val audioBytes: ByteArray,
    val sampleRate: Int,
    val channelCount: Int = 1,
    val isRawPcm: Boolean = true,
    val mimeType: String,
    val voiceName: String,
    val languageCode: String = "en-IN",
    val latencyMs: Long = 0L
)

class PersonaAiService {

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content? = null,
        maxTokens: Int = 2048
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private val coachPrimary by lazy {
        buildModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            maxTokens = 2048
        )
    }

    private val coachFallback by lazy {
        buildModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            maxTokens = 2048
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = coachPrimary,
        fallback: GenerativeModel = coachFallback,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; trying fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; trying fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun languageGuidance(hindiMode: HindiSupportLevel): String = when (hindiMode) {
        HindiSupportLevel.HIGH ->
            "Default teaching language: Natural Indian Hindi + English (Hinglish). Do NOT translate every sentence mechanically. Example tone: \"Bilkul! Aaj hum ek simple conversation se start karenge. Don't worry about mistakes. Main tumhari help karungi.\""
        HindiSupportLevel.BALANCED ->
            "Respond mostly in clear Indian English, adding a short natural Hindi explanation only when correcting mistakes or introducing tricky words."
        HindiSupportLevel.ENGLISH_ONLY ->
            "Respond strictly in clear, natural English with zero Hindi unless the learner explicitly asks for a Hindi explanation."
    }

    private fun voiceLanguageGuidance(
        voiceMode: VoiceLanguageMode,
        fallbackHindiMode: HindiSupportLevel
    ): String = when (voiceMode) {
        VoiceLanguageMode.HINDI_ONLY ->
            "LANGUAGE MODE: HINDI ONLY. Reply strictly in fluent, natural conversational Hindi using Devanagari script (e.g., \"नमस्ते! आज हम आपकी अंग्रेज़ी बोलने की प्रैक्टिस करेंगे।\"). Use natural feminine verb forms (करूँगी, बताऊँगी, मदद करूँगी). Avoid unnecessary English words inside Hindi sentences unless teaching a specific English target word."
        VoiceLanguageMode.ENGLISH_ONLY ->
            "LANGUAGE MODE: ENGLISH ONLY. Reply strictly in natural, clear spoken English with zero Hindi words."
        VoiceLanguageMode.HINGLISH ->
            "LANGUAGE MODE: NATURAL HINGLISH (bilingual Hindi + Indian English). Switch smoothly between everyday Hindi and English without translating every sentence word-for-word. Examples:\n" +
                "- If learner says \"Mujhe English speaking seekhni hai.\" → \"Bilkul! Aaj hum ek simple conversation se start karenge. Don't worry about mistakes. Main tumhari help karungi.\"\n" +
                "- If learner says \"I am not confident while speaking English.\" → \"That's completely okay. Confidence practice se improve hota hai. Let's start with a simple introduction.\""
        VoiceLanguageMode.AUTO ->
            "LANGUAGE MODE: AUTO-DETECT. Match the learner's language naturally: reply in fluent Hindi (Devanagari) if they speak Hindi, natural Hinglish if they mix Hindi and English, and clear Indian English if they speak English. Never translate mechanically."
    }

    suspend fun streamTutorReply(
        tutor: AiTutor,
        scenario: String,
        level: EnglishLevel,
        accent: AccentOption,
        hindiMode: HindiSupportLevel,
        historyTurns: List<ChatTurn>,
        userMessage: String,
        voiceLanguageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH,
        onPartialText: (String) -> Unit
    ): String {
        val systemText = """
            ${tutor.systemPrompt}
            Current scenario: $scenario
            Learner's current English level: ${level.label}
            Target English accent: ${accent.label}
            ${voiceLanguageGuidance(voiceLanguageMode, hindiMode)}
            Use natural feminine Hindi grammar (main karungi, samjhaungi, madad karungi) because your tutor persona is an adult woman.
            Keep replies warm, concise, and spoken-friendly (2–3 natural sentences, under 70 words) with realistic pauses and commas so it sounds great read aloud.
            Do NOT use markdown bullets, asterisks, emojis, or hashtags.
            End with ONE short, friendly question to keep the learner speaking.
        """.trimIndent()

        val sysContent = content("system") { text(systemText) }
        val primary = buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysContent, maxTokens = 1536)
        val fallback = buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysContent, maxTokens = 1536)

        val chatHistory = historyTurns
            .takeLast(14)
            .map { turn ->
                content(if (turn.isUser) "user" else "model") { text(turn.text) }
            }

        return runWithFallback(primary = primary, fallback = fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun reviewWritingOrPractice(
        lessonTitle: String,
        practicePrompt: String,
        learnerResponse: String,
        hindiMode: HindiSupportLevel,
        onPartialText: (String) -> Unit
    ): String {
        val prompt = """
            You are Sarah, an AI English Teacher in Persona AI.
            Lesson: $lessonTitle
            Prompt given to learner: $practicePrompt
            Learner's response: "$learnerResponse"
            ${languageGuidance(hindiMode)}

            Provide clear, encouraging feedback with these short sections:
            1. What went well
            2. Corrections (quote any grammar/spelling error and show the better sentence)
            3. More natural version
            4. Quick tip to remember (include simple Hindi if enabled)
            Keep it concise and honest. Do not invent fake percentages.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun givePronunciationGuidance(
        referenceSentence: String,
        spokenTranscript: String,
        targetAccent: AccentOption,
        hindiMode: HindiSupportLevel,
        onPartialText: (String) -> Unit
    ): String {
        val prompt = """
            You are a Voice & Accent coach in Persona AI.
            Reference sentence: "$referenceSentence"
            Learner's speech-to-text transcript: "$spokenTranscript"
            Target accent: ${targetAccent.label} (${targetAccent.regionNote})
            ${languageGuidance(hindiMode)}

            IMPORTANT: Because you are analyzing a text transcript (not raw acoustic audio), be completely honest:
            do NOT claim to measure exact phonetic pitch or assign a fake acoustic accuracy percentage.
            Instead:
            1. Compare matched words vs missing/misrecognized words.
            2. Highlight 2–3 words likely needing stress or consonant clarity in ${targetAccent.label}.
            3. Give a practical slow-practice drill tip (plus simple Hindi if enabled).
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun summarizeConversation(
        tutorName: String,
        scenario: String,
        turns: List<ChatTurn>,
        hindiMode: HindiSupportLevel,
        durationSeconds: Int = 0
    ): String {
        val userTurns = turns.filter { it.isUser }
        val totalUserWords = userTurns.sumOf {
            it.text.trim().split(Regex("\\s+")).count { w -> w.isNotBlank() }
        }
        val fillerRegex = Regex("\\b(um|uh|er|ah|hmm|like|basically|actually|you know)\\b", RegexOption.IGNORE_CASE)
        val fillerMatches = userTurns.flatMap { turn ->
            fillerRegex.findAll(turn.text).map { it.value.lowercase() }.toList()
        }
        val fillerSummary = if (fillerMatches.isEmpty()) {
            "None detected in your transcripts."
        } else {
            val grouped = fillerMatches.groupingBy { it }.eachCount()
            grouped.entries.joinToString(", ") { "${it.key} (${it.value}x)" }
        }
        val paceNote = if (durationSeconds > 15 && totalUserWords > 0) {
            val approxWpm = (totalUserWords * 60) / durationSeconds
            "Approx. $totalUserWords words spoken across ${durationSeconds / 60}m ${durationSeconds % 60}s (~$approxWpm words/min session average including tutor turns)."
        } else {
            "$totalUserWords total words written/spoken by learner across ${userTurns.size} turns."
        }

        val transcript = turns.takeLast(20).joinToString("\n") {
            val speaker = if (it.isUser) "Learner" else tutorName
            "$speaker: ${it.text}"
        }
        val prompt = """
            You are $tutorName, an AI speaking coach in Persona AI.
            Generate an honest, practical, encouraging post-session English Speaking Feedback Report based strictly on the transcript below.
            Do NOT invent fake accuracy percentages or claim to have measured raw acoustic pitch from text.

            Measured session facts:
            - Duration: ${if (durationSeconds > 0) "${durationSeconds / 60}m ${durationSeconds % 60}s" else "Not timed"}
            - Pace note: $paceNote
            - Filler words detected: $fillerSummary

            Format your report with these exact concise sections:
            1. Grammar Mistakes (quote any actual error from Learner turns and give the corrected sentence; if none, say so)
            2. Vocabulary Suggestions (2 stronger, natural words or phrases they can use next time)
            3. Sentence Improvement (pick 1 Learner sentence and show a smoother, more natural rewrite)
            4. Pronunciation Clarity Note (be honest: based only on recognized transcript text, note any word that may have been misheard or unclear to enunciate)
            5. Speaking Pace & Filler Words (summarize the measured pace and filler words above with one tip)
            6. Confidence & Fluency Observations (warm, honest feedback on turn length, flow, and clarity)
            7. Top 3 Recommended Improvements (numbered 1, 2, 3 — concrete actions inside Persona AI)
            ${languageGuidance(hindiMode)}

            Tutor: $tutorName
            Scenario: $scenario
            Transcript:
            $transcript
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
    }

    suspend fun askLearningAssistant(
        level: EnglishLevel,
        completedLessonTitles: List<String>,
        recentPracticeSummaries: List<String>,
        latestAssessmentNote: String?,
        userQuestion: String,
        hindiMode: HindiSupportLevel,
        onPartialText: (String) -> Unit
    ): String {
        val completedStr = if (completedLessonTitles.isEmpty()) "None yet" else completedLessonTitles.joinToString(", ")
        val recentStr = if (recentPracticeSummaries.isEmpty()) "None yet" else recentPracticeSummaries.take(5).joinToString("; ")
        val assessStr = latestAssessmentNote ?: "No assessment taken yet."

        val prompt = """
            You are the Persona AI Personal Learning Assistant.
            Strictly base recommendations on the learner's ACTUAL recorded data below — never invent scores or completed lessons.
            - Current level: ${level.label}
            - Completed lessons: $completedStr
            - Recent practice: $recentStr
            - Latest assessment: $assessStr
            ${languageGuidance(hindiMode)}

            Learner question: "$userQuestion"
            Provide a practical, structured, encouraging response with a concrete next exercise inside Persona AI.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    /**
     * Synthesizes natural, expressive adult female Hindi, Hinglish, and Indian English speech
     * via Firebase AI Logic Gemini TTS (`gemini-3.1-flash-tts-preview` — zero API key required).
     *
     * Fixes:
     * - Automatically routes Devanagari Hindi & Romanized Hinglish to BCP-47 `hi-IN` (never `en-US`/`en-GB`).
     * - Uses clean quoted-transcript style direction so instructions are never read aloud.
     * - Encodes speaking speed naturally in the prosody prompt to avoid metallic resampling distortion.
     */
    @OptIn(PublicPreviewAPI::class)
    suspend fun synthesizeFemaleSpeech(
        text: String,
        voiceName: String,
        stylePrompt: String,
        accent: AccentOption,
        speed: SpeechSpeed = SpeechSpeed.NORMAL,
        languageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH
    ): SynthesizedSpeech? {
        val cleanText = text.trim().take(1200)
        if (cleanText.isEmpty()) return null

        val (resolvedLangCode, script) = BilingualVoiceCatalog.resolveTtsLanguageCode(
            text = cleanText,
            preferredAccent = accent,
            languageMode = languageMode
        )

        val pacePhrase = when (speed) {
            SpeechSpeed.SLOW -> "at a slow, unhurried, very clear teaching pace with gentle pauses after commas and full stops"
            SpeechSpeed.NORMAL -> "at a relaxed, natural, warm conversational pace with human-like pauses"
            SpeechSpeed.FAST -> "at a lively yet crisp and clearly articulated conversational pace"
        }

        val directedPrompt = when (script) {
            BilingualVoiceCatalog.DetectedUtteranceScript.HINDI ->
                "Read ONLY the quoted text aloud as a warm, friendly, fluent native Indian woman speaking natural standard Hindi (hi-IN) $pacePhrase. " +
                    "Use authentic Indian Hindi pronunciation, smooth sentence flow, and zero robotic pauses or English accent on Hindi words. " +
                    "Do not read these instructions:\n\"$cleanText\""

            BilingualVoiceCatalog.DetectedUtteranceScript.HINGLISH ->
                "Read ONLY the quoted text aloud as a warm, friendly, confident young Indian woman tutor speaking natural everyday Hinglish (seamless Hindi + Indian English) $pacePhrase. " +
                    "Pronounce Hindi words in a pure natural Indian Hindi accent (not Westernized or distorted) and English words in clear, natural Indian English. " +
                    "Keep a smooth, expressive conversational rhythm with zero robotic gaps. Do not read these instructions:\n\"$cleanText\""

            BilingualVoiceCatalog.DetectedUtteranceScript.ENGLISH ->
                "Read ONLY the quoted text aloud as a warm, expressive adult female tutor ($stylePrompt) in clear, natural ${accent.label} $pacePhrase. " +
                    "Use natural word stress, smooth intonation, and clear pronunciation with no metallic tone or rushed delivery. " +
                    "Do not read these instructions:\n\"$cleanText\""
        }

        suspend fun requestAudio(langCodeToSend: String?): InlineDataPart? {
            val speechCfg = if (langCodeToSend != null) {
                SpeechConfig(voice = Voice(voiceName = voiceName), languageCode = langCodeToSend)
            } else {
                SpeechConfig(voice = Voice(voiceName = voiceName))
            }
            val ttsModel = Firebase.ai.generativeModel(
                modelName = "gemini-3.1-flash-tts-preview",
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = speechCfg
                }
            )
            val response = withTimeout(PRIMARY_TIMEOUT_MS) {
                ttsModel.generateContent(directedPrompt)
            }
            return response.candidates.firstOrNull()
                ?.content
                ?.parts
                ?.filterIsInstance<InlineDataPart>()
                ?.firstOrNull { it.mimeType.startsWith("audio/", ignoreCase = true) }
        }

        val startMs = System.currentTimeMillis()
        val audioPart = try {
            requestAudio(langCodeToSend = resolvedLangCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val msg = e.message.orEmpty().lowercase()
            if ("400" in msg || "language" in msg || "invalid" in msg) {
                Log.w(TAG, "TTS rejected languageCode '$resolvedLangCode', retrying with voice only", e)
                requestAudio(langCodeToSend = null)
            } else {
                throw e
            }
        } ?: return null
        val latencyMs = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)

        val raw = audioPart.inlineData
        if (raw.isEmpty()) return null

        val mimeLower = audioPart.mimeType.lowercase()
        val mimeRate = Regex("rate=(\\d+)").find(mimeLower)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: 24000
        val mimeChannels = Regex("channels=(\\d+)").find(mimeLower)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()
            ?: 1

        val hasRiffHeader = raw.size > 44 &&
            raw[0] == 'R'.code.toByte() &&
            raw[1] == 'I'.code.toByte() &&
            raw[2] == 'F'.code.toByte() &&
            raw[3] == 'F'.code.toByte()

        if (hasRiffHeader) {
            val parsed = parseWavHeader(raw, mimeRate, mimeChannels)
            Log.d(TAG, "TTS WAV: voice=$voiceName lang=$resolvedLangCode script=$script rate=${parsed.sampleRate} bytes=${parsed.audioBytes.size} latency=${latencyMs}ms mime=${audioPart.mimeType}")
            return SynthesizedSpeech(
                audioBytes = parsed.audioBytes,
                sampleRate = parsed.sampleRate,
                channelCount = parsed.channelCount,
                isRawPcm = true,
                mimeType = audioPart.mimeType,
                voiceName = voiceName,
                languageCode = resolvedLangCode,
                latencyMs = latencyMs
            )
        }

        val isCompressed = "mpeg" in mimeLower || "mp3" in mimeLower || "ogg" in mimeLower ||
            "opus" in mimeLower || "aac" in mimeLower || "mp4" in mimeLower || "webm" in mimeLower
        if (isCompressed) {
            Log.d(TAG, "TTS compressed: voice=$voiceName lang=$resolvedLangCode script=$script bytes=${raw.size} latency=${latencyMs}ms mime=${audioPart.mimeType}")
            return SynthesizedSpeech(
                audioBytes = raw,
                sampleRate = mimeRate,
                channelCount = mimeChannels,
                isRawPcm = false,
                mimeType = audioPart.mimeType,
                voiceName = voiceName,
                languageCode = resolvedLangCode,
                latencyMs = latencyMs
            )
        }

        // Raw 16-bit PCM: audio/L16 is RFC big-endian unless explicitly little-endian
        val isBigEndian = "l16" in mimeLower && "le" !in mimeLower && "endian=little" !in mimeLower
        val pcmBytes = if (isBigEndian) swapEndian16(raw) else raw
        Log.d(TAG, "TTS raw PCM: voice=$voiceName lang=$resolvedLangCode script=$script rate=$mimeRate be=$isBigEndian bytes=${pcmBytes.size} latency=${latencyMs}ms mime=${audioPart.mimeType}")
        return SynthesizedSpeech(
            audioBytes = pcmBytes,
            sampleRate = mimeRate,
            channelCount = mimeChannels,
            isRawPcm = true,
            mimeType = audioPart.mimeType,
            voiceName = voiceName,
            languageCode = resolvedLangCode,
            latencyMs = latencyMs
        )
    }

    private data class ParsedWav(val audioBytes: ByteArray, val sampleRate: Int, val channelCount: Int)

    private fun parseWavHeader(raw: ByteArray, defaultRate: Int, defaultChannels: Int): ParsedWav {
        var sampleRate = defaultRate
        var channels = defaultChannels
        var offset = 12 // skip RIFF + size + WAVE
        var dataOffset = 44
        var dataSize = (raw.size - 44).coerceAtLeast(0)

        fun readU32LE(pos: Int): Int {
            if (pos + 3 >= raw.size) return 0
            return (raw[pos].toInt() and 0xFF) or
                ((raw[pos + 1].toInt() and 0xFF) shl 8) or
                ((raw[pos + 2].toInt() and 0xFF) shl 16) or
                ((raw[pos + 3].toInt() and 0xFF) shl 24)
        }

        fun readU16LE(pos: Int): Int {
            if (pos + 1 >= raw.size) return 0
            return (raw[pos].toInt() and 0xFF) or ((raw[pos + 1].toInt() and 0xFF) shl 8)
        }

        while (offset + 8 <= raw.size) {
            val id = String(raw, offset, 4, Charsets.US_ASCII)
            val chunkSize = readU32LE(offset + 4).coerceAtLeast(0)
            val payloadStart = offset + 8
            if (id == "fmt " && chunkSize >= 16 && payloadStart + 16 <= raw.size) {
                channels = readU16LE(payloadStart + 2).coerceIn(1, 2)
                sampleRate = readU32LE(payloadStart + 4).coerceIn(8000, 48000)
            } else if (id == "data") {
                dataOffset = payloadStart
                dataSize = minOf(chunkSize, (raw.size - payloadStart).coerceAtLeast(0))
                break
            }
            val next = payloadStart + chunkSize + (chunkSize and 1)
            if (next <= offset) break
            offset = next
        }

        val end = (dataOffset + dataSize).coerceAtMost(raw.size)
        val pcm = if (dataOffset in 0 until end) raw.copyOfRange(dataOffset, end) else raw.copyOfRange(44, raw.size)
        return ParsedWav(pcm, sampleRate, channels)
    }

    private fun swapEndian16(bytes: ByteArray): ByteArray {
        val out = ByteArray(bytes.size)
        var i = 0
        while (i + 1 < bytes.size) {
            out[i] = bytes[i + 1]
            out[i + 1] = bytes[i]
            i += 2
        }
        return out
    }

    /**
     * Transcribes real recorded microphone WAV audio using Firebase AI Logic multimodal Gemini.
     * Acts as a rock-solid fallback when Android SpeechRecognizer is missing, slow, or fails.
     * Audio bytes are sent strictly in memory and never stored to disk or Firestore.
     */
    suspend fun transcribeUserSpeech(
        wavBytes: ByteArray,
        accent: AccentOption,
        languageMode: VoiceLanguageMode = VoiceLanguageMode.AUTO
    ): String {
        if (wavBytes.size <= 44) return ""
        val langHint = when (languageMode) {
            VoiceLanguageMode.HINDI_ONLY -> "Primary language: Hindi (output in clean Devanagari script)."
            VoiceLanguageMode.ENGLISH_ONLY -> "Primary language: ${accent.label}."
            VoiceLanguageMode.HINGLISH -> "Primary language: Hinglish (natural mix of Hindi and Indian English — keep Hindi words natural and English words in English)."
            VoiceLanguageMode.AUTO -> "Auto-detect English, Indian English, Hindi, or Hinglish accurately."
        }
        val request = content {
            inlineData(wavBytes, "audio/wav")
            text(
                "Transcribe the exact words spoken by the learner in this audio. $langHint " +
                    "Output ONLY the clean spoken transcript with punctuation — " +
                    "no quotes, no explanation. If there is only silence or noise, return an empty string."
            )
        }

        val primary = buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, maxTokens = 512)
        val fallback = buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, maxTokens = 512)
        return runWithFallback(primary = primary, fallback = fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(request).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim().trim('"', '\'')
        }
    }

    suspend fun streamSocialSimulatorReply(
        scenario: SocialSimScenario,
        level: EnglishLevel,
        accent: AccentOption,
        hindiMode: HindiSupportLevel,
        historyTurns: List<ChatTurn>,
        userMessage: String,
        onPartialText: (String) -> Unit
    ): String {
        val systemText = """
            You are playing a fictional, age-appropriate, everyday peer named "${scenario.peerName}" inside an educational social-communication practice simulation in Persona AI.
            Setting: ${scenario.peerContext}
            Practice goal: ${scenario.title} — ${scenario.description}
            Learner level: ${level.label}
            Target accent style: ${accent.label}
            ${languageGuidance(hindiMode)}

            CRITICAL SAFETY RULES:
            - Strictly stay in an educational, friendly, everyday social setting.
            - NEVER act as a romantic girlfriend, romantic partner, or flirtatious character.
            - NEVER encourage emotional dependency, possessiveness, secrecy, or manipulation.
            - Respond naturally, politely, and realistically as a friendly peer with healthy boundaries.
            - If the scenario is "Respecting a 'no' gracefully", stay polite, calm, and consistent with your boundary while appreciating respectful responses.
            - If the learner sends anything manipulative, disrespectful, or pressuring, respond calmly with a clear, polite boundary so they learn healthy real-world feedback.
            - Keep replies concise and spoken-friendly (under 75 words).
        """.trimIndent()

        val sysContent = content("system") { text(systemText) }
        val primary = buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysContent, maxTokens = 1024)
        val fallback = buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysContent, maxTokens = 1024)

        val chatHistory = historyTurns
            .takeLast(14)
            .map { turn ->
                content(if (turn.isUser) "user" else "model") { text(turn.text) }
            }

        return runWithFallback(primary = primary, fallback = fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun generateSocialPracticeFeedback(
        scenario: SocialSimScenario,
        turns: List<ChatTurn>,
        hindiMode: HindiSupportLevel,
        onPartialText: (String) -> Unit
    ): String {
        val transcript = turns.takeLast(20).joinToString("\n") { turn ->
            val speaker = if (turn.isUser) "Learner" else scenario.peerName
            "$speaker: ${turn.text}"
        }
        val prompt = """
            You are Anna, an adult fictional AI Relationship, Friendship & Social Communication Coach inside Persona AI.
            You are strictly an educational communication coach — never a real girlfriend or romantic partner.
            Review the learner's completed practice simulation below honestly and kindly.

            Scenario: ${scenario.title} (${scenario.peerContext})
            Transcript:
            $transcript

            ${languageGuidance(hindiMode)}

            Structure your feedback with these exact 5 concise sections:
            1. Communication Feedback (what worked well + one area to refine, based ONLY on the transcript)
            2. Clearer Wording Suggestions (quote 1–2 learner phrases and suggest warmer/clearer alternatives)
            3. More Respectful Response Examples (2 natural, respectful lines showing empathy, boundaries, or active listening)
            4. Confidence-Building Exercise (one tiny real-life practice step for this week)
            5. Short Lesson Summary (2 concise takeaway sentences; add simple Hindi if enabled)

            Never assign fake percentages or encourage manipulation, tricks, pressure, or romantic dependency.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }
}
