package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore(name = "ayam_erp_prefs")

class PreferencesManager(private val context: Context) {
    companion object {
        const val DEFAULT_STORE_CODE = "AYAM497225"
        private val KEY_CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        private val KEY_APP_LANG = stringPreferencesKey("app_lang")
        private val KEY_RUNTIME_FIREBASE_JSON = stringPreferencesKey("runtime_firebase_json")
        private val KEY_STORE_SYNC_CODE = stringPreferencesKey("store_sync_code")
    }

    val currentUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_USER_ID]?.takeIf { it.isNotBlank() }
    }

    val languageFlow: Flow<AppLang> = context.dataStore.data.map { prefs ->
        if (prefs[KEY_APP_LANG] == AppLang.HI.name) AppLang.HI else AppLang.EN
    }

    val runtimeFirebaseJsonFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_RUNTIME_FIREBASE_JSON]?.takeIf { it.isNotBlank() }
    }

    val storeSyncCodeFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_STORE_SYNC_CODE]?.trim()?.uppercase()?.takeIf { it.length >= 3 } ?: DEFAULT_STORE_CODE
    }

    suspend fun setCurrentUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId.isNullOrBlank()) {
                prefs.remove(KEY_CURRENT_USER_ID)
            } else {
                prefs[KEY_CURRENT_USER_ID] = userId
            }
        }
    }

    suspend fun setLanguage(lang: AppLang) {
        context.dataStore.edit { prefs ->
            prefs[KEY_APP_LANG] = lang.name
        }
    }

    suspend fun setRuntimeFirebaseJson(json: String?) {
        context.dataStore.edit { prefs ->
            if (json.isNullOrBlank()) {
                prefs.remove(KEY_RUNTIME_FIREBASE_JSON)
            } else {
                prefs[KEY_RUNTIME_FIREBASE_JSON] = json.trim()
            }
        }
    }

    suspend fun setStoreSyncCode(code: String) {
        val clean = code.trim().uppercase().replace(Regex("[^A-Z0-9_-]"), "").take(32)
            .ifBlank { DEFAULT_STORE_CODE }
        context.dataStore.edit { prefs ->
            prefs[KEY_STORE_SYNC_CODE] = clean
        }
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
