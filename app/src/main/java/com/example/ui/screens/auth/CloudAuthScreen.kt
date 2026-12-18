package com.example.ui.screens.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.whenResumed
import com.example.data.model.AppLang
import com.example.data.remote.RuntimeFirebaseInitializer
import com.example.ui.components.AyamTopAppBar
import com.example.ui.components.StoreHeroBannerCard
import com.example.ui.theme.AyamMonoFontFamily
import com.example.util.S
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val AUTH_TAG = "Auth"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal fun isFirebaseAvailable(context: Context): Boolean =
    RuntimeFirebaseInitializer.isFirebaseAvailable(context)

@SuppressLint("DiscouragedApi")
internal fun resolveGoogleWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    val fromRes = if (resId != 0) {
        runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
    } else {
        null
    }
    return fromRes ?: RuntimeFirebaseInitializer.runtimeWebClientId?.takeIf { it.isNotBlank() }
}

internal fun classifyGoogleSignInError(lang: AppLang, error: Throwable): String {
    val raw = buildString {
        append(error::class.java.simpleName)
        error.message?.let { append(": ").append(it) }
        error.cause?.message?.let { append(" | ").append(it) }
    }
    val lower = raw.lowercase()
    return when {
        lower.contains("developer_error") ||
            lower.contains("developer console") ||
            lower.contains("10:") ||
            lower.contains("28444") ||
            lower.contains("cannot find a matching credential") ||
            lower.contains("sha-1") ||
            lower.contains("certificate") -> S.t(
            lang,
            "APK SHA-1 / Firebase OAuth mismatch ($raw). If built on GitHub, add DEBUG_KEYSTORE_BASE64 and GOOGLE_SERVICES_JSON secrets, or register this APK's SHA-1 in Firebase Console.",
            "APK SHA-1 / Firebase OAuth मेल नहीं खा रहा ($raw)। GitHub से बने APK के लिए DEBUG_KEYSTORE_BASE64 और GOOGLE_SERVICES_JSON Secrets जोड़ें या इस APK का SHA-1 Firebase Console में जोड़ें।"
        )

        lower.contains("provider") || lower.contains("play services") || lower.contains("unsupported") -> S.t(
            lang,
            "Google Play Services Credential Manager is unavailable or outdated on this phone ($raw). Please update Google Play Services and ensure a Google account is active.",
            "इस फ़ोन में Google Play Services उपलब्ध या अपडेट नहीं है ($raw)। कृपया Google Play Services अपडेट करें और फ़ोन में Google खाता लॉगिन रखें।"
        )

        else -> error.localizedMessage?.takeIf { it.isNotBlank() }
            ?: S.t(lang, "Google Sign-In failed ($raw)", "गूगल साइन-इन विफल रहा ($raw)")
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (!isFirebaseAvailable(context)) {
        onUnauthenticated()
        return
    }
    if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveGoogleWebClientId(context)
    if (clientId == null || credentialManager == null) {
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
        var succeeded = false
        try {
            val activityContext = context.findActivity() ?: context
            val response = withTimeoutOrNull(1500L) {
                credentialManager.getCredential(activityContext, request)
            }
            val cred = response?.credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                succeeded = true
                onAuthSuccess()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // Silent auto sign-in fallback to manual Sign-In button
        } finally {
            if (!succeeded) {
                onUnauthenticated()
            }
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
    lang: AppLang = AppLang.EN
) {
    if (!isFirebaseAvailable(context)) {
        onAuthError(
            S.t(
                lang,
                "Firebase is not initialized in this APK. Provide app/google-services.json (or GOOGLE_SERVICES_JSON secret in GitHub Actions) and rebuild.",
                "इस APK में Firebase कॉन्फ़िगर नहीं है। app/google-services.json (या GitHub Actions में GOOGLE_SERVICES_JSON secret) जोड़कर APK दोबारा बनाएँ।"
            )
        )
        return
    }
    val clientId = resolveGoogleWebClientId(context)
    if (clientId == null) {
        onAuthError(
            S.t(
                lang,
                "Google Sign-In configuration missing: default_web_client_id not found. Provide app/google-services.json with a Web OAuth client ID.",
                "गूगल साइन-इन कॉन्फ़िगरेशन गायब है: default_web_client_id नहीं मिला। Web OAuth Client ID के साथ app/google-services.json जोड़ें।"
            )
        )
        return
    }
    if (credentialManager == null) {
        onAuthError(
            S.t(
                lang,
                "Google Credential Manager is unavailable on this device. Please ensure Google Play Services is installed and enabled.",
                "इस डिवाइस पर Google Credential Manager उपलब्ध नहीं है। कृपया Google Play Services सक्रिय/अपडेट करें।"
            )
        )
        return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val cred = try {
                credentialManager.getCredential(activityContext, primaryRequest).credential
            } catch (e: GetCredentialCancellationException) {
                throw e
            } catch (e: NoCredentialException) {
                throw e
            } catch (primaryErr: GetCredentialException) {
                Log.w(AUTH_TAG, "Primary SignInWithGoogleOption failed, trying GetGoogleIdOption fallback", primaryErr)
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                credentialManager.getCredential(activityContext, fallbackRequest).credential
            }

            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError(S.t(lang, "Unexpected credential type received", "अमान्य क्रेडेंशियल प्रकार प्राप्त हुआ"))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google credential available: ${e.message}", e)
            onAuthError(
                S.t(
                    lang,
                    "No Google account is signed in on this device. Please add a Google account in Android Settings > Accounts and try again.",
                    "इस फ़ोन में कोई गूगल खाता लॉगिन नहीं है। कृपया Android Settings > Accounts में Google खाता जोड़कर पुनः प्रयास करें।"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(classifyGoogleSignInError(lang, e))
        }
    }
}

fun signOutCloudSession(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Throwable) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    lang: AppLang,
    enabled: Boolean = true,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelledMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManagerLazy = remember(context) {
        lazy(LazyThreadSafetyMode.NONE) { runCatching { CredentialManager.create(context) }.getOrNull() }
    }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManagerLazy.value,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = {
                    isLoading = false
                    onAuthCancelledMessage(
                        S.t(
                            lang,
                            "Google Sign-In was cancelled or could not open an account chooser. Tap Connect Store Cloud with Google again and choose a Google account (or add one in Android Settings > Accounts).",
                            "गूगल साइन-इन रद्द हो गया या कोई गूगल खाता नहीं चुना गया। कृपया फिर से बटन दबाकर एक गूगल खाता चुनें (या Android Settings > Accounts में गूगल खाता जोड़ें)।"
                        )
                    )
                },
                lang = lang
            )
        },
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_signin_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = S.t(lang, "Connect Store Cloud with Google", "गूगल से स्टोर क्लाउड कनेक्ट करें"),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CloudAuthScreen(
    lang: AppLang,
    firebaseConfigured: Boolean = true,
    onToggleLang: () -> Unit,
    onAuthSuccess: () -> Unit,
    onFirebaseConfigured: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var checkingAutoSignIn by remember(firebaseConfigured) { mutableStateOf(firebaseConfigured) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var pastedGoogleServicesJson by remember { mutableStateOf("") }
    var showPasteJsonBox by remember { mutableStateOf(false) }

    val applyRawJson: (String) -> Unit = { raw ->
        RuntimeFirebaseInitializer.initializeFromJson(context, raw)
            .onSuccess {
                errorMessage = null
                onFirebaseConfigured(raw.trim())
            }
            .onFailure { err ->
                errorMessage = err.localizedMessage ?: S.t(
                    lang,
                    "Invalid google-services.json content.",
                    "अमान्य google-services.json फ़ाइल/डेटा।"
                )
            }
    }

    val jsonFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val rawResult = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("Unable to read selected file.")
                }
            }
            rawResult.onSuccess { text ->
                pastedGoogleServicesJson = text
                applyRawJson(text)
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: S.t(
                    lang,
                    "Could not open selected JSON file.",
                    "चयनित JSON फ़ाइल नहीं खुल सकी।"
                )
            }
        }
    }

    LaunchedEffect(lifecycleOwner, firebaseConfigured) {
        if (!firebaseConfigured || !isFirebaseAvailable(context)) {
            checkingAutoSignIn = false
            return@LaunchedEffect
        }
        if (runCatching { Firebase.auth.currentUser }.getOrNull() != null) {
            checkingAutoSignIn = false
            onAuthSuccess()
            return@LaunchedEffect
        }
        try {
            lifecycleOwner.lifecycle.whenResumed {
                withFrameNanos { }
                delay(350L)
            }
            val cm = runCatching { CredentialManager.create(context) }.getOrNull()
            attemptAutoSignIn(
                context = context,
                credentialManager = cm,
                onAuthSuccess = {
                    checkingAutoSignIn = false
                    onAuthSuccess()
                },
                onUnauthenticated = {
                    checkingAutoSignIn = false
                },
                scope = scope
            )
        } catch (e: CancellationException) {
            checkingAutoSignIn = false
            throw e
        } catch (_: Throwable) {
            checkingAutoSignIn = false
        }
    }

    Scaffold(
        topBar = {
            AyamTopAppBar(
                title = S.t(lang, "Ayam Super Shop ERP", "अयम सुपर शॉप ERP"),
                subtitle = S.businessAddress(lang),
                lang = lang,
                onToggleLang = onToggleLang
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StoreHeroBannerCard(lang = lang, gstNumber = "22AAAAA0000A1Z5")

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.t(lang, "Secure Cloud Sync Setup", "सुरक्षित क्लाउड सिंक सेटअप"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = S.t(
                                        lang,
                                        "Connect your device to Cloud Firestore before Mobile OTP Portal Sign-In",
                                        "मोबाइल OTP पोर्टल लॉगिन से पहले क्लाउड फ़ायरस्टोर कनेक्ट करें"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = S.t(
                                        lang,
                                        "All 3 Store Portals (Master Admin, Staff/Tech/Mechanic, Customer/Farmer) and New Profile registration use Mobile Number + 4-digit OTP — no email login required for store users.",
                                        "तीनों स्टोर पोर्टल (मास्टर एडमिन, स्टाफ/टेक्नीशियन/मैकेनिक, ग्राहक/किसान) और नया प्रोफ़ाइल केवल मोबाइल नंबर + 4-अंकीय OTP से चलते हैं।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        if (!firebaseConfigured) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("firebase_missing_warning")
                            ) {
                                Text(
                                    text = S.t(
                                        lang,
                                        "Cloud configuration (google-services.json) was not bundled into this APK build. Add GOOGLE_SERVICES_JSON and DEBUG_KEYSTORE_BASE64 to GitHub Repository Secrets, or import google-services.json directly below.",
                                        "इस APK बिल्ड में Firebase कॉन्फ़िगरेशन (google-services.json) शामिल नहीं है। GitHub Secrets में GOOGLE_SERVICES_JSON व DEBUG_KEYSTORE_BASE64 जोड़ें, या नीचे सीधे google-services.json चुनें/पेस्ट करें।"
                                    ),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("runtime_firebase_setup_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = S.t(
                                            lang,
                                            "Quick Fix on Phone: Import google-services.json",
                                            "फ़ोन पर तुरंत समाधान: google-services.json जोड़ें"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    FilledTonalButton(
                                        onClick = { jsonFilePicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("pick_google_services_json_btn")
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            S.t(
                                                lang,
                                                "Select google-services.json File",
                                                "google-services.json फ़ाइल चुनें"
                                            )
                                        )
                                    }

                                    TextButton(
                                        onClick = { showPasteJsonBox = !showPasteJsonBox },
                                        modifier = Modifier.align(Alignment.Start)
                                    ) {
                                        Text(
                                            if (showPasteJsonBox)
                                                S.t(lang, "Hide JSON Paste Box", "JSON पेस्ट बॉक्स छुपाएँ")
                                            else
                                                S.t(lang, "Or Paste google-services.json Text", "या google-services.json टेक्स्ट पेस्ट करें")
                                        )
                                    }

                                    if (showPasteJsonBox) {
                                        OutlinedTextField(
                                            value = pastedGoogleServicesJson,
                                            onValueChange = { pastedGoogleServicesJson = it },
                                            label = {
                                                Text(S.t(lang, "Paste google-services.json", "google-services.json पेस्ट करें"))
                                            },
                                            minLines = 4,
                                            maxLines = 8,
                                            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = AyamMonoFontFamily),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("paste_google_services_json_input")
                                        )
                                        Button(
                                            onClick = { applyRawJson(pastedGoogleServicesJson) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("apply_runtime_firebase_btn")
                                        ) {
                                            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                S.t(
                                                    lang,
                                                    "Apply & Connect Firebase",
                                                    "लागू करें और Firebase कनेक्ट करें"
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            if (checkingAutoSignIn) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = S.t(lang, "Checking saved cloud session...", "सहेजा गया क्लाउड सेशन जाँचा जा रहा है..."),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            GoogleSignInButton(
                                lang = lang,
                                onAuthSuccess = {
                                    errorMessage = null
                                    onAuthSuccess()
                                },
                                onAuthError = { msg -> errorMessage = msg },
                                onAuthCancelledMessage = { msg -> errorMessage = msg }
                            )
                        }

                        errorMessage?.let { msg ->
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ui_error")
                            ) {
                                Text(
                                    text = msg,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onToggleLang,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(S.t(lang, "Switch to हिन्दी", "English में बदलें"))
                        }
                    }
                }
            }
        }
    }
}
