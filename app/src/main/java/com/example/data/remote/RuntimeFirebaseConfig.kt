package com.example.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.squareup.moshi.Moshi

data class ParsedGoogleServicesConfig(
    val projectId: String,
    val applicationId: String,
    val apiKey: String,
    val storageBucket: String?,
    val gcmSenderId: String?,
    val webClientId: String?,
    val matchedPackageName: String
)

object GoogleServicesJsonParser {
    private val moshi = Moshi.Builder().build()
    private val mapAdapter = moshi.adapter(Map::class.java)

    fun parse(rawJson: String, targetPackageName: String): Result<ParsedGoogleServicesConfig> {
        val trimmed = rawJson.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("google-services.json content is empty."))
        }
        return runCatching {
            val root = mapAdapter.fromJson(trimmed)
                ?: throw IllegalArgumentException("Invalid google-services.json format.")

            val projectInfo = root["project_info"] as? Map<*, *>
            val projectId = (projectInfo?.get("project_id") as? String)?.trim()?.takeIf { it.isNotBlank() }
                ?: throw IllegalArgumentException("Missing project_info.project_id in google-services.json.")

            val clients = (root["client"] as? List<*>)
                ?.mapNotNull { it as? Map<*, *> }
                .orEmpty()
            if (clients.isEmpty()) {
                throw IllegalArgumentException("No client entries found in google-services.json.")
            }

            val selectedClient = clients.firstOrNull { client ->
                val clientInfo = client["client_info"] as? Map<*, *>
                val androidInfo = clientInfo?.get("android_client_info") as? Map<*, *>
                val pkg = androidInfo?.get("package_name") as? String
                pkg?.equals(targetPackageName, ignoreCase = true) == true
            } ?: clients.first()

            val selectedClientInfo = selectedClient["client_info"] as? Map<*, *>
            val selectedAndroidInfo = selectedClientInfo?.get("android_client_info") as? Map<*, *>
            val matchedPackage = (selectedAndroidInfo?.get("package_name") as? String)?.trim().orEmpty()

            val appId = (selectedClientInfo?.get("mobilesdk_app_id") as? String)?.trim()?.takeIf { it.isNotBlank() }
                ?: throw IllegalArgumentException("Missing client_info.mobilesdk_app_id in google-services.json.")

            val apiKey = (selectedClient["api_key"] as? List<*>)
                ?.mapNotNull { it as? Map<*, *> }
                ?.firstNotNullOfOrNull { (it["current_key"] as? String)?.trim()?.takeIf { k -> k.isNotBlank() } }
                ?: throw IllegalArgumentException("Missing api_key.current_key in google-services.json.")

            fun extractWebClientId(clientMap: Map<*, *>): String? {
                val oauthList = (clientMap["oauth_client"] as? List<*>)
                    ?.mapNotNull { it as? Map<*, *> }
                    .orEmpty()
                return oauthList.firstOrNull { entry ->
                    val type = (entry["client_type"] as? Number)?.toInt()
                    val id = (entry["client_id"] as? String)?.trim()
                    type == 3 && !id.isNullOrBlank()
                }?.let { (it["client_id"] as? String)?.trim() }
            }

            val webClientId = extractWebClientId(selectedClient)
                ?: clients.firstNotNullOfOrNull { extractWebClientId(it) }

            ParsedGoogleServicesConfig(
                projectId = projectId,
                applicationId = appId,
                apiKey = apiKey,
                storageBucket = (projectInfo["storage_bucket"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                gcmSenderId = (projectInfo["project_number"] as? String)?.trim()?.takeIf { it.isNotBlank() },
                webClientId = webClientId,
                matchedPackageName = matchedPackage
            )
        }
    }
}

object RuntimeFirebaseInitializer {
    @Volatile
    var runtimeWebClientId: String? = null
        private set

    fun isFirebaseAvailable(context: Context): Boolean = runCatching {
        val appContext = context.applicationContext ?: context
        FirebaseApp.getApps(appContext).isNotEmpty() || FirebaseApp.initializeApp(appContext) != null
    }.getOrDefault(false)

    fun ensureInitialized(context: Context, runtimeJson: String? = null): Boolean {
        if (isFirebaseAvailable(context)) {
            if (!runtimeJson.isNullOrBlank() && runtimeWebClientId.isNullOrBlank()) {
                GoogleServicesJsonParser.parse(runtimeJson, context.packageName).getOrNull()?.let { parsed ->
                    runtimeWebClientId = parsed.webClientId
                }
            }
            return true
        }
        val cleanJson = runtimeJson?.takeIf { it.isNotBlank() } ?: return false
        return initializeFromJson(context, cleanJson).isSuccess
    }

    fun initializeFromJson(context: Context, rawJson: String): Result<ParsedGoogleServicesConfig> {
        val parsedResult = GoogleServicesJsonParser.parse(rawJson, context.packageName)
        val parsed = parsedResult.getOrElse { return Result.failure(it) }
        if (parsed.webClientId.isNullOrBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "google-services.json is missing a Web OAuth client ID (client_type: 3) needed for Google Sign-In."
                )
            )
        }
        runtimeWebClientId = parsed.webClientId
        return runCatching {
            val appContext = context.applicationContext
            if (FirebaseApp.getApps(appContext).isEmpty()) {
                val builder = FirebaseOptions.Builder()
                    .setProjectId(parsed.projectId)
                    .setApplicationId(parsed.applicationId)
                    .setApiKey(parsed.apiKey)
                parsed.storageBucket?.let { builder.setStorageBucket(it) }
                parsed.gcmSenderId?.let { builder.setGcmSenderId(it) }
                FirebaseApp.initializeApp(appContext, builder.build())
            }
            parsed
        }
    }
}
