package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.components.ErpCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context?.findActivity(): Activity? = when (this) {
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
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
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

fun getSigningSha1(context: Context): String? = try {
    val pm = context.packageManager
    val sigBytes = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
        )
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_SIGNATURES
        )
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    }
    sigBytes?.let { bytes ->
        java.security.MessageDigest.getInstance("SHA-1")
            .digest(bytes)
            .joinToString(":") { "%02X".format(it) }
    }
} catch (_: Exception) {
    null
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
        onAuthError("Unable to launch Google Sign-In without an Activity context")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In config missing (default_web_client_id). Check app/google-services.json.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            val raw = e.message.orEmpty()
            Log.w("Auth", "Google Sign-In cancelled/interrupted: $raw", e)
            val looksLikeConfigOrError = raw.contains("28444") ||
                raw.contains("developer", ignoreCase = true) ||
                raw.contains("not set up", ignoreCase = true) ||
                raw.contains("reauth", ignoreCase = true) ||
                raw.contains("blocked", ignoreCase = true) ||
                raw.contains("failed", ignoreCase = true) ||
                raw.contains("error", ignoreCase = true) ||
                raw.contains("config", ignoreCase = true)
            if (looksLikeConfigOrError) {
                val sha = getSigningSha1(context) ?: "unavailable"
                onAuthError(
                    "Google Sign-In failed: $raw\n\nFix (One-time setup):\n1. Add this APK SHA-1 in Firebase Console:\n$sha\n2. Enable Google Sign-In in Firebase Auth.\n3. In Google Cloud Console → OAuth Consent Screen, click 'Publish App' (leave Testing mode) so ANY Gmail ID can sign in."
                )
            } else {
                val sha = getSigningSha1(context)
                val hint = if (sha != null) "\nAPK SHA-1: $sha" else ""
                onAuthError("Sign-in did not complete ($raw). Verify this APK SHA-1 is added in Firebase Console & OAuth Consent Screen is Published (In Production).$hint")
                onAuthCancelled()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            Log.e("Auth", "Firebase Auth failed: ${e.errorCode}", e)
            val friendly = when (e.errorCode) {
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "Google Sign-In is disabled in Firebase Console → Authentication → Sign-in method."
                "ERROR_INVALID_CREDENTIAL" ->
                    "Google token was rejected. Verify Web Client ID & SHA-1 in Firebase Console."
                else -> e.localizedMessage ?: "Firebase Sign-In failed (${e.errorCode})."
            }
            onAuthError(friendly)
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            val sha = getSigningSha1(context)
            val extra = if (sha != null) "\nAPK SHA-1: $sha" else ""
            onAuthError("${e.localizedMessage ?: "Sign in failed. Please try again."}$extra")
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

suspend fun deleteFirebaseAccount(
    credentialManager: CredentialManager
): Result<Unit> = withContext(NonCancellable) {
    try {
        val user = Firebase.auth.currentUser
            ?: return@withContext Result.failure(IllegalStateException("No signed-in account found."))
        user.delete().await()
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w("Auth", "Failed to clear credential state after delete: ${e.message}")
        }
        Result.success(Unit)
    } catch (e: com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException) {
        Result.failure(
            IllegalStateException("For security, please Sign Out, sign in again, and then retry Delete Account.")
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val apkSha1 = remember(context) { getSigningSha1(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSilent by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var shaCopied by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSilent = false
                onAuthSuccess()
            },
            onUnauthenticated = { isCheckingSilent = false },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Indigo950, Indigo900, Slate50)))
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ErpCard(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                contentPadding = 22.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(Indigo700, Teal600))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = "School Management",
                            tint = PureWhite,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    StatusBadge("SCHOOL OWNER • REAL TIME BACKUP", EduTheme.colors.tealBg, EduTheme.colors.tealFg)

                    Text(
                        text = "School Management",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sign in with any Google account to become the School Owner, create staff roles, and manage students, ₹ fees, exams & live GPS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EduTheme.colors.mutedText,
                        textAlign = TextAlign.Center
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(EduTheme.colors.indigoBg)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FeatureRow("Sign in with any Gmail → Instant School Owner")
                        FeatureRow("Create Staff & assign role-based duties")
                        FeatureRow("CBSE, NCERT & Other Boards • Real time backup")
                    }

                    errorMessage?.let { err ->
                        Surface(
                            color = EduTheme.colors.dangerBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ErrorOutline,
                                        contentDescription = "Error",
                                        tint = EduTheme.colors.dangerFg,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EduTheme.colors.dangerFg
                                    )
                                }
                                if (apkSha1 != null) {
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            cm.setPrimaryClip(android.content.ClipData.newPlainText("APK SHA-1", apkSha1))
                                            shaCopied = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_sha1_button"),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, EduTheme.colors.dangerFg)
                                    ) {
                                        Icon(
                                            if (shaCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                            contentDescription = "Copy SHA-1",
                                            tint = EduTheme.colors.dangerFg,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (shaCopied) "SHA-1 Copied!" else "Copy APK SHA-1",
                                            color = EduTheme.colors.dangerFg
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            shaCopied = false
                            isLoading = true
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
                                onAuthCancelled = { isLoading = false }
                            )
                        },
                        enabled = !isLoading && !isCheckingSilent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("google_sign_in_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Indigo700,
                            contentColor = PureWhite
                        )
                    ) {
                        if (isLoading || isCheckingSilent) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(if (isCheckingSilent) "Checking account…" else "Signing in…")
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold), color = Indigo700)
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("Sign in with Google", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    TextButton(
                        onClick = { showPrivacyPolicy = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("auth_privacy_policy_btn")
                    ) {
                        Icon(
                            Icons.Rounded.PrivacyTip,
                            contentDescription = "Privacy Policy",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Privacy Policy & Data Safety", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }

    if (showPrivacyPolicy) {
        com.example.ui.components.PrivacyPolicyDialog(onDismiss = { showPrivacyPolicy = false })
    }
}

@Composable
private fun FeatureRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Verified, contentDescription = null, tint = EduTheme.colors.indigoFg, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = EduTheme.colors.indigoFg)
    }
}

