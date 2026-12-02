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
        private val KEY_CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        private val KEY_APP_LANG = stringPreferencesKey("app_lang")
    }

    val currentUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_USER_ID]?.takeIf { it.isNotBlank() }
    }

    val languageFlow: Flow<AppLang> = context.dataStore.data.map { prefs ->
        if (prefs[KEY_APP_LANG] == AppLang.HI.name) AppLang.HI else AppLang.EN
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

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
