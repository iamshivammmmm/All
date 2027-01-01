package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import com.example.data.model.AccentOption
import com.example.data.model.SpeechSpeed
import com.example.ui.components.PersonaCard
import com.example.ui.components.PersonaSubTopBar
import com.example.voice.BilingualVoiceCatalog
import com.example.voice.VoiceEngine
import com.example.voice.VoiceLanguageMode
import com.example.voice.VoiceSupportInfo

private data class PlanTierSpec(
    val id: String,
    val name: String,
    val monthlyPriceInr: String,
    val yearlyPriceInr: String,
    val tagline: String,
    val features: List<String>,
    val isCurrent: Boolean = false,
    val accentHex: Color
)

@Composable
fun SubscriptionScreen(
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var annualBilling by remember { mutableStateOf(false) }

    val plans = listOf(
        PlanTierSpec(
            id = "free",
            name = "Free Starter",
            monthlyPriceInr = "₹0",
            yearlyPriceInr = "₹0",
            tagline = "Core bilingual English learning & daily starter practice",
            features = listOf(
                "3 live AI tutor turns/day quota (configurable backend limit)",
                "All 5 specialist AI tutors (Sarah, Alexia, Maya, Emma, Anna)",
                "Beginner lessons across Academies",
                "5-accent device voice comparison",
                "10-skill diagnostic assessment & basic progress history"
            ),
            isCurrent = true,
            accentHex = Color(0xFF64748B)
        ),
        PlanTierSpec(
            id = "plus",
            name = "Persona Plus",
            monthlyPriceInr = "₹299 / mo",
            yearlyPriceInr = "₹2,499 / yr",
            tagline = "Structured daily speaking, accents & bilingual coaching",
            features = listOf(
                "30 minutes/day neural HD female voice speaking quota",
                "Full Intermediate & Advanced English curriculum",
                "Anna's 15 Relationship & Social Skills lessons + Simulator",
                "Post-session 7-point Speaking Feedback Reports",
                "Full 5-accent neural comparison & pronunciation drills"
            ),
            accentHex = Color(0xFF6366F1)
        ),
        PlanTierSpec(
            id = "premium",
            name = "Persona Premium",
            monthlyPriceInr = "₹599 / mo",
            yearlyPriceInr = "₹4,999 / yr",
            tagline = "High-volume coaching for interviews, business & fluency",
            features = listOf(
                "90 minutes/day priority neural HD voice & HD AI Mic quota",
                "Priority AI response queue & detailed weekly review reports",
                "Executive, Business, Interview & Public Speaking mastery",
                "Personalized AI Learning Engine study plans",
                "Early access to new role-play scenarios & voice packs"
            ),
            accentHex = Color(0xFFF59E0B)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = "Subscription Plans",
            subtitle = "Configurable test pricing • INR (India)",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = "Billing status notice",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Payment Gateway Setup Required (No Charges Active)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "Prices shown are configurable test tiers. Live Razorpay checkout requires server-side order creation, signature verification, and webhook validation before any paid plan activates. No fake purchases are unlocked client-side.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { annualBilling = false },
                        colors = if (!annualBilling) ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) else ButtonDefaults.outlinedButtonColors(),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Monthly") }
                    OutlinedButton(
                        onClick = { annualBilling = true },
                        colors = if (annualBilling) ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) else ButtonDefaults.outlinedButtonColors(),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Annual (Save ~30%)") }
                }
            }

            items(plans.size) { index ->
                val plan = plans[index]
                PersonaCard(modifier = Modifier.fillMaxWidth().testTag("plan_card_${plan.id}")) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.WorkspacePremium,
                                    contentDescription = null,
                                    tint = plan.accentHex,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(plan.name, style = MaterialTheme.typography.titleLarge)
                            }
                            if (plan.isCurrent) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (annualBilling) plan.yearlyPriceInr else plan.monthlyPriceInr,
                            style = MaterialTheme.typography.headlineMedium,
                            color = plan.accentHex
                        )
                        Text(
                            text = plan.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        plan.features.forEach { feat ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                )
                                Text(feat, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (!plan.isCurrent) {
                            Button(
                                onClick = {
                                    onNotify("Razorpay backend order & webhook verification must be configured before ${plan.name} can be purchased.")
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = plan.accentHex),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("select_plan_${plan.id}")
                            ) {
                                Text("Checkout Unavailable (Server Setup Pending)")
                            }
                        }
                    }
                }
            }

            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Terms, Taxes & Cancellation Policy", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "• Applicable GST (18% in India) will be shown clearly before payment once live billing is enabled.\n" +
                                "• Subscriptions auto-renew per selected billing cycle unless cancelled before renewal.\n" +
                                "• Refunds & cancellations will follow Google Play Billing or Razorpay merchant rules depending on distribution channel.\n" +
                                "• Usage caps are configurable on the backend to keep voice and AI costs sustainable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceTestsScreen(
    accent: AccentOption,
    speed: SpeechSpeed,
    selectedNeuralVoice: String = BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    onSelectSpeed: (SpeechSpeed) -> Unit = {},
    onSelectDefaultVoice: (String) -> Unit = {},
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler {
        voiceEngine.stopSpeaking()
        voiceEngine.stopListening(discardAiMic = true)
        onBack()
    }
    val context = LocalContext.current
    var micTestTranscript by remember { mutableStateOf<String?>(null) }
    var micTestError by remember { mutableStateOf<String?>(null) }
    var pendingMicPreferAi by remember { mutableStateOf(false) }
    var testVoiceName by remember(selectedNeuralVoice) {
        mutableStateOf(
            if (selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
                BilingualVoiceCatalog.DEFAULT_VOICE_NAME
            } else {
                selectedNeuralVoice
            }
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        voiceEngine.refreshDiagnostics()
        if (granted) {
            micTestError = null
            voiceEngine.runMicrophoneTest(
                accent = accent,
                preferAiMic = pendingMicPreferAi,
                onResult = { heard -> micTestTranscript = heard },
                onError = { err -> micTestError = err }
            )
        } else {
            micTestError = "Microphone permission was denied. Enable it in Android App Settings."
        }
    }

    LaunchedEffect(Unit) {
        voiceEngine.refreshDiagnostics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = "Bilingual Voice Lab",
            subtitle = "Test Hindi, English & Hinglish + Mic & Speaker",
            onBack = {
                voiceEngine.stopSpeaking()
                voiceEngine.stopListening(discardAiMic = true)
                onBack()
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (voiceState.isDeviceMuted) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Outlined.VolumeOff, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Media volume is muted (0%)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text("Raise volume to hear tutor voices.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            Button(onClick = { voiceEngine.unmuteAndRaiseVolume() }) { Text("Unmute") }
                        }
                    }
                }
            }

            // Voice & Speed comparison selector
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("1. Compare Female Neural Voices", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Active mode: ${
                                if (selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE) {
                                    "Each tutor uses her own unique female voice"
                                } else {
                                    "All tutors using $selectedNeuralVoice"
                                }
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            BilingualVoiceCatalog.tutorVoiceSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selectedNeuralVoice == BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE,
                                onClick = {
                                    onSelectDefaultVoice(BilingualVoiceCatalog.PER_TUTOR_VOICE_MODE)
                                    onNotify("Each tutor will use her own unique female voice.")
                                },
                                label = { Text("Unique Per Tutor") },
                                modifier = Modifier.testTag("lab_voice_chip_per_tutor")
                            )
                            BilingualVoiceCatalog.femaleVoices.forEach { vp ->
                                FilterChip(
                                    selected = testVoiceName == vp.voiceName,
                                    onClick = { testVoiceName = vp.voiceName },
                                    label = { Text(vp.voiceName) },
                                    modifier = Modifier.testTag("lab_voice_chip_${vp.voiceName.lowercase()}")
                                )
                            }
                        }
                        val activeProfile = BilingualVoiceCatalog.femaleVoices.firstOrNull { it.voiceName == testVoiceName }
                        if (activeProfile != null) {
                            Text(
                                "${activeProfile.tone} — ${activeProfile.bestFor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SpeechSpeed.entries.forEach { sp ->
                                FilterChip(
                                    selected = sp == speed,
                                    onClick = { onSelectSpeed(sp) },
                                    label = { Text(sp.label) }
                                )
                            }
                        }
                        if (testVoiceName != selectedNeuralVoice) {
                            OutlinedButton(
                                onClick = {
                                    onSelectDefaultVoice(testVoiceName)
                                    onNotify("All tutors set to $testVoiceName.")
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Use $testVoiceName for All Tutors")
                            }
                        }
                    }
                }
            }

            // Official 3 Bilingual Test Sentences
            item {
                VoiceSampleTestCard(
                    title = "Hindi Sample (hi-IN)",
                    badge = "हिंदी",
                    sentence = BilingualVoiceCatalog.SAMPLE_HINDI,
                    voiceName = testVoiceName,
                    isSpeaking = voiceState.isSpeaking,
                    onPlay = {
                        voiceEngine.runVoiceQualitySample(
                            sampleText = BilingualVoiceCatalog.SAMPLE_HINDI,
                            voiceName = testVoiceName,
                            accent = AccentOption.INDIAN,
                            speed = speed,
                            languageMode = VoiceLanguageMode.HINDI_ONLY
                        )
                    },
                    onStop = { voiceEngine.stopSpeaking() },
                    testTag = "play_sample_hindi"
                )
            }
            item {
                VoiceSampleTestCard(
                    title = "English Sample (${accent.languageTag})",
                    badge = accent.shortLabel,
                    sentence = BilingualVoiceCatalog.SAMPLE_ENGLISH,
                    voiceName = testVoiceName,
                    isSpeaking = voiceState.isSpeaking,
                    onPlay = {
                        voiceEngine.runVoiceQualitySample(
                            sampleText = BilingualVoiceCatalog.SAMPLE_ENGLISH,
                            voiceName = testVoiceName,
                            accent = accent,
                            speed = speed,
                            languageMode = VoiceLanguageMode.ENGLISH_ONLY
                        )
                    },
                    onStop = { voiceEngine.stopSpeaking() },
                    testTag = "play_sample_english"
                )
            }
            item {
                VoiceSampleTestCard(
                    title = "Hinglish Sample (hi-IN bilingual)",
                    badge = "Hi+En",
                    sentence = BilingualVoiceCatalog.SAMPLE_HINGLISH,
                    voiceName = testVoiceName,
                    isSpeaking = voiceState.isSpeaking,
                    onPlay = {
                        voiceEngine.runVoiceQualitySample(
                            sampleText = BilingualVoiceCatalog.SAMPLE_HINGLISH,
                            voiceName = testVoiceName,
                            accent = AccentOption.INDIAN,
                            speed = speed,
                            languageMode = VoiceLanguageMode.HINGLISH
                        )
                    },
                    onStop = { voiceEngine.stopSpeaking() },
                    testTag = "play_sample_hinglish"
                )
            }

            // Real Playback Telemetry Summary
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Actual Playback Report", style = MaterialTheme.typography.titleSmall)
                        DiagRow("Engine Used", voiceState.lastTtsEngine)
                        DiagRow("Language Code", voiceState.lastTtsLanguageCode)
                        DiagRow("Audio Format / MIME", voiceState.lastTtsMimeType)
                        DiagRow(
                            "Sample Rate / Size",
                            if (voiceState.lastTtsSampleRate > 0) "${voiceState.lastTtsSampleRate} Hz • ${voiceState.lastTtsByteCount / 1024} KB" else "Not played yet"
                        )
                        DiagRow("Synthesis Latency", if (voiceState.lastTtsLatencyMs > 0) "${voiceState.lastTtsLatencyMs} ms" else "—")
                        DiagRow("Offline Hindi Pack", if (voiceState.hasOfflineHindiVoice) "Installed" else "Missing (online neural required)")
                        DiagRow("Last Status", voiceState.statusMessage)
                    }
                }
            }

            item {
                fun launchMicTest(preferAiMic: Boolean) {
                    micTestTranscript = null
                    micTestError = null
                    pendingMicPreferAi = preferAiMic
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        voiceEngine.runMicrophoneTest(
                            accent = accent,
                            preferAiMic = preferAiMic,
                            onResult = { heard -> micTestTranscript = heard },
                            onError = { err ->
                                micTestError = err
                                onNotify(err)
                            }
                        )
                    } else {
                        micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }

                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Microphone Test", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "Peak: ${(voiceState.lastMicPeakLevel * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            "Tap a button and say: \"Hello Sarah, I am testing my microphone.\" Use HD AI Mic if your device does not support Google Speech Services.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val micActive = voiceState.isPreparingMic || voiceState.isListening || voiceState.isRecordingAiMic
                        Text(
                            text = "${voiceState.lastSttEngine} • ${voiceState.statusMessage}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (micActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LinearProgressIndicator(
                            progress = { if (micActive) voiceState.micLevel.coerceIn(0.03f, 1f) else voiceState.lastMicPeakLevel.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )

                        if (voiceState.partialTranscript.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Hearing: \"${voiceState.partialTranscript}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        if (micActive) {
                            Button(
                                onClick = { voiceEngine.finishListening() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("run_mic_test_button")
                            ) {
                                Icon(
                                    Icons.Outlined.StopCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    when {
                                        voiceState.isPreparingMic -> "Stop (Starting Mic...)"
                                        voiceState.isRecordingAiMic -> "Stop & Transcribe (HD AI Mic)"
                                        else -> "Stop & Transcribe"
                                    }
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { launchMicTest(preferAiMic = false) },
                                    enabled = !voiceState.isTranscribing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("run_mic_test_button")
                                ) {
                                    Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (voiceState.isTranscribing) "Transcribing..." else "Test Mic (Auto)")
                                }
                                OutlinedButton(
                                    onClick = { launchMicTest(preferAiMic = true) },
                                    enabled = !voiceState.isTranscribing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("run_hd_ai_mic_test_button")
                                ) {
                                    Text("HD AI Mic")
                                }
                            }
                        }

                        if (!micTestTranscript.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Mic working! Heard: \"$micTestTranscript\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else if (!micTestError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = micTestError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    if (voiceState.lastSttError != "None" && voiceState.lastSttError != micTestError) {
                                        Text(
                                            text = "Detail: ${voiceState.lastSttError}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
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
fun AudioDiagnosticsScreen(
    accent: AccentOption,
    speed: SpeechSpeed,
    voiceState: VoiceSupportInfo,
    voiceEngine: VoiceEngine,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        voiceEngine.refreshDiagnostics()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PersonaSubTopBar(
            title = "Audio Diagnostics (Dev)",
            subtitle = "Live mic, TTS, focus & connection telemetry",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { voiceEngine.refreshDiagnostics() }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh telemetry")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PersonaCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.BugReport, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Developer Telemetry Snapshot", style = MaterialTheme.typography.titleMedium)
                        }
                        DiagRow("Network Connected", if (voiceState.isNetworkConnected) "YES (Online)" else "NO (Offline)")
                        DiagRow("Microphone Permission", if (voiceState.micPermissionGranted) "GRANTED" else "DENIED")
                        DiagRow("Media Volume", "${voiceState.mediaVolume} / ${voiceState.maxMediaVolume} (muted=${voiceState.isDeviceMuted})")
                        DiagRow("Audio Focus Granted", if (voiceState.audioFocusGranted) "YES" else "NO / IDLE")
                        DiagRow("Device TTS Ready", if (voiceState.isTtsReady) "YES (${voiceState.availableAccents.size}/5 offline packs)" else "NO")
                        DiagRow("Active/Last TTS Engine", voiceState.lastTtsEngine)
                        DiagRow("Last TTS Language Code", voiceState.lastTtsLanguageCode)
                        DiagRow("Last TTS MIME Format", voiceState.lastTtsMimeType)
                        DiagRow(
                            "Sample Rate / Size",
                            if (voiceState.lastTtsSampleRate > 0) "${voiceState.lastTtsSampleRate} Hz / ${voiceState.lastTtsByteCount / 1024} KB" else "—"
                        )
                        DiagRow("TTS Synthesis Latency", if (voiceState.lastTtsLatencyMs > 0) "${voiceState.lastTtsLatencyMs} ms" else "—")
                        DiagRow("Offline Hindi Pack", if (voiceState.hasOfflineHindiVoice) "INSTALLED" else "NOT INSTALLED")
                        DiagRow("Playback State", voiceState.playbackState)
                        DiagRow("Last TTS Error", voiceState.lastTtsError)
                        DiagRow("Active/Last STT Engine", voiceState.lastSttEngine)
                        DiagRow("Last STT Error", voiceState.lastSttError)
                        DiagRow("Neural Fallback Count", "${voiceState.reconnectAttempts}")
                        DiagRow("Live Mic RMS Level", "%.2f (peak %.2f)".format(voiceState.micLevel, voiceState.lastMicPeakLevel))
                        DiagRow("Live Mouth Lip-Sync RMS", "%.2f".format(voiceState.mouthAmplitude))
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { voiceEngine.runSpeakerTest(accent, speed) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Speaker Test") }
                    OutlinedButton(
                        onClick = {
                            if (voiceState.isPreparingMic || voiceState.isListening || voiceState.isRecordingAiMic) {
                                voiceEngine.finishListening()
                            } else {
                                voiceEngine.runMicrophoneTest(
                                    accent = accent,
                                    preferAiMic = true,
                                    onResult = { onNotify("Heard: $it") },
                                    onError = { onNotify(it) }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(
                            if (voiceState.isListening || voiceState.isRecordingAiMic) "Stop Mic" else "HD Mic Test"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceSampleTestCard(
    title: String,
    badge: String,
    sentence: String,
    voiceName: String,
    isSpeaking: Boolean,
    onPlay: () -> Unit,
    onStop: () -> Unit,
    testTag: String
) {
    PersonaCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(sentence, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPlay,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag(testTag)
                ) {
                    Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Play ($voiceName)")
                }
                if (isSpeaking) {
                    OutlinedButton(
                        onClick = onStop,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Outlined.StopCircle, contentDescription = "Stop", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.48f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.52f)
        )
    }
}
