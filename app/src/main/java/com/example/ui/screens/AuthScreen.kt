package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.attemptAutoSignIn
import com.example.core.confirmPhoneOtpCode
import com.example.core.createAccountWithEmailPassword
import com.example.core.normalizePhoneE164
import com.example.core.onGoogleSignInClicked
import com.example.core.sendEmailPasswordReset
import com.example.core.signInWithEmailPassword
import com.example.core.startPhoneOtpVerification
import com.example.data.model.PersonaCatalog
import com.example.ui.components.AiCharacterDisclosureChip
import com.example.ui.components.PersonaBrandLogo
import com.example.ui.components.TutorPortraitAvatar
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

private enum class SecondaryAuthMode { NONE, PHONE, EMAIL }

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var authMode by remember { mutableStateOf(SecondaryAuthMode.NONE) }

    // Phone OTP state (India +91 default)
    var countryCode by remember { mutableStateOf("+91") }
    var phoneDigits by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendSeconds by remember { mutableIntStateOf(0) }

    // Email & Password state
    var isSignUpMode by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000L)
            resendSeconds--
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PersonaBrandLogo(size = 48.dp)
                Column {
                    Text(
                        text = "PERSONA AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Personal AI Learning & Development Academy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Speak clearly.\nThink sharply.\nGrow daily.",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Learn English from beginner to fluent with Hindi + Indian English guidance, 5-accent voice coaching, and five AI-generated specialist tutors.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))
            AiCharacterDisclosureChip()
            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(PersonaCatalog.tutors, key = { it.id }) { tutor ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                        modifier = Modifier.width(120.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TutorPortraitAvatar(
                                portraitRes = tutor.portraitRes,
                                tutorId = tutor.id,
                                contentDescription = "${tutor.name}, ${tutor.roleTitle}",
                                size = 62.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tutor.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tutor.roleTitle.replace(" Coach", "").replace(" Teacher", ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HighlightRow(
                    icon = Icons.Outlined.Translate,
                    title = "Hindi + Indian English default",
                    subtitle = "Gradually shifts to full English as your confidence grows."
                )
                HighlightRow(
                    icon = Icons.Outlined.GraphicEq,
                    title = "5-Accent Voice Studio",
                    subtitle = "Indian, British, American, Australian & Neutral English."
                )
                HighlightRow(
                    icon = Icons.Outlined.RecordVoiceOver,
                    title = "Real AI Tutoring & Progress Sync",
                    subtitle = "Saved securely under your signed-in account."
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (infoMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = infoMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Primary Auth CTA: Continue with Google
            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    infoMessage = null
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading && authMode == SecondaryAuthMode.NONE) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Signing in...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Continue with Google",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    "Or sign in with",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = authMode == SecondaryAuthMode.PHONE,
                    onClick = {
                        authMode = if (authMode == SecondaryAuthMode.PHONE) SecondaryAuthMode.NONE else SecondaryAuthMode.PHONE
                        errorMessage = null
                        infoMessage = null
                    },
                    label = { Text("Phone OTP") },
                    leadingIcon = { Icon(Icons.Outlined.PhoneAndroid, null, Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("auth_tab_phone")
                )
                FilterChip(
                    selected = authMode == SecondaryAuthMode.EMAIL,
                    onClick = {
                        authMode = if (authMode == SecondaryAuthMode.EMAIL) SecondaryAuthMode.NONE else SecondaryAuthMode.EMAIL
                        errorMessage = null
                        infoMessage = null
                    },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Outlined.Email, null, Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("auth_tab_email")
                )
            }

            if (authMode == SecondaryAuthMode.PHONE) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Phone Number OTP Sign-In", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = countryCode,
                                onValueChange = { if (it.length <= 4) countryCode = it },
                                label = { Text("Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.width(86.dp)
                            )
                            OutlinedTextField(
                                value = phoneDigits,
                                onValueChange = { phoneDigits = it.filter { ch -> ch.isDigit() }.take(12) },
                                label = { Text("Mobile number") },
                                placeholder = { Text("9876543210") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f).testTag("phone_number_input")
                            )
                        }

                        if (verificationId != null) {
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("6-digit OTP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("otp_code_input")
                            )
                            Button(
                                onClick = {
                                    val vid = verificationId ?: return@Button
                                    isLoading = true
                                    errorMessage = null
                                    confirmPhoneOtpCode(
                                        verificationId = vid,
                                        smsCode = otpCode,
                                        scope = scope,
                                        onSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                },
                                enabled = !isLoading && otpCode.length == 6,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("verify_otp_button")
                            ) {
                                Text(if (isLoading) "Verifying..." else "Verify OTP & Continue")
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                isLoading = true
                                errorMessage = null
                                infoMessage = null
                                val e164 = normalizePhoneE164(countryCode, phoneDigits)
                                startPhoneOtpVerification(
                                    context = context,
                                    phoneNumberE164 = e164,
                                    scope = scope,
                                    resendToken = resendToken,
                                    onCodeSent = { vid, token ->
                                        isLoading = false
                                        verificationId = vid
                                        resendToken = token
                                        resendSeconds = 60
                                        infoMessage = "OTP sent to $e164. Enter the 6-digit SMS code."
                                    },
                                    onAutoVerified = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    }
                                )
                            },
                            enabled = !isLoading && resendSeconds == 0 && phoneDigits.length >= 8,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_otp_button")
                        ) {
                            if (isLoading && verificationId == null) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sending OTP...")
                            } else {
                                Text(
                                    when {
                                        resendSeconds > 0 -> "Resend OTP in ${resendSeconds}s"
                                        verificationId != null -> "Resend OTP"
                                        else -> "Send Real SMS OTP"
                                    }
                                )
                            }
                        }

                        Text(
                            "Requires Phone provider enabled in Firebase Console (gen-lang-client-0651663038 → Authentication → Sign-in method) plus Blaze plan or test phone numbers. Google Sign-In works immediately.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (authMode == SecondaryAuthMode.EMAIL) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isSignUpMode) "Create Email Account" else "Sign in with Email",
                                style = MaterialTheme.typography.titleSmall
                            )
                            TextButton(onClick = {
                                isSignUpMode = !isSignUpMode
                                errorMessage = null
                                infoMessage = null
                            }) {
                                Text(if (isSignUpMode) "Have account?" else "New user?")
                            }
                        }
                        if (isSignUpMode) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Your name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("email_name_input")
                            )
                        }
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email address") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().testTag("email_input")
                        )
                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Password (min 6 chars)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth().testTag("password_input")
                        )
                        Button(
                            onClick = {
                                isLoading = true
                                errorMessage = null
                                infoMessage = null
                                if (isSignUpMode) {
                                    createAccountWithEmailPassword(
                                        displayName = fullName,
                                        email = emailInput,
                                        password = passwordInput,
                                        scope = scope,
                                        onSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                } else {
                                    signInWithEmailPassword(
                                        email = emailInput,
                                        password = passwordInput,
                                        scope = scope,
                                        onSuccess = {
                                            isLoading = false
                                            onAuthSuccess()
                                        },
                                        onError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        }
                                    )
                                }
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("email_submit_button")
                        ) {
                            Text(
                                when {
                                    isLoading -> "Please wait..."
                                    isSignUpMode -> "Create Account"
                                    else -> "Sign In"
                                }
                            )
                        }
                        if (!isSignUpMode) {
                            TextButton(
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    sendEmailPasswordReset(
                                        email = emailInput,
                                        scope = scope,
                                        onSent = { msg -> infoMessage = msg },
                                        onError = { msg -> errorMessage = msg }
                                    )
                                },
                                modifier = Modifier.align(Alignment.End).testTag("forgot_password_button")
                            ) {
                                Text("Forgot Password?")
                            }
                        }

                        Text(
                            "Requires Email/Password enabled in Firebase Console (gen-lang-client-0651663038 → Authentication → Sign-in method). Google Sign-In works immediately.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Your learning progress syncs privately across devices. Microphone audio is never stored by default.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HighlightRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
