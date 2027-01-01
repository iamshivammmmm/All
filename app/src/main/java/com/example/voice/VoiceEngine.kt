package com.example.voice

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.PlaybackParams
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.ai.PersonaAiService
import com.example.data.model.AccentOption
import com.example.data.model.SpeechSpeed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

data class VoiceSupportInfo(
    val isTtsReady: Boolean = false,
    val availableAccents: Set<AccentOption> = emptySet(),
    val statusMessage: String = "Initializing speech engine...",
    val activeAccent: AccentOption = AccentOption.INDIAN,
    val usingFallbackVoice: Boolean = false,
    val usingNeuralVoice: Boolean = false,
    val activeVoiceLabel: String = "",
    val isSynthesizing: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val isPreparingMic: Boolean = false,
    val isListening: Boolean = false,
    val isRecordingAiMic: Boolean = false,
    val isTranscribing: Boolean = false,
    val isDeviceMuted: Boolean = false,
    val partialTranscript: String = "",
    val micLevel: Float = 0f,
    val lastMicPeakLevel: Float = 0f,
    val mouthAmplitude: Float = 0f,
    val activeUtteranceId: String? = null,
    // Diagnostics & connection telemetry
    val isNetworkConnected: Boolean = true,
    val micPermissionGranted: Boolean = false,
    val audioFocusGranted: Boolean = false,
    val mediaVolume: Int = 0,
    val maxMediaVolume: Int = 15,
    val lastTtsEngine: String = "Idle",
    val lastTtsMimeType: String = "—",
    val lastTtsLanguageCode: String = "—",
    val lastTtsSampleRate: Int = 0,
    val lastTtsByteCount: Int = 0,
    val lastTtsLatencyMs: Long = 0L,
    val lastTtsError: String = "None",
    val lastSttEngine: String = "Idle",
    val lastSttError: String = "None",
    val playbackState: String = "IDLE",
    val reconnectAttempts: Int = 0,
    val hasOfflineHindiVoice: Boolean = false
)

