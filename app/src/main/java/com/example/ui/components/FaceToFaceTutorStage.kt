package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AiTutor
import com.example.voice.VoiceSupportInfo
import kotlin.math.pow
import kotlin.math.sin

/**
 * Supernova-inspired face-to-face AI tutor call stage.
 * - Crossfades pixel-aligned idle & speaking lip frames driven by live AudioTrack PCM RMS amplitude.
 * - Reacts to user microphone input with a live equalizer & real-time partial transcript overlay.
 * - Surfaces muted media volume with a one-tap Unmute pill so tutor voice is never silently missed.
 */
@Composable
fun FaceToFaceTutorStage(
    tutor: AiTutor,
    voiceState: VoiceSupportInfo,
    isThinking: Boolean,
    latestSubtitle: String,
    onStopSpeaking: () -> Unit,
    onPauseResume: (() -> Unit)? = null,
    onUnmute: (() -> Unit)? = null,
    sessionTimerLabel: String? = null,
    modifier: Modifier = Modifier,
    stageHeight: Dp = 300.dp
) {
    val accent = tutorAccentColor(tutor.id)
    val listeningAccent = Color(0xFF10B981)
    val previewIdle = if (LocalInspectionMode.current) painterResource(tutor.portraitRes) else null
    val previewTalk = if (LocalInspectionMode.current) painterResource(tutor.talkingPortraitRes) else null

    val isUserTalking = voiceState.isListening || voiceState.isRecordingAiMic
    val smoothLip by animateFloatAsState(
        targetValue = if (voiceState.isSpeaking) voiceState.mouthAmplitude.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 60, easing = FastOutSlowInEasing),
        label = "lip_sync_amp"
    )
    val smoothMic by animateFloatAsState(
        targetValue = if (isUserTalking) voiceState.micLevel.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 65, easing = FastOutSlowInEasing),
        label = "mic_rms_level"
    )

    val idleMotion = rememberInfiniteTransition(label = "tutor_idle_motion")
    val breath by idleMotion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_factor"
    )
    val gentleSway by idleMotion.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "head_sway"
    )

    // Non-linear response opens lips cleanly on vowels & closes smoothly on pauses
    val activeLipAlpha = if (voiceState.isSpeaking) {
        smoothLip.pow(0.72f).coerceIn(0f, 1f)
    } else 0f

    val borderColor = when {
        !voiceState.isNetworkConnected -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        voiceState.isPaused -> Color(0xFFF59E0B).copy(alpha = 0.75f)
        voiceState.isSpeaking -> accent.copy(alpha = 0.65f + smoothLip * 0.35f)
        isUserTalking -> listeningAccent.copy(alpha = 0.60f + smoothMic * 0.40f)
        voiceState.isTranscribing || isThinking -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(stageHeight)
            .testTag("face_to_face_tutor_stage"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF0A0F1F),
        border = BorderStroke(
            width = if (voiceState.isSpeaking || isUserTalking) 2.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Layered idle + open-mouth frames with subtle breathing, micro-nod & head sway
            val scaleFactor = 1.02f + (breath * 0.015f) + (smoothLip * 0.018f)
            val translateY = -(smoothLip * 6f) - (breath * 2.5f)
            val rotZ = gentleSway * (0.28f + smoothLip * 0.42f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scaleFactor
                        scaleY = scaleFactor
                        translationY = translateY
                        rotationZ = rotZ
                    }
            ) {
                AsyncImage(
                    model = tutor.portraitRes,
                    contentDescription = "${tutor.name} AI tutor face-to-face view",
                    placeholder = previewIdle,
                    error = previewIdle,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize()
                )
                AsyncImage(
                    model = tutor.talkingPortraitRes,
                    contentDescription = null,
                    placeholder = previewTalk,
                    error = previewTalk,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = activeLipAlpha }
                )
            }

            // Subtle top vignette for crisp pill contrast
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x88060A16), Color.Transparent)
                        )
                    )
            )

            // Bottom gradient scrim for readable captions & live voice waveform
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xBB050914),
                                Color(0xF2050914)
                            )
                        )
                    )
            )

            // Top row: Voice status badge + Unmute alert or Stop button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xB8080E1D),
                    border = BorderStroke(
                        1.dp,
                        when {
                            isUserTalking -> listeningAccent.copy(alpha = 0.7f)
                            else -> accent.copy(alpha = 0.55f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isUserTalking -> listeningAccent
                                        voiceState.isSpeaking -> accent
                                        else -> Color(0xFF94A3B8)
                                    }
                                )
                        )
                        Icon(
                            imageVector = when {
                                !voiceState.isNetworkConnected -> Icons.Outlined.WifiOff
                                isUserTalking -> Icons.Outlined.Mic
                                voiceState.isPaused -> Icons.Outlined.PauseCircle
                                voiceState.usingNeuralVoice -> Icons.Outlined.GraphicEq
                                else -> Icons.Outlined.AutoAwesome
                            },
                            contentDescription = null,
                            tint = when {
                                !voiceState.isNetworkConnected -> Color(0xFFFCA5A5)
                                isUserTalking -> listeningAccent
                                voiceState.isPaused -> Color(0xFFFCD34D)
                                else -> accent
                            },
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = when {
                                !voiceState.isNetworkConnected -> "Offline • Device voice"
                                voiceState.isRecordingAiMic -> "HD AI Mic • Live"
                                voiceState.isListening -> "Listening to you"
                                voiceState.isTranscribing -> "Transcribing..."
                                voiceState.isSynthesizing -> "Preparing voice..."
                                voiceState.isPaused -> "Voice Paused"
                                voiceState.usingNeuralVoice && voiceState.isSpeaking -> "Connected • HD Voice"
                                voiceState.isSpeaking -> "Connected • Device Voice"
                                else -> "AI Tutor • ${tutor.name}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!sessionTimerLabel.isNullOrBlank()) {
                            Text(
                                text = "• $sessionTimerLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (voiceState.isDeviceMuted && onUnmute != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xE67F1D1D),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.7f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onUnmute)
                                .testTag("stage_unmute_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VolumeOff,
                                    contentDescription = "Unmute media volume",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Unmute",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = voiceState.isSpeaking && onPauseResume != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC0E172A),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                        ) {
                            IconButton(
                                onClick = { onPauseResume?.invoke() },
                                modifier = Modifier.size(48.dp).testTag("stage_pause_resume_button")
                            ) {
                                Icon(
                                    imageVector = if (voiceState.isPaused) Icons.Outlined.PlayCircle else Icons.Outlined.PauseCircle,
                                    contentDescription = if (voiceState.isPaused) "Resume tutor voice" else "Pause tutor voice",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = voiceState.isSpeaking || voiceState.isSynthesizing,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC1E1020),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                        ) {
                            IconButton(
                                onClick = onStopSpeaking,
                                modifier = Modifier.size(48.dp).testTag("stage_stop_speaking_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.StopCircle,
                                    contentDescription = "Stop speaking",
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom row: Reactive live equalizer + subtitles OR live partial user transcript
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when {
                        voiceState.isSynthesizing || voiceState.isTranscribing || isThinking -> CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = if (voiceState.isTranscribing) listeningAccent else accent
                        )
                        isUserTalking -> LiveLevelEqualizer(
                            level = smoothMic,
                            color = listeningAccent
                        )
                        else -> LiveLevelEqualizer(
                            level = if (voiceState.isSpeaking) smoothLip else 0f,
                            color = accent
                        )
                    }

                    Text(
                        text = when {
                            voiceState.isRecordingAiMic -> "Listening (HD AI Mic) — tap Stop when finished"
                            voiceState.isListening -> "Speak now — I'm listening"
                            voiceState.isTranscribing -> "Understanding what you said..."
                            voiceState.isSynthesizing -> "${tutor.name} is getting ready to speak..."
                            voiceState.isPaused -> "Paused — tap Play above to resume"
                            voiceState.isSpeaking -> "${tutor.name} is speaking"
                            isThinking -> "${tutor.name} is thinking..."
                            !voiceState.isNetworkConnected -> "Offline — type or use device voice"
                            else -> "Tap mic below to talk face-to-face"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val captionText = when {
                    isUserTalking && voiceState.partialTranscript.isNotBlank() ->
                        "You: \"${voiceState.partialTranscript}\""
                    latestSubtitle.isNotBlank() -> latestSubtitle
                    else -> ""
                }
                if (captionText.isNotBlank()) {
                    Text(
                        text = captionText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isUserTalking && voiceState.partialTranscript.isNotBlank()) {
                            Color(0xFFA7F3D0)
                        } else {
                            Color(0xFFE7EAFF)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveLevelEqualizer(
    level: Float,
    color: Color
) {
    val transition = rememberInfiniteTransition(label = "eq_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq_phase"
    )
    val clamped = level.coerceIn(0f, 1f)
    Row(
        modifier = Modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val weights = listOf(0.55f, 0.9f, 1.0f, 0.85f, 0.6f, 0.95f, 0.5f)
        weights.forEachIndexed { i, w ->
            val wobble = 0.65f + 0.35f * kotlin.math.abs(sin(phase + i * 0.9f))
            val heightDp = (4f + clamped * 16f * w * wobble).dp
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(heightDp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (clamped > 0.03f) color else color.copy(alpha = 0.38f))
            )
        }
    }
}
