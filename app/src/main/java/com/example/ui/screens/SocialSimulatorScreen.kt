package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ai.ChatTurn
import com.example.core.UiState
import com.example.data.model.AccentOption
import com.example.data.model.LoveGuruContent
import com.example.data.model.SpeechSpeed
import com.example.ui.components.AudioStatusBanner
import com.example.ui.components.FaceToFaceTutorStage
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.ui.theme.LoveGuruAccent
import com.example.voice.VoiceEngine
import com.example.voice.VoiceSupportInfo

@Composable
fun SocialSimulatorScreen(
    scenarioId: String,
    accent: AccentOption,
    speed: SpeechSpeed,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    turns: List<ChatTurn>,
    streamingText: String,
    isLoading: Boolean,
    errorMessage: String?,
    feedbackState: UiState<String>,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onSendMessage: (String, ((String) -> Unit)?) -> Unit,
    onRequestFeedback: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler {
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening()
        onBack()
    }

    val context = LocalContext.current
    val tutor = LoveGuruContent.tutor
    val scenario = remember(scenarioId) {
        LoveGuruContent.simulatorScenarios.firstOrNull { it.id == scenarioId }
            ?: LoveGuruContent.simulatorScenarios.first()
    }

    var draftText by remember { mutableStateOf("") }
    var autoSpeak by remember { mutableStateOf(true) }
    var greetedTurnId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val speakLine: (String) -> Unit = { reply ->
        voiceEngine.speakTutorVoice(
            text = reply,
            voiceName = tutor.geminiVoiceName,
            stylePrompt = tutor.voiceStylePrompt,
            accent = accent,
            speed = speed
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceEngine.startListening(
                accent = accent,
                onResult = { spoken ->
                    onSendMessage(spoken) { reply -> if (autoSpeak) speakLine(reply) }
                },
                onError = onNotify
            )
        } else {
            onNotify("Microphone permission denied. You can continue practicing with text input.")
        }
    }

    // Automatically speak opening peer/coach line when entering the simulator
    LaunchedEffect(turns.firstOrNull()?.id, autoSpeak) {
        val firstTurn = turns.firstOrNull()
        if (autoSpeak && firstTurn != null && !firstTurn.isUser && turns.size == 1 && greetedTurnId != firstTurn.id) {
            greetedTurnId = firstTurn.id
            speakLine(firstTurn.text)
        }
    }

    LaunchedEffect(turns.size, streamingText.length, feedbackState) {
        val total = turns.size + (if (streamingText.isNotBlank()) 1 else 0) + (if (feedbackState !is UiState.Idle) 1 else 0)
        if (total > 0) listState.animateScrollToItem((total - 1).coerceAtLeast(0))
    }

    val latestCoachSubtitle = streamingText.ifBlank {
        turns.lastOrNull { !it.isUser }?.text.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = scenario.title,
            subtitle = "${scenario.peerName} • ${scenario.peerContext}",
            onBack = {
                voiceEngine.stopSpeaking()
                voiceEngine.stopListening()
                onBack()
            },
            trailing = {
                IconButton(
                    onClick = {
                        voiceEngine.stopSpeaking()
                        onReset()
                    },
                    modifier = Modifier.testTag("social_sim_reset_button")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Restart scenario")
                }
            }
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FaceToFaceTutorStage(
                tutor = tutor,
                voiceState = voiceState,
                isThinking = isLoading,
                latestSubtitle = latestCoachSubtitle,
                onStopSpeaking = { voiceEngine.stopSpeaking() },
                onUnmute = { voiceEngine.unmuteAndRaiseVolume() },
                stageHeight = 225.dp
            )

            LoveGuruEducationalBanner(text = scenario.safetyNote)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeechSpeed.entries.forEach { sp ->
                    FilterChip(
                        selected = speed == sp,
                        onClick = { onSelectSpeed(sp) },
                        label = {
                            Text(
                                when (sp) {
                                    SpeechSpeed.SLOW -> "Slow"
                                    SpeechSpeed.NORMAL -> "Normal"
                                    SpeechSpeed.FAST -> "Fast"
                                }
                            )
                        },
                        modifier = Modifier.height(48.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                FilterChip(
                    selected = autoSpeak,
                    onClick = {
                        autoSpeak = !autoSpeak
                        if (!autoSpeak) voiceEngine.stopSpeaking()
                    },
                    label = { Text(if (autoSpeak) "Voice On" else "Text Only") },
                    modifier = Modifier.height(48.dp)
                )
            }

            if (voiceState.usingFallbackVoice && voiceState.isSpeaking) {
                AudioStatusBanner(message = voiceState.statusMessage, isSpeaking = true)
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(turns, key = { it.id }) { turn ->
                SimBubble(
                    speakerLabel = if (turn.isUser) "You" else scenario.peerName,
                    text = turn.text,
                    isUser = turn.isUser,
                    onReplay = { speakLine(turn.text) }
                )
            }

            if (streamingText.isNotBlank()) {
                item(key = "streaming") {
                    SimBubble(speakerLabel = scenario.peerName, text = streamingText, isUser = false, onReplay = null)
                }
            }

            if (isLoading && streamingText.isBlank()) {
                item(key = "loading") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = LoveGuruAccent)
                        Text("${scenario.peerName} is responding...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item(key = "error") {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            if (feedbackState !is UiState.Idle) {
                item(key = "feedback_card") {
                    PersonaCard(
                        containerColor = LoveGuruAccent.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth().testTag("social_sim_feedback_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = LoveGuruAccent, modifier = Modifier.size(20.dp))
                                Text(
                                    "Anna's Communication Feedback",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LoveGuruAccent
                                )
                            }
                            when (feedbackState) {
                                UiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = LoveGuruAccent)
                                    Text("Anna is reviewing your conversation...", style = MaterialTheme.typography.bodySmall)
                                }
                                is UiState.Success -> {
                                    Text(feedbackState.data, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Surface(
                                        onClick = { speakLine(feedbackState.data) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, LoveGuruAccent.copy(alpha = 0.5f)),
                                        color = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Outlined.VolumeUp, contentDescription = null, tint = LoveGuruAccent, modifier = Modifier.size(18.dp))
                                            Text("Listen to Anna's Feedback", style = MaterialTheme.typography.labelLarge, color = LoveGuruAccent)
                                        }
                                    }
                                }
                                is UiState.Error -> Text(feedbackState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                UiState.Idle -> Unit
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        voiceEngine.stopSpeaking()
                        onRequestFeedback()
                    },
                    enabled = !isLoading && feedbackState !is UiState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LoveGuruAccent),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("social_sim_feedback_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Get Anna's Feedback & Save")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val micActive = voiceState.isListening || voiceState.isRecordingAiMic
                    FilledIconButton(
                        onClick = {
                            if (voiceState.isRecordingAiMic) {
                                voiceEngine.stopListening(discardAiMic = false)
                            } else if (voiceState.isListening) {
                                voiceEngine.stopListening(discardAiMic = true)
                            } else if (voiceState.isSpeaking) {
                                voiceEngine.stopSpeaking()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    voiceEngine.startListening(
                                        accent = accent,
                                        onResult = { spoken ->
                                            onSendMessage(spoken) { reply -> if (autoSpeak) speakLine(reply) }
                                        },
                                        onError = onNotify
                                    )
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (micActive) MaterialTheme.colorScheme.error else LoveGuruAccent
                        ),
                        modifier = Modifier.size(52.dp).testTag("social_sim_mic_button")
                    ) {
                        Icon(
                            imageVector = when {
                                voiceState.isSpeaking || micActive -> Icons.Outlined.StopCircle
                                else -> Icons.Outlined.Mic
                            },
                            contentDescription = if (micActive) "Stop and send voice" else "Speak reply"
                        )
                    }

                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text("Type your respectful reply...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("social_sim_text_input")
                    )

                    FilledIconButton(
                        onClick = {
                            val toSend = draftText.trim()
                            if (toSend.isNotEmpty()) {
                                draftText = ""
                                onSendMessage(toSend) { reply -> if (autoSpeak) speakLine(reply) }
                            }
                        },
                        enabled = !isLoading && draftText.isNotBlank(),
                        modifier = Modifier.size(48.dp).testTag("social_sim_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send reply")
                    }
                }
            }
        }
    }
}

@Composable
private fun SimBubble(
    speakerLabel: String,
    text: String,
    isUser: Boolean,
    onReplay: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(
                1.dp,
                if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                else LoveGuruAccent.copy(alpha = 0.28f)
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = speakerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUser) MaterialTheme.colorScheme.primary else LoveGuruAccent
                    )
                    if (onReplay != null && !isUser) {
                        IconButton(onClick = onReplay, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.VolumeUp,
                                contentDescription = "Replay message",
                                modifier = Modifier.size(16.dp),
                                tint = LoveGuruAccent
                            )
                        }
                    }
                }
                Text(text = text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