class VoiceEngine(
    private val context: Context,
    private val aiService: PersonaAiService = PersonaAiService()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onUtteranceDoneCallback: ((String?) -> Unit)? = null
    private var neuralJob: Job? = null
    private var fallbackLipJob: Job? = null
    private var aiMicJob: Job? = null
    private var sttReadyWatchdogJob: Job? = null
    private var activeTrack: AudioTrack? = null
    private var activeMediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    private val aiMicStopSignal = AtomicBoolean(false)
    private var pendingMicOnResult: ((String) -> Unit)? = null
    private var pendingMicOnError: ((String) -> Unit)? = null
    private var pendingMicAccent: AccentOption = AccentOption.INDIAN

    private val _state = MutableStateFlow(VoiceSupportInfo())
    val state: StateFlow<VoiceSupportInfo> = _state.asStateFlow()

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    @Volatile
    private var playbackPaused = false

    init {
        refreshDiagnostics()
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts
                    if (engine != null) {
                        // Force TTS to route through Media (loudspeaker) stream, never silent earpiece/ringer
                        engine.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                    }
                    val detected = detectAvailableAccents()
                    val hasHindi = hasInstalledHindiVoice()
                    _state.value = _state.value.copy(
                        isTtsReady = true,
                        availableAccents = detected,
                        hasOfflineHindiVoice = hasHindi,
                        statusMessage = when {
                            detected.isEmpty() && !hasHindi ->
                                "Gemini HD female neural voice ready online (hi-IN & en-IN)."
                            hasHindi ->
                                "HD bilingual voice ready • Offline Hindi + ${detected.size}/5 English packs."
                            else ->
                                "HD female voice ready • ${detected.size}/5 offline accent packs ready."
                        }
                    )
                    setupUtteranceListener()
                } else {
                    _state.value = _state.value.copy(
                        isTtsReady = false,
                        lastTtsError = "Device TTS init status=$status",
                        statusMessage = "Offline TTS unavailable. HD neural voice online & subtitles active."
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TTS", e)
            _state.value = _state.value.copy(
                isTtsReady = false,
                lastTtsError = e.localizedMessage ?: "TTS init failed",
                statusMessage = "Offline TTS unavailable. Written subtitles remain active."
            )
        }
    }

    fun refreshDiagnostics() {
        refreshMuteStatus()
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        val netConnected = isNetworkAvailable()
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        _state.value = _state.value.copy(
            micPermissionGranted = hasPerm,
            isNetworkConnected = netConnected,
            mediaVolume = curVol,
            maxMediaVolume = maxVol
        )
    }

    fun isNetworkAvailable(): Boolean {
        val cm = connectivityManager ?: return false
        return try {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))
        } catch (_: Exception) {
            false
        }
    }

    fun refreshMuteStatus(): Boolean {
        val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val muted = currentVol == 0 || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            audioManager.isStreamMute(AudioManager.STREAM_MUSIC))
        _state.value = _state.value.copy(
            isDeviceMuted = muted,
            mediaVolume = currentVol,
            maxMediaVolume = maxVol
        )
        return muted
    }

    fun unmuteAndRaiseVolume() {
        try {
            val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val targetVol = (maxVol * 0.7f).toInt().coerceAtLeast(1)
            audioManager.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                targetVol,
                AudioManager.FLAG_SHOW_UI
            )
            refreshMuteStatus()
        } catch (e: Exception) {
            Log.w(TAG, "Could not adjust media volume directly", e)
        }
    }

    private fun requestSpeechAudioFocus() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .setOnAudioFocusChangeListener { /* let user continue seamlessly */ }
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        _state.value = _state.value.copy(audioFocusGranted = granted)
    }

    private fun abandonSpeechAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(null)
            }
        } catch (_: Exception) {
        }
    }

    private fun setupUtteranceListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(
                    isSpeaking = true,
                    usingNeuralVoice = false,
                    activeUtteranceId = utteranceId
                )
                startSyntheticLipEnvelope()
            }

            override fun onDone(utteranceId: String?) {
                stopSyntheticLipEnvelope()
                abandonSpeechAudioFocus()
                val cb = onUtteranceDoneCallback
                onUtteranceDoneCallback = null
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    mouthAmplitude = 0f,
                    activeUtteranceId = null
                )
                cb?.let { scope.launch { it(utteranceId) } }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.e(TAG, "Local TTS error code=$errorCode utterance=$utteranceId")
                stopSyntheticLipEnvelope()
                abandonSpeechAudioFocus()
                val cb = onUtteranceDoneCallback
                onUtteranceDoneCallback = null
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    mouthAmplitude = 0f,
                    activeUtteranceId = null,
                    statusMessage = "Voice playback error (code $errorCode). Check device volume or network."
                )
                cb?.let { scope.launch { it(utteranceId) } }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onError(utteranceId, TextToSpeech.ERROR)
            }
        })
    }

    private fun startSyntheticLipEnvelope() {
        fallbackLipJob?.cancel()
        fallbackLipJob = scope.launch {
            var tick = 0
            while (isActive && _state.value.isSpeaking) {
                val t = tick * 0.44
                val level = (0.24f + 0.68f * abs(sin(t)) * (0.62f + 0.38f * sin(t * 2.15))).toFloat()
                    .coerceIn(0f, 1f)
                _state.value = _state.value.copy(mouthAmplitude = level)
                delay(65L)
                tick++
            }
            _state.value = _state.value.copy(mouthAmplitude = 0f)
        }
    }

    private fun stopSyntheticLipEnvelope() {
        fallbackLipJob?.cancel()
        fallbackLipJob = null
    }

    private fun isVoiceInstalledLocally(voice: Voice): Boolean {
        val features = voice.features.orEmpty().map { it.lowercase(Locale.US) }
        if (features.any { "notinstalled" in it || "not_installed" in it }) return false
        return !voice.isNetworkConnectionRequired
    }

    private fun hasInstalledHindiVoice(): Boolean =
        tts?.voices.orEmpty().any {
            it.locale.language.equals("hi", ignoreCase = true) && isVoiceInstalledLocally(it)
        }

    private fun findBestHindiFemaleVoice(): Voice? {
        val allHindi = tts?.voices.orEmpty().filter { it.locale.language.equals("hi", ignoreCase = true) }
        if (allHindi.isEmpty()) return null
        val installedLocal = allHindi.filter { isVoiceInstalledLocally(it) }
        val pool = installedLocal.ifEmpty { allHindi }
        return pool
            .sortedByDescending { it.quality }
            .firstOrNull {
                val lower = it.name.lowercase(Locale.US)
                "female" in lower || "hi-in-x-hia" in lower || "hi-in-x-hic" in lower ||
                    "hi-in-x-hie" in lower || "hia" in lower || "hic" in lower || "hie" in lower
            } ?: pool.maxByOrNull { it.quality } ?: pool.first()
    }

    private fun findBestVoiceForAccent(accent: AccentOption): Pair<Voice?, Boolean> {
        val allEnglish = tts?.voices.orEmpty().filter { it.locale.language.equals("en", ignoreCase = true) }
        if (allEnglish.isEmpty()) return null to true

        // Strictly prioritize locally installed offline voices so we never select a silent uninstalled voice
        val installedLocal = allEnglish.filter { isVoiceInstalledLocally(it) }
        val pool = installedLocal.ifEmpty { allEnglish }

        val targetCountry = accent.locale.country
        val exactMatches = if (accent == AccentOption.NEUTRAL) {
            pool.filter { it.locale.country.isBlank() || it.locale.country.equals("IE", true) || it.locale.country.equals("GB", true) }
        } else {
            pool.filter { it.locale.country.equals(targetCountry, ignoreCase = true) }
        }

        val candidates = exactMatches.ifEmpty { pool }
        val femalePreferred = candidates
            .sortedByDescending { it.quality }
            .firstOrNull {
                val lower = it.name.lowercase(Locale.US)
                "female" in lower || "en-in-x-ene" in lower || "en-in-x-enc" in lower ||
                    "en-in-x-end" in lower || "en-in-x-ena" in lower ||
                    "en-gb-x-gba" in lower || "en-gb-x-rjs" in lower ||
                    "en-us-x-sfg" in lower || "en-us-x-iob" in lower || "en-us-x-tpf" in lower ||
                    "en-au-x-afh" in lower || "sfg" in lower || "iob" in lower || "tpf" in lower
            } ?: candidates.maxByOrNull { it.quality } ?: candidates.first()

        return femalePreferred to exactMatches.isEmpty()
    }

    private fun detectAvailableAccents(): Set<AccentOption> {
        val voices = tts?.voices.orEmpty().filter {
            it.locale.language.equals("en", ignoreCase = true) && isVoiceInstalledLocally(it)
        }
        if (voices.isEmpty()) return emptySet()
        return AccentOption.entries.filter { accent ->
            if (accent == AccentOption.NEUTRAL) true
            else voices.any { it.locale.country.equals(accent.locale.country, ignoreCase = true) }
        }.toSet()
    }

    // Active global overrides persisted in VoicePreferencesStore and updated from MainActivity
    @Volatile
    var currentLanguageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH

    @Volatile
    var preferredVoiceOverride: String? = null

    fun resolveEffectiveVoiceName(tutorDefaultVoice: String): String {
        val override = preferredVoiceOverride?.trim()
        return if (override.isNullOrEmpty() || override == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
            tutorDefaultVoice
        } else {
            override
        }
    }

    /**
     * Plays a natural, realistic female voice via Firebase AI Logic Gemini TTS (`gemini-3.1-flash-tts-preview`),
     * handling raw PCM, WAV, L16 big-endian, AND compressed formats (MP3/OGG/AAC) while driving live lip-sync.
     * Transparently falls back to the best locally installed female Android TTS voice if unavailable.
     */
    fun speakTutorVoice(
        text: String,
        voiceName: String,
        stylePrompt: String,
        accent: AccentOption,
        speed: SpeechSpeed,
        utteranceId: String = UUID.randomUUID().toString(),
        preferNeural: Boolean = true,
        languageModeOverride: VoiceLanguageMode? = null,
        exactVoiceOverride: Boolean = false,
        onDone: ((String?) -> Unit)? = null
    ) {
        stopSpeaking()
        stopListening(discardAiMic = true)
        refreshDiagnostics()
        playbackPaused = false
        val muted = _state.value.isDeviceMuted
        val online = _state.value.isNetworkConnected
        val spokenText = cleanForSpeech(text)
        if (spokenText.isEmpty()) {
            onDone?.invoke(utteranceId)
            return
        }

        val effectiveLanguageMode = languageModeOverride ?: currentLanguageMode
        val effectiveVoiceName = if (exactVoiceOverride) voiceName else resolveEffectiveVoiceName(voiceName)
        val (resolvedLangCode, _) = BilingualVoiceCatalog.resolveTtsLanguageCode(
            text = spokenText,
            preferredAccent = accent,
            languageMode = effectiveLanguageMode
        )

        if (!preferNeural || !online) {
            if (!online && preferNeural) {
                _state.value = _state.value.copy(
                    lastTtsEngine = "Device TTS (offline)",
                    lastTtsLanguageCode = resolvedLangCode,
                    lastTtsError = "No internet connection for neural voice"
                )
            }
            speak(spokenText, accent, speed, utteranceId, onDone, effectiveLanguageMode)
            return
        }

        onUtteranceDoneCallback = onDone
        _state.value = _state.value.copy(
            isSynthesizing = true,
            isPaused = false,
            playbackState = "PREPARING",
            activeAccent = accent,
            lastTtsEngine = "Gemini Neural TTS ($effectiveVoiceName)",
            lastTtsLanguageCode = resolvedLangCode,
            lastTtsError = "None",
            activeVoiceLabel = "HD Female ($effectiveVoiceName • $resolvedLangCode)",
            statusMessage = if (muted) {
                "Media volume is muted — tap Unmute to hear tutor voice."
            } else {
                "Generating natural female voice ($effectiveVoiceName, $resolvedLangCode)..."
            }
        )

        neuralJob = scope.launch {
            try {
                val speech = withContext(Dispatchers.IO) {
                    aiService.synthesizeFemaleSpeech(
                        text = spokenText,
                        voiceName = effectiveVoiceName,
                        stylePrompt = stylePrompt,
                        accent = accent,
                        speed = speed,
                        languageMode = effectiveLanguageMode
                    )
                }
                if (speech != null && speech.audioBytes.isNotEmpty()) {
                    requestSpeechAudioFocus()
                    _state.value = _state.value.copy(
                        isSynthesizing = false,
                        isSpeaking = true,
                        isPaused = false,
                        playbackState = "PLAYING",
                        usingNeuralVoice = true,
                        usingFallbackVoice = false,
                        lastTtsEngine = "Gemini Neural TTS (${speech.voiceName})",
                        lastTtsMimeType = speech.mimeType,
                        lastTtsLanguageCode = speech.languageCode,
                        lastTtsSampleRate = speech.sampleRate,
                        lastTtsByteCount = speech.audioBytes.size,
                        lastTtsLatencyMs = speech.latencyMs,
                        lastTtsError = "None",
                        activeVoiceLabel = "HD Female • ${speech.voiceName} (${speech.languageCode})",
                        activeUtteranceId = utteranceId,
                        statusMessage = "Speaking • ${speech.voiceName} (${speech.languageCode}) • ${speech.sampleRate}Hz • ${speech.latencyMs}ms"
                    )
                    // Gemini TTS already bakes pace naturally into its prosody prompt —
                    // play PCM cleanly at native 1.0x to avoid metallic AudioTrack resampling distortion!
                    if (speech.isRawPcm) {
                        playPcmWithLipSync(
                            pcmBytes = speech.audioBytes,
                            sampleRate = speech.sampleRate,
                            channelCount = speech.channelCount,
                            playbackSpeed = 1.0f
                        )
                    } else {
                        playCompressedAudioWithLipSync(
                            audioBytes = speech.audioBytes,
                            mimeType = speech.mimeType,
                            playbackSpeed = 1.0f
                        )
                    }
                    abandonSpeechAudioFocus()
                    playbackPaused = false
                    val cb = onUtteranceDoneCallback
                    onUtteranceDoneCallback = null
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        isPaused = false,
                        playbackState = "IDLE",
                        mouthAmplitude = 0f,
                        activeUtteranceId = null,
                        statusMessage = "Played ${speech.voiceName} (${speech.languageCode}, ${speech.sampleRate}Hz, ${speech.latencyMs}ms)"
                    )
                    cb?.invoke(utteranceId)
                } else {
                    Log.w(TAG, "Neural TTS returned empty audio; falling back to local female TTS")
                    _state.value = _state.value.copy(
                        isSynthesizing = false,
                        playbackState = "FALLBACK",
                        lastTtsError = "Gemini TTS returned empty audio",
                        reconnectAttempts = _state.value.reconnectAttempts + 1,
                        statusMessage = "Using device voice (neural voice returned empty audio)."
                    )
                    speak(spokenText, accent, speed, utteranceId, onDone, effectiveLanguageMode)
                }
            } catch (e: CancellationException) {
                abandonSpeechAudioFocus()
                playbackPaused = false
                _state.value = _state.value.copy(
                    isSynthesizing = false,
                    isSpeaking = false,
                    isPaused = false,
                    playbackState = "IDLE",
                    mouthAmplitude = 0f
                )
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Neural female TTS failed; falling back to local female TTS", e)
                _state.value = _state.value.copy(
                    isSynthesizing = false,
                    playbackState = "FALLBACK",
                    lastTtsError = e.localizedMessage ?: "Neural TTS request failed",
                    reconnectAttempts = _state.value.reconnectAttempts + 1,
                    statusMessage = "Using device female voice (check internet for HD voice)."
                )
                speak(spokenText, accent, speed, utteranceId, onDone, effectiveLanguageMode)
            }
        }
    }

    private suspend fun playPcmWithLipSync(
        pcmBytes: ByteArray,
        sampleRate: Int,
        channelCount: Int,
        playbackSpeed: Float
    ) = withContext(Dispatchers.IO) {
        val safeRate = sampleRate.coerceIn(8000, 48000)
        val channelMask = if (channelCount >= 2) AudioFormat.CHANNEL_OUT_STEREO else AudioFormat.CHANNEL_OUT_MONO
        val bytesPerFrame = if (channelCount >= 2) 4 else 2

        val minBuf = AudioTrack.getMinBufferSize(
            safeRate,
            channelMask,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(safeRate)
                    .setChannelMask(channelMask)
                    .build()
            )
            .setBufferSizeInBytes((minBuf * 2).coerceAtLeast(8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeTrack = track
        try {
            track.setVolume(AudioTrack.getMaxVolume())
            track.play()

            // Only apply PlaybackParams AFTER play() and only when speed != 1.0f to avoid silent emulator bugs
            val clampedSpeed = playbackSpeed.coerceIn(0.75f, 1.35f)
            if (abs(clampedSpeed - 1.0f) > 0.04f) {
                try {
                    track.playbackParams = PlaybackParams().setSpeed(clampedSpeed).setPitch(1.0f)
                } catch (e: Exception) {
                    Log.w(TAG, "PlaybackParams speed unsupported on device; playing at 1.0x", e)
                }
            }

            val totalFrames = pcmBytes.size / bytesPerFrame
            val chunkFrames = (safeRate / 18).coerceAtLeast(512) // ~55ms lip-sync resolution
            val chunkSize = chunkFrames * bytesPerFrame
            var offset = 0
            var smoothedAmp = 0f

            while (offset < pcmBytes.size && isActive) {
                if (playbackPaused) {
                    _state.value = _state.value.copy(mouthAmplitude = 0f)
                    delay(80L)
                    continue
                }
                val len = ((minOf(chunkSize, pcmBytes.size - offset)) / bytesPerFrame) * bytesPerFrame
                if (len <= 0) break

                val written = track.write(pcmBytes, offset, len, AudioTrack.WRITE_BLOCKING)
                if (written < 0) {
                    Log.e(TAG, "AudioTrack write error: $written")
                    break
                }

                // Compute live RMS amplitude from 16-bit signed little-endian samples
                var sumSq = 0.0
                val sampleCount = len / 2
                var i = offset
                while (i + 1 < offset + len) {
                    val sample = ((pcmBytes[i + 1].toInt() shl 8) or (pcmBytes[i].toInt() and 0xFF)).toShort().toDouble()
                    sumSq += sample * sample
                    i += 2
                }
                val rms = if (sampleCount > 0) sqrt(sumSq / sampleCount) / 32768.0 else 0.0
                val rawAmp = (rms * 5.6).toFloat().coerceIn(0f, 1f)
                smoothedAmp = if (rawAmp > smoothedAmp) {
                    smoothedAmp * 0.2f + rawAmp * 0.8f
                } else {
                    smoothedAmp * 0.52f + rawAmp * 0.48f
                }
                _state.value = _state.value.copy(mouthAmplitude = smoothedAmp)
                offset += if (written > 0) written else len
            }

            // Wait cleanly until the buffered audio tail finishes playing out of the speaker
            val maxDrainWaitMs = ((totalFrames * 1000L / safeRate) + 450L).coerceAtMost(4000L)
            var waited = 0L
            while (isActive && waited < maxDrainWaitMs) {
                val head = try { track.playbackHeadPosition.toLong() and 0xFFFFFFFFL } catch (_: Exception) { totalFrames.toLong() }
                if (head >= totalFrames - bytesPerFrame) break
                delay(50L)
                waited += 50L
            }
            delay(120L)
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {
            }
            try {
                track.release()
            } catch (_: Exception) {
            }
            if (activeTrack === track) activeTrack = null
        }
    }

    private suspend fun playCompressedAudioWithLipSync(
        audioBytes: ByteArray,
        mimeType: String,
        playbackSpeed: Float
    ) = withContext(Dispatchers.IO) {
        val ext = when {
            "mp3" in mimeType.lowercase() || "mpeg" in mimeType.lowercase() -> "mp3"
            "ogg" in mimeType.lowercase() || "opus" in mimeType.lowercase() -> "ogg"
            "aac" in mimeType.lowercase() -> "aac"
            "mp4" in mimeType.lowercase() || "m4a" in mimeType.lowercase() -> "m4a"
            else -> "bin"
        }
        val tempFile = File.createTempFile("persona_tts_", ".$ext", context.cacheDir)
        var player: MediaPlayer? = null
        try {
            tempFile.writeBytes(audioBytes)
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(tempFile.absolutePath)
                setVolume(1f, 1f)
                prepare()
                if (abs(playbackSpeed - 1f) > 0.04f) {
                    try {
                        playbackParams = PlaybackParams().setSpeed(playbackSpeed.coerceIn(0.75f, 1.35f))
                    } catch (_: Exception) {
                    }
                }
                start()
            }
            activeMediaPlayer = player
            startSyntheticLipEnvelope()
            while (isActive && (player.isPlaying || playbackPaused)) {
                delay(80L)
            }
        } finally {
            stopSyntheticLipEnvelope()
            try {
                player?.stop()
            } catch (_: Exception) {
            }
            try {
                player?.release()
            } catch (_: Exception) {
            }
            if (activeMediaPlayer === player) activeMediaPlayer = null
            try {
                tempFile.delete()
            } catch (_: Exception) {
            }
        }
    }

    private fun cleanForSpeech(raw: String): String =
        raw.replace(Regex("[*_`#]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(1500)

    fun speak(
        text: String,
        accent: AccentOption,
        speed: SpeechSpeed,
        utteranceId: String = UUID.randomUUID().toString(),
        onDone: ((String?) -> Unit)? = null,
        languageMode: VoiceLanguageMode = currentLanguageMode
    ) {
        refreshMuteStatus()
        val engine = tts
        if (engine == null || !_state.value.isTtsReady) {
            _state.value = _state.value.copy(
                statusMessage = "Audio engine unavailable — showing subtitles."
            )
            onDone?.invoke(utteranceId)
            return
        }

        val (resolvedLangCode, script) = BilingualVoiceCatalog.resolveTtsLanguageCode(
            text = text,
            preferredAccent = accent,
            languageMode = languageMode
        )
        val wantsHindi = resolvedLangCode.startsWith("hi", ignoreCase = true) ||
            script == BilingualVoiceCatalog.DetectedUtteranceScript.HINDI

        val voice: Voice?
        val isFallback: Boolean
        if (wantsHindi) {
            val hindiVoice = findBestHindiFemaleVoice()
            if (hindiVoice != null) {
                voice = hindiVoice
                isFallback = false
            } else {
                val (engVoice, _) = findBestVoiceForAccent(AccentOption.INDIAN)
                voice = engVoice
                isFallback = true
            }
        } else {
            val pair = findBestVoiceForAccent(accent)
            voice = pair.first
            isFallback = pair.second
        }

        if (voice != null) {
            engine.voice = voice
        } else {
            val targetLocale = if (wantsHindi) Locale("hi", "IN") else accent.locale
            val langResult = engine.setLanguage(targetLocale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.setLanguage(Locale("en", "IN"))
            }
        }
        // Keep natural 1.0f pitch so already-female voices don't sound squeaky or robotic!
        engine.setSpeechRate(speed.ttsRate)
        engine.setPitch(1.0f)

        requestSpeechAudioFocus()
        val activeLabel = if (wantsHindi && !isFallback) "hi-IN" else accent.shortLabel
        val statusMsg = when {
            wantsHindi && isFallback ->
                "Offline Hindi pack missing on device — connect online for natural Gemini Hindi voice."
            wantsHindi ->
                "Playing device Hindi female voice ($resolvedLangCode) at ${speed.label}."
            isFallback ->
                "${accent.label} pack not installed; playing closest device female voice."
            else ->
                "Playing ${accent.label} device female voice at ${speed.label}."
        }

        _state.value = _state.value.copy(
            activeAccent = accent,
            usingNeuralVoice = false,
            usingFallbackVoice = isFallback,
            lastTtsEngine = "Device TTS (${voice?.name ?: activeLabel})",
            lastTtsLanguageCode = resolvedLangCode,
            activeVoiceLabel = "Device Female ($activeLabel)",
            statusMessage = statusMsg
        )

        onUtteranceDoneCallback = onDone
        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }
        val res = engine.speak(cleanForSpeech(text).take(3500), TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        if (res != TextToSpeech.SUCCESS) {
            Log.e(TAG, "Local TTS speak() returned error $res, retrying with en-US")
            engine.setLanguage(Locale.US)
            val retryRes = engine.speak(cleanForSpeech(text).take(3500), TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (retryRes != TextToSpeech.SUCCESS) {
                abandonSpeechAudioFocus()
                _state.value = _state.value.copy(
                    isSpeaking = false,
                    statusMessage = "Device voice engine could not speak. Ensure Google Speech Services is enabled."
                )
                onUtteranceDoneCallback = null
                onDone?.invoke(utteranceId)
            }
        }
    }

    fun speakWordSlowly(word: String, accent: AccentOption, voiceName: String = BilingualVoiceCatalog.DEFAULT_VOICE_NAME) {
        speakTutorVoice(
            text = word,
            voiceName = voiceName,
            stylePrompt = "Pronounce this single word very clearly, slowly, and warmly for a learner.",
            accent = accent,
            speed = SpeechSpeed.SLOW
        )
    }

    fun runVoiceQualitySample(
        sampleText: String,
        voiceName: String,
        accent: AccentOption,
        speed: SpeechSpeed,
        languageMode: VoiceLanguageMode
    ) {
        refreshDiagnostics()
        speakTutorVoice(
            text = sampleText,
            voiceName = voiceName,
            stylePrompt = "Speak naturally, warmly, and clearly like a real Indian female spoken-English tutor.",
            accent = accent,
            speed = speed,
            preferNeural = _state.value.isNetworkConnected,
            languageModeOverride = languageMode,
            exactVoiceOverride = true
        )
    }

    fun pauseSpeaking() {
        if (!_state.value.isSpeaking || playbackPaused) return
        playbackPaused = true
        try {
            activeTrack?.pause()
        } catch (_: Exception) {
        }
        try {
            if (activeMediaPlayer?.isPlaying == true) activeMediaPlayer?.pause()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(
            isPaused = true,
            playbackState = "PAUSED",
            mouthAmplitude = 0f,
            statusMessage = "Voice paused — tap Resume to continue."
        )
    }

    fun resumeSpeaking() {
        if (!playbackPaused) return
        playbackPaused = false
        try {
            activeTrack?.play()
        } catch (_: Exception) {
        }
        try {
            activeMediaPlayer?.start()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(
            isPaused = false,
            playbackState = "PLAYING",
            statusMessage = "Resumed tutor voice."
        )
    }

    fun runSpeakerTest(accent: AccentOption, speed: SpeechSpeed) {
        refreshDiagnostics()
        speakTutorVoice(
            text = "Hello! This is a speaker test in ${accent.label}. If you can hear my voice clearly, your audio output is working properly.",
            voiceName = resolveEffectiveVoiceName(BilingualVoiceCatalog.DEFAULT_VOICE_NAME),
            stylePrompt = "Speak clearly, warmly, and naturally for an audio speaker check.",
            accent = accent,
            speed = speed,
            preferNeural = _state.value.isNetworkConnected
        )
    }

    fun runMicrophoneTest(
        accent: AccentOption,
        preferAiMic: Boolean = false,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        refreshDiagnostics()
        startListening(
            accent = accent,
            onResult = onResult,
            onError = onError,
            preferAiMic = preferAiMic
        )
    }

    fun stopSpeaking() {
        playbackPaused = false
        onUtteranceDoneCallback = null
        neuralJob?.cancel()
        neuralJob = null
        stopSyntheticLipEnvelope()
        try {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.stop()
        } catch (_: Exception) {
        }
        try {
            activeMediaPlayer?.stop()
            activeMediaPlayer?.release()
        } catch (_: Exception) {
        }
        activeMediaPlayer = null
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        abandonSpeechAudioFocus()
        _state.value = _state.value.copy(
            isSynthesizing = false,
            isSpeaking = false,
            isPaused = false,
            playbackState = "IDLE",
            mouthAmplitude = 0f,
            activeUtteranceId = null
        )
    }

    /**
     * Bulletproof dual-engine voice capture:
     * 1. Tries Android SpeechRecognizer with live partial transcripts & RMS waveform + generous timeouts.
     * 2. Automatically switches to real AudioRecord PCM->WAV + Gemini Multimodal STT if SpeechRecognizer
     *    is unavailable, hits a network/service/language error, or fails to initialize.
     */
    fun startListening(
        accent: AccentOption,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        preferAiMic: Boolean = false
    ) {
        stopSpeaking()
        stopListening(discardAiMic = true)
        refreshDiagnostics()
        pendingMicOnResult = onResult
        pendingMicOnError = onError
        pendingMicAccent = accent

        if (!_state.value.micPermissionGranted) {
            val msg = "Microphone permission is required."
            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = false,
                lastSttError = msg,
                statusMessage = msg
            )
            onError(msg)
            return
        }

        // Immediately reflect active startup so the UI never feels frozen while binding audio
        _state.value = _state.value.copy(
            isPreparingMic = true,
            isListening = false,
            isRecordingAiMic = false,
            isTranscribing = false,
            partialTranscript = "",
            micLevel = 0f,
            lastMicPeakLevel = 0f,
            lastSttError = "None",
            statusMessage = "Starting microphone..."
        )

        if (preferAiMic || !SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.i(TAG, "Starting Gemini HD AI Mic recording (preferAiMic=$preferAiMic)")
            _state.value = _state.value.copy(
                lastSttEngine = "Gemini HD AI Mic",
                lastSttError = "None",
                statusMessage = "Starting HD AI Mic..."
            )
            startAiMicRecording(accent, onResult, onError)
            return
        }

        _state.value = _state.value.copy(
            lastSttEngine = "Android SpeechRecognizer",
            lastSttError = "None"
        )
        startSpeechRecognizer(accent, allowLocaleRetry = true, onResult = onResult, onError = onError)
    }

    private fun startSpeechRecognizer(
        accent: AccentOption,
        allowLocaleRetry: Boolean,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val readyFired = AtomicBoolean(false)
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        readyFired.set(true)
                        sttReadyWatchdogJob?.cancel()
                        sttReadyWatchdogJob = null
                        _state.value = _state.value.copy(
                            isPreparingMic = false,
                            isListening = true,
                            isRecordingAiMic = false,
                            partialTranscript = "",
                            micLevel = 0f,
                            statusMessage = "Listening... speak clearly now."
                        )
                    }

                    override fun onBeginningOfSpeech() {
                        readyFired.set(true)
                        sttReadyWatchdogJob?.cancel()
                        sttReadyWatchdogJob = null
                        _state.value = _state.value.copy(
                            isPreparingMic = false,
                            isListening = true,
                            statusMessage = "Hearing your voice..."
                        )
                    }

                    override fun onRmsChanged(rmsdB: Float) {
                        val norm = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        val peak = maxOf(_state.value.lastMicPeakLevel, norm)
                        _state.value = _state.value.copy(
                            micLevel = norm,
                            lastMicPeakLevel = peak
                        )
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _state.value = _state.value.copy(
                            isPreparingMic = false,
                            isListening = false,
                            micLevel = 0f,
                            statusMessage = "Processing your voice..."
                        )
                    }

                    override fun onError(error: Int) {
                        sttReadyWatchdogJob?.cancel()
                        sttReadyWatchdogJob = null
                        val shouldSwitchToAiMic = error == SpeechRecognizer.ERROR_NETWORK ||
                            error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT ||
                            error == SpeechRecognizer.ERROR_SERVER ||
                            error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_AUDIO ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                            error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE

                        destroySpeechRecognizerOnly()

                        if (shouldSwitchToAiMic && allowLocaleRetry &&
                            (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED || error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)
                        ) {
                            Log.w(TAG, "Locale ${accent.languageTag} unsupported, retrying SpeechRecognizer with en-US")
                            startSpeechRecognizer(AccentOption.AMERICAN, allowLocaleRetry = false, onResult = onResult, onError = onError)
                            return
                        }

                        if (shouldSwitchToAiMic) {
                            Log.w(TAG, "SpeechRecognizer failed (code=$error); switching to HD AI Mic recorder")
                            _state.value = _state.value.copy(
                                isPreparingMic = true,
                                isListening = false,
                                micLevel = 0f,
                                lastSttEngine = "Gemini HD AI Mic (fallback)",
                                lastSttError = "SpeechRecognizer code=$error -> HD AI Mic",
                                statusMessage = "Switching to HD AI Mic — keep speaking and tap Stop when done."
                            )
                            startAiMicRecording(accent, onResult, onError)
                            return
                        }

                        _state.value = _state.value.copy(
                            isPreparingMic = false,
                            isListening = false,
                            micLevel = 0f,
                            partialTranscript = "",
                            lastSttError = "SpeechRecognizer error code=$error"
                        )
                        val msg = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Audio input busy. Tap HD AI Mic or try again."
                            SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that clearly. Speak closer or tap HD AI Mic."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Try speaking louder or tap HD AI Mic."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                            else -> "Voice input paused (code $error). Try again or use HD AI Mic."
                        }
                        onError(msg)
                    }

                    override fun onResults(results: Bundle?) {
                        sttReadyWatchdogJob?.cancel()
                        sttReadyWatchdogJob = null
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            .orEmpty()
                            .ifBlank { _state.value.partialTranscript }
                            .trim()
                        destroySpeechRecognizerOnly()
                        _state.value = _state.value.copy(
                            isPreparingMic = false,
                            isListening = false,
                            micLevel = 0f,
                            partialTranscript = "",
                            statusMessage = if (spoken.isNotBlank()) "Heard: \"$spoken\"" else "No speech captured."
                        )
                        if (spoken.isNotBlank()) onResult(spoken)
                        else onError("No speech captured. Tap mic and try speaking closer, or use HD AI Mic.")
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            .orEmpty()
                        if (partial.isNotBlank()) {
                            _state.value = _state.value.copy(partialTranscript = partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val sttLangTag = when (currentLanguageMode) {
                VoiceLanguageMode.HINDI_ONLY -> "hi-IN"
                VoiceLanguageMode.HINGLISH -> "en-IN"
                VoiceLanguageMode.ENGLISH_ONLY -> accent.languageTag
                VoiceLanguageMode.AUTO -> accent.languageTag
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, sttLangTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, sttLangTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2400L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1200L)
            }
            speechRecognizer?.startListening(intent)

            // If SpeechRecognizer never becomes ready within 3s (common on devices without Google Speech Services),
            // seamlessly switch to direct AudioRecord + Gemini HD AI Mic.
            sttReadyWatchdogJob?.cancel()
            sttReadyWatchdogJob = scope.launch {
                delay(3000L)
                if (!readyFired.get() && _state.value.isPreparingMic) {
                    Log.w(TAG, "SpeechRecognizer readiness timed out (3s); falling back to HD AI Mic")
                    destroySpeechRecognizerOnly()
                    _state.value = _state.value.copy(
                        lastSttEngine = "Gemini HD AI Mic (timeout fallback)",
                        lastSttError = "SpeechRecognizer did not start in 3s",
                        statusMessage = "Switching to HD AI Mic... speak clearly and tap Stop when done."
                    )
                    startAiMicRecording(accent, onResult, onError)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "SpeechRecognizer start failed; falling back to AI Mic", e)
            destroySpeechRecognizerOnly()
            _state.value = _state.value.copy(
                lastSttEngine = "Gemini HD AI Mic (init fallback)",
                lastSttError = e.localizedMessage ?: "SpeechRecognizer init exception"
            )
            startAiMicRecording(accent, onResult, onError)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startAiMicRecording(
        accent: AccentOption,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        aiMicStopSignal.set(false)
        aiMicJob?.cancel()
        aiMicJob = scope.launch {
            val wavBytes = withContext(Dispatchers.IO) {
                recordPcmAsWav()
            }
            if (wavBytes == null || wavBytes.size <= 44) {
                val errMsg = if (_state.value.lastSttError != "None" && _state.value.lastSttError.contains("AudioRecord")) {
                    _state.value.lastSttError
                } else {
                    "Couldn't capture mic audio. Check microphone permission or if another app is using the mic."
                }
                _state.value = _state.value.copy(
                    isPreparingMic = false,
                    isListening = false,
                    isRecordingAiMic = false,
                    isTranscribing = false,
                    micLevel = 0f,
                    lastSttError = errMsg,
                    statusMessage = errMsg
                )
                if (!aiMicStopSignal.get()) {
                    onError(errMsg)
                }
                return@launch
            }

            if (_state.value.lastMicPeakLevel < 0.015f) {
                val silentMsg = "Microphone recorded silence (peak 0%). Check device mic input or speak louder."
                _state.value = _state.value.copy(
                    isPreparingMic = false,
                    isListening = false,
                    isRecordingAiMic = false,
                    isTranscribing = false,
                    micLevel = 0f,
                    lastSttError = silentMsg,
                    statusMessage = silentMsg
                )
                onError(silentMsg)
                return@launch
            }

            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = false,
                isRecordingAiMic = false,
                isTranscribing = true,
                micLevel = 0f,
                statusMessage = "Understanding your voice with HD AI..."
            )
            try {
                val transcript = withContext(Dispatchers.IO) {
                    aiService.transcribeUserSpeech(wavBytes, accent, currentLanguageMode)
                }
                _state.value = _state.value.copy(
                    isTranscribing = false,
                    partialTranscript = "",
                    statusMessage = if (transcript.isNotBlank()) "Heard: \"$transcript\"" else "No speech heard. Try again."
                )
                if (transcript.isNotBlank()) onResult(transcript)
                else onError("Didn't hear any words clearly (peak ${(_state.value.lastMicPeakLevel * 100).toInt()}%). Speak closer to the mic.")
            } catch (e: CancellationException) {
                _state.value = _state.value.copy(isTranscribing = false)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini audio transcription failed", e)
                val errMsg = e.localizedMessage ?: "Voice transcription failed. Check internet connection."
                _state.value = _state.value.copy(
                    isTranscribing = false,
                    lastSttError = errMsg,
                    statusMessage = "Voice transcription failed. Check connection or type below."
                )
                onError(errMsg)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun recordPcmAsWav(): ByteArray? = withContext(Dispatchers.IO) {
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val encoding = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, encoding)
            .coerceAtLeast(3200)

        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                channelConfig,
                encoding,
                minBuf * 2
            ).takeIf { it.state == AudioRecord.STATE_INITIALIZED }
                ?: AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    channelConfig,
                    encoding,
                    minBuf * 2
                )
        } catch (e: Exception) {
            Log.e(TAG, "AudioRecord creation failed", e)
            _state.value = _state.value.copy(
                lastSttError = "AudioRecord init failed: ${e.localizedMessage ?: "unknown error"}"
            )
            return@withContext null
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            try { recorder.release() } catch (_: Exception) {}
            _state.value = _state.value.copy(
                lastSttError = "AudioRecord could not initialize microphone hardware."
            )
            return@withContext null
        }

        val pcmStream = ByteArrayOutputStream()
        val buf = ByteArray(minBuf)
        val maxDurationBytes = sampleRate * 2 * 14 // max 14s per spoken turn
        var silenceMs = 0L
        var heardSpeech = false
        var peakLevel = 0f
        val startTime = System.currentTimeMillis()

        try {
            recorder.startRecording()
            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = true,
                isRecordingAiMic = true,
                partialTranscript = "",
                micLevel = 0f,
                lastMicPeakLevel = 0f,
                statusMessage = "HD AI Mic listening... speak now & tap Stop when done."
            )

            while (isActive && !aiMicStopSignal.get() && pcmStream.size() < maxDurationBytes) {
                val read = recorder.read(buf, 0, buf.size)
                if (read > 0) {
                    pcmStream.write(buf, 0, read)
                    var sumSq = 0.0
                    var i = 0
                    while (i + 1 < read) {
                        val sample = ((buf[i + 1].toInt() shl 8) or (buf[i].toInt() and 0xFF)).toShort().toDouble()
                        sumSq += sample * sample
                        i += 2
                    }
                    val rms = sqrt(sumSq / (read / 2).coerceAtLeast(1)) / 32768.0
                    val level = (rms * 10.0).toFloat().coerceIn(0f, 1f)
                    if (level > peakLevel) peakLevel = level
                    _state.value = _state.value.copy(
                        micLevel = level,
                        lastMicPeakLevel = peakLevel
                    )

                    // Lower speech threshold (0.04f) so quieter phone/laptop/emulator mics auto-stop smoothly
                    val chunkMs = (read / 2) * 1000L / sampleRate
                    if (level > 0.04f) {
                        heardSpeech = true
                        silenceMs = 0L
                    } else if (heardSpeech && System.currentTimeMillis() - startTime > 1200L) {
                        silenceMs += chunkMs
                        if (silenceMs >= 2200L) break
                    }
                } else {
                    delay(20L)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "AudioRecord read error", e)
            _state.value = _state.value.copy(
                lastSttError = "AudioRecord read error: ${e.localizedMessage ?: "unknown"}"
            )
        } finally {
            try { recorder.stop() } catch (_: Exception) {}
            try { recorder.release() } catch (_: Exception) {}
            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = false,
                isRecordingAiMic = false,
                micLevel = 0f
            )
        }

        val pcm = pcmStream.toByteArray()
        if (pcm.size < sampleRate / 2) return@withContext null // less than 0.25s
        return@withContext wrapPcmAsWav(pcm, sampleRate, 1, 16)
    }

    private fun wrapPcmAsWav(pcm: ByteArray, sampleRate: Int, channels: Int, bitsPerSample: Int): ByteArray {
        val totalDataLen = pcm.size + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xFF).toByte(); header[5] = ((totalDataLen shr 8) and 0xFF).toByte()
        header[6] = ((totalDataLen shr 16) and 0xFF).toByte(); header[7] = ((totalDataLen shr 24) and 0xFF).toByte()
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        header[16] = 16; header[17] = 0; header[18] = 0; header[19] = 0
        header[20] = 1; header[21] = 0 // PCM
        header[22] = channels.toByte(); header[23] = 0
        header[24] = (sampleRate and 0xFF).toByte(); header[25] = ((sampleRate shr 8) and 0xFF).toByte()
        header[26] = ((sampleRate shr 16) and 0xFF).toByte(); header[27] = ((sampleRate shr 24) and 0xFF).toByte()
        header[28] = (byteRate and 0xFF).toByte(); header[29] = ((byteRate shr 8) and 0xFF).toByte()
        header[30] = ((byteRate shr 16) and 0xFF).toByte(); header[31] = ((byteRate shr 24) and 0xFF).toByte()
        header[32] = (channels * bitsPerSample / 8).toByte(); header[33] = 0
        header[34] = bitsPerSample.toByte(); header[35] = 0
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        header[40] = (pcm.size and 0xFF).toByte(); header[41] = ((pcm.size shr 8) and 0xFF).toByte()
        header[42] = ((pcm.size shr 16) and 0xFF).toByte(); header[43] = ((pcm.size shr 24) and 0xFF).toByte()
        return header + pcm
    }

    private fun destroySpeechRecognizerOnly() {
        sttReadyWatchdogJob?.cancel()
        sttReadyWatchdogJob = null
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
        }
    }

    /**
     * Finishes the current speech capture cleanly AND triggers transcription instead of discarding:
     * - For HD AI Mic: signals the recorder loop to stop and upload WAV to Gemini STT.
     * - For Android SpeechRecognizer: calls `stopListening()` so `onResults` returns what the user said.
     */
    fun finishListening() {
        if (_state.value.isRecordingAiMic) {
            stopListening(discardAiMic = false)
            return
        }
        val recognizer = speechRecognizer
        if (recognizer != null && (_state.value.isListening || _state.value.isPreparingMic)) {
            sttReadyWatchdogJob?.cancel()
            sttReadyWatchdogJob = null
            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = false,
                micLevel = 0f,
                statusMessage = "Processing your speech..."
            )
            try {
                recognizer.stopListening()
            } catch (e: Exception) {
                Log.w(TAG, "SpeechRecognizer.stopListening failed", e)
                destroySpeechRecognizerOnly()
                pendingMicOnError?.invoke("Could not finish speech recognition. Tap HD AI Mic to retry.")
            }
            return
        }
        stopListening(discardAiMic = false)
    }

    /**
     * Stops listening cleanly. If currently recording with HD AI Mic and `discardAiMic = false`,
     * it finishes recording and sends the audio directly to Gemini for transcription!
     */
    fun stopListening(discardAiMic: Boolean = false) {
        destroySpeechRecognizerOnly()
        if (_state.value.isRecordingAiMic) {
            aiMicStopSignal.set(true)
            if (discardAiMic) {
                aiMicJob?.cancel()
                aiMicJob = null
                _state.value = _state.value.copy(
                    isPreparingMic = false,
                    isListening = false,
                    isRecordingAiMic = false,
                    isTranscribing = false,
                    micLevel = 0f,
                    partialTranscript = ""
                )
            }
        } else {
            if (discardAiMic) {
                aiMicJob?.cancel()
                aiMicJob = null
            }
            _state.value = _state.value.copy(
                isPreparingMic = false,
                isListening = false,
                micLevel = 0f
            )
        }
    }

    fun release() {
        stopListening(discardAiMic = true)
        stopSpeaking()
        scope.cancel()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    companion object {
        private const val TAG = "VoiceEngine"
    }
}
