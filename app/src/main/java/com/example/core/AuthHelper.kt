package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned by Google Sign-In.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed. Please try again.")
        }
    }
}

fun formatAuthError(e: Throwable, fallback: String): String {
    val raw = e.message.orEmpty()
    val rawLower = raw.lowercase()
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val codeSuffix = if (code.isNotBlank()) " [$code]" else ""

    return when {
        code == "ERROR_OPERATION_NOT_ALLOWED" || code == "ERROR_ADMIN_RESTRICTED_OPERATION" || code == "ERROR_CONFIGURATION_NOT_FOUND" ->
            "This sign-in method is disabled in Firebase Console (gen-lang-client-0651663038 → Authentication → Sign-in method). Enable it there or use Continue with Google.$codeSuffix"
        code == "ERROR_BILLING_NOT_ENABLED" || "billing" in rawLower ->
            "Phone OTP SMS requires enabling the Blaze plan (or adding Firebase test phone numbers) in Firebase Console.$codeSuffix"
        code == "ERROR_QUOTA_EXCEEDED" ->
            "SMS OTP quota exceeded for this project or phone number. Please try again later or use Continue with Google.$codeSuffix"
        code == "ERROR_CAPTCHA_CHECK_FAILED" || code == "ERROR_MISSING_CLIENT_IDENTIFIER" || code == "ERROR_APP_NOT_AUTHORIZED" ||
            "captcha" in rawLower || "app-not-authorized" in rawLower || "missing-client-identifier" in rawLower || "play integrity" in rawLower ->
            "Phone Auth verification failed because SHA-1/SHA-256 or Play Integrity is not configured for this build in Firebase Console.$codeSuffix"
        code == "ERROR_INVALID_PHONE_NUMBER" ->
            "Invalid phone number format. Include your country code (for example, +919876543210).$codeSuffix"
        code == "ERROR_INVALID_VERIFICATION_CODE" || (e is FirebaseAuthInvalidCredentialsException && "verification" in rawLower) ->
            "Invalid OTP code. Please check the 6-digit SMS code and try again.$codeSuffix"
        code == "ERROR_SESSION_EXPIRED" ->
            "Your OTP code expired. Please request a new code.$codeSuffix"
        code == "ERROR_WEAK_PASSWORD" ->
            "Password is too weak. Please use at least 6 characters with letters and numbers.$codeSuffix"
        code == "ERROR_EMAIL_ALREADY_IN_USE" || e is FirebaseAuthUserCollisionException ->
            "An account already exists with this email. Please switch to Sign In instead.$codeSuffix"
        code == "ERROR_USER_DISABLED" ->
            "This account has been disabled in Firebase Authentication.$codeSuffix"
        code == "ERROR_WRONG_PASSWORD" || code == "ERROR_INVALID_CREDENTIAL" || "invalid_login_credentials" in rawLower ->
            "Incorrect email or password. Double-check your credentials or tap Forgot Password.$codeSuffix"
        code == "ERROR_NETWORK_REQUEST_FAILED" || "network" in rawLower ->
            "Network error while contacting Firebase Authentication. Check your internet connection and retry.$codeSuffix"
        code == "ERROR_TOO_MANY_REQUESTS" ->
            "Too many attempts. Please wait a few minutes before trying again.$codeSuffix"
        e is FirebaseAuthInvalidCredentialsException ->
            "Invalid email, password, or phone format. Please double-check and try again.$codeSuffix"
        e is FirebaseAuthInvalidUserException ->
            "No account found for those credentials. Try creating an account first.$codeSuffix"
        else -> {
            val base = e.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
            "$base$codeSuffix"
        }
    }
}

private fun isValidEmailFormat(email: String): Boolean =
    android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

