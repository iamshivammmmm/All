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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.voice.BilingualVoiceCatalog
import com.example.voice.VoiceLanguageMode
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.ai.ChatTurn
import com.example.data.model.AccentOption
import com.example.data.model.PersonaCatalog
import com.example.data.model.SpeechSpeed
import com.example.ui.components.AiCharacterDisclosureChip
import com.example.ui.components.FaceToFaceTutorStage
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.components.TutorPortraitAvatar
import com.example.ui.components.tutorAccentColor
import com.example.voice.VoiceEngine
import com.example.voice.VoiceSupportInfo

@Composable
fun TutorsDirectoryScreen(
    preferredTutorId: String,
    onSelectTutorProfile: (String) -> Unit,
    onStartChat: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "AI Tutors",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Choose a specialist coach for English, communication, personal growth, or business fluency.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AiCharacterDisclosureChip()
            }
        }

        items(PersonaCatalog.tutors, key = { it.id }) { tutor ->
            val accent = tutorAccentColor(tutor.id)
            PersonaCard(
                onClick = { onSelectTutorProfile(tutor.id) },
                modifier = Modifier.fillMaxWidth().testTag("tutor_card_${tutor.id}")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TutorPortraitAvatar(
                            portraitRes = tutor.portraitRes,
                            tutorId = tutor.id,
                            contentDescription = "${tutor.name}, ${tutor.roleTitle}",
                            size = 72.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(tutor.name, style = MaterialTheme.typography.titleLarge)
                                if (tutor.id == preferredTutorId) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            "Default",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(tutor.roleTitle, style = MaterialTheme.typography.labelLarge, color = accent)
                            Text(
                                tutor.shortTagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onStartChat(tutor.id, tutor.defaultScenario) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start Session")
                        }
                        OutlinedButton(
                            onClick = { onSelectTutorProfile(tutor.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Profile")
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Conversation Scenarios",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(PersonaCatalog.scenarios, key = { it.id }) { scenario ->
            PersonaCard(
                onClick = { onStartChat(scenario.recommendedTutorId, scenario.title) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(scenario.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            scenario.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        scenario.level.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutorProfileScreen(
    tutorId: String,
    isDefault: Boolean,
    accent: AccentOption,
    speed: SpeechSpeed,
    voiceEngine: VoiceEngine,
    onBack: () -> Unit,
    onSetDefault: () -> Unit,
    onStartChat: (String, String) -> Unit,
    onOpenLoveGuruAcademy: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val tutor = PersonaCatalog.tutorById(tutorId)
    val previewPainter = if (LocalInspectionMode.current) painterResource(tutor.portraitRes) else null
    val relatedScenarios = PersonaCatalog.scenarios.filter { it.recommendedTutorId == tutor.id }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        PersonaSubTopBar(title = tutor.name, subtitle = tutor.roleTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = tutor.portraitRes,
                        contentDescription = "${tutor.name} portrait",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                    AiCharacterDisclosureChip(
                        modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(tutor.name, style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${tutor.roleTitle} • ${tutor.ageLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = tutorAccentColor(tutor.id)
                    )
                    Text(tutor.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (tutor.id == "loveguru") {
                item {
                    LoveGuruEducationalBanner()
                }
                if (onOpenLoveGuruAcademy != null) {
                    item {
                        Button(
                            onClick = onOpenLoveGuruAcademy,
                            shape = RoundedCornerShape(14.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = tutorAccentColor("loveguru")
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("tutor_profile_open_loveguru_hub")
                        ) {
                            Text("Open Relationship & Social Skills Academy")
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onStartChat(tutor.id, tutor.defaultScenario) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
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
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Outlined.VolumeUp, contentDescription = "Hear realistic female voice", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Voice")
                    }
                }
            }

            if (!isDefault) {
                item {
                    OutlinedButton(
                        onClick = onSetDefault,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Set ${tutor.name} as My Default Tutor")
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Personality & Teaching Style", style = MaterialTheme.typography.titleSmall)
                        Text(tutor.personality, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(tutor.teachingStyle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Specialties", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tutor.specialties.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    skill,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Recommended Scenarios", style = MaterialTheme.typography.titleSmall)
                    relatedScenarios.forEach { sc ->
                        PersonaCard(
                            onClick = { onStartChat(tutor.id, sc.title) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(sc.title, style = MaterialTheme.typography.titleSmall)
                                Text(sc.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveConversationScreen(
    tutorId: String,
    scenarioTitle: String,
    accent: AccentOption,
    speed: SpeechSpeed,
    languageMode: VoiceLanguageMode = VoiceLanguageMode.HINGLISH,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    turns: List<ChatTurn>,
    streamingText: String,
    isLoading: Boolean,
    errorMessage: String?,
    sessionSummary: String?,
    onBack: () -> Unit,
    onSendMessage: (String, VoiceLanguageMode, ((String) -> Unit)?) -> Unit,
    onEndSession: (Int) -> Unit,
    onSelectAccent: (AccentOption) -> Unit = {},
    onSelectSpeed: (SpeechSpeed) -> Unit = {},
    onSelectLanguageMode: (VoiceLanguageMode) -> Unit = {},
    onClearSummary: () -> Unit = {},
    onNotify: (String) -> Unit
) {
    BackHandler {
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening(discardAiMic = true)
        onBack()
    }
    val context = LocalContext.current
    val tutor = PersonaCatalog.tutorById(tutorId)
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var autoSpeak by remember { mutableStateOf(true) }
    var liveCallMode by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }
    var greetedTurnId by remember { mutableStateOf<String?>(null) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }

    val timerLabel = remember(elapsedSeconds) {
        val m = elapsedSeconds / 60
        val s = elapsedSeconds % 60
        "%02d:%02d".format(m, s)
    }

    LaunchedEffect(showSummaryDialog) {
        while (!showSummaryDialog) {
            kotlinx.coroutines.delay(1000L)
            elapsedSeconds++
        }
    }

    val startUserMic: (Boolean) -> Unit
    var pendingPreferAiMic by remember { mutableStateOf(false) }

    val speakCallback: (String) -> Unit = { reply ->
        if (autoSpeak) {
            voiceEngine.speakTutorVoice(
                text = reply,
                voiceName = tutor.geminiVoiceName,
                stylePrompt = tutor.voiceStylePrompt,
                accent = accent,
                speed = speed
            )
        }
    }

    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceEngine.startListening(
                accent = accent,
                onResult = { spoken ->
                    inputText = ""
                    onSendMessage(spoken, languageMode, speakCallback)
                },
                onError = onNotify,
                preferAiMic = pendingPreferAiMic
            )
        } else {
            onNotify("Microphone permission denied. You can continue typing below.")
        }
    }

    startUserMic = { preferAi ->
        pendingPreferAiMic = preferAi
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            voiceEngine.startListening(
                accent = accent,
                onResult = { spoken ->
                    inputText = ""
                    onSendMessage(spoken, languageMode, speakCallback)
                },
                onError = onNotify,
                preferAiMic = preferAi
            )
        } else {
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Automatically speak the tutor's opening greeting face-to-face when entering the call
    LaunchedEffect(turns.firstOrNull()?.id, autoSpeak) {
        val firstTurn = turns.firstOrNull()
        if (autoSpeak && firstTurn != null && !firstTurn.isUser && turns.size == 1 && greetedTurnId != firstTurn.id) {
            greetedTurnId = firstTurn.id
            voiceEngine.speakTutorVoice(
                text = firstTurn.text,
                voiceName = tutor.geminiVoiceName,
                stylePrompt = tutor.voiceStylePrompt,
                accent = accent,
                speed = speed
            )
        }
    }

    // Hands-free Live Call continuation: once tutor stops speaking and it's the user's turn, open mic
    val lastTurnIsBot = turns.lastOrNull()?.isUser == false
    LaunchedEffect(liveCallMode, voiceState.isSpeaking, voiceState.isSynthesizing, isLoading, turns.size) {
        if (liveCallMode && lastTurnIsBot && !isLoading && !voiceState.isSpeaking && !voiceState.isSynthesizing &&
            !voiceState.isListening && !voiceState.isRecordingAiMic && !voiceState.isTranscribing &&
            greetedTurnId != null && turns.size > 1
        ) {
            kotlinx.coroutines.delay(450L)
            if (liveCallMode && !voiceState.isSpeaking && !voiceState.isListening && !voiceState.isRecordingAiMic && !isLoading) {
                startUserMic(pendingPreferAiMic)
            }
        }
    }

    LaunchedEffect(turns.size, streamingText) {
        val totalItems = turns.size + (if (streamingText.isNotEmpty()) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(sessionSummary) {
        if (!sessionSummary.isNullOrBlank()) showSummaryDialog = true
    }

    if (showSummaryDialog && !sessionSummary.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = {
                showSummaryDialog = false
                onClearSummary()
            },
            title = { Text("Speaking Feedback Report") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Duration: $timerLabel • Tutor: ${tutor.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(sessionSummary, style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(
                        onClick = {
                            voiceEngine.speakTutorVoice(
                                text = sessionSummary,
                                voiceName = tutor.geminiVoiceName,
                                stylePrompt = tutor.voiceStylePrompt,
                                accent = accent,
                                speed = speed
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Listen to Report")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showSummaryDialog = false
                    onClearSummary()
                    onBack()
                }) {
                    Text("Done")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSummaryDialog = false
                    onClearSummary()
                }) {
                    Text("Keep Talking")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = tutor.name,
            subtitle = "$scenarioTitle • $timerLabel",
            onBack = {
                voiceEngine.stopSpeaking()
                voiceEngine.stopListening()
                onBack()
            },
            trailing = {
                IconButton(onClick = { autoSpeak = !autoSpeak; if (!autoSpeak) voiceEngine.stopSpeaking() }) {
                    Icon(
                        if (autoSpeak) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                        contentDescription = if (autoSpeak) "Mute tutor voice" else "Enable tutor voice"
                    )
                }
                IconButton(
                    onClick = { onEndSession(elapsedSeconds) },
                    enabled = !isLoading,
                    modifier = Modifier.testTag("end_session_button")
                ) {
                    Icon(Icons.Outlined.Summarize, contentDescription = "End and get feedback report")
                }
            }
        )

        val latestTutorLine = streamingText.ifBlank {
            turns.lastOrNull { !it.isUser }?.text.orEmpty()
        }
        FaceToFaceTutorStage(
            tutor = tutor,
            voiceState = voiceState,
            isThinking = isLoading,
            latestSubtitle = latestTutorLine,
            onStopSpeaking = { voiceEngine.stopSpeaking() },
            onPauseResume = {
                if (voiceState.isPaused) voiceEngine.resumeSpeaking() else voiceEngine.pauseSpeaking()
            },
            onUnmute = { voiceEngine.unmuteAndRaiseVolume() },
            sessionTimerLabel = timerLabel,
            stageHeight = 270.dp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Compact live Language Mode (Hindi/Hinglish/English/Auto), Accent & Speed controls
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(VoiceLanguageMode.entries) { mode ->
                FilterChip(
                    selected = mode == languageMode,
                    onClick = { onSelectLanguageMode(mode) },
                    label = { Text(mode.shortLabel, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp).testTag("live_lang_chip_${mode.key.lowercase()}")
                )
            }
            items(AccentOption.entries) { opt ->
                FilterChip(
                    selected = opt == accent,
                    onClick = { onSelectAccent(opt) },
                    label = { Text(opt.shortLabel, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.height(48.dp)
                )
            }
            items(SpeechSpeed.entries) { sp ->
                FilterChip(
                    selected = sp == speed,
                    onClick = { onSelectSpeed(sp) },
                    label = {
                        Text(
                            when (sp) {
                                SpeechSpeed.SLOW -> "0.8x"
                                SpeechSpeed.NORMAL -> "1.0x"
                                SpeechSpeed.FAST -> "1.2x"
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        if (voiceState.statusMessage.isNotBlank() &&
            (voiceState.isDeviceMuted || voiceState.isRecordingAiMic || voiceState.isTranscribing || voiceState.usingFallbackVoice || !voiceState.isNetworkConnected)
        ) {
            Text(
                text = voiceState.statusMessage,
                style = MaterialTheme.typography.labelSmall,
                color = if (voiceState.isDeviceMuted || !voiceState.isNetworkConnected) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
        }

        // Messages / Subtitles Stream
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(turns, key = { it.id }) { turn ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (turn.isUser) 18.dp else 4.dp,
                            bottomEnd = if (turn.isUser) 4.dp else 18.dp
                        ),
                        color = if (turn.isUser) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = turn.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (turn.isUser) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else MaterialTheme.colorScheme.onSurface
                            )
                            if (!turn.isUser) {
                                val difficultWords = remember(turn.text) {
                                    BilingualVoiceCatalog.extractDifficultWords(turn.text)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (difficultWords.isNotEmpty()) "Tap word to hear slowly:" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(
                                            onClick = {
                                                voiceEngine.speakTutorVoice(
                                                    text = turn.text,
                                                    voiceName = tutor.geminiVoiceName,
                                                    stylePrompt = tutor.voiceStylePrompt,
                                                    accent = accent,
                                                    speed = SpeechSpeed.SLOW
                                                )
                                            }
                                        ) {
                                            Icon(
                                                Icons.Outlined.SlowMotionVideo,
                                                contentDescription = "Replay sentence slowly",
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                voiceEngine.speakTutorVoice(
                                                    text = turn.text,
                                                    voiceName = tutor.geminiVoiceName,
                                                    stylePrompt = tutor.voiceStylePrompt,
                                                    accent = accent,
                                                    speed = speed
                                                )
                                            }
                                        ) {
                                            Icon(
                                                Icons.Outlined.VolumeUp,
                                                contentDescription = "Replay tutor line",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                if (difficultWords.isNotEmpty()) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(difficultWords) { word ->
                                            AssistChip(
                                                onClick = {
                                                    voiceEngine.speakWordSlowly(
                                                        word = word,
                                                        accent = accent,
                                                        voiceName = voiceEngine.resolveEffectiveVoiceName(tutor.geminiVoiceName)
                                                    )
                                                },
                                                label = { Text(word, style = MaterialTheme.typography.labelSmall) },
                                                modifier = Modifier.height(48.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (streamingText.isNotBlank()) {
                item(key = "streaming") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Text(
                            text = streamingText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else if (isLoading) {
                item(key = "loading") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("${tutor.name} is replying...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item(key = "error") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick Supernova-style voice coaching chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AssistChip(
                    onClick = {
                        liveCallMode = !liveCallMode
                        if (liveCallMode && !voiceState.isSpeaking && !voiceState.isListening && !voiceState.isRecordingAiMic) {
                            startUserMic(false)
                        }
                        if (!liveCallMode) voiceEngine.stopListening(discardAiMic = true)
                    },
                    label = { Text(if (liveCallMode) "Live Call: ON" else "Live Call") },
                    leadingIcon = {
                        Icon(
                            if (liveCallMode) Icons.Outlined.StopCircle else Icons.Outlined.Mic,
                            null,
                            Modifier.size(16.dp),
                            tint = if (liveCallMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.testTag("live_call_toggle_chip")
                )
            }
            item {
                AssistChip(
                    onClick = { startUserMic(true) },
                    label = { Text("HD AI Mic") },
                    leadingIcon = { Icon(Icons.Outlined.Mic, null, Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("hd_ai_mic_chip")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        onSendMessage(
                            "Please explain your last response simply in Hindi.",
                            VoiceLanguageMode.HINDI_ONLY,
                            speakCallback
                        )
                    },
                    label = { Text("Explain in Hindi") },
                    leadingIcon = { Icon(Icons.Outlined.Translate, null, Modifier.size(16.dp)) }
                )
            }
            item {
                AssistChip(
                    onClick = {
                        val lastBot = turns.lastOrNull { !it.isUser }?.text
                        if (!lastBot.isNullOrBlank()) {
                            voiceEngine.speakTutorVoice(
                                text = lastBot,
                                voiceName = tutor.geminiVoiceName,
                                stylePrompt = tutor.voiceStylePrompt,
                                accent = accent,
                                speed = SpeechSpeed.SLOW
                            )
                        }
                    },
                    label = { Text("Repeat slowly") },
                    leadingIcon = { Icon(Icons.Outlined.SlowMotionVideo, null, Modifier.size(16.dp)) }
                )
            }
            item {
                AssistChip(
                    onClick = {
                        val lastBot = turns.lastOrNull { !it.isUser }?.text
                        if (!lastBot.isNullOrBlank()) {
                            voiceEngine.speakTutorVoice(
                                text = lastBot,
                                voiceName = tutor.geminiVoiceName,
                                stylePrompt = tutor.voiceStylePrompt,
                                accent = accent,
                                speed = speed
                            )
                        }
                    },
                    label = { Text("Repeat") },
                    leadingIcon = { Icon(Icons.Outlined.Replay, null, Modifier.size(16.dp)) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Voice & Text Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val micActive = voiceState.isListening || voiceState.isRecordingAiMic
                FilledIconButton(
                    onClick = {
                        if (voiceState.isRecordingAiMic) {
                            // Finish recording and send audio directly to Gemini transcription!
                            voiceEngine.stopListening(discardAiMic = false)
                        } else if (voiceState.isListening) {
                            voiceEngine.stopListening(discardAiMic = true)
                        } else if (voiceState.isSpeaking) {
                            voiceEngine.stopSpeaking()
                            startUserMic(false)
                        } else {
                            startUserMic(false)
                        }
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (micActive) MaterialTheme.colorScheme.error else tutorAccentColor(tutor.id),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.size(52.dp).testTag("chat_mic_button")
                ) {
                    Icon(
                        if (micActive) Icons.Outlined.StopCircle else Icons.Outlined.Mic,
                        contentDescription = if (micActive) "Stop and send voice" else "Speak through microphone"
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Type or tap mic to speak...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f).testTag("chat_input_field")
                )

                FilledIconButton(
                    onClick = {
                        val toSend = inputText.trim()
                        if (toSend.isNotEmpty()) {
                            inputText = ""
                            onSendMessage(toSend, languageMode, speakCallback)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                }
            }
        }
    }
}
