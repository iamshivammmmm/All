package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.StopCircle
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.UiState
import com.example.data.model.AccentComparisonItem
import com.example.data.model.AccentOption
import com.example.data.model.PersonaCatalog
import com.example.data.model.SpeechSpeed
import com.example.ui.components.AudioStatusBanner
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.components.SpeakingWaveIndicator
import com.example.voice.BilingualVoiceCatalog
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguageMode
import com.example.voice.VoiceSupportInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceStudioScreen(
    selectedAccent: AccentOption,
    selectedSpeed: SpeechSpeed,
    selectedLanguageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH,
    selectedNeuralVoice: String = BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    onSelectAccent: (AccentOption) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onSelectLanguageMode: (VoiceLanguageMode) -> Unit = {},
    onSelectNeuralVoice: (String) -> Unit = {},
    onOpenComparison: () -> Unit,
    onOpenPronunciation: () -> Unit,
    onOpenVoiceLab: () -> Unit = {}
) {
    val previewVoiceName = if (selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
        BilingualVoiceCatalog.DEFAULT_VOICE_NAME
    } else {
        selectedNeuralVoice
    }
    val sampleLine = when (selectedLanguageMode) {
        VoiceLanguageMode.HINDI_ONLY -> BilingualVoiceCatalog.SAMPLE_HINDI
        VoiceLanguageMode.HINGLISH, VoiceLanguageMode.AUTO -> BilingualVoiceCatalog.SAMPLE_HINGLISH
        VoiceLanguageMode.ENGLISH_ONLY -> BilingualVoiceCatalog.SAMPLE_ENGLISH
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Voice & Accent Studio", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Natural Hindi (hi-IN) + Indian English (en-IN) female neural voice powered by Gemini 3.1 Flash TTS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            AudioStatusBanner(
                message = voiceState.statusMessage,
                isSpeaking = voiceState.isSpeaking
            )
        }

        // Major Modes
        item {
            PersonaCard(
                onClick = onOpenComparison,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().testTag("open_accent_comparison_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("5-Accent Comparison Mode", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Play the exact same sentence in Indian, British, American, Australian & Neutral English.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                }
            }
        }

        item {
            PersonaCard(
                onClick = onOpenPronunciation,
                modifier = Modifier.fillMaxWidth().testTag("open_pronunciation_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pronunciation Practice", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Listen, speak aloud, view speech transcript & get honest AI coaching on stress and clarity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                }
            }
        }

        // Bilingual Hindi / English / Hinglish Voice Quality Lab CTA
        item {
            PersonaCard(
                onClick = onOpenVoiceLab,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth().testTag("open_bilingual_voice_lab_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hindi / Hinglish / English Voice Lab", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Test the 3 official sample sentences & compare 6 female neural voices side-by-side.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                }
            }
        }

        // Conversation & Voice Language Mode Selector
        item {
            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Voice & Conversation Language", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        VoiceLanguageMode.entries.forEach { mode ->
                            FilterChip(
                                selected = mode == selectedLanguageMode,
                                onClick = { onSelectLanguageMode(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("studio_lang_chip_${mode.key.lowercase()}")
                            )
                        }
                    }
                    Text(
                        selectedLanguageMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Neural Female Voice Selector
        item {
            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tutor Female Neural Voices", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE,
                            onClick = { onSelectNeuralVoice(BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) },
                            label = { Text("Unique Per Tutor (Default)") },
                            modifier = Modifier.testTag("studio_voice_chip_per_tutor")
                        )
                        BilingualVoiceCatalog.femaleVoices.forEach { vp ->
                            FilterChip(
                                selected = vp.voiceName == selectedNeuralVoice,
                                onClick = { onSelectNeuralVoice(vp.voiceName) },
                                label = { Text(vp.voiceName) },
                                modifier = Modifier.testTag("studio_voice_chip_${vp.voiceName.lowercase()}")
                            )
                        }
                    }
                    if (selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
                        Text(
                            BilingualVoiceCatalog.tutorVoiceSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val activeProfile = BilingualVoiceCatalog.femaleVoices.firstOrNull { it.voiceName == selectedNeuralVoice }
                        if (activeProfile != null) {
                            Text(
                                "${activeProfile.tone} • Best for: ${activeProfile.bestFor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Accent Selector
        item {
            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select Accent", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    AccentOption.entries.forEach { accent ->
                        val isSelected = accent == selectedAccent
                        val isInstalled = accent in voiceState.availableAccents
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectAccent(accent) }
                                .testTag("accent_option_${accent.key.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        accent.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(accent.label, style = MaterialTheme.typography.titleSmall)
                                        if (!isInstalled && voiceState.isTtsReady) {
                                            Text(
                                                "fallback voice",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    Text(
                                        accent.regionNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        voiceEngine.speakTutorVoice(
                                            text = BilingualVoiceCatalog.SAMPLE_ENGLISH,
                                            voiceName = previewVoiceName,
                                            stylePrompt = "Speak clearly in a warm, natural young adult female voice.",
                                            accent = accent,
                                            speed = selectedSpeed,
                                            languageModeOverride = VoiceLanguageMode.ENGLISH_ONLY,
                                            exactVoiceOverride = true
                                        )
                                    }
                                ) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Preview ${accent.label}")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Speech Speed Selector
        item {
            PersonaCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Voice Speed", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpeechSpeed.entries.forEach { sp ->
                            FilterChip(
                                selected = sp == selectedSpeed,
                                onClick = { onSelectSpeed(sp) },
                                label = { Text(sp.label) },
                                modifier = Modifier.testTag("speed_chip_${sp.key.lowercase()}")
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                voiceEngine.speakTutorVoice(
                                    text = sampleLine,
                                    voiceName = previewVoiceName,
                                    stylePrompt = "Speak clearly in a warm, natural young adult female Indian tutor voice.",
                                    accent = selectedAccent,
                                    speed = selectedSpeed,
                                    languageModeOverride = selectedLanguageMode,
                                    exactVoiceOverride = true
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Preview Selected")
                        }
                        if (voiceState.isSpeaking) {
                            OutlinedButton(
                                onClick = { voiceEngine.stopSpeaking() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Outlined.StopCircle, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Stop")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccentComparisonScreen(
    speed: SpeechSpeed,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    onBack: () -> Unit,
    onRecordDrill: (AccentComparisonItem, AccentOption) -> Unit
) {
    BackHandler {
        voiceEngine.stopSpeaking()
        onBack()
    }
    val scope = rememberCoroutineScope()
    var selectedItem by remember { mutableStateOf(PersonaCatalog.accentComparisonItems.first()) }
    var playingAccent by remember { mutableStateOf<AccentOption?>(null) }
    var isSequentialPlaying by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = "Accent Comparison",
            subtitle = "Same sentence across 5 accents",
            onBack = {
                isSequentialPlaying = false
                voiceEngine.stopSpeaking()
                onBack()
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AudioStatusBanner(message = voiceState.statusMessage, isSpeaking = voiceState.isSpeaking)
            }

            // Sentence Picker
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Pick a Practice Sentence", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        PersonaCatalog.accentComparisonItems.forEach { item ->
                            val isChosen = item.id == selectedItem.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedItem = item }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(item.text, style = MaterialTheme.typography.bodyMedium)
                                    Text(item.hindiMeaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Active Reference Card
            item {
                PersonaCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("IDENTICAL WRITTEN SENTENCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                        Text("\"${selectedItem.text}\"", style = MaterialTheme.typography.titleLarge)
                        Text("Focus words: ${selectedItem.focusWords}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    isSequentialPlaying = true
                                    scope.launch {
                                        for (acc in AccentOption.entries) {
                                            if (!isSequentialPlaying) break
                                            playingAccent = acc
                                            val doneSignal = kotlinx.coroutines.CompletableDeferred<Unit>()
                                            voiceEngine.speak(
                                                text = selectedItem.text,
                                                accent = acc,
                                                speed = speed,
                                                onDone = { doneSignal.complete(Unit) }
                                            )
                                            onRecordDrill(selectedItem, acc)
                                            doneSignal.await()
                                            delay(450L)
                                        }
                                        playingAccent = null
                                        isSequentialPlaying = false
                                    }
                                },
                                enabled = !isSequentialPlaying,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("play_all_accents_button")
                            ) {
                                Icon(Icons.Outlined.PlayArrow, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSequentialPlaying) "Playing 5/5..." else "Play All 5 Sequentially")
                            }
                            if (isSequentialPlaying || voiceState.isSpeaking) {
                                OutlinedButton(
                                    onClick = {
                                        isSequentialPlaying = false
                                        playingAccent = null
                                        voiceEngine.stopSpeaking()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Stop")
                                }
                            }
                        }
                    }
                }
            }

            // All 5 Accent Comparison Cards
            items(AccentOption.entries) { accent ->
                val isPlaying = playingAccent == accent && voiceState.isSpeaking
                val installed = accent in voiceState.availableAccents
                PersonaCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        accent.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(accent.label, style = MaterialTheme.typography.titleSmall)
                                if (!installed && voiceState.isTtsReady) {
                                    Text(
                                        "(fallback)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isPlaying) SpeakingWaveIndicator(isActive = true)
                                IconButton(
                                    onClick = {
                                        isSequentialPlaying = false
                                        playingAccent = accent
                                        voiceEngine.speak(
                                            text = selectedItem.text,
                                            accent = accent,
                                            speed = speed,
                                            languageMode = VoiceLanguageMode.ENGLISH_ONLY,
                                            onDone = { playingAccent = null }
                                        )
                                        onRecordDrill(selectedItem, accent)
                                    }
                                ) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = "Play ${accent.label}")
                                }
                            }
                        }
                        Text(
                            selectedItem.accentNotes[accent].orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PronunciationPracticeScreen(
    selectedAccent: AccentOption,
    speed: SpeechSpeed,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    feedbackState: UiState<String>,
    onBack: () -> Unit,
    onAnalyzeTranscript: (String, String, AccentOption) -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler {
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening()
        onBack()
    }
    val context = LocalContext.current
    var selectedItem by remember { mutableStateOf(PersonaCatalog.accentComparisonItems.first()) }
    var capturedTranscript by remember { mutableStateOf("") }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceEngine.startListening(
                accent = selectedAccent,
                onResult = { spoken -> capturedTranscript = spoken },
                onError = onNotify
            )
        } else {
            onNotify("Microphone permission denied. You can type what you practiced below.")
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(
            title = "Pronunciation Practice",
            subtitle = "Target: ${selectedAccent.label}",
            onBack = {
                voiceEngine.stopSpeaking()
                voiceEngine.stopListening()
                onBack()
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AudioStatusBanner(message = voiceState.statusMessage, isSpeaking = voiceState.isSpeaking)
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("1. Reference Sentence", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text("\"${selectedItem.text}\"", style = MaterialTheme.typography.titleLarge)
                        Text(selectedItem.hindiMeaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "Focus: ${selectedItem.focusWords} • ${selectedItem.accentNotes[selectedAccent].orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { voiceEngine.speak(selectedItem.text, selectedAccent, SpeechSpeed.SLOW) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Outlined.VolumeUp, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Listen Slow")
                            }
                            OutlinedButton(
                                onClick = { voiceEngine.speak(selectedItem.text, selectedAccent, speed) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Normal")
                            }
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("2. Repeat & Capture Transcript", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Note: Audio is processed by your device speech recognizer only and never stored by Persona AI. Feedback is transcript-based (not an acoustic pitch score).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val micActive = voiceState.isListening || voiceState.isRecordingAiMic
                        Button(
                            onClick = {
                                if (voiceState.isRecordingAiMic) {
                                    voiceEngine.stopListening(discardAiMic = false)
                                } else if (voiceState.isListening) {
                                    voiceEngine.stopListening(discardAiMic = true)
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        voiceEngine.startListening(
                                            accent = selectedAccent,
                                            onResult = { spoken -> capturedTranscript = spoken },
                                            onError = onNotify
                                        )
                                    } else {
                                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pronunciation_mic_button")
                        ) {
                            Icon(if (micActive) Icons.Outlined.MicOff else Icons.Outlined.Mic, null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                when {
                                    voiceState.isTranscribing -> "Transcribing..."
                                    micActive -> "Listening... Tap to Stop"
                                    else -> "Speak Sentence Now"
                                }
                            )
                        }

                        OutlinedTextField(
                            value = capturedTranscript,
                            onValueChange = { capturedTranscript = it },
                            label = { Text("Captured speech (or type fallback)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = { onAnalyzeTranscript(selectedItem.text, capturedTranscript, selectedAccent) },
                            enabled = capturedTranscript.isNotBlank() && feedbackState !is UiState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            if (feedbackState is UiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(Modifier.width(8.dp))
                                Text("Analyzing...")
                            } else {
                                Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Get Honest AI Pronunciation Tips")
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
                                Text(feedbackState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                            else -> Unit
                        }
                    }
                }
            }

            item {
                Text("Switch Practice Sentence", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PersonaCatalog.accentComparisonItems.forEach { item ->
                        PersonaCard(
                            onClick = {
                                selectedItem = item
                                capturedTranscript = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(item.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(item.text, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