fun normalizePhoneE164(countryCodeInput: String, nationalDigitsInput: String): String {
    val ccDigits = countryCodeInput.filter { it.isDigit() }
    val normalizedCc = if (ccDigits.isNotEmpty()) "+$ccDigits" else "+91"
    var localDigits = nationalDigitsInput.filter { it.isDigit() }
    while (localDigits.startsWith("0")) {
        localDigits = localDigits.drop(1)
    }
    if (ccDigits.isNotEmpty() && localDigits.startsWith(ccDigits) && localDigits.length > ccDigits.length + 7) {
        localDigits = localDigits.removePrefix(ccDigits)
    }
    return "$normalizedCc$localDigits"
}

fun signInWithEmailPassword(
    email: String,
    password: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailFormat(cleanEmail)) {
        onError("Please enter a valid email address.")
        return
    }
    if (password.isEmpty()) {
        onError("Please enter your password.")
        return
    }
    scope.launch {
        try {
            Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Email sign-in failed", e)
            onError(formatAuthError(e, "Email sign-in failed."))
        }
    }
}

fun createAccountWithEmailPassword(
    displayName: String,
    email: String,
    password: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanName = displayName.trim()
    val cleanEmail = email.trim()
    if (!isValidEmailFormat(cleanEmail)) {
        onError("Please enter a valid email address.")
        return
    }
    if (password.length < 6) {
        onError("Password must be at least 6 characters.")
        return
    }
    scope.launch {
        try {
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            if (cleanName.isNotEmpty()) {
                val profileUpdate = UserProfileChangeRequest.Builder()
                    .setDisplayName(cleanName.take(80))
                    .build()
                result.user?.updateProfile(profileUpdate)?.await()
            }
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Email signup failed", e)
            onError(formatAuthError(e, "Could not create account."))
        }
    }
}

fun sendEmailPasswordReset(
    email: String,
    scope: CoroutineScope,
    onSent: (String) -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailFormat(cleanEmail)) {
        onError("Enter a valid email address first to receive a password reset link.")
        return
    }
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSent("Password reset link sent to $cleanEmail. Check your inbox and spam folder.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Password reset failed", e)
            onError(formatAuthError(e, "Could not send password reset email."))
        }
    }
}

fun startPhoneOtpVerification(
    context: Context,
    phoneNumberE164: String,
    scope: CoroutineScope,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    onCodeSent: (String, PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to start Phone OTP without an Activity context.")
        return
    }
    val cleaned = phoneNumberE164.trim().replace(" ", "").replace("-", "")
    if (!Regex("^\\+[1-9][0-9]{7,14}$").matches(cleaned)) {
        onError("Enter a valid phone number with country code (e.g., +919876543210).")
        return
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            scope.launch {
                try {
                    Firebase.auth.signInWithCredential(credential).await()
                    onAutoVerified()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    onError(formatAuthError(e, "Auto-verification failed."))
                }
            }
        }

        override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
            Log.e("Auth", "Phone OTP verification failed", e)
            scope.launch {
                onError(formatAuthError(e, "Failed to send OTP. Check Firebase Phone Auth setup."))
            }
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            scope.launch {
                onCodeSent(verificationId, token)
            }
        }
    }

    try {
        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(cleaned)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    } catch (e: Exception) {
        onError(formatAuthError(e, "Could not start Phone OTP verification."))
    }
}

fun confirmPhoneOtpCode(
    verificationId: String,
    smsCode: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val code = smsCode.trim()
    if (code.length < 6) {
        onError("Please enter the full 6-digit OTP code.")
        return
    }
    scope.launch {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code)
            Firebase.auth.signInWithCredential(credential).await()
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "OTP confirmation failed", e)
            onError(formatAuthError(e, "Invalid or expired OTP code."))
        }
    }
}

fun deleteFirebaseAuthAccount(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onDeleted: () -> Unit,
    onRecentLoginRequired: () -> Unit,
    onError: (String) -> Unit
) {
    val user = Firebase.auth.currentUser ?: run {
        onError("No signed-in user found.")
        return
    }
    scope.launch {
        try {
            user.delete().await()
            withContext(NonCancellable) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                }
            }
            onDeleted()
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            onRecentLoginRequired()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            onError(formatAuthError(e, "Could not delete authentication account."))
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
